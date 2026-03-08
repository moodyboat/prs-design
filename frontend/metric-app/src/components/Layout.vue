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
            class="app-menu"
          >
            <!-- 数据管理 -->
            <el-sub-menu index="data">
              <template #title>
                <el-icon><Coin /></el-icon>
                <span>数据管理</span>
              </template>
              <el-menu-item index="/datasource">
                <el-icon><List /></el-icon>
                <span>数据源接入</span>
              </el-menu-item>
              <el-menu-item index="/dimension/table">
                <el-icon><Grid /></el-icon>
                <span>维度表接入</span>
              </el-menu-item>
              <el-menu-item index="/fact-table">
                <el-icon><DataAnalysis /></el-icon>
                <span>事实表接入</span>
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
              <el-menu-item index="/style-config">
                <el-icon><EditPen /></el-icon>
                <span>样式配置</span>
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
  User,
  Fold,
  Expand,
  Setting,
  EditPen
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
  background: var(--header-bg-color);
  color: var(--header-text-color);
  padding: 0 20px;
  height: 60px !important;
  border-bottom: 1px solid var(--header-border-color);
}

.header-left {
  display: flex;
  align-items: center;
  gap: var(--el-spacing-md, 16px);
}

.collapse-btn {
  font-size: var(--header-icon-size, 20px);
  cursor: pointer;
  transition: color 0.3s;
}

.collapse-btn:hover {
  color: var(--el-color-primary);
}

.system-title {
  font-size: var(--header-title-size, 18px);
  font-weight: 700;
  margin: 0;
  color: #ffffff;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.1);
  letter-spacing: 0.5px;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}

.header-right {
  display: flex;
  align-items: center;
  gap: var(--el-spacing-md);
}

.app-aside {
  background: var(--sidebar-bg-color);
  transition: width 0.3s;
  overflow-x: hidden;
}

/* 确保侧边栏容器也是深色背景 */
:deep(.el-aside) {
  background-color: var(--sidebar-bg-color) !important;
}

.app-menu {
  border: none;
  height: 100%;
  background-color: var(--sidebar-bg-color);
}

.app-menu:not(.el-menu--collapse) {
  width: 240px;
}

.app-main {
  background: var(--el-bg-color-page);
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
  background-color: var(--sidebar-hover-bg) !important;
  color: var(--sidebar-text-color) !important;
}

:deep(.el-menu-item.is-active) {
  background-color: var(--sidebar-active-bg) !important;
  color: var(--sidebar-active-text-color) !important;
}

:deep(.el-menu-item:hover),
:deep(.el-sub-menu__title:hover) {
  background-color: var(--sidebar-hover-bg-highlight) !important;
}

:deep(.el-sub-menu .el-menu-item) {
  background-color: var(--submenu-bg-color) !important;
  color: var(--submenu-text-color) !important;
  min-width: 240px;
}

:deep(.el-sub-menu .el-menu-item:hover) {
  background-color: var(--submenu-hover-bg) !important;
}

:deep(.el-sub-menu .el-menu-item.is-active) {
  background-color: var(--sidebar-active-bg) !important;
}
</style>
