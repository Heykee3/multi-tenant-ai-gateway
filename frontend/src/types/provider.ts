import type { PageQuery } from './common';

export interface ProviderPageQuery extends PageQuery {
  providerName?: string;
  enabled?: boolean;
}

export interface ProviderVO {
  id: number;
  providerCode: string;
  providerName: string;
  providerType: string;
  baseUrl: string;
  apiKey?: string;
  timeoutMs: number;
  enabled: boolean;
  healthStatus: string;
  remark?: string;
  createdAt: string;
}

export interface ProviderCreateRequest {
  providerCode: string;
  providerName: string;
  providerType: string;
  baseUrl: string;
  apiKey: string;
  timeoutMs: number;
  enabled: boolean;
  remark: string;
}

export interface ModelPageQuery extends PageQuery {
  providerId?: number;
  modelCode?: string;
  enabled?: boolean;
}

export interface ModelVO {
  id: number;
  providerId: number;
  providerName: string;
  modelCode: string;
  modelName: string;
  modelType: string;
  contextWindow: number;
  maxOutputTokens: number;
  enabled: boolean;
  createdAt: string;
}

export interface ModelCreateRequest {
  providerId: number;
  modelCode: string;
  modelName: string;
  modelType: string;
  contextWindow: number;
  maxOutputTokens: number;
  enabled: boolean;
}
