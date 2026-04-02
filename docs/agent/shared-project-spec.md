# 多租户 AI 应用接入与计费平台共享执行规格

## 1. 项目目标

实现一个面向企业租户的 AI 接入平台，提供：

- 多租户后台管理
- 应用与 API Key 管理
- 模型渠道与价格策略管理
- 统一 OpenAI 风格调用接口
- 调用量统计与账单
- 文件上传与解析任务
- 审计日志

这个项目的重点不是聊天 UI，而是完整的 ToB 管理后台和后端计量计费链路。

## 2. 仓库结构

代码仓库统一采用以下目录结构：

```text
project1/
  backend/
  frontend/
  deploy/
  docs/
    agent/
    sql/
```

要求：

- 后端 agent 只允许修改 `backend/` 和必要的 `deploy/`
- 前端 agent 只允许修改 `frontend/`
- `docs/` 目录只用于文档，不要把代码生成到这里

## 3. 技术栈

后端：

- `Java 17`
- `Spring Boot 3.5.x`
- `Spring Security`
- `MyBatis-Plus`
- `MySQL 8`
- `Redis 7`
- `Kafka`
- `MinIO`
- `SpringDoc OpenAPI`
- `Docker Compose`

前端：

- `Vue 3`
- `TypeScript`
- `Vite`
- `Vue Router`
- `Pinia`
- `Element Plus`
- `Axios`
- `ECharts`

## 4. 命名与边界

统一项目名：

- 英文名：`ai-gateway-saas`
- 数据库名：`ai_gateway_saas`
- 后端基础包名：`com.example.aigateway`

统一端口：

- 前端开发端口：`5173`
- 后端应用端口：`18080`
- MySQL：`3306`
- Redis：`6379`
- Kafka：`9092`
- MinIO API：`9000`
- MinIO Console：`9001`

## 5. 功能范围

本期必须实现：

- 登录与权限
- 平台端租户管理
- 平台端模型渠道、模型、价格管理
- 租户端应用管理
- 租户端 API Key 管理
- 租户端调用日志与用量趋势
- 租户端账单、余额、流水、充值记录
- 租户端文件上传、任务列表、重试
- 平台端和租户端审计日志
- 对外 `chat/completions`、`embeddings`、`files` 接口

本期不要求：

- 真正的向量数据库集成
- 完整的 RAG 检索
- 支付网关接入
- 多语言国际化
- 移动端适配

## 6. 统一数据约束

- 所有核心业务表带 `tenant_id`
- 所有金额字段使用 `decimal(18,4)`
- 所有 token 统计使用 `bigint`
- 所有业务删除默认使用软删除
- 时间字段统一使用数据库 `datetime`
- 统一响应结构以 `docs/api-contract.md` 为准

## 7. 权限约束

角色最少包含：

- `PLATFORM_ADMIN`
- `PLATFORM_OPERATOR`
- `TENANT_ADMIN`
- `TENANT_DEVELOPER`
- `TENANT_FINANCE`
- `TENANT_AUDITOR`

权限码命名规则：

- 平台端：`platform:模块:动作`
- 租户端：`tenant:模块:动作`

例如：

- `platform:tenant:list`
- `platform:pricing:create`
- `tenant:app:create`
- `tenant:apikey:update`
- `tenant:usage:view`

## 8. 接口约束

共享接口约束必须遵循：

- `docs/api-contract.md`

后端 agent 不允许擅自更改接口前缀或响应结构。  
前端 agent 不允许擅自修改接口字段命名。

## 9. 数据库约束

基础表结构必须遵循：

- `docs/database-schema.sql`

如果代码实现时发现需要补充列：

- 优先使用现有字段
- 如确有必要，新增字段必须兼容现有命名风格
- 不能推翻既有表结构

## 10. 初始化数据约束

初始化分两层：

- SQL 初始演示业务数据：`docs/sql/init-demo-data.sql`
- 应用启动时自动插入账号、角色、权限、菜单

原因：

- 登录密码需要在后端用密码编码器生成
- 菜单和权限更适合由后端初始化器维护

## 11. UI 约束

前端统一采用企业后台风格：

- 浅色背景
- 左侧菜单 + 顶部导航
- 表格和筛选区风格统一
- 禁止做成聊天网站风格

## 12. 可交付标准

前端必须可运行，且至少实现：

- 登录页
- 动态路由和权限
- 主要管理页面
- 与真实接口联调

后端必须可运行，且至少实现：

- Spring Boot 工程
- 数据库初始化
- JWT 登录鉴权
- 主要业务接口
- Swagger 文档

## 13. 联调顺序

推荐严格按以下顺序：

1. 登录与获取用户信息
2. 菜单权限
3. 应用管理
4. API Key 管理
5. 模型与价格管理
6. 用量与调用日志
7. 账单与余额
8. 文件与任务
9. 审计日志

## 14. 代码生成时的执行原则

- 优先保证结构和可运行性
- 不做花哨设计
- 不引入文档未要求的大型中间件
- 避免一次性过度微服务化
- 保证前后端命名一致
