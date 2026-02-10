# ruoyi-migration 模块

## 模块简介

ruoyi-migration 是若依框架的数据库迁移模块，仿照 Django 的迁移机制实现，用于根据实体类自动生成数据库表结构。

## 功能特性

- **实体类扫描**：自动扫描指定包路径下的实体类
- **迁移文件生成**：根据实体类生成 JSON 格式的迁移文件
- **迁移文件执行**：执行迁移文件，自动创建数据库表结构
- **数据库自动创建**：如果数据库不存在，自动创建数据库
- **命令行工具**：提供友好的命令行界面，支持 `makemigrations` 和 `migrate` 命令

## 安装说明

1. **构建项目**：
   ```bash
   mvn clean install -DskipTests
   ```

2. **运行迁移工具**：
   构建完成后，在 `ruoyi-migration/target` 目录会生成可执行的 JAR 文件。

## 配置说明

模块的配置文件位于 `src/main/resources/application.yml`，主要配置项如下：

```yaml
# 迁移功能配置
migration:
  # 实体类扫描包路径
  entity:
    base-package: com.ruoyi.common.core.domain.entity
  # 迁移文件存储路径
  file:
    path: migrations
  # 是否自动扫描实体类
  auto-scan: true

# 应用配置
spring:
  main:
    web-application-type: none
  # 数据源配置
  datasource:
    url: jdbc:mysql://localhost:3306/ry-vue?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: root
    driver-class-name: com.mysql.cj.jdbc.Driver
```

### 配置项说明

- **migration.entity.base-package**：指定要扫描的实体类包路径，默认扫描 `com.ruoyi.common.core.domain.entity`
- **migration.file.path**：指定迁移文件存储路径，默认存储在 `migrations` 目录
- **migration.auto-scan**：是否自动扫描实体类，默认值为 `true`
- **spring.datasource.url**：数据库连接 URL
- **spring.datasource.username**：数据库用户名
- **spring.datasource.password**：数据库密码
- **spring.datasource.driver-class-name**：数据库驱动类名

## 使用方法

### 1. 生成迁移文件

#### 1.1 为所有实体类生成迁移文件

使用 `makemigrations` 命令为所有实体类生成迁移文件：

```bash
java -jar ruoyi-migration-3.9.1.jar makemigrations
```

执行后，会在 `migrations` 目录生成类似 `20260210133403_create_table_sysuser.json` 的迁移文件。

#### 1.2 为单个实体类生成迁移文件

使用 `makemigrations <entity>` 命令为单个实体类生成迁移文件：

```bash
java -jar ruoyi-migration-3.9.1.jar makemigrations SysUser
```

执行后，会在 `migrations` 目录生成该实体类的迁移文件。

### 2. 执行迁移

使用 `migrate` 命令执行迁移文件，创建数据库表：

```bash
java -jar ruoyi-migration-3.9.1.jar migrate
```

执行后，会根据迁移文件自动创建数据库表结构。

## 迁移文件格式

迁移文件采用 JSON 格式存储，示例如下：

```json
{
  "name": "20260210133403_create_table_sysuser.json",
  "dependencies": [],
  "operations": [
    {
      "type": "create_table",
      "name": "sysuser",
      "columns": [
        {
          "name": "userId",
          "type": "Long",
          "null": true
        },
        {
          "name": "userName",
          "type": "String",
          "null": true
        }
      ]
    }
  ]
}
```

### 迁移文件字段说明

- **name**：迁移文件名称
- **dependencies**：依赖的迁移文件列表
- **operations**：迁移操作列表
  - **type**：操作类型，目前支持 `create_table`
  - **name**：表名
  - **columns**：字段列表
    - **name**：字段名
    - **type**：字段类型（Java 类型）
    - **null**：是否可空

## 技术实现细节

### 1. 实体类扫描

使用反射机制扫描指定包路径下的实体类，提取字段信息：

- 扫描 `com.ruoyi.common.core.domain.entity` 包下的所有类
- 递归扫描子包
- 提取每个类的字段名称、类型等信息

### 2. 迁移文件生成

根据实体类信息生成 JSON 格式的迁移文件：

- 为每个实体类生成一个迁移文件
- 自动生成时间戳作为迁移文件的前缀
- 记录表结构信息，包括字段名、类型、可空性等

### 3. 迁移文件执行

解析迁移文件并执行 SQL 语句：

- 解析 JSON 格式的迁移文件
- 根据迁移文件生成 `CREATE TABLE` SQL 语句
- 执行 SQL 语句，创建数据库表
- 自动创建数据库（如果不存在）

### 4. 类型映射

将 Java 类型映射为 SQL 类型：

| Java 类型 | SQL 类型    |
|----------|------------|
| String   | VARCHAR(255) |
| Integer  | INT        |
| Long     | BIGINT     |
| Double   | DOUBLE     |
| Float    | FLOAT      |
| Boolean  | BOOLEAN    |
| Date     | DATETIME   |
| 其他     | VARCHAR(255) |

## 示例

### 生成迁移文件

```bash
java -jar ruoyi-migration-3.9.1.jar makemigrations
```

输出：
```
Generating migration files...
Entity not found: com.ruoyi.system.domain.SysUser
Found 6 entities
Migration directory: D:\维护若依\RuoYi-Vue\migrations
Generating migration for entity: SysDept
Generating migration for entity: SysDictData
Generating migration for entity: SysDictType
Generating migration for entity: SysMenu
Generating migration for entity: SysRole
Generating migration for entity: SysUser
Migration files generated successfully!
```

### 执行迁移

```bash
java -jar ruoyi-migration-3.9.1.jar migrate
```

输出：
```
Executing migrations...
Extracted database name: ry-vue
Using base URL: jdbc:mysql://localhost:3306/
Database `ry-vue` checked/created successfully
Migrations executed successfully!
```

## 注意事项

1. **数据库连接**：确保数据库服务正在运行，且连接信息正确
2. **权限**：确保数据库用户有创建数据库和表的权限
3. **实体类**：实体类需要位于配置的扫描路径下
4. **迁移文件**：迁移文件会存储在配置的路径下，请勿手动修改
5. **多次执行**：`migrate` 命令支持多次执行，会自动跳过已执行的迁移文件

## 总结

ruoyi-migration 模块为若依框架提供了类似 Django 的数据库迁移功能，简化了数据库表结构的管理。通过简单的命令，开发者可以轻松地根据实体类生成数据库表结构，提高开发效率。