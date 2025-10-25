#!/bin/bash

# 若依前端项目部署脚本
# 适用于从 macOS 部署到阿里云 Alibaba Cloud Linux
# 作者: 系统生成
# 日期: $(date +%Y-%m-%d)

set -e  # 遇到错误立即退出

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# 配置变量 - 请根据实际情况修改
REMOTE_HOST="47.95.33.13"  # 阿里云服务器IP地址
REMOTE_USER="app"  # 远程用户名
REMOTE_PORT="22"  # SSH端口，默认22

# 路径配置说明：
# REMOTE_PATH: 远程部署路径 - 用于临时存储和备份文件的工作目录
# NGINX_WEB_ROOT: Nginx网站根目录 - 实际对外提供服务的目录
REMOTE_PATH="/home/app/ruoyi-frontend"  # 远程部署路径（工作目录）
LOCAL_DIST_PATH="../dist"  # 本地dist目录路径
NGINX_CONFIG_PATH="/www/server/panel/vhost/nginx/ruoyi-frontend.conf"  # Nginx配置文件路径
NGINX_WEB_ROOT="/www/server/nginx/html/ruoyi-frontend"  # Nginx网站根目录（服务目录）

# 检查远程环境
check_remote_environment() {
    echo -e "${BLUE}检查远程环境...${NC}"
    
    ssh -p $REMOTE_PORT $REMOTE_USER@$REMOTE_HOST << EOF
        echo "检查远程环境..."
        
        # 检查必要工具
        echo "检查必要工具..."
        if command -v tar &> /dev/null; then
            echo "✓ tar 已安装"
        else
            echo "✗ tar 未安装，请安装: sudo yum install tar"
            exit 1
        fi
        
        if command -v nginx &> /dev/null; then
            echo "✓ nginx 已安装"
        else
            echo "✗ nginx 未安装，请安装: sudo yum install nginx"
            exit 1
        fi
        
        # 检查工作目录
        if [ -d "$REMOTE_PATH" ]; then
            echo "✓ 工作目录存在: $REMOTE_PATH"
        else
            echo "创建工作目录: $REMOTE_PATH"
            mkdir -p "$REMOTE_PATH"
        fi
        
        # 检查并创建Nginx目录
        if [ ! -d "$NGINX_WEB_ROOT" ]; then
            echo "创建Nginx目录: $NGINX_WEB_ROOT"
            sudo mkdir -p "$NGINX_WEB_ROOT"
            sudo chown -R app:users "$NGINX_WEB_ROOT"
        else
            echo "✓ Nginx目录存在: $NGINX_WEB_ROOT"
        fi
        
        # 检查Nginx配置目录
        NGINX_CONFIG_DIR=\$(dirname "$NGINX_CONFIG_PATH")
        if [ ! -d "\$NGINX_CONFIG_DIR" ]; then
            echo "创建Nginx配置目录: \$NGINX_CONFIG_DIR"
            sudo mkdir -p "\$NGINX_CONFIG_DIR"
            sudo chown -R app:users "\$NGINX_CONFIG_DIR"
        else
            echo "✓ Nginx配置目录存在: \$NGINX_CONFIG_DIR"
        fi
        
        # 检查sudo权限
        if sudo -n true 2>/dev/null; then
            echo "✓ sudo权限正常"
        else
            echo "✗ sudo权限异常，请配置无密码sudo权限"
            echo "请执行: sudo visudo"
            echo "添加: app ALL=(ALL) NOPASSWD: ALL"
            exit 1
        fi
EOF
}

# 检查必要参数
check_requirements() {
    echo -e "${BLUE}检查部署环境...${NC}"
    
    # 检查本地dist目录是否存在
    if [ ! -d "$LOCAL_DIST_PATH" ]; then
        echo -e "${RED}错误: 本地dist目录不存在: $LOCAL_DIST_PATH${NC}"
        echo "请先执行 npm run build 构建项目"
        exit 1
    fi
    
    # 检查远程主机配置
    if [ -z "$REMOTE_HOST" ]; then
        echo -e "${RED}错误: 请设置 REMOTE_HOST 变量${NC}"
        echo "请编辑脚本文件，设置阿里云服务器IP地址"
        exit 1
    fi
    
    # 检查SSH连接
    echo -e "${YELLOW}测试SSH连接...${NC}"
    if ! ssh -p $REMOTE_PORT -o ConnectTimeout=10 $REMOTE_USER@$REMOTE_HOST "echo 'SSH连接成功'" 2>/dev/null; then
        echo -e "${RED}错误: 无法连接到远程服务器 $REMOTE_HOST${NC}"
        echo "请检查:"
        echo "1. 服务器IP地址是否正确"
        echo "2. SSH服务是否正常运行"
        echo "3. 用户权限是否正确"
        echo "4. 防火墙设置"
        exit 1
    fi
    
    # 检查远程环境
    check_remote_environment
    
    echo -e "${GREEN}环境检查通过${NC}"
}

