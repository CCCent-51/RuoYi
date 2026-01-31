#!/bin/bash

# ============================================
# 前端项目部署脚本
# ============================================
#
# 【使用说明】
# 用法: ./deploy_frontend.sh
# 执行流程:
#   1. 脚本启动后提示确认，输入 y 确认执行
#   2. 选择部署模式，输入对应数字(1-4)
#   3. 首次连接需要输入SSH密码，后续操作自动复用连接无需再次输入
#
# 【部署模式说明】
#   1) upload-only - 仅打包并上传
#      执行步骤: 本地打包 → 压缩 → 上传到package目录
#      不执行: 备份、替换、部署、健康检查
#      适用场景: 仅备份前端文件，不进行实际部署
#
#   2) prepare - 准备部署（不执行部署）
#      执行步骤: 打包 → 上传 → 备份旧dist → 替换新dist
#      不执行: 停止服务、启动服务、健康检查
#      适用场景: 提前准备好前端文件，稍后手动重启服务部署
#
#   3) deploy-no-rollback - 完整部署（不自动回滚）
#      执行步骤: 完整部署流程（包括健康检查）
#      失败处理: 检测失败但不自动回滚，需要手动处理
#      适用场景: 需要手动控制回滚时机，调试部署问题
#
#   4) full - 完整部署（自动回滚）
#      执行步骤: 完整部署流程（包括健康检查）
#      失败处理: 检测失败时自动回滚到备份版本
#      适用场景: 生产环境部署，需要自动回滚保障（推荐）
#
# 【执行步骤详解】
# 步骤1: 本地打包
#   - 执行 npm run build 构建前端工程
#   - 生成 dist 目录（构建产物）
#
# 步骤2: 打包压缩
#   - 将 dist 目录打包成 tar.gz 压缩包
#   - 文件名格式: frontend-{时间戳}.tar.gz
#   - 时间戳格式: yyyy-MM-dd--HH:mm:SS (精确到秒)
#
# 步骤3: 上传文件
#   - 上传压缩包到远程服务器
#   - 目标路径: /opt/dockerMount/frontend/package/
#
# 步骤4: 备份旧dist目录（仅在模式2/3/4执行）
#   - 如果存在旧的dist目录，自动备份
#   - 备份位置: /opt/dockerMount/frontend/backup/dist-{时间戳}/
#   - 备份内容: 完整的dist目录（所有前端文件）
#   - 备份命名: dist-2026-01-31--12:26:29 (精确到秒)
#
# 步骤5: 替换文件（仅在模式2/3/4执行）
#   - 删除旧的 /opt/dockerMount/frontend/dist/ 目录
#   - 解压新压缩包到 /opt/dockerMount/frontend/dist/ 目录
#
# 步骤6: 停止服务（仅在模式3/4执行）
#   - 进入 /home/dockerFile/nginx/ 目录
#   - 执行 docker compose down 停止Docker服务
#
# 步骤7: 启动服务（仅在模式3/4执行）
#   - 进入 /home/dockerFile/nginx/ 目录
#   - 执行 docker compose up -d 启动Docker服务
#   - 等待5秒让服务开始启动
#
# 步骤8: 健康检查（仅在模式3/4执行）
#   - 检查地址: http://47.95.33.13:180 (前端首页)
#   - 检查方式: 访问首页，检查HTTP状态码是否为200
#   - 检查频率: 每3秒检查一次
#   - 超时时间: 最多检查2分钟（40次）
#   - 成功条件: HTTP状态码为200
#
# 步骤9: 自动回滚（仅在模式4，且部署失败时执行）
#   - 触发条件: 服务启动失败 或 健康检查失败
#   - 回滚流程: 检查备份 → 删除失败目录 → 恢复备份 → 重启服务
#
# 【失败检测机制】
# 脚本通过两个关键检查点来检测部署是否失败：
#
# 检查点1: 服务启动失败检测（步骤7）
#   - 检测方式: 执行 docker compose up -d 后检查命令返回码
#   - 失败场景: Docker Compose命令执行失败、配置文件错误、端口冲突等
#   - 处理方式: 在 full 模式下，失败时自动触发回滚
#
# 检查点2: 健康检查失败检测（步骤8）
#   - 检测方式: 访问前端首页，检查HTTP状态码是否为200
#   - 失败场景: 前端页面无法访问、nginx配置错误、前端文件损坏等
#   - 处理方式: 在 full 模式下，失败时自动触发回滚
#
# 【回滚机制详解】
# 回滚触发条件:
#   - 仅在 full 模式下自动触发
#   - 服务启动失败 或 健康检查失败时触发
#
# 回滚流程（4个步骤）:
#   1. 检查备份是否存在
#      - 如果部署前没有旧的dist目录，则没有备份，无法回滚
#      - 如果备份目录被删除或不存在，也无法回滚
#   2. 删除当前失败的dist目录
#      - 删除部署失败的 /opt/dockerMount/frontend/dist/ 目录
#   3. 恢复备份的dist目录
#      - 将备份目录完整复制回运行目录
#      - 恢复部署前的状态
#   4. 重启服务
#      - 停止Docker服务（docker compose down）
#      - 等待2秒确保完全停止
#      - 重新启动Docker服务（docker compose up -d）
#
# 【注意事项】
# 1. 环境要求:
#    - 确保已配置SSH免密登录到远程服务器（或准备好输入密码）
#    - 确保本地已安装Node.js和npm并配置好环境变量
#    - 确保远程服务器Docker服务正常运行
#
# 2. 备份管理:
#    - 备份文件会长期保留在 /opt/dockerMount/frontend/backup/ 目录
#    - 需要定期手动清理旧备份以释放磁盘空间
#
# 3. 手动回滚（如果自动回滚失败）:
#    ssh root@47.95.33.13
#    rm -rf /opt/dockerMount/frontend/dist
#    cp -r /opt/dockerMount/frontend/backup/dist-{时间戳} /opt/dockerMount/frontend/dist
#    cd /home/dockerFile/nginx/ && docker compose down && docker compose up -d
#
# ============================================

