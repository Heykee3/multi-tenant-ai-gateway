import type { ProfileVO } from '@/types/auth';
import type { PageResult } from '@/types/common';
import type { AppDetailVO } from '@/types/app';
import type { ApiKeyVO } from '@/types/apikey';
import type { AuditVO } from '@/types/audit';
import type { BalanceVO, BillingRecordVO, MonthlyBillVO, RechargeRecordVO } from '@/types/billing';
import type { FileVO } from '@/types/file';
import type { PricingVO } from '@/types/pricing';
import type { ModelVO, ProviderVO } from '@/types/provider';
import type { TaskVO } from '@/types/task';
import type { TenantVO } from '@/types/tenant';
import type { DashboardSummary, UsageDetailVO, UsageTrendVO } from '@/types/usage';
import type { RoleVO, TenantUserVO } from '@/types/user';

const now = new Date();

export function formatMockDate(date: Date): string {
  const year = date.getFullYear();
  const month = `${date.getMonth() + 1}`.padStart(2, '0');
  const day = `${date.getDate()}`.padStart(2, '0');
  const hour = `${date.getHours()}`.padStart(2, '0');
  const minute = `${date.getMinutes()}`.padStart(2, '0');
  const second = `${date.getSeconds()}`.padStart(2, '0');
  return `${year}-${month}-${day} ${hour}:${minute}:${second}`;
}

export function shiftDays(days: number): string {
  const date = new Date(now);
  date.setDate(date.getDate() + days);
  return formatMockDate(date);
}

export function paginate<T extends object>(
  list: T[],
  current = 1,
  size = 10,
): PageResult<T> {
  const start = (current - 1) * size;
  return {
    records: list.slice(start, start + size),
    total: list.length,
    current,
    size,
  };
}

export function clone<T>(value: T): T {
  return JSON.parse(JSON.stringify(value)) as T;
}

function createMenuTree(type: 'platform' | 'tenant') {
  if (type === 'platform') {
    return [
      { path: '/dashboard', title: '工作台' },
      {
        path: '/platform',
        title: '平台端',
        children: [
          { path: '/platform/tenants', title: '租户管理' },
          { path: '/platform/providers', title: '模型提供方管理' },
          { path: '/platform/pricing', title: '价格策略管理' },
          { path: '/platform/audits', title: '审计日志' },
        ],
      },
    ];
  }

  return [
    { path: '/dashboard', title: '工作台' },
    {
      path: '/tenant',
      title: '租户端',
      children: [
        { path: '/tenant/apps', title: '应用管理' },
        { path: '/tenant/apikeys', title: 'API Key 管理' },
        {
          path: '/tenant/usage',
          title: '用量中心',
          children: [
            { path: '/tenant/usage/logs', title: '调用日志' },
            { path: '/tenant/usage/summary', title: '用量分析' },
          ],
        },
        {
          path: '/tenant/billing',
          title: '账单中心',
          children: [
            { path: '/tenant/billing/bills', title: '月账单' },
            { path: '/tenant/billing/account', title: '账户明细' },
          ],
        },
        { path: '/tenant/files', title: '文件中心' },
        { path: '/tenant/tasks', title: '任务中心' },
        { path: '/tenant/users', title: '成员管理' },
        { path: '/tenant/audits', title: '操作审计' },
      ],
    },
  ];
}

const platformPermissions = [
  'platform:tenant:list',
  'platform:tenant:create',
  'platform:tenant:update',
  'platform:provider:list',
  'platform:provider:create',
  'platform:model:list',
  'platform:model:create',
  'platform:pricing:list',
  'platform:pricing:create',
  'platform:audit:list',
];

