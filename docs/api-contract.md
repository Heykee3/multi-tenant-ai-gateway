# 多租户 AI 应用接入与计费平台接口清单

## 1. 文档目标

这份文档用于前后端联调和后端接口实现，重点解决三件事：

- 统一接口命名和路径前缀
- 明确请求参数、响应结构和权限要求
- 明确前端页面与接口的对应关系

## 2. 接口约定

### 2.1 路径前缀

- 后台管理接口：`/api`
- 对外开放接口：`/openapi/v1`

### 2.2 认证方式

后台管理接口：

- 请求头：`Authorization: Bearer <jwt>`

开放接口：

- 请求头：`Authorization: Bearer sk_xxx`
- 可选请求头：`X-Request-Id: <客户端请求ID>`

### 2.3 通用响应结构

```json
{
  "code": 0,
  "message": "ok",
  "data": {},
  "requestId": "20260325-xxxx"
}
```

### 2.4 分页响应结构

```json
{
  "code": 0,
  "message": "ok",
  "data": {
    "records": [],
    "total": 100,
    "current": 1,
    "size": 20
  },
  "requestId": "20260325-xxxx"
}
```

### 2.5 常用错误码

| 错误码 | 含义 |
| --- | --- |
| `0` | 成功 |
| `40001` | 参数校验失败 |
| `40100` | 未登录或 token 失效 |
| `40110` | API Key 无效 |
| `40300` | 无权限访问 |
| `40310` | 租户已禁用 |
| `40320` | 应用已禁用 |
| `40330` | API Key 已禁用 |
| `42900` | 请求过于频繁 |
| `42910` | 超出日额度 |
| `40200` | 余额不足 |
| `50000` | 系统异常 |
| `50010` | 模型渠道调用失败 |
| `50020` | 异步任务执行失败 |

## 3. 前端页面与接口模块映射

| 页面模块 | 对应接口模块 |
| --- | --- |
| 登录页 | 认证与用户信息 |
| 工作台 | 仪表盘、用量分析、余额摘要 |
| 租户管理 | 平台租户管理 |
| 应用管理 | 应用管理、模型绑定 |
| API Key 管理 | 密钥管理 |
| 调用日志 | 用量明细 |
| 用量分析 | 用量汇总、模型排行 |
| 账单中心 | 余额、流水、月账单、充值记录 |
| 文件中心 | 文件上传、文件列表 |
| 任务中心 | 解析任务 |
| 模型渠道管理 | 提供方、模型、价格策略 |
| 审计日志 | 审计查询 |

## 4. 认证与用户信息

### 4.1 登录

- 前端页面：登录页
- 方法：`POST`
- 路径：`/api/auth/login`
- 权限：匿名

请求体：

```json
{
  "username": "admin",
  "password": "123456",
  "tenantCode": "demo-tenant"
}
```

响应体：

```json
{
  "code": 0,
  "message": "ok",
  "data": {
    "accessToken": "jwt-token",
    "refreshToken": "refresh-token",
    "expiresIn": 7200,
    "userInfo": {
      "id": 1,
      "username": "admin",
      "nickname": "平台管理员",
      "tenantId": 0,
      "roles": ["PLATFORM_ADMIN"],
      "permissions": ["platform:tenant:list"]
    }
  },
  "requestId": "20260325-0001"
}
```

### 4.2 获取当前用户信息

- 前端页面：初始化路由、个人中心
- 方法：`GET`
- 路径：`/api/auth/profile`
- 权限：登录用户

响应字段：

- `userInfo`
- `menus`
- `permissions`
- `currentTenant`

### 4.3 退出登录

- 方法：`POST`
- 路径：`/api/auth/logout`
- 权限：登录用户

## 5. 平台端接口

### 5.1 租户列表

- 前端页面：租户管理
- 方法：`GET`
- 路径：`/api/platform/tenants`
- 权限：`platform:tenant:list`

查询参数：

| 参数 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| `tenantName` | string | 否 | 租户名称模糊查询 |
| `status` | number | 否 | 状态 |
| `current` | number | 否 | 页码 |
| `size` | number | 否 | 页大小 |

