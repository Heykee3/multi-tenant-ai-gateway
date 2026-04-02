<template>
  <div class="page-container">
    <div class="page-header">
      <div>
        <h2 class="page-title">租户端 API Key 管理</h2>
        <p class="page-description">创建密钥、控制启停状态，并只在新建时展示一次完整 secret。</p>
      </div>
      <el-button v-permission="'tenant:apikey:create'" type="primary" @click="openCreateDialog">
        新建 API Key
      </el-button>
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
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #actions>
        <el-button type="primary" @click="loadApiKeys">查询</el-button>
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
      <el-table-column prop="keyName" label="Key 名称" min-width="180" />
      <el-table-column prop="keyPrefix" label="Key 前缀" min-width="180" />
      <el-table-column prop="appName" label="应用名称" min-width="160" />
      <el-table-column prop="rateLimitQps" label="QPS" min-width="100" />
      <el-table-column prop="dailyQuota" label="日额度" min-width="120" />
      <el-table-column label="状态" min-width="100">
        <template #default="{ row }">
          <StatusTag :status="row.status" variant="enable" />
        </template>
      </el-table-column>
      <el-table-column prop="expiredAt" label="过期时间" min-width="180" />
      <el-table-column prop="lastUsedAt" label="最近使用时间" min-width="180" />
      <el-table-column prop="createdAt" label="创建时间" min-width="180" />
      <el-table-column label="操作" fixed="right" width="200">
        <template #default="{ row }">
          <el-button
            v-permission="'tenant:apikey:update'"
            link
            type="primary"
            @click="toggleStatus(row)"
          >
            {{ row.status === 1 ? '禁用' : '启用' }}
          </el-button>
          <el-button
            v-permission="'tenant:apikey:delete'"
            link
            type="danger"
            @click="removeApiKey(row.id)"
          >
            删除
          </el-button>
        </template>
      </el-table-column>
    </AppTable>

    <el-dialog v-model="dialogVisible" title="新建 API Key" width="620px" destroy-on-close>
      <el-form ref="formRef" :model="formState" :rules="rules" label-width="110px">
        <el-form-item label="应用" prop="appId">
          <el-select v-model="formState.appId" class="full-width" placeholder="请选择应用">
            <el-option v-for="item in appOptions" :key="item.id" :label="item.appName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="Key 名称" prop="keyName"><el-input v-model="formState.keyName" /></el-form-item>
        <el-form-item label="QPS" prop="rateLimitQps"><el-input-number v-model="formState.rateLimitQps" :min="1" class="full-width" /></el-form-item>
        <el-form-item label="日额度" prop="dailyQuota"><el-input-number v-model="formState.dailyQuota" :min="0" class="full-width" /></el-form-item>
        <el-form-item label="过期时间" prop="expiredAt">
          <el-date-picker v-model="formState.expiredAt" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" class="full-width" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitCreate">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="secretVisible" title="新建成功" width="560px">
      <el-alert
        title="完整密钥只展示一次，请立即保存"
        type="warning"
        :closable="false"
        show-icon
      />
      <el-input class="secret-input" :model-value="createdSecret.secret" type="textarea" :rows="3" readonly />
      <div class="secret-meta">前缀：{{ createdSecret.keyPrefix }} ｜ 过期时间：{{ createdSecret.expiredAt || '长期有效' }}</div>
      <template #footer>
        <el-button type="primary" @click="secretVisible = false">我已保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';
import type { FormInstance, FormRules } from 'element-plus';
import { ElMessage, ElMessageBox } from 'element-plus';

import AppSearchForm from '@/components/AppSearchForm/index.vue';
import AppTable from '@/components/AppTable/index.vue';
import StatusTag from '@/components/StatusTag/index.vue';
import { fetchAppList } from '@/api/app';
import { createApiKey, deleteApiKey, fetchApiKeyList, updateApiKeyStatus } from '@/api/apikey';
import type { ApiKeyCreateRequest, ApiKeyPageQuery, ApiKeySecretVO, ApiKeyVO } from '@/types/apikey';
import type { AppVO } from '@/types/app';

const loading = ref(false);
const submitting = ref(false);
const dialogVisible = ref(false);
const secretVisible = ref(false);
const formRef = ref<FormInstance>();
const tableData = ref<ApiKeyVO[]>([]);
const appOptions = ref<AppVO[]>([]);
const createdSecret = reactive<ApiKeySecretVO>({
  id: 0,
  keyPrefix: '',
  secret: '',
  expiredAt: '',
});

const queryState = reactive<ApiKeyPageQuery>({
  appId: undefined,
  status: undefined,
  current: 1,
  size: 10,
});

const pagination = reactive({ current: 1, size: 10, total: 0 });
const formState = reactive<ApiKeyCreateRequest>({
  appId: 0,
  keyName: '',
  rateLimitQps: 20,
  dailyQuota: 100000,
  expiredAt: '',
});

const rules: FormRules<ApiKeyCreateRequest> = {
  appId: [{ required: true, message: '请选择应用', trigger: 'change' }],
  keyName: [{ required: true, message: '请输入 Key 名称', trigger: 'blur' }],
  rateLimitQps: [{ required: true, message: '请输入 QPS', trigger: 'change' }],
  dailyQuota: [{ required: true, message: '请输入日额度', trigger: 'change' }],
};

async function loadAppOptions() {
  const response = await fetchAppList({ current: 1, size: 100 });
  appOptions.value = response.records;
  if (!formState.appId && response.records[0]) {
    formState.appId = response.records[0].id;
  }
}

async function loadApiKeys() {
  try {
    loading.value = true;
    const response = await fetchApiKeyList(queryState);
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
  queryState.status = undefined;
  queryState.current = 1;
  queryState.size = 10;
  loadApiKeys();
}

function handlePageChange(payload: { current: number; size: number }) {
  queryState.current = payload.current;
  queryState.size = payload.size;
  loadApiKeys();
}

function openCreateDialog() {
  formState.appId = appOptions.value[0]?.id || 0;
  formState.keyName = '';
  formState.rateLimitQps = 20;
  formState.dailyQuota = 100000;
  formState.expiredAt = '';
  dialogVisible.value = true;
}

async function submitCreate() {
  const valid = await formRef.value?.validate().catch(() => false);
  if (!valid) return;
  try {
    submitting.value = true;
    const secret = await createApiKey(formState);
    Object.assign(createdSecret, secret);
    dialogVisible.value = false;
    secretVisible.value = true;
    ElMessage.success('API Key 创建成功');
    loadApiKeys();
  } finally {
    submitting.value = false;
  }
}

async function toggleStatus(row: ApiKeyVO) {
  await updateApiKeyStatus(row.id, row.status === 1 ? 0 : 1);
  ElMessage.success('状态已更新');
  loadApiKeys();
}

async function removeApiKey(id: number) {
  await ElMessageBox.confirm('确认删除当前 API Key 吗？删除后不可恢复。', '删除确认', {
    type: 'warning',
  });
  await deleteApiKey(id);
  ElMessage.success('API Key 已删除');
  loadApiKeys();
}

onMounted(async () => {
  await loadAppOptions();
  await loadApiKeys();
});
</script>

<style scoped lang="scss">
.secret-input {
  margin-top: 16px;
}

.secret-meta {
  margin-top: 12px;
  color: var(--app-color-text-secondary);
  font-size: 13px;
}
</style>
