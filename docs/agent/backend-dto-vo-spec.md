# 后端 DTO / VO / Query 规格

## 1. 说明

本文件用于约束后端类名、字段名和接口输入输出，供后端 agent 直接建类使用。

要求：

- DTO 放在各模块 `dto` 包
- VO 放在各模块 `vo` 包
- Query 对象也放 `dto` 包
- 字段命名使用驼峰
- JSON 字段名与 Java 字段名保持一致

## 2. 认证模块

### LoginRequest

- `username: String`
- `password: String`
- `tenantCode: String`

### LoginResponseVO

- `accessToken: String`
- `refreshToken: String`
- `expiresIn: Long`
- `userInfo: CurrentUserVO`

### CurrentUserVO

- `id: Long`
- `username: String`
- `nickname: String`
- `tenantId: Long`
- `tenantName: String`
- `roles: List<String>`
- `permissions: List<String>`

### ProfileVO

- `userInfo: CurrentUserVO`
- `menus: List<MenuVO>`
- `permissions: List<String>`
- `currentTenant: TenantSimpleVO`

### MenuVO

- `id: Long`
- `parentId: Long`
- `name: String`
- `path: String`
- `component: String`
- `icon: String`
- `sortOrder: Integer`
- `children: List<MenuVO>`

## 3. 平台租户模块

### TenantPageQuery

- `tenantName: String`
- `status: Integer`
- `current: Long`
- `size: Long`

### TenantCreateRequest

- `tenantCode: String`
- `tenantName: String`
- `contactName: String`
- `contactPhone: String`
- `contactEmail: String`
- `defaultDailyQuota: Long`
- `remark: String`

### TenantStatusUpdateRequest

- `status: Integer`

### TenantVO

- `id: Long`
- `tenantCode: String`
- `tenantName: String`
- `contactName: String`
- `contactPhone: String`
- `contactEmail: String`
- `status: Integer`
- `creditStatus: Integer`
- `defaultDailyQuota: Long`
- `createdAt: String`

### TenantSimpleVO

- `id: Long`
- `tenantCode: String`
- `tenantName: String`

## 4. 模型提供方模块

### ProviderPageQuery

- `providerName: String`
- `enabled: Integer`
- `current: Long`
- `size: Long`

### ProviderCreateRequest

- `providerCode: String`
- `providerName: String`
- `providerType: Integer`
- `baseUrl: String`
- `apiKey: String`
- `timeoutMs: Integer`
- `enabled: Boolean`
- `remark: String`

### ProviderVO

- `id: Long`
- `providerCode: String`
- `providerName: String`
- `providerType: Integer`
- `baseUrl: String`
- `enabled: Boolean`
- `healthStatus: Integer`
- `timeoutMs: Integer`
- `remark: String`
- `createdAt: String`

### ModelPageQuery

- `providerId: Long`
- `modelType: Integer`
- `enabled: Integer`
- `current: Long`
- `size: Long`

### ModelCreateRequest

- `providerId: Long`
- `modelCode: String`
- `modelName: String`
- `modelType: Integer`
- `contextWindow: Integer`
- `maxOutputTokens: Integer`
- `enabled: Boolean`
- `remark: String`

### ModelVO

- `id: Long`
- `providerId: Long`
- `providerName: String`
- `modelCode: String`
- `modelName: String`
- `modelType: Integer`
- `contextWindow: Integer`
- `maxOutputTokens: Integer`
- `enabled: Boolean`

## 5. 价格策略模块

### PricingPageQuery

- `providerId: Long`
- `modelCode: String`
- `enabled: Integer`
- `current: Long`
- `size: Long`

### PricingCreateRequest

- `providerId: Long`
- `modelCode: String`
- `billingType: Integer`
- `currency: String`
- `inputPricePer1k: BigDecimal`
- `outputPricePer1k: BigDecimal`
- `requestPrice: BigDecimal`
- `filePrice: BigDecimal`
- `effectiveFrom: String`
- `effectiveTo: String`

### PricingVO

