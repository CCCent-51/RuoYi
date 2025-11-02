# 4.1.1 素材池接口测试指南

## 前置条件

1. **后端服务已启动**
   - 服务地址：`http://localhost:8080`
   - 确保MySQL数据库已配置并运行
   - 确保Redis已配置并运行

2. **获取认证Token**
   - 登录接口：`POST http://localhost:8080/login`
   - 登录账号：`admin` / `admin123`
   - 从响应中获取token，格式通常为：`Bearer xxxxx`

3. **测试工具准备**
   - 可以使用：Postman、curl、Swagger UI、或者项目提供的测试脚本

---

## 接口测试清单

### 1. GET /material/pool/list - 查询素材池列表

**接口说明**：查询素材池列表，支持分页和条件查询

**请求方式**：`GET`

**请求URL**：`http://localhost:8080/material/pool/list`

**请求参数（Query参数）**：
- `pageNum`（可选）：页码，默认1
- `pageSize`（可选）：每页数量，默认10
- `title`（可选）：素材标题（模糊查询）
- `materialType`（可选）：素材类型（0:背景、1:弹窗）
- `status`（可选）：状态（0:正常、1:停用）

**请求头**：
```
Authorization: Bearer {token}
Content-Type: application/json
```

**curl命令示例**：
```bash
curl -X GET "http://localhost:8080/material/pool/list?pageNum=1&pageSize=10" \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json"
```

**成功响应示例**：
```json
{
  "total": 10,
  "rows": [
    {
      "materialId": 1,
      "title": "背景图片1",
      "materialType": "0",
      "materialUrl": "/profile/upload/material/background/2025/01/01/xxx.jpg",
      "fileSize": 102400,
      "fileExt": "jpg",
      "status": "0",
      "delFlag": "0",
      "createBy": "admin",
      "createTime": "2025-01-01 10:00:00",
      "updateBy": null,
      "updateTime": null,
      "remark": null
    }
  ],
  "code": 200,
  "msg": "查询成功"
}
```

**测试要点**：
- [ ] 不传参数，返回所有素材（分页）
- [ ] 传入title参数，能按标题模糊查询
- [ ] 传入materialType参数，能按类型筛选
- [ ] 传入status参数，能按状态筛选
- [ ] 分页参数正常工作
- [ ] 返回的数据中del_flag='0'（只返回未删除的数据）

---

### 2. GET /material/pool/{materialId} - 查询素材详情

**接口说明**：根据素材ID查询素材详细信息

**请求方式**：`GET`

**请求URL**：`http://localhost:8080/material/pool/{materialId}`

**路径参数**：
- `materialId`（必需）：素材ID

**请求头**：
```
Authorization: Bearer {token}
Content-Type: application/json
```

**curl命令示例**：
```bash
curl -X GET "http://localhost:8080/material/pool/1" \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json"
```

**成功响应示例**：
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "materialId": 1,
    "title": "背景图片1",
    "materialType": "0",
    "materialUrl": "/profile/upload/material/background/2025/01/01/xxx.jpg",
    "fileSize": 102400,
    "fileExt": "jpg",
    "status": "0",
    "delFlag": "0",
    "createBy": "admin",
    "createTime": "2025-01-01 10:00:00",
    "updateBy": null,
    "updateTime": null,
    "remark": null
  }
}
```

**测试要点**：
- [ ] 传入存在的materialId，返回正确的素材信息
- [ ] 传入不存在的materialId，返回错误提示
- [ ] 传入已删除的素材ID（del_flag='2'），能正常查询（软删除不影响查询）

---

### 3. POST /material/pool/upload - 上传图片

**接口说明**：上传素材图片，支持jpg、png、gif格式，最大300KB

**请求方式**：`POST`

**请求URL**：`http://localhost:8080/material/pool/upload`

**请求参数（Form-data）**：
- `file`（必需）：图片文件
- `materialType`（必需）：素材类型（"0":背景、"1":弹窗）

