<template>
  <div class="page-container">
    <div class="page-header">
      <div>
        <h2 class="page-title">租户端账单中心</h2>
        <p class="page-description">查看月账单、余额、账务流水和充值记录。</p>
      </div>
    </div>

    <el-card class="panel-card" shadow="never">
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="月账单" name="bills">
          <AppSearchForm>
            <el-form :inline="true" :model="billQuery" label-width="88px">
              <el-form-item label="账单月份">
                <el-input v-model="billQuery.billingMonth" placeholder="例如 2026-03" clearable />
              </el-form-item>
              <el-form-item label="状态">
                <el-select v-model="billQuery.status" placeholder="全部" clearable>
                  <el-option label="已支付" value="PAID" />
                  <el-option label="待支付" value="UNPAID" />
                </el-select>
              </el-form-item>
            </el-form>
            <template #actions>
              <el-button type="primary" @click="loadBills">查询</el-button>
              <el-button @click="resetBillQuery">重置</el-button>
            </template>
          </AppSearchForm>

          <AppTable
            :data="billTableData"
            :loading="loading"
            :total="billPagination.total"
            :current="billPagination.current"
            :size="billPagination.size"
            @page-change="handleBillPageChange"
          >
            <el-table-column prop="billingMonth" label="账单月份" min-width="120" />
            <el-table-column prop="requestCount" label="请求数" min-width="100" />
            <el-table-column prop="totalTokens" label="总 token" min-width="120" />
            <el-table-column prop="totalAmount" label="总金额" min-width="110" />
            <el-table-column prop="discountAmount" label="优惠金额" min-width="110" />
            <el-table-column prop="payableAmount" label="应付金额" min-width="110" />
            <el-table-column prop="paidAmount" label="已付金额" min-width="110" />
            <el-table-column label="状态" min-width="100">
              <template #default="{ row }">
                <StatusTag :status="row.status" variant="billing" />
              </template>
            </el-table-column>
            <el-table-column prop="createdAt" label="生成时间" min-width="180" />
            <el-table-column label="操作" width="100">
              <template #default="{ row }">
                <el-button link type="primary" @click="openBillDetail(row.id)">详情</el-button>
              </template>
            </el-table-column>
          </AppTable>
        </el-tab-pane>

        <el-tab-pane label="账户明细" name="account">
          <div class="billing-metrics">
            <MetricCard label="可用余额" :value="formatMoney(balance.availableAmount)" description="当前可用金额" />
            <MetricCard label="冻结金额" :value="formatMoney(balance.frozenAmount)" description="待结算冻结金额" />
            <MetricCard label="预警阈值" :value="formatMoney(balance.warningThreshold)" description="余额预警阈值">
              <StatusTag :status="balance.status" variant="warning" />
            </MetricCard>
          </div>

          <el-card class="panel-card" shadow="never">
            <template #header>账务流水</template>
            <el-table :data="billingRecords" border stripe class="full-width">
              <el-table-column prop="recordNo" label="流水号" min-width="160" />
              <el-table-column prop="bizType" label="业务类型" min-width="140" />
              <el-table-column prop="changeAmount" label="变动金额" min-width="120" />
              <el-table-column prop="beforeAmount" label="变动前余额" min-width="120" />
              <el-table-column prop="afterAmount" label="变动后余额" min-width="120" />
              <el-table-column label="状态" min-width="100">
                <template #default="{ row }">
                  <StatusTag :status="row.status" variant="billing" />
                </template>
              </el-table-column>
              <el-table-column prop="createdAt" label="创建时间" min-width="180" />
            </el-table>
          </el-card>

          <el-card class="panel-card" shadow="never">
            <template #header>充值记录</template>
            <el-table :data="recharges" border stripe class="full-width">
              <el-table-column prop="rechargeNo" label="充值单号" min-width="160" />
              <el-table-column prop="amount" label="金额" min-width="120" />
              <el-table-column prop="currency" label="币种" min-width="100" />
              <el-table-column prop="channel" label="渠道" min-width="140" />
              <el-table-column label="状态" min-width="100">
                <template #default="{ row }">
                  <StatusTag :status="row.status" variant="billing" />
                </template>
              </el-table-column>
              <el-table-column prop="createdAt" label="创建时间" min-width="180" />
            </el-table>
          </el-card>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <el-dialog v-model="detailVisible" title="月账单详情" width="520px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="账单月份">{{ detail.billingMonth }}</el-descriptions-item>
        <el-descriptions-item label="请求数">{{ detail.requestCount }}</el-descriptions-item>
        <el-descriptions-item label="总 token">{{ detail.totalTokens }}</el-descriptions-item>
        <el-descriptions-item label="总金额">{{ detail.totalAmount }}</el-descriptions-item>
        <el-descriptions-item label="优惠金额">{{ detail.discountAmount }}</el-descriptions-item>
        <el-descriptions-item label="应付金额">{{ detail.payableAmount }}</el-descriptions-item>
        <el-descriptions-item label="已付金额">{{ detail.paidAmount }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ detail.status }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';

