#!/usr/bin/env bash
set -euo pipefail

# 说明：
#  - 建议使用 root 用户安装 Nginx（绑定 80/443 低位端口、写入 /etc/nginx 需要 root 权限）。
#  - 安装后，Nginx master 进程由 root 启动，worker 进程以非特权用户运行（默认 nginx 或 www-data）。
#  - 应用静态文件目录建议为 /srv/ruoyi-web（归属 app 用户），Nginx 仅读取静态文件。

NGINX_CONF_DIR="/etc/nginx"
NGINX_DEFAULT_CONF="/etc/nginx/conf.d/default.conf"

if [[ "$EUID" -ne 0 ]]; then
  echo "[ERROR] 请使用 root 运行本脚本：sudo bash install_nginx.sh"
  exit 1
fi

echo "[INFO] 检测发行版..."
OS_ID="$(. /etc/os-release && echo "$ID")"
OS_LIKE="$(. /etc/os-release && echo "$ID_LIKE")"
echo "[INFO] ID=$OS_ID, ID_LIKE=$OS_LIKE"

install_nginx_debian() {
  apt-get update -y
  apt-get install -y nginx
  systemctl enable nginx
}

install_nginx_rhel() {
  if command -v dnf >/dev/null 2>&1; then
    dnf install -y nginx
  else
    yum install -y epel-release || true
    yum install -y nginx
  fi
  systemctl enable nginx
}

if [[ "$OS_ID" == "ubuntu" || "$OS_ID" == "debian" || "$OS_LIKE" == *"debian"* ]]; then
  install_nginx_debian
elif [[ "$OS_ID" == "centos" || "$OS_ID" == "rhel" || "$OS_LIKE" == *"rhel"* || "$OS_LIKE" == *"fedora"* ]]; then
  install_nginx_rhel
else
  echo "[WARN] 未识别的系统，尝试使用通用方式安装 nginx"
  if command -v apt-get >/dev/null 2>&1; then
    install_nginx_debian
  elif command -v yum >/dev/null 2>&1 || command -v dnf >/dev/null 2>&1; then
    install_nginx_rhel
  else
    echo "[ERROR] 未找到可用的包管理器，请手动安装 Nginx。"
    exit 1
  fi
fi

mkdir -p "$NGINX_CONF_DIR/conf.d"

# 关闭默认站点（如果存在）
if [[ -f "$NGINX_DEFAULT_CONF" ]]; then
  mv "$NGINX_DEFAULT_CONF" "$NGINX_DEFAULT_CONF.disabled" || true
fi

nginx -t
systemctl restart nginx

echo "[OK] Nginx 安装并已启动。可在 /etc/nginx/conf.d 放置站点配置后 reload。"




