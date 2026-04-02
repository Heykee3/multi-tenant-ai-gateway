import type { PageQuery } from './common';

export interface BillPageQuery extends PageQuery {
  billingMonth?: string;
  status?: string;
}

export interface MonthlyBillVO {
  id: number;
  billingMonth: string;
  requestCount: number;
  totalTokens: number;
  totalAmount: number;
  discountAmount: number;
  payableAmount: number;
  paidAmount: number;
  status: string;
  createdAt: string;
}

export interface BalanceVO {
  availableAmount: number;
  frozenAmount: number;
  warningThreshold: number;
  status: string;
}

export interface BillingRecordVO {
  id: number;
  recordNo: string;
  bizType: string;
  changeAmount: number;
  beforeAmount: number;
  afterAmount: number;
  status: string;
  createdAt: string;
}

export interface RechargeRecordVO {
  id: number;
  rechargeNo: string;
  amount: number;
  currency: string;
  channel: string;
  status: string;
  createdAt: string;
}