# 创建远程目录结构
setup_remote_directories() {
    echo -e "${BLUE}设置远程目录结构...${NC}"
    
    ssh -p $REMOTE_PORT $REMOTE_USER@$REMOTE_HOST << EOF
        # 创建部署目录（用户目录下不需要sudo）
        mkdir -p $REMOTE_PATH
        mkdir -p $REMOTE_PATH/backup
        mkdir -p $REMOTE_PATH/backup/\$(date +%Y%m%d_%H%M%S)
        
        # 确保Nginx目录存在
        if [ ! -d "$NGINX_WEB_ROOT" ]; then
            echo "创建Nginx目录: $NGINX_WEB_ROOT"
            sudo mkdir -p "$NGINX_WEB_ROOT"
            sudo chown -R app:users "$NGINX_WEB_ROOT"
        fi
        
        echo "远程目录结构创建完成"
EOF
}

# 上传文件到远程服务器
upload_files() {
    echo -e "${BLUE}开始上传文件...${NC}"
    
    # 检查本地rsync是否可用
    if command -v rsync &> /dev/null; then
        echo -e "${YELLOW}检查远程rsync支持...${NC}"
        # 检查远程服务器是否支持rsync
        if ssh -p $REMOTE_PORT $REMOTE_USER@$REMOTE_HOST "command -v rsync" &> /dev/null; then
            echo -e "${YELLOW}使用 rsync 上传文件...${NC}"
            rsync -avz --delete -e "ssh -p $REMOTE_PORT" \
                --exclude='*.log' \
                --exclude='node_modules' \
                --exclude='.git' \
                --exclude='backup' \
                $LOCAL_DIST_PATH/ $REMOTE_USER@$REMOTE_HOST:$REMOTE_PATH/
        else
            echo -e "${YELLOW}远程服务器不支持rsync，使用scp方式...${NC}"
            upload_with_scp
        fi
    else
        echo -e "${YELLOW}本地不支持rsync，使用scp方式...${NC}"
        upload_with_scp
    fi
    
    echo -e "${GREEN}文件上传完成${NC}"
}

# 使用scp方式上传文件
upload_with_scp() {
    echo -e "${YELLOW}使用 scp 上传文件...${NC}"
    
    # 创建临时压缩包
    TEMP_ARCHIVE="/tmp/ruoyi-frontend-$(date +%s).tar.gz"
    echo "创建压缩包: $TEMP_ARCHIVE"
    
    # 检查dist目录是否存在
    if [ ! -d "$LOCAL_DIST_PATH" ]; then
        echo -e "${RED}错误: 本地dist目录不存在: $LOCAL_DIST_PATH${NC}"
        exit 1
    fi
    
    # 创建压缩包
    if tar -czf $TEMP_ARCHIVE -C $LOCAL_DIST_PATH .; then
        echo "压缩包创建成功"
    else
        echo -e "${RED}压缩包创建失败${NC}"
        exit 1
    fi
    
    # 上传压缩包
    echo "上传压缩包到远程服务器..."
    if scp -P $REMOTE_PORT $TEMP_ARCHIVE $REMOTE_USER@$REMOTE_HOST:$REMOTE_PATH/; then
        echo "压缩包上传成功"
    else
        echo -e "${RED}压缩包上传失败${NC}"
        rm -f $TEMP_ARCHIVE
        exit 1
    fi
    
    # 远程解压
    echo "在远程服务器解压文件..."
    ssh -p $REMOTE_PORT $REMOTE_USER@$REMOTE_HOST << EOF
        cd $REMOTE_PATH
        if tar -xzf $(basename $TEMP_ARCHIVE); then
            echo "文件解压成功"
            rm $(basename $TEMP_ARCHIVE)
            echo "临时文件清理完成"
        else
            echo "文件解压失败"
            exit 1
        fi
EOF
    
    # 删除本地临时文件
    rm -f $TEMP_ARCHIVE
    echo "本地临时文件清理完成"
}

