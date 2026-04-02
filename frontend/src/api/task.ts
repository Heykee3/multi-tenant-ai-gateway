import type { PageResult } from '@/types/common';
import type { TaskCreateRequest, TaskQuery, TaskVO } from '@/types/task';

import { request } from '@/utils/request';

export function createTask(data: TaskCreateRequest) {
  return request.post<TaskVO, TaskCreateRequest>('/tenant/tasks', data);
}

export function fetchTaskList(params: TaskQuery) {
  return request.get<PageResult<TaskVO>>('/tenant/tasks', { params });
}

export function fetchTaskDetail(id: number) {
  return request.get<TaskVO>(`/tenant/tasks/${id}`);
}

export function retryTask(id: number) {
  return request.post<boolean>(`/tenant/tasks/${id}/retry`);
}
