# MiniWAF API 接口文档

## 概述

MiniWAF 是一个基于SpringBoot的Web应用防火墙系统，提供完整的RESTful API接口用于WAF管理和配置。

**基础信息:**
- API 版本: v1.0
- 基础URL: `http://localhost:9191/api`
- 认证方式: JWT Bearer Token
- 数据格式: JSON
- 字符编码: UTF-8

## 通用响应格式

所有API接口都使用统一的响应格式：

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

**响应字段说明:**
- `code`: 状态码 (200=成功, 其他=失败)
- `message`: 响应消息
- `data`: 响应数据

**常见状态码:**

- `200`: 操作成功
- `401`: 未授权访问
- `403`: 权限不足
- `404`: 资源不存在
- `500`: 服务器内部错误

---

## 1. 认证接口

### 1.1 用户登录

**接口地址:** `POST /api/auth/login`

**请求参数:**
```json
{
  "username": "admin",
  "password": "password123"
}
```

**响应示例:**
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "role": "admin",
    "userId": 2,
    "email": "admin@example.com",
    "username": "admin",
    "token": "eyJhbGciOiJIUzUxMiJ9.eyJyb2xlIjoiYWRtaW4iLCJ1c2VySWQiOjIsInVzZXJuYW1lIjoiYWRtaW4iLCJzdWIiOiJhZG1pbiIsImlhdCI6MTc1NTI0NjI4MSwiZXhwIjoxNzU1MzMyNjgxfQ.ubBfRtPTg4JFUhqrFiFf97RGBHzLW6CCPqDSxULbzUTyhcrKQNoyE6HdQOFa1qt9aX7BD_zvizj078xYnZStQw"
  }
}
```

**错误响应:**
```json
{
  "code": 401,
  "message": "用户名或密码错误"
}
```

---

## 2. 用户管理接口

### 2.1 获取用户列表

**接口地址:** `GET /api/user/list`s

**请求头:**
```
Authorization: Bearer {token}
```

**响应示例:**
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "userId": 1,
      "username": "admin",
      "email": "admin@example.com",
      "role": "admin",
      "status": "active",
      "lastLogin": 1755246281692,
      "createdAt": 1755245656356,
      "updatedAt": 1755245656356
    }
  ]
}
```

### 2.2 创建用户

**接口地址:** `POST /api/user/create`

**请求参数:**

```json
{
  "username": "testuser",
  "password": "password123",
  "email": "test@example.com",
  "role": "user",
  "status": "active"
}
```

**响应示例**

```josn
{
  "code": 200,
  "message": "success",
  "data": "用户创建成功"
}
```



### 2.3 更新用户

**接口地址:** `POST /api/user/update`

**请求参数:**
```json
{
  "userId": 3,
  "username": "testuser",
  "password": "testpassword",
  "email": "newemail@example.com",
  "role": "user",
  "status": "active"
}
```

**响应示例**

```json
{
  "code": 200,
  "message": "success",
  "data": "用户更新成功"
}
```



### 2.4 删除用户

**接口地址:** `GET /api/user/del`

**请求参数:**

`userId`: 用户ID (query参数)

### 2.5 修改密码

**接口地址:** `POST /api/user/change-password`

**请求参数:**
```json
{
  "userId": "1",
  "oldPassword": "oldpass123",
  "newPassword": "newpass123"
}
```

---

## 3. WAF站点管理接口

### 3.1 获取站点列表

**接口地址:** `GET /api/waf/lists`

**响应示例:**
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "siteId": 1,
      "targetIp": "192.168.91.131",
      "targetPort": 8080,
      "localPort": 8888,
      "https": false,
      "protectLevel": 3,
      "ccProtectEnable": true,
      "ccThreshold": 3,
      "ccWindow": 60,
      "status": false,
      "createdAt": 0,
      "updatedAt": 1755227050681
    }
  ]
}
```

### 3.2 获取单个站点

**接口地址:** `GET /api/waf/get`

**请求参数:**
- `siteId`: 站点ID (query参数)

**响应示例**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "siteId": 1,
    "targetIp": "192.168.91.131",
    "targetPort": 8080,
    "localPort": 8888,
    "https": false,
    "protectLevel": 3,
    "ccProtectEnable": true,
    "ccThreshold": 3,
    "ccWindow": 60,
    "status": false,
    "createdAt": 0,
    "updatedAt": 1755227050681
  }
}
```



