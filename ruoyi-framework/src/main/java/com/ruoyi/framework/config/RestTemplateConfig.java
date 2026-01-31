package com.ruoyi.framework.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

/**
 * RestTemplate配置类
 *
 * @author ruoyi
 */
@Configuration
public class RestTemplateConfig
{
    /**
     * 配置RestTemplate Bean
     */
    @Bean
    public RestTemplate restTemplate()
    {
        return new RestTemplate(clientHttpRequestFactory());
    }

    /**
     * 配置HTTP请求工厂
     */
    @Bean
    public ClientHttpRequestFactory clientHttpRequestFactory()
    {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        // 连接超时时间（毫秒）
        factory.setConnectTimeout(3000);
        // 读取超时时间（毫秒）
        factory.setReadTimeout(5000);
        return factory;
    }
}

