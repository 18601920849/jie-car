<template>
  <div>
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>站点管理</span>
          <el-button type="primary" @click="handleAdd">新增站点</el-button>
        </div>
      </template>
      <el-table :data="tableData" border stripe>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="name" label="名称" />
        <el-table-column prop="origin" label="发货地点" />
        <el-table-column prop="destination" label="收货地点" />
        <el-table-column prop="routeName" label="路线名" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑站点' : '新增站点'" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="名称">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="发货地点">
          <el-input v-model="form.origin" />
        </el-form-item>
        <el-form-item label="收货地点">
          <el-input v-model="form.destination" />
        </el-form-item>
        <el-form-item label="路线名">
          <el-input v-model="form.routeName" />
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
import { getStations, saveStation, updateStation, deleteStation } from '../../api/station'

const tableData = ref([])
const dialogVisible = ref(false)
const form = reactive({ id: null, name: '', origin: '', destination: '', routeName: '' })

const loadData = async () => {
  try {
    const res = await getStations()
    tableData.value = res.data || []
  } catch (e) {
    tableData.value = []
  }
}

const handleAdd = () => {
  Object.assign(form, { id: null, name: '', origin: '', destination: '', routeName: '' })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleSave = async () => {
  try {
    if (form.id) {
      await updateStation(form.id, form)
      ElMessage.success('修改成功')
    } else {
      await saveStation(form)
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
    await deleteStation(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e) {
    // 用户取消或请求失败
  }
}

onMounted(() => {
  loadData()
})
</script>
