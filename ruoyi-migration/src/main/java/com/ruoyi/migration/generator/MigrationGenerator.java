package com.ruoyi.migration.generator;

import com.ruoyi.migration.scanner.EntityScanner;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Field;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * 迁移文件生成器
 * 
 * @author ruoyi
 */
public class MigrationGenerator {
    /**
     * 生成迁移文件
     * 
     * @param basePackage 实体类扫描包路径
     * @param migrationPath 迁移文件存储路径
     * @throws Exception 异常
     */
    public static void generateMigrations(String basePackage, String migrationPath) throws Exception {
        // 扫描实体类
        List<Class<?>> entities = EntityScanner.scan(basePackage);
        System.out.println("Found " + entities.size() + " entities");

        // 创建迁移文件目录
        File migrationDir = new File(migrationPath);
        System.out.println("Migration directory: " + migrationDir.getAbsolutePath());
        if (!migrationDir.exists()) {
            boolean created = migrationDir.mkdirs();
            System.out.println("Directory created: " + created);
        }

        // 生成迁移文件
        for (Class<?> entity : entities) {
            System.out.println("Generating migration for entity: " + entity.getSimpleName());
            generateMigrationFile(entity, migrationPath);
        }
    }

    /**
     * 生成单个实体类的迁移文件
     * 
     * @param entity 实体类
     * @param migrationPath 迁移文件存储路径
     * @throws IOException IO异常
     */
    public static void generateMigrationFile(Class<?> entity, String migrationPath) throws IOException {
        // 生成迁移文件名
        String timestamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        String fileName = timestamp + "_create_table_" + entity.getSimpleName().toLowerCase() + ".json";
        File migrationFile = new File(migrationPath, fileName);

        // 生成迁移文件内容
        StringBuilder content = new StringBuilder();
        content.append("{");
        content.append("\"name\": \"").append(fileName).append("\",");
        content.append("\"dependencies\": [],");
        content.append("\"operations\": [{");
        content.append("\"type\": \"create_table\",");
        content.append("\"name\": \"").append(entity.getSimpleName().toLowerCase()).append("\",");
        content.append("\"columns\": [");

        // 生成表列
        Field[] fields = entity.getDeclaredFields();
        for (int i = 0; i < fields.length; i++) {
            Field field = fields[i];
            content.append("{");
            content.append("\"name\": \"").append(field.getName()).append("\",");
            content.append("\"type\": \"").append(field.getType().getSimpleName()).append("\",");
            content.append("\"null\": true");
            content.append("}");
            if (i < fields.length - 1) {
                content.append(",");
            }
        }

        content.append("]");
        content.append("}]");
        content.append("}");
        content.append("\n");

        // 写入迁移文件
        try (FileWriter writer = new FileWriter(migrationFile)) {
            writer.write(content.toString());
        }
    }
}
