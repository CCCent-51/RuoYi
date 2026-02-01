#!/bin/bash

# ============================================
# 后端JAR包部署脚本
# ============================================
#
# 【脚本执行步骤说明】
# 1. 本地打包：使用Maven将后端工程打包成jar包
# 2. 上传文件：将jar包上传到远程服务器的/opt/dockerMount/java/app/package目录（带时间戳）
# 3. 备份旧包：如果存在旧的ruoyi-admin.jar，备份到/opt/dockerMount/java/app/backup目录
# 4. 替换jar包：将新jar包复制到/opt/dockerMount/java/app/jars目录并重命名为ruoyi-admin.jar
# 5. 停止服务：在/home/dockerFile/java/目录执行docker compose down
# 6. 启动服务：在/home/dockerFile/java/目录执行docker compose up -d
# 7. 健康检查：调用/check/c1接口验证服务是否正常启动（每3秒检查一次，最多2分钟）
# 8. 自动回滚：如果部署失败，自动恢复备份的jar包并重启服务
#
# 【使用说明】
# 用法: ./deploy_backend.sh
#
# 执行流程:
#   1. 脚本启动后会提示确认，需要输入 y 确认执行
#   2. 然后会提示选择部署模式，输入对应数字选择
#
# 部署模式说明:
#   1) upload-only - 仅打包并上传
#      只执行本地打包和上传jar包到远程服务器的package目录
#      适用场景: 仅备份jar包，不进行部署
#
#   2) prepare - 准备部署（不执行部署）
#      打包、上传、备份旧jar包、替换新jar包，但不重启服务
#      适用场景: 提前准备好jar包，稍后手动部署
#
#   3) deploy-no-rollback - 完整部署（不自动回滚）
#      执行完整部署流程，但部署失败时不自动回滚
#      适用场景: 需要手动控制回滚时机
#
#   4) full - 完整部署（自动回滚）
#      执行完整部署流程，部署失败时自动回滚到备份版本
#      适用场景: 生产环境部署，需要自动回滚保障
#
# 示例:
#   ./deploy_backend.sh  # 执行脚本，按提示操作
#
# 【注意事项】
# 1. 确保已配置SSH免密登录到远程服务器
# 2. 确保本地已安装Maven并配置好环境变量
# 3. 确保远程服务器Docker服务正常运行
# 4. 备份文件会长期保留，需要清理时请手动删除
# 5. 健康检查接口：http://47.95.33.13:180/api/check/c1（返回0表示健康，通过nginx反向代理访问）
#
# ============================================

# 设置脚本遇到错误时立即退出（但在某些模式下需要禁用）
set -e

# 计算项目根目录（确保脚本不论从哪里执行都能正常工作）
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "${SCRIPT_DIR}/.." && pwd)"

# ============================================
# 配置信息
# ============================================
REMOTE_HOST="47.95.33.13"
REMOTE_USER="root"
PACKAGE_PATH="/opt/dockerMount/java/app/package"      # 上传目录（带时间戳的备份）
JARS_PATH="/opt/dockerMount/java/app/jars"           # 运行目录（ruoyi-admin.jar）
BACKUP_PATH="/opt/dockerMount/java/app/backup"        # 备份目录
DOCKER_COMPOSE_DIR="/home/dockerFile/java"            # Docker Compose目录
LOCAL_JAR_PATH="${PROJECT_ROOT}/ruoyi-admin/target/ruoyi-admin.jar"  # 本地jar包路径
RUNTIME_JAR_NAME="ruoyi-admin.jar"                    # 运行时jar包名称
HEALTH_CHECK_URL="http://${REMOTE_HOST}:180/api/check/c1"  # 健康检查接口（通过nginx反向代理访问）
HEALTH_CHECK_INTERVAL=3                               # 健康检查间隔（秒）
HEALTH_CHECK_TIMEOUT=120                              # 健康检查超时（秒）
HEALTH_CHECK_MAX_ATTEMPTS=$((HEALTH_CHECK_TIMEOUT / HEALTH_CHECK_INTERVAL))  # 最大检查次数

# ============================================
# 全局变量
# ============================================
DEPLOY_MODE=""           # 部署模式（通过交互选择）

