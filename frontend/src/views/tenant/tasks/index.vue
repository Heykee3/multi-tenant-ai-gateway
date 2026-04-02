<template>
  <div class="page-container">
    <div class="page-header">
      <div>
        <h2 class="page-title">租户端任务中心</h2>
        <p class="page-description">查看解析任务状态并对失败任务执行重试。</p>
      </div>
    </div>

    <AppSearchForm>
      <el-form :inline="true" :model="queryState" label-width="88px">
        <el-form-item label="应用">
          <el-select v-model="queryState.appId" placeholder="全部" clearable>
            <el-option v-for="item in appOptions" :key="item.id" :label="item.appName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryState.status" placeholder="全部" clearable>
            <el-option label="待处理" value="PENDING" />
            <el-option label="成功" value="SUCCESS" />
            <el-option label="失败" value="FAILED" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #actions>
        <el-button type="primary" @click="loadTasks">查询</el-button>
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
      <el-table-column prop="id" label="任务 ID" min-width="120" />
      <el-table-column prop="fileName" label="文件名" min-width="200" />
      <el-table-column prop="taskType" label="任务类型" min-width="100" />
      <el-table-column label="状态" min-width="100">
        <template #default="{ row }">
          <StatusTag :status="row.status" variant="task" />
        </template>
      </el-table-column>
      <el-table-column prop="retryCount" label="重试次数" min-width="100" />
      <el-table-column prop="errorMessage" label="错误信息" min-width="220" show-overflow-tooltip />
      <el-table-column prop="startedAt" label="开始时间" min-width="180" />
      <el-table-column prop="finishedAt" label="结束时间" min-width="180" />
      <el-table-column prop="createdAt" label="创建时间" min-width="180" />
      <el-table-column label="操作" fixed="right" width="160">
        <template #default="{ row }">
          <el-button v-permission="'tenant:task:view'" link type="primary" @click="openDetail(row.id)">详情</el-button>
          <el-button
            v-if="row.status === 'FAILED'"
            v-permission="'tenant:task:retry'"
            link
            type="danger"
            @click="handleRetry(row.id)"
          >
            重试
          </el-button>
        </template>
      </el-table-column>
    </AppTable>

    <el-dialog v-model="detailVisible" title="任务详情" width="520px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="任务 ID">{{ detail.id }}</el-descriptions-item>
        <el-descriptions-item label="文件名">{{ detail.fileName }}</el-descriptions-item>
        <el-descriptions-item label="任务类型">{{ detail.taskType }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ detail.status }}</el-descriptions-item>
        <el-descriptions-item label="错误信息">{{ detail.errorMessage || '-' }}</el-descriptions-item>
        <el-descriptions-item label="开始时间">{{ detail.startedAt || '-' }}</el-descriptions-item>
        <el-descriptions-item label="结束时间">{{ detail.finishedAt || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';
import { ElMessage } from 'element-plus';

import AppSearchForm from '@/components/AppSearchForm/index.vue';
import AppTable from '@/components/AppTable/index.vue';
import StatusTag from '@/components/StatusTag/index.vue';
import { fetchAppList } from '@/api/app';
import { fetchTaskDetail, fetchTaskList, retryTask } from '@/api/task';
import type { AppVO } from '@/types/app';
import type { TaskQuery, TaskVO } from '@/types/task';

const loading = ref(false);
const detailVisible = ref(false);
const tableData = ref<TaskVO[]>([]);
const appOptions = ref<AppVO[]>([]);
const detail = reactive<TaskVO>({
  id: 0,
  appId: 0,
  appName: '',
  fileId: 0,
  fileName: '',
  taskType: 1,
  status: '',
  retryCount: 0,
  errorMessage: '',
  startedAt: '',
  finishedAt: '',
  createdAt: '',
});

const queryState = reactive<TaskQuery>({
  appId: undefined,
  status: '',
  current: 1,
  size: 10,
});

const pagination = reactive({ current: 1, size: 10, total: 0 });

async function loadAppOptions() {
  const response = await fetchAppList({ current: 1, size: 100 });
  appOptions.value = response.records;
}

async function loadTasks() {
  try {
    loading.value = true;
    const response = await fetchTaskList(queryState);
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
  queryState.status = '';
  queryState.current = 1;
  queryState.size = 10;
  loadTasks();
}

function handlePageChange(payload: { current: number; size: number }) {
  queryState.current = payload.current;
  queryState.size = payload.size;
  loadTasks();
}

async function openDetail(id: number) {
  Object.assign(detail, await fetchTaskDetail(id));
  detailVisible.value = true;
}

async function handleRetry(id: number) {
  await retryTask(id);
  ElMessage.success('任务已进入重试队列');
  loadTasks();
}

onMounted(async () => {
  await loadAppOptions();
  await loadTasks();
});
</script>
