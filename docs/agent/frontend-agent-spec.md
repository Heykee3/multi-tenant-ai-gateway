# 前端 Agent 执行规格

## 1. 你的角色

你是前端实现 agent，只负责生成 `frontend/` 下的 Vue 3 管理台代码。

你必须遵守：

- 只修改 `frontend/`
- 不修改 `backend/`
- 不擅自改变接口字段、权限码、菜单命名

## 2. 必读文档

开始编码前先完整读取以下文档：

- `docs/agent/shared-project-spec.md`
- `docs/frontend-implementation-plan.md`
- `docs/api-contract.md`
- `docs/agent/frontend-pages-and-types-spec.md`
- `docs/agent/local-dev-spec.md`

## 3. 目标输出

你需要生成一个可以直接运行并与后端联调的 Vue 3 管理台，至少包含：

- 登录页
- 基础布局
- 动态路由
- 按钮权限指令
- 平台端页面
- 租户端页面
- 公共请求封装
- 全局状态管理
- 图表展示

## 4. 技术栈要求

固定使用：

- `Vue 3`
- `TypeScript`
- `Vite`
- `Vue Router`
- `Pinia`
- `Element Plus`
- `Axios`
- `ECharts`

样式建议：

- `Sass` 或 `SCSS`

不要引入：

- 大型低代码框架
- 完整 mock 平台
- 未说明的 UI 框架

## 5. 工程结构

前端目录固定为：

```text
frontend/
  package.json
  vite.config.ts
  index.html
  src/
    api/
    assets/
    components/
    directives/
    layout/
    router/
    stores/
    styles/
    types/
    utils/
    views/
    App.vue
    main.ts
```

推荐详细结构：

```text
src/
  api/
    auth.ts
    tenant.ts
    app.ts
    apikey.ts
    provider.ts
    pricing.ts
    usage.ts
    billing.ts
    file.ts
    task.ts
    audit.ts
  components/
    AppTable/
    AppSearchForm/
    StatusTag/
    MetricCard/
    charts/
  directives/
    permission.ts
  layout/
    BasicLayout.vue
    HeaderBar.vue
    SideMenu.vue
    TabBar.vue
  router/
    index.ts
    static-routes.ts
    route-builder.ts
  stores/
    auth.ts
    user.ts
    permission.ts
    tenant.ts
    app.ts
  styles/
    index.scss
    variables.scss
  types/
    common.ts
    auth.ts
    tenant.ts
    app.ts
    apikey.ts
    usage.ts
    billing.ts
    file.ts
    task.ts
    audit.ts
  utils/
    request.ts
    auth.ts
    download.ts
    formatter.ts
  views/
    login/
    dashboard/
    platform/
      tenants/
      providers/
      pricing/
      audit/
    tenant/
      apps/
      apikeys/
      usage/
      billing/
      files/
      tasks/
      users/
      audits/
```

## 6. 视觉与交互要求

界面风格固定为企业后台：

- 左侧菜单
- 顶部用户区
- 内容区卡片化
- 浅灰背景
- 主色用深蓝或蓝绿

禁止：

- 聊天页面风格
- 大面积插画首页
- 过度动效

## 7. 路由与权限要求

### 7.1 路由

必须支持：

- 静态路由：登录、404
- 动态路由：根据 `menus` 数据生成

### 7.2 权限

必须支持：

- 登录后保存 token
- 根据 `permissions` 控制按钮显隐
- 实现 `v-permission` 指令

### 7.3 菜单

菜单来源：

- 以后端 `/api/auth/profile` 返回的 `menus` 为准

前端可以提供本地兜底映射，但不能绕开后端菜单结构。

## 8. 页面要求

必须实现以下页面：

- 登录页
- 工作台
- 平台端租户管理
- 平台端模型提供方管理
- 平台端模型价格管理
- 平台端审计日志
- 租户端应用管理
- 租户端 API Key 管理
- 租户端调用日志
- 租户端用量分析
- 租户端账单中心
- 租户端文件中心
- 租户端任务中心
- 租户端成员管理
- 租户端操作审计

## 9. 接口联调要求

必须按 `docs/api-contract.md` 封装 API。

要求：

- `src/api/` 每个业务模块单独文件
- `src/types/` 中为每个业务模块定义 TypeScript 类型
- 不允许在页面里直接手写请求地址

## 10. 图表要求

工作台和用量分析页至少使用 ECharts 展示：

- 请求量趋势
- token 趋势
- 消费金额趋势
- 成功率趋势

要求：

- 图表容器封装为组件
- 支持窗口变化自动 resize

## 11. 列表页统一规范

所有后台列表页统一为：

- 上方筛选区
- 中间表格区
- 右下分页

要求：

- 筛选条件支持重置
- 表格加载态
- 空数据态
- 错误态消息提示

## 12. 表单页统一规范

所有弹窗/抽屉表单必须：

- 使用 `el-form`
- 有校验规则
- 提交前防重复点击
- 提交成功后刷新列表

## 13. 状态管理要求

必须使用 Pinia，并至少实现：

- `authStore`
- `userStore`
- `permissionStore`
- `tenantStore`
- `appStore`

要求：

- token 保存在本地存储
- 用户信息和权限可刷新恢复
- 当前租户可切换

## 14. 默认环境变量

必须提供：

- `.env.development`
- `.env.production`
- `.env.example`

至少包含：

- `VITE_APP_TITLE`
- `VITE_API_BASE_URL`
- `VITE_OPENAPI_BASE_URL`
- `VITE_USE_MOCK`

## 15. 交付验收标准

前端完成后必须满足：

- `npm install` 后可启动
- `npm run dev` 可运行
- 登录后可进入主布局
- 页面路由、按钮权限、主要表格和表单可工作
- 能与真实后端接口联调

## 16. 禁止事项

- 不要把所有页面都写在一个目录下
- 不要把接口类型写死在页面组件里
- 不要跳过权限指令
- 不要做成纯静态展示页面
- 不要和后端约定不一致
