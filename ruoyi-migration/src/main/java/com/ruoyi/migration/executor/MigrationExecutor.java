package com.ruoyi.migration.executor;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * 迁移文件执行器
 * 
 * @author ruoyi
 */
public class MigrationExecutor {
    /**
     * 执行迁移文件
     * 
     * @param migrationPath 迁移文件存储路径
     * @param url 数据库URL
     * @param username 数据库用户名
     * @param password 数据库密码
     * @throws Exception 异常
     */
    public static void executeMigrations(String migrationPath, String url, String username, String password) throws Exception {
        // 加载迁移文件
        List<File> migrationFiles = loadMigrationFiles(migrationPath);

        // 解析数据库URL，获取数据库名称
        String dbName = extractDatabaseName(url);
        System.out.println("Extracted database name: " + dbName);
        
        // 使用固定的基础URL连接到MySQL服务器
        String baseUrl = "jdbc:mysql://localhost:3306/";
        System.out.println("Using base URL: " + baseUrl);
        
        // 先连接到MySQL服务器，创建数据库（如果不存在）
        try (Connection baseConn = DriverManager.getConnection(baseUrl, username, password)) {
            try (Statement stmt = baseConn.createStatement()) {
                String createDbSql = "CREATE DATABASE IF NOT EXISTS `" + dbName + "` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci";
                stmt.executeUpdate(createDbSql);
                System.out.println("Database `" + dbName + "` checked/created successfully");
            }
        }

        // 连接数据库
        try (Connection conn = DriverManager.getConnection(url, username, password)) {
            // 执行迁移文件
            for (File file : migrationFiles) {
                executeMigrationFile(file, conn);
            }
        }
    }

    /**
     * 从数据库URL中提取数据库名称
     * 
     * @param url 数据库URL
     * @return 数据库名称
     */
    private static String extractDatabaseName(String url) {
        // 从URL中提取数据库名称，例如从 "jdbc:mysql://localhost:3306/ry-vue?useUnicode=true..." 中提取 "ry-vue"
        // 查找主机名和端口后面的斜杠
        int startIndex = url.indexOf("://");
        if (startIndex != -1) {
            // 查找端口后面的斜杠
            int portEndIndex = url.indexOf('/', startIndex + 3);
            if (portEndIndex != -1) {
                // 查找下一个斜杠或问号，以确定数据库名称的结束位置
                int endIndex = url.indexOf('?', portEndIndex + 1);
                if (endIndex == -1) {
                    endIndex = url.indexOf('/', portEndIndex + 1);
                }
                if (endIndex == -1) {
                    endIndex = url.length();
                }
                return url.substring(portEndIndex + 1, endIndex);
            }
        }
        return "";
    }

    /**
     * 加载迁移文件
     * 
     * @param migrationPath 迁移文件存储路径
     * @return 迁移文件列表
     */
    private static List<File> loadMigrationFiles(String migrationPath) {
        List<File> files = new ArrayList<>();
        File migrationDir = new File(migrationPath);
        if (migrationDir.exists() && migrationDir.isDirectory()) {
            File[] dirFiles = migrationDir.listFiles();
            if (dirFiles != null) {
                for (File file : dirFiles) {
                    if (file.isFile() && file.getName().endsWith(".json")) {
                        files.add(file);
                    }
                }
            }
        }
        return files;
    }

    /**
     * 执行单个迁移文件
     * 
     * @param file 迁移文件
     * @param conn 数据库连接
     * @throws IOException IO异常
     * @throws SQLException SQL异常
     */
    private static void executeMigrationFile(File file, Connection conn) throws IOException, SQLException {
        // 解析迁移文件
        ObjectMapper mapper = new ObjectMapper();
        JsonNode rootNode = mapper.readTree(file);

        // 执行操作
        JsonNode operationsNode = rootNode.get("operations");
        if (operationsNode != null && operationsNode.isArray()) {
            for (JsonNode operationNode : operationsNode) {
                executeOperation(operationNode, conn);
            }
        }
    }

    /**
     * 执行操作
     * 
     * @param operationNode 操作节点
     * @param conn 数据库连接
     * @throws SQLException SQL异常
     */
    private static void executeOperation(JsonNode operationNode, Connection conn) throws SQLException {
        String type = operationNode.get("type").asText();

        if ("create_table".equals(type)) {
            createTable(operationNode, conn);
        }
    }

    /**
     * 创建表
     * 
     * @param operationNode 操作节点
     * @param conn 数据库连接
     * @throws SQLException SQL异常
     */
    private static void createTable(JsonNode operationNode, Connection conn) throws SQLException {
        String tableName = operationNode.get("name").asText();
        JsonNode columnsNode = operationNode.get("columns");

        StringBuilder sql = new StringBuilder();
        sql.append("CREATE TABLE IF NOT EXISTS `").append(tableName).append("` (");

        if (columnsNode != null && columnsNode.isArray()) {
            for (int i = 0; i < columnsNode.size(); i++) {
                JsonNode columnNode = columnsNode.get(i);
                String columnName = columnNode.get("name").asText();
                String columnType = columnNode.get("type").asText();
                boolean nullable = columnNode.get("null").asBoolean();

                sql.append("`").append(columnName).append("` ");
                sql.append(mapJavaTypeToSqlType(columnType)).append(" ");
                sql.append(nullable ? "NULL" : "NOT NULL");

                if (i < columnsNode.size() - 1) {
                    sql.append(",");
                }
            }
        }

        sql.append(") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;");

        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql.toString());
        }
    }

    /**
     * 将Java类型映射为SQL类型
     * 
     * @param javaType Java类型
     * @return SQL类型
     */
    private static String mapJavaTypeToSqlType(String javaType) {
        switch (javaType) {
            case "String":
                return "VARCHAR(255)";
            case "Integer":
                return "INT";
            case "Long":
                return "BIGINT";
            case "Double":
                return "DOUBLE";
            case "Float":
                return "FLOAT";
            case "Boolean":
                return "BOOLEAN";
            case "Date":
                return "DATETIME";
            default:
                return "VARCHAR(255)";
        }
    }
}
