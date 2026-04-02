# 多租户 AI 应用接入与计费平台后端实现方案

## 1. 项目定位

该项目定位为一个面向企业租户的 AI 接入平台。平台统一封装模型调用入口，对外提供一致的 API，对内完成租户鉴权、限流配额、调用审计、token 计量、账单汇总和文件异步处理。

这个项目最适合展示 Java 后端能力的点在于：

- 多租户隔离
- API 网关式接入
- Redis 限流与缓存
- Kafka 异步链路
- 计量计费
- 文件处理任务
- RBAC 权限系统
- Docker 化部署

## 2. 技术栈选型

推荐主方案：

- `Java 17`
- `Spring Boot 3.5.x`
- `Spring Security`
- `MyBatis-Plus`
- `MySQL 8`
- `Redis 7`
- `Kafka`
- `MinIO`
- `Spring AI`
- `MapStruct`
- `Lombok`
- `Hibernate Validator`
- `SpringDoc OpenAPI`
- `Docker Compose`

加分项：

- `Nginx`
- `Prometheus + Grafana`
- `SkyWalking` 或 `Micrometer Tracing`
- `XXL-Job` 或自研调度补偿

## 3. 架构目标

### 3.1 业务目标

- 支持平台管理员管理租户、模型渠道和价格策略
- 支持租户管理员创建应用和 API Key
- 支持应用通过统一协议调用模型
- 支持按租户、应用、模型进行 token 计量与消费汇总
- 支持余额、账单、充值和扣费记录
- 支持文件上传和异步解析任务

### 3.2 技术目标

- 单体优先，保留清晰边界，避免一开始做重微服务
- 业务表统一接入 `tenant_id`
- 同步主链路尽量短，重计算与汇总走 MQ
- 对外接口保持 OpenAI 风格，便于简历叙述和后续扩展

## 4. 推荐系统结构

初版建议使用“模块化单体 + 独立 Worker”：

```text
ai-platform
  platform-admin
  tenant-center
  openapi-gateway
  billing-center
  file-center
  common

ai-worker
  usage-consumer
  billing-summary-job
  file-ingest-worker
```

不建议 V1 就拆成多个独立微服务。面试中更好的说法是：

- 业务按领域模块化设计
- 对外网关和异步 Worker 做物理隔离
- 当租户规模扩大后可平滑拆分

这比空泛地说“用了微服务”更可信。

## 5. 模块划分

### 5.1 auth 模块

职责：

- 登录认证
- JWT 签发
- 用户、角色、权限校验
- 登录审计

核心接口：

- `POST /api/auth/login`
- `GET /api/auth/profile`
- `POST /api/auth/logout`

### 5.2 tenant 模块

职责：

- 租户管理
- 租户成员管理
- 默认配额与状态管理

平台端接口：

- `GET /api/platform/tenants`
- `POST /api/platform/tenants`
- `PATCH /api/platform/tenants/{id}/status`

### 5.3 app-client 模块

职责：

- 应用创建与维护
- API Key 生成
- 模型授权
- 限流配置

租户端接口：

- `POST /api/tenant/apps`
- `GET /api/tenant/apps`
- `POST /api/tenant/api-keys`
- `PATCH /api/tenant/api-keys/{id}/status`

### 5.4 openapi 模块

职责：

- 统一模型调用入口
- 租户识别
- API Key 校验
- 限流和幂等
- 路由至具体模型提供方
- 返回调用结果和 usage 信息

核心接口建议：

- `POST /openapi/v1/chat/completions`
- `POST /openapi/v1/embeddings`
- `POST /openapi/v1/files`

### 5.5 provider 模块

职责：

- 模型提供方配置
- 模型定义管理
- 模型与价格绑定
- 主备渠道配置

### 5.6 usage 模块

职责：

- 记录调用事件
- 汇总小时级和天级统计
- 提供趋势报表

### 5.7 billing 模块

职责：

- 账户余额
- 扣费记录
- 账单生成
- 月账单查询

### 5.8 file-task 模块

职责：

- 文件元数据记录
- 对象存储上传
- 异步解析任务
- 重试和失败处理

### 5.9 audit 模块

职责：

- 配置变更审计
- 关键操作留痕
- 敏感行为追踪

## 6. 多租户设计

推荐使用共享库 + 行级隔离：

- 所有业务核心表带 `tenant_id`
- 平台管理员可跨租户查询
- 租户管理员只能访问本租户数据
- Mapper 查询统一自动注入租户条件

