# 若依管理系统后端项目

## 项目概述

若依管理系统后端是基于 **Spring Boot 2.5.15** 构建的企业级管理系统后端服务，采用 **Maven** 多模块架构设计，提供完整的权限管理、系统监控、定时任务等核心功能。

## 技术栈

### 核心框架
- **Spring Boot 2.5.15** - 企业级应用开发框架
- **Spring Security 5.7.12** - 安全认证和授权框架
- **Spring Framework 5.3.39** - 核心IoC容器和AOP框架
- **MyBatis** - 持久层ORM框架
- **Maven 3.6+** - 项目构建和依赖管理
- **JDK 1.8+** - jdk版本

### 数据库和连接池
- **MySQL 8.0+** - 关系型数据库
- **Druid 1.2.23** - 阿里巴巴数据库连接池
- **Redis** - 缓存数据库

### 安全认证
- **JWT (JSON Web Token)** - 无状态身份验证
- **BCrypt** - 密码加密算法
- **Spring Security** - 安全框架

### 其他核心依赖
- **PageHelper 1.4.7** - MyBatis分页插件
- **FastJSON2 2.0.57** - JSON处理库
- **Quartz** - 定时任务调度框架
- **Swagger 3.0.0** - API文档生成
- **Apache POI 4.1.2** - Excel文件处理
- **Kaptcha 2.3.3** - 验证码生成

## 项目架构

### 模块结构
```
ruoyi/
├── ruoyi-admin/          # 管理模块（Web服务入口）
├── ruoyi-common/         # 通用工具模块
├── ruoyi-framework/      # 框架核心模块
├── ruoyi-quartz/         # 定时任务模块
├── ruoyi-system/         # 系统业务模块
└── ruoyi-generator/      # 代码生成模块
```

### 模块依赖关系
```
ruoyi-admin (Web入口)
├── ruoyi-framework (框架核心)
│   ├── ruoyi-system (系统业务)
│   └── ruoyi-common (通用工具)
├── ruoyi-quartz (定时任务)
│   └── ruoyi-common (通用工具)
└── ruoyi-generator (代码生成)
    └── ruoyi-common (通用工具)
```

## 核心模块详解

### 1. ruoyi-admin (管理模块)
**功能**: Web服务入口，提供RESTful API接口

**主要组件**:
- `RuoYiApplication.java` - Spring Boot启动类
- `controller/` - 控制器层
  - `system/` - 系统管理控制器
  - `monitor/` - 系统监控控制器
  - `common/` - 通用控制器
  - `tool/` - 工具控制器

**核心功能**:
- 用户认证和授权
- 系统管理接口
- 监控数据接口
- 文件上传下载
- 验证码生成

### 2. ruoyi-common (通用工具模块)
**功能**: 提供通用工具类、常量定义、异常处理等

**主要组件**:
- `annotation/` - 自定义注解
  - `@Log` - 操作日志记录
  - `@DataScope` - 数据权限控制
  - `@Excel` - Excel导入导出
  - `@RepeatSubmit` - 防重复提交
- `core/` - 核心组件
  - `controller/BaseController.java` - 基础控制器
  - `domain/` - 实体类和响应对象
  - `redis/RedisCache.java` - Redis缓存操作
- `utils/` - 工具类
  - `StringUtils.java` - 字符串工具
  - `DateUtils.java` - 日期工具
  - `SecurityUtils.java` - 安全工具
  - `file/` - 文件处理工具
- `exception/` - 异常处理
- `filter/` - 过滤器

### 3. ruoyi-framework (框架核心模块)
**功能**: 框架核心配置、安全认证、数据源配置等

**主要组件**:
- `config/` - 配置类
  - `SecurityConfig.java` - Spring Security配置
  - `DruidConfig.java` - 数据源配置
  - `RedisConfig.java` - Redis配置
  - `MyBatisConfig.java` - MyBatis配置
- `security/` - 安全相关
  - `filter/JwtAuthenticationTokenFilter.java` - JWT过滤器
  - `handle/` - 认证失败处理
- `web/service/` - Web服务
  - `SysLoginService.java` - 登录服务
  - `TokenService.java` - Token服务
  - `PermissionService.java` - 权限服务
- `aspectj/` - AOP切面
  - `LogAspect.java` - 日志切面
  - `DataScopeAspect.java` - 数据权限切面