- `id: Long`
- `providerId: Long`
- `providerName: String`
- `modelCode: String`
- `billingType: Integer`
- `currency: String`
- `inputPricePer1k: BigDecimal`
- `outputPricePer1k: BigDecimal`
- `requestPrice: BigDecimal`
- `filePrice: BigDecimal`
- `effectiveFrom: String`
- `effectiveTo: String`
- `enabled: Boolean`

## 6. 应用模块

### AppPageQuery

- `appName: String`
- `status: Integer`
- `current: Long`
- `size: Long`

### AppCreateRequest

- `appName: String`
- `appDesc: String`
- `rateLimitQps: Integer`
- `dailyQuota: Long`
- `callbackUrl: String`
- `ipWhitelist: List<String>`

### AppUpdateRequest

- `appName: String`
- `appDesc: String`
- `rateLimitQps: Integer`
- `dailyQuota: Long`
- `callbackUrl: String`
- `ipWhitelist: List<String>`
- `status: Integer`

### AppModelBindingItemDTO

- `providerId: Long`
- `modelCode: String`
- `priority: Integer`
- `enabled: Boolean`

### AppModelBindingUpdateRequest

- `bindings: List<AppModelBindingItemDTO>`

### AppVO

- `id: Long`
- `appCode: String`
- `appName: String`
- `appDesc: String`
- `status: Integer`
- `rateLimitQps: Integer`
- `dailyQuota: Long`
- `callbackUrl: String`
- `ipWhitelist: List<String>`
- `createdAt: String`

### AppDetailVO

- `appInfo: AppVO`
- `bindings: List<AppModelBindingVO>`

### AppModelBindingVO

- `providerId: Long`
- `providerName: String`
- `modelCode: String`
- `priority: Integer`
- `enabled: Boolean`

## 7. API Key 模块

### ApiKeyPageQuery

- `appId: Long`
- `status: Integer`
- `current: Long`
- `size: Long`

### ApiKeyCreateRequest

- `appId: Long`
- `keyName: String`
- `rateLimitQps: Integer`
- `dailyQuota: Long`
- `expiredAt: String`

### ApiKeyStatusUpdateRequest

- `status: Integer`

### ApiKeyVO

- `id: Long`
- `appId: Long`
- `appName: String`
- `keyName: String`
- `keyPrefix: String`
- `status: Integer`
- `rateLimitQps: Integer`
- `dailyQuota: Long`
- `expiredAt: String`
- `lastUsedAt: String`
- `createdAt: String`

### ApiKeySecretVO

- `id: Long`
- `keyPrefix: String`
- `secret: String`
- `expiredAt: String`

## 8. 用量模块

### DashboardSummaryVO

- `todayRequestCount: Long`
- `todaySuccessRate: BigDecimal`
- `monthAmount: BigDecimal`
- `availableBalance: BigDecimal`
- `warningStatus: Integer`
- `avgLatencyMs: Integer`

### UsageSummaryQuery

- `dimension: String`
- `appId: Long`
- `modelCode: String`
- `startDate: String`
- `endDate: String`

### UsageTrendVO

- `xAxis: List<String>`
- `requestCountSeries: List<Long>`
- `tokenSeries: List<Long>`
- `amountSeries: List<BigDecimal>`
- `successRateSeries: List<BigDecimal>`

### UsageLogQuery

- `appId: Long`
- `modelCode: String`
- `requestStatus: Integer`
- `startTime: String`
- `endTime: String`
- `current: Long`
- `size: Long`

### UsageLogVO

- `id: Long`
- `requestId: String`
- `appName: String`
- `modelCode: String`
- `requestStatus: Integer`
- `inputTokens: Long`
- `outputTokens: Long`
- `totalTokens: Long`
- `latencyMs: Integer`
- `totalAmount: BigDecimal`
- `occurredAt: String`

### UsageDetailVO

- `id: Long`
- `requestId: String`
- `traceId: String`
- `appName: String`
- `providerName: String`
- `modelCode: String`
- `requestStatus: Integer`
- `errorCode: String`
- `errorMessage: String`
- `inputTokens: Long`
- `outputTokens: Long`
- `totalTokens: Long`
- `latencyMs: Integer`
- `totalAmount: BigDecimal`
- `occurredAt: String`