BACKUP_JAR_PATH=""     # 备份的jar包路径（用于回滚）
TIMESTAMP=""           # 时间戳（用于文件名）
UPLOADED_JAR_PATH=""   # 上传的jar包完整路径
JAR_NAME=""            # 上传的jar包名称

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

# 检查远程文件是否存在
remote_file_exists() {
    remote_exec "test -f $1"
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
    print_step "步骤1: 本地打包后端工程"
    
    # 检查项目根目录下的 pom.xml
    if [ ! -f "${PROJECT_ROOT}/pom.xml" ]; then
        print_error "未找到pom.xml文件: ${PROJECT_ROOT}/pom.xml"
        print_error "请确保脚本位于项目内的 deploy-remote 目录，或检查 PROJECT_ROOT 计算是否正确"
        exit 1
    fi

    print_info "进入项目根目录: ${PROJECT_ROOT}"
    print_info "执行命令: mvn clean package -DskipTests"
    (cd "${PROJECT_ROOT}" && mvn clean package -DskipTests)
    
    # 检查打包是否成功
    if [ ! -f "${LOCAL_JAR_PATH}" ]; then
        print_error "JAR包打包失败，未找到文件: ${LOCAL_JAR_PATH}"
        exit 1
    fi
    
    print_success "打包成功: ${LOCAL_JAR_PATH}"
}

# ============================================
# 步骤2: 上传jar包到package目录
# ============================================
step_upload() {
    print_step "步骤2: 上传JAR包到远程服务器"
    
    # 生成时间戳（精确到秒），格式：yyyy-MM-dd--HH:mm:SS
    TIMESTAMP=$(date +"%Y-%m-%d--%H:%M:%S")
    
    JAR_NAME="ruoyi-admin-${TIMESTAMP}.jar"
    
    print_info "远程服务器: ${REMOTE_HOST}"
    print_info "上传路径: ${PACKAGE_PATH}"
    print_info "JAR包名称: ${JAR_NAME}"
    
    # 创建临时目录
    TEMP_DIR=$(mktemp -d)
    TEMP_JAR_PATH="${TEMP_DIR}/${JAR_NAME}"
    
    # 复制jar包到临时目录并重命名
    cp "${LOCAL_JAR_PATH}" "${TEMP_JAR_PATH}"
    print_success "文件准备完成"
    
    # 检查并创建远程目录
    print_info "检查远程目录..."
    remote_exec "mkdir -p ${PACKAGE_PATH}"
    
    # 上传jar包（使用SSH连接复用）
    print_info "开始上传..."
    scp ${SSH_OPTS} "${TEMP_JAR_PATH}" "${REMOTE_USER}@${REMOTE_HOST}:${PACKAGE_PATH}/"
    
    if [ $? -eq 0 ]; then
        print_success "JAR包上传成功: ${PACKAGE_PATH}/${JAR_NAME}"
    else
        print_error "JAR包上传失败"
        rm -rf "${TEMP_DIR}"
        exit 1
    fi
    
    # 清理临时文件
    rm -rf "${TEMP_DIR}"
    
    # 保存上传的jar包路径（用于后续步骤，设为全局变量）
    UPLOADED_JAR_PATH="${PACKAGE_PATH}/${JAR_NAME}"
}

# ============================================
# 步骤3: 备份旧jar包
# ============================================
step_backup() {
    print_step "步骤3: 备份旧JAR包"
    
    RUNTIME_JAR="${JARS_PATH}/${RUNTIME_JAR_NAME}"
    
    # 检查运行时jar包是否存在
    if remote_file_exists "${RUNTIME_JAR}"; then
        print_info "发现旧的jar包，开始备份..."
        
        # 生成备份文件名（带时间戳），格式：yyyy-MM-dd--HH:mm:SS
        BACKUP_TIMESTAMP=$(date +"%Y-%m-%d--%H:%M:%S")
        BACKUP_JAR_NAME="ruoyi-admin-${BACKUP_TIMESTAMP}.jar"
        BACKUP_JAR_PATH="${BACKUP_PATH}/${BACKUP_JAR_NAME}"
        
        # 创建备份目录
        remote_exec "mkdir -p ${BACKUP_PATH}"
        
        # 备份jar包
        remote_exec "cp ${RUNTIME_JAR} ${BACKUP_JAR_PATH}"
        
        if [ $? -eq 0 ]; then
            print_success "备份成功: ${BACKUP_JAR_PATH}"
            # 保存备份路径用于回滚
            BACKUP_JAR_PATH="${BACKUP_JAR_PATH}"
        else
            print_error "备份失败"
            exit 1
        fi
    else
        print_info "未发现旧的jar包，跳过备份"
        BACKUP_JAR_PATH=""
    fi
}

