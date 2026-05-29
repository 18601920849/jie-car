<template>
  <div>
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>明细记录</span>
          <el-button type="primary" @click="handleAdd">新增明细</el-button>
        </div>
      </template>
      <el-form :inline="true" style="margin-bottom: 15px">
        <el-form-item label="日期">
          <el-date-picker v-model="searchDateRange" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" value-format="YYYY-MM-DD" style="width: 240px" />
        </el-form-item>
        <el-form-item label="摘要">
          <el-select v-model="searchParams.type" clearable placeholder="全部" style="width: 100px">
            <el-option label="发货" value="发货" />
            <el-option label="收货" value="收货" />
            <el-option label="维修" value="维修" />
            <el-option label="加气" value="加气" />
            <el-option label="开支" value="开支" />
          </el-select>
        </el-form-item>
        <el-form-item label="发货地">
          <el-select v-model="searchParams.origin" filterable clearable placeholder="全部" style="width: 120px">
            <el-option v-for="item in originList" :key="item" :label="item" :value="item" />
          </el-select>
        </el-form-item>
        <el-form-item label="收货地">
          <el-select v-model="searchParams.destination" filterable clearable placeholder="全部" style="width: 120px">
            <el-option v-for="item in destinationList" :key="item" :label="item" :value="item" />
          </el-select>
        </el-form-item>
        <el-form-item label="司机">
          <el-select v-model="searchParams.driverName" filterable clearable placeholder="全部" style="width: 120px">
            <el-option v-for="item in driverList" :key="item" :label="item" :value="item" />
          </el-select>
        </el-form-item>
        <el-form-item label="车牌">
          <el-select v-model="searchParams.licensePlate" filterable clearable placeholder="全部" style="width: 120px">
            <el-option v-for="item in plateList" :key="item" :label="item" :value="item" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
      <el-table :data="tableData" border stripe style="width: 100%" max-height="600">
        <el-table-column prop="detailDate" label="日期" width="100" />
        <el-table-column prop="type" label="摘要" width="70" />
        <el-table-column prop="origin" label="发货地点" width="100" />
        <el-table-column prop="destination" label="收货地点" width="100" />
        <el-table-column prop="quantity" label="数量" width="60" />
        <el-table-column prop="unit" label="单位" width="50" />
        <el-table-column prop="unitPrice" label="单价" width="80" />
        <el-table-column prop="freight" label="运费" width="80" />
        <el-table-column prop="driverName" label="司机" width="80" />
        <el-table-column prop="licensePlate" label="车牌" width="100" />
        <el-table-column prop="costUnitPrice" label="成本单价" width="80" />
        <el-table-column prop="cost" label="成本" width="80" />
        <el-table-column prop="grossProfit" label="毛利" width="80" />
        <el-table-column prop="remark" label="备注" width="100" />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        style="margin-top: 20px; justify-content: flex-end"
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[20, 50, 100]"
        layout="total, sizes, prev, pager, next"
        @size-change="loadData"
        @current-change="loadData"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑明细' : '新增明细'" width="900px" destroy-on-close>
      <el-form :model="form" label-width="100px" :rules="rules" ref="formRef">
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="日期" prop="detailDate">
              <el-date-picker v-model="form.detailDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="摘要" prop="type">
              <el-select v-model="form.type" style="width: 100%">
                <el-option label="发货" value="发货" />
                <el-option label="收货" value="收货" />
                <el-option label="维修" value="维修" />
                <el-option label="加气" value="加气" />
                <el-option label="开支" value="开支" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="发货地点">
              <el-select v-model="form.origin" filterable allow-create placeholder="选择或输入" style="width: 100%">
                <el-option v-for="item in originList" :key="item" :label="item" :value="item" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="收货地点">
              <el-select v-model="form.destination" filterable allow-create placeholder="选择或输入" style="width: 100%">
                <el-option v-for="item in destinationList" :key="item" :label="item" :value="item" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="数量">
              <el-input-number v-model="form.quantity" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="单位">
              <el-input v-model="form.unit" placeholder="车" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="单价">
              <el-input-number v-model="form.unitPrice" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="运费">
              <el-input-number :model-value="computedFreight" :precision="2" disabled style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="司机">
              <el-select v-model="form.driverName" filterable allow-create placeholder="选择或输入" style="width: 100%">
                <el-option v-for="item in driverList" :key="item" :label="item" :value="item" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="车牌">
              <el-select v-model="form.licensePlate" filterable allow-create placeholder="选择或输入" style="width: 100%">
                <el-option v-for="item in plateList" :key="item" :label="item" :value="item" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="成本单价">
              <el-input-number v-model="form.costUnitPrice" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="成本">
              <el-input-number :model-value="computedCost" :precision="2" disabled style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="毛利">
              <el-input-number :model-value="computedProfit" :precision="2" disabled style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="对方">
              <el-input v-model="form.counterparty" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="金额">
              <el-input-number v-model="form.amount" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="备注">
              <el-input v-model="form.remark" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getDetailPage, saveDetail, updateDetail, deleteDetail } from '../../api/detail'
