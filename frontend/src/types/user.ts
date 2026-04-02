import type { PageQuery } from './common';

export interface TenantUserQuery extends PageQuery {
  keyword?: string;
  status?: number;
}

export interface TenantUserVO {
  id: number;
  username: string;
  nickname: string;
  phone: string;
  email: string;
  status: number;
  roles: string[];
  roleIds: number[];
  createdAt: string;
}

export interface TenantUserCreateRequest {
  username: string;
  password: string;
  nickname: string;
  phone: string;
  email: string;
  roleIds: number[];
}

export interface RoleVO {
  id: number;
  roleCode: string;
  roleName: string;
}
