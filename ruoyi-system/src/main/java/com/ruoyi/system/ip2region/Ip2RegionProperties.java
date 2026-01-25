package com.ruoyi.system.ip2region;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * IP 地址库配置属性。
 *
 * 配置项：
 * - ruoyi.ip2region.db-path：外部 xdb 文件的绝对路径（优先使用）
 *   示例：/opt/ruoyi/config/ip2region/ip2region.xdb
 * - 若未配置或文件不存在，服务会回退到 classpath 下的 ip2region/ip2region.xdb
 */
@Component
@ConfigurationProperties(prefix = "ruoyi.ip2region")
public class Ip2RegionProperties {

    /**
     * 外部数据库文件路径。若为空或文件不存在，服务会使用 classpath 中的资源作为回退。
     */
    private String dbPathV4;
    private String dbPathV6;

    public String getDbPathV4() {
        return dbPathV4;
    }

    public void setDbPathV4(String dbPathV4) {
        this.dbPathV4 = dbPathV4;
    }

    public String getDbPathV6() {
        return dbPathV6;
    }

    public void setDbPathV6(String dbPathV6) {
        this.dbPathV6 = dbPathV6;
    }
}


