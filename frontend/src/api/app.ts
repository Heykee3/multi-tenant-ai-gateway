import type { PageResult } from '@/types/common';
import type {
  AppCreateRequest,
  AppDetailVO,
  AppPageQuery,
  AppUpdateRequest,
  AppVO,
} from '@/types/app';

import { request } from '@/utils/request';

export function fetchAppList(params: AppPageQuery) {
  return request.get<PageResult<AppVO>>('/tenant/apps', { params });
}

export function createApp(data: AppCreateRequest) {
  return request.post<AppDetailVO, AppCreateRequest>('/tenant/apps', data);
}

export function fetchAppDetail(id: number) {
  return request.get<AppDetailVO>(`/tenant/apps/${id}`);
}

export function updateApp(id: number, data: AppUpdateRequest) {
  return request.put<AppDetailVO, AppUpdateRequest>(`/tenant/apps/${id}`, data);
}

export function updateAppModels(id: number, bindings: AppDetailVO['bindings']) {
  return request.put<boolean, { bindings: AppDetailVO['bindings'] }>(
    `/tenant/apps/${id}/models`,
    { bindings },
  );
}
