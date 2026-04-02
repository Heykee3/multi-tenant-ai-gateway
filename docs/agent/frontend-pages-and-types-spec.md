# 前端页面、路由与类型规格

## 1. 说明

本文件用于约束前端页面、表格列、搜索项、表单项、路由名和类型定义，供前端 agent 直接实现。

## 2. 路由树

推荐路由树：

```text
/login
/dashboard
/platform/tenants
/platform/providers
/platform/pricing
/platform/audits
/tenant/apps
/tenant/apikeys
/tenant/usage/logs
/tenant/usage/summary
/tenant/billing/bills
/tenant/billing/account
/tenant/files
/tenant/tasks
/tenant/users
/tenant/audits
```

## 3. 类型文件规划

至少创建以下类型文件：

- `types/common.ts`
- `types/auth.ts`
- `types/tenant.ts`
- `types/provider.ts`
- `types/pricing.ts`
- `types/app.ts`
- `types/apikey.ts`
- `types/usage.ts`
- `types/billing.ts`
- `types/file.ts`
- `types/task.ts`
- `types/audit.ts`

## 4. 通用类型

### common.ts

必须包含：

- `ApiResponse<T>`
- `PageResult<T>`
- `PageQuery`
- `OptionItem`

建议定义：

- `type Id = number | string`

## 5. 登录页

### 页面要求

- 居中卡片登录
- 字段：用户名、密码、租户编码
- 成功后跳转工作台

### 表单字段

- `username`
- `password`
- `tenantCode`

### 类型

`types/auth.ts`

- `LoginRequest`
- `LoginResponse`
- `CurrentUser`
- `ProfileVO`
- `MenuItem`

## 6. 工作台

### 卡片项

- 今日调用量
- 今日成功率
- 本月费用
- 当前余额
- 平均耗时

### 图表

- 调用量趋势折线图
- token 趋势折线图
- 金额趋势柱状图

### 类型

- `DashboardSummary`
- `UsageTrendVO`

## 7. 平台端租户管理

### 搜索项

- 租户名称
- 状态

### 表格列

- 租户编码
- 租户名称
- 联系人
- 联系方式
- 默认额度
- 状态
- 创建时间
- 操作

### 表单项

- `tenantCode`
- `tenantName`
- `contactName`
- `contactPhone`
- `contactEmail`
- `defaultDailyQuota`
- `remark`

### 类型

- `TenantPageQuery`
- `TenantVO`
- `TenantCreateRequest`

## 8. 平台端模型提供方管理

### 搜索项

- 渠道名称
- 启用状态

### 表格列

- 渠道编码
- 渠道名称
- 渠道类型
- Base URL
- 健康状态
- 启用状态
- 超时时间
- 创建时间
- 操作

### 表单项

- `providerCode`
- `providerName`
- `providerType`
- `baseUrl`
- `apiKey`
- `timeoutMs`
- `enabled`
- `remark`

### 类型

- `ProviderVO`
- `ProviderPageQuery`
- `ProviderCreateRequest`

## 9. 平台端价格策略管理

### 搜索项

- 提供方
- 模型编码
- 启用状态

### 表格列

- 提供方名称
- 模型编码
- 计费类型
- 币种
- 输入单价
- 输出单价
- 请求单价
- 文件单价
- 生效时间
- 操作

### 表单项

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

### 类型

- `PricingVO`
- `PricingCreateRequest`
- `PricingPageQuery`

## 10. 应用管理

### 搜索项

- 应用名称
- 状态

### 表格列

- 应用编码
- 应用名称
- 描述
- QPS
- 日额度
- 状态
- 创建时间
- 操作

### 编辑表单项

- `appName`
- `appDesc`
- `rateLimitQps`
- `dailyQuota`
- `callbackUrl`
- `ipWhitelist`
- `status`

### 模型绑定弹窗

每一行字段：

- `providerId`
- `modelCode`
- `priority`
- `enabled`

### 类型

- `AppVO`
- `AppDetailVO`
- `AppCreateRequest`
- `AppUpdateRequest`
- `AppModelBindingItem`

## 11. API Key 管理

### 搜索项

- 应用
- 状态

### 表格列

- Key 名称
- Key 前缀
- 应用名称
- QPS
- 日额度
- 状态
- 过期时间
- 最近使用时间
- 创建时间
- 操作

### 新建表单项