实现建议：

- 登录态中带 `tenant_id`
- API Key 解析后绑定 `tenant_id`
- `TenantContext` 存放当前租户
- MyBatis 拦截器统一补充查询条件

为什么不建议一开始做分库分表：

- 成本过高
- 简历面试中不容易讲清楚收益
- 当前项目重点在业务链路，不在海量数据架构

## 7. 权限模型

采用标准 RBAC：

- 用户
- 角色
- 菜单
- 权限点

推荐角色：

- 平台管理员
- 平台运营
- 租户管理员
- 开发者
- 财务
- 审计员

关键点：

- 平台端和租户端权限体系分开配置
- 接口权限和菜单权限统一命名
- 审计日志记录操作者、租户、目标对象、动作和结果

## 8. 数据库设计

### 8.1 核心表

基础与权限：

- `tenant`
- `sys_user`
- `sys_role`
- `sys_permission`
- `sys_user_role`
- `tenant_user`

应用接入：

- `app_client`
- `app_model_binding`
- `api_key`

模型配置：

- `model_provider`
- `model_definition`
- `model_pricing`

调用与计量：

- `usage_event`
- `usage_summary_hour`
- `usage_summary_day`

账务：

- `account_balance`
- `billing_record`
- `monthly_bill`
- `recharge_record`

文件与任务：

- `file_object`
- `ingest_task`

审计：

- `audit_log`

### 8.2 表设计建议

#### tenant

- `id`
- `tenant_code`
- `tenant_name`
- `status`
- `balance_amount`
- `created_at`

#### app_client

- `id`
- `tenant_id`
- `app_code`
- `app_name`
- `status`
- `rate_limit_qps`
- `daily_quota`
- `ip_whitelist`
- `callback_url`

#### api_key

- `id`
- `tenant_id`
- `app_id`
- `key_prefix`
- `secret_hash`
- `status`
- `expired_at`
- `last_used_at`

注意：

- API Key 不要明文存库
- 完整密钥只在创建时返回一次

#### usage_event

- `id`
- `tenant_id`
- `app_id`
- `api_key_id`
- `provider_id`
- `model_code`
- `request_id`
- `trace_id`
- `input_tokens`
- `output_tokens`
- `total_tokens`
- `latency_ms`
- `request_status`
- `error_code`
- `unit_price_input`
- `unit_price_output`
- `total_amount`
- `created_at`

#### monthly_bill

- `id`
- `tenant_id`
- `bill_month`
- `total_amount`
- `paid_amount`
- `status`
- `generated_at`

#### ingest_task

- `id`
- `tenant_id`
- `file_id`
- `task_type`
- `status`
- `retry_count`
- `error_message`
- `started_at`
- `finished_at`

## 9. 核心链路设计

### 9.1 模型调用主链路

请求流程：

1. 客户端调用统一接口
2. 网关读取 `Authorization` 中的 API Key
3. 校验 Key 状态、租户状态、应用状态
4. Redis 执行限流和配额校验
5. 路由到指定模型提供方
6. 获取响应和 usage 数据
7. 同步返回结果
8. 异步发送 usage_event 到 Kafka

这个链路是项目最重要的部分，建议你画出时序图放到 README。

### 9.2 计量计费链路

异步流程：

1. `usage_event` 写入 Kafka
2. Worker 消费消息
3. 计算本次费用
4. 写入调用明细表
5. 更新小时/天汇总表
6. 扣减账户余额
7. 写入账务流水
8. 余额不足时触发预警

这里可以解释为什么使用异步：

- 减少主调用链路延迟
- 便于汇总和失败重试
- 后续支持更多经营分析指标

### 9.3 文件处理链路

流程：

1. 前端上传文件
2. 服务端签发上传凭证或直传 MinIO
3. 保存文件元数据
4. 创建解析任务
5. Worker 拉取任务并处理
6. 更新任务状态和结果

如果时间紧，V1 只做“上传 + 状态流转 + 失败重试”就够了。

## 10. 限流、幂等与一致性

### 10.1 限流

建议使用 Redis + Lua：

- 应用维度 QPS 限流
- API Key 维度日额度控制
- 租户维度余额判断

这样你能在面试里清楚讲出为什么不用单机内存限流。

### 10.2 幂等

建议做两层：

- 请求侧使用 `request_id`
- 消费侧使用事件唯一键防重复记账

