<template>
  <div class="page-container">
    <div class="page-header">
      <div>
        <h2 class="page-title">工作台</h2>
        <p class="page-description">查看当前租户今日调用、余额和近 7 天用量趋势。</p>
      </div>
      <el-button :loading="loading" @click="loadData">刷新数据</el-button>
    </div>

    <div class="dashboard-metrics">
      <MetricCard label="今日调用量" :value="formatNumber(summary.todayRequestCount)" description="今日累计请求" />
      <MetricCard label="今日成功率" :value="formatPercent(summary.todaySuccessRate)" description="请求成功率" />
      <MetricCard label="本月费用" :value="formatMoney(summary.monthAmount)" description="本月累计账单" />
      <MetricCard label="当前余额" :value="formatMoney(summary.availableBalance)" description="账户可用余额">
        <StatusTag :status="summary.warningStatus" variant="warning" />
      </MetricCard>
      <MetricCard label="平均耗时" :value="`${summary.avgLatencyMs} ms`" description="平均响应耗时" />
    </div>

    <div class="content-grid dashboard-charts">
      <el-card class="panel-card" shadow="never">
        <template #header>调用量趋势</template>
        <LineChart :option="requestOption" />
      </el-card>
      <el-card class="panel-card" shadow="never">
        <template #header>Token 趋势</template>
        <LineChart :option="tokenOption" />
      </el-card>
      <el-card class="panel-card" shadow="never">
        <template #header>金额趋势</template>
        <BarChart :option="amountOption" />
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import type { EChartsOption } from 'echarts';
import { computed, onMounted, reactive, ref } from 'vue';

import BarChart from '@/components/charts/BarChart.vue';
import LineChart from '@/components/charts/LineChart.vue';
import MetricCard from '@/components/MetricCard/index.vue';
import StatusTag from '@/components/StatusTag/index.vue';
import { fetchDashboardSummary, fetchUsageSummary } from '@/api/usage';
import type { DashboardSummary, UsageTrendVO } from '@/types/usage';
import { formatMoney, formatNumber, formatPercent } from '@/utils/formatter';

const loading = ref(false);

const summary = reactive<DashboardSummary>({
  todayRequestCount: 0,
  todaySuccessRate: 0,
  monthAmount: 0,
  availableBalance: 0,
  warningStatus: 'NORMAL',
  avgLatencyMs: 0,
});

const trend = reactive<UsageTrendVO>({
  xAxis: [],
  requestCountSeries: [],
  tokenSeries: [],
  amountSeries: [],
  successRateSeries: [],
});

function createLineOption(title: string, data: number[]): EChartsOption {
  return {
    color: ['#0f5d7a'],
    tooltip: { trigger: 'axis' },
    grid: { left: 32, right: 18, top: 32, bottom: 24 },
    xAxis: { type: 'category', data: trend.xAxis, boundaryGap: false },
    yAxis: { type: 'value' },
    series: [
      {
        name: title,
        type: 'line',
        smooth: true,
        areaStyle: { color: 'rgba(15, 93, 122, 0.10)' },
        data,
      },
    ],
  };
}

const requestOption = computed(() => createLineOption('请求量', trend.requestCountSeries));
const tokenOption = computed(() => createLineOption('Token', trend.tokenSeries));
const amountOption = computed<EChartsOption>(() => ({
  color: ['#0d7c66'],
  tooltip: { trigger: 'axis' },
  grid: { left: 32, right: 18, top: 32, bottom: 24 },
  xAxis: { type: 'category', data: trend.xAxis },
  yAxis: { type: 'value' },
  series: [
    {
      name: '金额',
      type: 'bar',
      barWidth: 28,
      data: trend.amountSeries,
      itemStyle: { borderRadius: [6, 6, 0, 0] },
    },
  ],
}));

async function loadData() {
  try {
    loading.value = true;
    Object.assign(summary, await fetchDashboardSummary());
    Object.assign(
      trend,
      await fetchUsageSummary({
        dimension: 'day',
        startDate: '2026-03-20',
        endDate: '2026-03-26',
      }),
    );
  } finally {
    loading.value = false;
  }
}

onMounted(loadData);
</script>

<style scoped lang="scss">
.dashboard-metrics {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 16px;
}

.dashboard-charts {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.dashboard-charts > :last-child {
  grid-column: 1 / -1;
}

@media (max-width: 1200px) {
  .dashboard-metrics {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .dashboard-charts {
    grid-template-columns: 1fr;
  }

  .dashboard-charts > :last-child {
    grid-column: auto;
  }
}

@media (max-width: 680px) {
  .dashboard-metrics {
    grid-template-columns: 1fr;
  }
}
</style>