# 配置Nginx
configure_nginx() {
    echo -e "${BLUE}配置Nginx...${NC}"
    
    # 使用独立的Nginx配置文件
    if [ -f "nginx.conf" ]; then
        echo -e "${YELLOW}使用独立的nginx.conf配置文件...${NC}"
        cp nginx.conf /tmp/ruoyi-frontend.conf
    else
        echo -e "${YELLOW}生成默认Nginx配置...${NC}"
        # 生成Nginx配置文件
        cat > /tmp/ruoyi-frontend.conf << EOF
# 若依前端项目 Nginx 配置 - 简化版
server {
    listen 80;
    server_name _;
    
    # 网站根目录
    root $NGINX_WEB_ROOT;
    index index.html;
    
    # 日志配置
    access_log /www/wwwlogs/ruoyi-frontend.access.log;
    error_log /www/wwwlogs/ruoyi-frontend.error.log;
    
    # API 代理配置 - 将 /api/ 请求转发到后端
    location /api/ {
        proxy_pass http://127.0.0.1:8080;
        proxy_set_header Host \$host;
        proxy_set_header X-Real-IP \$remote_addr;
        proxy_set_header X-Forwarded-For \$proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto \$scheme;
    }
    
    # 前端路由处理 - 所有路由都返回 index.html（支持React Router）
    location / {
        try_files \$uri \$uri/ /index.html;
    }
}
EOF
    fi
    
    # 上传Nginx配置文件
    scp -P $REMOTE_PORT /tmp/ruoyi-frontend.conf $REMOTE_USER@$REMOTE_HOST:/tmp/
    
    # 在远程服务器配置Nginx
    ssh -p $REMOTE_PORT $REMOTE_USER@$REMOTE_HOST << EOF
        # 备份现有配置
        if [ -f $NGINX_CONFIG_PATH ]; then
            cp $NGINX_CONFIG_PATH $NGINX_CONFIG_PATH.backup.\$(date +%Y%m%d_%H%M%S)
        fi
        
        # 复制新配置
        sudo cp /tmp/ruoyi-frontend.conf $NGINX_CONFIG_PATH
        echo "Nginx配置文件已更新"
        
        # 测试Nginx配置
        if sudo nginx -t 2>/dev/null; then
            echo "Nginx配置测试通过"
        else
            echo "Nginx配置测试失败，请检查配置文件"
        fi
EOF
    
    # 清理临时文件
    rm /tmp/ruoyi-frontend.conf
}

