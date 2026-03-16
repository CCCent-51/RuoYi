package com.ruoyi.common.enums;

import lombok.Getter;

@Getter
public enum IpUsageType {
    // 商业/机房 IP (数据中心、VPN、代理)
    DATACENTER("Data Center/Web Hosting/Proxy", 80, "机房或代理IP"),
    
    // 匿名网络
    TOR("Tor Exit Node", 100, "Tor匿名出口"),
    
    // 常见的个人宽带/移动网络 (安全)
    ISP("Fixed Line ISP", 0, "普通宽带"),
    MOBILITY("Mobile ISP", 0, "移动网络"),
    
    // 机构/教育网
    EDUCATION("University/College/School", 10, "教育网"),
    
    // 默认未知类型
    UNKNOWN("Unknown", 0, "未知类型");

    private final String apiValue; // 对应 API 返回的字符串
    private final int defaultRiskScore; // 默认风险权重
    private final String description;

    IpUsageType(String apiValue, int defaultRiskScore, String description) {
        this.apiValue = apiValue;
        this.defaultRiskScore = defaultRiskScore;
        this.description = description;
    }

    public static IpUsageType fromApiValue(String value) {
        if (value == null) return UNKNOWN;
        for (IpUsageType type : IpUsageType.values()) {
            if (value.contains(type.apiValue)) { // 使用 contains 增加兼容性
                return type;
            }
        }
        return UNKNOWN;
    }

    public int getDefaultRiskScore() {
        return defaultRiskScore;
    }
}