### 3.3 创建站点

**接口地址:** `POST /api/waf/create`

**请求参数:**
```json
{
  "targetIp": "127.0.0.1", #反向代码的目标ip
  "targetPort": 9890,  #目标站点端口
  "localPort": 7887, #本地监听端口
  "https": false,   #目标站点是否是https的
  "backendTrustCertPath": "", #如果是https则上传证书文件
  "protectLevel": 3, #保护等级 0只代理检测不拦截 1低保护 2中保护 3高保护
  "ccProtectEnable": true, 是否开启cc防护
  "ccThreshold": 100, cc防护频率
  "ccWindow": 60  cc防护窗口时间 秒为单位
}
```

**字段说明:**
- `targetIp`: 目标服务器IP地址
- `targetPort`: 目标服务器端口 (1-65535)
- `localPort`: 本地监听端口 (1-65535)
- `https`: 是否启用HTTPS
- `backendTrustCertPath`: SSL证书路径
- `protectLevel`: 防护等级 (0=仅代理, 1=低防护, 2=中防护, 3=高防护)
- `ccProtectEnable`: 是否开启CC防护
- `ccThreshold`: CC防护阈值
- `ccWindow`: CC防护时间窗口(秒)

### 3.4 更新站点

**接口地址:** `POST /api/waf/update/site`

### 3.5 启动站点

**接口地址:** `GET /api/waf/start`

**请求参数:**
- `siteId`: 站点ID (query参数)

### 3.6 停止站点

**接口地址:** `GET /api/waf/stop`

**请求参数:**
- `siteId`: 站点ID (query参数)

### 3.7 更新防护等级

**接口地址:** `GET /api/waf/update/level`

**请求参数:**
- `siteId`: 站点ID (query参数)
- `level`: 防护等级 (query参数)

### 3.8 上传SSL证书

**接口地址:** `POST /api/waf/upload/crt`

**请求类型:** `multipart/form-data`

**请求参数:**
- `file`: 证书文件 (.crt格式)

**响应示例:**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "path": "uploads/certs/example.crt"
  }
}
```

---

## 4. 规则管理接口

### 4.1 全局规则管理

#### 4.1.1 获取全局规则列表

**接口地址:** `POST /api/rule/global/lists`

**请求参数:**

```json
{
  "size": 10,
  "page": 1,
  "enable": true,
  "dangerLevel": 4,
  "attackType": 2,
  "pattern": ""
}
```

**字段说明:**

- `size`: 获取条数
- `page`: 获取第几页
- `enable`: 规则是否开启
- `dangerLevel`: 保护等级
- `pattern`: 匹配字段

**响应示例:**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "records": [
      {
        "ruleId": 1,
        "fieldType": "url",
        "matchType": "contains",
        "pattern": "admin",
        "action": "block",
        "enabled": true,
        "dangerLevel": 3,
        "attackType": 7,
        "createdAt": 1703000000000,
        "updatedAt": 1703123456789
      }
    ],
    "total": 1
  }
}
```

#### 4.1.2 添加全局规则

**接口地址:** `POST /api/rule/global/add`

**请求参数:**
```json
{
  "fieldType": "url",
  "matchType": "regex",
  "pattern": "\\.(php|jsp|asp)$",
  "action": "block",
  "dangerLevel": 2,
  "attackType": 3
}
```

**字段说明:**
- `fieldType`: 检测字段 (uri/header/args/args_get/args_post/request_body/cookie)
- `matchType`: 匹配方式 (contains / regex / equals)
- `pattern`: 匹配模式
- `action`: 执行动作 (block/log)
- `dangerLevel`: 危险等级 (1=低危, 2=中危, 3=高危, 4=严重)
- `attackType`: 攻击类型 (1-7)

#### 4.1.3 更新全局规则

**接口地址:** `POST /api/rule/global/update`

**请求参数:**
```json
{
  "ruleId": 1,
  "fieldType": "url",
  "matchType": "contains",
  "pattern": "admin",
  "action": "log",
  "enabled": false
}
```

#### 4.1.4 删除全局规则

**接口地址:** `GET /api/rule/global/delete`

**请求参数:**
- `ruleId`: 规则ID (query参数)

### 4.2 站点规则管理

#### 4.2.1 获取站点规则列表

