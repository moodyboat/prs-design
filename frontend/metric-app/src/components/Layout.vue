<template>
  <div class="app-container">
    <el-container>
      <!-- 顶部导航栏 -->
      <el-header class="app-header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="toggleCollapse">
            <component :is="isCollapse ? 'Expand' : 'Fold'" />
          </el-icon>
          <h1 class="system-title">PRS 指标定义系统</h1>
        </div>
        <div class="header-right">
          <el-button text>
            <el-icon><User /></el-icon>
            <span>管理员</span>
          </el-button>
        </div>
      </el-header>

      <el-container>
        <!-- 左侧菜单 -->
        <el-aside :width="isCollapse ? '64px' : '240px'" class="app-aside">
          <el-menu
            :default-active="activeMenu"
            :collapse="isCollapse"
            :router="true"
            :unique-opened="true"
            background-color="#304156"
            text-color="#bfcbd9"
            active-text-color="#409EFF"
            class="app-menu"
          >
            <!-- 数据源管理 -->
            <el-sub-menu index="datasource">
              <template #title>
                <el-icon><Coin /></el-icon>
                <span>数据源管理</span>
              </template>
              <el-menu-item index="/datasource">
                <el-icon><List /></el-icon>
                <span>数据源列表</span>
              </el-menu-item>
            </el-sub-menu>

            <!-- 维度管理 -->
            <el-sub-menu index="dimension">
              <template #title>
                <el-icon><Grid /></el-icon>
                <span>维度管理</span>
              </template>
              <el-menu-item index="/dimension/table">
                <el-icon><Coin /></el-icon>
                <span>维度表定义</span>
              </el-menu-item>
              <el-menu-item index="/dimension/field">
                <el-icon><Document /></el-icon>
                <span>维度字段定义</span>
              </el-menu-item>
              <el-menu-item index="/dimension/relation">
                <el-icon><Share /></el-icon>
                <span>维度关联关系</span>
              </el-menu-item>
            </el-sub-menu>

            <!-- 事实表管理 -->
            <el-sub-menu index="facttable">
              <template #title>
                <el-icon><DataAnalysis /></el-icon>
                <span>事实表管理</span>
              </template>
              <el-menu-item index="/fact-table">
                <el-icon><Files /></el-icon>
                <span>事实表列表</span>
              </el-menu-item>
            </el-sub-menu>

            <!-- 指标定义 -->
            <el-menu-item index="/metric">
              <el-icon><Aim /></el-icon>
              <span>指标定义</span>
            </el-menu-item>

            <!-- 脚本管理 -->
            <el-sub-menu index="script">
              <template #title>
                <el-icon><DocumentCopy /></el-icon>
                <span>脚本管理</span>
              </template>
              <el-menu-item index="/script/batch-execution">
                <el-icon><VideoPlay /></el-icon>
                <span>批量执行</span>
              </el-menu-item>
              <el-menu-item index="/script">
                <el-icon><Tickets /></el-icon>
                <span>脚本列表</span>
              </el-menu-item>
              <el-menu-item index="/script/execution">
                <el-icon><List /></el-icon>
                <span>执行日志</span>
              </el-menu-item>
            </el-sub-menu>

            <!-- 指标查询 -->
            <el-sub-menu index="query">
              <template #title>
                <el-icon><Search /></el-icon>
                <span>指标查询</span>
              </template>
              <el-menu-item index="/metric-market">
                <el-icon><ShoppingCart /></el-icon>
                <span>指标超市</span>
              </el-menu-item>
              <el-menu-item index="/calc-result">
                <el-icon><TrendCharts /></el-icon>
                <span>计算结果</span>
              </el-menu-item>
            </el-sub-menu>

            <!-- 版本管理 -->
            <el-sub-menu index="version">
              <template #title>
                <el-icon><RefreshLeft /></el-icon>
                <span>版本管理</span>
              </template>
              <el-menu-item index="/version">
                <el-icon><Clock /></el-icon>
                <span>版本历史</span>
              </el-menu-item>
            </el-sub-menu>

            <!-- 系统管理 -->
            <el-sub-menu index="system">
              <template #title>
                <el-icon><Setting /></el-icon>
                <span>系统管理</span>
              </template>
              <el-menu-item index="/system/architecture">
                <el-icon><Share /></el-icon>
                <span>架构扫描</span>
              </el-menu-item>
              <el-menu-item index="/system/architecture-graph">
                <el-icon><Connection /></el-icon>
                <span>架构图</span>
              </el-menu-item>
            </el-sub-menu>
          </el-menu>
        </el-aside>

        <!-- 主内容区 -->
        <el-main class="app-main">
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRoute } from 'vue-router'
import {
  Coin,
  Grid,
  DataAnalysis,
  Aim,
  DocumentCopy,
  Search,
  RefreshLeft,
  Setting,
  List,
  Document,
  Share,
  Files,
  DataLine,
  TrendCharts,
  Tickets,
  VideoPlay,
  ShoppingCart,
  Clock,
  Connection,
  User,
  Fold,
  Expand
} from '@element-plus/icons-vue'

const route = useRoute()
const isCollapse = ref(false)

const activeMenu = computed(() => {
  return route.path
})

const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}
</script>

<style scoped>
.app-container {
  height: 100vh;
  overflow: hidden;
}

.app-container .el-container {
  height: 100%;
}

.app-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #001529;
  color: white;
  padding: 0 20px;
  height: 60px !important;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.collapse-btn {
  font-size: 20px;
  cursor: pointer;
  transition: color 0.3s;
}

.collapse-btn:hover {
  color: #1890ff;
}

.system-title {
  font-size: 18px;
  font-weight: 600;
  margin: 0;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.app-aside {
  background: #304156;
  transition: width 0.3s;
  overflow-x: hidden;
}

.app-menu {
  border: none;
  height: 100%;
}

.app-menu:not(.el-menu--collapse) {
  width: 240px;
}

.app-main {
  background: #f0f2f5;
  padding: 20px;
  overflow-y: auto;
}

:deep(.el-menu) {
  border-right: none;
}

:deep(.el-menu-item),
:deep(.el-sub-menu__title) {
  height: 50px;
  line-height: 50px;
  color: #bfcbd9 !important;
}

:deep(.el-menu-item.is-active) {
  background-color: #409EFF !important;
  color: #ffffff !important;
}

:deep(.el-menu-item:hover),
:deep(.el-sub-menu__title:hover) {
  background-color: #263445 !important;
}

:deep(.el-sub-menu .el-menu-item) {
  background-color: #1f2d3d !important;
  min-width: 240px;
}

:deep(.el-sub-menu .el-menu-item:hover) {
  background-color: #001528 !important;
}

:deep(.el-sub-menu .el-menu-item.is-active) {
  background-color: #409EFF !important;
}
</style>
