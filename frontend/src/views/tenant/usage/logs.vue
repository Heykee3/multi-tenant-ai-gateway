<template>
  <div class="page-container">
    <div class="page-header">
      <div>
        <h2 class="page-title">租户端调用日志</h2>
        <p class="page-description">按应用、模型、状态和时间范围筛选单次调用明细。</p>
      </div>
    </div>

    <AppSearchForm>
      <el-form :inline="true" :model="queryState" label-width="88px">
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
        <el-form-item label="请求状态">
          <el-select v-model="queryState.requestStatus" placeholder="全部" clearable>
            <el-option label="成功" value="SUCCESS" />
            <el-option label="失败" value="FAILED" />
          </el-select>
        </el-form-item>
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="dateRange"
            type="datetimerange"
            value-format="YYYY-MM-DD HH:mm:ss"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
          />
        </el-form-item>
      </el-form>
      <template #actions>
        <el-button type="primary" @click="loadLogs">查询</el-button>
        <el-button @click="resetQuery">重置</el-button>
      </template>
    </AppSearchForm>

    <AppTable
      :data="tableData"
      :loading="loading"
      :total="pagination.total"
      :current="pagination.current"
      :size="pagination.size"
      @page-change="handlePageChange"
    >
      <el-table-column prop="requestId" label="请求 ID" min-width="180" />
      <el-table-column prop="appName" label="应用名称" min-width="140" />
      <el-table-column prop="modelCode" label="模型编码" min-width="180" />
      <el-table-column label="状态" min-width="100">
        <template #default="{ row }">
          <StatusTag :status="row.requestStatus" variant="request" />
        </template>
      </el-table-column>
      <el-table-column prop="promptTokens" label="输入 token" min-width="110" />
      <el-table-column prop="completionTokens" label="输出 token" min-width="110" />
      <el-table-column prop="totalTokens" label="总 token" min-width="110" />
      <el-table-column prop="latencyMs" label="耗时" min-width="100" />
      <el-table-column prop="totalAmount" label="费用" min-width="100" />
      <el-table-column prop="createdAt" label="发生时间" min-width="180" />
      <el-table-column label="操作" fixed="right" width="100">
        <template #default="{ row }">
          <el-button v-permission="'tenant:usage:log:view'" link type="primary" @click="openDetail(row.id)">
            详情
          </el-button>
        </template>
      </el-table-column>
    </AppTable>

    <el-drawer v-model="drawerVisible" title="调用详情" size="520px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="requestId">{{ detail.requestId }}</el-descriptions-item>
        <el-descriptions-item label="traceId">{{ detail.traceId }}</el-descriptions-item>
        <el-descriptions-item label="providerName">{{ detail.providerName }}</el-descriptions-item>
        <el-descriptions-item label="errorCode">{{ detail.errorCode || '-' }}</el-descriptions-item>
        <el-descriptions-item label="errorMessage">{{ detail.errorMessage || '-' }}</el-descriptions-item>
        <el-descriptions-item label="latencyMs">{{ detail.latencyMs }}</el-descriptions-item>
        <el-descriptions-item label="totalAmount">{{ detail.totalAmount }}</el-descriptions-item>
      </el-descriptions>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';

import AppSearchForm from '@/components/AppSearchForm/index.vue';
import AppTable from '@/components/AppTable/index.vue';
import StatusTag from '@/components/StatusTag/index.vue';
import { fetchAppList } from '@/api/app';
import { fetchModelList } from '@/api/provider';
import { fetchUsageLogDetail, fetchUsageLogs } from '@/api/usage';
import type { AppVO } from '@/types/app';
import type { ModelVO } from '@/types/provider';
import type { UsageDetailVO, UsageLogQuery, UsageLogVO } from '@/types/usage';

const loading = ref(false);
const drawerVisible = ref(false);
const tableData = ref<UsageLogVO[]>([]);
const appOptions = ref<AppVO[]>([]);
const modelOptions = ref<ModelVO[]>([]);
const dateRange = ref<string[]>([]);

const queryState = reactive<UsageLogQuery>({
  appId: undefined,
  modelCode: '',
  requestStatus: '',
  startTime: '',
  endTime: '',
  current: 1,
  size: 10,
});

const pagination = reactive({ current: 1, size: 10, total: 0 });
const detail = reactive<UsageDetailVO>({
  id: 0,
  requestId: '',
  traceId: '',
  providerName: '',
  appId: 0,
  appName: '',
  modelCode: '',
  requestStatus: '',
  promptTokens: 0,
  completionTokens: 0,
  totalTokens: 0,
  latencyMs: 0,
  totalAmount: 0,
  createdAt: '',
  errorCode: '',
  errorMessage: '',
});

async function loadOptions() {
  const [appResponse, modelResponse] = await Promise.all([
    fetchAppList({ current: 1, size: 100 }),
    fetchModelList({ current: 1, size: 100 }),
  ]);
  appOptions.value = appResponse.records;
  modelOptions.value = modelResponse.records;
}

async function loadLogs() {
  queryState.startTime = dateRange.value?.[0] || '';
  queryState.endTime = dateRange.value?.[1] || '';
  try {
    loading.value = true;
    const response = await fetchUsageLogs(queryState);
    tableData.value = response.records;
    pagination.current = response.current;
    pagination.size = response.size;
    pagination.total = response.total;
  } finally {
    loading.value = false;
  }
}

function resetQuery() {
  queryState.appId = undefined;
  queryState.modelCode = '';
  queryState.requestStatus = '';
  queryState.startTime = '';
  queryState.endTime = '';
  queryState.current = 1;
  queryState.size = 10;
  dateRange.value = [];
  loadLogs();
}

function handlePageChange(payload: { current: number; size: number }) {
  queryState.current = payload.current;
  queryState.size = payload.size;
  loadLogs();
}

async function openDetail(id: number) {
  Object.assign(detail, await fetchUsageLogDetail(id));
  drawerVisible.value = true;
}

onMounted(async () => {
  await loadOptions();
  await loadLogs();
});
</script>