const tenantPermissions = [
  'tenant:dashboard:view',
  'tenant:app:list',
  'tenant:app:view',
  'tenant:app:create',
  'tenant:app:update',
  'tenant:apikey:list',
  'tenant:apikey:create',
  'tenant:apikey:update',
  'tenant:apikey:delete',
  'tenant:usage:view',
  'tenant:usage:log:list',
  'tenant:usage:log:view',
  'tenant:billing:view',
  'tenant:file:list',
  'tenant:file:upload',
  'tenant:task:list',
  'tenant:task:create',
  'tenant:task:view',
  'tenant:task:retry',
  'tenant:user:list',
  'tenant:user:create',
  'tenant:role:list',
  'tenant:audit:list',
];

export const profiles: Record<string, ProfileVO> = {
  platform_admin: {
    userInfo: {
      id: 1,
      username: 'platform_admin',
      nickname: '平台管理员',
      tenantId: 0,
      roles: ['PLATFORM_ADMIN'],
      permissions: platformPermissions,
    },
    menus: createMenuTree('platform'),
    permissions: platformPermissions,
    currentTenant: {
      tenantId: 0,
      tenantCode: 'platform',
      tenantName: '平台管理域',
    },
  },
  tenant_admin: {
    userInfo: {
      id: 2,
      username: 'tenant_admin',
      nickname: '租户管理员',
      tenantId: 1001,
      roles: ['TENANT_ADMIN'],
      permissions: tenantPermissions,
    },
    menus: createMenuTree('tenant'),
    permissions: tenantPermissions,
    currentTenant: {
      tenantId: 1001,
      tenantCode: 'demo-tenant',
      tenantName: '示例租户',
    },
  },
  tenant_dev: {
    userInfo: {
      id: 3,
      username: 'tenant_dev',
      nickname: '租户开发者',
      tenantId: 1001,
      roles: ['TENANT_DEVELOPER'],
      permissions: tenantPermissions.filter((item) => item !== 'tenant:user:create'),
    },
    menus: createMenuTree('tenant'),
    permissions: tenantPermissions.filter((item) => item !== 'tenant:user:create'),
    currentTenant: {
      tenantId: 1001,
      tenantCode: 'demo-tenant',
      tenantName: '示例租户',
    },
  },
  tenant_finance: {
    userInfo: {
      id: 4,
      username: 'tenant_finance',
      nickname: '租户财务',
      tenantId: 1001,
      roles: ['TENANT_FINANCE'],
      permissions: ['tenant:billing:view', 'tenant:audit:list'],
    },
    menus: createMenuTree('tenant'),
    permissions: ['tenant:billing:view', 'tenant:audit:list'],
    currentTenant: {
      tenantId: 1001,
      tenantCode: 'demo-tenant',
      tenantName: '示例租户',
    },
  },
};

