# 多租户 AI 应用接入与计费平台前端实现方案

## 1. 项目目标

本项目的前端不是做一个简单的聊天页，而是实现一个面向企业租户的管理控制台。控制台需要支撑以下核心场景：

- 租户管理员管理应用、API Key、成员、模型权限和账单
- 平台管理员管理租户、模型渠道、价格策略、告警和审计
- 开发者查看接入文档、调用记录、文件任务和使用量趋势
- 财务角色查看账单、余额、充值记录和扣费明细

前端目标是做出一个完整的 ToB 管理台，体现你对后台系统信息架构、权限控制、状态管理和复杂表单交互的理解。

## 2. 技术栈选型

推荐主方案：

- `Vue 3`
- `TypeScript`
- `Vite`
- `Vue Router`
- `Pinia`
- `Element Plus`
- `Axios`
- `ECharts`
- `UnoCSS` 或 `Sass`

推荐原因：

- Vue 3 上手快，适合以后端为主的项目快速交付
- Element Plus 适合后台系统，组件成熟，表单和表格效率高
- Pinia 足够轻，适合租户、用户、权限、全局配置等状态管理
- ECharts 适合展示调用量、账单趋势、错误率和模型分布

如果你更熟 React，可以等价替换为：

- `React + TypeScript + Vite + React Router + Zustand + Ant Design`

但从开发效率和简历表达看，Vue 版本更适合你这个项目。

## 3. 前端定位

建议将前端拆成两类视图：

- 平台管理端
- 租户管理端

两者可以共用一个前端项目，通过登录角色和路由权限区分页面。这样实现成本更低，也更利于展示权限设计能力。

## 4. 页面结构设计

### 4.1 一级菜单

公共模块：

- 登录页
- 工作台
- 个人中心
- 操作审计

平台端模块：

- 租户管理
- 模型渠道管理
- 模型价格管理
- 账务中心
- 运行监控
- 系统配置

租户端模块：

- 应用管理
- API Key 管理
- 调用日志
- 用量分析
- 账单中心
- 文件中心
- 任务中心
- 成员与角色
- 接入文档

### 4.2 关键页面说明

#### 登录页

功能：

- 账号密码登录
- 租户切换
- 图形验证码或短信验证码扩展位
- 登录后按角色跳转默认首页

展示重点：

- 区分平台用户和租户用户
- 登录态存储和权限恢复

#### 工作台

功能：

- 今日调用量
- 本月费用
- 错误率
- 平均响应时间
- 余额预警
- 最近失败任务

展示重点：

- 卡片统计
- 趋势图
- 状态告警

#### 应用管理

功能：

- 创建应用
- 编辑应用基础信息
- 配置允许访问的模型
- 配置回调地址/IP 白名单
- 查看应用维度的调用趋势

展示重点：

- 表单校验
- 分步创建
- 复杂配置项管理

#### API Key 管理

功能：

- 创建 Key
- 停用/启用
- 展示权限范围
- 查看最近使用时间
- 查看限流和日额度

展示重点：

- 敏感信息脱敏展示
- 二次确认操作
- 权限控制按钮显隐

#### 调用日志

功能：

- 查询请求时间、模型、状态、耗时、token 使用量
- 支持按应用、模型、时间范围筛选
- 查看单次请求详情和失败原因

展示重点：

- 复杂筛选条件
- 大表格分页
- 明细抽屉

#### 用量分析

功能：

- 按天/小时查看 token 趋势
- 按模型查看消费排行
- 按应用查看使用分布
- 成功率和耗时分析

展示重点：

- 图表联动
- 统计维度切换
- 导出报表

#### 账单中心

功能：

- 月账单列表
- 账单详情
- 充值记录
- 扣费记录
- 当前余额

展示重点：

- 金额格式化
- 对账展示
- 账单状态管理

#### 文件中心

功能：

- 上传文件
- 查看文件状态
- 触发解析任务
- 下载原始文件

展示重点：

- 分片上传或普通上传
- 异步任务状态轮询
- 文件预览扩展位

#### 任务中心

功能：

- 文件解析任务列表
- 重试失败任务
- 查看错误信息
- 查看处理耗时

展示重点：

- 状态标签
- 重试按钮权限控制
- 任务日志详情

#### 成员与角色

功能：

- 成员邀请
- 角色分配
- 权限矩阵查看

展示重点：

- RBAC 可视化
- 菜单级权限和按钮级权限

## 5. 前端项目结构

建议目录：

```text
src/
  api/
    auth.ts
    tenant.ts
    app.ts
    api-key.ts
    usage.ts
    billing.ts
    file.ts
    task.ts
    provider.ts
  assets/
  components/
    common/
    chart/
    table/
    form/
  layout/
    BasicLayout.vue
    BlankLayout.vue
  router/
    index.ts
    guard.ts
    routes/
  stores/
    auth.ts
    user.ts
    tenant.ts
    dict.ts
    app.ts
  types/
    auth.ts
    app.ts
    billing.ts
    usage.ts
  utils/
    request.ts
    permission.ts
    formatter.ts
  views/
    login/
    dashboard/
    tenant/
    application/
    api-key/
    usage/
    billing/
    file/
    task/
    provider/
    audit/
  App.vue
  main.ts
```

