import type { PageQuery } from './common';

export interface DashboardSummary {
  todayRequestCount: number;
  todaySuccessRate: number;
  monthAmount: number;
  availableBalance: number;
  warningStatus: string;
  avgLatencyMs: number;
}

export interface UsageSummaryQuery {
  dimension: 'hour' | 'day';
  appId?: number;
  modelCode?: string;
  startDate: string;
  endDate: string;
}

export interface UsageTrendVO {
  xAxis: string[];
  requestCountSeries: number[];
  tokenSeries: number[];
  amountSeries: number[];
  successRateSeries: number[];
}

export interface UsageLogQuery extends PageQuery {
  appId?: number;
  modelCode?: string;
  requestStatus?: string;
  startTime?: string;
  endTime?: string;
}

export interface UsageLogVO {
  id: number;
  requestId: string;
  appId: number;
  appName: string;
  modelCode: string;
  requestStatus: string;
  promptTokens: number;
  completionTokens: number;
  totalTokens: number;
  latencyMs: number;
  totalAmount: number;
  createdAt: string;
}

export interface UsageDetailVO extends UsageLogVO {
  traceId: string;
  providerName: string;
  errorCode?: string;
  errorMessage?: string;
}
