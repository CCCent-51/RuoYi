@echo off
chcp 65001 >nul

REM 若依项目 Docker 服务停止脚本 (Windows)

echo 🛑 停止若依项目依赖服务...

REM 停止服务
docker-compose down

echo ✅ 服务已停止
pause
