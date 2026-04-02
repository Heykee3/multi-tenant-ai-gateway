<template>
  <div class="page-container">
    <div class="page-header">
      <div>
        <h2 class="page-title">租户端成员管理</h2>
        <p class="page-description">管理成员账号并分配角色。</p>
      </div>
      <el-button v-permission="'tenant:user:create'" type="primary" @click="dialogVisible = true">
        新建成员
      </el-button>
    </div>

    <AppSearchForm>
      <el-form :inline="true" :model="queryState" label-width="88px">
        <el-form-item label="关键字">
          <el-input v-model="queryState.keyword" placeholder="用户名、昵称或邮箱" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryState.status" placeholder="全部" clearable>
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #actions>
        <el-button type="primary" @click="loadUsers">查询</el-button>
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
      <el-table-column prop="username" label="用户名" min-width="140" />
      <el-table-column prop="nickname" label="昵称" min-width="140" />
      <el-table-column prop="phone" label="手机号" min-width="140" />
      <el-table-column prop="email" label="邮箱" min-width="200" />
      <el-table-column label="状态" min-width="100">
        <template #default="{ row }">
          <StatusTag :status="row.status" variant="enable" />
        </template>
      </el-table-column>
      <el-table-column label="角色" min-width="180">
        <template #default="{ row }">{{ row.roles.join('、') }}</template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" min-width="180" />
    </AppTable>

    <el-dialog v-model="dialogVisible" title="新建成员" width="620px" destroy-on-close>
      <el-form ref="formRef" :model="formState" :rules="rules" label-width="110px">
        <el-form-item label="用户名" prop="username"><el-input v-model="formState.username" /></el-form-item>
        <el-form-item label="密码" prop="password"><el-input v-model="formState.password" type="password" show-password /></el-form-item>
        <el-form-item label="昵称" prop="nickname"><el-input v-model="formState.nickname" /></el-form-item>
        <el-form-item label="手机号" prop="phone"><el-input v-model="formState.phone" /></el-form-item>
        <el-form-item label="邮箱" prop="email"><el-input v-model="formState.email" /></el-form-item>
        <el-form-item label="角色" prop="roleIds">
          <el-select v-model="formState.roleIds" multiple class="full-width">
            <el-option v-for="item in roleOptions" :key="item.id" :label="item.roleName" :value="item.id" />
          </el-select>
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
import { ElMessage } from 'element-plus';

import AppSearchForm from '@/components/AppSearchForm/index.vue';
import AppTable from '@/components/AppTable/index.vue';
import StatusTag from '@/components/StatusTag/index.vue';
import { createTenantUser, fetchTenantRoleList, fetchTenantUserList } from '@/api/user';
import type { RoleVO, TenantUserCreateRequest, TenantUserQuery, TenantUserVO } from '@/types/user';

const loading = ref(false);
const submitting = ref(false);
const dialogVisible = ref(false);
const formRef = ref<FormInstance>();
const tableData = ref<TenantUserVO[]>([]);
const roleOptions = ref<RoleVO[]>([]);

const queryState = reactive<TenantUserQuery>({
  keyword: '',
  status: undefined,
  current: 1,
  size: 10,
});

const pagination = reactive({ current: 1, size: 10, total: 0 });
const formState = reactive<TenantUserCreateRequest>({
  username: '',
  password: '',
  nickname: '',
  phone: '',
  email: '',
  roleIds: [],
});

const rules: FormRules<TenantUserCreateRequest> = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入合法邮箱', trigger: 'blur' },
  ],
  roleIds: [{ required: true, message: '请选择角色', trigger: 'change' }],
};

async function loadOptions() {
  roleOptions.value = await fetchTenantRoleList();
}

async function loadUsers() {
  try {
    loading.value = true;
    const response = await fetchTenantUserList(queryState);
    tableData.value = response.records;
    pagination.current = response.current;
    pagination.size = response.size;
    pagination.total = response.total;
  } finally {
    loading.value = false;
  }
}

function resetQuery() {
  queryState.keyword = '';
  queryState.status = undefined;
  queryState.current = 1;
  queryState.size = 10;
  loadUsers();
}

function handlePageChange(payload: { current: number; size: number }) {
  queryState.current = payload.current;
  queryState.size = payload.size;
  loadUsers();
}

async function submitCreate() {
  const valid = await formRef.value?.validate().catch(() => false);
  if (!valid) return;
  try {
    submitting.value = true;
    await createTenantUser(formState);
    ElMessage.success('成员创建成功');
    dialogVisible.value = false;
    loadUsers();
  } finally {
    submitting.value = false;
  }
}

onMounted(async () => {
  await loadOptions();
  await loadUsers();
});
</script>
