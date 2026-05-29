<template>
  <div>
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>汇总表</span>
          <div>
            <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" value-format="YYYY-MM-DD" style="margin-right: 10px" />
            <el-button type="primary" @click="loadData">查询</el-button>
            <el-button type="success" @click="handleExport">导出Excel</el-button>
          </div>
        </div>
      </template>
      <el-table :data="tableData" border stripe style="width: 100%" show-summary :summary-method="getSummaries">
        <el-table-column prop="detailDate" label="日期" width="120" />
        <el-table-column prop="driverName" label="姓名" width="120" />
        <el-table-column prop="totalTrips" label="车数" width="100" />
        <el-table-column prop="unitPrice" label="运费" width="100" />
        <el-table-column prop="totalFreight" label="金额" width="120" />
        <el-table-column prop="remark" label="备注" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getSummary } from '../../api/statistics'

const dateRange = ref([])
const tableData = ref([])

const loadData = async () => {
  try {
    const params = {}
    if (dateRange.value && dateRange.value.length === 2) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }
    const res = await getSummary(params)
    tableData.value = res.data || []
  } catch (e) {
    tableData.value = []
  }
}

const getSummaries = ({ columns, data }) => {
  const sums = []
  columns.forEach((column, index) => {
    if (index === 0) {
      sums[index] = '合计'
      return
    }
    if (column.property === 'totalTrips' || column.property === 'totalFreight') {
      const values = data.map(item => Number(item[column.property]))
      sums[index] = values.reduce((prev, curr) => prev + curr, 0)
    } else {
      sums[index] = ''
    }
  })
  return sums
}

const handleExport = () => {
  const params = {}
  if (dateRange.value && dateRange.value.length === 2) {
    params.startDate = dateRange.value[0]
    params.endDate = dateRange.value[1]
  }
  window.open('/api/export/summary?' + new URLSearchParams(params).toString())
}

onMounted(() => {
  loadData()
})
</script>
