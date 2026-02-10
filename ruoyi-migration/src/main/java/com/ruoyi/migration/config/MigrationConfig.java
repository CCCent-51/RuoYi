package com.ruoyi.migration.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * 迁移功能配置类
 * 
 * @author ruoyi
 */
@Configuration
public class MigrationConfig {
    /**
     * 实体类扫描包路径
     */
    @Value("${migration.entity.base-package:com.ruoyi.**.domain}")
    private String entityBasePackage;

    /**
     * 迁移文件存储路径
     */
    @Value("${migration.file.path:migrations}")
    private String migrationFilePath;

    /**
     * 是否自动扫描实体类
     */
    @Value("${migration.auto-scan:true}")
    private boolean autoScan;

    /**
     * 获取实体类扫描包路径
     */
    public String getEntityBasePackage() {
        return entityBasePackage;
    }

    /**
     * 获取迁移文件存储路径
     */
    public String getMigrationFilePath() {
        return migrationFilePath;
    }

    /**
     * 是否自动扫描实体类
     */
    public boolean isAutoScan() {
        return autoScan;
    }
}
