<template>
  <el-container style="height: 100vh">
    <el-aside width="220px" style="background-color: #304156">
      <div style="height: 60px; display: flex; align-items: center; justify-content: center; color: #fff; font-size: 18px; font-weight: bold;">
        运输管理系统
      </div>
      <el-menu
        :default-active="activeMenu"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
        router
      >
        <el-menu-item index="/detail">
          <el-icon><Document /></el-icon>
          <span>明细录入</span>
        </el-menu-item>

        <el-sub-menu index="statistics">
          <template #title>
            <el-icon><DataAnalysis /></el-icon>
            <span>数据统计</span>
          </template>
          <el-menu-item index="/statistics/summary">汇总表</el-menu-item>
          <el-menu-item index="/statistics/daily">每日收支</el-menu-item>
          <el-menu-item index="/statistics/reconciliation/driver">对账单-按司机</el-menu-item>
          <el-menu-item index="/statistics/reconciliation/plate">对账单-按车牌</el-menu-item>
          <el-menu-item index="/statistics/reconciliation/station">对账单-按站点</el-menu-item>
          <el-menu-item index="/statistics/reconciliation/date">对账单-按日期</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="master">
          <template #title>
            <el-icon><Setting /></el-icon>
            <span>基础数据</span>
          </template>
          <el-menu-item index="/master/drivers">司机管理</el-menu-item>
          <el-menu-item index="/master/plates">车牌管理</el-menu-item>
          <el-menu-item index="/master/stations">站点管理</el-menu-item>
        </el-sub-menu>

        <el-menu-item index="/import">
          <el-icon><Upload /></el-icon>
          <span>数据导入</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header style="background-color: #fff; border-bottom: 1px solid #e6e6e6; display: flex; align-items: center; font-size: 16px; font-weight: bold;">
        {{ currentTitle }}
      </el-header>
      <el-main style="background-color: #f0f2f5; padding: 20px;">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()

const activeMenu = computed(() => route.path)
const currentTitle = computed(() => route.meta.title || '运输管理系统')
</script>

<style scoped>
.el-menu {
  border-right: none;
}
</style>
