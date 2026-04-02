# 本地开发、联调与验收规格

## 1. 目标

这份文档用于约束前后端本地运行方式、环境变量、默认账号、联调顺序和验收路径。

## 2. 基础目录

最终本地目录应为：

```text
backend/
frontend/
deploy/
docs/
```

## 3. 本地基础设施

后端依赖以下服务：

- MySQL 8
- Redis 7
- Kafka
- MinIO

推荐由 `deploy/docker-compose.yml` 启动。

## 4. Docker Compose 服务要求

`deploy/docker-compose.yml` 至少包含：

- `mysql`
- `redis`
- `kafka`
- `minio`

可选：

- `zookeeper` 或 KRaft 模式 Kafka
- `backend`
- `frontend`
- `nginx`

## 5. 后端环境变量

后端至少支持以下配置：

- `APP_PORT=18080`
- `DB_HOST=127.0.0.1`
- `DB_PORT=3306`
- `DB_NAME=ai_gateway_saas`
- `DB_USERNAME=root`
- `DB_PASSWORD=123456`
- `REDIS_HOST=127.0.0.1`
- `REDIS_PORT=6379`
- `REDIS_PASSWORD=`
- `KAFKA_BOOTSTRAP_SERVERS=127.0.0.1:9092`
- `MINIO_ENDPOINT=http://127.0.0.1:9000`
- `MINIO_ACCESS_KEY=minioadmin`
- `MINIO_SECRET_KEY=minioadmin`
- `MINIO_BUCKET=ai-gateway`
- `JWT_SECRET=<自定义安全密钥>`
- `JWT_EXPIRE_SECONDS=7200`

## 6. 前端环境变量

前端至少支持以下配置：

- `VITE_APP_TITLE=AI Gateway SaaS`
- `VITE_API_BASE_URL=http://127.0.0.1:18080/api`
- `VITE_OPENAPI_BASE_URL=http://127.0.0.1:18080/openapi/v1`
- `VITE_USE_MOCK=false`

## 7. 默认账号

默认账号必须由后端启动初始化器生成：

- 平台管理员：`platform_admin / Admin@123456`
- 租户管理员：`tenant_admin / Admin@123456`
- 租户开发者：`tenant_dev / Dev@123456`
- 租户财务：`tenant_finance / Finance@123456`

默认租户编码：

- `demo-tenant`

## 8. 启动顺序

推荐本地启动顺序：

1. 启动 Docker Compose 中的 MySQL、Redis、Kafka、MinIO
2. 启动后端
3. 确认后端 Swagger 和健康检查可访问
4. 启动前端
5. 使用默认账号登录联调

## 9. 后端本地运行要求

必须支持：

- `mvn spring-boot:run`
- 或 IDE 直接启动主类

启动后应提供：

- Swagger UI
- 统一健康检查接口

推荐健康检查接口：

- `GET /actuator/health`

## 10. 前端本地运行要求

必须支持：

- `npm install`
- `npm run dev`

启动后应通过浏览器访问：

- `http://127.0.0.1:5173`

## 11. 联调顺序

前后端联调按以下顺序验证：

1. 登录接口
2. `/api/auth/profile`
3. 平台租户列表
4. 租户应用列表
5. API Key 列表与创建
6. 用量汇总与调用日志
7. 账单与余额
8. 文件上传与任务列表

## 12. 最小验收路径

必须走通以下最小业务链路：

1. 用 `tenant_admin` 登录前端
2. 进入应用管理创建一个应用
3. 为该应用创建一个 API Key
4. 用该 API Key 调用 `POST /openapi/v1/chat/completions`
5. 前端在调用日志页能看到该调用记录
6. 前端在用量分析页能看到统计数据
7. 前端在账单或余额页能看到余额变化

## 13. 演示数据要求

启动后至少应存在以下演示数据：

- 1 个平台管理员账号
- 1 个示例租户
- 1 条余额账户记录
- 2 个模型提供方
- 3 个示例模型
- 3 条价格策略
- 1 个默认应用

## 14. Swagger 约束

后端必须开放 Swagger，并按模块分组。

前端不需要内嵌 Swagger 页面。

## 15. 失败兜底策略

如果 Kafka 暂时无法联通：

- 后端允许降级为同步写库
- 但必须保留异步发布接口和代码结构

如果真实模型无法调用：

- 后端允许开启 mock provider
- 但必须保证 usage_event、账务和日志链路可跑通

## 16. 验收清单

### 后端验收

- 可以启动
- 可以登录
- Swagger 可访问
- 核心接口可返回真实 JSON
- 默认账号和演示数据已生成

### 前端验收

- 可以启动
- 可以登录
- 菜单和权限正常
- 主要页面可打开
- 能展示真实接口数据

### 联调整体验收

- 从登录到创建应用到生成 Key 到调用 OpenAPI 到查看用量，整条链路可跑通
