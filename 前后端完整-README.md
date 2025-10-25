# 若依管理系统 - 前后端完整项目

## 项目概述

若依管理系统是一个基于 **Spring Boot** 和 **React** 构建的现代化企业级管理系统，采用前后端分离架构，提供完整的权限管理、系统监控、定时任务等核心功能。

### 技术架构
- **后端**: Spring Boot 2.5.15 + MyBatis + Spring Security + JWT
- **前端**: React 18.3.0 + TypeScript + UmiJS + Ant Design Pro
- **数据库**: MySQL 8.0+ + Redis 6.0+
- **构建工具**: Maven + npm/yarn

## 项目结构

```
RuoYi-Vue/
├── ruoyi-admin/              # 后端管理模块（Web服务入口）
├── ruoyi-common/             # 后端通用工具模块
├── ruoyi-framework/           # 后端框架核心模块
├── ruoyi-quartz/              # 后端定时任务模块
├── ruoyi-system/              # 后端系统业务模块
├── ruoyi-generator/           # 后端代码生成模块
├── react-ui/                  # 前端React应用
│   ├── src/                   # 前端源代码
│   ├── config/                # 前端配置文件
│   ├── public/                # 前端静态资源
│   └── package.json           # 前端依赖配置
├── pom.xml                    # 后端Maven配置
└── README.md                  # 项目说明文档
```

## 技术栈详解

### 后端技术栈

#### 核心框架
- **Spring Boot 2.5.15** - 企业级应用开发框架
- **Spring Security 5.7.12** - 安全认证和授权框架
- **Spring Framework 5.3.39** - 核心IoC容器和AOP框架
- **MyBatis** - 持久层ORM框架
- **Maven 3.6+** - 项目构建和依赖管理
- **JDK 1.8+** - Java开发环境

#### 数据库和连接池
- **MySQL 8.0+** - 关系型数据库
- **Druid 1.2.23** - 阿里巴巴数据库连接池
- **Redis** - 缓存数据库

#### 安全认证
- **JWT (JSON Web Token)** - 无状态身份验证
- **BCrypt** - 密码加密算法
- **Spring Security** - 安全框架

#### 其他核心依赖
- **PageHelper 1.4.7** - MyBatis分页插件
- **FastJSON2 2.0.57** - JSON处理库
- **Quartz** - 定时任务调度框架
- **Swagger 3.0.0** - API文档生成
- **Apache POI 4.1.2** - Excel文件处理
- **Kaptcha 2.3.3** - 验证码生成

### 前端技术栈

#### 核心框架
- **React 18.3.0** - 用户界面构建库
- **TypeScript 5.6.2** - 类型安全的 JavaScript 超集
- **UmiJS 4.2.9** - 企业级前端应用框架
- **Ant Design 5.21.1** - 企业级 UI 设计语言和组件库

#### 主要依赖
- **@ant-design/pro-components 2.7.19** - 高级组件库
- **@ant-design/icons 5.5.0** - 图标库
- **dayjs 1.11.13** - 轻量级日期处理库
- **lodash 4.17.21** - 实用工具库
- **classnames 2.5.1** - CSS 类名管理

#### 开发工具
- **Jest 29.7.0** - 测试框架
- **ESLint 9.11.0** - 代码检查工具
- **Prettier 3.3.0** - 代码格式化工具
- **Husky 9.1.3** - Git hooks 工具

## 核心功能模块

### 1. 系统管理 (System)
- **用户管理** - 用户信息的增删改查、角色分配
- **角色管理** - 角色权限配置、用户授权
- **菜单管理** - 系统菜单结构管理
- **部门管理** - 组织架构管理
- **岗位管理** - 岗位信息维护
- **字典管理** - 数据字典维护
- **参数设置** - 系统参数配置
- **通知公告** - 系统通知管理
- **日志管理** - 操作日志、登录日志

### 2. 系统监控 (Monitor)
- **在线用户** - 在线用户监控
- **定时任务** - 任务调度管理
- **数据监控** - 系统性能监控
- **服务监控** - 服务器状态监控
- **缓存监控** - 缓存数据管理
- **操作日志** - 系统操作记录

### 3. 系统工具 (Tool)
- **代码生成** - 自动生成 CRUD 代码
- **系统接口** - API 文档管理
- **表单构建** - 动态表单生成

### 4. 用户中心 (User)
- **个人中心** - 个人信息管理
- **个人设置** - 用户偏好设置
- **密码修改** - 密码安全设置

## 后端架构详解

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

### 核心模块功能

#### 1. ruoyi-admin (管理模块)
**功能**: Web服务入口，提供RESTful API接口

**主要组件**:
- `RuoYiApplication.java` - Spring Boot启动类
- `controller/` - 控制器层
  - `system/` - 系统管理控制器
  - `monitor/` - 系统监控控制器
  - `common/` - 通用控制器
  - `tool/` - 工具控制器

#### 2. ruoyi-common (通用工具模块)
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

