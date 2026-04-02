import type { PageResult } from '@/types/common';
import type {
  RoleVO,
  TenantUserCreateRequest,
  TenantUserQuery,
  TenantUserVO,
} from '@/types/user';

import { request } from '@/utils/request';

export function fetchTenantUserList(params: TenantUserQuery) {
  return request.get<PageResult<TenantUserVO>>('/tenant/users', { params });
}

export function createTenantUser(data: TenantUserCreateRequest) {
  return request.post<TenantUserVO, TenantUserCreateRequest>('/tenant/users', data);
}

export function fetchTenantRoleList() {
  return request.get<RoleVO[]>('/tenant/roles');
}
