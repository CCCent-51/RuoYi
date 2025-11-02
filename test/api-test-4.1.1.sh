#!/bin/bash

# 素材池接口测试脚本（4.1.1章节）
# 使用前请确保：
# 1. 后端服务已启动（http://localhost:8080）
# 2. 已登录并获取token（替换下面的TOKEN变量）
# 3. MySQL数据库已配置并运行
# 4. Redis已配置并运行

BASE_URL="http://localhost:8080"
TOKEN=""  # 需要先登录获取token，替换这里的值

# 颜色输出
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 打印测试标题
print_test() {
    echo -e "\n${YELLOW}=== $1 ===${NC}"
}

# 打印成功
print_success() {
    echo -e "${GREEN}✓ $1${NC}"
}

# 打印失败
print_error() {
    echo -e "${RED}✗ $1${NC}"
}

# 检查token
if [ -z "$TOKEN" ]; then
    echo -e "${RED}错误：请先登录获取token，然后替换脚本中的TOKEN变量${NC}"
    echo "登录接口：POST $BASE_URL/login"
    echo "登录后从响应中获取token，格式通常为：Bearer xxxxx"
    exit 1
fi

# 测试1: 查询素材池列表
print_test "测试1: GET /material/pool/list - 查询列表"
response=$(curl -s -X GET "$BASE_URL/material/pool/list?pageNum=1&pageSize=10" \
    -H "Authorization: $TOKEN" \
    -H "Content-Type: application/json")
echo "响应: $response"
if echo "$response" | grep -q "\"code\":200" || echo "$response" | grep -q "\"total\""; then
    print_success "查询列表接口正常"
else
    print_error "查询列表接口异常"
fi

# 测试2: 查询素材池详情（需要先有一个materialId，这里使用1作为示例）
print_test "测试2: GET /material/pool/{materialId} - 查询详情"
materialId=1
response=$(curl -s -X GET "$BASE_URL/material/pool/$materialId" \
    -H "Authorization: $TOKEN" \
    -H "Content-Type: application/json")
echo "响应: $response"
if echo "$response" | grep -q "\"code\":200"; then
    print_success "查询详情接口正常"
else
    print_error "查询详情接口异常（可能该materialId不存在）"
fi

# 测试3: 上传图片
print_test "测试3: POST /material/pool/upload - 上传图片"
# 创建一个测试图片文件（1x1像素的PNG）
test_image="/tmp/test_material.png"
echo "创建测试图片文件..."
# 使用base64创建一个最小的PNG图片（1x1像素透明PNG）
echo "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNk+M9QDwADhgGAWjR9awAAAABJRU5ErkJggg==" | base64 -d > "$test_image" 2>/dev/null || {
    # 如果base64命令失败，创建一个空文件作为占位符
    touch "$test_image"
    echo "警告: 无法创建测试图片，将使用空文件"
}

response=$(curl -s -X POST "$BASE_URL/material/pool/upload" \
    -H "Authorization: $TOKEN" \
    -F "file=@$test_image" \
    -F "materialType=0")
echo "响应: $response"
if echo "$response" | grep -q "\"code\":200" || echo "$response" | grep -q "\"url\""; then
    print_success "上传图片接口正常"
    # 提取上传后的URL，用于后续测试
    UPLOADED_URL=$(echo "$response" | grep -o '"url":"[^"]*' | cut -d'"' -f4)
    echo "上传后的URL: $UPLOADED_URL"
else
    print_error "上传图片接口异常"
    UPLOADED_URL=""
fi

# 测试4: 新增素材
print_test "测试4: POST /material/pool - 新增素材"
material_data=$(cat <<EOF
{
    "title": "测试素材-$(date +%s)",
    "materialType": "0",
    "materialUrl": "${UPLOADED_URL:-/profile/upload/material/background/2025/01/01/test.jpg}",
    "fileSize": 1024,
    "fileExt": "jpg",
    "status": "0",
    "delFlag": "0",
    "remark": "接口测试自动创建"
}
EOF
)
response=$(curl -s -X POST "$BASE_URL/material/pool" \
    -H "Authorization: $TOKEN" \
    -H "Content-Type: application/json" \
    -d "$material_data")
echo "响应: $response"
if echo "$response" | grep -q "\"code\":200"; then
    print_success "新增素材接口正常"
    # 提取新增的materialId，用于后续测试
    NEW_MATERIAL_ID=$(echo "$response" | grep -o '"materialId":[0-9]*' | cut -d':' -f2)
    if [ -z "$NEW_MATERIAL_ID" ]; then
        # 尝试从data中提取
        NEW_MATERIAL_ID=$(echo "$response" | grep -o 'materialId[^,}]*' | grep -o '[0-9]*' | head -1)
    fi
    echo "新增的素材ID: ${NEW_MATERIAL_ID:-未知}"
    MATERIAL_ID=${NEW_MATERIAL_ID:-1}
else
    print_error "新增素材接口异常"
    MATERIAL_ID=1
fi

# 测试5: 修改素材
print_test "测试5: PUT /material/pool - 修改素材"
update_data=$(cat <<EOF
{
    "materialId": $MATERIAL_ID,
    "title": "修改后的测试素材-$(date +%s)",
    "materialType": "0",
    "materialUrl": "${UPLOADED_URL:-/profile/upload/material/background/2025/01/01/test.jpg}",
    "fileSize": 2048,
    "fileExt": "jpg",
    "status": "0",
    "delFlag": "0",
    "remark": "接口测试自动修改"
}
EOF
)
response=$(curl -s -X PUT "$BASE_URL/material/pool" \
    -H "Authorization: $TOKEN" \
    -H "Content-Type: application/json" \
    -d "$update_data")
echo "响应: $response"
if echo "$response" | grep -q "\"code\":200"; then
    print_success "修改素材接口正常"
else
    print_error "修改素材接口异常"
fi

# 测试6: 删除素材（最后执行，避免影响其他测试）
print_test "测试6: DELETE /material/pool/{materialIds} - 删除素材"
if [ -n "$NEW_MATERIAL_ID" ]; then
    response=$(curl -s -X DELETE "$BASE_URL/material/pool/$NEW_MATERIAL_ID" \
        -H "Authorization: $TOKEN" \
        -H "Content-Type: application/json")
    echo "响应: $response"
    if echo "$response" | grep -q "\"code\":200"; then
        print_success "删除素材接口正常"
    else
        print_error "删除素材接口异常"
    fi
else
    echo "跳过删除测试（未获取到有效的materialId）"
fi

# 清理测试文件
rm -f "$test_image"

echo -e "\n${GREEN}=== 测试完成 ===${NC}"
echo "注意：如果某些测试失败，可能是："
echo "1. Token已过期，需要重新登录获取"
echo "2. 数据库中没有测试数据"
echo "3. 服务器未启动或端口不正确"
echo "4. 文件上传目录权限问题"