import { getDrivers } from '../../api/driver'
import { getPlates } from '../../api/plate'
import { getStations } from '../../api/station'

const formRef = ref(null)
const dialogVisible = ref(false)
const searchDateRange = ref([])
const searchParams = reactive({
  type: '',
  origin: '',
  destination: '',
  driverName: '',
  licensePlate: ''
})

const resetSearch = () => {
  searchDateRange.value = []
  searchParams.type = ''
  searchParams.origin = ''
  searchParams.destination = ''
  searchParams.driverName = ''
  searchParams.licensePlate = ''
  loadData()
}

const driverList = ref([])
const plateList = ref([])
const originList = ref([])
const destinationList = ref([])

const loadMasterData = async () => {
  try {
    const [driverRes, plateRes, stationRes] = await Promise.all([
      getDrivers(),
      getPlates(),
      getStations()
    ])
    driverList.value = (driverRes.data || []).map(d => d.name).filter(Boolean)
    plateList.value = (plateRes.data || []).map(p => p.plateNumber).filter(Boolean)
    const stations = stationRes.data || []
    originList.value = [...new Set(stations.map(s => s.origin).filter(Boolean))]
    destinationList.value = [...new Set(stations.map(s => s.destination).filter(Boolean))]
  } catch (e) {
    // ignore
  }
}

const form = reactive({
  detailDate: '',
  type: '发货',
  origin: '',
  destination: '',
  quantity: 1,
  unit: '车',
  unitPrice: null,
  freight: null,
  driverName: '',
  licensePlate: '',
  costUnitPrice: null,
  cost: null,
  grossProfit: null,
  remark: '',
  counterparty: '',
  amount: null
})

const rules = {
  detailDate: [{ required: true, message: '请选择日期', trigger: 'change' }],
  type: [{ required: true, message: '请选择摘要', trigger: 'change' }]
}

const computedFreight = computed(() => {
  if (form.quantity && form.unitPrice) {
    return form.quantity * form.unitPrice
  }
  return null
})

const computedCost = computed(() => {
  if (form.quantity && form.costUnitPrice) {
    return form.quantity * form.costUnitPrice
  }
  return null
})

const computedProfit = computed(() => {
  const freight = computedFreight.value || 0
  const cost = computedCost.value || 0
  if (form.type === '发货') {
    return freight - cost
  }
  return -freight
})

const tableData = ref([])
const pagination = reactive({ page: 1, size: 20, total: 0 })

const loadData = async () => {
  try {
    const params = {
      page: pagination.page,
      size: pagination.size
    }
    if (searchDateRange.value && searchDateRange.value.length === 2) {
      params.startDate = searchDateRange.value[0]
      params.endDate = searchDateRange.value[1]
    }
    if (searchParams.type) params.type = searchParams.type
    if (searchParams.origin) params.origin = searchParams.origin
    if (searchParams.destination) params.destination = searchParams.destination
    if (searchParams.driverName) params.driverName = searchParams.driverName
    if (searchParams.licensePlate) params.licensePlate = searchParams.licensePlate
    const res = await getDetailPage(params)
    tableData.value = res.data.records || []
    pagination.total = res.data.total || 0
  } catch (e) {
    tableData.value = []
    pagination.total = 0
  }
}

const resetForm = () => {
  Object.assign(form, {
    id: undefined,
    detailDate: '',
    type: '发货',
    origin: '',
    destination: '',
    quantity: 1,
    unit: '车',
    unitPrice: null,
    freight: null,
    driverName: '',
    licensePlate: '',
    costUnitPrice: null,
    cost: null,
    grossProfit: null,
    remark: '',
    counterparty: '',
    amount: null
  })
}

const handleAdd = () => {
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleSave = async () => {
  try {
    await formRef.value.validate()
    const data = {
      ...form,
      freight: computedFreight.value,
      cost: computedCost.value,
      grossProfit: computedProfit.value
    }
    if (data.id) {
      await updateDetail(data.id, data)
      ElMessage.success('修改成功')
    } else {
      await saveDetail(data)
      ElMessage.success('保存成功')
    }
    dialogVisible.value = false
    resetForm()
    loadData()
  } catch (e) {
    // 表单校验失败或请求失败
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定删除该记录？', '提示', { type: 'warning' })
    await deleteDetail(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e) {
    // 用户取消或请求失败
  }
}

onMounted(() => {
  loadMasterData()
  loadData()
})
</script>