# 部署文件到Nginx目录
deploy_to_nginx() {
    echo -e "${BLUE}部署文件到Nginx目录...${NC}"
    
    ssh -p $REMOTE_PORT $REMOTE_USER@$REMOTE_HOST << EOF
        echo "开始部署文件到Nginx目录..."
        
        # 备份现有文件
        if [ -d "$NGINX_WEB_ROOT" ] && [ "\$(ls -A $NGINX_WEB_ROOT 2>/dev/null)" ]; then
            echo "备份现有文件..."
            BACKUP_DIR="$REMOTE_PATH/backup/\$(date +%Y%m%d_%H%M%S)"
            mkdir -p "\$BACKUP_DIR"
            cp -r $NGINX_WEB_ROOT/* "\$BACKUP_DIR/" 2>/dev/null || true
            echo "备份完成: \$BACKUP_DIR"
        fi
        
        # 清空Nginx目录
        echo "清空Nginx目录..."
        sudo rm -rf $NGINX_WEB_ROOT/* 2>/dev/null || true
        
        # 复制文件到Nginx目录
        echo "复制文件到Nginx目录..."
        
        # 检查源文件是否存在
        if [ ! -f "$REMOTE_PATH/index.html" ]; then
            echo "错误: 源文件不存在，请检查上传是否成功"
            exit 1
        fi
        
        # 复制所有文件（排除backup目录）
        echo "复制HTML文件..."
        sudo cp $REMOTE_PATH/*.html $NGINX_WEB_ROOT/ 2>/dev/null || true
        
        echo "复制静态资源..."
        if [ -d "$REMOTE_PATH/static" ]; then
            sudo cp -r $REMOTE_PATH/static $NGINX_WEB_ROOT/
        fi
        
        if [ -d "$REMOTE_PATH/assets" ]; then
            sudo cp -r $REMOTE_PATH/assets $NGINX_WEB_ROOT/
        fi
        
        # 复制其他必要文件
        for file in $REMOTE_PATH/*; do
            if [ -f "\$file" ] && [[ "\$file" != *"backup"* ]]; then
                sudo cp "\$file" $NGINX_WEB_ROOT/ 2>/dev/null || true
            fi
        done
        
        # 验证关键文件是否存在
        if [ ! -f "$NGINX_WEB_ROOT/index.html" ]; then
            echo "错误: index.html文件不存在，部署失败"
            exit 1
        fi
        
        # 设置权限
        echo "设置文件权限..."
        sudo chown -R app:users $NGINX_WEB_ROOT
        sudo chmod -R 755 $NGINX_WEB_ROOT
        
        echo "文件部署完成"
        echo "部署的文件:"
        ls -la $NGINX_WEB_ROOT/
EOF
}

# 重启Nginx服务
restart_nginx() {
    echo -e "${BLUE}重启Nginx服务...${NC}"
    
    ssh -p $REMOTE_PORT $REMOTE_USER@$REMOTE_HOST << EOF
        # 尝试重新加载Nginx配置
        if sudo systemctl reload nginx 2>/dev/null; then
            echo "Nginx配置重新加载成功"
        else
            echo "Nginx配置重新加载失败，尝试重启服务"
            if sudo systemctl restart nginx 2>/dev/null; then
                echo "Nginx服务重启成功"
            else
                echo "Nginx服务重启失败，请检查配置"
            fi
        fi
        
        # 检查Nginx状态
        if sudo systemctl is-active --quiet nginx 2>/dev/null; then
            echo "Nginx服务运行正常"
        else
            echo "Nginx服务状态异常，请检查: sudo systemctl status nginx"
        fi
EOF
}

# 验证部署
verify_deployment() {
    echo -e "${BLUE}验证部署结果...${NC}"
    
    # 检查文件是否存在
    ssh -p $REMOTE_PORT $REMOTE_USER@$REMOTE_HOST << EOF
        if [ -f "$NGINX_WEB_ROOT/index.html" ]; then
            echo "前端文件部署成功"
        else
            echo "前端文件部署失败"
            exit 1
        fi
EOF
    
    # 测试HTTP访问
    echo -e "${YELLOW}测试HTTP访问...${NC}"
    if curl -s -o /dev/null -w "%{http_code}" http://$REMOTE_HOST | grep -q "200"; then
        echo -e "${GREEN}HTTP访问测试成功${NC}"
    else
        echo -e "${YELLOW}HTTP访问测试失败，请检查防火墙和Nginx配置${NC}"
    fi
}

# 显示部署信息
show_deployment_info() {
    echo -e "${GREEN}========================================${NC}"
    echo -e "${GREEN}部署完成！${NC}"
    echo -e "${GREEN}========================================${NC}"
    echo -e "${BLUE}访问地址: http://$REMOTE_HOST${NC}"
    echo -e "${BLUE}部署路径: $NGINX_WEB_ROOT${NC}"
    echo -e "${BLUE}配置文件: $NGINX_CONFIG_PATH${NC}"
    echo -e "${BLUE}日志文件: /www/wwwlogs/ruoyi-frontend-*.log${NC}"
    echo ""
    echo -e "${YELLOW}注意事项:${NC}"
    echo "1. 请确保后端服务运行在 127.0.0.1:8080"
    echo "2. 如需HTTPS，请配置SSL证书"
    echo "3. 请根据实际域名修改server_name"
    echo "4. 建议配置防火墙规则"
    echo ""
    echo -e "${YELLOW}权限配置建议:${NC}"
    echo "如果遇到权限问题，请执行以下命令:"
    echo "1. 为app用户添加sudo权限:"
    echo "   sudo usermod -aG sudo app"
    echo "2. 创建Nginx目录并设置权限:"
    echo "   sudo mkdir -p $NGINX_WEB_ROOT"
    echo "   sudo chown -R app:users $NGINX_WEB_ROOT"
    echo "3. 设置Nginx配置目录权限:"
    echo "   sudo chown -R app:users $(dirname $NGINX_CONFIG_PATH)"
    echo "4. 重启Nginx服务:"
    echo "   sudo systemctl restart nginx"
}

# 主函数
main() {
    echo -e "${GREEN}开始部署若依前端项目...${NC}"
    echo -e "${GREEN}========================================${NC}"
    
    check_requirements
    setup_remote_directories
    upload_files
    configure_nginx
    deploy_to_nginx
    restart_nginx
    verify_deployment
    show_deployment_info
    
    echo -e "${GREEN}部署完成！${NC}"
}

# 错误处理
trap 'echo -e "${RED}部署过程中发生错误，请检查日志${NC}"; exit 1' ERR

# 执行主函数
main "$@"
