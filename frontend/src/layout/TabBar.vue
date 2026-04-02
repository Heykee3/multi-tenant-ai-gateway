<template>
  <div class="tab-bar">
    <el-tag
      v-for="tab in tabs"
      :key="tab.path"
      :closable="tab.path !== '/dashboard'"
      :effect="tab.path === route.path ? 'dark' : 'plain'"
      round
      class="tab-bar__item"
      @click="router.push(tab.path)"
      @close="closeTab(tab.path)"
    >
      {{ tab.title }}
    </el-tag>
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';

const route = useRoute();
const router = useRouter();

const tabs = ref<{ path: string; title: string }[]>([
  { path: '/dashboard', title: '工作台' },
]);

watch(
  () => route.fullPath,
  () => {
    const title = String(route.meta.title || route.name || route.path);
    if (!tabs.value.some((item) => item.path === route.path) && route.path !== '/login') {
      tabs.value.push({
        path: route.path,
        title,
      });
    }
  },
  {
    immediate: true,
  },
);

function closeTab(path: string) {
  tabs.value = tabs.value.filter((item) => item.path !== path);
  if (route.path === path) {
    const fallback = tabs.value[tabs.value.length - 1];
    router.push(fallback?.path || '/dashboard');
  }
}
</script>

<style scoped lang="scss">
.tab-bar {
  display: flex;
  gap: 10px;
  padding: 12px 24px;
  border-bottom: 1px solid rgba(215, 224, 234, 0.7);
  background: rgba(255, 255, 255, 0.72);
  overflow-x: auto;

  &__item {
    cursor: pointer;
  }
}
</style>
