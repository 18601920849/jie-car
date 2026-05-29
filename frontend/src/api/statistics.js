import request from '../utils/request'

export function getSummary(params) {
  return request.get('/api/statistics/summary', { params })
}

export function getDailyIncomeExpense(params) {
  return request.get('/api/statistics/daily-income-expense', { params })
}

export function getReconciliationByDriver(params) {
  return request.get('/api/statistics/reconciliation/driver', { params })
}

export function getReconciliationByPlate(params) {
  return request.get('/api/statistics/reconciliation/plate', { params })
}

export function getReconciliationByStation(params) {
  return request.get('/api/statistics/reconciliation/station', { params })
}

export function getReconciliationByDate(params) {
  return request.get('/api/statistics/reconciliation/date', { params })
}

export function getAllDriverNames() {
  return request.get('/api/statistics/drivers')
}

export function getAllPlateNumbers() {
  return request.get('/api/statistics/plates')
}

export function getAllRoutes() {
  return request.get('/api/statistics/routes')
}
