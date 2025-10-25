# RuoYi 前端（react-ui）生产部署指南 - 方案一 Nginx

## 账户与权限
- Nginx 安装与管理应使用 root：
  - 绑定 80/443 低位端口、写入 `/etc/nginx`、管理 `systemd` 服务均需 root 权限。
  - 安装后 Nginx master 进程以 root 运行，worker 进程以非特权用户（nginx/www-data）运行，符合安全最佳实践。
- 应用静态目录（`/srv/ruoyi-web`）归属 `app` 用户：
  - 由 CI/本地以 `app` 身份上传构建产物，Nginx 仅读取该目录。

## 目录规划
- `/srv/ruoyi-web/releases/<timestamp>`：版本目录（只读）
- `/srv/ruoyi-web/current`：指向当前版本的符号链接
- `/etc/nginx/conf.d/ruoyi.conf`：站点配置

## 一次性准备（首次部署）
1. 在目标机（47.95.33.13）安装 Nginx（用 root）：
   ```bash
   sudo bash react-ui/deploy/install_nginx.sh
   ```
   **注意**：对于 Alibaba Cloud Linux，脚本会自动：
   - 优先使用 yum 包管理器安装
   - 如果标准仓库无 nginx，会尝试从源码编译安装
   - 自动创建必要的用户和目录结构
2. 创建发布目录并赋权（root 执行）：
   ```bash
   mkdir -p /srv/ruoyi-web/releases
   chown -R app:users /srv/ruoyi-web
   ```
3. 配置后端 API 地址：编辑 `react-ui/deploy/nginx.ruoyi.conf` 将 `proxy_pass` 指向后端（默认为 `127.0.0.1:8080`）。

## 构建与发布
1. 本地或 CI 构建：
   ```bash
   cd react-ui
   npm ci
   npm run build
   ```
2. 发布到远程并原子切换：
   ```bash
   cd react-ui/deploy
   bash release.sh --host 47.95.33.13 --user app
   ```
   - 该脚本会：
     - 上传 `dist/` 到 `/srv/ruoyi-web/releases/<timestamp>`
     - 将 `nginx.ruoyi.conf` 安装到 `/etc/nginx/conf.d/ruoyi.conf`
     - 更新 `/srv/ruoyi-web/current` 指向新版本并重载 Nginx

## 一键构建并发布（可选）
- 直接执行：
  ```bash
  cd react-ui/deploy
  bash build_and_release.sh --host 47.95.33.13 --user app
  ```

## 回滚
- 查看版本：
  ```bash
  ssh root@47.95.33.13 'ls -1 /srv/ruoyi-web/releases'
  ```
- 切回旧版本：
  ```bash
  ssh root@47.95.33.13 "ln -sfn /srv/ruoyi-web/releases/<old> /srv/ruoyi-web/current && nginx -s reload"
  ```

## Nginx 关键配置说明
- SPA 路由回退：`try_files $uri $uri/ /index.html;`
- 缓存策略：
  - `index.html`：no-cache 确保新发布立即生效
  - 带 hash 的 `js/css`：一年长缓存，配合文件名变更
- 安全与压缩：开启 `gzip` 与基础安全响应头

## 常见问题
- 403/权限：确保 `/srv/ruoyi-web` 对 Nginx worker 可读（通常无需更改，默认即可）
- 502/后端不可达：检查 `proxy_pass` 地址与后端服务状态
- 刷新 404：确认 `location / { try_files ... /index.html; }` 已生效

### Alibaba Cloud Linux 特殊问题
- **Nginx 安装失败**：如果 yum 安装失败，脚本会自动尝试从源码编译安装
- **EPEL 仓库问题**：如果 EPEL 不可用，脚本会尝试使用阿里云镜像源
- **权限问题**：确保以 root 用户运行安装脚本
- **服务启动失败**：检查防火墙设置，确保 80/443 端口开放

#### 诊断工具
如果遇到问题，可以运行诊断脚本：
```bash
bash react-ui/deploy/diagnose_alibaba_linux.sh
```
该脚本会检查：
- 系统信息和包管理器状态
- EPEL 仓库可用性
- Nginx 安装和服务状态
- 防火墙和网络连通性
- 目录权限设置

---

如需改为域名与 HTTPS，可为 Nginx 增加 `server_name` 与 TLS 证书（Let's Encrypt/自签）配置。