### 4. ruoyi-quartz (定时任务模块)
**功能**: 基于Quartz的定时任务调度管理

**主要组件**:
- `domain/` - 实体类
  - `SysJob.java` - 定时任务实体
  - `SysJobLog.java` - 任务日志实体
- `service/` - 服务层
  - `ISysJobService.java` - 任务服务接口
  - `ISysJobLogService.java` - 日志服务接口
- `util/` - 工具类
  - `ScheduleUtils.java` - 调度工具
  - `AbstractQuartzJob.java` - 抽象任务类
  - `CronUtils.java` - Cron表达式工具
- `task/RyTask.java` - 示例任务

**核心功能**:
- 定时任务管理（增删改查）
- 任务执行监控
- 任务日志记录
- Cron表达式验证

### 5. ruoyi-system (系统业务模块)
**功能**: 系统核心业务逻辑实现

**主要组件**:
- `domain/` - 实体类
  - `SysUser.java` - 用户实体
  - `SysRole.java` - 角色实体
  - `SysMenu.java` - 菜单实体
  - `SysDept.java` - 部门实体
  - `SysConfig.java` - 参数配置实体
- `mapper/` - 数据访问层
  - `SysUserMapper.java` - 用户数据访问
  - `SysRoleMapper.java` - 角色数据访问
  - `SysMenuMapper.java` - 菜单数据访问
- `service/` - 业务逻辑层
  - `ISysUserService.java` - 用户服务
  - `ISysRoleService.java` - 角色服务
  - `ISysMenuService.java` - 菜单服务

**核心功能**:
- 用户管理（增删改查、角色分配）
- 角色管理（权限配置）
- 菜单管理（动态菜单）
- 部门管理（组织架构）
- 字典管理（数据字典）
- 参数配置（系统参数）
- 操作日志（审计日志）
- 登录日志（登录记录）

## 核心功能特性

### 1. 权限管理
- **RBAC权限模型** - 基于角色的访问控制
- **JWT无状态认证** - 支持分布式部署
- **数据权限控制** - 支持部门数据权限
- **菜单权限控制** - 动态菜单生成
- **按钮权限控制** - 细粒度权限控制

### 2. 系统监控
- **在线用户监控** - 实时在线用户管理
- **服务器监控** - CPU、内存、磁盘监控
- **缓存监控** - Redis缓存状态监控
- **操作日志** - 用户操作审计
- **登录日志** - 登录行为记录

### 3. 定时任务
- **任务管理** - 任务的增删改查
- **任务调度** - 基于Cron表达式的调度
- **任务监控** - 任务执行状态监控
- **任务日志** - 任务执行日志记录
- **并发控制** - 支持任务并发控制

### 4. 数据管理
- **分页查询** - 基于PageHelper的分页
- **数据导入导出** - Excel文件处理
- **数据权限** - 基于部门的数据权限
- **数据字典** - 系统字典管理
- **参数配置** - 系统参数管理

## 开发指南

### 环境要求
- **JDK 1.8+**
- **Maven 3.6+**
- **MySQL 8.0+**
- **Redis 6.0+**

### 数据库配置
```yaml
# application-druid.yml
spring:
  datasource:
    type: com.alibaba.druid.pool.DruidDataSource
    driverClassName: com.mysql.cj.jdbc.Driver
    druid:
      master:
        url: jdbc:mysql://localhost:3306/ry-vue?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8
        username: root
        password: root
```

### Redis配置
```yaml
# application.yml
spring:
  redis:
    host: localhost
    port: 6379
    database: 0
    password: 
    timeout: 10s
```

## IP地址库更新说明

### 文件位置
- 默认位置（随 jar 打包）：`classpath:/ip2region/ip2region.xdb`（可将文件放在 `ruoyi-system/src/main/resources/ip2region/ip2region.xdb` 后打包）
- 外部覆盖（推荐线上使用）：通过配置 `ruoyi.ip2region.db-path` 指定外部绝对路径。例如：`/opt/ruoyi/config/ip2region/ip2region.xdb`
- 官方ip库文件下载目录：https://github.com/lionsoul2014/ip2region/tree/master/data/

### 启动与更新流程
1. 启动时，服务会按照优先级加载 ip2region 数据库：首先尝试读取 `ruoyi.ip2region.db-path` 指定的外部文件；若未配置或文件不存在，则回退到 classpath 下的 `ip2region/ip2region.xdb`。
2. 若需更新数据库文件，请将新的 `ip2region.xdb` 覆盖到外部路径（如果使用外部覆盖方式），然后重启服务使新文件生效。
3. 启动日志会记录加载来源与路径，运维可通过日志确认是否加载成功。

