#!/usr/bin/env bash
set -euo pipefail

# 用法：在本地或 CI 中执行，将 dist 目录通过 rsync/ssh 发布到远程机器并原子切换
# 依赖：本机已构建 dist，且可免密 ssh 到远端（或使用 SSH 密码代理器）

REMOTE_HOST="47.95.33.13"
REMOTE_USER="app"
REMOTE_BASE_DIR="/srv/ruoyi-web"
RELEASE_DIR_NAME="$(date +%Y%m%d%H%M%S)"
REMOTE_RELEASE_DIR="$REMOTE_BASE_DIR/releases/$RELEASE_DIR_NAME"
REMOTE_CURRENT_LINK="$REMOTE_BASE_DIR/current"
NGINX_CONF_REMOTE="/etc/nginx/conf.d/ruoyi.conf"
LOCAL_NGINX_CONF_DIR="$(cd "$(dirname "$0")" && pwd)"

usage() {
  echo "Usage: $0 [--host <ip>] [--user <user>] [--only-upload]"
  exit 1
}

ONLY_UPLOAD=false
while [[ $# -gt 0 ]]; do
  case "$1" in
    --host)
      REMOTE_HOST="$2"; shift 2 ;;
    --user)
      REMOTE_USER="$2"; shift 2 ;;
    --only-upload)
      ONLY_UPLOAD=true; shift ;;
    *) usage ;;
  esac
done

if [[ ! -d "dist" ]]; then
  echo "[ERROR] 本地未找到 dist 目录，请先执行构建：npm ci && npm run build"
  exit 1
fi

echo "[INFO] 上传构建产物到 $REMOTE_USER@$REMOTE_HOST:$REMOTE_RELEASE_DIR ..."
ssh -o StrictHostKeyChecking=no "$REMOTE_USER@$REMOTE_HOST" "mkdir -p '$REMOTE_RELEASE_DIR' '$REMOTE_BASE_DIR/releases'"
rsync -az --delete dist/ "$REMOTE_USER@$REMOTE_HOST:$REMOTE_RELEASE_DIR/"

if $ONLY_UPLOAD; then
  echo "[INFO] 仅上传完成。"
  exit 0
fi

echo "[INFO] 配置 Nginx 与原子切换..."
scp -o StrictHostKeyChecking=no "$LOCAL_NGINX_CONF_DIR/nginx.ruoyi.conf" "root@$REMOTE_HOST:$NGINX_CONF_REMOTE"

ssh -o StrictHostKeyChecking=no root@"$REMOTE_HOST" bash -s <<EOF
set -euo pipefail
ln -sfn "$REMOTE_RELEASE_DIR" "$REMOTE_CURRENT_LINK"
nginx -t
systemctl reload nginx || systemctl restart nginx
EOF

echo "[OK] 发布完成。当前版本：$RELEASE_DIR_NAME"

cat <<TIPS
回滚：
  1) ssh root@$REMOTE_HOST 'ls -1 $REMOTE_BASE_DIR/releases' 查看可用版本
  2) 选择一个旧版本并执行：
     ssh root@$REMOTE_HOST "ln -sfn $REMOTE_BASE_DIR/releases/<old> $REMOTE_CURRENT_LINK && nginx -s reload"
TIPS




