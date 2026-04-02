<template>
  <div class="page-container">
    <div class="page-header">
      <div>
        <h2 class="page-title">平台端审计日志</h2>
        <p class="page-description">审计关键配置变更、租户操作和价格策略调整。</p>
      </div>
    </div>

    <AppSearchForm>
      <el-form :inline="true" :model="queryState" label-width="88px">
        <el-form-item label="模块名">
          <el-input v-model="queryState.moduleName" placeholder="按模块名搜索" clearable />
        </el-form-item>
        <el-form-item label="动作名">
          <el-input v-model="queryState.actionName" placeholder="按动作名搜索" clearable />
        </el-form-item>
        <el-form-item label="操作人">
          <el-input v-model="queryState.operatorName" placeholder="按操作人搜索" clearable />
        </el-form-item>
      </el-form>
      <template #actions>
        <el-button type="primary" @click="loadAudits">查询</el-button>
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
      <el-table-column prop="moduleName" label="模块" min-width="140" />
      <el-table-column prop="actionName" label="动作" min-width="140" />
      <el-table-column prop="operatorName" label="操作人" min-width="140" />
      <el-table-column prop="targetType" label="目标类型" min-width="140" />
      <el-table-column prop="targetId" label="目标 ID" min-width="140" />
      <el-table-column label="执行结果" min-width="120">
        <template #default="{ row }">
          <StatusTag :status="row.result" variant="audit" />
        </template>
      </el-table-column>
      <el-table-column prop="errorMessage" label="错误信息" min-width="220" show-overflow-tooltip />
      <el-table-column prop="createdAt" label="创建时间" min-width="180" />
    </AppTable>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';

import AppSearchForm from '@/components/AppSearchForm/index.vue';
import AppTable from '@/components/AppTable/index.vue';
import StatusTag from '@/components/StatusTag/index.vue';
import { fetchPlatformAuditList } from '@/api/audit';
import type { AuditPageQuery, AuditVO } from '@/types/audit';

const loading = ref(false);
const tableData = ref<AuditVO[]>([]);
const queryState = reactive<AuditPageQuery>({ moduleName: '', actionName: '', operatorName: '', current: 1, size: 10 });
const pagination = reactive({ current: 1, size: 10, total: 0 });

async function loadAudits() {
  try {
    loading.value = true;
    const response = await fetchPlatformAuditList(queryState);
    tableData.value = response.records;
    pagination.current = response.current;
    pagination.size = response.size;
    pagination.total = response.total;
  } finally {
    loading.value = false;
  }
}

function resetQuery() {
  queryState.moduleName = '';
  queryState.actionName = '';
  queryState.operatorName = '';
  queryState.current = 1;
  queryState.size = 10;
  loadAudits();
}

function handlePageChange(payload: { current: number; size: number }) {
  queryState.current = payload.current;
  queryState.size = payload.size;
  loadAudits();
}

onMounted(loadAudits);
</script>
