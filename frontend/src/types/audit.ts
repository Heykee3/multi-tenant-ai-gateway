import type { PageQuery } from './common';

export interface AuditPageQuery extends PageQuery {
  moduleName?: string;
  actionName?: string;
  operatorName?: string;
}

export interface AuditVO {
  id: number;
  moduleName: string;
  actionName: string;
  operatorName: string;
  targetType: string;
  targetId: string;
  result: string;
  errorMessage?: string;
  createdAt: string;
}
