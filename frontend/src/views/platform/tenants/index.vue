<template>
  <div class="page-container">
    <div class="page-header">
      <div>
        <h2 class="page-title">平台端租户管理</h2>
        <p class="page-description">按接口契约维护租户列表、配额和启停状态。</p>
      </div>
      <el-button v-permission="'platform:tenant:create'" type="primary" @click="openCreateDialog">
        新建租户
      </el-button>
    </div>

    <AppSearchForm>
      <el-form :inline="true" :model="queryState" label-width="88px">
        <el-form-item label="租户名称">
          <el-input v-model="queryState.tenantName" placeholder="按租户名称搜索" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryState.status" placeholder="全部" clearable>
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #actions>
        <el-button type="primary" @click="loadTenants">查询</el-button>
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
      <el-table-column prop="tenantCode" label="租户编码" min-width="160" />
      <el-table-column prop="tenantName" label="租户名称" min-width="180" />
      <el-table-column prop="contactName" label="联系人" min-width="120" />
      <el-table-column label="联系方式" min-width="220">
        <template #default="{ row }">
          <div>{{ row.contactPhone }}</div>
          <div class="contact-email">{{ row.contactEmail }}</div>
        </template>
      </el-table-column>
      <el-table-column prop="defaultDailyQuota" label="默认额度" min-width="140">
        <template #default="{ row }">{{ formatNumber(row.defaultDailyQuota) }}</template>
      </el-table-column>
      <el-table-column label="状态" min-width="100">
        <template #default="{ row }">
          <StatusTag :status="row.status" variant="enable" />
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" min-width="180" />
      <el-table-column label="操作" fixed="right" width="140">
        <template #default="{ row }">
          <el-button
            v-permission="'platform:tenant:update'"
            link
            type="primary"
            @click="toggleStatus(row)"
          >
            {{ row.status === 1 ? '禁用' : '启用' }}
          </el-button>
        </template>
      </el-table-column>
    </AppTable>

    <el-dialog v-model="dialogVisible" title="新建租户" width="620px" destroy-on-close>
      <el-form ref="formRef" :model="formState" :rules="rules" label-width="110px">
        <el-form-item label="租户编码" prop="tenantCode">
          <el-input v-model="formState.tenantCode" placeholder="例如 demo-tenant" />
        </el-form-item>
        <el-form-item label="租户名称" prop="tenantName">
          <el-input v-model="formState.tenantName" placeholder="请输入租户名称" />
        </el-form-item>
        <el-form-item label="联系人" prop="contactName">
          <el-input v-model="formState.contactName" placeholder="请输入联系人" />
        </el-form-item>
        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="formState.contactPhone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="联系邮箱" prop="contactEmail">
          <el-input v-model="formState.contactEmail" placeholder="请输入联系邮箱" />
        </el-form-item>
        <el-form-item label="默认额度" prop="defaultDailyQuota">
          <el-input-number v-model="formState.defaultDailyQuota" :min="0" :step="1000" class="full-width" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="formState.remark" type="textarea" :rows="3" placeholder="请输入备注" />
        </el-form-item>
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
import { ElMessage, ElMessageBox } from 'element-plus';

import AppSearchForm from '@/components/AppSearchForm/index.vue';
import AppTable from '@/components/AppTable/index.vue';
import StatusTag from '@/components/StatusTag/index.vue';
import { createTenant, fetchTenantList, updateTenantStatus } from '@/api/tenant';
import type { TenantCreateRequest, TenantPageQuery, TenantVO } from '@/types/tenant';
import { formatNumber } from '@/utils/formatter';

const loading = ref(false);
const submitting = ref(false);
const dialogVisible = ref(false);
const tableData = ref<TenantVO[]>([]);
const formRef = ref<FormInstance>();

const queryState = reactive<TenantPageQuery>({
  tenantName: '',
  status: undefined,
  current: 1,
  size: 10,
});

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0,
});

const initialFormState = (): TenantCreateRequest => ({
  tenantCode: '',
  tenantName: '',
  contactName: '',
  contactPhone: '',
  contactEmail: '',
  defaultDailyQuota: 0,
  remark: '',
});

const formState = reactive<TenantCreateRequest>(initialFormState());

const rules: FormRules<TenantCreateRequest> = {
  tenantCode: [{ required: true, message: '请输入租户编码', trigger: 'blur' }],
  tenantName: [{ required: true, message: '请输入租户名称', trigger: 'blur' }],
  contactName: [{ required: true, message: '请输入联系人', trigger: 'blur' }],
  contactPhone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }],
  contactEmail: [
    { required: true, message: '请输入联系邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入合法邮箱', trigger: 'blur' },
  ],
  defaultDailyQuota: [{ required: true, message: '请输入默认额度', trigger: 'change' }],
};

async function loadTenants() {
  try {
    loading.value = true;
    const response = await fetchTenantList(queryState);
    tableData.value = response.records;
    pagination.current = response.current;
    pagination.size = response.size;
    pagination.total = response.total;
  } finally {
    loading.value = false;
  }
}

function resetQuery() {
  queryState.tenantName = '';
  queryState.status = undefined;
  queryState.current = 1;
  queryState.size = 10;
  loadTenants();
}

function handlePageChange(payload: { current: number; size: number }) {
  queryState.current = payload.current;
  queryState.size = payload.size;
  loadTenants();
}

function openCreateDialog() {
  Object.assign(formState, initialFormState());
  dialogVisible.value = true;
}

async function submitCreate() {
  const valid = await formRef.value?.validate().catch(() => false);
  if (!valid) return;

  try {
    submitting.value = true;
    await createTenant(formState);
    ElMessage.success('租户创建成功');
    dialogVisible.value = false;
    loadTenants();
  } finally {
    submitting.value = false;
  }
}

async function toggleStatus(row: TenantVO) {
  await ElMessageBox.confirm(
    `确认要${row.status === 1 ? '禁用' : '启用'}租户 ${row.tenantName} 吗？`,
    '状态变更',
    { type: 'warning' },
  );
  await updateTenantStatus(row.id, row.status === 1 ? 0 : 1);
  ElMessage.success('状态更新成功');
  loadTenants();
}

onMounted(loadTenants);
</script>

<style scoped lang="scss">
.contact-email {
  margin-top: 4px;
  color: var(--app-color-text-secondary);
  font-size: 12px;
}
</style>
