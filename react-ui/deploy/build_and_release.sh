#!/usr/bin/env bash
set -euo pipefail

# 一键构建并发布到远程
# 先在本机/CI 安装依赖并构建，再调用 release.sh 完成上传与原子切换

PROJECT_ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$PROJECT_ROOT"

echo "[INFO] 当前工作目录: $(pwd)"
echo "[INFO] 检查 package.json..."
if [[ ! -f "package.json" ]]; then
  echo "[ERROR] 未找到 package.json，请确保在正确的项目目录中运行此脚本"
  exit 1
fi

echo "[INFO] 安装依赖并构建..."
if command -v npm >/dev/null 2>&1; then
  echo "[INFO] 执行 npm ci..."
  npm ci
  echo "[INFO] 执行 npm run build..."
  npm run build
  
  # 检查构建结果
  if [[ ! -d "dist" ]]; then
    echo "[ERROR] 构建失败，未找到 dist 目录"
    exit 1
  fi
  echo "[INFO] 构建成功，dist 目录已生成"
else
  echo "[ERROR] 未检测到 npm，请在 Node 环境中运行。"
  exit 1
fi

cd "$PROJECT_ROOT/deploy"
bash release.sh "$@"

echo "[OK] 构建并发布完成。"




