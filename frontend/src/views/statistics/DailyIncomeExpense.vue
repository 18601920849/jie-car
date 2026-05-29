<template>
  <div>
    <el-card style="margin-bottom: 20px">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>每日收支</span>
          <div>
            <el-date-picker v-model="selectedDate" type="date" value-format="YYYY-MM-DD" placeholder="选择日期" style="margin-right: 10px" />
            <el-button type="primary" @click="loadData">查询</el-button>
            <el-dropdown @command="handleExport">
              <el-button type="success">导出Excel</el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="income">导出收入明细</el-dropdown-item>
                  <el-dropdown-item command="expense">导出支出明细</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
      </template>

      <el-row :gutter="20" style="margin-bottom: 20px">
        <el-col :span="8">
          <el-statistic title="收入" :value="data.totalIncome || 0" :precision="2" prefix="¥" />
        </el-col>
        <el-col :span="8">
          <el-statistic title="支出" :value="data.totalExpense || 0" :precision="2" prefix="¥" />
        </el-col>
        <el-col :span="8">
          <el-statistic title="余额" :value="data.balance || 0" :precision="2" prefix="¥" />
        </el-col>
      </el-row>
    </el-card>

    <el-row :gutter="20">
      <el-col :span="12">
        <el-card>
          <template #header>收入明细</template>
          <el-table :data="data.incomeList || []" border stripe>
            <el-table-column prop="detailDate" label="日期" width="100" />
            <el-table-column prop="origin" label="发货地点" />
            <el-table-column prop="destination" label="收货地点" />
            <el-table-column prop="quantity" label="数量" width="60" />
            <el-table-column prop="unit" label="单位" width="50" />
            <el-table-column prop="unitPrice" label="单价" width="80" />
            <el-table-column prop="freight" label="运费" width="80" />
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
import { ref, reactive, onMounted } from 'vue'
import { getDailyIncomeExpense } from '../../api/statistics'

const selectedDate = ref('')
const data = reactive({
  totalIncome: 0,
  totalExpense: 0,
  balance: 0,
  incomeList: [],
  expenseList: [],
  expenseKaiZhiList: [],
  expenseOtherList: []
})

const loadData = async () => {
  if (!selectedDate.value) return
  try {
    const res = await getDailyIncomeExpense({ date: selectedDate.value })
    Object.assign(data, res.data)
  } catch (e) {
    Object.assign(data, { totalIncome: 0, totalExpense: 0, balance: 0, incomeList: [], expenseList: [], expenseKaiZhiList: [], expenseOtherList: [] })
  }
}

const handleExport = (type) => {
  if (selectedDate.value) {
    if (type === 'income') {
      window.open(`/api/export/daily/${selectedDate.value}`)
    } else {
      window.open(`/api/export/daily/expense/${selectedDate.value}`)
    }
  }
}

onMounted(() => {
  selectedDate.value = new Date().toISOString().split('T')[0]
  loadData()
})
</script>
