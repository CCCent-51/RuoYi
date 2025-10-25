#!/bin/bash

# Alibaba Cloud Linux 诊断脚本
# 用于检查系统环境和 Nginx 安装状态

set -e

echo "=== Alibaba Cloud Linux 系统诊断 ==="
echo "时间: $(date)"
echo

# 检查系统信息
echo "1. 系统信息:"
if [[ -f /etc/os-release ]]; then
    echo "   OS: $(grep PRETTY_NAME /etc/os-release | cut -d'"' -f2)"
    echo "   ID: $(grep ^ID= /etc/os-release | cut -d'=' -f2)"
    echo "   VERSION: $(grep VERSION_ID /etc/os-release | cut -d'=' -f2)"
else
    echo "   无法读取系统信息"
fi
echo

# 检查包管理器
echo "2. 包管理器状态:"
if command -v yum >/dev/null 2>&1; then
    echo "   ✓ yum 可用"
    echo "   版本: $(yum --version | head -1)"
else
    echo "   ✗ yum 不可用"
fi

if command -v dnf >/dev/null 2>&1; then
    echo "   ✓ dnf 可用"
else
    echo "   ✗ dnf 不可用"
fi
echo

# 检查 EPEL 仓库
echo "3. EPEL 仓库状态:"
if yum repolist enabled | grep -q epel; then
    echo "   ✓ EPEL 仓库已启用"
else
    echo "   ✗ EPEL 仓库未启用"
    echo "   建议运行: yum install -y epel-release"
fi
echo

# 检查 Nginx 安装状态
echo "4. Nginx 状态:"
if command -v nginx >/dev/null 2>&1; then
    echo "   ✓ Nginx 已安装"
    echo "   版本: $(nginx -v 2>&1)"
    echo "   路径: $(which nginx)"
    
    # 检查服务状态
    if systemctl is-active nginx >/dev/null 2>&1; then
        echo "   服务状态: 运行中"
    else
        echo "   服务状态: 未运行"
    fi
else
    echo "   ✗ Nginx 未安装"
fi
echo

# 检查防火墙
echo "5. 防火墙状态:"
if command -v firewall-cmd >/dev/null 2>&1; then
    if firewall-cmd --state >/dev/null 2>&1; then
        echo "   ✓ firewalld 运行中"
        if firewall-cmd --query-port=80/tcp >/dev/null 2>&1; then
            echo "   端口 80: 开放"
        else
            echo "   端口 80: 未开放 (需要: firewall-cmd --add-port=80/tcp --permanent)"
        fi
    else
        echo "   ✗ firewalld 未运行"
    fi
else
    echo "   未检测到 firewalld"
fi
echo

# 检查用户和组
echo "6. 用户和组检查:"
if id app >/dev/null 2>&1; then
    echo "   ✓ app 用户存在"
    echo "   用户信息: $(id app)"
    
    # 检查 app 用户是否属于 users 组
    if groups app | grep -q users; then
        echo "   ✓ app 用户属于 users 组"
    else
        echo "   ✗ app 用户不属于 users 组 (需要: usermod -g users app)"
    fi
else
    echo "   ✗ app 用户不存在"
fi
echo

# 检查目录权限
echo "7. 目录权限检查:"
if [[ -d "/srv/ruoyi-web" ]]; then
    echo "   ✓ /srv/ruoyi-web 目录存在"
    echo "   权限: $(ls -ld /srv/ruoyi-web)"
    
    # 检查目录所有者
    OWNER=$(stat -c '%U:%G' /srv/ruoyi-web 2>/dev/null || stat -f '%Su:%Sg' /srv/ruoyi-web 2>/dev/null)
    if [[ "$OWNER" == "app:users" ]]; then
        echo "   ✓ 目录所有者正确 (app:users)"
    else
        echo "   ✗ 目录所有者不正确: $OWNER (应该是 app:users)"
        echo "   修复命令: chown -R app:users /srv/ruoyi-web"
    fi
else
    echo "   ✗ /srv/ruoyi-web 目录不存在"
fi

if [[ -d "/etc/nginx" ]]; then
    echo "   ✓ /etc/nginx 目录存在"
else
    echo "   ✗ /etc/nginx 目录不存在"
fi
echo

# 检查网络连通性
echo "8. 网络连通性:"
if ping -c 1 8.8.8.8 >/dev/null 2>&1; then
    echo "   ✓ 外网连通"
else
    echo "   ✗ 外网不通"
fi

if ping -c 1 47.95.33.13 >/dev/null 2>&1; then
    echo "   ✓ 目标服务器可达"
else
    echo "   ✗ 目标服务器不可达"
fi
echo

echo "=== 诊断完成 ==="
echo "如果发现问题，请参考 README-deploy.md 中的故障排除部分"
