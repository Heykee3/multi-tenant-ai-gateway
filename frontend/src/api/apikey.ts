import type { PageResult } from '@/types/common';
import type { ApiKeyCreateRequest, ApiKeyPageQuery, ApiKeySecretVO, ApiKeyVO } from '@/types/apikey';

import { request } from '@/utils/request';

export function fetchApiKeyList(params: ApiKeyPageQuery) {
  return request.get<PageResult<ApiKeyVO>>('/tenant/api-keys', { params });
}

export function createApiKey(data: ApiKeyCreateRequest) {
  return request.post<ApiKeySecretVO, ApiKeyCreateRequest>('/tenant/api-keys', data);
}

export function updateApiKeyStatus(id: number, status: number) {
  return request.patch<boolean, { status: number }>(`/tenant/api-keys/${id}/status`, {
    status,
  });
}

export function deleteApiKey(id: number) {
  return request.delete<boolean>(`/tenant/api-keys/${id}`);
}