**请求头**：
```
Authorization: Bearer {token}
Content-Type: multipart/form-data
```

**curl命令示例**：
```bash
curl -X POST "http://localhost:8080/material/pool/upload" \
  -H "Authorization: Bearer {token}" \
  -F "file=@/path/to/image.jpg" \
  -F "materialType=0"
```

**成功响应示例**：
```json
{
  "code": 200,
  "msg": "操作成功",
  "url": "http://localhost:8080/profile/upload/material/background/2025/01/01/xxxxx.jpg",
  "fileName": "/profile/upload/material/background/2025/01/01/xxxxx.jpg",
  "fileSize": 102400,
  "fileExt": "jpg"
}
```

**测试要点**：
- [ ] 上传jpg文件成功
- [ ] 上传png文件成功
- [ ] 上传gif文件成功
- [ ] 上传其他格式文件失败（返回错误提示）
- [ ] 上传超过300KB的文件失败（返回错误提示）
- [ ] materialType为"0"时，文件保存到background目录
- [ ] materialType为"1"时，文件保存到popup目录
- [ ] 返回的URL格式正确（包含服务器地址）
- [ ] 文件名使用UUID命名，避免冲突

---

### 4. POST /material/pool - 新增素材

**接口说明**：新增素材池记录

**请求方式**：`POST`

**请求URL**：`http://localhost:8080/material/pool`

**请求参数（JSON）**：
```json
{
  "title": "素材标题",
  "materialType": "0",
  "materialUrl": "/profile/upload/material/background/2025/01/01/xxx.jpg",
  "fileSize": 102400,
  "fileExt": "jpg",
  "status": "0",
  "delFlag": "0",
  "remark": "备注信息"
}
```

**请求头**：
```
Authorization: Bearer {token}
Content-Type: application/json
```

**curl命令示例**：
```bash
curl -X POST "http://localhost:8080/material/pool" \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "测试素材",
    "materialType": "0",
    "materialUrl": "/profile/upload/material/background/2025/01/01/test.jpg",
    "fileSize": 102400,
    "fileExt": "jpg",
    "status": "0",
    "delFlag": "0",
    "remark": "测试备注"
  }'
```

**成功响应示例**：
```json
{
  "code": 200,
  "msg": "操作成功"
}
```

**测试要点**：
- [ ] 所有必填字段都有值时，新增成功
- [ ] title为空时，返回错误提示
- [ ] materialUrl为空时，能正常新增（允许为空）
- [ ] 自动填充createBy和createTime
- [ ] 返回的响应码为200
- [ ] 数据库中的记录正确创建

---

### 5. PUT /material/pool - 修改素材

**接口说明**：修改素材池记录

**请求方式**：`PUT`

**请求URL**：`http://localhost:8080/material/pool`

**请求参数（JSON）**：
```json
{
  "materialId": 1,
  "title": "修改后的素材标题",
  "materialType": "0",
  "materialUrl": "/profile/upload/material/background/2025/01/01/xxx.jpg",
  "fileSize": 204800,
  "fileExt": "jpg",
  "status": "0",
  "delFlag": "0",
  "remark": "修改后的备注"
}
```

**请求头**：
```
Authorization: Bearer {token}
Content-Type: application/json
```

**curl命令示例**：
```bash
curl -X PUT "http://localhost:8080/material/pool" \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "materialId": 1,
    "title": "修改后的测试素材",
    "materialType": "0",
    "materialUrl": "/profile/upload/material/background/2025/01/01/test.jpg",
    "fileSize": 204800,
    "fileExt": "jpg",
    "status": "0",
    "delFlag": "0",
    "remark": "修改后的备注"
  }'
```

**成功响应示例**：
```json
{
  "code": 200,
  "msg": "操作成功"
}
```

**测试要点**：
- [ ] materialId存在时，修改成功
- [ ] materialId不存在时，返回错误提示
- [ ] 修改后自动更新updateBy和updateTime
- [ ] 只传入需要修改的字段，其他字段保持不变
- [ ] 修改后的数据能正确保存到数据库

