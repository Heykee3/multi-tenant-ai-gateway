import type { PageResult } from '@/types/common';
import type { TenantCreateRequest, TenantPageQuery, TenantVO } from '@/types/tenant';

import { request } from '@/utils/request';

export function fetchTenantList(params: TenantPageQuery) {
  return request.get<PageResult<TenantVO>>('/platform/tenants', { params });
}

export function createTenant(data: TenantCreateRequest) {
  return request.post<TenantVO, TenantCreateRequest>('/platform/tenants', data);
}

export function updateTenantStatus(id: number, status: number) {
  return request.patch<boolean, { status: number }>(`/platform/tenants/${id}/status`, {
    status,
  });
}