## 6. 路由与权限设计

建议做两层权限：

- 路由级权限
- 按钮级权限

权限来源：

- 登录后后端返回 `menus + permissions`
- 前端在路由守卫中按角色动态注册路由
- 页面按钮通过 `v-permission` 指令控制

示例权限点：

- `tenant:app:create`
- `tenant:apikey:disable`
- `tenant:billing:view`
- `platform:tenant:list`
- `platform:pricing:update`

这部分是 ToB 项目前端的重要亮点，建议一定实现。

## 7. 状态管理设计

建议使用 Pinia，拆分如下：

- `authStore`：登录态、token、刷新逻辑
- `userStore`：用户信息、角色、权限点
- `tenantStore`：当前租户、租户列表、默认租户
- `appStore`：当前应用上下文
- `dictStore`：枚举、状态字典、模型列表缓存

建议只把全局共享状态放进 store，其余列表查询条件放在页面本地，避免 store 过重。

## 8. 接口封装规范

统一封装 `request.ts`：

- 自动附带 JWT
- 统一处理 `401/403/500`
- 请求超时控制
- 错误消息提示
- 文件下载处理
- 幂等请求头预留

接口模块按领域拆分，不要把所有接口写在一个文件。

示例：

```ts
export function fetchAppList(params: AppQuery) {
  return request.get<ApiPage<AppVO>>('/tenant/apps', { params })
}
```

## 9. 关键交互方案

### 9.1 创建应用

建议做成分步抽屉：

1. 填写应用基础信息
2. 选择可用模型
3. 配置限流和回调
4. 创建成功后引导生成 API Key

### 9.2 API Key 展示

- 列表中只显示前缀和后缀
- 复制动作二次确认
- 新建时仅展示一次完整密钥

### 9.3 文件上传

- 上传后立即展示任务状态
- 若文件较大，显示进度条
- 解析中状态采用轮询或 WebSocket 扩展位

### 9.4 图表展示

- 工作台只展示高层指标
- 详细分析页再提供时间粒度切换、模型筛选和导出

## 10. UI 设计建议

视觉方向建议做成偏企业 SaaS 风格：

- 主色建议使用蓝绿或深青，不要默认紫色
- 页面背景采用浅灰层级，卡片留足留白
- 核心数字使用大号等宽字体
- 图表配色统一，区分成功、失败、告警、余额不足

组件规范：

- 列表页统一“筛选区 + 表格区 + 分页”
- 详情页统一“概览卡片 + 标签页”
- 表单页统一“分组标题 + 帮助说明”

## 11. 与后端协作的接口清单

建议前后端先对齐以下接口：

- `POST /api/auth/login`
- `GET /api/auth/profile`
- `GET /api/platform/tenants`
- `POST /api/tenant/apps`
- `GET /api/tenant/apps`
- `POST /api/tenant/api-keys`
- `PATCH /api/tenant/api-keys/{id}/status`
- `GET /api/tenant/usage/summary`
- `GET /api/tenant/usage/logs`
- `GET /api/tenant/bills`
- `GET /api/tenant/bills/{id}`
- `POST /api/tenant/files/upload`
- `GET /api/tenant/tasks`
- `GET /api/platform/providers`
- `POST /api/platform/pricing`

前端开发早期可以先用 `Mock` 数据联调，等后端基础接口稳定后切真实接口。

## 12. 前端开发阶段

### 第一阶段：可运行骨架

- 搭建 Vue 3 + Vite + Element Plus
- 完成登录页、基础布局、动态路由
- 建立请求封装和全局状态

### 第二阶段：核心业务页面

- 工作台
- 应用管理
- API Key 管理
- 调用日志
- 用量分析

### 第三阶段：经营与运营页面

- 账单中心
- 文件中心
- 任务中心
- 平台端模型渠道管理

### 第四阶段：体验优化

- 权限细化
- 筛选性能优化
- 导出功能
- 空状态和异常状态优化

## 13. 简历中可强调的前端亮点

- 基于 `Vue 3 + TypeScript + Pinia + Element Plus` 实现企业级多租户管理控制台
- 实现平台端和租户端双视角权限系统，支持动态路由与按钮级鉴权
- 封装通用表格、搜索表单和图表组件，统一调用日志、账单和任务中心页面模式
- 对接账单、调用趋势、模型分布等可视化看板，实现复杂筛选和报表导出
- 实现文件上传、任务状态轮询、密钥脱敏展示等后台管理场景

## 14. 前端交付标准

至少完成以下内容，前端就已经足够支撑简历主项目：

- 登录与权限
- 工作台
- 应用管理
- API Key 管理
- 调用日志
- 用量分析
- 账单中心
- 文件与任务中心

如果时间有限，优先保证业务完整性，不要把时间花在复杂动效上。
