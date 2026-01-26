#!/usr/bin/env bash
#
# deploy_frontend.sh
# 简介：在本地对 `react-ui` 前端工程进行打包（npm run build），将构建输出打包为压缩包，
#       并上传到远程服务器（先 scp 到 /tmp，再在远程使用 cp 将文件放到目标目录）。
#
# 使用说明：
#   - 把脚本放在 `react-ui` 目录下（已放置于仓库根的 react-ui 目录）。
#   - 可通过环境变量覆盖远程用户：REMOTE_USER 或直接编辑脚本。
#   - 运行：./deploy_frontend.sh
#
# 目标路径（远程）：/opt/dockerMount/frontend/package
# 服务器 IP：172.23.220.59
# 打包文件命名示例：front-package-2026年01月26日.tar.gz

set -euo pipefail

# --- 可配置项 ---
# 远程服务器信息（默认远程用户设为 root，可通过环境变量 REMOTE_USER 覆盖）
REMOTE_IP="${REMOTE_IP:-47.95.33.13}"
REMOTE_USER="${REMOTE_USER:-root}"
REMOTE_TMP_DIR="/tmp"
REMOTE_FINAL_DIR="${REMOTE_FINAL_DIR:-/opt/dockerMount/frontend/package}"
# 构建命令已写死为 npm run build（避免 set -u 引发未定义变量错误）
BUILD_DIR="${BUILD_DIR:-dist}"

## --- internal ---
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

echo "当前目录: $SCRIPT_DIR"
echo "开始构建前端（执行：npm run build）..."

# 构建
npm run build

# 检查构建产物
if [ ! -d "$BUILD_DIR" ]; then
  echo "错误：构建产物目录不存在：$BUILD_DIR"
  exit 1
fi

# 生成压缩包名
DATE_STR="$(date +'%Y年%m月%d日')"
ARCHIVE_NAME="front-package-${DATE_STR}.tar.gz"
ARCHIVE_PATH="${SCRIPT_DIR}/${ARCHIVE_NAME}"

echo "打包目录 '$BUILD_DIR' -> $ARCHIVE_PATH"
tar -czf "$ARCHIVE_PATH" -C "$BUILD_DIR" .

## 上传（使用 scp 直接上传到远程目标目录）
SSH_OPTS="-o ConnectTimeout=30"
echo "在远程创建目标目录（如果不存在）： ${REMOTE_USER}@${REMOTE_IP}:${REMOTE_FINAL_DIR}"
ssh $SSH_OPTS "${REMOTE_USER}@${REMOTE_IP}" "mkdir -p '${REMOTE_FINAL_DIR}'" || true

echo "通过 scp 上传压缩包到 ${REMOTE_USER}@${REMOTE_IP}:${REMOTE_FINAL_DIR}/${ARCHIVE_NAME} ..."
scp "$ARCHIVE_PATH" "${REMOTE_USER}@${REMOTE_IP}:${REMOTE_FINAL_DIR}/"

echo "设置远程文件权限为 644"
ssh $SSH_OPTS "${REMOTE_USER}@${REMOTE_IP}" "chmod 644 '${REMOTE_FINAL_DIR}/${ARCHIVE_NAME}' && echo '已将 ${ARCHIVE_NAME} 复制到 ${REMOTE_FINAL_DIR}'"

echo "部署完成：${REMOTE_IP}:${REMOTE_FINAL_DIR}/${ARCHIVE_NAME}"
echo "本地压缩包路径：${ARCHIVE_PATH}"

exit 0