# 设置脚本遇到错误时立即退出
set -e

# ============================================
# 配置信息
# ============================================
REMOTE_HOST="47.95.33.13"
REMOTE_USER="root"
PACKAGE_PATH="/opt/dockerMount/frontend/package"      # 上传目录（带时间戳的备份）
DIST_PATH="/opt/dockerMount/frontend/dist"           # 运行目录（前端dist目录）
BACKUP_PATH="/opt/dockerMount/frontend/backup"        # 备份目录
DOCKER_COMPOSE_DIR="/home/dockerFile/nginx"           # Docker Compose目录
LOCAL_BUILD_DIR="dist"                                 # 本地构建目录
HEALTH_CHECK_URL="http://${REMOTE_HOST}:180"          # 健康检查地址（前端首页）
HEALTH_CHECK_INTERVAL=3                               # 健康检查间隔（秒）
HEALTH_CHECK_TIMEOUT=120                              # 健康检查超时（秒）
HEALTH_CHECK_MAX_ATTEMPTS=$((HEALTH_CHECK_TIMEOUT / HEALTH_CHECK_INTERVAL))  # 最大检查次数

# ============================================
# 全局变量
# ============================================
DEPLOY_MODE=""           # 部署模式（通过交互选择）
BACKUP_DIST_PATH=""      # 备份的dist目录路径（用于回滚）
TIMESTAMP=""             # 时间戳（用于文件名）
UPLOADED_ARCHIVE_PATH="" # 上传的压缩包完整路径
ARCHIVE_NAME=""          # 上传的压缩包名称
SCRIPT_DIR=""            # 脚本所在目录

# ============================================
# 工具函数
# ============================================

# 打印带颜色的消息
print_info() {
    echo "[INFO] $1"
}

print_success() {
    echo "✓ $1"
}

print_error() {
    echo "✗ $1" >&2
}

print_step() {
    echo ""
    echo "============================================"
    echo "$1"
    echo "============================================"
}

# SSH控制连接配置（用于复用连接，避免多次输入密码）
SSH_CONTROL_DIR="${HOME}/.ssh/control"
SSH_CONTROL_PATH="${SSH_CONTROL_DIR}/%r@%h:%p"
SSH_OPTS="-o ControlMaster=auto -o ControlPath=${SSH_CONTROL_PATH} -o ControlPersist=300"