**接口地址:** `POST /api/rule/site/lists`

```json
{
  "siteId":1
  "size": 10,
  "page": 1,
  "enable": true,
  "dangerLevel": 4,
  "attackType": 2,
  "pattern": ""
}
```



**请求参数 (query):**

- `siteId`: 站点ID
- `page`: 页码
- `size`: 每页数量
- `enable`: 规则是否开启
- `dangerLevel`: 保护等级
- `pattern`: 匹配字段

#### 4.2.2 添加站点规则

**接口地址:** `POST /api/rule/site/add`

**请求参数:**
```json
{
  "siteId": 1,
  "fieldType": "header",
  "matchType": "contains",
  "pattern": "sqlmap",
  "action": "block",
  "dangerLevel": 4,
  "attackType": 1
}
```

#### 4.2.3 更新站点规则

**接口地址:** `POST /api/rule/site/update`

#### 4.2.4 删除站点规则

**接口地址:** `GET /api/rule/site/delete`

**请求参数:**
- `ruleId`: 规则ID (query参数)

---

## 5. IP访问控制接口

### 5.1 获取IP规则列表

**接口地址:** `POST /api/acl/lists`

**请求参数:**
```json
{
  "page": 1,
  "size": 10,
    "siteId":1,
    "listType":1,
    "ipAddress"127.0.0.1
}
```

什么条件不需要就什么条件为空就可以了 可以全为空只传{}

**响应示例:**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "records": [
      {
        "id": 1,
        "siteId": 0,
        "ipAddress": "192.168.1.100",
        "listType": 1,
        "description": "办公网段白名单",
        "enabled": true,
        "expiresAt": 4102415999000,
        "createdAt": 1703000000000,
        "updatedAt": 1703123456789,
        "createdBy": "admin"
      }
    ]
  }
}
```

### 5.2 添加IP规则

**接口地址:** `POST /api/acl/add`

**请求参数:**
```json
{
  "siteId": 0,
  "ipAddress": "192.168.1.0/24",
  "listType": 1,
  "description": "办公网段",
  "enabled": true,
  "expiresAt": 4102415999000,
  "createdBy": "admin"
}
```

**字段说明:**
- `siteId`: 站点ID (0=全局规则)
- `ipAddress`: IP地址或CIDR网段
- `listType`: 列表类型 (1=白名单, 2=黑名单)
- `description`: 描述信息
- `enabled`: 是否启用
- `expiresAt`: 过期时间戳 (4102415999000=永不过期)也可以不写 不写也是默认永不过期
- `createdBy`: 创建者

### 5.3 更新IP规则

**接口地址:** `POST /api/acl/update`

```json
{
    "id": 1,
  "siteId": 0,
  "ipAddress": "192.168.1.0/24",
  "listType": 1,
  "description": "办公网段",
  "enabled": true,
  "expiresAt": 4102415999000,
}
```



### 5.4 删除IP规则

**接口地址:** `GET /api/acl/del`

**请求参数:**

`aclId`  参数：IP规则id

---

## 6. CC防护接口

### 6.1 获取CC记录列表(多条件分页查询)

**接口地址:** `POST /api/cc/lsits`

**请求参数:**

```json
{
  "page": 1,
  "size": 10,
    "siteId": 1,
    "ip": "127.0.0.1",
    "sortField": "windowStart"
}
```

参数描述

`page`第几页

`size`条数

`siteId`站点id

`ip`攻击ip

`sortField`排序方法 windowStart\lastRequest\requestCount

不需要的参数可以不写 可以直接请求{}

**响应示例:**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 1,
    "records": [
      {
        "id": 1,
        "siteId": 1,
        "ip": "127.0.0.1",
        "requestCount": 88,
        "windowStart": 1755143073571,
        "lastRequest": 1755143378615
      }
    ]
  }
}
```

### 6.2 删除CC记录

**接口地址:** `GET /api/cc/del`

**请求参数:**

`ccId` cc攻击id号

---

## 7. 日志查询接口

### 7.1 获取日志列表（多条件查询）

**接口地址:** `POST /api/log/lists`

**请求参数:**
```json
{
  "page": 1,
  "size": 20,
  "offset": 0,
  "limit": 20,
  "siteId": 1,
  "sourceIp": "192.168.1.200",
  "attackType": 1,
  "dangerLevel": 3,
  "startTime": 1703000000000,
  "endTime": 1703123456789
}
```

