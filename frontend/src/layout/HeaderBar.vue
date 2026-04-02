<template>
  <header class="header-bar">
    <div>
      <div class="header-bar__eyebrow">{{ appTitle }}</div>
      <h1 class="header-bar__title">{{ currentTitle }}</h1>
    </div>
    <div class="header-bar__actions">
      <div class="header-bar__tenant" v-if="tenantStore.currentTenant">
        <span class="text-secondary">当前租户</span>
        <strong>{{ tenantStore.currentTenant.tenantName }}</strong>
      </div>
      <el-dropdown @command="handleCommand">
        <div class="header-bar__user">
          <div class="header-bar__user-name">
            {{ userStore.userInfo?.nickname || userStore.userInfo?.username }}
          </div>
          <div class="header-bar__user-role">
            {{ (userStore.userInfo?.roles || []).join(' / ') }}
          </div>
        </div>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="logout">退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </header>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';

import { resetDynamicRoutesFromRouter } from '@/router/runtime';
import { useAuthStore } from '@/stores/auth';
import { usePermissionStore } from '@/stores/permission';
import { useTenantStore } from '@/stores/tenant';
import { useUserStore } from '@/stores/user';

const route = useRoute();
const router = useRouter();
const authStore = useAuthStore();
const userStore = useUserStore();
const permissionStore = usePermissionStore();
const tenantStore = useTenantStore();

const appTitle = computed(() => import.meta.env.VITE_APP_TITLE || 'AI Gateway SaaS');
const currentTitle = computed(() => route.meta.title || '控制台');

async function handleCommand(command: string) {
  if (command !== 'logout') {
    return;
  }

  await authStore.logoutAction();
  userStore.clearProfile();
  permissionStore.reset();
  resetDynamicRoutesFromRouter(router);
  await router.replace('/login');
}
</script>

<style scoped lang="scss">
.header-bar {
  height: var(--app-header-height);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  background: rgba(255, 255, 255, 0.92);
  border-bottom: 1px solid rgba(215, 224, 234, 0.7);
  backdrop-filter: blur(12px);

  &__eyebrow {
    color: var(--app-color-text-secondary);
    font-size: 12px;
    letter-spacing: 0.08em;
    text-transform: uppercase;
  }

  &__title {
    margin: 6px 0 0;
    font-size: 22px;
  }

  &__actions {
    display: flex;
    align-items: center;
    gap: 18px;
  }

  &__tenant {
    display: flex;
    flex-direction: column;
    align-items: flex-end;
    gap: 2px;
    font-size: 12px;
  }

  &__user {
    min-width: 168px;
    padding: 8px 12px;
    border-radius: 14px;
    background: #f5f9fc;
    cursor: pointer;
  }

  &__user-name {
    font-weight: 600;
  }

  &__user-role {
    margin-top: 4px;
    color: var(--app-color-text-secondary);
    font-size: 12px;
  }
}
</style>