# 执行远程命令（使用SSH连接复用）
remote_exec() {
    ssh ${SSH_OPTS} ${REMOTE_USER}@${REMOTE_HOST} "$1"
}

# 检查远程文件/目录是否存在
remote_file_exists() {
    remote_exec "test -e $1"
    return $?
}

# 初始化SSH连接（建立控制连接）
init_ssh_connection() {
    print_info "初始化SSH连接（只需输入一次密码）..."
    # 创建控制目录
    mkdir -p "${SSH_CONTROL_DIR}"
    # 测试连接（这会建立控制连接，如果需要密码会提示输入）
    # 使用 -o BatchMode=no 确保可以交互式输入密码
    # 执行一个简单的命令来建立连接
    if ssh ${SSH_OPTS} -o BatchMode=no -o ConnectTimeout=10 ${REMOTE_USER}@${REMOTE_HOST} "true" 2>/dev/null; then
        print_success "SSH连接已建立，后续操作无需再次输入密码"
    else
        # 如果上面的命令失败（可能是需要输入密码），再次尝试并显示输出
        print_info "正在建立SSH连接，如需密码请在此输入..."
        if ssh ${SSH_OPTS} -o BatchMode=no -o ConnectTimeout=10 ${REMOTE_USER}@${REMOTE_HOST} "true"; then
            print_success "SSH连接已建立，后续操作无需再次输入密码"
        else
            print_error "SSH连接建立失败，请检查网络连接和SSH配置"
            exit 1
        fi
    fi
    echo ""
}

# 清理SSH连接
cleanup_ssh_connection() {
    # 关闭控制连接
    ssh -O exit -o ControlPath=${SSH_CONTROL_PATH} ${REMOTE_USER}@${REMOTE_HOST} 2>/dev/null || true
}

# ============================================
# 步骤1: 本地打包
# ============================================
step_build() {
    print_step "步骤1: 本地打包前端工程"
    
    # 确保在react-ui目录下
    if [ ! -f "package.json" ]; then
        print_error "未找到package.json文件，请确保在react-ui目录下执行此脚本"
        exit 1
    fi
    
    print_info "执行命令: npm run build"
    npm run build
    
    # 检查构建是否成功
    if [ ! -d "${LOCAL_BUILD_DIR}" ]; then
        print_error "构建失败，未找到构建目录: ${LOCAL_BUILD_DIR}"
        exit 1
    fi
    
    # 检查dist目录是否有内容
    if [ -z "$(ls -A ${LOCAL_BUILD_DIR} 2>/dev/null)" ]; then
        print_error "构建目录为空: ${LOCAL_BUILD_DIR}"
        exit 1
    fi
    
    print_success "打包成功: ${LOCAL_BUILD_DIR}"
}

# ============================================
# 步骤2: 打包压缩并上传
# ============================================
step_upload() {
    print_step "步骤2: 打包压缩并上传到远程服务器"
    
    # 生成时间戳（精确到秒），格式：yyyy-MM-dd--HH:mm:SS
    TIMESTAMP=$(date +"%Y-%m-%d--%H:%M:%S")
    
    ARCHIVE_NAME="frontend-${TIMESTAMP}.tar.gz"
    ARCHIVE_PATH="${SCRIPT_DIR}/${ARCHIVE_NAME}"
    
    print_info "远程服务器: ${REMOTE_HOST}"
    print_info "上传路径: ${PACKAGE_PATH}"
    print_info "压缩包名称: ${ARCHIVE_NAME}"
    
    # 打包dist目录
    print_info "正在打包 ${LOCAL_BUILD_DIR} 目录..."
    tar -czf "${ARCHIVE_PATH}" -C "${LOCAL_BUILD_DIR}" .
    
    if [ ! -f "${ARCHIVE_PATH}" ]; then
        print_error "打包失败，未找到压缩包: ${ARCHIVE_PATH}"
        exit 1
    fi
    
    print_success "打包完成: ${ARCHIVE_PATH}"
    
    # 检查并创建远程目录
    print_info "检查远程目录..."
    remote_exec "mkdir -p ${PACKAGE_PATH}"
    
    # 上传压缩包（使用SSH连接复用）
    print_info "开始上传..."
    scp ${SSH_OPTS} "${ARCHIVE_PATH}" "${REMOTE_USER}@${REMOTE_HOST}:${PACKAGE_PATH}/"
    
    if [ $? -eq 0 ]; then
        print_success "压缩包上传成功: ${PACKAGE_PATH}/${ARCHIVE_NAME}"
    else
        print_error "压缩包上传失败"
        rm -f "${ARCHIVE_PATH}"
        exit 1
    fi
    
    # 清理本地压缩包
    rm -f "${ARCHIVE_PATH}"
    
    # 保存上传的压缩包路径（用于后续步骤）
    UPLOADED_ARCHIVE_PATH="${PACKAGE_PATH}/${ARCHIVE_NAME}"
}