### 返回值规范（接口约定）
- 返回类型：若解析成功，返回字符串数组 `["省","市"]`；若匹配不到、为国外 IP、私网、IPv6 或解析异常，返回空（示例：`Optional.empty()`）。
- 规范化规则：省名末尾的“省”和市名末尾的“市”会被去掉以保持统一（例如 `广东省` -> `广东`、`深圳市` -> `深圳`），**区** 字样保留不做去除。

### 注意事项
- 如果采用直接运行 fat-jar 的方式，classpath 中的资源被打包进 jar；替换源码目录下的 `src/main/resources` 文件对运行中的 jar 无效。推荐线上部署时使用外部覆盖路径并在替换后重启服务。
- 初次上线可将 xdb 放到 `ruoyi-system/src/main/resources/ip2region` 以方便打包；后续建议通过外部路径管理并配置 `ruoyi.ip2region.db-path`。


### 启动步骤
1. **导入数据库**
   ```sql
   -- 执行SQL脚本
   source ry-vue.sql
   ```

2. **修改配置**
   ```yaml
   # 修改数据库连接信息
   # 修改Redis连接信息
   ```

3. **启动应用**
   ```bash
   # 方式一：Maven启动
   mvn spring-boot:run
   
   # 方式二：JAR包启动
   mvn clean package
   java -jar ruoyi-admin.jar
   ```

4. **访问系统**
   - 系统地址: http://localhost:8080
   - 接口文档: http://localhost:8080/swagger-ui.html
   - 数据库监控: http://localhost:8080/druid

## IP2Region 使用与运维说明

本项目使用官方 ip2region Java 绑定库进行 IP 到省市的离线解析，支持 IPv4 与 IPv6 双协议并发查询，默认采用全内存 `BufferCache` 策略以满足高性能需求。

配置（`ruoyi-system/src/main/resources/application-ip2region.yml` 或通过 `ruoyi.ip2region` 前缀）：
- `ruoyi.ip2region.db-path-v4`：可选，外部 v4 xdb 文件绝对路径（优先使用），示例：`/opt/ruoyi/ip2region/ip2region_v4.xdb`
- `ruoyi.ip2region.db-path-v6`：可选，外部 v6 xdb 文件绝对路径（优先使用）
- 若外部路径未配置或文件不存在，服务会回退到 classpath 下的 `ip2region/ip2region_v4.xdb` 与 `ip2region/ip2region_v6.xdb`（v4 为必需，v6 可选）

启动行为：
- 服务启动时会优先使用外部路径创建 `Config`（`BufferCache`，`setSearchers(20)`），若外部文件不可用则使用 classpath 中的 xdb（以 InputStream 方式加载）。
- 如果 v4 xdb 找不到或无法读取，服务将记录 error 并抛出异常中断启动（ip2region 为必须依赖）。
- v6 为可选：若未提供或加载失败，v6 查询将不可用但不会阻塞 v4 启动。

查询接口约定：
- 内部接口 `Ip2RegionService.resolveProvinceCity(String ip)` 返回 `Optional<String[]>`，成功示例：`["广东","深圳"]`（省/市尾缀已去掉，区保留）。
- 私网 IP（例如 172.16.0.0/12、10.0.0.0/8、192.168.0.0/16）与无法解析的 IP 返回空（Optional.empty()）。

运维与更新：
- 首次上线可将 `ip2region_v4.xdb`、`ip2region_v6.xdb` 放到 `ruoyi-system/src/main/resources/ip2region/` 随 jar 打包；线上推荐放到外部路径并配置 `ruoyi.ip2region.db-path-v4` / `db-path-v6`，替换文件后重启服务生效。
- 启动日志会记录加载来源与路径，例如：
  - `Ip2RegionService.init# v4 使用 classpath xdb 初始化`
  - `Ip2RegionService.init# v6 使用 classpath xdb 初始化`
  - `Ip2RegionService.init# Ip2Region 服务初始化成功`

排查建议：
- 若解析异常或失败，请检查启动日志中 `Ip2RegionService.*#` 前缀的中文日志（包含入参 IP 与失败原因）。
- 可使用单元测试 `ruoyi-system/src/test/java/com/ruoyi/system/ip2region/Ip2RegionServiceTest.java` 中的示例 IP 验证解析效果。

