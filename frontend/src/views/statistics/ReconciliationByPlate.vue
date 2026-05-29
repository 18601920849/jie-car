<template>
  <div>
    <el-card style="margin-bottom: 20px">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>对账单-按车牌</span>
          <div>
            <el-select v-model="selectedPlate" placeholder="选择车牌" filterable style="width: 150px; margin-right: 10px">
              <el-option v-for="p in plateList" :key="p" :label="p" :value="p" />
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
        <el-descriptions-item label="维修总额">{{ maintenanceTotal }}</el-descriptions-item>
        <el-descriptions-item label="加气总额">{{ gasTotal }}</el-descriptions-item>
        <el-descriptions-item label="开支总额">{{ kaiZhiTotal }}</el-descriptions-item>
        <el-descriptions-item label=""></el-descriptions-item>
        <el-descriptions-item label="支付总额"></el-descriptions-item>
        <el-descriptions-item label="欠款总额"></el-descriptions-item>
        <el-descriptions-item label="毛利">{{ grossProfit }}</el-descriptions-item>
        <el-descriptions-item label=""></el-descriptions-item>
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
        <el-card style="margin-bottom: 20px">
          <template #header>维修明细</template>
          <el-table :data="maintenanceList" border stripe>
            <el-table-column prop="paymentDate" label="收付款日期" width="100" />
            <el-table-column prop="paymentType" label="款项类型" />
            <el-table-column prop="amount" label="金额" width="100" />
            <el-table-column prop="summary" label="摘要" />
          </el-table>
        </el-card>
        <el-card>
          <template #header>加气明细</template>
          <el-table :data="gasList" border stripe>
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
import { getReconciliationByPlate, getAllPlateNumbers } from '../../api/statistics'

const plateList = ref([])
const selectedPlate = ref('')
const dateRange = ref([])
const data = reactive({
  counterparty: '',
  startDate: '',
  endDate: '',
  totalTrips: 0,
  totalFreight: 0,
  totalOtherCost: 0,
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

const freightTotal = computed(() => {
  return (data.incomeDetails || []).reduce((sum, e) => sum + (Number(e.freight) || 0), 0)
})

const maintenanceList = computed(() => {
  return (data.expenseOtherList || []).filter(e => e.paymentType === '维修')
})

const gasList = computed(() => {
  return (data.expenseOtherList || []).filter(e => e.paymentType === '加气')
})

const maintenanceTotal = computed(() => {
  return maintenanceList.value.reduce((sum, e) => sum + (Number(e.amount) || 0), 0)
})

const gasTotal = computed(() => {
  return gasList.value.reduce((sum, e) => sum + (Number(e.amount) || 0), 0)
})

const grossProfit = computed(() => {
  return freightTotal.value - kaiZhiTotal.value - maintenanceTotal.value - gasTotal.value
})

const loadPlates = async () => {
  try {
    const res = await getAllPlateNumbers()
    plateList.value = res.data || []
  } catch (e) {
    plateList.value = []
  }
}

const loadData = async () => {
  if (!selectedPlate.value) return
  try {
    const params = { plateNumber: selectedPlate.value }
    if (dateRange.value && dateRange.value.length === 2) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }
    const res = await getReconciliationByPlate(params)
    Object.assign(data, res.data)
  } catch (e) {
    // ignore
  }
}

const handleExport = () => {
  if (selectedPlate.value) {
    const params = new URLSearchParams({ plateNumber: selectedPlate.value })
    if (dateRange.value && dateRange.value.length === 2) {
      params.append('startDate', dateRange.value[0])
      params.append('endDate', dateRange.value[1])
    }
    window.open(`/api/export/reconciliation/plate?${params.toString()}`)
  }
}

onMounted(() => {
  loadPlates()
})
</script>
