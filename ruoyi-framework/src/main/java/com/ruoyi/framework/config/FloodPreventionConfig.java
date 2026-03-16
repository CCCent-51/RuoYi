package com.ruoyi.framework.config;

import com.ruoyi.common.flood.service.BlackListService;
import com.ruoyi.common.flood.service.SignatureService;
import com.ruoyi.common.flood.service.impl.BlackListServiceImpl;
import com.ruoyi.common.flood.service.impl.SignatureServiceImpl;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 防洪防御体系配置类
 *
 * @author ruoyi
 */
@Configuration
public class FloodPreventionConfig {

    /**
     * 黑名单服务
     */
    @Bean
    @ConditionalOnMissingBean(BlackListService.class)
    public BlackListService blackListService() {
        return new BlackListServiceImpl();
    }

    /**
     * 签名验证服务
     */
    @Bean
    @ConditionalOnMissingBean(SignatureService.class)
    public SignatureService signatureService() {
        return new SignatureServiceImpl();
    }
}
