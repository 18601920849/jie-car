import request from '../utils/request'

export function importExcel(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/api/import/excel', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}
