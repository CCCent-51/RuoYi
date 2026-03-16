package com.ruoyi.system.service.impl;

import com.ruoyi.common.enums.IpUsageType;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.system.domain.dto.IpSecurityProfile;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class IpSecurityService {

    @Autowired
    private AbuseIpService abuseIpService;

    /**
     * 核心校验逻辑
     * @param ip 访客IP
     * @param forbiddenTypes 业务配置的禁止类型列表 (例如: [TOR, DATACENTER])
     */
    public void validateIpSecurity(String ip, List<IpUsageType> forbiddenTypes) {
        // 1. 获取 IP 综合画像
        IpSecurityProfile profile = abuseIpService.getFullProfile(ip);
        
        // 2. 策略 A：基于“滥用评分”的硬拦截 (AbuseIPDB 核心分)
        if (profile.getAbuseScore() > 85) {
            throw new ServiceException("检测到高风险黑客行为记录，拒绝访问", 403);
        }

        // 3. 策略 B：基于“物理类型”的分类拦截
        if (forbiddenTypes != null && forbiddenTypes.contains(profile.getUsageType())) {
            log.warn("IP拦截: {} 属于禁止类型: {}", ip, profile.getUsageType().getDescription());
            
            // 针对 Tor 的特殊处理
            if (profile.getUsageType() == IpUsageType.TOR) {
                throw new ServiceException("为了系统安全，禁止使用匿名网络访问", 403);
            }
            
            // 针对机房 IP 的处理（可能是爬虫）
            throw new ServiceException("检测到非人为操作环境，请使用标准宽带访问", 403);
        }
        
        // 4. 策略 C：组合判定 (例如：评分 > 20 且是机房 IP)
        if (profile.getUsageType() == IpUsageType.DATACENTER && profile.getAbuseScore() > 20) {
            throw new ServiceException("检测到异常代理流量", 403);
        }
    }
}