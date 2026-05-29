import request from '../utils/request'

export function getDetailPage(params) {
  return request.get('/api/details', { params })
}

export function getDetailById(id) {
  return request.get(`/api/details/${id}`)
}

export function saveDetail(data) {
  return request.post('/api/details', data)
}

export function updateDetail(id, data) {
  return request.put(`/api/details/${id}`, data)
}

export function deleteDetail(id) {
  return request.delete(`/api/details/${id}`)
}
