<template>
  <div class="login-page">
    <div class="login-page__hero">
      <div class="login-page__hero-card">
        <div class="login-page__eyebrow">Enterprise AI Gateway</div>
        <h1>多租户 AI 接入与计费平台</h1>
        <p>统一管理租户、应用、API Key、用量、账单和文件任务。</p>
        <ul class="login-page__feature-list">
          <li>动态菜单与按钮级权限控制</li>
          <li>平台端与租户端统一后台</li>
          <li>支持真实后端联调与 mock 切换</li>
        </ul>
      </div>
    </div>
    <div class="login-page__panel">
      <el-card class="panel-card login-card" shadow="never">
        <div class="login-card__header">
          <h2>账号登录</h2>
          <p>输入账号、密码和租户编码后进入管理台。</p>
        </div>
        <el-form
          ref="formRef"
          :model="formState"
          :rules="rules"
          label-position="top"
          @keyup.enter="handleSubmit"
        >
          <el-form-item label="用户名" prop="username">
            <el-input v-model="formState.username" placeholder="请输入用户名" />
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input
              v-model="formState.password"
              type="password"
              show-password
              placeholder="请输入密码"
            />
          </el-form-item>
          <el-form-item label="租户编码" prop="tenantCode">
            <el-input v-model="formState.tenantCode" placeholder="请输入租户编码" />
          </el-form-item>
          <el-form-item>
            <el-button class="full-width" type="primary" :loading="submitting" @click="handleSubmit">
              登录并进入控制台
            </el-button>
          </el-form-item>
        </el-form>
        <el-divider />
        <div class="login-card__accounts">
          <div class="login-card__accounts-title">默认联调账号</div>
          <div v-for="account in accounts" :key="account.username" class="login-card__account">
            <div>
              <strong>{{ account.username }}</strong>
              <span>{{ account.remark }}</span>
            </div>
            <el-button link type="primary" @click="fillAccount(account.username, account.password)">
              快速填充
            </el-button>
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue';
import type { FormInstance, FormRules } from 'element-plus';
import { ElMessage } from 'element-plus';
import { useRoute, useRouter } from 'vue-router';

import { resetDynamicRoutesFromRouter } from '@/router/runtime';
import type { LoginRequest } from '@/types/auth';
import { useAuthStore } from '@/stores/auth';
import { usePermissionStore } from '@/stores/permission';
import { useUserStore } from '@/stores/user';

const router = useRouter();
const route = useRoute();
const authStore = useAuthStore();
const userStore = useUserStore();
const permissionStore = usePermissionStore();

const formRef = ref<FormInstance>();
const submitting = ref(false);

const formState = reactive<LoginRequest>({
  username: 'tenant_admin',
  password: 'Admin@123456',
  tenantCode: 'demo-tenant',
});

const rules: FormRules<LoginRequest> = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  tenantCode: [{ required: true, message: '请输入租户编码', trigger: 'blur' }],
};

const accounts = [
  { username: 'platform_admin', password: 'Admin@123456', remark: '平台管理员' },
  { username: 'tenant_admin', password: 'Admin@123456', remark: '租户管理员' },
  { username: 'tenant_dev', password: 'Dev@123456', remark: '租户开发者' },
  { username: 'tenant_finance', password: 'Finance@123456', remark: '租户财务' },
];

function fillAccount(username: string, password: string) {
  formState.username = username;
  formState.password = password;
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false);
  if (!valid) {
    return;
  }

  try {
    submitting.value = true;
    userStore.clearProfile();
    permissionStore.reset();
    resetDynamicRoutesFromRouter(router);
    await authStore.loginAction(formState);
    ElMessage.success('登录成功');
    await router.replace((route.query.redirect as string) || '/dashboard');
  } finally {
    submitting.value = false;
  }
}
</script>

<style scoped lang="scss">
.login-page {
  display: grid;
  grid-template-columns: minmax(0, 1.1fr) minmax(420px, 520px);
  min-height: 100vh;

  &__hero {
    display: grid;
    place-items: center;
    padding: 48px;
  }

  &__hero-card {
    width: min(620px, 100%);
    padding: 42px;
    border-radius: 28px;
    background:
      linear-gradient(160deg, rgba(8, 56, 76, 0.96), rgba(13, 124, 102, 0.88)),
      linear-gradient(120deg, rgba(255, 255, 255, 0.16), transparent);
    color: #ffffff;
    box-shadow: 0 30px 70px rgba(8, 45, 71, 0.24);

    h1 {
      margin: 16px 0 12px;
      font-size: 42px;
      line-height: 1.15;
    }

    p {
      margin: 0;
      color: rgba(255, 255, 255, 0.84);
      font-size: 16px;
      line-height: 1.7;
    }
  }

  &__eyebrow {
    color: rgba(255, 255, 255, 0.72);
    font-size: 13px;
    letter-spacing: 0.08em;
    text-transform: uppercase;
  }

  &__feature-list {
    margin: 28px 0 0;
    padding-left: 18px;
    line-height: 2;
    color: rgba(255, 255, 255, 0.82);
  }

  &__panel {
    display: grid;
    place-items: center;
    padding: 40px 32px;
    background: rgba(255, 255, 255, 0.6);
    backdrop-filter: blur(12px);
  }
}

.login-card {
  width: min(100%, 460px);

  &__header {
    margin-bottom: 12px;

    h2 {
      margin: 0;
      font-size: 28px;
    }

    p {
      margin: 8px 0 0;
      color: var(--app-color-text-secondary);
    }
  }

  &__accounts-title {
    margin-bottom: 10px;
    font-weight: 600;
  }

  &__account {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 12px;
    padding: 10px 0;
    border-bottom: 1px dashed rgba(215, 224, 234, 0.9);

    &:last-child {
      border-bottom: none;
      padding-bottom: 0;
    }

    strong {
      display: block;
      margin-bottom: 4px;
    }

    span {
      color: var(--app-color-text-secondary);
      font-size: 12px;
    }
  }
}

@media (max-width: 1080px) {
  .login-page {
    grid-template-columns: 1fr;

    &__hero {
      display: none;
    }
  }
}
</style>
