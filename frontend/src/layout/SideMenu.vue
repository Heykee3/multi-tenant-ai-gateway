<template>
  <el-menu
    :default-active="activeMenu"
    class="side-menu"
    background-color="transparent"
    text-color="#c8d4df"
    active-text-color="#ffffff"
    router
  >
    <SideMenuItem
      v-for="route in visibleRoutes"
      :key="route.name || route.path"
      :route="route"
    />
  </el-menu>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import { useRoute } from 'vue-router';

import { usePermissionStore } from '@/stores/permission';

import SideMenuItem from './SideMenuItem.vue';

const route = useRoute();
const permissionStore = usePermissionStore();

const visibleRoutes = computed(() =>
  permissionStore.dynamicRoutes.filter((item) => !item.meta?.hidden),
);

const activeMenu = computed(
  () => (route.meta.activeMenu as string | undefined) || route.path,
);
</script>

<style scoped lang="scss">
.side-menu {
  border-right: none;
}

:deep(.el-menu-item),
:deep(.el-sub-menu__title) {
  height: 46px;
  border-radius: 12px;
  margin-bottom: 6px;
}

:deep(.el-menu-item.is-active),
:deep(.el-sub-menu .el-menu-item.is-active) {
  background: linear-gradient(135deg, rgba(13, 124, 102, 0.95), rgba(15, 93, 122, 0.95));
}
</style>
