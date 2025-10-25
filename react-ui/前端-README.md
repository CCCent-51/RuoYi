# 若依管理系统前端项目

## 项目概述

本项目是基于 **Ant Design Pro** 和 **UmiJS** 构建的现代化企业级管理系统前端应用，采用 React + TypeScript 技术栈，为若依管理系统提供完整的前端解决方案。

## 技术栈

### 核心框架
- **React 18.3.0** - 用户界面构建库
- **TypeScript 5.6.2** - 类型安全的 JavaScript 超集
- **UmiJS 4.2.9** - 企业级前端应用框架
- **Ant Design 5.21.1** - 企业级 UI 设计语言和组件库

### 主要依赖
- **@ant-design/pro-components 2.7.19** - 高级组件库
- **@ant-design/icons 5.5.0** - 图标库
- **dayjs 1.11.13** - 轻量级日期处理库
- **lodash 4.17.21** - 实用工具库
- **classnames 2.5.1** - CSS 类名管理

### 开发工具
- **Jest 29.7.0** - 测试框架
- **ESLint 9.11.0** - 代码检查工具
- **Prettier 3.3.0** - 代码格式化工具
- **Husky 9.1.3** - Git hooks 工具

## 项目结构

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

## 功能模块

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

## 开发指南

### 环境要求
- Node.js >= 12.0.0
- npm 或 yarn 包管理器

### 安装依赖
```bash
npm install
# 或
yarn install
```

### 开发命令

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

### 开发配置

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
1. 确保后端服务已启动（默认端口 8080）
2. 执行 `npm run start:dev`
3. 访问 `http://localhost:8000`

### 生产环境部署

#### 1. 构建项目
```bash
npm run build
```

#### 2. 部署到 Nginx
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

#### 3. Docker 部署
```bash
# 构建 Docker 镜像
npm run docker:build

# 运行容器
npm run docker:dev
```

## 代码规范

### TypeScript 规范
- 使用严格的 TypeScript 配置
- 所有组件必须定义类型接口
- 使用 ESLint 和 Prettier 保证代码质量

### 组件规范
- 使用函数式组件和 Hooks
- 组件文件使用 PascalCase 命名
- 每个组件必须有对应的类型定义

### 样式规范
- 使用 CSS Modules 或 styled-components
- 遵循 Ant Design 设计规范
- 支持主题切换和响应式设计

## 国际化

项目支持多语言，当前支持：
- 中文简体 (zh-CN)
- 中文繁体 (zh-TW)  
- 英文 (en-US)

语言文件位于 `src/locales/` 目录下。

## 性能优化

### 代码分割
- 使用 React.lazy() 实现组件懒加载
- 路由级别的代码分割
- 第三方库按需加载

### 缓存策略
- 使用 Service Worker 实现离线缓存
- 静态资源长期缓存
- API 请求缓存优化

### 构建优化
- 使用 UmiJS 的 MFSU 功能
- Tree Shaking 去除无用代码
- 图片和资源压缩

## 常见问题

### 1. 开发环境启动失败
- 检查 Node.js 版本是否符合要求
- 清除 node_modules 重新安装依赖
- 检查端口是否被占用

### 2. 构建失败
- 检查 TypeScript 类型错误
- 确保所有依赖已正确安装
- 检查环境变量配置

### 3. 权限问题
- 检查用户角色和权限配置
- 确认后端权限接口正常
- 查看浏览器控制台错误信息

## 贡献指南

1. Fork 项目
2. 创建功能分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 创建 Pull Request

## 许可证

本项目基于 MIT 许可证开源。

## 联系方式

如有问题或建议，请通过以下方式联系：
- 提交 Issue
- 发送邮件
- 技术交流群

---

**注意**: 本项目为若依管理系统的一部分，需要配合后端服务使用。请确保后端服务正常运行后再启动前端应用。
