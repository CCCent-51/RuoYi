@echo off
chcp 65001 >nul

REM 若依项目 Docker 服务启动脚本 (Windows)
REM 用于启动 MySQL 和 Redis 服务

echo 🚀 启动若依项目依赖服务...

REM 检查 Docker 是否运行
docker info >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ Docker 未运行，请先启动 Docker Desktop
    pause
    exit /b 1
)

REM 停止并删除已存在的容器
echo 🧹 清理已存在的容器...
docker-compose down

REM 启动服务
echo 🐳 启动 MySQL 和 Redis 服务...
docker-compose up -d

REM 等待服务启动
echo ⏳ 等待服务启动...
timeout /t 10 /nobreak >nul

REM 检查服务状态
echo 🔍 检查服务状态...
docker-compose ps

echo.
echo 🎉 服务启动完成！
echo 📊 服务信息：
echo    - MySQL: localhost:3306 (用户名: root, 密码: ziyoutuji, 数据库: ry-vue)
echo    - Redis: localhost:6379
echo    - Druid 监控: http://localhost:8080/druid (用户名: ruoyi, 密码: 123456)
echo.
echo 💡 现在可以在 IDE 中启动 Spring Boot 应用了！
pause
