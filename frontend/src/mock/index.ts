import type { AxiosRequestConfig } from 'axios';

import type { AppCreateRequest, AppDetailVO, AppUpdateRequest, AppVO } from '@/types/app';
import type { ApiKeyCreateRequest, ApiKeySecretVO, ApiKeyVO } from '@/types/apikey';
import type { AuditVO } from '@/types/audit';
import type { FileUploadVO, FileVO } from '@/types/file';
import type { PricingCreateRequest, PricingVO } from '@/types/pricing';
import type { ModelCreateRequest, ModelVO, ProviderCreateRequest, ProviderVO } from '@/types/provider';
import type { TaskCreateRequest, TaskVO } from '@/types/task';
import type { TenantCreateRequest, TenantVO } from '@/types/tenant';
import type { UsageLogVO } from '@/types/usage';
import type { TenantUserCreateRequest, TenantUserVO } from '@/types/user';

import {
  clone,
  createDashboardSummary,
  createUsageTrend,
  formatMockDate,
  mockState,
  paginate,
  profiles,
} from './database';

type MockMethod = 'get' | 'post' | 'put' | 'patch' | 'delete';

interface MockHandler {
  method: MockMethod;
  pattern: RegExp;
  handle: (config: AxiosRequestConfig, match: RegExpMatchArray) => unknown;
}

function parseBody<T>(payload: unknown): T {
  if (!payload) {
    return {} as T;
  }
  if (typeof payload === 'string') {
    return JSON.parse(payload) as T;
  }
  return payload as T;
}

function getTokenUser(config: AxiosRequestConfig): string {
  const headers = (config.headers ?? {}) as Record<string, string>;
  const authorization = headers.Authorization || headers.authorization || '';
  const token = authorization.replace('Bearer ', '');
  if (!token.startsWith('mock-token-')) {
    return 'tenant_admin';
  }
  return token.replace('mock-token-', '') || 'tenant_admin';
}

function filterAudits(list: AuditVO[], config: AxiosRequestConfig) {
  const params = (config.params ?? {}) as Record<string, string>;
  return list.filter((item) => {
    const byModule = !params.moduleName || item.moduleName.includes(params.moduleName);
    const byAction = !params.actionName || item.actionName.includes(params.actionName);
    const byOperator = !params.operatorName || item.operatorName.includes(params.operatorName);
    return byModule && byAction && byOperator;
  });
}

function toBooleanFlag(value: unknown) {
  return value === true || value === 'true' || value === '1' || value === 1;
}

