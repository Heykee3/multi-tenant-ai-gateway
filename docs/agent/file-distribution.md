# Agent 文件分发清单

## 1. 共享给前后端 agent 的文件

这些文件必须同时给两个 agent：

- `docs/agent/shared-project-spec.md`
- `docs/agent/local-dev-spec.md`
- `docs/api-contract.md`
- `docs/database-schema.sql`
- `docs/sql/init-demo-data.sql`

原因：

- 统一仓库结构
- 统一接口命名
- 统一数据库命名
- 统一本地运行方式

## 2. 只给后端 agent 的文件

- `docs/backend-implementation-plan.md`
- `docs/agent/backend-agent-spec.md`
- `docs/agent/backend-dto-vo-spec.md`

如果你想让后端 agent 理解整体前端页面场景，也可以额外补：

- `docs/frontend-implementation-plan.md`

但这不是必须文件。

## 3. 只给前端 agent 的文件

- `docs/frontend-implementation-plan.md`
- `docs/agent/frontend-agent-spec.md`
- `docs/agent/frontend-pages-and-types-spec.md`

如果你想让前端 agent 理解后端模块边界，也可以额外补：

- `docs/backend-implementation-plan.md`

但这不是必须文件。

## 4. 推荐最小投喂组合

### 给后端 agent

- `docs/agent/shared-project-spec.md`
- `docs/agent/local-dev-spec.md`
- `docs/api-contract.md`
- `docs/database-schema.sql`
- `docs/sql/init-demo-data.sql`
- `docs/backend-implementation-plan.md`
- `docs/agent/backend-agent-spec.md`
- `docs/agent/backend-dto-vo-spec.md`

### 给前端 agent

- `docs/agent/shared-project-spec.md`
- `docs/agent/local-dev-spec.md`
- `docs/api-contract.md`
- `docs/frontend-implementation-plan.md`
- `docs/agent/frontend-agent-spec.md`
- `docs/agent/frontend-pages-and-types-spec.md`

## 5. 并行开发时的补充说明

你给两个 agent 下指令时，建议额外明确三句话：

1. 只改自己负责的目录
2. 不要擅自修改共享接口和字段名
3. 如果发现文档缺项，先按现有命名体系补齐，不要另起一套结构

## 6. 实际建议

如果你只想先把后端做出来，再让前端联调：

- 先把后端那套文件给后端 agent
- 等后端 Swagger 跑起来，再给前端 agent

如果你想并行做：

- 先同时给共享文档
- 再补各自专用文档
- 前端先按接口清单和页面规格做壳子
- 后端按数据库和 DTO 规格补真实接口