#### 3. ruoyi-framework (框架核心模块)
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

#### 4. ruoyi-quartz (定时任务模块)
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

#### 5. ruoyi-system (系统业务模块)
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

## 前端架构详解

### 项目结构
```
react-ui/
├── config/                 # 配置文件目录
│   ├── config.ts          # 主配置文件
│   ├── defaultSettings.ts # 默认设置
│   ├── proxy.ts          # 代理配置
│   └── routes.ts         # 路由配置
├── mock/                  # Mock 数据
├── public/               # 静态资源
├── src/                  # 源代码目录
│   ├── components/       # 公共组件
│   ├── pages/           # 页面组件
│   │   ├── System/      # 系统管理模块
│   │   ├── Monitor/     # 系统监控模块
│   │   ├── Tool/        # 系统工具模块
│   │   └── User/        # 用户相关页面
│   ├── services/        # API 服务
│   ├── utils/           # 工具函数
│   ├── types/           # TypeScript 类型定义
│   ├── locales/         # 国际化文件
│   ├── hooks/           # 自定义 Hooks
│   ├── enums/           # 枚举定义
│   ├── app.tsx          # 应用入口配置
│   ├── global.tsx       # 全局配置
│   └── access.ts        # 权限控制
├── tests/               # 测试文件
├── package.json         # 项目依赖配置
├── tsconfig.json        # TypeScript 配置
└── jest.config.ts       # Jest 测试配置
```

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

## 开发环境搭建

### 环境要求

#### 后端环境
- **JDK 1.8+**
- **Maven 3.6+**
- **MySQL 8.0+**
- **Redis 6.0+**

#### 前端环境
- **Node.js >= 12.0.0**
- **npm 或 yarn 包管理器**

### 数据库配置

#### MySQL配置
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

#### Redis配置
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

### 启动步骤

#### 1. 后端启动
```bash
# 1. 导入数据库
source ry-vue.sql

# 2. 修改配置文件
# 修改数据库连接信息
# 修改Redis连接信息

# 3. 启动后端服务
# 方式一：Maven启动
mvn spring-boot:run

# 方式二：JAR包启动
mvn clean package
java -jar ruoyi-admin.jar
```

#### 2. 前端启动
```bash
# 1. 进入前端目录
cd react-ui

# 2. 安装依赖
npm install
# 或
yarn install

# 3. 启动开发服务器
# 开发环境（带 Mock 数据）
npm run start:dev

# 开发环境（无 Mock 数据）
npm run start:no-mock

# 测试环境
npm run start:test

# 预发布环境
npm run start:pre
```

#### 3. 访问系统
- **前端地址**: http://localhost:8000
- **后端地址**: http://localhost:8080
- **接口文档**: http://localhost:8080/swagger-ui.html
- **数据库监控**: http://localhost:8080/druid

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

### 后端配置

#### 应用配置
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

#### 安全配置
```yaml
# token配置
token:
  header: Authorization
  secret: abcdefghijklmnopqrstuvwxyz
  expireTime: 30
```

#### 数据库配置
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

### 前端配置

#### 代理配置
开发环境下的 API 代理配置在 `config/proxy.ts` 中：

```typescript
export default {
  dev: {
    '/api/': {
      target: 'http://localhost:8080',  // 后端服务地址
      changeOrigin: true,
      pathRewrite: { '^/api': '' },
    },
  },
};
```

#### 路由配置
路由配置在 `config/routes.ts` 中，支持：
- 动态路由
- 嵌套路由
- 权限控制
- 懒加载

#### 权限控制
权限控制通过 `src/access.ts` 实现：
- 基于角色的访问控制 (RBAC)
- 细粒度权限控制
- 动态菜单生成

## 部署指南

### 开发环境部署
1. 确保MySQL和Redis服务已启动
2. 导入数据库脚本
3. 修改配置文件
4. 启动后端服务
5. 启动前端服务

### 生产环境部署

#### 后端部署

##### 1. 打包部署
```bash
# 打包
mvn clean package -DskipTests

# 运行
java -jar ruoyi-admin.jar
```

##### 2. Docker部署
```dockerfile
FROM openjdk:8-jre-alpine
COPY ruoyi-admin.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app.jar"]
```

##### 3. 系统服务部署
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

#### 前端部署

##### 1. 构建项目
```bash
npm run build
```

##### 2. 部署到 Nginx
```nginx
server {
    listen 80;
    server_name your-domain.com;
    root /path/to/dist;
    index index.html;
    
    location / {
        try_files $uri $uri/ /index.html;
    }
    
    location /api/ {
        proxy_pass http://backend-server:8080/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

##### 3. Docker 部署
```bash
# 构建 Docker 镜像
npm run docker:build

# 运行容器
npm run docker:dev
```

## 开发命令

### 后端开发命令
```bash
# 启动开发服务器
mvn spring-boot:run

# 编译项目
mvn compile

# 运行测试
mvn test

