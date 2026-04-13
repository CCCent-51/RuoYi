# 日志分析中心 - 接口规范文档

## 📋 基本信息

**基础路径：** `/analytics`  
**版本：** v1.0  
**响应格式：** JSON  

---

## 🔧 通用规范

### 统一响应格式

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": { }
}
```

### 状态码说明

| 状态码 | 说明 |
|--------|------|
| 200 | 成功 |
| 400 | 参数错误 |
| 401 | 未授权 |
| 403 | 无权限 |
| 500 | 服务器错误 |

### 通用参数

| 参数名 | 类型 | 说明 | 可选值 |
|--------|------|------|--------|
| timeRange | String | 时间范围 | today/week/month/all |
| startDate | String | 开始日期 | yyyy-MM-dd |
| endDate | String | 结束日期 | yyyy-MM-dd |
| granularity | String | 时间粒度 | hour/day/week/month |

---

## 📊 一、分析概览接口

### 1.1 概览统计

**接口地址：** `GET /dashboard/overview`

**请求参数：**
- `timeRange`: 时间范围（可选，默认 `today`）

**请求示例：**
```http
GET /analytics/dashboard/overview?timeRange=today
```

**响应示例：**
```json
{
  "code": 200,
  "data": {
    "loginStats": {
      "totalLogins": 1250,
      "successRate": 96.8,
      "activeUsers": 85,
      "failedLogins": 40,
      "compareLastPeriod": {
        "totalLogins": "+12.5%",
        "successRate": "+2.3%"
      }
    },
    "operationStats": {
      "totalOperations": 5600,
      "successRate": 98.5,
      "avgResponseTime": 156,
      "abnormalCount": 85
    }
  }
}
```

---

### 1.2 登录趋势

**接口地址：** `GET /dashboard/login-trend`

**请求参数：**
- `timeRange`: 时间范围（可选，默认 `week`）
- `granularity`: 时间粒度（可选）

**响应示例：**
```json
{
  "code": 200,
  "data": {
    "xAxis": ["04-04", "04-05", "04-06", "04-07"],
    "series": [
      {"name": "成功登录", "data": [120, 150, 180, 165]},
      {"name": "失败登录", "data": [5, 8, 3, 6]}
    ]
  }
}
```

---

### 1.3 地理分布

**接口地址：** `GET /dashboard/geo-distribution`

**请求参数：**
- `timeRange`: 时间范围（可选，默认 `week`）

**响应示例：**
```json
{
  "code": 200,
  "data": {
    "provinceData": [
      {"name": "北京", "value": 450},
      {"name": "上海", "value": 320}
    ]
  }
}
```

---

### 1.4 实时操作流

**接口地址：** `GET /dashboard/recent-operations`

**请求参数：**
- `limit`: 返回条数，默认 10

**响应示例：**
```json
{
  "code": 200,
  "data": {
    "operations": [
      {
        "operName": "admin",
        "title": "用户管理",
        "businessType": "修改",
        "status": "成功",
        "operTime": "2026-04-10 15:30:25",
        "costTime": 120
      }
    ]
  }
}
```

---

## 🔑 二、登录趋势接口

### 2.1 登录趋势详细

**接口地址：** `GET /login/trend`

**请求参数：**
- `startDate`: 开始日期（可选）
- `endDate`: 结束日期（可选）
- `granularity`: 时间粒度（可选，默认 `day`）

**响应示例：**
```json
{
  "code": 200,
  "data": {
    "trend": {
      "xAxis": ["04-04", "04-05", "04-06"],
      "series": [
        {"name": "成功登录", "data": [120, 150, 180]},
        {"name": "失败登录", "data": [5, 8, 3]}
      ]
    },
    "summary": {
      "totalLogins": 1250,
      "avgDailyLogins": 178,
      "peakDay": "2026-04-10",
      "peakCount": 205
    }
  }
}
```

---

### 2.2 时段热力图

**接口地址：** `GET /login/heatmap`

**请求参数：**
- `timeRange`: week/month（可选，默认 `week`）

**响应示例：**
```json
{
  "code": 200,
  "data": {
    "heatmapData": [
      {"hour": 0, "day": 1, "value": 5},
      {"hour": 9, "day": 1, "value": 120},
      {"hour": 14, "day": 2, "value": 95}
    ]
  }
}
```

**字段说明：**
- `day`: 1-7（周一到周日）
- `hour`: 0-23（小时）
- `value`: 登录次数

---

### 2.3 Top 活跃用户

**接口地址：** `GET /login/top-users`

**请求参数：**
- `timeRange`: 时间范围（可选，默认 `week`）
- `limit`: 返回条数（可选，默认 10）

**响应示例：**
```json
{
  "code": 200,
  "data": {
    "topUsers": [
      {
        "userName": "admin",
        "loginCount": 45,
        "successRate": 100.0,
        "lastLoginTime": "2026-04-10 15:30:00",
        "lastLoginLocation": "北京"
      }
    ]
  }
}
```

---

## 🌍 三、地理分布接口

### 3.1 地理分布详细

**接口地址：** `GET /login/geo-distribution`

**请求参数：**
- `timeRange`: 时间范围（可选，默认 `week`）

**响应示例：**
```json
{
  "code": 200,
  "data": {
    "mapData": {
      "provinceData": [
        {"name": "北京", "value": 450},
        {"name": "上海", "value": 320}
      ]
    },
    "cityTop10": [
      {
        "city": "北京市海淀区",
        "count": 180,
        "percentage": 14.4
      }
    ],
    "summary": {
      "totalLocations": 45,
      "topLocation": "北京",
      "topLocationCount": 450
    }
  }
}
```

---

### 3.2 异地登录检测

**接口地址：** `GET /login/abnormal-location`

**请求参数：**
- `timeRange`: 时间范围（可选，默认 `week`）

**响应示例：**
```json
{
  "code": 200,
  "data": {
    "abnormalLogins": [
      {
        "userName": "admin",
        "location1": "北京",
        "time1": "2026-04-10 10:30:00",
        "location2": "上海",
        "time2": "2026-04-10 11:45:00",
        "timeDiff": "1小时15分钟",
        "riskLevel": "medium"
      }
    ],
    "summary": {
      "total": 5,
      "high": 2,
      "medium": 3
    }
  }
}
```

---

## 💻 四、设备统计接口

### 4.1 设备环境统计

**接口地址：** `GET /login/device-stats`

**请求参数：**
- `timeRange`: 时间范围（可选，默认 `month`）

**响应示例：**
```json
{
  "code": 200,
  "data": {
    "browsers": [
      {
        "name": "Chrome",
        "value": 650,
        "percentage": 65.0
      }
    ],
    "os": [
      {
        "name": "Windows 10",
        "value": 500,
        "percentage": 50.0
      }
    ],
    "crossAnalysis": [
      {
        "browser": "Chrome",
        "os": "Windows 10",
        "count": 400
      }
    ]
  }
}
```

---

## 🔒 五、安全审计接口

### 5.1 安全预警分析

**接口地址：** `GET /login/security-alerts`

**请求参数：**
- `timeRange`: 时间范围（可选，默认 `week`）
- `alertType`: bruteForce/abnormalTime/all（可选，默认 `all`）

**响应示例：**
```json
{
  "code": 200,
  "data": {
    "alerts": [
      {
        "type": "bruteForce",
        "level": "high",
        "ipaddr": "192.168.1.100",
        "userName": "admin",
        "failedCount": 10,
        "timeWindow": "5分钟内",
        "firstAttempt": "2026-04-10 15:25:00",
        "lastAttempt": "2026-04-10 15:30:00",
        "location": "北京"
      }
    ],
    "summary": {
      "total": 15,
      "high": 5,
      "medium": 8,
      "low": 2
    }
  }
}
```

**预警类型说明：**
- `bruteForce`: 暴力破解（5分钟内失败5次以上）
- `abnormalTime`: 异常时段（凌晨登录）
- `abnormalLocation`: 异地登录

**风险等级：**
- `high`: 高危
- `medium`: 中危
- `low`: 低危

---

### 5.2 失败登录分析

**接口地址：** `GET /login/failure-analysis`

**请求参数：**
- `timeRange`: 时间范围（可选，默认 `week`）

**响应示例：**
```json
{
  "code": 200,
  "data": {
    "failureReasons": [
      {
        "reason": "密码错误",
        "count": 120,
        "percentage": 60.0
      }
    ],
    "failedIpTop10": [
      {
        "ipaddr": "192.168.1.100",
        "count": 25,
        "location": "北京"
      }
    ],
    "failedUserTop10": [
      {
        "userName": "test",
        "count": 30
      }
    ],
    "summary": {
      "totalFailed": 200,
      "uniqueIp": 45,
      "uniqueUser": 28
    }
  }
}
```

---

## 📝 六、SQL 查询示例

### 6.1 登录统计基础查询

```sql
-- 今日登录统计
SELECT 
  COUNT(*) as total_logins,
  COUNT(DISTINCT user_name) as active_users,
  SUM(CASE WHEN status = '0' THEN 1 ELSE 0 END) as success_count,
  SUM(CASE WHEN status = '1' THEN 1 ELSE 0 END) as failed_count,
  ROUND(SUM(CASE WHEN status = '0' THEN 1 ELSE 0 END) * 100.0 / COUNT(*), 2) as success_rate
