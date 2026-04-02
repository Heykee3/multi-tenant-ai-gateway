import type { PageResult } from '@/types/common';
import type {
  DashboardSummary,
  UsageDetailVO,
  UsageLogQuery,
  UsageLogVO,
  UsageSummaryQuery,
  UsageTrendVO,
} from '@/types/usage';

import { request } from '@/utils/request';

export function fetchDashboardSummary() {
  return request.get<DashboardSummary>('/tenant/dashboard/summary');
}

export function fetchUsageSummary(params: UsageSummaryQuery) {
  return request.get<UsageTrendVO>('/tenant/usage/summary', { params });
}

export function fetchUsageLogs(params: UsageLogQuery) {
  return request.get<PageResult<UsageLogVO>>('/tenant/usage/logs', { params });
}

export function fetchUsageLogDetail(id: number) {
  return request.get<UsageDetailVO>(`/tenant/usage/logs/${id}`);
}