# 打包项目
mvn clean package

# 清理项目
mvn clean
```

### 前端开发命令

#### 启动开发服务器
```bash
# 开发环境（带 Mock 数据）
npm run start:dev

# 开发环境（无 Mock 数据）
npm run start:no-mock

# 测试环境
npm run start:test

# 预发布环境
npm run start:pre
```

#### 构建和部署
```bash
# 构建生产版本
npm run build

# 预览构建结果
npm run preview

# 部署到 GitHub Pages
npm run deploy
```

#### 代码质量
```bash
# 代码检查
npm run lint

# 代码格式化
npm run prettier

# TypeScript 类型检查
npm run tsc
```

#### 测试
```bash
# 运行测试
npm run test

# 测试覆盖率
npm run test:coverage

# 更新测试快照
npm run test:update
```

## 性能优化

### 后端性能优化

#### 数据库优化
- 使用连接池（Druid）
- 合理设置连接池参数
- 添加数据库索引
- 使用分页查询

#### 缓存优化
- Redis缓存热点数据
- 合理设置缓存过期时间
- 使用缓存注解

#### JVM优化
```bash
# JVM参数
java -Xms512m -Xmx1024m -XX:+UseG1GC -jar ruoyi-admin.jar
```

### 前端性能优化

#### 代码分割
- 使用 React.lazy() 实现组件懒加载
- 路由级别的代码分割
- 第三方库按需加载

#### 缓存策略
- 使用 Service Worker 实现离线缓存
- 静态资源长期缓存
- API 请求缓存优化

#### 构建优化
- 使用 UmiJS 的 MFSU 功能
- Tree Shaking 去除无用代码
- 图片和资源压缩

## 安全配置

### 后端安全配置

#### 密码安全
- 使用BCrypt加密
- 密码复杂度验证
- 登录失败锁定

#### 接口安全
- JWT Token认证
- 接口权限控制
- 防XSS攻击
- 防SQL注入

#### 数据安全
- 数据权限控制
- 敏感数据脱敏
- 操作日志记录

### 前端安全配置

#### 权限控制
- 基于角色的访问控制 (RBAC)
- 细粒度权限控制
- 动态菜单生成

#### 数据安全
- 敏感信息加密
- 防XSS攻击
- 输入验证

## 代码规范

### 后端代码规范
- 遵循阿里巴巴Java开发手册
- 使用统一的代码格式化工具
- 完善的注释和文档
- 单元测试覆盖

### 前端代码规范

#### TypeScript 规范
- 使用严格的 TypeScript 配置
- 所有组件必须定义类型接口
- 使用 ESLint 和 Prettier 保证代码质量

#### 组件规范
- 使用函数式组件和 Hooks
- 组件文件使用 PascalCase 命名
- 每个组件必须有对应的类型定义

#### 样式规范
- 使用 CSS Modules 或 styled-components
- 遵循 Ant Design 设计规范
- 支持主题切换和响应式设计

## 国际化

项目支持多语言，当前支持：
- 中文简体 (zh-CN)
- 中文繁体 (zh-TW)  
- 英文 (en-US)

语言文件位于 `src/locales/` 目录下。

## 常见问题

### 1. 后端启动失败
- 检查JDK版本（需要1.8+）
- 检查数据库连接
- 检查Redis连接
- 查看启动日志

### 2. 前端启动失败
- 检查 Node.js 版本是否符合要求
- 清除 node_modules 重新安装依赖
- 检查端口是否被占用

### 3. 数据库连接失败
- 检查数据库服务状态
- 验证连接参数
- 检查防火墙设置

### 4. Redis连接失败
- 检查Redis服务状态
- 验证连接参数
- 检查网络连通性

### 5. 权限问题
- 检查用户角色权限
- 验证菜单权限配置
- 查看操作日志

### 6. 构建失败
- 检查 TypeScript 类型错误
- 确保所有依赖已正确安装
- 检查环境变量配置

## 扩展开发

### 添加新模块
1. 创建新的Maven模块（后端）
2. 配置模块依赖
3. 添加业务代码
4. 配置数据库表
5. 创建对应的前端页面

### 自定义权限
1. 实现自定义权限注解
2. 配置权限拦截器
3. 添加权限验证逻辑
4. 前端权限控制配置

### 集成第三方服务
1. 添加依赖配置
2. 创建服务类
3. 配置相关参数
4. 前端集成调用

## 版本历史

- **v3.9.0** - 当前版本
  - 升级Spring Boot到2.5.15
  - 升级React到18.3.0
  - 优化安全配置
  - 增强监控功能
  - 完善前后端集成

## 许可证

本项目基于 MIT 许可证开源。

## 技术支持

如有问题或建议，请通过以下方式联系：
- 提交Issue
- 技术交流群
- 官方文档

---

**注意**: 本项目为若依管理系统的完整前后端解决方案，需要同时部署后端服务和前端应用。请确保前后端版本匹配，并按照正确的顺序启动服务。
