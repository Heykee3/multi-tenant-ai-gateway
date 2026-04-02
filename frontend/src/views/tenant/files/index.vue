<template>
  <div class="page-container">
    <div class="page-header">
      <div>
        <h2 class="page-title">租户端文件中心</h2>
        <p class="page-description">上传文件并为指定文件创建解析任务。</p>
      </div>
      <div class="upload-actions">
        <el-select v-model="uploadAppId" placeholder="选择上传应用" style="width: 220px">
          <el-option v-for="item in appOptions" :key="item.id" :label="item.appName" :value="item.id" />
        </el-select>
        <el-upload :show-file-list="false" :http-request="handleUpload">
          <el-button v-permission="'tenant:file:upload'" type="primary">上传文件</el-button>
        </el-upload>
      </div>
    </div>

    <AppSearchForm>
      <el-form :inline="true" :model="queryState" label-width="88px">
        <el-form-item label="应用">
          <el-select v-model="queryState.appId" placeholder="全部" clearable>
            <el-option v-for="item in appOptions" :key="item.id" :label="item.appName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="上传状态">
          <el-select v-model="queryState.uploadStatus" placeholder="全部" clearable>
            <el-option label="成功" value="SUCCESS" />
            <el-option label="处理中" value="PENDING" />
            <el-option label="失败" value="FAILED" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #actions>
        <el-button type="primary" @click="loadFiles">查询</el-button>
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
      <el-table-column prop="fileName" label="文件名" min-width="220" />
      <el-table-column prop="appName" label="应用" min-width="140" />
      <el-table-column prop="fileType" label="文件类型" min-width="100" />
      <el-table-column prop="fileSize" label="文件大小" min-width="120">
        <template #default="{ row }">{{ formatFileSize(row.fileSize) }}</template>
      </el-table-column>
      <el-table-column label="状态" min-width="100">
        <template #default="{ row }">
          <StatusTag :status="row.uploadStatus" variant="upload" />
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" min-width="180" />
      <el-table-column label="操作" width="120">
        <template #default="{ row }">
          <el-button v-permission="'tenant:task:create'" link type="primary" @click="openTaskDialog(row.id)">
            创建解析任务
          </el-button>
        </template>
      </el-table-column>
    </AppTable>

    <el-dialog v-model="taskDialogVisible" title="创建解析任务" width="480px">
      <el-form :model="taskForm" label-width="100px">
        <el-form-item label="文件 ID">
          <el-input :model-value="String(taskForm.fileId)" readonly />
        </el-form-item>
        <el-form-item label="任务类型">
          <el-select v-model="taskForm.taskType" class="full-width">
            <el-option label="文本解析" :value="1" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="taskDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="taskSubmitting" @click="submitTask">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';
import type { UploadRequestOptions } from 'element-plus';
import { ElMessage } from 'element-plus';

import AppSearchForm from '@/components/AppSearchForm/index.vue';
import AppTable from '@/components/AppTable/index.vue';
import StatusTag from '@/components/StatusTag/index.vue';
import { fetchAppList } from '@/api/app';
import { fetchFileList, uploadTenantFile } from '@/api/file';
import { createTask } from '@/api/task';
import type { AppVO } from '@/types/app';
import type { FileQuery, FileVO } from '@/types/file';
import { formatFileSize } from '@/utils/formatter';

const loading = ref(false);
const taskSubmitting = ref(false);
const taskDialogVisible = ref(false);
const tableData = ref<FileVO[]>([]);
const appOptions = ref<AppVO[]>([]);
const uploadAppId = ref<number>();

const queryState = reactive<FileQuery>({
  appId: undefined,
  uploadStatus: '',
  current: 1,
  size: 10,
});

const pagination = reactive({ current: 1, size: 10, total: 0 });
const taskForm = reactive({ fileId: 0, taskType: 1 });

async function loadAppOptions() {
  const response = await fetchAppList({ current: 1, size: 100 });
  appOptions.value = response.records;
  if (!uploadAppId.value) {
    uploadAppId.value = response.records[0]?.id;
  }
}

async function loadFiles() {
  try {
    loading.value = true;
    const response = await fetchFileList(queryState);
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
  queryState.uploadStatus = '';
  queryState.current = 1;
  queryState.size = 10;
  loadFiles();
}

function handlePageChange(payload: { current: number; size: number }) {
  queryState.current = payload.current;
  queryState.size = payload.size;
  loadFiles();
}

async function handleUpload(options: UploadRequestOptions) {
  if (!uploadAppId.value) {
    ElMessage.warning('请先选择上传应用');
    return;
  }

  const formData = new FormData();
  formData.append('appId', String(uploadAppId.value));
  formData.append('file', options.file);
  try {
    await uploadTenantFile(formData);
    ElMessage.success('文件上传成功');
    await loadFiles();
  } catch (error) {
    ElMessage.error((error as Error).message || '文件上传失败');
  }
}

function openTaskDialog(fileId: number) {
  taskForm.fileId = fileId;
  taskForm.taskType = 1;
  taskDialogVisible.value = true;
}

async function submitTask() {
  try {
    taskSubmitting.value = true;
    await createTask(taskForm);
    ElMessage.success('解析任务创建成功');
    taskDialogVisible.value = false;
  } finally {
    taskSubmitting.value = false;
  }
}

onMounted(async () => {
  await loadAppOptions();
  await loadFiles();
});
</script>

<style scoped lang="scss">
.upload-actions {
  display: flex;
  gap: 12px;
}
</style>
