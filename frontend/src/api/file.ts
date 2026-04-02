import type { PageResult } from '@/types/common';
import type { FileQuery, FileUploadVO, FileVO } from '@/types/file';

import { request } from '@/utils/request';

export function uploadTenantFile(formData: FormData) {
  return request.upload<FileUploadVO>('/tenant/files/upload', formData);
}

export function fetchFileList(params: FileQuery) {
  return request.get<PageResult<FileVO>>('/tenant/files', { params });
}
