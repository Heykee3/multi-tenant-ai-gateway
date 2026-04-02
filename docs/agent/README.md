# Agent 交付文档索引

这组文档不是高层方案，而是给前端 agent 和后端 agent 直接开工用的执行规格。

## 1. 共享文档

- `docs/agent/shared-project-spec.md`
- `docs/agent/local-dev-spec.md`
- `docs/api-contract.md`
- `docs/database-schema.sql`
- `docs/sql/init-demo-data.sql`

## 2. 后端专用文档

- `docs/backend-implementation-plan.md`
- `docs/agent/backend-agent-spec.md`
- `docs/agent/backend-dto-vo-spec.md`

## 3. 前端专用文档

- `docs/frontend-implementation-plan.md`
- `docs/agent/frontend-agent-spec.md`
- `docs/agent/frontend-pages-and-types-spec.md`

## 4. 推荐投喂方式

如果你要并行开工：

1. 先把共享文档同时给前端 agent 和后端 agent
2. 再分别补各自的专用文档
3. 明确告诉两个 agent 只改自己负责的目录

推荐目录分工：

- 前端 agent 只负责 `frontend/`
- 后端 agent 只负责 `backend/`
- 基础部署文件可先由后端 agent 负责 `deploy/`

## 5. 文档定位

每份文档的作用如下：

- `shared-project-spec.md`：统一产品边界、仓库结构、技术栈、命名和交付标准
- `backend-agent-spec.md`：后端 agent 直接执行的实现任务书
- `backend-dto-vo-spec.md`：后端接口字段、类名、分组、返回结构细化
- `frontend-agent-spec.md`：前端 agent 直接执行的实现任务书
- `frontend-pages-and-types-spec.md`：页面、路由、表格、表单、状态管理和类型细化
- `local-dev-spec.md`：本地运行、环境变量、联调、默认账号和验收规则

## 6. 注意事项

- 现有 `docs/*.md` 中的高层方案依然保留，主要用于解释项目背景和设计思路
- `docs/agent/*` 和 `docs/sql/*` 才是直接投喂 agent 的主文档
- 如果 agent 需要自行补 README、Swagger、初始化脚本或测试，请以这些文档为准，不要另起命名体系
