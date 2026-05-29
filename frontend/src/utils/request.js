import axios from 'axios'
import { ElMessage } from 'element-plus'

const request = axios.create({
  baseURL: '',
  timeout: 60000
})

request.interceptors.response.use(
  response => {
    // 二进制响应（文件下载）直接返回
    if (response.config.responseType === 'blob') {
      return response
    }
    const res = response.data
    // 后端返回 Result 包装格式：{ code, message, data }
    if (res && typeof res === 'object' && 'code' in res) {
      if (res.code === 200) {
        return res
      }
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    // 非标准格式直接返回
    return res
  },
  error => {
    const msg = error.response?.data?.message || error.message || '网络错误'
    ElMessage.error(msg)
    return Promise.reject(error)
  }
)

export default request