### 5.2 创建租户

- 前端页面：租户管理
- 方法：`POST`
- 路径：`/api/platform/tenants`
- 权限：`platform:tenant:create`

请求体字段：

- `tenantCode`
- `tenantName`
- `contactName`
- `contactPhone`
- `contactEmail`
- `defaultDailyQuota`
- `remark`

### 5.3 更新租户状态

- 前端页面：租户管理
- 方法：`PATCH`
- 路径：`/api/platform/tenants/{id}/status`
- 权限：`platform:tenant:update`

### 5.4 模型提供方列表

- 前端页面：模型渠道管理
- 方法：`GET`
- 路径：`/api/platform/providers`
- 权限：`platform:provider:list`

### 5.5 新增模型提供方

- 前端页面：模型渠道管理
- 方法：`POST`
- 路径：`/api/platform/providers`
- 权限：`platform:provider:create`

请求体字段：

- `providerCode`
- `providerName`
- `providerType`
- `baseUrl`
- `apiKey`
- `timeoutMs`
- `enabled`
- `remark`

### 5.6 模型定义列表

- 前端页面：模型渠道管理
- 方法：`GET`
- 路径：`/api/platform/models`
- 权限：`platform:model:list`

### 5.7 新增模型定义

- 前端页面：模型渠道管理
- 方法：`POST`
- 路径：`/api/platform/models`
- 权限：`platform:model:create`

请求体字段：

- `providerId`
- `modelCode`
- `modelName`
- `modelType`
- `contextWindow`
- `maxOutputTokens`
- `enabled`

### 5.8 价格策略列表

- 前端页面：模型价格管理
- 方法：`GET`
- 路径：`/api/platform/pricing`
- 权限：`platform:pricing:list`

### 5.9 新增价格策略

- 前端页面：模型价格管理
- 方法：`POST`
- 路径：`/api/platform/pricing`
- 权限：`platform:pricing:create`

请求体字段：

- `providerId`
- `modelCode`
- `billingType`
- `currency`
- `inputPricePer1k`
- `outputPricePer1k`
- `requestPrice`
- `filePrice`
- `effectiveFrom`
- `effectiveTo`

### 5.10 平台审计日志

- 前端页面：审计日志
- 方法：`GET`
- 路径：`/api/platform/audits`
- 权限：`platform:audit:list`

## 6. 租户端接口

### 6.1 租户工作台摘要

- 前端页面：工作台
- 方法：`GET`
- 路径：`/api/tenant/dashboard/summary`
- 权限：`tenant:dashboard:view`

响应字段：

- `todayRequestCount`
- `todaySuccessRate`
- `monthAmount`
- `availableBalance`
- `warningStatus`
- `avgLatencyMs`

### 6.2 应用列表

- 前端页面：应用管理
- 方法：`GET`
- 路径：`/api/tenant/apps`
- 权限：`tenant:app:list`

查询参数：

- `appName`
- `status`
- `current`
- `size`

### 6.3 创建应用

- 前端页面：应用管理
- 方法：`POST`
- 路径：`/api/tenant/apps`
- 权限：`tenant:app:create`

请求体：

```json
{
  "appName": "客服机器人",
  "appDesc": "内部问答应用",
  "rateLimitQps": 50,
  "dailyQuota": 500000,
  "callbackUrl": "https://example.com/callback",
  "ipWhitelist": ["10.0.0.1", "10.0.0.2"]
}
```

### 6.4 应用详情

- 前端页面：应用管理详情
- 方法：`GET`
- 路径：`/api/tenant/apps/{id}`
- 权限：`tenant:app:view`

### 6.5 更新应用

- 前端页面：应用管理
- 方法：`PUT`
- 路径：`/api/tenant/apps/{id}`
- 权限：`tenant:app:update`

### 6.6 配置应用模型

- 前端页面：应用管理
- 方法：`PUT`
- 路径：`/api/tenant/apps/{id}/models`
- 权限：`tenant:app:update`

请求体：

```json
{
  "bindings": [
    {
      "providerId": 1,
      "modelCode": "gpt-4.1-mini",
      "priority": 100,
      "enabled": true
    }
  ]
}
```

