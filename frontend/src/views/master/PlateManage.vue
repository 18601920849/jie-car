<template>
  <div>
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>车牌管理</span>
          <el-button type="primary" @click="handleAdd">新增车牌</el-button>
        </div>
      </template>
      <el-table :data="tableData" border stripe>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="plateNumber" label="车牌号" />
        <el-table-column prop="driverName" label="司机" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑车牌' : '新增车牌'" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="车牌号">
          <el-input v-model="form.plateNumber" />
        </el-form-item>
        <el-form-item label="司机">
          <el-select v-model="form.driverName" placeholder="选择司机" filterable allow-create style="width: 100%">
            <el-option v-for="name in driverNames" :key="name" :label="name" :value="name" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPlates, savePlate, updatePlate, deletePlate } from '../../api/plate'
import { getDrivers } from '../../api/driver'

const tableData = ref([])
const driverNames = ref([])
const dialogVisible = ref(false)
const form = reactive({ id: null, plateNumber: '', driverName: '' })

const loadData = async () => {
  try {
    const res = await getPlates()
    tableData.value = res.data || []
  } catch (e) {
    tableData.value = []
  }
}

const loadDriverNames = async () => {
  try {
    const res = await getDrivers()
    driverNames.value = (res.data || []).map(d => d.name)
  } catch (e) {
    driverNames.value = []
  }
}

const handleAdd = () => {
  Object.assign(form, { id: null, plateNumber: '', driverName: '' })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleSave = async () => {
  try {
    if (form.id) {
      await updatePlate(form.id, form)
      ElMessage.success('修改成功')
    } else {
      await savePlate(form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (e) {
    // ignore
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定删除？', '提示', { type: 'warning' })
    await deletePlate(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e) {
    // 用户取消或请求失败
  }
}

onMounted(() => {
  loadData()
  loadDriverNames()
})
</script>
