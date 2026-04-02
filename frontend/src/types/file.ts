import type { PageQuery } from './common';

export interface FileQuery extends PageQuery {
  appId?: number;
  uploadStatus?: string;
}

export interface FileVO {
  id: number;
  appId: number;
  appName: string;
  fileName: string;
  fileType: string;
  fileSize: number;
  uploadStatus: string;
  createdAt: string;
}

export interface FileUploadVO {
  fileId: number;
  fileName: string;
  uploadStatus: string;
}
