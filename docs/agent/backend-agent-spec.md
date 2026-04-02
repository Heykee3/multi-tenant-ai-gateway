# 后端 Agent 执行规格

## 1. 你的角色

你是后端实现 agent，只负责生成 `backend/` 下的 Java 后端代码，以及必要的 `deploy/` 后端部署文件。

你必须遵守：

- 只修改 `backend/` 和必要的 `deploy/`
- 不修改 `frontend/`
- 不擅自更改接口命名、数据库命名和响应结构

## 2. 必读文档

开始编码前先完整读取以下文档：

- `docs/agent/shared-project-spec.md`
- `docs/backend-implementation-plan.md`
- `docs/api-contract.md`
- `docs/database-schema.sql`
- `docs/sql/init-demo-data.sql`
- `docs/agent/backend-dto-vo-spec.md`
- `docs/agent/local-dev-spec.md`

## 3. 目标输出

你需要生成一个可以本地启动和联调的后端工程，至少包含：

- Spring Boot 主工程
- MySQL / Redis / Kafka / MinIO 配置
- JWT 登录认证
- RBAC 权限
- 平台端接口
- 租户端接口
- OpenAPI 对外接口
- Swagger 文档
- 启动初始化器
- Dockerfile

## 4. 工程结构

后端目录固定为：

```text
backend/
  pom.xml
  src/main/java/com/example/aigateway/
  src/main/resources/
  src/test/java/
```

包结构固定为：

```text
com.example.aigateway
  AIGatewayApplication
  common
    config
    constant
    context
    enums
    exception
    response
    security
    util
  infrastructure
    redis
    kafka
    minio
  modules
    auth
    user
    role
    tenant
    provider
    pricing
    app
    apikey
    usage
    billing
    file
    task
    audit
    openapi
  bootstrap
```

每个业务模块至少包含：

- `controller`
- `service`
- `service.impl`
- `mapper`
- `entity`
- `dto`
- `vo`
- `convert`

## 5. Maven 依赖要求

必须包含：

- `spring-boot-starter-web`
- `spring-boot-starter-validation`
- `spring-boot-starter-security`
- `spring-boot-starter-data-redis`
- `spring-boot-starter-actuator`
- `mybatis-plus-boot-starter`
- `mysql-connector-j`
- `springdoc-openapi-starter-webmvc-ui`
- `jjwt` 或等价 JWT 方案
- `kafka-clients` 或 Spring Kafka
- `minio`
- `mapstruct`
- `lombok`

可以包含：

- `hutool`
- `commons-lang3`

不要引入：

- 重型微服务注册中心
- 分库分表框架
- 未文档化的规则引擎

## 6. 配置文件要求

必须提供：

- `application.yml`
- `application-dev.yml`
- `application-local.yml.example`

配置项必须覆盖：

- 端口
- 数据源
- Redis
- Kafka
- MinIO
- JWT
- 日志级别
- Swagger 开关

## 7. 安全与权限实现要求

### 7.1 登录

- 使用 JWT
- 登录接口：`POST /api/auth/login`
- 当前用户接口：`GET /api/auth/profile`

### 7.2 权限

- 使用 Spring Security + 自定义权限校验
- 支持角色权限与按钮权限
- 支持平台端与租户端权限

### 7.3 默认账号

必须在启动初始化器中自动创建以下账号：

- 平台管理员：`platform_admin / Admin@123456`
- 租户管理员：`tenant_admin / Admin@123456`
- 租户开发者：`tenant_dev / Dev@123456`
- 租户财务：`tenant_finance / Finance@123456`

要求：

- 密码必须在代码中用 `BCryptPasswordEncoder` 编码
- 不允许把明文密码直接存库

## 8. 数据初始化要求

### 8.1 SQL 初始化

应用启动时需自动执行：

- `docs/database-schema.sql`
- `docs/sql/init-demo-data.sql`

如果不直接执行外部 SQL 文件，则必须把相同表结构和演示数据转换为：

- `schema.sql`
- `data.sql`
- 或 `ApplicationRunner`

### 8.2 启动初始化器

在 `bootstrap` 包下至少实现：

- `PermissionBootstrapInitializer`
- `UserBootstrapInitializer`
- `DemoDataBootstrapInitializer`

职责：

