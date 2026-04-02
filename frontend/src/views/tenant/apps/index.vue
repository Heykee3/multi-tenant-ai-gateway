<template>
  <div class="page-container">
    <div class="page-header">
      <div>
        <h2 class="page-title">租户端应用管理</h2>
        <p class="page-description">创建应用、维护基础信息并配置模型绑定。</p>
      </div>
      <el-button v-permission="'tenant:app:create'" type="primary" @click="openCreateDialog">
        新建应用
      </el-button>
    </div>

    <AppSearchForm>
      <el-form :inline="true" :model="queryState" label-width="88px">
        <el-form-item label="应用名称">
          <el-input v-model="queryState.appName" placeholder="按应用名称搜索" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryState.status" placeholder="全部" clearable>
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #actions>
        <el-button type="primary" @click="loadApps">查询</el-button>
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
      <el-table-column prop="appCode" label="应用编码" min-width="180" />
      <el-table-column prop="appName" label="应用名称" min-width="160" />
      <el-table-column prop="appDesc" label="描述" min-width="220" show-overflow-tooltip />
      <el-table-column prop="rateLimitQps" label="QPS" min-width="100" />
      <el-table-column prop="dailyQuota" label="日额度" min-width="120" />
      <el-table-column label="状态" min-width="100">
        <template #default="{ row }">
          <StatusTag :status="row.status" variant="enable" />
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" min-width="180" />
      <el-table-column label="操作" fixed="right" width="220">
        <template #default="{ row }">
          <el-button v-permission="'tenant:app:update'" link type="primary" @click="openEditDialog(row.id)">
            编辑
          </el-button>
          <el-button v-permission="'tenant:app:update'" link type="primary" @click="openBindingDialog(row.id)">
            模型绑定
          </el-button>
          <el-button link type="success" @click="setCurrentApp(row.id)">设为当前</el-button>
        </template>
      </el-table-column>
    </AppTable>

    <el-dialog v-model="dialogVisible" :title="editingAppId ? '编辑应用' : '新建应用'" width="720px" destroy-on-close>
      <el-form ref="formRef" :model="formState" :rules="rules" label-width="110px">
        <el-form-item label="应用名称" prop="appName"><el-input v-model="formState.appName" /></el-form-item>
        <el-form-item label="应用描述" prop="appDesc"><el-input v-model="formState.appDesc" type="textarea" :rows="3" /></el-form-item>
        <el-form-item label="QPS" prop="rateLimitQps"><el-input-number v-model="formState.rateLimitQps" :min="1" class="full-width" /></el-form-item>
        <el-form-item label="日额度" prop="dailyQuota"><el-input-number v-model="formState.dailyQuota" :min="0" class="full-width" /></el-form-item>
        <el-form-item label="回调地址" prop="callbackUrl"><el-input v-model="formState.callbackUrl" placeholder="可选" /></el-form-item>
        <el-form-item label="IP 白名单" prop="ipWhitelist">
          <el-input
            v-model="ipWhitelistText"
            type="textarea"
            :rows="4"
            placeholder="支持换行或逗号分隔，例如 10.0.0.1"
          />
        </el-form-item>
        <el-form-item v-if="editingAppId" label="状态" prop="status">
          <el-radio-group v-model="formState.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitApp">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="bindingVisible" title="应用模型绑定" width="820px" destroy-on-close>
      <div class="binding-header">
        <div class="text-secondary">配置应用允许访问的模型与优先级。</div>
        <el-button type="primary" plain @click="addBindingRow">新增一行</el-button>
      </div>
      <el-table :data="bindingRows" border class="full-width">
        <el-table-column label="提供方" min-width="180">
          <template #default="{ row }">
            <el-select v-model="row.providerId" class="full-width">
              <el-option v-for="item in providerOptions" :key="item.id" :label="item.providerName" :value="item.id" />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="模型编码" min-width="220">
          <template #default="{ row }">
            <el-select v-model="row.modelCode" class="full-width" filterable>
              <el-option v-for="item in modelOptions" :key="item.id" :label="item.modelCode" :value="item.modelCode" />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="优先级" min-width="120">
          <template #default="{ row }">
            <el-input-number v-model="row.priority" :min="1" class="full-width" />
          </template>
        </el-table-column>
        <el-table-column label="启用状态" min-width="100">
          <template #default="{ row }">
            <el-switch v-model="row.enabled" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ $index }">
            <el-button link type="danger" @click="bindingRows.splice($index, 1)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="bindingVisible = false">取消</el-button>
        <el-button type="primary" :loading="bindingSubmitting" @click="submitBindings">保存绑定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';
import type { FormInstance, FormRules } from 'element-plus';
import { ElMessage } from 'element-plus';

import AppSearchForm from '@/components/AppSearchForm/index.vue';
import AppTable from '@/components/AppTable/index.vue';
import StatusTag from '@/components/StatusTag/index.vue';
import { createApp, fetchAppDetail, fetchAppList, updateApp, updateAppModels } from '@/api/app';
import { fetchModelList, fetchProviderList } from '@/api/provider';
import { useAppStore } from '@/stores/app';
import type { AppCreateRequest, AppDetailVO, AppPageQuery, AppUpdateRequest, AppVO } from '@/types/app';
import type { ModelVO, ProviderVO } from '@/types/provider';