# ============================================
# 步骤3: 备份旧dist目录
# ============================================
step_backup() {
    print_step "步骤3: 备份旧dist目录"
    
    # 检查dist目录是否存在
    if remote_file_exists "${DIST_PATH}"; then
        print_info "发现旧的dist目录，开始备份..."
        
        # 生成备份目录名（带时间戳），格式：yyyy-MM-dd--HH:mm:SS
        BACKUP_TIMESTAMP=$(date +"%Y-%m-%d--%H:%M:%S")
        BACKUP_DIST_NAME="dist-${BACKUP_TIMESTAMP}"
        BACKUP_DIST_PATH="${BACKUP_PATH}/${BACKUP_DIST_NAME}"
        
        # 创建备份目录
        remote_exec "mkdir -p ${BACKUP_PATH}"
        
        # 备份dist目录
        remote_exec "cp -r ${DIST_PATH} ${BACKUP_DIST_PATH}"
        
        if [ $? -eq 0 ]; then
            print_success "备份成功: ${BACKUP_DIST_PATH}"
            # 保存备份路径用于回滚
            BACKUP_DIST_PATH="${BACKUP_DIST_PATH}"
        else
            print_error "备份失败"
            exit 1
        fi
    else
        print_info "未发现旧的dist目录，跳过备份"
        BACKUP_DIST_PATH=""
    fi
}

# ============================================
# 步骤4: 替换dist目录
# ============================================
step_replace() {
    print_step "步骤4: 替换dist目录"
    
    # 确保dist目录的父目录存在
    remote_exec "mkdir -p $(dirname ${DIST_PATH})"
    
    # 删除旧的dist目录
    print_info "删除旧的dist目录..."
    remote_exec "rm -rf ${DIST_PATH}"
    
    # 创建新的dist目录
    print_info "创建新的dist目录..."
    remote_exec "mkdir -p ${DIST_PATH}"
    
    # 解压新压缩包到dist目录
    print_info "解压新压缩包到dist目录..."
    remote_exec "tar -xzf ${UPLOADED_ARCHIVE_PATH} -C ${DIST_PATH}"
    
    if [ $? -eq 0 ]; then
        print_success "dist目录替换成功: ${DIST_PATH}"
    else
        print_error "dist目录替换失败"
        exit 1
    fi
    
    # 设置文件权限
    print_info "设置文件权限..."
    remote_exec "chmod -R 755 ${DIST_PATH}"
}

# ============================================
# 步骤5: 停止Docker服务
# ============================================
step_stop_service() {
    print_step "步骤5: 停止Docker服务"
    
    print_info "进入目录: ${DOCKER_COMPOSE_DIR}"
    print_info "执行命令: docker compose down"
    
    remote_exec "cd ${DOCKER_COMPOSE_DIR} && docker compose down"
    
    if [ $? -eq 0 ]; then
        print_success "服务停止成功"
    else
        print_error "服务停止失败"
        exit 1
    fi
}

# ============================================
# 步骤6: 启动Docker服务
# ============================================
step_start_service() {
    print_step "步骤6: 启动Docker服务"
    
    print_info "进入目录: ${DOCKER_COMPOSE_DIR}"
    print_info "执行命令: docker compose up -d"
    
    remote_exec "cd ${DOCKER_COMPOSE_DIR} && docker compose up -d"
    
    if [ $? -eq 0 ]; then
        print_success "服务启动命令执行成功"
    else
        print_error "服务启动失败"
        return 1
    fi
    
    # 等待几秒让服务开始启动
    print_info "等待服务启动..."
    sleep 5
}

