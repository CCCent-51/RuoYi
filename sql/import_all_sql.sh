#!/bin/bash

# MySQL数据库导入脚本
# 用途：自动导入sql目录下的所有SQL文件到远程MySQL数据库
# 使用方法：./import_all_sql.sh

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 数据库配置
DB_HOST="rm-bp18459y5kt2n9862uo.mysql.rds.aliyuncs.com"
DB_PORT="3306"
DB_NAME="ry-vue"  # 数据库名称（从application-druid.yml中确认）

# 获取脚本所在目录
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
SQL_DIR="$SCRIPT_DIR"

# 检查mysql命令是否可用
if ! command -v mysql &> /dev/null; then
    echo -e "${RED}错误: 未找到mysql命令，请先安装MySQL客户端${NC}"
    exit 1
fi

# 提示输入数据库信息
echo -e "${YELLOW}=== MySQL数据库导入工具 ===${NC}"
echo ""
read -p "请输入数据库用户名 [默认: root]: " DB_USER
DB_USER=${DB_USER:-root}

read -sp "请输入数据库密码: " DB_PASS
echo ""

echo ""
echo -e "${YELLOW}数据库连接信息:${NC}"
echo "  主机: $DB_HOST"
echo "  端口: $DB_PORT"
echo "  数据库: $DB_NAME"
echo "  用户: $DB_USER"
echo ""

# 测试数据库连接
echo -e "${YELLOW}正在测试数据库连接...${NC}"
mysql -h"$DB_HOST" -P"$DB_PORT" -u"$DB_USER" -p"$DB_PASS" -e "USE $DB_NAME;" 2>/dev/null
if [ $? -ne 0 ]; then
    echo -e "${RED}错误: 无法连接到数据库，请检查连接信息${NC}"
    exit 1
fi

echo -e "${GREEN}数据库连接成功！${NC}"
echo ""

# 查找所有SQL文件并排序
SQL_FILES=($(find "$SQL_DIR" -maxdepth 1 -name "*.sql" -type f | sort))

if [ ${#SQL_FILES[@]} -eq 0 ]; then
    echo -e "${RED}错误: 在 $SQL_DIR 目录下未找到任何SQL文件${NC}"
    exit 1
fi

echo -e "${YELLOW}找到 ${#SQL_FILES[@]} 个SQL文件:${NC}"
for i in "${!SQL_FILES[@]}"; do
    filename=$(basename "${SQL_FILES[$i]}")
    echo "  $((i+1)). $filename"
done
echo ""

# 确认执行
read -p "是否开始导入? (y/n) [默认: y]: " CONFIRM
CONFIRM=${CONFIRM:-y}
if [[ ! "$CONFIRM" =~ ^[Yy]$ ]]; then
    echo "已取消导入"
    exit 0
fi

echo ""
echo -e "${YELLOW}开始导入SQL文件...${NC}"
echo ""

# 统计变量
SUCCESS_COUNT=0
FAILED_COUNT=0
FAILED_FILES=()

# 执行每个SQL文件
for i in "${!SQL_FILES[@]}"; do
    sql_file="${SQL_FILES[$i]}"
    filename=$(basename "$sql_file")
    file_num=$((i+1))
    
    echo -e "${YELLOW}[$file_num/${#SQL_FILES[@]}] 正在导入: $filename${NC}"
    
    # 执行SQL文件
    mysql -h"$DB_HOST" -P"$DB_PORT" -u"$DB_USER" -p"$DB_PASS" "$DB_NAME" < "$sql_file" 2>&1
    
    if [ $? -eq 0 ]; then
        echo -e "${GREEN}  ✓ 导入成功: $filename${NC}"
        ((SUCCESS_COUNT++))
    else
        echo -e "${RED}  ✗ 导入失败: $filename${NC}"
        ((FAILED_COUNT++))
        FAILED_FILES+=("$filename")
    fi
    echo ""
done

# 输出统计结果
echo "=========================================="
echo -e "${YELLOW}导入完成！${NC}"
echo "  成功: $SUCCESS_COUNT 个文件"
echo "  失败: $FAILED_COUNT 个文件"

if [ $FAILED_COUNT -gt 0 ]; then
    echo ""
    echo -e "${RED}失败的文件:${NC}"
    for failed_file in "${FAILED_FILES[@]}"; do
        echo "  - $failed_file"
    done
    exit 1
else
    echo ""
    echo -e "${GREEN}所有SQL文件导入成功！${NC}"
    exit 0
fi

