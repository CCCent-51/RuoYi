package com.ruoyi.framework.config;

import com.ruoyi.common.utils.http.UserAgentUtils;
import org.mybatis.spring.annotation.MapperScan;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * 程序注解配置
 *
 * @author ruoyi
 */
@Configuration
// 表示通过aop框架暴露该代理对象,AopContext能够访问
@EnableAspectJAutoProxy(exposeProxy = true)
// 指定要扫描的Mapper类的包的路径
@MapperScan("com.ruoyi.**.mapper")
public class ApplicationConfig
{
    private static final Logger log = LoggerFactory.getLogger(ApplicationConfig.class);

    /**
     * 应用启动预热：提前初始化UserAgent分析器，避免首次登录时的耗时
     */
    @Bean
    public ApplicationRunner warmUpRunner()
    {
        return args ->
        {
            log.info("开始预热UserAgent分析器...");
            long start = System.currentTimeMillis();
            UserAgentUtils.warmUp();
            log.info("UserAgent分析器预热完成，耗时: {}ms", System.currentTimeMillis() - start);
        };
    }

}
