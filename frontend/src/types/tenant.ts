import type { PageQuery } from './common';

export interface TenantPageQuery extends PageQuery {
  tenantName?: string;
  status?: number;
}

export interface TenantVO {
  id: number;
  tenantCode: string;
  tenantName: string;
  contactName: string;
  contactPhone: string;
  contactEmail: string;
  defaultDailyQuota: number;
  status: number;
  createdAt: string;
}

export interface TenantCreateRequest {
  tenantCode: string;
  tenantName: string;
  contactName: string;
  contactPhone: string;
  contactEmail: string;
  defaultDailyQuota: number;
  remark: string;
}