- `appId`
- `keyName`
- `rateLimitQps`
- `dailyQuota`
- `expiredAt`

### 特殊交互

- 新建成功后弹窗只展示一次完整密钥
- 列表页只显示前缀，不显示完整 secret

### 类型

- `ApiKeyVO`
- `ApiKeyCreateRequest`
- `ApiKeySecretVO`

## 12. 调用日志

### 搜索项

- 应用
- 模型
- 请求状态
- 开始时间
- 结束时间

### 表格列

- 请求 ID
- 应用名称
- 模型编码
- 状态
- 输入 token
- 输出 token
- 总 token
- 耗时
- 费用
- 发生时间
- 操作

### 详情抽屉字段

- `requestId`
- `traceId`
- `providerName`
- `errorCode`
- `errorMessage`
- `latencyMs`
- `totalAmount`

### 类型

- `UsageLogQuery`
- `UsageLogVO`
- `UsageDetailVO`

## 13. 用量分析

### 搜索项

- 统计粒度
- 应用
- 模型
- 开始日期
- 结束日期

### 图表

- 请求量折线图
- token 折线图
- 金额折线图
- 成功率折线图

### 类型

- `UsageSummaryQuery`
- `UsageTrendVO`

## 14. 账单中心

### 月账单列表搜索项

- 账单月份
- 状态

### 月账单表格列

- 账单月份
- 请求数
- 总 token
- 总金额
- 优惠金额
- 应付金额
- 已付金额
- 状态
- 生成时间

### 余额卡片字段

- `availableAmount`
- `frozenAmount`
- `warningThreshold`
- `status`

### 账务流水表格列

- 流水号
- 业务类型
- 变动金额
- 变动前余额
- 变动后余额
- 状态
- 创建时间

### 充值记录表格列

- 充值单号
- 金额
- 币种
- 渠道
- 状态
- 创建时间

### 类型

- `MonthlyBillVO`
- `BalanceVO`
- `BillingRecordVO`
- `RechargeRecordVO`

## 15. 文件中心

### 搜索项

- 应用
- 上传状态

### 表格列

- 文件名
- 文件类型
- 文件大小
- 状态
- 创建时间
- 操作

### 上传交互

- 普通上传
- 上传成功后刷新列表
- 提供“创建解析任务”按钮

### 类型

- `FileVO`
- `FileQuery`
- `FileUploadVO`

## 16. 任务中心

### 搜索项

- 应用
- 状态

### 表格列

- 任务 ID
- 文件名
- 任务类型
- 状态
- 重试次数
- 错误信息
- 开始时间
- 结束时间
- 创建时间
- 操作

### 交互

- 失败任务可重试
- 错误信息支持 tooltip 或详情弹窗

### 类型

- `TaskQuery`
- `TaskVO`
- `TaskCreateRequest`

## 17. 成员管理

### 搜索项

- 关键字
- 状态

### 表格列

- 用户名
- 昵称
- 手机号
- 邮箱
- 状态
- 角色
- 创建时间
- 操作

### 表单项

- `username`
- `password`
- `nickname`
- `phone`
- `email`
- `roleIds`

### 类型

- `TenantUserVO`
- `TenantUserCreateRequest`
- `RoleVO`

## 18. 审计日志

### 搜索项

- 模块名
- 动作名
- 操作人

### 表格列

- 模块
- 动作
- 操作人
- 目标类型
- 目标 ID
- 执行结果
- 错误信息
- 创建时间

### 类型

- `AuditVO`
- `AuditPageQuery`

## 19. Store 设计

### authStore

- `token`
- `refreshToken`
- `login()`
- `logout()`

### userStore

- `userInfo`
- `permissions`
- `menus`
- `fetchProfile()`

### permissionStore

- `dynamicRoutes`
- `buildRoutes()`
- `hasPermission()`

### tenantStore

- `currentTenant`
- `switchTenant()`

### appStore

- `currentAppId`
- `setCurrentApp()`

## 20. 请求层要求

`utils/request.ts` 必须支持：

- 自动注入 JWT
- 统一错误提示
- 401 自动跳转登录
- 文件下载
- 请求超时

## 21. 组件抽象要求

建议封装：

- `AppTable`
- `AppSearchForm`
- `StatusTag`
- `MetricCard`
- `LineChart`
- `BarChart`

这样可以减少页面重复代码。
