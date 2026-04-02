<template>
  <div class="page-container">
    <div class="page-header">
      <div>
        <h2 class="page-title">平台端模型提供方管理</h2>
        <p class="page-description">统一管理模型通道、健康状态和模型定义。</p>
      </div>
      <div class="page-actions">
        <el-button
          v-if="activeTab === 'providers'"
          v-permission="'platform:provider:create'"
          type="primary"
          @click="providerDialogVisible = true"
        >
          新建提供方
        </el-button>
        <el-button
          v-else
          v-permission="'platform:model:create'"
          type="primary"
          @click="modelDialogVisible = true"
        >
          新建模型定义
        </el-button>
      </div>
    </div>

    <el-card class="panel-card" shadow="never">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="提供方列表" name="providers">
          <AppSearchForm>
            <el-form :inline="true" :model="providerQuery" label-width="88px">
              <el-form-item label="渠道名称">
                <el-input v-model="providerQuery.providerName" placeholder="按名称搜索" clearable />
              </el-form-item>
              <el-form-item label="启用状态">
                <el-select v-model="providerQuery.enabled" placeholder="全部" clearable>
                  <el-option label="启用" :value="true" />
                  <el-option label="禁用" :value="false" />
                </el-select>
              </el-form-item>
            </el-form>
            <template #actions>
              <el-button type="primary" @click="loadProviders">查询</el-button>
              <el-button @click="resetProviderQuery">重置</el-button>
            </template>
          </AppSearchForm>

          <AppTable
            :data="providerTableData"
            :loading="providerLoading"
            :total="providerPagination.total"
            :current="providerPagination.current"
            :size="providerPagination.size"
            @page-change="handleProviderPageChange"
          >
            <el-table-column prop="providerCode" label="渠道编码" min-width="150" />
            <el-table-column prop="providerName" label="渠道名称" min-width="160" />
            <el-table-column prop="providerType" label="渠道类型" min-width="130" />
            <el-table-column prop="baseUrl" label="Base URL" min-width="220" show-overflow-tooltip />
            <el-table-column prop="healthStatus" label="健康状态" min-width="120" />
            <el-table-column label="启用状态" min-width="100">
              <template #default="{ row }">
                <StatusTag :status="row.enabled" variant="enable" />
              </template>
            </el-table-column>
            <el-table-column prop="timeoutMs" label="超时时间" min-width="120" />
            <el-table-column prop="createdAt" label="创建时间" min-width="180" />
          </AppTable>
        </el-tab-pane>

        <el-tab-pane label="模型定义" name="models">
          <AppSearchForm>
            <el-form :inline="true" :model="modelQuery" label-width="88px">
              <el-form-item label="提供方">
                <el-select v-model="modelQuery.providerId" placeholder="全部" clearable>
                  <el-option v-for="item in providerOptions" :key="item.id" :label="item.providerName" :value="item.id" />
                </el-select>
              </el-form-item>
              <el-form-item label="模型编码">
                <el-input v-model="modelQuery.modelCode" placeholder="按模型编码搜索" clearable />
              </el-form-item>
              <el-form-item label="启用状态">
                <el-select v-model="modelQuery.enabled" placeholder="全部" clearable>
                  <el-option label="启用" :value="true" />
                  <el-option label="禁用" :value="false" />
                </el-select>
              </el-form-item>
            </el-form>
            <template #actions>
              <el-button type="primary" @click="loadModels">查询</el-button>
              <el-button @click="resetModelQuery">重置</el-button>
            </template>
          </AppSearchForm>

          <AppTable
            :data="modelTableData"
            :loading="modelLoading"
            :total="modelPagination.total"
            :current="modelPagination.current"
            :size="modelPagination.size"
            @page-change="handleModelPageChange"
          >
            <el-table-column prop="providerName" label="提供方名称" min-width="160" />
            <el-table-column prop="modelCode" label="模型编码" min-width="180" />
            <el-table-column prop="modelName" label="模型名称" min-width="160" />
            <el-table-column prop="modelType" label="模型类型" min-width="120" />
            <el-table-column prop="contextWindow" label="上下文窗口" min-width="120" />
            <el-table-column prop="maxOutputTokens" label="最大输出 Token" min-width="140" />
            <el-table-column label="启用状态" min-width="100">
              <template #default="{ row }">
                <StatusTag :status="row.enabled" variant="enable" />
              </template>
            </el-table-column>
            <el-table-column prop="createdAt" label="创建时间" min-width="180" />
          </AppTable>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <el-dialog v-model="providerDialogVisible" title="新建模型提供方" width="620px" destroy-on-close>
      <el-form ref="providerFormRef" :model="providerForm" :rules="providerRules" label-width="120px">
        <el-form-item label="渠道编码" prop="providerCode"><el-input v-model="providerForm.providerCode" /></el-form-item>
        <el-form-item label="渠道名称" prop="providerName"><el-input v-model="providerForm.providerName" /></el-form-item>
        <el-form-item label="渠道类型" prop="providerType"><el-input v-model="providerForm.providerType" /></el-form-item>
        <el-form-item label="Base URL" prop="baseUrl"><el-input v-model="providerForm.baseUrl" /></el-form-item>
        <el-form-item label="API Key" prop="apiKey"><el-input v-model="providerForm.apiKey" type="password" show-password /></el-form-item>
        <el-form-item label="超时时间" prop="timeoutMs"><el-input-number v-model="providerForm.timeoutMs" :min="1000" class="full-width" /></el-form-item>
        <el-form-item label="启用状态" prop="enabled"><el-switch v-model="providerForm.enabled" /></el-form-item>
        <el-form-item label="备注" prop="remark"><el-input v-model="providerForm.remark" type="textarea" :rows="3" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="providerDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="providerSubmitting" @click="submitProvider">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="modelDialogVisible" title="新建模型定义" width="620px" destroy-on-close>
      <el-form ref="modelFormRef" :model="modelForm" :rules="modelRules" label-width="120px">
        <el-form-item label="提供方" prop="providerId">
          <el-select v-model="modelForm.providerId" class="full-width" placeholder="请选择提供方">
            <el-option v-for="item in providerOptions" :key="item.id" :label="item.providerName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="模型编码" prop="modelCode"><el-input v-model="modelForm.modelCode" /></el-form-item>
        <el-form-item label="模型名称" prop="modelName"><el-input v-model="modelForm.modelName" /></el-form-item>
        <el-form-item label="模型类型" prop="modelType"><el-input v-model="modelForm.modelType" /></el-form-item>
        <el-form-item label="上下文窗口" prop="contextWindow"><el-input-number v-model="modelForm.contextWindow" :min="1" class="full-width" /></el-form-item>
        <el-form-item label="最大输出 Token" prop="maxOutputTokens"><el-input-number v-model="modelForm.maxOutputTokens" :min="0" class="full-width" /></el-form-item>
        <el-form-item label="启用状态" prop="enabled"><el-switch v-model="modelForm.enabled" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="modelDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="modelSubmitting" @click="submitModel">确定</el-button>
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
import { createModel, createProvider, fetchModelList, fetchProviderList } from '@/api/provider';
import type {
  ModelCreateRequest,
  ModelPageQuery,
  ModelVO,
  ProviderCreateRequest,
  ProviderPageQuery,
  ProviderVO,
} from '@/types/provider';

