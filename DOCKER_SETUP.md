# 若依项目 Docker 环境配置说明

## 环境要求

- Docker Desktop (包含 Docker 和 Docker Compose)
- JDK >= 1.8 (推荐1.8版本)
- Maven >= 3.0
- Node >= 12

## 项目结构

```
RuoYi-Vue/
├── docker-compose.yml          # 基础服务配置（MySQL + Redis）
├── docker-compose.full.yml     # 完整配置（包含应用）
├── Dockerfile                  # 应用容器化配置
├── start-services.sh          # 启动脚本 (Mac/Linux)
├── start-services.bat         # 启动脚本 (Windows)
├── stop-services.sh           # 停止脚本 (Mac/Linux)
├── stop-services.bat          # 停止脚本 (Windows)
└── sql/                       # 数据库初始化脚本
```

## 快速开始

### 方式一：本地开发（推荐）

1. **启动依赖服务**
   ```bash
   # Mac/Linux
   ./start-services.sh
   
   # Windows
   start-services.bat
   ```

2. **在 IDE 中启动 Spring Boot 应用**
   - 运行 `RuoYiApplication.java`
   - 或使用 Maven: `mvn spring-boot:run`

3. **访问应用**
   - 应用地址: http://localhost:8080
   - Druid 监控: http://localhost:8080/druid (用户名: ruoyi, 密码: 123456)

### 方式二：完全容器化部署

1. **构建并启动所有服务**
   ```bash
   docker-compose -f docker-compose.full.yml up -d
   ```

2. **查看服务状态**
   ```bash
   docker-compose -f docker-compose.full.yml ps
   ```

## 服务配置

### MySQL 配置
- **端口**: 3306
- **用户名**: root
- **密码**: ziyoutuji
- **数据库**: ry-vue
- **字符集**: utf8mb4

### Redis 配置
- **端口**: 6379
- **密码**: 无
- **数据库**: 0

### 网络配置
- 所有服务运行在 `ruoyi-network` 网络中
- 服务间可以通过容器名互相访问

## 常用命令

### 启动服务
```bash
# 启动基础服务
docker-compose up -d

# 启动完整服务
docker-compose -f docker-compose.full.yml up -d
```

### 停止服务
```bash
# 停止基础服务
docker-compose down

# 停止完整服务
docker-compose -f docker-compose.full.yml down
```

### 查看日志
```bash
# 查看所有服务日志
docker-compose logs -f

# 查看特定服务日志
docker-compose logs -f mysql
docker-compose logs -f redis
```

### 进入容器
```bash
# 进入 MySQL 容器
docker exec -it ruoyi-mysql bash

# 进入 Redis 容器
docker exec -it ruoyi-redis sh
```

## 数据持久化

- **MySQL 数据**: 存储在 `mysql_data` 卷中
- **Redis 数据**: 存储在 `redis_data` 卷中
- **应用日志**: 映射到 `./logs` 目录

## 故障排除

### 1. 端口冲突
如果 3306 或 6379 端口被占用，修改 `docker-compose.yml` 中的端口映射：
```yaml
ports:
  - "3306:3306"  # 将 MySQL 映射到 3306 端口
  - "6380:6379"  # 将 Redis 映射到 6380 端口
```

### 2. 服务启动失败
```bash
# 查看服务状态
docker-compose ps

# 查看详细日志
docker-compose logs mysql
docker-compose logs redis
```

### 3. 数据库连接问题
确保 Spring Boot 配置中的数据库连接信息与 Docker 配置一致：
- 主机: localhost
- 端口: 3306
- 用户名: root
- 密码: ziyoutuji
- 数据库: ry-vue

## 开发建议

1. **本地开发**: 使用 `docker-compose.yml` 启动依赖服务，在 IDE 中运行应用
2. **生产部署**: 使用 `docker-compose.full.yml` 进行完全容器化部署
3. **数据备份**: 定期备份 `mysql_data` 卷中的数据
4. **日志管理**: 配置日志轮转，避免日志文件过大

## 注意事项

1. 首次启动时，MySQL 会自动执行 `sql/` 目录下的初始化脚本
2. 确保 `sql/` 目录下有正确的数据库初始化脚本
3. 生产环境请修改默认密码和配置
4. 建议定期更新 Docker 镜像版本