FROM sys_logininfor
WHERE DATE(login_time) = CURDATE();
```

### 6.2 登录趋势查询

```sql
-- 最近7天登录趋势（按天）
SELECT 
  DATE_FORMAT(login_time, '%m-%d') as date,
  SUM(CASE WHEN status = '0' THEN 1 ELSE 0 END) as success_count,
  SUM(CASE WHEN status = '1' THEN 1 ELSE 0 END) as fail_count
FROM sys_logininfor
WHERE login_time >= DATE_SUB(NOW(), INTERVAL 7 DAY)
GROUP BY DATE_FORMAT(login_time, '%Y-%m-%d')
ORDER BY date;
```

### 6.3 时段热力图查询

```sql
-- 最近7天的时段热力图
SELECT 
  DAYOFWEEK(login_time) as day,
  HOUR(login_time) as hour,
  COUNT(*) as value
FROM sys_logininfor
WHERE login_time >= DATE_SUB(NOW(), INTERVAL 7 DAY)
GROUP BY day, hour
ORDER BY day, hour;
```

### 6.4 Top 活跃用户查询

```sql
-- Top 10 活跃用户
SELECT 
  user_name,
  COUNT(*) as login_count,
  ROUND(SUM(CASE WHEN status = '0' THEN 1 ELSE 0 END) * 100.0 / COUNT(*), 2) as success_rate,
  MAX(login_time) as last_login_time,
  (SELECT login_location FROM sys_logininfor t2 
   WHERE t2.user_name = t1.user_name 
   ORDER BY login_time DESC LIMIT 1) as last_login_location