const activeTab = ref<'providers' | 'models'>('providers');

const providerLoading = ref(false);
const providerSubmitting = ref(false);
const providerDialogVisible = ref(false);
const providerTableData = ref<ProviderVO[]>([]);
const providerOptions = ref<ProviderVO[]>([]);
const providerFormRef = ref<FormInstance>();
const providerQuery = reactive<ProviderPageQuery>({ providerName: '', enabled: undefined, current: 1, size: 10 });
const providerPagination = reactive({ current: 1, size: 10, total: 0 });
const providerForm = reactive<ProviderCreateRequest>({
  providerCode: '',
  providerName: '',
  providerType: '',
  baseUrl: '',
  apiKey: '',
  timeoutMs: 120000,
  enabled: true,
  remark: '',
});

const providerRules: FormRules<ProviderCreateRequest> = {
  providerCode: [{ required: true, message: '请输入渠道编码', trigger: 'blur' }],
  providerName: [{ required: true, message: '请输入渠道名称', trigger: 'blur' }],
  providerType: [{ required: true, message: '请输入渠道类型', trigger: 'blur' }],
  baseUrl: [{ required: true, message: '请输入 Base URL', trigger: 'blur' }],
  apiKey: [{ required: true, message: '请输入 API Key', trigger: 'blur' }],
  timeoutMs: [{ required: true, message: '请输入超时时间', trigger: 'change' }],
};

