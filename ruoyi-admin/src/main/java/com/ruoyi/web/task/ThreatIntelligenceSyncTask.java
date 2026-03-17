package com.ruoyi.web.task;

import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.system.domain.SysSecurityIpBlacklist;
import com.ruoyi.system.service.ISecurityIpService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
@Service
@EnableScheduling // 确保启动类或此处开启了定时任务支持
public class ThreatIntelligenceSyncTask {

    @Autowired
    private ISecurityIpService securityIpService;
    
    // 这里为了演示直接注入 Mapper 做批量操作，如果有专门的 Service 可以替换
    @Autowired
    private com.ruoyi.system.mapper.SysSecurityIpBlacklistMapper blacklistMapper;
    
    @Autowired
    private StringRedisTemplate redisTemplate;

    private static final String REDIS_IP_PREFIX = "sec:ip:blacklist:";

    // 匹配标准 IPv4 的正则
    private static final Pattern IPV4_PATTERN = 
        Pattern.compile("^((25[0-5]|2[0-4]\\d|[01]?\\d\\d?)\\.){3}(25[0-5]|2[0-4]\\d|[01]?\\d\\d?)$");

    /**
     * 每天凌晨 3:00 执行一次 Tor 出口节点同步
     */
    @Scheduled(cron = "0 0 3 * * ?")
    public void syncTorExitNodes() {
        log.info("--- 开始同步 Tor 官方出口节点数据 ---");
        String torExitListUrl = "https://check.torproject.org/torbulkexitlist";
        
        try {
            // 1. 发起请求获取文本列表 (设置 15 秒超时)
            HttpResponse response = HttpRequest.get(torExitListUrl)
                    .timeout(15000)
                    // .setHttpProxy("127.0.0.1", 7890) // 如果国内服务器访问不通，取消注释配置代理
                    .execute();

            if (!response.isOk()) {
                log.error("同步 Tor 节点失败，HTTP 状态码: {}", response.getStatus());
                return;
            }

            String body = response.body();
            if (StrUtil.isBlank(body)) {
                log.warn("拉取到的 Tor 节点列表为空");
                return;
            }

            // 2. 按行分割并过滤有效的 IPv4 地址
            List<String> ipList = body.lines()
                    .map(String::trim)
                    .filter(ip -> IPV4_PATTERN.matcher(ip).matches())
                    .collect(Collectors.toList());

            log.info("成功拉取到 {} 个 Tor 出口节点 IP", ipList.size());

            // 3. 批量处理入库与 Redis 更新
            processAndSaveIps(ipList, "TOR");

        } catch (Exception e) {
            log.error("同步 Tor 节点任务发生异常", e);
        }
    }

    /**
     * 处理 IP 列表：落库并更新 Redis
     */
    /**
     * 处理 IP 列表：使用 MyBatis 批量 Upsert
     */
    private void processAndSaveIps(List<String> ipList, String threatType) {
        if (ipList.isEmpty()) return;

        Date expireTime = DateUtil.offsetDay(new Date(), 3);
        long ttlSeconds = 3 * 24 * 3600;

        // 1. 组装实体列表
        List<SysSecurityIpBlacklist> batchList = ipList.stream().map(ip -> {
            SysSecurityIpBlacklist rule = new SysSecurityIpBlacklist();
            rule.setIpOrCidr(ip);
            rule.setMatchType(1);
            rule.setThreatType(threatType);
            rule.setRiskLevel(100);
            rule.setSource("OSINT_AUTO_SYNC");
            rule.setExpireTime(expireTime);
            rule.setStatus(1);
            rule.setCreateBy("system");
            return rule;
        }).collect(Collectors.toList());

        // 2. 分批次写入数据库 (核心处理逻辑)
        // 每 1000 条切分为一个子列表
        List<List<SysSecurityIpBlacklist>> partitions = ListUtil.partition(batchList, 1000);
        int totalAffectedRows = 0;
        for (List<SysSecurityIpBlacklist> subList : partitions) {
            try {
                // 执行我们在 XML 中定义的批量 Upsert
                totalAffectedRows += blacklistMapper.batchUpsert(subList);
            } catch (Exception e) {
                log.error("分批次插入数据库异常，当前批次大小: {}", subList.size(), e);
                // 根据业务需求选择：是继续下一批，还是直接抛出异常回滚
            }
        }
        log.info("数据库分批同步完成，总计处理 {} 条数据，受影响行数: {}", batchList.size(), totalAffectedRows);

        // 3. Redis 依然建议用 Pipeline，因为缓存与数据库是异构的
        for (List<SysSecurityIpBlacklist> subList : partitions) {
            redisTemplate.executePipelined((org.springframework.data.redis.connection.RedisConnection connection) -> {
                for (SysSecurityIpBlacklist rule : batchList) {
                    String redisKey = REDIS_IP_PREFIX + rule.getIpOrCidr();
                    RedisSerializer<String> stringSerializer = RedisSerializer.string();
                    byte[] rawKey = stringSerializer.serialize(redisKey);
                    byte[] rawValue = stringSerializer.serialize(JSON.toJSONString(rule));
                    connection.setEx(rawKey, ttlSeconds, rawValue);
                }
                return null;
            });
        }
        log.info("Redis 缓存分批同步完成");
    }
}