### 默认账号
- **管理员**: admin / admin123
- **普通用户**: ry / admin123

## API接口文档

### 认证接口
- `POST /login` - 用户登录
- `POST /logout` - 用户登出
- `GET /getInfo` - 获取用户信息
- `GET /getRouters` - 获取路由信息

### 系统管理接口
- `GET /system/user/list` - 用户列表
- `POST /system/user` - 新增用户
- `PUT /system/user` - 修改用户
- `DELETE /system/user/{userId}` - 删除用户

### 监控接口
- `GET /monitor/online/list` - 在线用户
- `GET /monitor/server` - 服务器信息
- `GET /monitor/cache` - 缓存信息

## 配置说明

### 应用配置
```yaml
# 项目相关配置
ruoyi:
  name: RuoYi
  version: 3.9.0
  copyrightYear: 2025
  profile: ${UPLOAD_PATH:./uploadPath}
  addressEnabled: false
  captchaType: math
```

### 安全配置
```yaml
# token配置
token:
  header: Authorization
  secret: abcdefghijklmnopqrstuvwxyz
  expireTime: 30
```

### 数据库配置
```yaml
# 数据源配置
spring:
  datasource:
    druid:
      initialSize: 5
      minIdle: 10
      maxActive: 20
      maxWait: 60000
      validationQuery: SELECT 1 FROM DUAL
```

## 部署指南

### 开发环境部署
1. 确保MySQL和Redis服务已启动
2. 导入数据库脚本
3. 修改配置文件
4. 启动应用

### 生产环境部署

#### 1. 打包部署
```bash
# 打包
mvn clean package -DskipTests

# 运行
java -jar ruoyi-admin.jar
```

#### 2. Docker部署
```dockerfile
FROM openjdk:8-jre-alpine
COPY ruoyi-admin.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app.jar"]
```

#### 3. 系统服务部署
```bash
# 创建服务文件
sudo vim /etc/systemd/system/ruoyi.service

# 配置服务
[Unit]
Description=RuoYi Service
After=network.target

[Service]
Type=simple
User=ruoyi
ExecStart=/usr/bin/java -jar /opt/ruoyi/ruoyi-admin.jar
Restart=always

[Install]
WantedBy=multi-user.target
```

## 性能优化

### 数据库优化
- 使用连接池（Druid）
- 合理设置连接池参数
- 添加数据库索引
- 使用分页查询

### 缓存优化
- Redis缓存热点数据
- 合理设置缓存过期时间
- 使用缓存注解

### JVM优化
```bash
# JVM参数
java -Xms512m -Xmx1024m -XX:+UseG1GC -jar ruoyi-admin.jar
```

## 安全配置

### 密码安全
- 使用BCrypt加密
- 密码复杂度验证
- 登录失败锁定

### 接口安全
- JWT Token认证
- 接口权限控制
- 防XSS攻击
- 防SQL注入

### 数据安全
- 数据权限控制
- 敏感数据脱敏
- 操作日志记录

## 常见问题

### 1. 启动失败
- 检查JDK版本（需要1.8+）
- 检查数据库连接
- 检查Redis连接
- 查看启动日志

### 2. 数据库连接失败
- 检查数据库服务状态
- 验证连接参数
- 检查防火墙设置

### 3. Redis连接失败
- 检查Redis服务状态
- 验证连接参数
- 检查网络连通性

### 4. 权限问题
- 检查用户角色权限
- 验证菜单权限配置
- 查看操作日志

## 扩展开发

### 添加新模块
1. 创建新的Maven模块
2. 配置模块依赖
3. 添加业务代码
4. 配置数据库表

### 自定义权限
1. 实现自定义权限注解
2. 配置权限拦截器
3. 添加权限验证逻辑

### 集成第三方服务
1. 添加依赖配置
2. 创建服务类
3. 配置相关参数

## 版本历史

- **v3.9.0** - 当前版本
  - 升级Spring Boot到2.5.15
  - 优化安全配置
  - 增强监控功能

## 许可证

本项目基于 MIT 许可证开源。

## 技术支持

如有问题或建议，请通过以下方式联系：
- 提交Issue
- 技术交流群
- 官方文档

---

**注意**: 本项目为若依管理系统的一部分，需要配合前端项目使用。请确保前后端版本匹配。
