import type { PageQuery } from './common';

export interface TaskQuery extends PageQuery {
  appId?: number;
  status?: string;
}

export interface TaskVO {
  id: number;
  appId: number;
  appName: string;
  fileId: number;
  fileName: string;
  taskType: number;
  status: string;
  retryCount: number;
  errorMessage?: string;
  startedAt?: string;
  finishedAt?: string;
  createdAt: string;
}

export interface TaskCreateRequest {
  fileId: number;
  taskType: number;
}