const handlers: MockHandler[] = [
  {
    method: 'post',
    pattern: /^\/auth\/login$/,
    handle: (config) => {
      const body = parseBody<{ username: string }>(config.data);
      const profile = profiles[body.username] ?? profiles.tenant_admin;
      return {
        accessToken: `mock-token-${profile.userInfo.username}`,
        refreshToken: `mock-refresh-${profile.userInfo.username}`,
        expiresIn: 7200,
        userInfo: profile.userInfo,
      };
    },
  },
  {
    method: 'get',
    pattern: /^\/auth\/profile$/,
    handle: (config) => clone(profiles[getTokenUser(config)] ?? profiles.tenant_admin),
  },
  {
    method: 'post',
    pattern: /^\/auth\/logout$/,
    handle: () => true,
  },
  {
    method: 'get',
    pattern: /^\/platform\/tenants$/,
    handle: (config) => {
      const params = (config.params ?? {}) as Record<string, string>;
      const filtered = mockState.tenants.filter((item) => {
        const byName = !params.tenantName || item.tenantName.includes(params.tenantName);
        const byStatus =
          params.status === undefined || params.status === ''
            ? true
            : item.status === Number(params.status);
        return byName && byStatus;
      });
      return paginate(filtered, Number(params.current ?? 1), Number(params.size ?? 10));
    },
  },
  {
    method: 'post',
    pattern: /^\/platform\/tenants$/,
    handle: (config) => {
      const body = parseBody<TenantCreateRequest>(config.data);
      const created: TenantVO = {
        id: Date.now(),
        status: 1,
        createdAt: formatMockDate(new Date()),
        ...body,
      };
      mockState.tenants = [created, ...mockState.tenants];
      return created;
    },
  },
  {
    method: 'patch',
    pattern: /^\/platform\/tenants\/(\d+)\/status$/,
    handle: (config, match) => {
      const id = Number(match[1]);
      const body = parseBody<{ status: number }>(config.data);
      mockState.tenants = mockState.tenants.map((item) =>
        item.id === id
          ? {
              ...item,
              status: body.status,
            }
          : item,
      );
      return true;
    },
  },
  {
    method: 'get',
    pattern: /^\/platform\/providers$/,
    handle: (config) => {
      const params = (config.params ?? {}) as Record<string, string>;
      const filtered = mockState.providers.filter((item) => {
        const byName = !params.providerName || item.providerName.includes(params.providerName);
        const byEnabled =
          params.enabled === undefined || params.enabled === ''
            ? true
            : item.enabled === toBooleanFlag(params.enabled);
        return byName && byEnabled;
      });
      return paginate(filtered, Number(params.current ?? 1), Number(params.size ?? 10));
    },
  },
  {
    method: 'post',
    pattern: /^\/platform\/providers$/,
    handle: (config) => {
      const body = parseBody<ProviderCreateRequest>(config.data);
      const created: ProviderVO = {
        id: Date.now(),
        healthStatus: 'UNKNOWN',
        createdAt: formatMockDate(new Date()),
        ...body,
      };
      mockState.providers = [created, ...mockState.providers];
      return created;
    },
  },
  {
    method: 'get',
    pattern: /^\/platform\/models$/,
    handle: (config) => {
      const params = (config.params ?? {}) as Record<string, string>;
      const filtered = mockState.models.filter((item) => {
        const byProvider = !params.providerId || item.providerId === Number(params.providerId);
        const byModel = !params.modelCode || item.modelCode.includes(params.modelCode);
        const byEnabled =
          params.enabled === undefined || params.enabled === ''
            ? true
            : item.enabled === toBooleanFlag(params.enabled);
        return byProvider && byModel && byEnabled;
      });
      return paginate(filtered, Number(params.current ?? 1), Number(params.size ?? 10));
    },
  },
  {
    method: 'post',
    pattern: /^\/platform\/models$/,
    handle: (config) => {
      const body = parseBody<ModelCreateRequest>(config.data);
      const provider = mockState.providers.find((item) => item.id === body.providerId);
      const created: ModelVO = {
        id: Date.now(),
        providerName: provider?.providerName ?? '-',
        createdAt: formatMockDate(new Date()),
        ...body,
      };
      mockState.models = [created, ...mockState.models];
      return created;
    },
  },
  {
    method: 'get',
    pattern: /^\/platform\/pricing$/,
    handle: (config) => {
      const params = (config.params ?? {}) as Record<string, string>;
      const filtered = mockState.pricing.filter((item) => {
        const byProvider = !params.providerId || item.providerId === Number(params.providerId);
        const byModel = !params.modelCode || item.modelCode.includes(params.modelCode);
        const byEnabled =
          params.enabled === undefined || params.enabled === ''
            ? true
            : item.enabled === toBooleanFlag(params.enabled);
        return byProvider && byModel && byEnabled;
      });
      return paginate(filtered, Number(params.current ?? 1), Number(params.size ?? 10));
    },
  },
  {
    method: 'post',
    pattern: /^\/platform\/pricing$/,
    handle: (config) => {
      const body = parseBody<PricingCreateRequest>(config.data);
      const provider = mockState.providers.find((item) => item.id === body.providerId);
      const created: PricingVO = {
        id: Date.now(),
        providerName: provider?.providerName ?? '-',
        enabled: true,
        createdAt: formatMockDate(new Date()),
        ...body,
      };
      mockState.pricing = [created, ...mockState.pricing];
      return created;
    },
  },
  {
    method: 'get',
    pattern: /^\/platform\/audits$/,
    handle: (config) => paginate(filterAudits(mockState.platformAudits, config), 1, 10),
  },
  {
    method: 'get',
    pattern: /^\/tenant\/dashboard\/summary$/,
    handle: () => createDashboardSummary(),
  },
  {
    method: 'get',
    pattern: /^\/tenant\/apps$/,
    handle: (config) => {
      const params = (config.params ?? {}) as Record<string, string>;
      const filtered = mockState.apps.filter((item) => {
        const byName = !params.appName || item.appName.includes(params.appName);
        const byStatus =
          params.status === undefined || params.status === ''
            ? true
            : item.status === Number(params.status);
        return byName && byStatus;
      });
      return paginate<AppVO>(
        filtered.map((item) => ({
          id: item.id,
          appCode: item.appCode,
          appName: item.appName,
          appDesc: item.appDesc,
          rateLimitQps: item.rateLimitQps,
          dailyQuota: item.dailyQuota,
          status: item.status,
          createdAt: item.createdAt,
        })),
        Number(params.current ?? 1),
        Number(params.size ?? 10),
      );
    },
  },
  {
    method: 'post',
    pattern: /^\/tenant\/apps$/,
    handle: (config) => {
      const body = parseBody<AppCreateRequest>(config.data);
      const created: AppDetailVO = {
        id: Date.now(),
        appCode: `app_${Date.now()}`,
        status: 1,
        createdAt: formatMockDate(new Date()),
        bindings: [],
        ...body,
      };
      mockState.apps = [created, ...mockState.apps];
      return created;
    },
  },
  {
    method: 'get',
    pattern: /^\/tenant\/apps\/(\d+)$/,
    handle: (_, match) => clone(mockState.apps.find((item) => item.id === Number(match[1]))),
  },
  {
    method: 'put',
    pattern: /^\/tenant\/apps\/(\d+)$/,
    handle: (config, match) => {
      const id = Number(match[1]);
      const body = parseBody<AppUpdateRequest>(config.data);
      mockState.apps = mockState.apps.map((item) =>
        item.id === id
          ? {
              ...item,
              ...body,
            }
          : item,
      );
      return clone(mockState.apps.find((item) => item.id === id));
    },
  },
  {
    method: 'put',
    pattern: /^\/tenant\/apps\/(\d+)\/models$/,
    handle: (config, match) => {
      const id = Number(match[1]);
      const body = parseBody<{ bindings: AppDetailVO['bindings'] }>(config.data);
      mockState.apps = mockState.apps.map((item) =>
        item.id === id
          ? {
              ...item,
              bindings: body.bindings,
            }
          : item,
      );
      return true;
    },
  },
  {
    method: 'get',
    pattern: /^\/tenant\/api-keys$/,
    handle: (config) => {
      const params = (config.params ?? {}) as Record<string, string>;
      const filtered = mockState.apiKeys.filter((item) => {
        const byApp = !params.appId || item.appId === Number(params.appId);
        const byStatus =
          params.status === undefined || params.status === ''
            ? true
            : item.status === Number(params.status);
        return byApp && byStatus;
      });
      return paginate(filtered, Number(params.current ?? 1), Number(params.size ?? 10));
    },
  },
  {
    method: 'post',
    pattern: /^\/tenant\/api-keys$/,
    handle: (config) => {
      const body = parseBody<ApiKeyCreateRequest>(config.data);
      const app = mockState.apps.find((item) => item.id === body.appId);
      const created: ApiKeyVO = {
        id: Date.now(),
        appId: body.appId,
        appName: app?.appName ?? '-',
        keyName: body.keyName,
        keyPrefix: `sk_${Math.random().toString(36).slice(2, 10)}`,
        rateLimitQps: body.rateLimitQps,
        dailyQuota: body.dailyQuota,
        status: 1,
        expiredAt: body.expiredAt,
        lastUsedAt: '',
        createdAt: formatMockDate(new Date()),
      };
      mockState.apiKeys = [created, ...mockState.apiKeys];
      const secret: ApiKeySecretVO = {
        id: created.id,
        keyPrefix: created.keyPrefix,
        expiredAt: created.expiredAt,
        secret: `${created.keyPrefix}_${Math.random().toString(36).slice(2)}${Math.random()
          .toString(36)
          .slice(2)}`,
      };
      return secret;
    },
  },
  {
    method: 'patch',
    pattern: /^\/tenant\/api-keys\/(\d+)\/status$/,
    handle: (config, match) => {
      const id = Number(match[1]);
      const body = parseBody<{ status: number }>(config.data);
      mockState.apiKeys = mockState.apiKeys.map((item) =>
        item.id === id
          ? {
              ...item,
              status: body.status,
            }
          : item,
      );
      return true;
    },
  },
  {
    method: 'delete',
    pattern: /^\/tenant\/api-keys\/(\d+)$/,
    handle: (_, match) => {
      const id = Number(match[1]);
      mockState.apiKeys = mockState.apiKeys.filter((item) => item.id !== id);
      return true;
    },
  },
  {
    method: 'get',
    pattern: /^\/tenant\/usage\/summary$/,
    handle: () => createUsageTrend(),
  },
  {
    method: 'get',
    pattern: /^\/tenant\/usage\/logs$/,
    handle: (config) => {
      const params = (config.params ?? {}) as Record<string, string>;
      const filtered = mockState.usageLogs.filter((item) => {
        const byApp = !params.appId || item.appId === Number(params.appId);
        const byModel = !params.modelCode || item.modelCode.includes(params.modelCode);
        const byStatus = !params.requestStatus || item.requestStatus === params.requestStatus;
        return byApp && byModel && byStatus;
      });
      return paginate<UsageLogVO>(filtered, Number(params.current ?? 1), Number(params.size ?? 10));
    },
  },
  {
    method: 'get',
    pattern: /^\/tenant\/usage\/logs\/(\d+)$/,
    handle: (_, match) =>
      clone(mockState.usageLogs.find((item) => item.id === Number(match[1]))),
  },
  {
    method: 'get',
    pattern: /^\/tenant\/bills$/,
    handle: (config) => {
      const params = (config.params ?? {}) as Record<string, string>;
      const filtered = mockState.bills.filter((item) => {
        const byMonth = !params.billingMonth || item.billingMonth.includes(params.billingMonth);
        const byStatus = !params.status || item.status === params.status;
        return byMonth && byStatus;
      });
      return paginate(filtered, Number(params.current ?? 1), Number(params.size ?? 10));
    },
  },
  {
    method: 'get',
    pattern: /^\/tenant\/bills\/(\d+)$/,
    handle: (_, match) => clone(mockState.bills.find((item) => item.id === Number(match[1]))),
  },
  {
    method: 'get',
    pattern: /^\/tenant\/account\/balance$/,
    handle: () => clone(mockState.balance),
  },
  {
    method: 'get',
    pattern: /^\/tenant\/account\/records$/,
    handle: () => clone(mockState.billingRecords),
  },
  {
    method: 'get',
    pattern: /^\/tenant\/recharges$/,
    handle: () => clone(mockState.recharges),
  },
  {
    method: 'post',
    pattern: /^\/tenant\/files\/upload$/,
    handle: (config) => {
      const formData = config.data as FormData;
      const appId = Number(formData.get('appId'));
      const file = formData.get('file') as File | null;
      const app = mockState.apps.find((item) => item.id === appId);
      const created: FileVO = {
        id: Date.now(),
        appId,
        appName: app?.appName ?? '-',
        fileName: file?.name ?? 'unnamed.txt',
        fileType: file?.name.split('.').pop() ?? 'txt',
        fileSize: file?.size ?? 0,
        uploadStatus: 'SUCCESS',
        createdAt: formatMockDate(new Date()),
      };
      mockState.files = [created, ...mockState.files];
      const response: FileUploadVO = {
        fileId: created.id,
        fileName: created.fileName,
        uploadStatus: created.uploadStatus,
      };
      return response;
    },
  },
  {
    method: 'get',
    pattern: /^\/tenant\/files$/,
    handle: (config) => {
      const params = (config.params ?? {}) as Record<string, string>;
      const filtered = mockState.files.filter((item) => {
        const byApp = !params.appId || item.appId === Number(params.appId);
        const byStatus = !params.uploadStatus || item.uploadStatus === params.uploadStatus;
        return byApp && byStatus;
      });
      return paginate(filtered, Number(params.current ?? 1), Number(params.size ?? 10));
    },
  },
  {
    method: 'post',
    pattern: /^\/tenant\/tasks$/,
    handle: (config) => {
      const body = parseBody<TaskCreateRequest>(config.data);
      const file = mockState.files.find((item) => item.id === body.fileId);
      const created: TaskVO = {
        id: Date.now(),
        appId: file?.appId ?? 0,
        appName: file?.appName ?? '-',
        fileId: body.fileId,
        fileName: file?.fileName ?? '-',
        taskType: body.taskType,
        status: 'PENDING',
        retryCount: 0,
        errorMessage: '',
        startedAt: '',
        finishedAt: '',
        createdAt: formatMockDate(new Date()),
      };
      mockState.tasks = [created, ...mockState.tasks];
      return created;
    },
  },
  {
    method: 'get',
    pattern: /^\/tenant\/tasks$/,
    handle: (config) => {
      const params = (config.params ?? {}) as Record<string, string>;
      const filtered = mockState.tasks.filter((item) => {
        const byApp = !params.appId || item.appId === Number(params.appId);
        const byStatus = !params.status || item.status === params.status;
        return byApp && byStatus;
      });
      return paginate(filtered, Number(params.current ?? 1), Number(params.size ?? 10));
    },
  },
  {
    method: 'get',
    pattern: /^\/tenant\/tasks\/(\d+)$/,
    handle: (_, match) => clone(mockState.tasks.find((item) => item.id === Number(match[1]))),
  },
  {
    method: 'post',
    pattern: /^\/tenant\/tasks\/(\d+)\/retry$/,
    handle: (_, match) => {
      const id = Number(match[1]);
      mockState.tasks = mockState.tasks.map((item) =>
        item.id === id
          ? {
              ...item,
              status: 'PENDING',
              retryCount: item.retryCount + 1,
              errorMessage: '',
            }
          : item,
      );
      return true;
    },
  },
  {
    method: 'get',
    pattern: /^\/tenant\/users$/,
    handle: (config) => {
      const params = (config.params ?? {}) as Record<string, string>;
      const filtered = mockState.tenantUsers.filter((item) => {
        const keyword = params.keyword ?? '';
        const byKeyword =
          !keyword ||
          item.username.includes(keyword) ||
          item.nickname.includes(keyword) ||
          item.email.includes(keyword);
        const byStatus =
          params.status === undefined || params.status === ''
            ? true
            : item.status === Number(params.status);
        return byKeyword && byStatus;
      });
      return paginate(filtered, Number(params.current ?? 1), Number(params.size ?? 10));
    },
  },
  {
    method: 'post',
    pattern: /^\/tenant\/users$/,
    handle: (config) => {
      const body = parseBody<TenantUserCreateRequest>(config.data);
      const roles = mockState.tenantRoles
        .filter((item) => body.roleIds.includes(item.id))
        .map((item) => item.roleCode);
      const created: TenantUserVO = {
        id: Date.now(),
        username: body.username,
        nickname: body.nickname,
        phone: body.phone,
        email: body.email,
        status: 1,
        roles,
        roleIds: body.roleIds,
        createdAt: formatMockDate(new Date()),
      };
      mockState.tenantUsers = [created, ...mockState.tenantUsers];
      return created;
    },
  },
  {
    method: 'get',
    pattern: /^\/tenant\/roles$/,
    handle: () => clone(mockState.tenantRoles),
  },
  {
    method: 'get',
    pattern: /^\/tenant\/audits$/,
    handle: (config) => paginate(filterAudits(mockState.tenantAudits, config), 1, 10),
  },
];

export async function handleMockRequest<T>(config: AxiosRequestConfig): Promise<T> {
  const url = config.url ?? '';
  const method = (config.method ?? 'get').toLowerCase() as MockMethod;
  const handler = handlers.find((item) => item.method === method && item.pattern.test(url));

  if (!handler) {
    throw new Error(`Mock handler not found: ${method.toUpperCase()} ${url}`);
  }

  const match = url.match(handler.pattern);
  if (!match) {
    throw new Error(`Mock route match failed: ${method.toUpperCase()} ${url}`);
  }
  const result = handler.handle(config, match);
  await new Promise((resolve) => window.setTimeout(resolve, 180));
  return clone(result as T);
}
