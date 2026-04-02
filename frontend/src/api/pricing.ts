import type { PageResult } from '@/types/common';
import type { PricingCreateRequest, PricingPageQuery, PricingVO } from '@/types/pricing';

import { request } from '@/utils/request';

export function fetchPricingList(params: PricingPageQuery) {
  return request.get<PageResult<PricingVO>>('/platform/pricing', { params });
}

export function createPricing(data: PricingCreateRequest) {
  return request.post<PricingVO, PricingCreateRequest>('/platform/pricing', data);
}