## 9. 账务模块

### MonthlyBillQuery

- `billMonth: String`
- `status: Integer`
- `current: Long`
- `size: Long`

### MonthlyBillVO

- `id: Long`
- `billMonth: String`
- `requestCount: Long`
- `totalTokens: Long`
- `totalAmount: BigDecimal`
- `discountAmount: BigDecimal`
- `payableAmount: BigDecimal`
- `paidAmount: BigDecimal`
- `status: Integer`
- `generatedAt: String`

### BalanceVO

- `availableAmount: BigDecimal`
- `frozenAmount: BigDecimal`
- `warningThreshold: BigDecimal`
- `status: Integer`

### BillingRecordQuery

- `bizType: Integer`
- `current: Long`
- `size: Long`

### BillingRecordVO

- `id: Long`
- `billNo: String`
- `bizType: Integer`
- `changeAmount: BigDecimal`
- `balanceBefore: BigDecimal`
- `balanceAfter: BigDecimal`
- `status: Integer`
- `createdAt: String`

### RechargeRecordVO

- `id: Long`
- `rechargeNo: String`
- `amount: BigDecimal`
- `currency: String`
- `channel: String`
- `status: Integer`
- `createdAt: String`

## 10. 文件与任务模块

### FileQuery

- `appId: Long`
- `uploadStatus: Integer`
- `current: Long`
- `size: Long`

### FileVO

- `id: Long`
- `appId: Long`
- `fileName: String`
- `contentType: String`
- `fileSize: Long`
- `uploadStatus: Integer`
- `createdAt: String`

### FileUploadVO

- `fileId: Long`
- `fileName: String`
- `uploadStatus: Integer`

### TaskCreateRequest

- `fileId: Long`
- `taskType: Integer`

### TaskQuery

- `appId: Long`
- `status: Integer`
- `current: Long`
- `size: Long`

### TaskVO

- `id: Long`
- `fileId: Long`
- `fileName: String`
- `taskType: Integer`
- `status: Integer`
- `retryCount: Integer`
- `errorMessage: String`
- `resultSummary: String`
- `startedAt: String`
- `finishedAt: String`
- `createdAt: String`

## 11. 用户与角色模块

### TenantUserPageQuery

- `keyword: String`
- `status: Integer`
- `current: Long`
- `size: Long`

### TenantUserCreateRequest

- `username: String`
- `password: String`
- `nickname: String`
- `phone: String`
- `email: String`
- `roleIds: List<Long>`

### TenantUserVO

- `id: Long`
- `username: String`
- `nickname: String`
- `phone: String`
- `email: String`
- `status: Integer`
- `roleNames: List<String>`
- `createdAt: String`

### RoleVO

- `id: Long`
- `roleCode: String`
- `roleName: String`
- `status: Integer`

## 12. 审计模块

### AuditPageQuery

- `moduleName: String`
- `actionName: String`
- `operatorUsername: String`
- `current: Long`
- `size: Long`

### AuditVO

- `id: Long`
- `moduleName: String`
- `actionName: String`
- `operatorUsername: String`
- `targetType: String`
- `targetId: String`
- `operationResult: Integer`
- `errorMessage: String`
- `createdAt: String`

## 13. OpenAPI 请求对象

### ChatCompletionRequest

- `model: String`
- `messages: List<ChatMessageDTO>`
- `temperature: BigDecimal`
- `stream: Boolean`

### ChatMessageDTO

- `role: String`
- `content: String`

### EmbeddingRequest

- `model: String`
- `input: Object`

### OpenApiFileUploadResponseVO

- `id: String`
- `filename: String`
- `bytes: Long`
- `createdAt: Long`

## 14. 统一分页对象

后端可以统一封装：

- `PageQuery`
- `PageResult<T>`

但对外 JSON 字段必须保持：

- `records`
- `total`
- `current`
- `size`
