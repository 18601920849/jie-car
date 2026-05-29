import request from '../utils/request'

export function getDrivers() {
  return request.get('/api/drivers')
}

export function getDriverById(id) {
  return request.get(`/api/drivers/${id}`)
}

export function saveDriver(data) {
  return request.post('/api/drivers', data)
}

export function updateDriver(id, data) {
  return request.put(`/api/drivers/${id}`, data)
}

export function deleteDriver(id) {
  return request.delete(`/api/drivers/${id}`)
}