不需要的参数可以不写

```
/**
 * @param params 请求参数，支持以下字段：
 *       - size: 每页条数，默认10
 *       - page: 当前页码，默认1
 *       - siteId: 站点ID，精确匹配
 *       - sourceIp: 客户端IP，非空精确匹配
 *       - attackType: 攻击类型，精确匹配
 *       - dangerLevel: 危险等级，精确匹配
 *       - startTime: 开始时间（毫秒时间戳），查询 log_time 大于等于该值
 *       - endTime: 结束时间（毫秒时间戳），查询 log_time 小于等于该值
 * */
```

**响应示例:**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 4,
    "data": [
      {
        "logId": "6ec72e3c-3c49-40d0-b92d-ecbd7fb32c92",
        "siteId": 1,
        "sourceIp": "127.0.0.1:10519",
        "requestMethod": "POST",
        "host": "127.0.0.1:8888",
        "uri": "/vul/xss/xss_stored.php",
        "attackType": 2,
        "dangerLevel": 4,
        "action": "block"
      },
      {
        "logId": "18ee920a-5ff4-49c7-af09-a08d102223e3",
        "siteId": 1,
        "sourceIp": "127.0.0.1:9791",
        "requestMethod": "GET",
        "host": "127.0.0.1:8888",
        "uri": "/vul/xss/xss_reflected_get.php?message=1%3Cscript%3Ealert%281%29%3C%2Fs&submit=submit",
        "attackType": 2,
        "dangerLevel": 3,
        "action": "block"
      },
      {
        "logId": "b0d49574-2dca-4e4e-9df6-6a0d3ab0b171",
        "siteId": 1,
        "sourceIp": "127.0.0.1:8854",
        "requestMethod": "GET",
        "host": "127.0.0.1:8888",
        "uri": "/vul/dir/dir_list.php?title=../../etc/flag",
        "attackType": 3,
        "dangerLevel": 4,
        "action": "block"
      },
      {
        "logId": "1e9ecbe2-3529-424c-b87d-d72d828be552",
        "siteId": 1,
        "sourceIp": "127.0.0.1:8603",
        "requestMethod": "GET",
        "host": "127.0.0.1:8888",
        "uri": "/vul/sqli/sqli_str.php?name=1%27+union+select&submit=%E6%9F%A5%E8%AF%A2",
        "attackType": 1,
        "dangerLevel": 4,
        "action": "block"
      }
    ]
  }
}
```

### 7.2 获取单条日志详情

**接口地址:** `GET /api/log/log/{logId}`

**路径参数:**
- `logId`: 日志UUID

**响应示例:**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "logId": "18ee920a-5ff4-49c7-af09-a08d102223e3",
    "siteId": 1,
    "sourceIp": "127.0.0.1:9791",
    "requestMethod": "GET",
    "host": "127.0.0.1:8888",
    "uri": "/vul/xss/xss_reflected_get.php?message=1%3Cscript%3Ealert%281%29%3C%2Fs&submit=submit",
    "requestHeaders": "Host: 127.0.0.1:8888\nConnection: keep-alive\nPragma: no-cache\nCache-Control: no-cache\nsec-ch-ua: \"Not;A=Brand\";v=\"99\", \"Microsoft Edge\";v=\"139\", \"Chromium\";v=\"139\"\nsec-ch-ua-mobile: ?0\nsec-ch-ua-platform: \"Windows\"\nUpgrade-Insecure-Requests: 1\nUser-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/139.0.0.0 Safari/537.36 Edg/139.0.0.0\nAccept: text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.7\nSec-Fetch-Site: same-origin\nSec-Fetch-Mode: navigate\nSec-Fetch-User: ?1\nSec-Fetch-Dest: document\nReferer: http://127.0.0.1:8888/vul/xss/xss_reflected_get.php?message=1%3Cscript&submit=submit\nAccept-Encoding: gzip, deflate, br, zstd\nAccept-Language: zh-CN,zh;q=0.9,en;q=0.8,en-GB;q=0.7,en-US;q=0.6\nCookie: COOKIE_SESSION=0_0_1_1_0_1_1_0_1_1_1_0_0_0_0_0_0_0_1752559964%7C1%230_0_1752559964%7C1; baikeVisitId=5e44c9ce-1e60-43eb-a92f-42d2432adb8e; PHPSESSID=h9il8a3clulkt8rot4ejdi73fu\ncontent-length: 0\n",
    "requestBody": "",
    "responseBody": "无响应，请求被拦截",
    "responseStatus": 0,
    "attackType": 2,
    "dangerLevel": 3,
    "logTime": 1755005413552,
    "ruleId": 1020,
    "action": "block"
  }
}
```

