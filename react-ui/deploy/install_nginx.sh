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
  # Alibaba Cloud Linux 基于 CentOS/RHEL，优先使用 yum
  if command -v dnf >/dev/null 2>&1; then
    dnf install -y nginx
  else
    # 对于 Alibaba Cloud Linux，确保 EPEL 仓库可用
    yum install -y epel-release || true
    # 如果 EPEL 不可用，尝试使用阿里云镜像源
    if ! yum list nginx >/dev/null 2>&1; then
      echo "[INFO] 尝试使用阿里云镜像源安装 nginx..."
      yum install -y nginx || {
        echo "[WARN] 标准仓库无 nginx，尝试编译安装..."
        install_nginx_from_source
        return
      }
    else
      yum install -y nginx
    fi
  fi
  systemctl enable nginx
}

install_nginx_from_source() {
  echo "[INFO] 从源码编译安装 Nginx..."
  # 安装编译依赖
  yum groupinstall -y "Development Tools"
  yum install -y pcre-devel zlib-devel openssl-devel
  
  # 下载并编译 Nginx
  cd /tmp
  wget http://nginx.org/download/nginx-1.20.2.tar.gz
  tar -xzf nginx-1.20.2.tar.gz
  cd nginx-1.20.2
  
  ./configure --prefix=/etc/nginx --sbin-path=/usr/sbin/nginx --conf-path=/etc/nginx/nginx.conf \
    --error-log-path=/var/log/nginx/error.log --http-log-path=/var/log/nginx/access.log \
    --pid-path=/var/run/nginx.pid --lock-path=/var/run/nginx.lock \
    --http-client-body-temp-path=/var/cache/nginx/client_temp \
    --http-proxy-temp-path=/var/cache/nginx/proxy_temp \
    --http-fastcgi-temp-path=/var/cache/nginx/fastcgi_temp \
    --http-uwsgi-temp-path=/var/cache/nginx/uwsgi_temp \
    --http-scgi-temp-path=/var/cache/nginx/scgi_temp \
    --user=nginx --group=nginx --with-http_ssl_module --with-http_realip_module \
    --with-http_addition_module --with-http_sub_module --with-http_dav_module \
    --with-http_flv_module --with-http_mp4_module --with-http_gunzip_module \
    --with-http_gzip_static_module --with-http_random_index_module \
    --with-http_secure_link_module --with-http_stub_status_module \
    --with-http_auth_request_module --with-threads --with-stream \
    --with-stream_ssl_module --with-http_slice_module --with-file-aio \
    --with-http_v2_module
  
  make && make install
  
  # 创建 nginx 用户和必要的目录
  useradd -r -s /sbin/nologin nginx 2>/dev/null || true
  mkdir -p /var/cache/nginx /var/log/nginx
  chown -R nginx:nginx /var/cache/nginx /var/log/nginx
  
  # 创建 systemd 服务文件
  cat > /etc/systemd/system/nginx.service << 'EOF'
[Unit]
Description=The nginx HTTP and reverse proxy server
After=network.target remote-fs.target nss-lookup.target

[Service]
Type=forking
PIDFile=/var/run/nginx.pid
ExecStartPre=/usr/sbin/nginx -t
ExecStart=/usr/sbin/nginx
ExecReload=/bin/kill -s HUP $MAINPID
KillSignal=SIGQUIT
TimeoutStopSec=5
KillMode=process
PrivateTmp=true

[Install]
WantedBy=multi-user.target
EOF
  
  systemctl daemon-reload
  systemctl enable nginx
}

if [[ "$OS_ID" == "ubuntu" || "$OS_ID" == "debian" || "$OS_LIKE" == *"debian"* ]]; then
  install_nginx_debian
elif [[ "$OS_ID" == "centos" || "$OS_ID" == "rhel" || "$OS_ID" == "alinux" || "$OS_LIKE" == *"rhel"* || "$OS_LIKE" == *"fedora"* ]]; then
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

# 创建 app 用户（用于部署应用）
if ! id app >/dev/null 2>&1; then
  echo "[INFO] 创建 app 用户..."
  useradd -r -g users -s /bin/bash -d /home/app -m app 2>/dev/null || true
else
  echo "[INFO] app 用户已存在"
fi

# 创建部署目录并设置权限
echo "[INFO] 创建部署目录并设置权限..."
mkdir -p /srv/ruoyi-web/releases
chown -R app:users /srv/ruoyi-web

# 关闭默认站点（如果存在）
if [[ -f "$NGINX_DEFAULT_CONF" ]]; then
  mv "$NGINX_DEFAULT_CONF" "$NGINX_DEFAULT_CONF.disabled" || true
fi

nginx -t
systemctl restart nginx

echo "[OK] Nginx 安装并已启动。可在 /etc/nginx/conf.d 放置站点配置后 reload。"