# ============================================
# 步骤4: 替换jar包
# ============================================
step_replace() {
    print_step "步骤4: 替换JAR包"
    
    # 确保jars目录存在
    remote_exec "mkdir -p ${JARS_PATH}"
    
    # 删除旧的jar包
    print_info "删除旧的jar包..."
    remote_exec "rm -f ${JARS_PATH}/${RUNTIME_JAR_NAME}"
    
    # 复制新jar包到jars目录并重命名
    print_info "复制新jar包到运行目录..."
    remote_exec "cp ${UPLOADED_JAR_PATH} ${JARS_PATH}/${RUNTIME_JAR_NAME}"
    
    if [ $? -eq 0 ]; then
        print_success "JAR包替换成功: ${JARS_PATH}/${RUNTIME_JAR_NAME}"
    else
        print_error "JAR包替换失败"
        exit 1
    fi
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
    
    print_info "健康检查接口: ${HEALTH_CHECK_URL}"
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
        
        # 检查HTTP状态码和响应内容
        if [ "$http_code" = "200" ] && [ "$body" = "0" ]; then
            print_success "健康检查通过！服务已正常启动"
            return 0
        else
            print_info "健康检查未通过 (HTTP: $http_code, Body: $body)，等待 ${HEALTH_CHECK_INTERVAL} 秒后重试..."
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
    
    if [ -z "$BACKUP_JAR_PATH" ] || [ "$BACKUP_JAR_PATH" = "" ]; then
        print_error "没有可用的备份文件，无法回滚"
        return 1
    fi
    
    # 检查备份文件是否存在
    if ! remote_file_exists "${BACKUP_JAR_PATH}"; then
        print_error "备份文件不存在: ${BACKUP_JAR_PATH}，无法回滚"
        return 1
    fi
    
    print_info "开始回滚到备份: ${BACKUP_JAR_PATH}"
    
    # 恢复备份的jar包
    remote_exec "cp ${BACKUP_JAR_PATH} ${JARS_PATH}/${RUNTIME_JAR_NAME}"
    
    if [ $? -ne 0 ]; then
        print_error "回滚失败：无法恢复备份文件"
        return 1
    fi
    
    print_success "备份文件已恢复"
    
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
    echo "后端JAR包部署脚本"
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
    echo "   说明: 只执行本地打包和上传jar包到远程服务器的package目录"
    echo "   适用场景: 仅备份jar包，不进行部署"
    echo ""
    echo "2) prepare - 准备部署（不执行部署）"
    echo "   说明: 打包、上传、备份旧jar包、替换新jar包，但不重启服务"
    echo "   适用场景: 提前准备好jar包，稍后手动部署"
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
    
    # 步骤2: 上传jar包
    step_upload
    
    # 如果只是上传模式，到此结束
    if [ "$DEPLOY_MODE" = "upload-only" ]; then
        print_step "部署完成（仅上传模式）"
        echo "JAR包已上传到: ${PACKAGE_PATH}/${JAR_NAME}"
        exit 0
    fi
    
    # 步骤3: 备份旧jar包
    step_backup
    
    # 步骤4: 替换jar包
    step_replace
    
    # 如果是准备模式，到此结束
    if [ "$DEPLOY_MODE" = "prepare" ]; then
        print_step "部署完成（准备模式）"
        echo "JAR包已替换，但未部署服务"
        echo "运行目录: ${JARS_PATH}/${RUNTIME_JAR_NAME}"
        if [ -n "$BACKUP_JAR_PATH" ]; then
            echo "备份文件: ${BACKUP_JAR_PATH}"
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
    echo "JAR包路径: ${JARS_PATH}/${RUNTIME_JAR_NAME}"
    if [ -n "$BACKUP_JAR_PATH" ]; then
        echo "备份文件: ${BACKUP_JAR_PATH}"
    fi
    echo "健康检查: ${HEALTH_CHECK_URL}"
    echo ""
}

# ============================================
# 脚本入口
# ============================================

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
