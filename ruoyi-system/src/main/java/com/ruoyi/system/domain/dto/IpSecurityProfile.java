package com.ruoyi.system.domain.dto;

import com.ruoyi.common.enums.IpUsageType;
import lombok.Builder;
import lombok.Data;


@Data
@Builder
public class IpSecurityProfile {
    private String ip;
    private Integer abuseScore;
    private IpUsageType usageType;
    private String countryCode;
    private String isp;
    private String domain;
    
    // 是否属于高风险网络环境
    public boolean isHighRiskNetwork() {
        return usageType == IpUsageType.TOR || usageType == IpUsageType.DATACENTER;
    }
}