---

### 6. DELETE /material/pool/{materialIds} - 删除素材

**接口说明**：删除素材池记录（支持单个和批量删除，使用软删除）

**请求方式**：`DELETE`

**请求URL**：`http://localhost:8080/material/pool/{materialIds}`

**路径参数**：
- `materialIds`（必需）：素材ID，支持单个或多个（逗号分隔），如：`1` 或 `1,2,3`

**请求头**：
```
Authorization: Bearer {token}
Content-Type: application/json
```

**curl命令示例**：
```bash
# 单个删除
curl -X DELETE "http://localhost:8080/material/pool/1" \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json"

# 批量删除
curl -X DELETE "http://localhost:8080/material/pool/1,2,3" \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json"
```

**成功响应示例**：
```json
{
  "code": 200,
  "msg": "操作成功"
}
```

**测试要点**：
- [ ] 单个删除成功
- [ ] 批量删除成功
- [ ] 删除后，数据库中的del_flag字段设置为'2'
- [ ] 删除后，查询列表时不再显示（del_flag='2'的记录被过滤）
- [ ] 删除不存在的materialId时，返回错误提示
- [ ] 删除被配置引用的素材时，需要先检查关联关系（Service层已实现）

---

## 使用测试脚本

项目提供了自动化测试脚本：`test/api-test-4.1.1.sh`

**使用步骤**：

1. 修改脚本中的TOKEN变量（先登录获取token）
   ```bash
   TOKEN="Bearer xxxxx"  # 替换为实际的token
   ```

2. 给脚本添加执行权限
   ```bash
   chmod +x test/api-test-4.1.1.sh
   ```

3. 运行测试脚本
   ```bash
   ./test/api-test-4.1.1.sh
   ```

脚本会自动测试所有6个接口，并输出测试结果。

---

## 使用Swagger UI测试

1. 访问Swagger UI：`http://localhost:8080/swagger-ui.html`

2. 找到"素材池管理"标签

3. 点击"Authorize"按钮，输入token（不需要"Bearer "前缀）

4. 逐个测试各个接口

5. 查看接口文档和参数说明

---

## 常见问题

### 1. 401 Unauthorized
**原因**：Token无效或已过期  
**解决**：重新登录获取新的token

### 2. 404 Not Found
**原因**：接口路径不正确或服务未启动  
**解决**：检查URL路径和服务状态

### 3. 文件上传失败
**原因**：文件过大、格式不支持或目录权限问题  
**解决**：检查文件大小（≤300KB）、格式（jpg/png/gif）、目录权限

### 4. 数据库连接错误
**原因**：数据库配置不正确或未启动  
**解决**：检查application.yml中的数据库配置

---

## 测试检查清单

- [ ] GET /material/pool/list - 查询列表接口测试通过
- [ ] GET /material/pool/{materialId} - 查询详情接口测试通过
- [ ] POST /material/pool/upload - 上传图片接口测试通过
- [ ] POST /material/pool - 新增素材接口测试通过
- [ ] PUT /material/pool - 修改素材接口测试通过
- [ ] DELETE /material/pool/{materialIds} - 删除素材接口测试通过
- [ ] 所有接口的异常情况测试通过
- [ ] 权限验证测试通过（需要登录）

---

## 测试报告模板

```
测试时间：2025-01-01
测试人员：[姓名]
测试环境：localhost:8080

测试结果：
1. GET /material/pool/list - [通过/失败] - [备注]
2. GET /material/pool/{materialId} - [通过/失败] - [备注]
3. POST /material/pool/upload - [通过/失败] - [备注]
4. POST /material/pool - [通过/失败] - [备注]
5. PUT /material/pool - [通过/失败] - [备注]
6. DELETE /material/pool/{materialIds} - [通过/失败] - [备注]

问题记录：
1. [问题描述]

建议：
1. [改进建议]
```

---

**测试完成后，请更新任务清单中的复选框，标记4.1.1章节的所有测试项为完成。**

