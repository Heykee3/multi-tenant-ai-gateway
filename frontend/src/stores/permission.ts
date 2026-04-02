import { computed, ref } from 'vue';
import { defineStore } from 'pinia';
import type { RouteRecordRaw } from 'vue-router';

import type { MenuItem } from '@/types/auth';

import { buildDynamicRoutes, getFirstRoutePath } from '@/router/route-builder';

import { useUserStore } from './user';

export const usePermissionStore = defineStore('permission', () => {
  const dynamicRoutes = ref<RouteRecordRaw[]>([]);
  const isRoutesReady = ref(false);

  const homePath = computed(() => getFirstRoutePath(dynamicRoutes.value));

  function buildRoutes(menus: MenuItem[]) {
    dynamicRoutes.value = buildDynamicRoutes(menus);
    isRoutesReady.value = true;
    return dynamicRoutes.value;
  }

  function reset() {
    dynamicRoutes.value = [];
    isRoutesReady.value = false;
  }

  function hasPermission(required?: string | string[]) {
    if (!required) {
      return true;
    }
    const userStore = useUserStore();
    const permissionList = userStore.permissions;
    if (Array.isArray(required)) {
      return required.some((item) => permissionList.includes(item));
    }
    return permissionList.includes(required);
  }

  return {
    dynamicRoutes,
    isRoutesReady,
    homePath,
    buildRoutes,
    reset,
    hasPermission,
  };
});
