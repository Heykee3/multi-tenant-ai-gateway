import type { PageResult } from '@/types/common';
import type { AuditPageQuery, AuditVO } from '@/types/audit';

import { request } from '@/utils/request';

export function fetchPlatformAuditList(params: AuditPageQuery) {
  return request.get<PageResult<AuditVO>>('/platform/audits', { params });
}

export function fetchTenantAuditList(params: AuditPageQuery) {
  return request.get<PageResult<AuditVO>>('/tenant/audits', { params });
}