const appStore = useAppStore();
const loading = ref(false);
const submitting = ref(false);
const dialogVisible = ref(false);
const bindingVisible = ref(false);
const bindingSubmitting = ref(false);
const editingAppId = ref<number | null>(null);
const bindingAppId = ref<number | null>(null);
const formRef = ref<FormInstance>();
const tableData = ref<AppVO[]>([]);
const providerOptions = ref<ProviderVO[]>([]);
const modelOptions = ref<ModelVO[]>([]);
const bindingRows = ref<AppDetailVO['bindings']>([]);
const ipWhitelistText = ref('');

const queryState = reactive<AppPageQuery>({
  appName: '',
  status: undefined,
  current: 1,
  size: 10,
});

const pagination = reactive({ current: 1, size: 10, total: 0 });

const createInitialForm = (): AppUpdateRequest => ({
  appName: '',
  appDesc: '',
  rateLimitQps: 10,
  dailyQuota: 100000,
  callbackUrl: '',
  ipWhitelist: [],
  status: 1,
});

const formState = reactive<AppUpdateRequest>(createInitialForm());

const rules: FormRules<AppUpdateRequest> = {
  appName: [{ required: true, message: '请输入应用名称', trigger: 'blur' }],
  appDesc: [{ required: true, message: '请输入应用描述', trigger: 'blur' }],
  rateLimitQps: [{ required: true, message: '请输入 QPS', trigger: 'change' }],
  dailyQuota: [{ required: true, message: '请输入日额度', trigger: 'change' }],
};

function parseWhitelist(value: string) {
  return value
    .split(/[\n,，]/)
    .map((item) => item.trim())
    .filter(Boolean);
}

async function loadOptions() {
  const [providerResponse, modelResponse] = await Promise.all([
    fetchProviderList({ current: 1, size: 100 }),
    fetchModelList({ current: 1, size: 100 }),
  ]);
  providerOptions.value = providerResponse.records;
  modelOptions.value = modelResponse.records;
}

async function loadApps() {
  try {
    loading.value = true;
    const response = await fetchAppList(queryState);
    tableData.value = response.records;
    pagination.current = response.current;
    pagination.size = response.size;
    pagination.total = response.total;
  } finally {
    loading.value = false;
  }
}

function resetQuery() {
  queryState.appName = '';
  queryState.status = undefined;
  queryState.current = 1;
  queryState.size = 10;
  loadApps();
}

function handlePageChange(payload: { current: number; size: number }) {
  queryState.current = payload.current;
  queryState.size = payload.size;
  loadApps();
}

function openCreateDialog() {
  editingAppId.value = null;
  Object.assign(formState, createInitialForm());
  ipWhitelistText.value = '';
  dialogVisible.value = true;
}

async function openEditDialog(id: number) {
  const detail = await fetchAppDetail(id);
  editingAppId.value = id;
  Object.assign(formState, detail);
  ipWhitelistText.value = detail.ipWhitelist.join('\n');
  dialogVisible.value = true;
}

async function submitApp() {
  const valid = await formRef.value?.validate().catch(() => false);
  if (!valid) return;

  const payload: AppCreateRequest = {
    appName: formState.appName,
    appDesc: formState.appDesc,
    rateLimitQps: formState.rateLimitQps,
    dailyQuota: formState.dailyQuota,
    callbackUrl: formState.callbackUrl,
    ipWhitelist: parseWhitelist(ipWhitelistText.value),
  };

  try {
    submitting.value = true;
    if (editingAppId.value) {
      await updateApp(editingAppId.value, {
        ...payload,
        status: formState.status,
      });
      ElMessage.success('应用更新成功');
    } else {
      await createApp(payload);
      ElMessage.success('应用创建成功');
    }
    dialogVisible.value = false;
    loadApps();
  } finally {
    submitting.value = false;
  }
}

async function openBindingDialog(id: number) {
  const detail = await fetchAppDetail(id);
  bindingAppId.value = id;
  bindingRows.value = detail.bindings.length
    ? detail.bindings.map((item) => ({ ...item }))
    : [{ providerId: providerOptions.value[0]?.id || 1, modelCode: '', priority: 100, enabled: true }];
  bindingVisible.value = true;
}

function addBindingRow() {
  bindingRows.value.push({
    providerId: providerOptions.value[0]?.id || 1,
    modelCode: '',
    priority: 100,
    enabled: true,
  });
}

async function submitBindings() {
  if (!bindingAppId.value) return;
  try {
    bindingSubmitting.value = true;
    await updateAppModels(bindingAppId.value, bindingRows.value);
    ElMessage.success('模型绑定已保存');
    bindingVisible.value = false;
  } finally {
    bindingSubmitting.value = false;
  }
}

function setCurrentApp(appId: number) {
  appStore.setCurrentApp(appId);
  ElMessage.success('已设置为当前应用');
}

onMounted(async () => {
  await loadOptions();
  await loadApps();
});
</script>

<style scoped lang="scss">
.binding-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}
</style>
