import { createRouter, createWebHistory } from 'vue-router'
import MainLayout from '../views/layout/MainLayout.vue'

const routes = [
  {
    path: '/',
    component: MainLayout,
    redirect: '/detail',
    children: [
      {
        path: 'detail',
        name: 'DetailEntry',
        component: () => import('../views/detail/DetailEntry.vue'),
        meta: { title: '明细录入' }
      },
      {
        path: 'statistics/summary',
        name: 'SummaryView',
        component: () => import('../views/statistics/SummaryView.vue'),
        meta: { title: '汇总表' }
      },
      {
        path: 'statistics/daily',
        name: 'DailyIncomeExpense',
        component: () => import('../views/statistics/DailyIncomeExpense.vue'),
        meta: { title: '每日收支' }
      },
      {
        path: 'statistics/reconciliation/driver',
        name: 'ReconciliationByDriver',
        component: () => import('../views/statistics/ReconciliationByDriver.vue'),
        meta: { title: '对账单-按司机' }
      },
      {
        path: 'statistics/reconciliation/plate',
        name: 'ReconciliationByPlate',
        component: () => import('../views/statistics/ReconciliationByPlate.vue'),
        meta: { title: '对账单-按车牌' }
      },
      {
        path: 'statistics/reconciliation/station',
        name: 'ReconciliationByStation',
        component: () => import('../views/statistics/ReconciliationByStation.vue'),
        meta: { title: '对账单-按站点' }
      },
      {
        path: 'statistics/reconciliation/date',
        name: 'ReconciliationByDate',
        component: () => import('../views/statistics/ReconciliationByDate.vue'),
        meta: { title: '对账单-按日期' }
      },
      {
        path: 'master/drivers',
        name: 'DriverManage',
        component: () => import('../views/master/DriverManage.vue'),
        meta: { title: '司机管理' }
      },
      {
        path: 'master/plates',
        name: 'PlateManage',
        component: () => import('../views/master/PlateManage.vue'),
        meta: { title: '车牌管理' }
      },
      {
        path: 'master/stations',
        name: 'StationManage',
        component: () => import('../views/master/StationManage.vue'),
        meta: { title: '站点管理' }
      },
      {
        path: 'import',
        name: 'ExcelImport',
        component: () => import('../views/import/ExcelImport.vue'),
        meta: { title: '数据导入' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
