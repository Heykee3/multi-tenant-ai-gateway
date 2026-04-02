import type { CurrentTenant, CurrentUser, MenuItem } from '@/types/auth';

const ACCESS_TOKEN_KEY = 'ai-gateway-saas:access-token';
const REFRESH_TOKEN_KEY = 'ai-gateway-saas:refresh-token';
const EXPIRES_AT_KEY = 'ai-gateway-saas:expires-at';
const USER_INFO_KEY = 'ai-gateway-saas:user-info';
const PERMISSIONS_KEY = 'ai-gateway-saas:permissions';
const MENUS_KEY = 'ai-gateway-saas:menus';
const CURRENT_TENANT_KEY = 'ai-gateway-saas:current-tenant';
const CURRENT_APP_KEY = 'ai-gateway-saas:current-app';

function readJson<T>(key: string, fallback: T): T {
  try {
    const rawValue = localStorage.getItem(key);
    return rawValue ? (JSON.parse(rawValue) as T) : fallback;
  } catch {
    return fallback;
  }
}

export function getAccessToken(): string {
  return localStorage.getItem(ACCESS_TOKEN_KEY) ?? '';
}

export function setAccessToken(token: string): void {
  localStorage.setItem(ACCESS_TOKEN_KEY, token);
}

export function getRefreshToken(): string {
  return localStorage.getItem(REFRESH_TOKEN_KEY) ?? '';
}

export function setRefreshToken(token: string): void {
  localStorage.setItem(REFRESH_TOKEN_KEY, token);
}

export function getExpiresAt(): number {
  return Number(localStorage.getItem(EXPIRES_AT_KEY) ?? 0);
}

export function setExpiresAt(expiresAt: number): void {
  localStorage.setItem(EXPIRES_AT_KEY, String(expiresAt));
}

export function clearTokenStorage(): void {
  localStorage.removeItem(ACCESS_TOKEN_KEY);
  localStorage.removeItem(REFRESH_TOKEN_KEY);
  localStorage.removeItem(EXPIRES_AT_KEY);
}

export function getStoredUserInfo(): CurrentUser | null {
  return readJson<CurrentUser | null>(USER_INFO_KEY, null);
}

export function setStoredUserInfo(userInfo: CurrentUser | null): void {
  if (!userInfo) {
    localStorage.removeItem(USER_INFO_KEY);
    return;
  }
  localStorage.setItem(USER_INFO_KEY, JSON.stringify(userInfo));
}

export function getStoredPermissions(): string[] {
  return readJson<string[]>(PERMISSIONS_KEY, []);
}

export function setStoredPermissions(permissions: string[]): void {
  localStorage.setItem(PERMISSIONS_KEY, JSON.stringify(permissions));
}

export function getStoredMenus(): MenuItem[] {
  return readJson<MenuItem[]>(MENUS_KEY, []);
}

export function setStoredMenus(menus: MenuItem[]): void {
  localStorage.setItem(MENUS_KEY, JSON.stringify(menus));
}

export function getStoredCurrentTenant(): CurrentTenant | null {
  return readJson<CurrentTenant | null>(CURRENT_TENANT_KEY, null);
}

export function setStoredCurrentTenant(tenant: CurrentTenant | null): void {
  if (!tenant) {
    localStorage.removeItem(CURRENT_TENANT_KEY);
    return;
  }
  localStorage.setItem(CURRENT_TENANT_KEY, JSON.stringify(tenant));
}

export function getStoredCurrentAppId(): number | null {
  const rawValue = localStorage.getItem(CURRENT_APP_KEY);
  return rawValue ? Number(rawValue) : null;
}

export function setStoredCurrentAppId(appId: number | null): void {
  if (!appId) {
    localStorage.removeItem(CURRENT_APP_KEY);
    return;
  }
  localStorage.setItem(CURRENT_APP_KEY, String(appId));
}

export function clearProfileStorage(): void {
  localStorage.removeItem(USER_INFO_KEY);
  localStorage.removeItem(PERMISSIONS_KEY);
  localStorage.removeItem(MENUS_KEY);
  localStorage.removeItem(CURRENT_TENANT_KEY);
  localStorage.removeItem(CURRENT_APP_KEY);
}