# ============================================
# 步骤7: 健康检查
# ============================================
step_health_check() {
    print_step "步骤7: 健康检查"
    
    print_info "健康检查地址: ${HEALTH_CHECK_URL}"
    print_info "检查间隔: ${HEALTH_CHECK_INTERVAL}秒"
    print_info "超时时间: ${HEALTH_CHECK_TIMEOUT}秒"
    print_info "最大检查次数: ${HEALTH_CHECK_MAX_ATTEMPTS}次"
    
    attempt=1
    while [ $attempt -le $HEALTH_CHECK_MAX_ATTEMPTS ]; do
        print_info "第 ${attempt}/${HEALTH_CHECK_MAX_ATTEMPTS} 次检查..."
        
        # 调用健康检查接口
        # 使用sed代替head -n-1，因为macOS的head不支持负数参数
        response=$(curl -s -w "\n%{http_code}" "${HEALTH_CHECK_URL}" 2>/dev/null || echo -e "\n000")
        http_code=$(echo "$response" | tail -n1)
        body=$(echo "$response" | sed '$d' | tr -d '\n' | tr -d '\r')
        
        # 检查HTTP状态码（200表示成功）
        if [ "$http_code" = "200" ]; then
            print_success "健康检查通过！前端服务已正常启动"
            return 0
        else
            print_info "健康检查未通过 (HTTP: $http_code)，等待 ${HEALTH_CHECK_INTERVAL} 秒后重试..."
        fi
        
        # 等待后继续下一次检查
        if [ $attempt -lt $HEALTH_CHECK_MAX_ATTEMPTS ]; then
            sleep ${HEALTH_CHECK_INTERVAL}
        fi
        
        attempt=$((attempt + 1))
    done
    
    print_error "健康检查超时，服务可能未正常启动"
    return 1
}

# ============================================
# 步骤8: 回滚
# ============================================
step_rollback() {
    print_step "步骤8: 自动回滚"
    
    if [ -z "$BACKUP_DIST_PATH" ] || [ "$BACKUP_DIST_PATH" = "" ]; then
        print_error "没有可用的备份文件，无法回滚"
        return 1
    fi
    
    # 检查备份目录是否存在
    if ! remote_file_exists "${BACKUP_DIST_PATH}"; then
        print_error "备份目录不存在: ${BACKUP_DIST_PATH}，无法回滚"
        return 1
    fi
    
    print_info "开始回滚到备份: ${BACKUP_DIST_PATH}"
    
    # 删除当前的dist目录
    remote_exec "rm -rf ${DIST_PATH}"
    
    # 恢复备份的dist目录
    remote_exec "cp -r ${BACKUP_DIST_PATH} ${DIST_PATH}"
    
    if [ $? -ne 0 ]; then
        print_error "回滚失败：无法恢复备份目录"
        return 1
    fi
    
    print_success "备份目录已恢复"
    
    # 重启服务
    print_info "重启服务..."
    remote_exec "cd ${DOCKER_COMPOSE_DIR} && docker compose down"
    sleep 2
    remote_exec "cd ${DOCKER_COMPOSE_DIR} && docker compose up -d"
    
    print_success "回滚完成，服务已重启"
    return 0
}

# ============================================
# 确认提示
# ============================================
confirm_deployment() {
    echo ""
    echo "============================================"
    echo "前端项目部署脚本"
    echo "============================================"
    echo ""
    echo "⚠️  确认要执行远程部署脚本吗？该脚本操作的是远程环境哦"
    echo "   远程IP: ${REMOTE_HOST}"
    echo ""
    read -p "请输入 y 确认执行，其他任意键取消: " confirm
    
    if [ "$confirm" != "y" ] && [ "$confirm" != "Y" ]; then
        echo "已取消部署"
        exit 0
    fi
    echo ""
}

