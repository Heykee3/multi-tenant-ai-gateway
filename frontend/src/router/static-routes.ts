import { h } from 'vue';
import type { RouteRecordRaw } from 'vue-router';
import { RouterView } from 'vue-router';

import BasicLayout from '@/layout/BasicLayout.vue';

const RouteView = {
  name: 'RouteView',
  render: () => h(RouterView),
};

export const staticRoutes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: {
      title: '登录',
      hidden: true,
    },
  },
  {
    path: '/',
    name: 'Root',
    component: BasicLayout,
    redirect: '/dashboard',
    meta: {
      hidden: true,
    },
    children: [],
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/NotFound.vue'),
    meta: {
      title: '页面不存在',
      hidden: true,
    },
  },
];

export const featureRoutes: RouteRecordRaw[] = [
  {
    path: 'dashboard',
    name: 'Dashboard',
    component: () => import('@/views/dashboard/index.vue'),
    meta: {
      title: '工作台',
    },
  },
  {
    path: 'platform',
    name: 'PlatformRoot',
    component: RouteView,
    redirect: '/platform/tenants',
    meta: {
      title: '平台端',
    },
    children: [
      {
        path: 'tenants',
        name: 'PlatformTenants',
        component: () => import('@/views/platform/tenants/index.vue'),
        meta: {
          title: '租户管理',
        },
      },
      {
        path: 'providers',
        name: 'PlatformProviders',
        component: () => import('@/views/platform/providers/index.vue'),
        meta: {
          title: '模型提供方管理',
        },
      },
      {
        path: 'pricing',
        name: 'PlatformPricing',
        component: () => import('@/views/platform/pricing/index.vue'),
        meta: {
          title: '价格策略管理',
        },
      },
      {
        path: 'audits',
        name: 'PlatformAudits',
        component: () => import('@/views/platform/audit/index.vue'),
        meta: {
          title: '审计日志',
        },
      },
    ],
  },
  {
    path: 'tenant',
    name: 'TenantRoot',
    component: RouteView,
    redirect: '/tenant/apps',
    meta: {
      title: '租户端',
    },
    children: [
      {
        path: 'apps',
        name: 'TenantApps',
        component: () => import('@/views/tenant/apps/index.vue'),
        meta: {
          title: '应用管理',
        },
      },
      {
        path: 'apikeys',
        name: 'TenantApiKeys',
        component: () => import('@/views/tenant/apikeys/index.vue'),
        meta: {
          title: 'API Key 管理',
        },
      },
      {
        path: 'usage',
        name: 'TenantUsageRoot',
        component: RouteView,
        redirect: '/tenant/usage/logs',
        meta: {
          title: '用量中心',
        },
        children: [
          {
            path: 'logs',
            name: 'TenantUsageLogs',
            component: () => import('@/views/tenant/usage/logs.vue'),
            meta: {
              title: '调用日志',
            },
          },
          {
            path: 'summary',
            name: 'TenantUsageSummary',
            component: () => import('@/views/tenant/usage/summary.vue'),
            meta: {
              title: '用量分析',
            },
          },
        ],
      },
      {
        path: 'billing',
        name: 'TenantBillingRoot',
        component: RouteView,
        redirect: '/tenant/billing/bills',
        meta: {
          title: '账单中心',
        },
        children: [
          {
            path: 'bills',
            name: 'TenantBillingBills',
            component: () => import('@/views/tenant/billing/index.vue'),
            meta: {
              title: '月账单',
            },
          },
          {
            path: 'account',
            name: 'TenantBillingAccount',
            component: () => import('@/views/tenant/billing/index.vue'),
            meta: {
              title: '账户明细',
            },
          },
        ],
      },
      {
        path: 'files',
        name: 'TenantFiles',
        component: () => import('@/views/tenant/files/index.vue'),
        meta: {
          title: '文件中心',
        },
      },
      {
        path: 'tasks',
        name: 'TenantTasks',
        component: () => import('@/views/tenant/tasks/index.vue'),
        meta: {
          title: '任务中心',
        },
      },
      {
        path: 'users',
        name: 'TenantUsers',
        component: () => import('@/views/tenant/users/index.vue'),
        meta: {
          title: '成员管理',
        },
      },
      {
        path: 'audits',
        name: 'TenantAudits',
        component: () => import('@/views/tenant/audits/index.vue'),
        meta: {
          title: '操作审计',
        },
      },
    ],
  },
];
