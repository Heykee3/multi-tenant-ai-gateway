<template>
  <div class="page-container">
    <div class="page-header">
      <div>
        <h2 class="page-title">平台端价格策略管理</h2>
        <p class="page-description">维护模型计费策略，严格保持与接口字段一致。</p>
      </div>
      <el-button v-permission="'platform:pricing:create'" type="primary" @click="dialogVisible = true">
        新建价格策略
      </el-button>
    </div>

    <AppSearchForm>
      <el-form :inline="true" :model="queryState" label-width="88px">
        <el-form-item label="提供方">
          <el-select v-model="queryState.providerId" placeholder="全部" clearable>
            <el-option v-for="item in providerOptions" :key="item.id" :label="item.providerName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="模型编码">
          <el-input v-model="queryState.modelCode" placeholder="按模型编码搜索" clearable />
        </el-form-item>
        <el-form-item label="启用状态">
          <el-select v-model="queryState.enabled" placeholder="全部" clearable>
            <el-option label="启用" :value="true" />
            <el-option label="禁用" :value="false" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #actions>
        <el-button type="primary" @click="loadPricing">查询</el-button>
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
      <el-table-column prop="providerName" label="提供方名称" min-width="160" />
      <el-table-column prop="modelCode" label="模型编码" min-width="180" />
      <el-table-column prop="billingType" label="计费类型" min-width="120" />
      <el-table-column prop="currency" label="币种" min-width="100" />
      <el-table-column prop="inputPricePer1k" label="输入单价" min-width="120" />
      <el-table-column prop="outputPricePer1k" label="输出单价" min-width="120" />
      <el-table-column prop="requestPrice" label="请求单价" min-width="120" />
      <el-table-column prop="filePrice" label="文件单价" min-width="120" />
      <el-table-column prop="effectiveFrom" label="生效时间" min-width="180" />
      <el-table-column label="状态" min-width="100">
        <template #default="{ row }">
          <StatusTag :status="row.enabled" variant="enable" />
        </template>
      </el-table-column>
    </AppTable>

    <el-dialog v-model="dialogVisible" title="新建价格策略" width="680px" destroy-on-close>
      <el-form ref="formRef" :model="formState" :rules="rules" label-width="120px">
        <el-form-item label="提供方" prop="providerId">
          <el-select v-model="formState.providerId" class="full-width">
            <el-option v-for="item in providerOptions" :key="item.id" :label="item.providerName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="模型编码" prop="modelCode"><el-input v-model="formState.modelCode" /></el-form-item>
        <el-form-item label="计费类型" prop="billingType"><el-input v-model="formState.billingType" /></el-form-item>
        <el-form-item label="币种" prop="currency"><el-input v-model="formState.currency" /></el-form-item>
        <el-form-item label="输入单价" prop="inputPricePer1k"><el-input-number v-model="formState.inputPricePer1k" :min="0" :precision="4" class="full-width" /></el-form-item>
        <el-form-item label="输出单价" prop="outputPricePer1k"><el-input-number v-model="formState.outputPricePer1k" :min="0" :precision="4" class="full-width" /></el-form-item>
        <el-form-item label="请求单价" prop="requestPrice"><el-input-number v-model="formState.requestPrice" :min="0" :precision="4" class="full-width" /></el-form-item>
        <el-form-item label="文件单价" prop="filePrice"><el-input-number v-model="formState.filePrice" :min="0" :precision="4" class="full-width" /></el-form-item>
        <el-form-item label="生效开始" prop="effectiveFrom"><el-date-picker v-model="formState.effectiveFrom" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" class="full-width" /></el-form-item>
        <el-form-item label="生效结束" prop="effectiveTo"><el-date-picker v-model="formState.effectiveTo" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" class="full-width" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitCreate">确定</el-button>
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
import { createPricing, fetchPricingList } from '@/api/pricing';
import { fetchProviderList } from '@/api/provider';
import type { PricingCreateRequest, PricingPageQuery, PricingVO } from '@/types/pricing';
import type { ProviderVO } from '@/types/provider';

const loading = ref(false);
const submitting = ref(false);
const dialogVisible = ref(false);
const formRef = ref<FormInstance>();
const tableData = ref<PricingVO[]>([]);
const providerOptions = ref<ProviderVO[]>([]);

const queryState = reactive<PricingPageQuery>({ providerId: undefined, modelCode: '', enabled: undefined, current: 1, size: 10 });
const pagination = reactive({ current: 1, size: 10, total: 0 });
const formState = reactive<PricingCreateRequest>({
  providerId: 1,
  modelCode: '',
  billingType: '',
  currency: 'CNY',
  inputPricePer1k: 0,
  outputPricePer1k: 0,
  requestPrice: 0,
  filePrice: 0,
  effectiveFrom: '',
  effectiveTo: '',
});

const rules: FormRules<PricingCreateRequest> = {
  providerId: [{ required: true, message: '请选择提供方', trigger: 'change' }],
  modelCode: [{ required: true, message: '请输入模型编码', trigger: 'blur' }],
  billingType: [{ required: true, message: '请输入计费类型', trigger: 'blur' }],
  currency: [{ required: true, message: '请输入币种', trigger: 'blur' }],
  effectiveFrom: [{ required: true, message: '请选择生效开始时间', trigger: 'change' }],
};

async function loadProviderOptions() {
  const response = await fetchProviderList({ current: 1, size: 100 });
  providerOptions.value = response.records;
}

async function loadPricing() {
  try {
    loading.value = true;
    const response = await fetchPricingList(queryState);
    tableData.value = response.records;
    pagination.current = response.current;
    pagination.size = response.size;
    pagination.total = response.total;
  } finally {
    loading.value = false;
  }
}

function resetQuery() {
  queryState.providerId = undefined;
  queryState.modelCode = '';
  queryState.enabled = undefined;
  queryState.current = 1;
  queryState.size = 10;
  loadPricing();
}

function handlePageChange(payload: { current: number; size: number }) {
  queryState.current = payload.current;
  queryState.size = payload.size;
  loadPricing();
}

async function submitCreate() {
  const valid = await formRef.value?.validate().catch(() => false);
  if (!valid) return;
  try {
    submitting.value = true;
    await createPricing(formState);
    ElMessage.success('价格策略创建成功');
    dialogVisible.value = false;
    loadPricing();
  } finally {
    submitting.value = false;
  }
}

onMounted(async () => {
  await loadProviderOptions();
  await loadPricing();
});
</script>