import AppSearchForm from '@/components/AppSearchForm/index.vue';
import AppTable from '@/components/AppTable/index.vue';
import MetricCard from '@/components/MetricCard/index.vue';
import StatusTag from '@/components/StatusTag/index.vue';
import { fetchBalanceInfo, fetchBillDetail, fetchBillList, fetchBillingRecords, fetchRechargeRecords } from '@/api/billing';
import type { BalanceVO, BillingRecordVO, BillPageQuery, MonthlyBillVO, RechargeRecordVO } from '@/types/billing';
import { formatMoney } from '@/utils/formatter';

const route = useRoute();
const router = useRouter();

const activeTab = ref<'bills' | 'account'>(route.path.endsWith('/account') ? 'account' : 'bills');
const loading = ref(false);
const detailVisible = ref(false);
const billTableData = ref<MonthlyBillVO[]>([]);
const billingRecords = ref<BillingRecordVO[]>([]);
const recharges = ref<RechargeRecordVO[]>([]);

const balance = reactive<BalanceVO>({
  availableAmount: 0,
  frozenAmount: 0,
  warningThreshold: 0,
  status: 'NORMAL',
});

const billQuery = reactive<BillPageQuery>({
  billingMonth: '',
  status: '',
  current: 1,
  size: 10,
});

const billPagination = reactive({ current: 1, size: 10, total: 0 });
const detail = reactive<MonthlyBillVO>({
  id: 0,
  billingMonth: '',
  requestCount: 0,
  totalTokens: 0,
  totalAmount: 0,
  discountAmount: 0,
  payableAmount: 0,
  paidAmount: 0,
  status: '',
  createdAt: '',
});

watch(
  () => route.path,
  () => {
    activeTab.value = route.path.endsWith('/account') ? 'account' : 'bills';
  },
);

async function loadBills() {
  try {
    loading.value = true;
    const response = await fetchBillList(billQuery);
    billTableData.value = response.records;
    billPagination.current = response.current;
    billPagination.size = response.size;
    billPagination.total = response.total;
  } finally {
    loading.value = false;
  }
}

async function loadAccount() {
  const [balanceResponse, recordResponse, rechargeResponse] = await Promise.all([
    fetchBalanceInfo(),
    fetchBillingRecords(),
    fetchRechargeRecords(),
  ]);
  Object.assign(balance, balanceResponse);
  billingRecords.value = recordResponse;
  recharges.value = rechargeResponse;
}

function resetBillQuery() {
  billQuery.billingMonth = '';
  billQuery.status = '';
  billQuery.current = 1;
  billQuery.size = 10;
  loadBills();
}

function handleBillPageChange(payload: { current: number; size: number }) {
  billQuery.current = payload.current;
  billQuery.size = payload.size;
  loadBills();
}

function handleTabChange(name: string | number) {
  router.replace(name === 'account' ? '/tenant/billing/account' : '/tenant/billing/bills');
}

async function openBillDetail(id: number) {
  Object.assign(detail, await fetchBillDetail(id));
  detailVisible.value = true;
}

onMounted(async () => {
  await Promise.all([loadBills(), loadAccount()]);
});
</script>

<style scoped lang="scss">
.billing-metrics {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
  margin-bottom: 16px;
}

@media (max-width: 960px) {
  .billing-metrics {
    grid-template-columns: 1fr;
  }
}
</style>
