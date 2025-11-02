# 素材管理模块接口测试资源

本目录包含素材管理模块（4.1.1章节）的接口测试相关资源。

## 📁 文件说明

### 1. API测试指南-4.1.1.md
**用途**：详细的接口测试指南文档  
**内容**：
- 6个接口的详细测试说明
- 每个接口的请求参数、响应示例
- curl命令示例
- 测试要点清单
- 常见问题解答

**使用方式**：打开文档，按照指南逐个测试接口

---

### 2. api-test-4.1.1.sh
**用途**：自动化测试脚本（bash）  
**功能**：
- 自动测试所有6个接口
- 自动创建测试图片文件
- 自动提取新增的materialId用于后续测试
- 彩色输出测试结果

**使用步骤**：
1. 先登录获取token
2. 修改脚本中的TOKEN变量
3. 运行脚本：
   ```bash
   chmod +x test/api-test-4.1.1.sh
   ./test/api-test-4.1.1.sh
   ```

---

### 3. material-pool-api.postman_collection.json
**用途**：Postman测试集合文件  
**功能**：
- 包含所有6个接口的测试请求
- 已配置环境变量和认证
- 支持变量传递（如materialId）

**使用步骤**：
1. 打开Postman
2. 导入集合：`Import` -> 选择 `material-pool-api.postman_collection.json`
3. 设置环境变量：
   - `base_url`: `http://localhost:8080`
   - `token`: 登录后获取的token（格式：`Bearer xxxxx`）
4. 运行测试集合

---

### 4. 测试报告模板-4.1.1.md
**用途**：测试报告模板  
**内容**：
- 测试信息记录表格
- 每个接口的详细测试用例模板
- 问题记录表格
- 改进建议表格

**使用方式**：
- 复制模板文件
- 填写测试结果
- 记录发现的问题
- 生成最终的测试报告

---

## 🚀 快速开始

### 方式一：使用Swagger UI测试（推荐）

1. 启动后端服务
   ```bash
   mvn spring-boot:run
   ```

2. 访问Swagger UI
   ```
   http://localhost:8080/swagger-ui.html
   ```

3. 登录获取token
   - 找到登录接口：`POST /login`
   - 使用账号：`admin` / `admin123`
   - 从响应中获取token

4. 在Swagger UI中测试
   - 点击"Authorize"按钮
   - 输入token（不需要"Bearer "前缀）
   - 找到"素材池管理"标签
   - 逐个测试各个接口

---

### 方式二：使用Postman测试

1. 导入测试集合
   ```
   File -> Import -> 选择 material-pool-api.postman_collection.json
   ```

2. 配置环境变量
   - `base_url`: `http://localhost:8080`
   - `token`: 登录后获取的token

3. 运行测试集合

---

### 方式三：使用测试脚本

1. 登录获取token
   ```bash
   curl -X POST "http://localhost:8080/login" \
     -H "Content-Type: application/json" \
     -d '{"username":"admin","password":"admin123"}'
   ```

2. 修改脚本中的TOKEN变量
   ```bash
   vim test/api-test-4.1.1.sh
   # 找到 TOKEN="" 这一行，替换为实际的token
   ```

3. 运行测试脚本
   ```bash
   chmod +x test/api-test-4.1.1.sh
   ./test/api-test-4.1.1.sh
   ```

---

### 方式四：使用curl命令手动测试

参考 `API测试指南-4.1.1.md` 中的curl命令示例，手动执行测试。

---

## 📋 测试清单

测试前，请确保：

- [ ] 后端服务已启动（http://localhost:8080）
- [ ] MySQL数据库已配置并运行
- [ ] Redis已配置并运行
- [ ] 已登录并获取token
- [ ] 数据库表已创建（material_pool, material_config, material_config_relation）

---

## 📝 测试接口列表

### 素材池接口（4.1.1章节）

1. **GET /material/pool/list** - 查询列表
   - 支持分页
   - 支持条件查询（title, materialType, status）

2. **GET /material/pool/{materialId}** - 查询详情
   - 根据素材ID查询详细信息

3. **POST /material/pool/upload** - 上传图片
   - 支持jpg、png、gif格式
   - 最大300KB
   - 根据materialType保存到不同目录

4. **POST /material/pool** - 新增素材
   - 新增素材池记录

5. **PUT /material/pool** - 修改素材
   - 修改素材池记录

6. **DELETE /material/pool/{materialIds}** - 删除素材
   - 支持单个和批量删除
   - 使用软删除（del_flag='2'）

---

## 🔍 测试要点

每个接口的详细测试要点，请参考 `API测试指南-4.1.1.md`。

### 通用测试要点

1. **权限验证**
   - 未登录时返回401
   - 登录后可以正常访问

2. **参数验证**
   - 必填参数缺失时返回错误
   - 参数类型错误时返回错误
   - 参数格式错误时返回错误

3. **数据验证**
   - 返回的数据格式正确
   - 返回的数据内容正确
   - 数据库中的数据正确

4. **异常处理**
   - 不存在的ID返回错误
   - 空数据返回空数组或null
   - 服务器异常时返回错误信息

---

## 📊 测试结果记录

完成测试后，请：

1. 使用 `测试报告模板-4.1.1.md` 记录测试结果
2. 更新任务清单中的测试状态
3. 记录发现的问题和改进建议

---

## ❓ 常见问题

### Q1: 如何获取token？
A: 登录接口返回的响应中包含token，格式通常为：`Bearer xxxxx`。  
   在Postman中，可以使用"Tests"标签提取token并保存为环境变量。

### Q2: 401 Unauthorized错误？
A: 检查token是否正确、是否已过期。重新登录获取新的token。

### Q3: 文件上传失败？
A: 检查：
   - 文件大小是否超过300KB
   - 文件格式是否为jpg/png/gif
   - 上传目录权限是否正确

### Q4: 数据库连接错误？
A: 检查：
   - application.yml中的数据库配置
   - 数据库服务是否已启动
   - 数据库表是否已创建

---

## 📚 相关文档

- **任务清单**：`doc/素材管理模块开发任务清单.md`
- **API文档**：访问 `http://localhost:8080/swagger-ui.html`
- **代码文档**：查看Controller、Service、Mapper的注释

---

## 🎯 下一步

完成4.1.1章节测试后，继续测试：

- **4.1.2章节**：素材配置接口测试
- **4.1.3章节**：Swagger文档测试
- **4.2章节**：前端功能测试

---

**最后更新**：2025-01-01  
**维护人**：Auto