特别是 Kafka 消费和账务流水，必须考虑重复消费问题。

### 10.3 一致性

本项目不追求强一致事务，建议采用最终一致：

- 主调用成功后异步计量
- 计量失败进入重试队列
- 重试失败进入死信或人工补偿表

## 11. 模型渠道接入方案

建议先做统一抽象：

```text
ModelProviderClient
  - chat()
  - embedding()
  - uploadFile()
```

实现类：

- `OpenAiCompatibleClient`
- `OllamaClient`（可选）

建议优先做 OpenAI 兼容协议，因为很多模型平台都兼容这一层接口，扩展成本低。

## 12. 缓存设计

适合放入 Redis 的数据：

- API Key 基础信息
- 应用限流配置
- 模型价格配置
- 权限点和菜单
- 热门仪表盘统计结果

缓存策略建议：

- 模型配置和价格策略采用主动失效
- 仪表盘统计采用短 TTL
- 敏感配置变更时同步删除缓存

## 13. 异常与可观测性

建议统一做：

- 全局异常处理
- 统一返回码
- 请求日志
- Trace ID 透传
- API 调用链路日志

监控指标建议：

- 请求数
- 错误数
- 平均响应时间
- 各模型调用量
- Kafka 消费积压
- 余额不足租户数
- 文件任务失败率

## 14. 部署方案

建议本地使用 `Docker Compose`：

- `mysql`
- `redis`
- `kafka`
- `minio`
- `backend-app`
- `worker-app`
- `frontend-app`
- `nginx`

目录建议：

```text
deploy/
  docker-compose.yml
  mysql/
    init.sql
  nginx/
    default.conf
```

这会显著提升项目完整度。

## 15. 后端包结构建议

```text
com.example.aiplatform
  common
    config
    security
    exception
    tenant
    redis
    kafka
    response
  modules
    auth
    tenant
    user
    role
    app
    apikey
    provider
    pricing
    openapi
    usage
    billing
    file
    task
    audit
```

每个模块建议按以下分层：

- `controller`
- `service`
- `manager`
- `mapper`
- `entity`
- `dto`
- `vo`

## 16. 接口清单建议

认证与权限：

- `POST /api/auth/login`
- `GET /api/auth/profile`

平台端：

- `GET /api/platform/tenants`
- `POST /api/platform/providers`
- `GET /api/platform/pricing`
- `POST /api/platform/pricing`

租户端：

- `POST /api/tenant/apps`
- `GET /api/tenant/apps`
- `POST /api/tenant/api-keys`
- `GET /api/tenant/usage/logs`
- `GET /api/tenant/usage/summary`
- `GET /api/tenant/bills`
- `GET /api/tenant/recharges`
- `POST /api/tenant/files`
- `GET /api/tenant/tasks`

OpenAPI：

- `POST /openapi/v1/chat/completions`
- `POST /openapi/v1/embeddings`

## 17. 开发阶段建议

### 第一阶段：基础骨架

- Spring Boot 工程初始化
- 用户、角色、租户、登录认证
- MySQL、Redis、MinIO、Kafka 环境搭建

### 第二阶段：核心接入链路

- 应用管理
- API Key 管理
- 模型调用统一接口
- Redis 限流

### 第三阶段：计量与账单

- usage_event 设计
- Kafka 消费
- 余额扣减
- 日汇总和月账单

### 第四阶段：文件与运维

- 文件上传
- 异步任务
- 审计日志
- Docker Compose 部署

## 18. 简历中可强调的后端亮点

- 基于 `Spring Boot + MySQL + Redis + Kafka + MinIO` 设计并实现多租户 AI 应用接入与计费平台
- 统一封装 OpenAI 风格接口，支持应用级鉴权、租户隔离、模型路由和调用审计
- 使用 Redis + Lua 实现 API Key 限流与配额控制，使用 Kafka 构建异步计量和账单汇总链路
- 设计 token 计量、余额扣减、月账单生成与失败补偿机制，保障计费链路最终一致性
- 实现文件上传、异步解析和任务重试机制，完善审计日志与平台监控能力

## 19. 最低可交付版本

如果时间有限，后端最少要完成以下能力：

- 登录与 RBAC
- 租户管理
- 应用与 API Key 管理
- 统一模型调用接口
- Redis 限流
- usage_event 落库或入 Kafka
- 用量统计与账单查询
- 文件上传与任务状态

只要这几个点做扎实，这个项目就足够作为研究生找工作的核心项目。
