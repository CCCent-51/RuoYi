package com.ruoyi.system.service.impl;

import cn.hutool.core.net.Ipv4Util;
import cn.hutool.core.net.NetUtil;
import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.system.domain.SysSecurityIpBlacklist;
import com.ruoyi.system.mapper.SysSecurityIpBlacklistMapper;
import com.ruoyi.system.service.ISecurityIpService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.stereotype.Service;
import javax.annotation.PostConstruct;
import java.util.Date;
import java.util.List;
import java.util.TreeMap;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class SecurityIpServiceImpl implements ISecurityIpService {

    @Autowired
    private SysSecurityIpBlacklistMapper blacklistMapper;
    @Autowired
    private StringRedisTemplate redisTemplate;

    private static final String REDIS_IP_PREFIX = "sec:ip:blacklist:";
    private static final String REDIS_ABUSE_PREFIX = "sec:ip:abuse:window:";
    private static final int ABUSE_THRESHOLD = 50; // 1分钟内50次异常即封禁

    // 本地内存：使用 TreeMap 存储网段区间，实现 O(logN) 的极速 CIDR 匹配
    // Key: 网段的起始IP(转为Long), Value: 网段的结束IP(转为Long)
    private volatile TreeMap<Long, Long> localCidrTree = new TreeMap<>();

    /**
     * 项目启动时自动将数据库中的规则加载到 Redis 和本地内存中
     */
    @PostConstruct
    public void init() {
        log.info("--- 开始初始化高危 IP 拦截缓存 ---");
        syncIpBlacklistToCache();
    }

    @Override
    public void syncIpBlacklistToCache() {
        LambdaQueryWrapper<SysSecurityIpBlacklist> wrapper = new LambdaQueryWrapper<SysSecurityIpBlacklist>()
                .eq(SysSecurityIpBlacklist::getStatus, 1)
                .and(w -> w.isNull(SysSecurityIpBlacklist::getExpireTime)
                           .or().gt(SysSecurityIpBlacklist::getExpireTime, new Date()));
                           
        List<SysSecurityIpBlacklist> list = blacklistMapper.selectList(wrapper);
        
        TreeMap<Long, Long> newCidrTree = new TreeMap<>();

        for (SysSecurityIpBlacklist rule : list) {
            if (rule.getMatchType() == 1) {
                // 精确IP写入 Redis
                String redisKey = REDIS_IP_PREFIX + rule.getIpOrCidr();
                long ttl = getTtl(rule.getExpireTime());
                if (ttl > 0) {
                    redisTemplate.opsForValue().set(redisKey, JSON.toJSONString(rule), ttl, TimeUnit.SECONDS);
                } else if (rule.getExpireTime() == null) {
                    redisTemplate.opsForValue().set(redisKey, JSON.toJSONString(rule));
                }
            } else if (rule.getMatchType() == 2) {
                // CIDR 网段解析并存入本地临时树
                try {
                    long beginIp = Long.parseLong(Ipv4Util.getBeginIpStr(rule.getIpOrCidr(), 30));
                    long endIp = Long.parseLong(Ipv4Util.getEndIpStr(rule.getIpOrCidr(), 30));
                    newCidrTree.put(beginIp, endIp);
                } catch (Exception e) {
                    log.error("解析CIDR网段异常: {}", rule.getIpOrCidr(), e);
                }
            }
        }
        // 替换旧树（保证线程安全）
        this.localCidrTree = newCidrTree;
        log.info("--- IP 拦截缓存初始化完成，精确IP: {}个，CIDR网段: {}个 ---", 
                 list.stream().filter(r -> r.getMatchType() == 1).count(), newCidrTree.size());
    }

    @Override
    public void checkIpSecurity(String ip) {
        if (ip == null || ip.isEmpty()) return;

        // 1. 本地内存：CIDR 网段极速校验
        long ipLong = Ipv4Util.ipv4ToLong(ip);
        // 查找小于或等于当前 IP 的最大起始 IP
        java.util.Map.Entry<Long, Long> floorEntry = localCidrTree.floorEntry(ipLong);
        if (floorEntry != null && ipLong <= floorEntry.getValue()) {
            log.warn("IP [{}] 匹配到本地 CIDR 恶意网段区间", ip);
            throw new ServiceException("当前IP段受限，被识别为高危机房或匿名网络", 1007);
        }

        // 2. Redis：精确 IP 校验 (代理、Tor等)
        String redisKey = REDIS_IP_PREFIX + ip;
        String ruleJson = redisTemplate.opsForValue().get(redisKey);
        if (ruleJson != null) {
            SysSecurityIpBlacklist rule = JSON.parseObject(ruleJson, SysSecurityIpBlacklist.class);
            log.warn("IP [{}] 匹配到精确高危库，类型: {}", ip, rule.getThreatType());
            throw new ServiceException("检测到 " + rule.getThreatType() + " 网络特征，系统已拦截", 1008);
        }

    }

    @Override
    public void recordAbuseBehavior(String ip) {
        String key = REDIS_ABUSE_PREFIX + ip;
        long now = System.currentTimeMillis();
        long windowStart = now - 60 * 1000; // 1分钟滑动窗口

        // 使用 Pipeline 提高 Redis 性能
        redisTemplate.executePipelined((org.springframework.data.redis.connection.RedisConnection connection) -> {
            // 手动获取字符串序列化器，替代 getKeySerializer()
            RedisSerializer<String> stringSerializer = RedisSerializer.string();
            byte[] rawKey = stringSerializer.serialize(key);
            // 移除窗口外的老数据
            connection.zRemRangeByScore(rawKey, 0, windowStart);
            // 加入当前行为时间戳
            connection.zAdd(rawKey, now, String.valueOf(now).getBytes());
            // 设置 key 过期时间，防止内存泄漏
            connection.expire(rawKey, 60);
            return null;
        });

        // 统计当前窗口内的异常次数
        Long count = redisTemplate.opsForZSet().zCard(key);
        if (count != null && count >= ABUSE_THRESHOLD) {
            log.warn("IP [{}] 触发动态滥用封禁，1分钟内异常次数: {}", ip, count);
            // 自动将该IP写入数据库并同步至 Redis (动态拉黑 2小时)
            this.autoBanIp(ip, "ABUSE", 2 * 3600);
        }
    }

    private void autoBanIp(String ip, String type, int banSeconds) {
        // 1. 落库逻辑 (此处省略具体 insert 代码，注意捕获唯一索引冲突)
        // 2. 写入 Redis
        SysSecurityIpBlacklist rule = new SysSecurityIpBlacklist();
        rule.setIpOrCidr(ip);
        rule.setThreatType(type);
        redisTemplate.opsForValue().set(REDIS_IP_PREFIX + ip, JSON.toJSONString(rule), banSeconds, TimeUnit.SECONDS);
    }
    
    private long getTtl(Date expireTime) {
        if (expireTime == null) return -1;
        return (expireTime.getTime() - System.currentTimeMillis()) / 1000;
    }
}