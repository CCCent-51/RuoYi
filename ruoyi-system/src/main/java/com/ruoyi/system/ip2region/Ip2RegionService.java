package com.ruoyi.system.ip2region;

import org.lionsoul.ip2region.service.Config;
import org.lionsoul.ip2region.service.Ip2Region;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.net.InetAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

/**
 * IP -> 省/市 解析服务（基于 ip2region xdb）。
 *
 * 实现说明：
 * - 启动时优先从外部路径（ruoyi.ip2region.dbPath）加载 xdb 文件并将其完整读取到内存（buffer）。
 * - 使用官方推荐的 Searcher.newWithBuffer(byte[]) 创建 Searcher 实例（单例，全局可跨线程访问）。
 * - 查询返回格式为 String[]：{省, 市}，其中省/市后缀会进行规范化（去掉“省”和“市”，保留“区”）。
 * - 私网、国外 IP、IPv6 或解析异常时返回 Optional.empty()。
 */
@Service
public class Ip2RegionService {
    private static final Logger log = LoggerFactory.getLogger(Ip2RegionService.class);

    @Autowired
    private Ip2RegionProperties properties;

    // 全局 Ip2Region 服务实例，支持 v4 和 v6 的并发查询
    private volatile Ip2Region ip2Region;

    @PostConstruct
    public void init() {
        try {
            // 构建 v4 和 v6 的配置（优先使用外部路径），使用 BufferCache（全内存缓存）以满足高性能要求
            Config v4Config = null;
            Config v6Config = null;

            // v4 优先外部路径
            String externalV4 = properties.getDbPathV4();
            if (externalV4 != null && !externalV4.trim().isEmpty()) {
                try {
                    Path p4 = Paths.get(externalV4);
                    if (Files.exists(p4)) {
                        v4Config = Config.custom()
                                .setCachePolicy(Config.BufferCache)
                                .setSearchers(20)
                                .setXdbPath(externalV4)
                                .asV4();
                        log.info("Ip2RegionService.init# v4 使用外部 xdb 路径：{}", externalV4);
                    } else {
                        log.info("Ip2RegionService.init# v4 外部路径不存在：{}", externalV4);
                    }
                } catch (Exception ex) {
                    log.warn("Ip2RegionService.init# v4 外部路径初始化失败，回退到 classpath：{}", ex.getMessage());
                }
            }

            // v6 优先外部路径（可选）
            String externalV6 = properties.getDbPathV6();
            if (externalV6 != null && !externalV6.trim().isEmpty()) {
                try {
                    Path p6 = Paths.get(externalV6);
                    if (Files.exists(p6)) {
                        v6Config = Config.custom()
                                .setCachePolicy(Config.BufferCache)
                                .setSearchers(20)
                                .setXdbPath(externalV6)
                                .asV6();
                        log.info("Ip2RegionService.init# v6 使用外部 xdb 路径：{}", externalV6);
                    } else {
                        log.info("Ip2RegionService.init# v6 外部路径不存在：{}", externalV6);
                    }
                } catch (Exception ex) {
                    log.warn("Ip2RegionService.init# v6 外部路径初始化失败，跳过 v6：{}", ex.getMessage());
                }
            }

            // 回退到 classpath：v4 必需
            if (v4Config == null) {
                try {
                    ClassPathResource resV4 = new ClassPathResource("ip2region/ip2region_v4.xdb");
                    if (resV4.exists()) {
                        v4Config = Config.custom()
                                .setCachePolicy(Config.BufferCache)
                                .setSearchers(20)
                                .setXdbInputStream(resV4.getInputStream())
                                .asV4();
                        log.info("Ip2RegionService.init# v4 使用 classpath xdb 初始化");
                    } else {
                        log.error("Ip2RegionService.init# classpath 未找到 v4 xdb (ip2region/ip2region_v4.xdb)，启动中断");
                        throw new RuntimeException("未找到 v4 ip2region 数据库文件，无法启动。");
                    }
                } catch (IOException ex) {
                    log.error("Ip2RegionService.init# 读取 classpath v4 xdb 失败，启动中断：{}", ex.getMessage());
                    throw new RuntimeException("读取 v4 ip2region 数据库失败，无法启动。");
                }
            }

            // 回退到 classpath：v6 可选
            if (v6Config == null) {
                try {
                    ClassPathResource resV6 = new ClassPathResource("ip2region/ip2region_v6.xdb");
                    if (resV6.exists()) {
                        v6Config = Config.custom()
                                .setCachePolicy(Config.BufferCache)
                                .setSearchers(20)
                                .setXdbInputStream(resV6.getInputStream())
                                .asV6();
                        log.info("Ip2RegionService.init# v6 使用 classpath xdb 初始化");
                    } else {
                        log.info("Ip2RegionService.init# classpath 未找到 v6 xdb，v6 查询将不可用");
                        v6Config = null;
                    }
                } catch (IOException ex) {
                    log.warn("Ip2RegionService.init# 读取 classpath v6 xdb 失败，v6 将不可用：{}", ex.getMessage());
                    v6Config = null;
                }
            }

            // 创建 Ip2Region 服务（v4 必需，v6 可选）
            try {
                ip2Region = Ip2Region.create(v4Config, v6Config);
                log.info("Ip2RegionService.init# Ip2Region 服务初始化成功");
            } catch (Exception ex) {
                log.error("Ip2RegionService.init# 创建 Ip2Region 服务失败，启动中断：{}", ex.getMessage());
                throw new RuntimeException("初始化 Ip2Region 服务失败，无法启动。");
            }
        } catch (Throwable e) {
            log.error("Ip2RegionService.init# 初始化 ip2region 服务失败：{}", e.getMessage());
            throw new RuntimeException("初始化 ip2region 服务失败，无法启动。");
        }
    }
    // loadDbBytes 方法已移除，初始化使用官方 Config + Ip2Region 方式构建服务