### 6.7 API Key 列表

- 前端页面：API Key 管理
- 方法：`GET`
- 路径：`/api/tenant/api-keys`
- 权限：`tenant:apikey:list`

查询参数：

- `appId`
- `status`
- `current`
- `size`

### 6.8 创建 API Key

- 前端页面：API Key 管理
- 方法：`POST`
- 路径：`/api/tenant/api-keys`
- 权限：`tenant:apikey:create`

请求体：

```json
{
  "appId": 1,
  "keyName": "生产环境密钥",
  "rateLimitQps": 20,
  "dailyQuota": 100000,
  "expiredAt": "2026-12-31 23:59:59"
}
```

响应 `data`：

- `id`
- `keyPrefix`
- `secret`
- `expiredAt`

说明：

- 完整密钥只返回一次

### 6.9 启停 API Key

- 前端页面：API Key 管理
- 方法：`PATCH`
- 路径：`/api/tenant/api-keys/{id}/status`
- 权限：`tenant:apikey:update`

### 6.10 删除 API Key

- 前端页面：API Key 管理
- 方法：`DELETE`
- 路径：`/api/tenant/api-keys/{id}`
- 权限：`tenant:apikey:delete`

### 6.11 用量趋势

- 前端页面：用量分析
- 方法：`GET`
- 路径：`/api/tenant/usage/summary`
- 权限：`tenant:usage:view`

查询参数：

| 参数 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| `dimension` | string | 是 | `hour` 或 `day` |
| `appId` | number | 否 | 应用ID |
| `modelCode` | string | 否 | 模型编码 |
| `startDate` | string | 是 | 开始日期 |
| `endDate` | string | 是 | 结束日期 |

响应字段：

- `xAxis`
- `requestCountSeries`
- `tokenSeries`
- `amountSeries`
- `successRateSeries`

### 6.12 调用日志列表

- 前端页面：调用日志
- 方法：`GET`
- 路径：`/api/tenant/usage/logs`
- 权限：`tenant:usage:log:list`

查询参数：

- `appId`
- `modelCode`
- `requestStatus`
- `startTime`
- `endTime`
- `current`
- `size`

### 6.13 单次调用详情

- 前端页面：调用日志详情抽屉
- 方法：`GET`
- 路径：`/api/tenant/usage/logs/{id}`
- 权限：`tenant:usage:log:view`

### 6.14 账单列表

- 前端页面：账单中心
- 方法：`GET`
- 路径：`/api/tenant/bills`
- 权限：`tenant:billing:view`

### 6.15 月账单详情

- 前端页面：账单中心
- 方法：`GET`
- 路径：`/api/tenant/bills/{id}`
- 权限：`tenant:billing:view`

### 6.16 余额信息

- 前端页面：账单中心、工作台
- 方法：`GET`
- 路径：`/api/tenant/account/balance`
- 权限：`tenant:billing:view`

响应字段：

- `availableAmount`
- `frozenAmount`
- `warningThreshold`
- `status`

### 6.17 账务流水

- 前端页面：账单中心
- 方法：`GET`
- 路径：`/api/tenant/account/records`
- 权限：`tenant:billing:view`

### 6.18 充值记录

- 前端页面：账单中心
- 方法：`GET`
- 路径：`/api/tenant/recharges`
- 权限：`tenant:billing:view`

### 6.19 文件上传

- 前端页面：文件中心
- 方法：`POST`
- 路径：`/api/tenant/files/upload`
- 权限：`tenant:file:upload`
- `Content-Type`：`multipart/form-data`

表单字段：

- `appId`
- `file`

响应字段：

- `fileId`
- `fileName`
- `uploadStatus`

### 6.20 文件列表

- 前端页面：文件中心
- 方法：`GET`
- 路径：`/api/tenant/files`
- 权限：`tenant:file:list`

### 6.21 创建解析任务

- 前端页面：文件中心
- 方法：`POST`
- 路径：`/api/tenant/tasks`
- 权限：`tenant:task:create`

请求体：

```json
{
  "fileId": 1001,
  "taskType": 1
}
```

