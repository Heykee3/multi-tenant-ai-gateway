<template>
  <div ref="chartRef" class="chart-container" :style="{ height }" />
</template>

<script setup lang="ts">
import * as echarts from 'echarts';
import type { EChartsOption, EChartsType } from 'echarts';
import { onBeforeUnmount, onMounted, ref, watch } from 'vue';

const props = withDefaults(
  defineProps<{
    option: EChartsOption;
    height?: string;
  }>(),
  {
    height: '320px',
  },
);

const chartRef = ref<HTMLDivElement>();
let chart: EChartsType | null = null;

function renderChart() {
  if (!chartRef.value) {
    return;
  }

  if (!chart) {
    chart = echarts.init(chartRef.value);
  }

  chart.setOption(props.option, true);
}

function resizeChart() {
  chart?.resize();
}

watch(
  () => props.option,
  () => renderChart(),
  {
    deep: true,
  },
);

onMounted(() => {
  renderChart();
  window.addEventListener('resize', resizeChart);
});

onBeforeUnmount(() => {
  window.removeEventListener('resize', resizeChart);
  chart?.dispose();
  chart = null;
});
</script>

<style scoped>
.chart-container {
  width: 100%;
}
</style>