FROM sys_logininfor t1
WHERE login_time >= DATE_SUB(NOW(), INTERVAL 7 DAY)
GROUP BY user_name
ORDER BY login_count DESC
LIMIT 10;
```

### 6.5 地理分布查询

```sql
-- 省份统计
SELECT 
  SUBSTRING_INDEX(login_location, ' ', 1) as province,
  COUNT(*) as count
FROM sys_logininfor
WHERE login_time >= DATE_SUB(NOW(), INTERVAL 7 DAY)
  AND login_location != ''
GROUP BY province
ORDER BY count DESC;
```

### 6.6 设备统计查询

```sql
-- 浏览器统计
SELECT 
  browser,
  COUNT(*) as value,
  ROUND(COUNT(*) * 100.0 / (SELECT COUNT(*) FROM sys_logininfor 
    WHERE login_time >= DATE_SUB(NOW(), INTERVAL 1 MONTH)), 2) as percentage
FROM sys_logininfor
WHERE login_time >= DATE_SUB(NOW(), INTERVAL 1 MONTH)
  AND browser != ''
GROUP BY browser
ORDER BY value DESC;

-- 操作系统统计
SELECT 
  os,
  COUNT(*) as value,
  ROUND(COUNT(*) * 100.0 / (SELECT COUNT(*) FROM sys_logininfor 
    WHERE login_time >= DATE_SUB(NOW(), INTERVAL 1 MONTH)), 2) as percentage
FROM sys_logininfor
WHERE login_time >= DATE_SUB(NOW(), INTERVAL 1 MONTH)
  AND os != ''
GROUP BY os
ORDER BY value DESC;
```

### 6.7 暴力破解检测查询

```sql
-- 5分钟内失败登录超过5次的IP
SELECT 
  ipaddr,
  user_name,
  COUNT(*) as failed_count,
  MIN(login_time) as first_attempt,
  MAX(login_time) as last_attempt,
  MAX(login_location) as location
FROM sys_logininfor
WHERE status = '1'
  AND login_time >= DATE_SUB(NOW(), INTERVAL 1 HOUR)
GROUP BY ipaddr, user_name
HAVING failed_count >= 5
  AND TIMESTAMPDIFF(MINUTE, MIN(login_time), MAX(login_time)) <= 5
ORDER BY failed_count DESC;
```

### 6.8 异常时段登录查询

```sql
-- 凌晨登录检测（23:00-05:00）
SELECT 
  user_name,
  login_time,
  login_location,
  ipaddr
