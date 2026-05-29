import request from '../utils/request'

export function getStations() {
  return request.get('/api/stations')
}

export function getStationById(id) {
  return request.get(`/api/stations/${id}`)
}

export function saveStation(data) {
  return request.post('/api/stations', data)
}

export function updateStation(id, data) {
  return request.put(`/api/stations/${id}`, data)
}

export function deleteStation(id) {
  return request.delete(`/api/stations/${id}`)
}
