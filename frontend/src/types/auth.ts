export interface LoginRequest {
  username: string;
  password: string;
  tenantCode: string;
}

export interface CurrentUser {
  id: number;
  username: string;
  nickname: string;
  tenantId: number;
  roles: string[];
  permissions: string[];
}

export interface LoginResponse {
  accessToken: string;
  refreshToken: string;
  expiresIn: number;
  userInfo: CurrentUser;
}

export interface CurrentTenant {
  tenantId: number;
  tenantCode: string;
  tenantName: string;
}

export interface MenuItem {
  id?: number | string;
  parentId?: number | string;
  name?: string;
  title?: string;
  path: string;
  icon?: string;
  component?: string;
  redirect?: string;
  permission?: string | string[];
  children?: MenuItem[];
}

export interface ProfileVO {
  userInfo: CurrentUser;
  menus: MenuItem[];
  permissions: string[];
  currentTenant: CurrentTenant | null;
}
