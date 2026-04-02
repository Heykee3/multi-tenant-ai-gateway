<template>
  <el-tag :type="tagType" round>{{ tagLabel }}</el-tag>
</template>

<script setup lang="ts">
import { computed } from 'vue';

type StatusVariant =
  | 'enable'
  | 'request'
  | 'warning'
  | 'billing'
  | 'task'
  | 'upload'
  | 'audit';

const props = withDefaults(
  defineProps<{
    status?: string | number | boolean | null;
    variant?: StatusVariant;
  }>(),
  {
    status: null,
    variant: 'enable',
  },
);

const statusMaps: Record<StatusVariant, Record<string, { label: string; type: string }>> = {
  enable: {
    '1': { label: '启用', type: 'success' },
    '0': { label: '禁用', type: 'info' },
    true: { label: '启用', type: 'success' },
    false: { label: '禁用', type: 'info' },
  },
  request: {
    SUCCESS: { label: '成功', type: 'success' },
    FAILED: { label: '失败', type: 'danger' },
    PENDING: { label: '处理中', type: 'warning' },
  },
  warning: {
    NORMAL: { label: '正常', type: 'success' },
    WARNING: { label: '预警', type: 'warning' },
    CRITICAL: { label: '严重', type: 'danger' },
  },
  billing: {
    PAID: { label: '已支付', type: 'success' },
    UNPAID: { label: '待支付', type: 'warning' },
    PARTIAL: { label: '部分支付', type: 'info' },
    SUCCESS: { label: '成功', type: 'success' },
  },
  task: {
    SUCCESS: { label: '成功', type: 'success' },
    FAILED: { label: '失败', type: 'danger' },
    PENDING: { label: '待处理', type: 'warning' },
    RUNNING: { label: '运行中', type: 'primary' },
  },
  upload: {
    SUCCESS: { label: '成功', type: 'success' },
    FAILED: { label: '失败', type: 'danger' },
    PENDING: { label: '处理中', type: 'warning' },
  },
  audit: {
    SUCCESS: { label: '成功', type: 'success' },
    FAILED: { label: '失败', type: 'danger' },
  },
};

const currentState = computed(() => {
  const map = statusMaps[props.variant];
  return map[String(props.status)] ?? { label: String(props.status ?? '-'), type: 'info' };
});

const tagLabel = computed(() => currentState.value.label);
const tagType = computed(() => currentState.value.type as '' | 'success' | 'info' | 'warning' | 'danger' | 'primary');
</script>