    /**
     * 根据 IP 查询省、市（已规范化），若无法解析则返回 Optional.empty()。
     *
     * @param ip IPv4 地址字符串
     * @return Optional 包含长度为 2 的 String[]：{省, 市}；失败或非中国 IP 返回 Optional.empty()
     */
    public Optional<String[]> resolveProvinceCity(String ip) {
        if (ip == null || ip.trim().isEmpty()) {
            log.info("Ip2RegionService.resolveProvinceCity# ip为空，入参 ip={}", ip);
            return Optional.empty();
        }
        try {
            InetAddress addr = InetAddress.getByName(ip);
            if (addr.isAnyLocalAddress() || addr.isLoopbackAddress() || addr.isSiteLocalAddress()) {
                // 私有网络/本地地址不解析
                log.info("Ip2RegionService.resolveProvinceCity# 私有/本地地址，入参 ip={}", ip);
                return Optional.empty();
            }
            // 使用 Ip2Region 服务支持 IPv4 和 IPv6
            if (ip2Region == null) {
                log.error("Ip2RegionService.resolveProvinceCity# Ip2Region 服务未初始化，入参 ip={}", ip);
                return Optional.empty();
            }
            String result = ip2Region.search(ip);
            if (result == null || result.trim().isEmpty()) {
                log.info("Ip2RegionService.resolveProvinceCity# 未命中 ip2region，入参 ip={}", ip);
                return Optional.empty();
            }
            // ip2region 返回格式（本项目采用的版本）：国家|省份|城市|运营商
            String[] parts = result.split("\\|");
            if (parts.length < 3) {
                log.info("Ip2RegionService.resolveProvinceCity# ip2region 返回字段不足，入参 ip={}, 返回值={}", ip, result);
                return Optional.empty();
            }
            String country = parts[0];
            if (country == null || !country.contains("中国")) {
                log.info("Ip2RegionService.resolveProvinceCity# 非中国 IP，入参 ip={}, 国家字段={}", ip, country);
                return Optional.empty();
            }
            // 按官方实际字段顺序解析：省在 index 1，市在 index 2
            String province = normalizeProvince(parts[1]);
            String city = normalizeCity(parts[2]);
            if ((province == null || province.isEmpty()) && (city == null || city.isEmpty())) {
                log.info("Ip2RegionService.resolveProvinceCity# 省市解析为空，入参 ip={}, 原始返回={}", ip, result);
                return Optional.empty();
            }
            // 解析成功，记录 debug 日志以降低运行期日志量
            log.debug("Ip2RegionService.resolveProvinceCity# 解析成功，入参 ip={}, 省={}, 市={}", ip, province, city);
            return Optional.of(new String[] { province, city });
        } catch (Exception e) {
            // 仅在解析失败时记录简短中文日志
            log.error("Ip2RegionService.resolveProvinceCity# 解析 IP {} 发生异常：{}", ip, e.getMessage());
            return Optional.empty();
        }
    }

    // 省份规范化：去掉末尾 "省"
    private String normalizeProvince(String raw) {
        if (raw == null) {
            return "";
        }
        raw = raw.trim();
        if (raw.endsWith("省") || raw.endsWith("市")) {
            return raw.substring(0, raw.length() - 1);
        }
        return raw;
    }

    // 城市规范化：去掉末尾 "市"
    private String normalizeCity(String raw) {
        if (raw == null) {
            return "";
        }
        raw = raw.trim();
        if (raw.endsWith("市")) {
            return raw.substring(0, raw.length() - 1);
        }
        return raw;
    }
}


