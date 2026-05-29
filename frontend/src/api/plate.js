import request from '../utils/request'

export function getPlates() {
  return request.get('/api/plates')
}

export function getPlateById(id) {
  return request.get(`/api/plates/${id}`)
}

export function savePlate(data) {
  return request.post('/api/plates', data)
}

export function updatePlate(id, data) {
  return request.put(`/api/plates/${id}`, data)
}

export function deletePlate(id) {
  return request.delete(`/api/plates/${id}`)
}