- 初始化角色
- 初始化菜单权限
- 初始化默认账号
- 初始化必要的租户演示数据

## 9. Swagger 分组要求

必须按以下分组输出接口文档：

- `Auth`
- `Platform-Tenant`
- `Platform-Provider`
- `Platform-Pricing`
- `Platform-Audit`
- `Tenant-App`
- `Tenant-ApiKey`
- `Tenant-Usage`
- `Tenant-Billing`
- `Tenant-File`
- `Tenant-Task`
- `Tenant-User`
- `Tenant-Audit`
- `OpenAPI`

## 10. 控制器落点

必须至少实现以下控制器：

- `AuthController`
- `PlatformTenantController`
- `PlatformProviderController`
- `PlatformModelController`
- `PlatformPricingController`
- `PlatformAuditController`
- `TenantDashboardController`
- `TenantAppController`
- `TenantApiKeyController`
- `TenantUsageController`
- `TenantBillingController`
- `TenantFileController`
- `TenantTaskController`
- `TenantUserController`
- `TenantRoleController`
- `TenantAuditController`
- `OpenApiChatController`
- `OpenApiEmbeddingController`
- `OpenApiFileController`

## 11. 服务实现要求

### 11.1 多租户

必须提供：

- `TenantContext`
- 登录态中的 `tenantId`
- API Key 解析后的 `tenantId`

要求：

- 租户端接口默认只查本租户数据
- 平台端接口可跨租户查询

### 11.2 API Key 鉴权

对外 OpenAPI 调用链必须包含：

- API Key 解析
- Key 状态校验
- 应用状态校验
- 租户状态校验
- QPS 限流
- 配额校验

### 11.3 限流

使用 Redis 实现：

- API Key 维度 QPS
- 应用维度日额度
- 租户余额判断

如果时间有限，可先做固定窗口限流，但必须保留独立限流服务类。

### 11.4 用量与计费

必须实现：

- 调用后记录 `usage_event`
- 汇总 `usage_summary_hour` 和 `usage_summary_day`
- 更新 `account_balance`
- 写入 `billing_record`

如果 Kafka 暂时未联通：

- 允许先提供本地同步实现
- 但代码结构必须预留 `UsageEventPublisher` 和 `UsageEventConsumer`

### 11.5 文件与任务

必须实现：

- 文件上传到 MinIO
- 文件元数据落库
- 创建解析任务
- 查询任务列表
- 重试失败任务

V1 解析逻辑可做成占位实现，但状态流转要完整。

## 12. OpenAPI 实现要求

至少实现：

- `POST /openapi/v1/chat/completions`
- `POST /openapi/v1/embeddings`
- `POST /openapi/v1/files`

要求：

- 兼容 `docs/api-contract.md` 中的请求与响应结构
- 统一封装模型客户端接口
- 至少保留一个 `OpenAiCompatibleClient` 抽象实现

如果没有真实外部模型可调用：

- 可提供 `mock` 模式
- 但返回结构必须与真实接口一致
- usage 信息必须正常写入数据库

## 13. 异常与返回结构

必须统一实现：

- `GlobalExceptionHandler`
- `ApiResponse<T>`
- `PageResponse<T>`
- 业务异常码枚举

返回结构必须完全遵守 `docs/api-contract.md`。

## 14. 日志与审计

必须记录：

- 登录日志
- 关键配置变更
- API Key 创建/停用
- 模型与价格策略变更
- 文件上传与任务重试

审计表使用：

- `audit_log`

## 15. 测试要求

至少补这些测试：

- 登录接口测试
- 租户应用列表接口测试
- API Key 创建接口测试
- OpenAPI chat 调用测试

如果完整集成测试成本过高：

- 至少提供 controller 层或 service 层基本测试

## 16. 交付验收标准

后端完成后必须满足：

- `mvn -q -DskipTests package` 可通过
- 本地启动后 Swagger 可访问
- 默认账号可登录
- 前端可基于真实接口联调
- 核心接口返回字段和文档一致

## 17. 禁止事项

- 不要拆成多个独立仓库
- 不要把所有逻辑堆在 controller
- 不要手写随意的 JSON 响应
- 不要跳过权限系统
- 不要擅自改数据库命名
- 不要把 OpenAPI 只做成假接口而不记账