# ============================================
# 交互式选择部署模式
# ============================================
select_deploy_mode() {
    echo "============================================"
    echo "请选择部署模式"
    echo "============================================"
    echo ""
    echo "1) upload-only - 仅打包并上传"
    echo "   说明: 只执行本地打包、压缩和上传到远程服务器的package目录"
    echo "   适用场景: 仅备份前端文件，不进行部署"
    echo ""
    echo "2) prepare - 准备部署（不执行部署）"
    echo "   说明: 打包、上传、备份旧dist目录、替换新dist目录，但不重启服务"
    echo "   适用场景: 提前准备好前端文件，稍后手动部署"
    echo ""
    echo "3) deploy-no-rollback - 完整部署（不自动回滚）"
    echo "   说明: 执行完整部署流程，但部署失败时不自动回滚"
    echo "   适用场景: 需要手动控制回滚时机"
    echo ""
    echo "4) full - 完整部署（自动回滚）"
    echo "   说明: 执行完整部署流程，部署失败时自动回滚到备份版本"
    echo "   适用场景: 生产环境部署，需要自动回滚保障"
    echo ""
    
    while true; do
        read -p "请选择模式 (1/2/3/4): " choice
        
        case "$choice" in
            1)
                DEPLOY_MODE="upload-only"
                echo ""
                echo "✓ 已选择: upload-only - 仅打包并上传"
                break
                ;;
            2)
                DEPLOY_MODE="prepare"
                echo ""
                echo "✓ 已选择: prepare - 准备部署（不执行部署）"
                break
                ;;
            3)
                DEPLOY_MODE="deploy-no-rollback"
                echo ""
                echo "✓ 已选择: deploy-no-rollback - 完整部署（不自动回滚）"
                break
                ;;
            4)
                DEPLOY_MODE="full"
                echo ""
                echo "✓ 已选择: full - 完整部署（自动回滚）"
                break
                ;;
            *)
                echo "无效选择，请输入 1、2、3 或 4"
                ;;
        esac
    done
    echo ""
}

# ============================================
# 主流程
# ============================================
main() {
    echo ""
    echo "============================================"
    echo "开始执行部署流程"
    echo "============================================"
    echo "部署模式: ${DEPLOY_MODE}"
    echo "远程服务器: ${REMOTE_HOST}"
    echo "============================================"
    echo ""
    
    # 步骤1: 本地打包
    step_build
    
    # 步骤2: 打包压缩并上传
    step_upload
    
    # 如果只是上传模式，到此结束
    if [ "$DEPLOY_MODE" = "upload-only" ]; then
        print_step "部署完成（仅上传模式）"
        echo "压缩包已上传到: ${PACKAGE_PATH}/${ARCHIVE_NAME}"
        exit 0
    fi
    
    # 步骤3: 备份旧dist目录
    step_backup
    
    # 步骤4: 替换dist目录
    step_replace
    
    # 如果是准备模式，到此结束
    if [ "$DEPLOY_MODE" = "prepare" ]; then
        print_step "部署完成（准备模式）"
        echo "dist目录已替换，但未部署服务"
        echo "运行目录: ${DIST_PATH}"
        if [ -n "$BACKUP_DIST_PATH" ]; then
            echo "备份目录: ${BACKUP_DIST_PATH}"
        fi
        exit 0
    fi
    
    # 步骤5: 停止服务
    step_stop_service
    
    # 步骤6: 启动服务
    if ! step_start_service; then
        if [ "$DEPLOY_MODE" = "full" ]; then
            print_error "服务启动失败，开始自动回滚..."
            if ! step_rollback; then
                print_error "自动回滚失败，请手动处理"
                exit 1
            fi
            exit 1
        fi
        exit 1
    fi
    
    # 步骤7: 健康检查
    if ! step_health_check; then
        if [ "$DEPLOY_MODE" = "full" ]; then
            print_error "健康检查失败，开始自动回滚..."
            if ! step_rollback; then
                print_error "自动回滚失败，请手动处理"
                exit 1
            fi
            exit 1
        fi
        exit 1
    fi
    
    # 部署成功
    print_step "部署完成！"
    echo "dist目录路径: ${DIST_PATH}"
    if [ -n "$BACKUP_DIST_PATH" ]; then
        echo "备份目录: ${BACKUP_DIST_PATH}"
    fi
    echo "健康检查: ${HEALTH_CHECK_URL}"
    echo ""
}

# ============================================
# 脚本入口
# ============================================

# 获取脚本所在目录
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

# 步骤0: 确认部署
confirm_deployment

# 步骤0.5: 选择部署模式
select_deploy_mode

# 步骤0.6: 初始化SSH连接（建立控制连接，只需输入一次密码）
init_ssh_connection

# 设置退出时清理SSH连接
trap cleanup_ssh_connection EXIT

# 执行主流程
main