FROM sys_logininfor
WHERE status = '0'
  AND (HOUR(login_time) >= 23 OR HOUR(login_time) <= 5)
  AND login_time >= DATE_SUB(NOW(), INTERVAL 7 DAY)
ORDER BY login_time DESC;
```

---

## 🔧 七、开发建议

### 7.1 性能优化

**数据库索引：**
```sql
-- 建议添加的索引
ALTER TABLE sys_logininfor ADD INDEX idx_user_name (user_name);
ALTER TABLE sys_logininfor ADD INDEX idx_ipaddr (ipaddr);
ALTER TABLE sys_logininfor ADD INDEX idx_user_time (user_name, login_time);
ALTER TABLE sys_logininfor ADD INDEX idx_status_time (status, login_time);
```

**缓存策略：**
- 概览统计数据：缓存 5 分钟
- 趋势数据：缓存 15 分钟
- 设备统计：缓存 1 小时
- 实时操作流：不缓存

### 7.2 分页建议

对于可能返回大量数据的接口，建议添加分页参数：

```json
{
  "pageNum": 1,
  "pageSize": 10,
  "total": 100
}
```

### 7.3 错误处理

```json
{
  "code": 400,
  "msg": "时间范围参数错误",
  "data": null
}
```

常见错误码：
- `400`: 参数错误
- `401`: 未登录
- `403`: 无权限
- `500`: 服务器内部错误

---

## 📋 八、接口清单

| 序号 | 接口路径 | 方法 | 说明 | 优先级 |
|------|----------|------|------|--------|
| 1 | /dashboard/overview | GET | 概览统计 | P0 |
| 2 | /dashboard/login-trend | GET | 登录趋势 | P0 |
| 3 | /dashboard/geo-distribution | GET | 地理分布 | P0 |
| 4 | /dashboard/recent-operations | GET | 实时操作 | P1 |
| 5 | /login/trend | GET | 登录趋势详细 | P0 |
| 6 | /login/heatmap | GET | 时段热力图 | P1 |
| 7 | /login/top-users | GET | Top用户 | P1 |
| 8 | /login/geo-distribution | GET | 地理详细 | P0 |
| 9 | /login/abnormal-location | GET | 异地登录 | P1 |
| 10 | /login/device-stats | GET | 设备统计 | P0 |
| 11 | /login/security-alerts | GET | 安全预警 | P0 |
| 12 | /login/failure-analysis | GET | 失败分析 | P1 |

**优先级说明：**
- P0：核心功能，必须实现
- P1：重要功能，优先实现
- P2：增强功能，可延后

---

## 🧪 九、测试用例

### 9.1 概览统计测试

**测试场景：** 查询今日统计

**请求：**
```http
GET /analytics/dashboard/overview?timeRange=today
```

**预期响应：**
- 状态码：200
- 包含 loginStats 和 operationStats
- 各项指标为数字类型
- 成功率在 0-100 之间

---

### 9.2 边界测试

**测试场景：** 无数据情况

**请求：**
```http
GET /analytics/login/trend?startDate=1970-01-01&endDate=1970-01-02
```

**预期响应：**
```json
{
  "code": 200,
  "data": {
    "xAxis": [],
    "series": []
  }
}
```

---

## 📞 十、技术支持

**文档版本：** v1.0.0  
**最后更新：** 2026-04-10  

**联系方式：**
- 后端开发：开发团队
- 前端开发：开发团队
- 接口问题：提交 Issue

---

## 📚 附录

### A. 时间格式说明
- 日期格式：`yyyy-MM-dd`（如：2026-04-10）
- 时间格式：`yyyy-MM-dd HH:mm:ss`（如：2026-04-10 15:30:25）

### B. 业务类型枚举
```java
public enum BusinessType {
    OTHER(0, "其它"),
    INSERT(1, "新增"),
    UPDATE(2, "修改"),
    DELETE(3, "删除"),
    GRANT(4, "授权"),
    EXPORT(5, "导出"),
    IMPORT(6, "导入"),
    FORCE(7, "强退"),
    GENCODE(8, "生成代码"),
    CLEAN(9, "清空数据");
}
```

### C. 状态枚举
```java
// 登录状态
public enum LoginStatus {
    SUCCESS("0", "成功"),
    FAIL("1", "失败");
}

// 操作状态
public enum OperStatus {
    SUCCESS(0, "正常"),
    FAIL(1, "异常");
}
```
