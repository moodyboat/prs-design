<template>
  <el-container class="layout-container">
    <el-aside :width="isCollapse ? '64px' : '240px'" class="sidebar">
      <div class="logo">
        <span v-if="!isCollapse" class="logo-text">穿透式分析平台</span>
        <span v-else class="logo-icon">穿透</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :unique-opened="true"
        backgroundColor="#001529"
        textColor="rgba(255, 255, 255, 0.65)"
        activeTextColor="#fff"
        router
        class="sidebar-menu"
      >
        <el-menu-item index="/dashboard">
          <el-icon><HomeFilled /></el-icon>
          <template #title>首页</template>
        </el-menu-item>

        <el-sub-menu index="data">
          <template #title>
            <el-icon><DataLine /></el-icon>
            <span>数据管理</span>
          </template>
          <el-menu-item index="/data/sources">数据源管理</el-menu-item>
          <el-menu-item index="/metric-center/metric">指标管理</el-menu-item>
          <el-menu-item index="/metric-center/dimension">维度管理</el-menu-item>
          <el-menu-item index="/data/quality">数据质量</el-menu-item>
          <el-menu-item index="/data/organization">组织穿透</el-menu-item>
          <el-menu-item index="/data/wide-tables">数据模型</el-menu-item>
          <el-menu-item index="/data/chart-components">组件化图表库</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="rules">
          <template #title>
            <el-icon><Memo /></el-icon>
            <span>规则管理</span>
          </template>
          <el-menu-item index="/rules/management">规则管理</el-menu-item>
          <el-menu-item index="/rules/scripts">脚本与调度</el-menu-item>
          <el-menu-item index="/rules/rule-results">规则执行结果管理</el-menu-item>
          <el-menu-item index="/rules/third-party-models">第三方模型结果接入</el-menu-item>
          <el-menu-item index="/rules/intelligent-audit">智能审核规则配置</el-menu-item>
          <el-menu-item index="/rules/workflow-config">预警流程配置</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="alerts">
          <template #title>
            <el-icon><Warning /></el-icon>
            <span>消息中心</span>
          </template>
          <el-menu-item index="/alerts/dashboard">预警看板</el-menu-item>
          <el-menu-item index="/alerts/workbench">预警工作台</el-menu-item>
          <el-menu-item index="/alerts/tasks">我的待办</el-menu-item>
          <el-menu-item index="/alerts/external">外部预警信息</el-menu-item>
          <el-menu-item index="/alerts/treasury">司库预警信息</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="regulatory">
          <template #title>
            <el-icon><Monitor /></el-icon>
            <span>穿透式监管</span>
          </template>
          <el-menu-item index="/regulatory/overview">监管总览</el-menu-item>
          <el-menu-item index="/regulatory/false-trade">虚假贸易专题</el-menu-item>
          <el-menu-item index="/regulatory/capital-management">资金管理专题</el-menu-item>
          <el-menu-item index="/regulatory/debt-risk">债务风险专题</el-menu-item>
          <el-menu-item index="/regulatory/financial-issues">财务问题专题</el-menu-item>
          <el-menu-item index="/regulatory/financial">财务风险分析</el-menu-item>
          <el-menu-item index="/regulatory/related">关联交易分析</el-menu-item>
          <el-menu-item index="/regulatory/fund">资金流向分析</el-menu-item>
          <el-menu-item index="/regulatory/topic-config">专题配置管理</el-menu-item>
          <el-menu-item index="/regulatory/report">智能报告</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="risk">
          <template #title>
            <el-icon><TrendCharts /></el-icon>
            <span>全面风险管理</span>
          </template>
          <el-menu-item index="/risk/dashboard">全风驾驶舱</el-menu-item>
          <el-menu-item index="/risk/credit-risk">信用风险</el-menu-item>
          <el-menu-item index="/risk/liquidity-risk">流动性风险</el-menu-item>
          <el-menu-item index="/risk/market-risk">市场风险</el-menu-item>
          <el-menu-item index="/risk/operational-risk">操作风险</el-menu-item>
          <el-menu-item index="/risk/tech-risk">信息科技风险</el-menu-item>
          <el-menu-item index="/risk/tech-indicators">信息科技风险指标</el-menu-item>
          <el-menu-item index="/risk/compliance-risk">法律与合规风险</el-menu-item>
          <el-menu-item index="/risk/reputation-risk">声誉风险</el-menu-item>
          <el-menu-item index="/risk/strategic-risk">战略风险</el-menu-item>
          <el-menu-item index="/risk/policy-query">政策法规查询</el-menu-item>
          <el-menu-item index="/risk/risk-report">风险报告管理</el-menu-item>
          <el-menu-item index="/risk/tag-customer">标签客户群管理</el-menu-item>
          <el-menu-item index="/risk/member-directory">成员单位名录备案</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="member">
          <template #title>
            <el-icon><User /></el-icon>
            <span>成员360评价</span>
          </template>
          <el-menu-item index="/member/enterprise">成员企业分析</el-menu-item>
          <el-menu-item index="/member/secondary-unit">二级单位分析</el-menu-item>
          <el-menu-item index="/member/external-partner">外部客商分析</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="analysis">
          <template #title>
            <el-icon><DataAnalysis /></el-icon>
            <span>自助分析</span>
          </template>
          <el-menu-item index="/analysis/market">指标超市</el-menu-item>
          <el-menu-item index="/analysis/canvas">自定义画布</el-menu-item>
          <el-menu-item index="/analysis/report-query">报表查询</el-menu-item>
          <el-menu-item index="/analysis/relation">关系图谱</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="integration">
          <template #title>
            <el-icon><Connection /></el-icon>
            <span>集成管理</span>
          </template>
          <el-menu-item index="/integration/auth-management">统一认证登录管理</el-menu-item>
          <el-menu-item index="/integration/apps">应用接入</el-menu-item>
          <el-menu-item index="/integration/directory">目录管理</el-menu-item>
          <el-menu-item index="/integration/homepage-config">个性化首页管理</el-menu-item>
          <el-menu-item index="/integration/ai">大模型配置</el-menu-item>
          <el-menu-item index="/integration/mcp-registry">MCP注册管理</el-menu-item>
          <el-menu-item index="/integration/knowledge-base">知识库管理</el-menu-item>
          <el-menu-item index="/integration/data-interface">数据接口管理</el-menu-item>
          <el-menu-item index="/integration/schedule-integration">调度中心对接</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="system">
          <template #title>
            <el-icon><Setting /></el-icon>
            <span>系统管理</span>
          </template>
          <el-menu-item index="/system/users">用户管理</el-menu-item>
          <el-menu-item index="/system/roles">角色管理</el-menu-item>
          <el-menu-item index="/system/organizations">机构管理</el-menu-item>
          <el-menu-item index="/system/permissions">权限管理</el-menu-item>
          <el-menu-item index="/system/data-dictionary">数据字典</el-menu-item>
          <el-menu-item index="/system/system-config">系统配置</el-menu-item>
          <el-menu-item index="/system/audit">审计日志</el-menu-item>
          <el-menu-item index="/system/system-monitor">系统监控</el-menu-item>
          <el-menu-item index="/system/data-manager">数据管理中心</el-menu-item>
        </el-sub-menu>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-button link @click="toggleCollapse">
            <el-icon size="20">
              <Expand v-if="isCollapse" />
              <Fold v-else />
            </el-icon>
          </el-button>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item
              v-for="item in breadcrumbs"
              :key="item.path"
              :to="{ path: item.path }"
            >
              {{ item.title }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-badge :value="5" class="item">
            <el-button circle>
              <el-icon><Bell /></el-icon>
            </el-button>
          </el-badge>
          <el-dropdown @command="handleCommand">
            <div class="user-info">
              <el-avatar :size="32" :src="userInfo.avatar" />
              <span class="username">{{ userInfo.name }}</span>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人信息</el-dropdown-item>
                <el-dropdown-item command="settings">系统设置</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="main-content">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
// 图标已在main.js中全局注册，无需再次导入

const route = useRoute()
const router = useRouter()

const isCollapse = ref(false)
const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || '{}'))

