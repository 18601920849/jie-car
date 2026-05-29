<template>
  <div>
    <el-card>
      <template #header>
        <span>Excel数据导入</span>
      </template>
      <el-alert title="导入说明" type="info" :closable="false" style="margin-bottom: 20px">
        <template #default>
          <p>1. 请选择Excel文件（.xlsx格式）</p>
          <p>2. 系统将自动读取"明细表"sheet中的数据</p>
          <p>3. 日期列将自动从Excel序列号转换为日期格式</p>
          <p>4. 导入前请确保数据格式正确</p>
        </template>
      </el-alert>

      <div style="margin-bottom: 20px; text-align: center">
        <el-button type="success" @click="downloadTemplate">
          下载导入模板
        </el-button>
      </div>

      <el-upload
        ref="uploadRef"
        :auto-upload="false"
        :limit="1"
        accept=".xlsx,.xls"
        :on-change="handleFileChange"
        :on-exceed="handleExceed"
        drag
      >
        <el-icon class="el-icon--upload"><Upload /></el-icon>
        <div class="el-upload__text">
          将文件拖到此处，或<em>点击上传</em>
        </div>
        <template #tip>
          <div class="el-upload__tip">只能上传 xlsx/xls 文件</div>
        </template>
      </el-upload>

      <div style="margin-top: 20px; text-align: center">
        <el-button type="primary" :loading="loading" :disabled="!selectedFile" @click="handleImport">
          开始导入
        </el-button>
      </div>

      <div v-if="importResult !== null" style="margin-top: 20px">
        <el-result
          :icon="importResult >= 0 ? 'success' : 'error'"
          :title="importResult >= 0 ? `导入成功，共导入 ${importResult} 条记录` : '导入失败'"
          :sub-title="importResult >= 0 ? '数据已成功导入到系统中' : errorMsg"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { importExcel } from '../../api/importExport'

const uploadRef = ref(null)
const selectedFile = ref(null)
const loading = ref(false)
const importResult = ref(null)
const errorMsg = ref('')

const handleFileChange = (file) => {
  selectedFile.value = file.raw
  importResult.value = null
}

const handleExceed = () => {
  ElMessage.warning('只能上传一个文件，请先移除已选文件')
}

const downloadTemplate = () => {
  window.open('/api/export/template')
}

const handleImport = async () => {
  if (!selectedFile.value) {
    ElMessage.warning('请先选择文件')
    return
  }

  loading.value = true
  importResult.value = null
  errorMsg.value = ''

  try {
    const res = await importExcel(selectedFile.value)
    importResult.value = res.data
    ElMessage.success(`导入成功，共导入 ${res.data} 条记录`)
  } catch (e) {
    importResult.value = -1
    errorMsg.value = e.message || '导入失败，请检查文件格式'
  } finally {
    loading.value = false
  }
}
</script>