const modelLoading = ref(false);
const modelSubmitting = ref(false);
const modelDialogVisible = ref(false);
const modelTableData = ref<ModelVO[]>([]);
const modelFormRef = ref<FormInstance>();
const modelQuery = reactive<ModelPageQuery>({ providerId: undefined, modelCode: '', enabled: undefined, current: 1, size: 10 });
const modelPagination = reactive({ current: 1, size: 10, total: 0 });
const modelForm = reactive<ModelCreateRequest>({
  providerId: 1,
  modelCode: '',
  modelName: '',
  modelType: '',
  contextWindow: 128000,
  maxOutputTokens: 8192,
  enabled: true,
});

const modelRules: FormRules<ModelCreateRequest> = {
  providerId: [{ required: true, message: '请选择提供方', trigger: 'change' }],
  modelCode: [{ required: true, message: '请输入模型编码', trigger: 'blur' }],
  modelName: [{ required: true, message: '请输入模型名称', trigger: 'blur' }],
  modelType: [{ required: true, message: '请输入模型类型', trigger: 'blur' }],
};

async function loadProviderOptions() {
  const response = await fetchProviderList({ current: 1, size: 100 });
  providerOptions.value = response.records;
}

async function loadProviders() {
  try {
    providerLoading.value = true;
    const response = await fetchProviderList(providerQuery);
    providerTableData.value = response.records;
    providerPagination.current = response.current;
    providerPagination.size = response.size;
    providerPagination.total = response.total;
  } finally {
    providerLoading.value = false;
  }
}

async function loadModels() {
  try {
    modelLoading.value = true;
    const response = await fetchModelList(modelQuery);
    modelTableData.value = response.records;
    modelPagination.current = response.current;
    modelPagination.size = response.size;
    modelPagination.total = response.total;
  } finally {
    modelLoading.value = false;
  }
}

function handleProviderPageChange(payload: { current: number; size: number }) {
  providerQuery.current = payload.current;
  providerQuery.size = payload.size;
  loadProviders();
}

function handleModelPageChange(payload: { current: number; size: number }) {
  modelQuery.current = payload.current;
  modelQuery.size = payload.size;
  loadModels();
}

function resetProviderQuery() {
  providerQuery.providerName = '';
  providerQuery.enabled = undefined;
  providerQuery.current = 1;
  providerQuery.size = 10;
  loadProviders();
}

function resetModelQuery() {
  modelQuery.providerId = undefined;
  modelQuery.modelCode = '';
  modelQuery.enabled = undefined;
  modelQuery.current = 1;
  modelQuery.size = 10;
  loadModels();
}

async function submitProvider() {
  const valid = await providerFormRef.value?.validate().catch(() => false);
  if (!valid) return;
  try {
    providerSubmitting.value = true;
    await createProvider(providerForm);
    providerDialogVisible.value = false;
    ElMessage.success('提供方创建成功');
    loadProviders();
    loadProviderOptions();
  } finally {
    providerSubmitting.value = false;
  }
}

async function submitModel() {
  const valid = await modelFormRef.value?.validate().catch(() => false);
  if (!valid) return;
  try {
    modelSubmitting.value = true;
    await createModel(modelForm);
    modelDialogVisible.value = false;
    ElMessage.success('模型定义创建成功');
    loadModels();
  } finally {
    modelSubmitting.value = false;
  }
}

onMounted(async () => {
  await loadProviderOptions();
  await Promise.all([loadProviders(), loadModels()]);
});
</script>

<style scoped lang="scss">
.page-actions {
  display: flex;
  gap: 12px;
}
</style>