const activeMenu = computed(() => route.path)

const breadcrumbs = computed(() => {
  const matched = route.matched.filter((item) => item.meta && item.meta.title)
  return matched.map((item) => ({
    path: item.path,
    title: item.meta.title
  }))
})

const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}

const handleCommand = (command) => {
  if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗?', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      router.push('/login')
      ElMessage.success('已退出登录')
    })
  } else if (command === 'profile') {
    ElMessage.info('个人信息功能开发中')
  } else if (command === 'settings') {
    ElMessage.info('系统设置功能开发中')
  }
}
</script>

<style scoped lang="scss">
.layout-container {
  height: 100vh;
}

.sidebar {
  background: #001529;
  transition: width 0.3s;
  overflow-x: hidden;
  overflow-y: auto;

  &::-webkit-scrollbar {
    width: 6px;
  }

  &::-webkit-scrollbar-thumb {
    background: rgba(255, 255, 255, 0.2);
    border-radius: 3px;
  }

  .logo {
    height: 64px;
    display: flex;
    align-items: center;
    justify-content: center;
    background: rgba(255, 255, 255, 0.05);

    .logo-text {
      font-size: 18px;
      font-weight: 600;
      color: #fff;
    }

    .logo-icon {
      font-size: 16px;
      color: #fff;
      font-weight: 600;
    }
  }

  .sidebar-menu {
    border-right: none;
    background: #001529;

    :deep(.el-menu-item),
    :deep(.el-sub-menu__title) {
      color: rgba(255, 255, 255, 0.65);

      &:hover {
        background: rgba(255, 255, 255, 0.08);
        color: #fff;
      }
    }

    :deep(.el-menu-item.is-active) {
      background: #1890ff;
      color: #fff;
    }

    :deep(.el-sub-menu.is-active > .el-sub-menu__title) {
      color: #fff;
    }

    // 子菜单弹出层样式
    :deep(.el-menu--popup) {
      background: #001529 !important;
      min-width: 200px;

      .el-menu-item {
        color: rgba(255, 255, 255, 0.65);
        background: #001529;

        &:hover {
          background: rgba(255, 255, 255, 0.08) !important;
          color: #fff !important;
        }

        &.is-active {
          background: #1890ff !important;
          color: #fff !important;
        }
      }

      .el-sub-menu__title {
        color: rgba(255, 255, 255, 0.65);

        &:hover {
          background: rgba(255, 255, 255, 0.08) !important;
          color: #fff !important;
        }
      }
    }
  }
}

.header {
  background: #fff;
  border-bottom: 1px solid #f0f0f0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;

  .header-left {
    display: flex;
    align-items: center;
    gap: 16px;
  }

  .header-right {
    display: flex;
    align-items: center;
    gap: 20px;

    .user-info {
      display: flex;
      align-items: center;
      gap: 8px;
      cursor: pointer;

      .username {
        font-size: 14px;
        color: #333;
      }
    }
  }
}

.main-content {
  background: #f0f2f5;
  padding: 24px;
  overflow-y: auto;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s, transform 0.3s;
}

.fade-enter-from {
  opacity: 0;
  transform: translateX(-10px);
}

.fade-leave-to {
  opacity: 0;
  transform: translateX(10px);
}
</style>