export const mockState: {
  tenants: TenantVO[];
  providers: ProviderVO[];
  models: ModelVO[];
  pricing: PricingVO[];
  apps: AppDetailVO[];
  apiKeys: ApiKeyVO[];
  usageLogs: UsageDetailVO[];
  bills: MonthlyBillVO[];
  balance: BalanceVO;
  billingRecords: BillingRecordVO[];
  recharges: RechargeRecordVO[];
  files: FileVO[];
  tasks: TaskVO[];
  tenantUsers: TenantUserVO[];
  tenantRoles: RoleVO[];
  platformAudits: AuditVO[];
  tenantAudits: AuditVO[];
} = {
  tenants: [
    {
      id: 1001,
      tenantCode: 'demo-tenant',
      tenantName: '示例租户',
      contactName: '王明',
      contactPhone: '13800138000',
      contactEmail: 'owner@example.com',
      defaultDailyQuota: 800000,
      status: 1,
      createdAt: shiftDays(-120),
    },
    {
      id: 1002,
      tenantCode: 'northwind',
      tenantName: '北风科技',
      contactName: '李楠',
      contactPhone: '13900139000',
      contactEmail: 'ops@northwind.ai',
      defaultDailyQuota: 1200000,
      status: 1,
      createdAt: shiftDays(-90),
    },
  ],
  providers: [
    {
      id: 1,
      providerCode: 'openai-main',
      providerName: 'OpenAI 主通道',
      providerType: 'OPENAI',
      baseUrl: 'https://api.openai.com/v1',
      timeoutMs: 120000,
      enabled: true,
      healthStatus: 'HEALTHY',
      remark: '默认主通道',
      createdAt: shiftDays(-180),
    },
    {
      id: 2,
      providerCode: 'azure-east',
      providerName: 'Azure 东亚通道',
      providerType: 'AZURE_OPENAI',
      baseUrl: 'https://example-resource.openai.azure.com',
      timeoutMs: 150000,
      enabled: true,
      healthStatus: 'HEALTHY',
      remark: '容灾通道',
      createdAt: shiftDays(-150),
    },
  ],
  models: [
    {
      id: 11,
      providerId: 1,
      providerName: 'OpenAI 主通道',
      modelCode: 'gpt-4.1-mini',
      modelName: 'GPT-4.1 Mini',
      modelType: 'CHAT',
      contextWindow: 128000,
      maxOutputTokens: 16000,
      enabled: true,
      createdAt: shiftDays(-120),
    },
    {
      id: 12,
      providerId: 1,
      providerName: 'OpenAI 主通道',
      modelCode: 'text-embedding-3-large',
      modelName: 'Embedding Large',
      modelType: 'EMBEDDING',
      contextWindow: 8192,
      maxOutputTokens: 0,
      enabled: true,
      createdAt: shiftDays(-118),
    },
    {
      id: 13,
      providerId: 2,
      providerName: 'Azure 东亚通道',
      modelCode: 'gpt-4o-mini',
      modelName: 'GPT-4o Mini',
      modelType: 'CHAT',
      contextWindow: 128000,
      maxOutputTokens: 8192,
      enabled: true,
      createdAt: shiftDays(-110),
    },
  ],
  pricing: [
    {
      id: 101,
      providerId: 1,
      providerName: 'OpenAI 主通道',
      modelCode: 'gpt-4.1-mini',
      billingType: 'TOKEN',
      currency: 'CNY',
      inputPricePer1k: 0.32,
      outputPricePer1k: 0.64,
      requestPrice: 0,
      filePrice: 0,
      enabled: true,
      effectiveFrom: shiftDays(-90),
      effectiveTo: '',
      createdAt: shiftDays(-90),
    },
    {
      id: 102,
      providerId: 1,
      providerName: 'OpenAI 主通道',
      modelCode: 'text-embedding-3-large',
      billingType: 'TOKEN',
      currency: 'CNY',
      inputPricePer1k: 0.12,
      outputPricePer1k: 0,
      requestPrice: 0,
      filePrice: 0,
      enabled: true,
      effectiveFrom: shiftDays(-90),
      effectiveTo: '',
      createdAt: shiftDays(-90),
    },
  ],
  apps: [
    {
      id: 201,
      appCode: 'app_customer_service',
      appName: '客服机器人',
      appDesc: '面向企业客服的统一接入应用',
      rateLimitQps: 60,
      dailyQuota: 800000,
      callbackUrl: 'https://example.com/callback',
      ipWhitelist: ['10.0.0.1', '10.0.0.2'],
      status: 1,
      createdAt: shiftDays(-40),
      bindings: [
        {
          providerId: 1,
          modelCode: 'gpt-4.1-mini',
          priority: 100,
          enabled: true,
        },
      ],
    },
    {
      id: 202,
      appCode: 'app_knowledge_search',
      appName: '知识检索助手',
      appDesc: '文件上传与知识检索应用',
      rateLimitQps: 30,
      dailyQuota: 500000,
      callbackUrl: '',
      ipWhitelist: [],
      status: 1,
      createdAt: shiftDays(-25),
      bindings: [
        {
          providerId: 1,
          modelCode: 'text-embedding-3-large',
          priority: 100,
          enabled: true,
        },
      ],
    },
  ],
  apiKeys: [
    {
      id: 301,
      appId: 201,
      appName: '客服机器人',
      keyName: '生产环境密钥',
      keyPrefix: 'sk_live_4b3a',
      rateLimitQps: 20,
      dailyQuota: 100000,
      status: 1,
      expiredAt: shiftDays(180),
      lastUsedAt: shiftDays(-1),
      createdAt: shiftDays(-20),
    },
  ],
  usageLogs: Array.from({ length: 24 }, (_, index) => {
    const success = index % 5 !== 0;
    const promptTokens = 400 + index * 10;
    const completionTokens = 200 + index * 6;
    const totalTokens = promptTokens + completionTokens;
    return {
      id: 400 + index,
      requestId: `REQ-${202603260900 + index}`,
      traceId: `TRACE-${100000 + index}`,
      providerName: index % 2 === 0 ? 'OpenAI 主通道' : 'Azure 东亚通道',
      appId: index % 2 === 0 ? 201 : 202,
      appName: index % 2 === 0 ? '客服机器人' : '知识检索助手',
      modelCode: index % 2 === 0 ? 'gpt-4.1-mini' : 'gpt-4o-mini',
      requestStatus: success ? 'SUCCESS' : 'FAILED',
      promptTokens,
      completionTokens,
      totalTokens,
      latencyMs: 600 + index * 18,
      totalAmount: Number((totalTokens / 1000 * 0.52).toFixed(4)),
      errorCode: success ? '' : '50010',
      errorMessage: success ? '' : '上游模型响应超时',
      createdAt: shiftDays(-Math.floor(index / 4)),
    };
  }),
  bills: [
    {
      id: 501,
      billingMonth: '2026-03',
      requestCount: 18992,
      totalTokens: 1620300,
      totalAmount: 892.51,
      discountAmount: 120,
      payableAmount: 772.51,
      paidAmount: 772.51,
      status: 'PAID',
      createdAt: shiftDays(-3),
    },
    {
      id: 502,
      billingMonth: '2026-02',
      requestCount: 15450,
      totalTokens: 1210400,
      totalAmount: 640.33,
      discountAmount: 80,
      payableAmount: 560.33,
      paidAmount: 560.33,
      status: 'PAID',
      createdAt: shiftDays(-32),
    },
  ],
  balance: {
    availableAmount: 2816.72,
    frozenAmount: 200,
    warningThreshold: 500,
    status: 'NORMAL',
  },
  billingRecords: [
    {
      id: 601,
      recordNo: 'AC-202603-001',
      bizType: 'USAGE_DEDUCT',
      changeAmount: -182.33,
      beforeAmount: 2999.05,
      afterAmount: 2816.72,
      status: 'SUCCESS',
      createdAt: shiftDays(-1),
    },
    {
      id: 602,
      recordNo: 'AC-202603-002',
      bizType: 'RECHARGE',
      changeAmount: 1000,
      beforeAmount: 1999.05,
      afterAmount: 2999.05,
      status: 'SUCCESS',
      createdAt: shiftDays(-5),
    },
  ],
  recharges: [
    {
      id: 701,
      rechargeNo: 'RC-202603-001',
      amount: 1000,
      currency: 'CNY',
      channel: 'BANK_TRANSFER',
      status: 'SUCCESS',
      createdAt: shiftDays(-5),
    },
  ],
  files: [
    {
      id: 801,
      appId: 202,
      appName: '知识检索助手',
      fileName: '用户手册.pdf',
      fileType: 'pdf',
      fileSize: 285443,
      uploadStatus: 'SUCCESS',
      createdAt: shiftDays(-4),
    },
    {
      id: 802,
      appId: 202,
      appName: '知识检索助手',
      fileName: '接入规范.docx',
      fileType: 'docx',
      fileSize: 124551,
      uploadStatus: 'SUCCESS',
      createdAt: shiftDays(-2),
    },
  ],
  tasks: [
    {
      id: 901,
      appId: 202,
      appName: '知识检索助手',
      fileId: 801,
      fileName: '用户手册.pdf',
      taskType: 1,
      status: 'SUCCESS',
      retryCount: 0,
      errorMessage: '',
      startedAt: shiftDays(-4),
      finishedAt: shiftDays(-4),
      createdAt: shiftDays(-4),
    },
    {
      id: 902,
      appId: 202,
      appName: '知识检索助手',
      fileId: 802,
      fileName: '接入规范.docx',
      taskType: 1,
      status: 'FAILED',
      retryCount: 2,
      errorMessage: '文件页数解析失败',
      startedAt: shiftDays(-2),
      finishedAt: shiftDays(-2),
      createdAt: shiftDays(-2),
    },
  ],
  tenantUsers: [
    {
      id: 10001,
      username: 'tenant_admin',
      nickname: '租户管理员',
      phone: '13800001234',
      email: 'tenant_admin@example.com',
      status: 1,
      roles: ['TENANT_ADMIN'],
      roleIds: [1],
      createdAt: shiftDays(-120),
    },
    {
      id: 10002,
      username: 'tenant_finance',
      nickname: '租户财务',
      phone: '13800004567',
      email: 'tenant_finance@example.com',
      status: 1,
      roles: ['TENANT_FINANCE'],
      roleIds: [3],
      createdAt: shiftDays(-100),
    },
  ],
  tenantRoles: [
    { id: 1, roleCode: 'TENANT_ADMIN', roleName: '租户管理员' },
    { id: 2, roleCode: 'TENANT_DEVELOPER', roleName: '租户开发者' },
    { id: 3, roleCode: 'TENANT_FINANCE', roleName: '租户财务' },
    { id: 4, roleCode: 'TENANT_AUDITOR', roleName: '租户审计员' },
  ],
  platformAudits: [
    {
      id: 1101,
      moduleName: 'tenant',
      actionName: 'create',
      operatorName: 'platform_admin',
      targetType: 'TENANT',
      targetId: '1002',
      result: 'SUCCESS',
      errorMessage: '',
      createdAt: shiftDays(-15),
    },
    {
      id: 1102,
      moduleName: 'pricing',
      actionName: 'create',
      operatorName: 'platform_admin',
      targetType: 'PRICING',
      targetId: '101',
      result: 'SUCCESS',
      errorMessage: '',
      createdAt: shiftDays(-8),
    },
  ],
  tenantAudits: [
    {
      id: 1201,
      moduleName: 'app',
      actionName: 'update',
      operatorName: 'tenant_admin',
      targetType: 'APP',
      targetId: '201',
      result: 'SUCCESS',
      errorMessage: '',
      createdAt: shiftDays(-5),
    },
    {
      id: 1202,
      moduleName: 'apikey',
      actionName: 'create',
      operatorName: 'tenant_admin',
      targetType: 'API_KEY',
      targetId: '301',
      result: 'SUCCESS',
      errorMessage: '',
      createdAt: shiftDays(-2),
    },
  ],
};

export function createUsageTrend(): UsageTrendVO {
  const xAxis = Array.from({ length: 7 }, (_, index) => {
    const date = new Date(now);
    date.setDate(now.getDate() - (6 - index));
    return `${date.getMonth() + 1}/${date.getDate()}`;
  });

  return {
    xAxis,
    requestCountSeries: [1920, 2210, 2420, 2300, 2760, 2940, 3180],
    tokenSeries: [128000, 139000, 146200, 142300, 165100, 174200, 186500],
    amountSeries: [95, 103, 118, 112, 126, 136, 149],
    successRateSeries: [96.5, 97.2, 97.8, 97.1, 98.2, 98.6, 98.1],
  };
}

export function createDashboardSummary(): DashboardSummary {
  return {
    todayRequestCount: 3180,
    todaySuccessRate: 98.12,
    monthAmount: 892.51,
    availableBalance: mockState.balance.availableAmount,
    warningStatus: 'NORMAL',
    avgLatencyMs: 748,
  };
}
