<template>
  <el-card class="panel-card metric-card" shadow="never">
    <div class="metric-card__label">{{ label }}</div>
    <div class="metric-card__value mono">{{ value }}</div>
    <div class="metric-card__footer">
      <span>{{ description }}</span>
      <slot />
    </div>
  </el-card>
</template>

<script setup lang="ts">
defineProps<{
  label: string;
  value: string;
  description?: string;
}>();
</script>

<style scoped lang="scss">
.metric-card {
  min-height: 132px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;

  &__label {
    color: var(--app-color-text-secondary);
    font-size: 13px;
  }

  &__value {
    margin: 12px 0 18px;
    font-size: 30px;
    font-weight: 700;
    color: var(--app-color-primary);
  }

  &__footer {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 12px;
    color: var(--app-color-text-secondary);
    font-size: 12px;
  }
}
</style>
