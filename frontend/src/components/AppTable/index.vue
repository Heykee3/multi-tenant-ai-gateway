<template>
  <el-card class="panel-card table-panel" shadow="never">
    <div v-if="$slots.toolbar" class="table-panel__toolbar">
      <slot name="toolbar" />
    </div>
    <el-table
      :data="data"
      :loading="loading"
      border
      stripe
      class="full-width"
      v-bind="$attrs"
    >
      <slot />
    </el-table>
    <div v-if="showPagination" class="table-panel__footer">
      <el-pagination
        background
        layout="total, sizes, prev, pager, next, jumper"
        :current-page="current"
        :page-size="size"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        @current-change="handleCurrentChange"
        @size-change="handleSizeChange"
      />
    </div>
  </el-card>
</template>

<script setup lang="ts">
const props = withDefaults(
  defineProps<{
    data: unknown[];
    loading?: boolean;
    total?: number;
    current?: number;
    size?: number;
    showPagination?: boolean;
  }>(),
  {
    loading: false,
    total: 0,
    current: 1,
    size: 10,
    showPagination: true,
  },
);

const emit = defineEmits<{
  (event: 'page-change', payload: { current: number; size: number }): void;
}>();

function handleCurrentChange(current: number) {
  emit('page-change', {
    current,
    size: props.size,
  });
}

function handleSizeChange(size: number) {
  emit('page-change', {
    current: 1,
    size,
  });
}
</script>

<style scoped lang="scss">
.table-panel {
  &__toolbar {
    display: flex;
    justify-content: space-between;
    gap: 12px;
    margin-bottom: 14px;
  }

  &__footer {
    display: flex;
    justify-content: flex-end;
    margin-top: 18px;
  }
}
</style>
