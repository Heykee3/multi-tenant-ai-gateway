import type { PageQuery } from './common';

export interface PricingPageQuery extends PageQuery {
  providerId?: number;
  modelCode?: string;
  enabled?: boolean;
}

export interface PricingVO {
  id: number;
  providerId: number;
  providerName: string;
  modelCode: string;
  billingType: string;
  currency: string;
  inputPricePer1k: number;
  outputPricePer1k: number;
  requestPrice: number;
  filePrice: number;
  enabled: boolean;
  effectiveFrom: string;
  effectiveTo?: string;
  createdAt: string;
}

export interface PricingCreateRequest {
  providerId: number;
  modelCode: string;
  billingType: string;
  currency: string;
  inputPricePer1k: number;
  outputPricePer1k: number;
  requestPrice: number;
  filePrice: number;
  effectiveFrom: string;
  effectiveTo?: string;
}