### 6.22 任务列表

- 前端页面：任务中心
- 方法：`GET`
- 路径：`/api/tenant/tasks`
- 权限：`tenant:task:list`

### 6.23 任务详情

- 前端页面：任务中心
- 方法：`GET`
- 路径：`/api/tenant/tasks/{id}`
- 权限：`tenant:task:view`

### 6.24 重试任务

- 前端页面：任务中心
- 方法：`POST`
- 路径：`/api/tenant/tasks/{id}/retry`
- 权限：`tenant:task:retry`

### 6.25 成员列表

- 前端页面：成员与角色
- 方法：`GET`
- 路径：`/api/tenant/users`
- 权限：`tenant:user:list`

### 6.26 创建成员

- 前端页面：成员与角色
- 方法：`POST`
- 路径：`/api/tenant/users`
- 权限：`tenant:user:create`

请求体字段：

- `username`
- `password`
- `nickname`
- `phone`
- `email`
- `roleIds`

### 6.27 角色列表

- 前端页面：成员与角色
- 方法：`GET`
- 路径：`/api/tenant/roles`
- 权限：`tenant:role:list`

### 6.28 当前租户审计日志

- 前端页面：操作审计
- 方法：`GET`
- 路径：`/api/tenant/audits`
- 权限：`tenant:audit:list`

## 7. 对外 OpenAPI 接口

### 7.1 Chat Completions

- 调用方：租户应用服务
- 方法：`POST`
- 路径：`/openapi/v1/chat/completions`
- 认证：`Authorization: Bearer sk_xxx`

请求体示例：

```json
{
  "model": "gpt-4.1-mini",
  "messages": [
    { "role": "system", "content": "你是企业客服助手" },
    { "role": "user", "content": "介绍一下会员权益" }
  ],
  "temperature": 0.7,
  "stream": false
}
```

响应体示例：

```json
{
  "id": "chatcmpl-001",
  "object": "chat.completion",
  "created": 1770000000,
  "model": "gpt-4.1-mini",
  "choices": [
    {
      "index": 0,
      "message": {
        "role": "assistant",
        "content": "这里是返回内容"
      },
      "finish_reason": "stop"
    }
  ],
  "usage": {
    "prompt_tokens": 120,
    "completion_tokens": 80,
    "total_tokens": 200
  }
}
```

落库要求：

- 写入 `usage_event`
- 关联 `tenant_id / app_id / api_key_id`
- 生成 `request_id`

### 7.2 Embeddings

- 调用方：租户应用服务
- 方法：`POST`
- 路径：`/openapi/v1/embeddings`
- 认证：`Authorization: Bearer sk_xxx`

请求体字段：

- `model`
- `input`

响应体字段：

- `data`
- `model`
- `usage`

### 7.3 Files

- 调用方：租户应用服务
- 方法：`POST`
- 路径：`/openapi/v1/files`
- 认证：`Authorization: Bearer sk_xxx`
- `Content-Type`：`multipart/form-data`

表单字段：

- `purpose`
- `file`

响应字段：

- `id`
- `filename`
- `bytes`
- `created_at`

## 8. 前后端联调顺序

建议按下面顺序推进：

1. 登录、获取个人信息、动态路由权限
2. 应用管理、API Key 管理
3. 模型提供方、模型列表、价格策略
4. 用量趋势、调用日志、工作台摘要
5. 账单、余额、流水、充值记录
6. 文件上传、任务中心
7. 审计日志

## 9. Mock 优先级

前端可以优先 mock 这些接口：

- `/api/auth/login`
- `/api/auth/profile`
- `/api/tenant/dashboard/summary`
- `/api/tenant/apps`
- `/api/tenant/api-keys`
- `/api/tenant/usage/summary`
- `/api/tenant/usage/logs`
- `/api/tenant/bills`
- `/api/tenant/files`
- `/api/tenant/tasks`

## 10. 实施建议

如果你下一步要真正开始开发，建议继续补三样：

- 接口字段 DTO 设计文档
- 数据库初始化测试数据
- Swagger 分组与接口命名规范

这样前后端就可以按同一份接口清单并行开发。
