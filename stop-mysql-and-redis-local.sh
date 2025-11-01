#!/bin/bash

# 若依项目 Docker 服务停止脚本，只停止 MySQL 和 Redis 服务

echo "🛑 停止若依项目依赖服务..."

# 停止服务
docker-compose down

echo "✅ 服务已停止"
