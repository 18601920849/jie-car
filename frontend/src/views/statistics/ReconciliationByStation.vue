<template>
  <div>
    <el-card style="margin-bottom: 20px">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>对账单-按站点</span>
          <div>
            <el-select v-model="selectedRoute" placeholder="选择路线" filterable style="width: 200px; margin-right: 10px">
              <el-option v-for="r in routeList" :key="r.routeName" :label="r.routeName" :value="r.routeName" />
            </el-select>
            <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" value-format="YYYY-MM-DD" style="margin-right: 10px" />
            <el-button type="primary" @click="loadData">查询</el-button>
            <el-button type="success" @click="handleExport">导出Excel</el-button>
          </div>
        </div>
      </template>

      <el-descriptions :column="4" border style="margin-bottom: 20px">
        <el-descriptions-item label="对账单位">{{ data.counterparty }}</el-descriptions-item>
        <el-descriptions-item label="账单期限">{{ data.startDate }} 至 {{ data.endDate }}</el-descriptions-item>
        <el-descriptions-item label="发车数量总计">{{ data.totalTrips }}</el-descriptions-item>
        <el-descriptions-item label="运费总额">{{ freightTotal }}</el-descriptions-item>
        <el-descriptions-item label="开支总计">{{ kaiZhiTotal }}</el-descriptions-item>
        <el-descriptions-item label="其他费用总计">{{ otherExpTotal }}</el-descriptions-item>
        <el-descriptions-item label="支付总额"></el-descriptions-item>
        <el-descriptions-item label="欠款总额"></el-descriptions-item>
      </el-descriptions>
    </el-card>

    <el-row :gutter="20">
      <el-col :span="12">
        <el-card>
          <template #header>收入明细</template>
          <el-table :data="data.incomeDetails || []" border stripe>
            <el-table-column prop="detailDate" label="日期" width="100" />
            <el-table-column prop="origin" label="发货地点" />
            <el-table-column prop="destination" label="收货地点" />
            <el-table-column prop="quantity" label="数量" width="60" />
            <el-table-column prop="unit" label="单位" width="50" />
            <el-table-column prop="unitPrice" label="单价" width="80" />
            <el-table-column prop="freight" label="金额" width="80" />
            <el-table-column prop="remark" label="备注" />
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card style="margin-bottom: 20px">
          <template #header>开支明细</template>
          <el-table :data="data.expenseKaiZhiList || []" border stripe>
            <el-table-column prop="paymentDate" label="收付款日期" width="100" />
            <el-table-column prop="paymentType" label="款项类型" />
            <el-table-column prop="amount" label="金额" width="100" />
            <el-table-column prop="summary" label="摘要" />
          </el-table>
        </el-card>
        <el-card>
          <template #header>其他支出明细</template>
          <el-table :data="data.expenseOtherList || []" border stripe>
            <el-table-column prop="paymentDate" label="收付款日期" width="100" />
            <el-table-column prop="paymentType" label="款项类型" />
            <el-table-column prop="amount" label="金额" width="100" />
            <el-table-column prop="summary" label="摘要" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { getReconciliationByStation, getAllRoutes } from '../../api/statistics'

const routeList = ref([])
const selectedRoute = ref('')
const dateRange = ref([])
const data = reactive({
  counterparty: '',
  startDate: '',
  endDate: '',
  totalTrips: 0,
  totalFreight: 0,
  totalExpense: 0,
  outstanding: 0,
  incomeDetails: [],
  expenseDetails: [],
  expenseKaiZhiList: [],
  expenseOtherList: []
})

const kaiZhiTotal = computed(() => {
  return (data.expenseKaiZhiList || []).reduce((sum, e) => sum + (Number(e.amount) || 0), 0)
})

const otherExpTotal = computed(() => {
  return (data.expenseOtherList || []).reduce((sum, e) => sum + (Number(e.amount) || 0), 0)
})

const freightTotal = computed(() => {
  return (data.incomeDetails || []).reduce((sum, e) => sum + (Number(e.freight) || 0), 0)
})

const loadRoutes = async () => {
  try {
    const res = await getAllRoutes()
    routeList.value = res.data || []
  } catch (e) {
    routeList.value = []
  }
}

const loadData = async () => {
  if (!selectedRoute.value) return
  try {
    const route = routeList.value.find(r => r.routeName === selectedRoute.value)
    if (!route) return
    const params = { origin: route.origin, destination: route.destination }
    if (dateRange.value && dateRange.value.length === 2) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }
    const res = await getReconciliationByStation(params)
    Object.assign(data, res.data)
  } catch (e) {
    // ignore
  }
}

const handleExport = () => {
  if (selectedRoute.value) {
    const route = routeList.value.find(r => r.routeName === selectedRoute.value)
    if (route) {
      const params = new URLSearchParams({ origin: route.origin, destination: route.destination })
      if (dateRange.value && dateRange.value.length === 2) {
        params.append('startDate', dateRange.value[0])
        params.append('endDate', dateRange.value[1])
      }
      window.open(`/api/export/reconciliation/station?${params.toString()}`)
    }
  }
}

onMounted(() => {
  loadRoutes()
})
</script>
