import type { PageResult } from '@/types/common';
import type {
  BalanceVO,
  BillingRecordVO,
  BillPageQuery,
  MonthlyBillVO,
  RechargeRecordVO,
} from '@/types/billing';

import { request } from '@/utils/request';

export function fetchBillList(params: BillPageQuery) {
  return request.get<PageResult<MonthlyBillVO>>('/tenant/bills', { params });
}

export function fetchBillDetail(id: number) {
  return request.get<MonthlyBillVO>(`/tenant/bills/${id}`);
}

export function fetchBalanceInfo() {
  return request.get<BalanceVO>('/tenant/account/balance');
}

export function fetchBillingRecords() {
  return request.get<BillingRecordVO[]>('/tenant/account/records');
}

export function fetchRechargeRecords() {
  return request.get<RechargeRecordVO[]>('/tenant/recharges');
}
