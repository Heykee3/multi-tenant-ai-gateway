import type { PageQuery } from './common';

export interface AppPageQuery extends PageQuery {
  appName?: string;
  status?: number;
}

export interface AppVO {
  id: number;
  appCode: string;
  appName: string;
  appDesc: string;
  rateLimitQps: number;
  dailyQuota: number;
  status: number;
  createdAt: string;
}

export interface AppModelBindingItem {
  providerId: number;
  modelCode: string;
  priority: number;
  enabled: boolean;
}

export interface AppDetailVO extends AppVO {
  callbackUrl?: string;
  ipWhitelist: string[];
  bindings: AppModelBindingItem[];
}

export interface AppCreateRequest {
  appName: string;
  appDesc: string;
  rateLimitQps: number;
  dailyQuota: number;
  callbackUrl?: string;
  ipWhitelist: string[];
}

export interface AppUpdateRequest extends AppCreateRequest {
  status: number;
}
