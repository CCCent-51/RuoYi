#!/usr/bin/env bash
set -euo pipefail

# 一键构建并发布到远程
# 先在本机/CI 安装依赖并构建，再调用 release.sh 完成上传与原子切换

PROJECT_ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$PROJECT_ROOT"

echo "[INFO] 安装依赖并构建..."
if command -v npm >/dev/null 2>&1; then
  npm ci
  npm run build
else
  echo "[ERROR] 未检测到 npm，请在 Node 环境中运行。"
  exit 1
fi

cd "$PROJECT_ROOT/deploy"
bash release.sh "$@"

echo "[OK] 构建并发布完成。"




