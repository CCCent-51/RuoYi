package com.ruoyi.migration;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.web.servlet.WebMvcAutoConfiguration;

/**
 * 迁移功能应用主类
 * 
 * @author ruoyi
 */
@SpringBootApplication(exclude = { WebMvcAutoConfiguration.class })
public class MigrationApplication implements ApplicationRunner {
    public static void main(String[] args) {
        SpringApplication.run(MigrationApplication.class, args);
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // 应用启动后会自动调用CommandLineRunner
    }
}
