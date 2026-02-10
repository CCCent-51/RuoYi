package com.ruoyi.migration.cli;

import com.ruoyi.migration.config.MigrationConfig;
import com.ruoyi.migration.executor.MigrationExecutor;
import com.ruoyi.migration.generator.MigrationGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

/**
 * 迁移命令行运行器
 * 
 * @author ruoyi
 */
@Component
public class MigrationCommandLineRunner implements CommandLineRunner {
    @Autowired
    private MigrationConfig migrationConfig;
    
    @Autowired
    private Environment environment;

    @Override
    public void run(String... args) throws Exception {
        if (args.length == 0) {
            System.out.println("Usage: java -jar migration.jar [command]");
            System.out.println("Commands:");
            System.out.println("  makemigrations - Generate migration files from all entities");
            System.out.println("  makemigrations <entity> - Generate migration file for a single entity");
            System.out.println("  migrate - Execute migration files to create tables");
            return;
        }

        String command = args[0];
        switch (command) {
            case "makemigrations":
                if (args.length > 1) {
                    // 为单个实体类生成迁移文件
                    String entityName = args[1];
                    makeMigrationForSingleEntity(entityName);
                } else {
                    // 为所有实体类生成迁移文件
                    makeMigrations();
                }
                break;
            case "migrate":
                migrate();
                break;
            default:
                System.out.println("Unknown command: " + command);
                break;
        }
    }

    /**
     * 生成迁移文件
     * 
     * @throws Exception 异常
     */
    private void makeMigrations() throws Exception {
        System.out.println("Generating migration files...");
        
        // 直接使用硬编码的实体类来测试
        try {
            Class<?> entityClass = Class.forName("com.ruoyi.system.domain.SysUser");
            System.out.println("Found entity: " + entityClass.getSimpleName());
        } catch (ClassNotFoundException e) {
            System.out.println("Entity not found: " + e.getMessage());
        }
        
        MigrationGenerator.generateMigrations(
                migrationConfig.getEntityBasePackage(),
                migrationConfig.getMigrationFilePath()
        );
        System.out.println("Migration files generated successfully!");
    }

    /**
     * 为单个实体类生成迁移文件
     * 
     * @param entityName 实体类名称
     * @throws Exception 异常
     */
    private void makeMigrationForSingleEntity(String entityName) throws Exception {
        System.out.println("Generating migration file for entity: " + entityName);
        
        // 构建实体类的完整类名
        String entityPackage = migrationConfig.getEntityBasePackage();
        String fullClassName = entityPackage + "." + entityName;
        
        try {
            // 加载实体类
            Class<?> entityClass = Class.forName(fullClassName);
            System.out.println("Found entity: " + entityClass.getSimpleName());
            
            // 生成迁移文件
            MigrationGenerator.generateMigrationFile(
                    entityClass,
                    migrationConfig.getMigrationFilePath()
            );
            System.out.println("Migration file generated successfully for entity: " + entityName);
        } catch (ClassNotFoundException e) {
            System.out.println("Entity not found: " + fullClassName);
            System.out.println("Please make sure the entity class exists in package: " + entityPackage);
        }
    }

    /**
     * 执行迁移
     * 
     * @throws Exception 异常
     */
    private void migrate() throws Exception {
        System.out.println("Executing migrations...");
        // 从配置中获取数据库连接信息
        String url = environment.getProperty("spring.datasource.url");
        String username = environment.getProperty("spring.datasource.username");
        String password = environment.getProperty("spring.datasource.password");

        MigrationExecutor.executeMigrations(
                migrationConfig.getMigrationFilePath(),
                url,
                username,
                password
        );
        System.out.println("Migrations executed successfully!");
    }
}
