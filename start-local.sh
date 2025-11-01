#!/bin/bash

# 本地开发启动脚本
# 使用本地环境变量配置文件（即：env.local文件）启动后端服务
# 注意：该脚本只启动后端spring boot服务。在启动该服务之前，需要先启动mysql和redis服务（即：start-mysql-and-redis-local.sh脚本）。

# 获取脚本所在目录的绝对路径
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
cd "$SCRIPT_DIR"

# 检查 env.local 文件是否存在
if [ ! -f "env.local" ]; then
    echo "❌ 错误: env.local 文件不存在"
    echo "请先创建 env.local 文件并配置本地开发环境变量"
    exit 1
fi

# 加载本地环境变量
echo "📋 加载本地环境变量..."
source env.local

# 显示配置信息
echo "🔧 当前配置:"
echo "   MySQL: ${MYSQL_HOST:-localhost}:${MYSQL_PORT:-3306}"
echo "   数据库: ${MYSQL_DATABASE:-ry-vue}"
echo "   用户名: ${MYSQL_USERNAME:-root}"
echo "   Redis: ${REDIS_HOST:-localhost}:${REDIS_PORT:-6379}"
echo ""

# 验证环境变量是否已设置
if [ -z "$MYSQL_HOST" ] || [ -z "$MYSQL_PORT" ] || [ -z "$MYSQL_DATABASE" ] || [ -z "$MYSQL_USERNAME" ] || [ -z "$MYSQL_PASSWORD" ]; then
    echo "⚠️  警告: 部分 MySQL 环境变量未设置，将使用配置文件中的默认值"
fi
if [ -z "$REDIS_HOST" ] || [ -z "$REDIS_PORT" ]; then
    echo "⚠️  警告: 部分 Redis 环境变量未设置，将使用配置文件中的默认值"
fi
echo ""

# 检查 Java 环境
if ! command -v java &> /dev/null; then
    echo "❌ 错误: 未找到 Java 环境，请先安装 JDK"
    exit 1
fi

# 检查 Maven 环境
if ! command -v mvn &> /dev/null; then
    echo "❌ 错误: 未找到 Maven 环境，请先安装 Maven"
    exit 1
fi

# 进入 ruoyi-admin 目录
cd ruoyi-admin

# 每次启动都重新编译
echo "📦 开始编译项目..."
mvn clean package -DskipTests
if [ $? -ne 0 ]; then
    echo "❌ 编译失败，请检查错误信息"
    exit 1
fi
echo "✅ 编译成功"

# 启动应用
echo "🚀 启动后端服务..."
echo ""

# 设置 JVM 参数
JVM_OPTS="-Xms512m -Xmx1024m -XX:MetaspaceSize=128m -XX:MaxMetaspaceSize=512m -XX:+HeapDumpOnOutOfMemoryError"

# 使用环境变量启动 Spring Boot 应用
java $JVM_OPTS -jar target/ruoyi-admin.jar

