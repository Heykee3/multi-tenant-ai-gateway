<template>
  <div class="page-container">
    <div class="page-header">
      <div>
        <h2 class="page-title">租户端用量分析</h2>
        <p class="page-description">基于请求量、Token、金额和成功率做趋势分析。</p>
      </div>
    </div>

    <AppSearchForm>
      <el-form :inline="true" :model="queryState" label-width="88px">
        <el-form-item label="统计粒度">
          <el-select v-model="queryState.dimension" placeholder="请选择">
            <el-option label="按小时" value="hour" />
            <el-option label="按天" value="day" />
          </el-select>
        </el-form-item>
        <el-form-item label="应用">
          <el-select v-model="queryState.appId" placeholder="全部" clearable>
            <el-option v-for="item in appOptions" :key="item.id" :label="item.appName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="模型">
          <el-select v-model="queryState.modelCode" placeholder="全部" clearable filterable>
            <el-option v-for="item in modelOptions" :key="item.id" :label="item.modelCode" :value="item.modelCode" />
          </el-select>
        </el-form-item>
        <el-form-item label="开始日期">
          <el-date-picker v-model="queryState.startDate" type="date" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="结束日期">
          <el-date-picker v-model="queryState.endDate" type="date" value-format="YYYY-MM-DD" />
        </el-form-item>
      </el-form>
      <template #actions>
        <el-button type="primary" @click="loadTrend">查询</el-button>
        <el-button @click="resetQuery">重置</el-button>
      </template>
    </AppSearchForm>

    <div class="content-grid chart-grid">
      <el-card class="panel-card" shadow="never">
        <template #header>请求量折线图</template>
        <LineChart :option="requestOption" />
      </el-card>
      <el-card class="panel-card" shadow="never">
        <template #header>Token 折线图</template>
        <LineChart :option="tokenOption" />
      </el-card>
      <el-card class="panel-card" shadow="never">
        <template #header>金额折线图</template>
        <LineChart :option="amountOption" />
      </el-card>
      <el-card class="panel-card" shadow="never">
        <template #header>成功率折线图</template>
        <LineChart :option="successRateOption" />
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import type { EChartsOption } from 'echarts';
import { computed, onMounted, reactive, ref } from 'vue';

import AppSearchForm from '@/components/AppSearchForm/index.vue';
import LineChart from '@/components/charts/LineChart.vue';
import { fetchAppList } from '@/api/app';
import { fetchModelList } from '@/api/provider';
import { fetchUsageSummary } from '@/api/usage';
import type { AppVO } from '@/types/app';
import type { ModelVO } from '@/types/provider';
import type { UsageSummaryQuery, UsageTrendVO } from '@/types/usage';

const appOptions = ref<AppVO[]>([]);
const modelOptions = ref<ModelVO[]>([]);

const queryState = reactive<UsageSummaryQuery>({
  dimension: 'day',
  appId: undefined,
  modelCode: '',
  startDate: '2026-03-20',
  endDate: '2026-03-26',
});

const trend = reactive<UsageTrendVO>({
  xAxis: [],
  requestCountSeries: [],
  tokenSeries: [],
  amountSeries: [],
  successRateSeries: [],
});

function createLineOption(title: string, data: number[], color: string): EChartsOption {
  return {
    color: [color],
    tooltip: { trigger: 'axis' },
    grid: { left: 32, right: 18, top: 32, bottom: 24 },
    xAxis: { type: 'category', data: trend.xAxis, boundaryGap: false },
    yAxis: { type: 'value' },
    series: [
      {
        name: title,
        type: 'line',
        smooth: true,
        areaStyle: { color: `${color}22` },
        data,
      },
    ],
  };
}

const requestOption = computed(() => createLineOption('请求量', trend.requestCountSeries, '#0f5d7a'));
const tokenOption = computed(() => createLineOption('Token', trend.tokenSeries, '#0d7c66'));
const amountOption = computed(() => createLineOption('金额', trend.amountSeries, '#0a84ff'));
const successRateOption = computed(() => createLineOption('成功率', trend.successRateSeries, '#d98e04'));

async function loadOptions() {
  const [appResponse, modelResponse] = await Promise.all([
    fetchAppList({ current: 1, size: 100 }),
    fetchModelList({ current: 1, size: 100 }),
  ]);
  appOptions.value = appResponse.records;
  modelOptions.value = modelResponse.records;
}

async function loadTrend() {
  Object.assign(trend, await fetchUsageSummary(queryState));
}

function resetQuery() {
  queryState.dimension = 'day';
  queryState.appId = undefined;
  queryState.modelCode = '';
  queryState.startDate = '2026-03-20';
  queryState.endDate = '2026-03-26';
  loadTrend();
}

onMounted(async () => {
  await loadOptions();
  await loadTrend();
});
</script>

<style scoped lang="scss">
.chart-grid {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

@media (max-width: 1100px) {
  .chart-grid {
    grid-template-columns: 1fr;
  }
}
</style>