---

## 8. 数据字典

### 8.1 攻击类型 (AttackType)

以 `src/miniwaf.sql` 内置数据为准（可通过攻击类型管理接口增改）:

| ID | 名称 | 说明 |
|----|------|------|
| 1 | SQL Injection | SQL 注入 |
| 2 | XSS | 跨站脚本攻击 |
| 3 | LFI | 本地文件包含 |
| 4 | RFI | 远程文件包含 |
| 5 | Command Injection | 命令注入 |
| 6 | Common Web Attack | 常见 Web 攻击 |
| 7 | Path Traversal | 路径遍历 |
| 8 | Other Attacks | 其他攻击 |
| 9 | Web Crawler | 网络爬虫 |
| 10 | User Login | 用户登录 |
| 11 | Upload File | 文件上传 |
| 12 | SSRF | SSRF |

### 8.2 危险等级

| 级别 | 名称 | 颜色 |
|------|------|------|
| 1 | 低危 | 蓝色 |
| 2 | 中危 | 橙色 |
| 3 | 高危 | 红色 |
| 4 | 严重 | 深红 |

### 8.3 执行动作

| 动作 | 说明 |
|------|------|
| block | 拦截请求 |
| log | 仅记录日志 |
| pass | 放行请求 |

### 8.4 匹配类型

| 类型 | 说明 |
|------|------|
| contains | 包含匹配 |
| regex | 正则表达式 |
| equals | 精确匹配 |

### 8.5 用户角色

| 角色 | 说明 |
|------|------|
| admin | 管理员 |
| user | 普通用户 |

### 8.6 用户状态

| 状态 | 说明 |
|------|------|
| active | 正常 |
| inactive | 禁用 |

---

## 9. 错误码说明

| 错误码 | 说明 | 解决方案 |
|--------|------|----------|
| 401 | 未授权访问 | 请检查Token是否有效 |
| 403 | 权限不足 | 请联系管理员分配权限 |
| 404 | 资源不存在 | 请检查请求路径和参数 |
| 500 | 服务器内部错误 | 请联系技术支持 |

---

## 10. 使用示例

### 10.1 JavaScript示例

```javascript
// 登录获取Token
const loginResponse = await fetch('/api/auth/login', {
  method: 'POST',
  headers: {
    'Content-Type': 'application/json'
  },
  body: JSON.stringify({
    username: 'admin',
    password: 'password123'
  })
});

const loginData = await loginResponse.json();
const token = loginData.data.token;

// 使用Token访问其他接口
const sitesResponse = await fetch('/api/waf/lists', {
  headers: {
    'Authorization': `Bearer ${token}`
  }
});

const sitesData = await sitesResponse.json();
console.log(sitesData.data);
```

### 10.2 cURL示例

```bash
# 登录
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"password123"}'

# 获取站点列表
curl -X GET http://localhost:8080/api/waf/lists \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"

# 创建站点
curl -X POST http://localhost:8080/api/waf/create \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -d '{
    "targetIp": "192.168.1.100",
    "targetPort": 8080,
    "localPort": 80,
    "https": false,
    "protectLevel": 1
  }'
```

---

## 11. 注意事项

1. **安全性**
   - 所有接口都需要有效的JWT Token（除登录接口外）
   - Token应妥善保存，避免泄露
   - 定期更换密码

2. **性能优化**
   - 日志查询建议设置合理的时间范围
   - 大量数据操作建议分批处理
   - 避免频繁调用接口

3. **错误处理**
   - 请根据返回的错误码进行相应处理
   - 网络异常时建议重试机制
   - 关键操作建议二次确认

4. **数据格式**
   - 时间戳使用毫秒格式
   - 文件上传使用multipart/form-data
   - 字符串编码统一使用UTF-8

---

*文档版本: v1.0*  
*更新时间: 2025/8/15* 
*维护团队: MiniWAF开发组*
