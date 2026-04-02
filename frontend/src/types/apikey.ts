import type { PageQuery } from './common';

export interface ApiKeyPageQuery extends PageQuery {
  appId?: number;
  status?: number;
}

export interface ApiKeyVO {
  id: number;
  appId: number;
  appName: string;
  keyName: string;
  keyPrefix: string;
  rateLimitQps: number;
  dailyQuota: number;
  status: number;
  expiredAt?: string;
  lastUsedAt?: string;
  createdAt: string;
}

export interface ApiKeyCreateRequest {
  appId: number;
  keyName: string;
  rateLimitQps: number;
  dailyQuota: number;
  expiredAt?: string;
}

export interface ApiKeySecretVO {
  id: number;
  keyPrefix: string;
  secret: string;
  expiredAt?: string;
}
