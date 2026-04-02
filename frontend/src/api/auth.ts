import type { LoginRequest, LoginResponse, ProfileVO } from '@/types/auth';

import { request } from '@/utils/request';

export function login(data: LoginRequest) {
  return request.post<LoginResponse, LoginRequest>('/auth/login', data);
}

export function fetchProfile() {
  return request.get<ProfileVO>('/auth/profile');
}

export function logout() {
  return request.post<boolean>('/auth/logout');
}
