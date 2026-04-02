import type { PageResult } from '@/types/common';
import type {
  ModelCreateRequest,
  ModelPageQuery,
  ModelVO,
  ProviderCreateRequest,
  ProviderPageQuery,
  ProviderVO,
} from '@/types/provider';

import { request } from '@/utils/request';

export function fetchProviderList(params: ProviderPageQuery) {
  return request.get<PageResult<ProviderVO>>('/platform/providers', { params });
}

export function createProvider(data: ProviderCreateRequest) {
  return request.post<ProviderVO, ProviderCreateRequest>('/platform/providers', data);
}

export function fetchModelList(params: ModelPageQuery) {
  return request.get<PageResult<ModelVO>>('/platform/models', { params });
}

export function createModel(data: ModelCreateRequest) {
  return request.post<ModelVO, ModelCreateRequest>('/platform/models', data);
}
