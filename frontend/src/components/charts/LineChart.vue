<template>
  <BaseChart :option="option" :height="height" />
</template>

<script setup lang="ts">
import type { EChartsOption } from 'echarts';

import BaseChart from './BaseChart.vue';

defineProps<{
  option: EChartsOption;
  height?: string;
}>();
</script>
