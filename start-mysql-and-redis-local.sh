#!/bin/bash

# 若依项目 Docker 服务启动脚本，用于本地启动 MySQL 和 Redis 服务

echo "🚀 启动若依项目依赖服务..."

# 检查 Docker 是否运行
if ! docker info > /dev/null 2>&1; then
    echo "❌ Docker 未运行，请先启动 Docker Desktop"
    exit 1
fi

# 停止并删除已存在的容器
echo "🧹 清理已存在的容器..."
docker-compose down

# 启动服务
echo "🐳 启动 MySQL 和 Redis 服务..."
docker-compose up -d

# 等待服务启动
echo "⏳ 等待服务启动..."
sleep 10

# 检查服务状态
echo "🔍 检查服务状态..."
docker-compose ps

# 检查 MySQL 连接
echo "🔍 检查 MySQL 连接..."
if docker exec ruoyi-mysql mysqladmin ping -h localhost --silent; then
    echo "✅ MySQL 服务启动成功"
else
    echo "❌ MySQL 服务启动失败"
fi

# 检查 Redis 连接
echo "🔍 检查 Redis 连接..."
if docker exec ruoyi-redis redis-cli ping | grep -q PONG; then
    echo "✅ Redis 服务启动成功"
else
    echo "❌ Redis 服务启动失败"
fi

echo ""
echo "🎉 服务启动完成！"
echo "📊 服务信息："
echo "   - MySQL: ${DB_HOST:-localhost}:${DB_PORT:-3306} (用户名: ${DB_USERNAME:-root}, 密码: ${DB_PASSWORD:-******}, 数据库: ry-vue)"
echo "   - Redis: ${REDIS_HOST:-localhost}:${REDIS_PORT:-6379}"
echo "   - Druid 监控: http://localhost:8080/druid (用户名: ruoyi, 密码: 123456)"
echo ""
echo "💡 现在可以在 IDE 中启动 Spring Boot 应用了！"
