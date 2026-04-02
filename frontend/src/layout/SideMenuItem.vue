<template>
  <el-sub-menu v-if="visibleChildren.length" :index="currentPath">
    <template #title>{{ route.meta?.title }}</template>
    <SideMenuItem
      v-for="child in visibleChildren"
      :key="child.name || child.path"
      :route="child"
      :parent-path="currentPath"
    />
  </el-sub-menu>
  <el-menu-item v-else :index="currentPath">
    <span>{{ route.meta?.title }}</span>
  </el-menu-item>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import type { RouteRecordRaw } from 'vue-router';

const props = defineProps<{
  route: RouteRecordRaw;
  parentPath?: string;
}>();

function resolvePath(parentPath: string, childPath: string) {
  if (childPath.startsWith('/')) {
    return childPath;
  }
  const prefix = parentPath ? parentPath.replace(/\/$/, '') : '';
  return `${prefix}/${childPath}`.replace(/\/+/g, '/');
}

const currentPath = computed(() => resolvePath(props.parentPath || '', props.route.path));
const visibleChildren = computed(
  () => props.route.children?.filter((item) => !item.meta?.hidden) ?? [],
);
</script>
