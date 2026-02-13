import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue')
  },
  {
    path: '/',
    component: () => import('@/views/Layout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '首页' }
      },
      // 指标中心
      {
        path: 'metric-center/metric',
        name: 'MetricList',
        component: () => import('@/views/metric-center/MetricList.vue'),
        meta: { title: '指标管理' }
      },
      {
        path: 'metric-center/dimension',
        name: 'DimensionManagement',
        component: () => import('@/views/metric-center/DimensionManagement.vue'),
        meta: { title: '维度管理' }
      },
      {
        path: 'metric-center/metric/edit',
        name: 'MetricEdit',
        component: () => import('@/views/metric-center/MetricEdit.vue'),
        meta: { title: '新建指标' }
      },
      {
        path: 'metric-center/metric/edit/:id',
        name: 'MetricEditDetail',
        component: () => import('@/views/metric-center/MetricEdit.vue'),
        meta: { title: '编辑指标' }
      },
      // 数据管理
      {
        path: 'data/sources',
        name: 'DataSources',
        component: () => import('@/views/data/DataSources.vue'),
        meta: { title: '数据源管理' }
      },
      {
        path: 'data/indicators',
        name: 'Indicators',
        redirect: '/metric-center/metric',
        meta: { title: '指标管理' }
      },
      {
        path: 'data/quality',
        name: 'DataQuality',
        component: () => import('@/views/data/DataQuality.vue'),
        meta: { title: '数据质量' }
      },
      {
        path: 'data/organization',
        name: 'Organization',
        component: () => import('@/views/data/Organization.vue'),
        meta: { title: '组织穿透' }
      },
      {
        path: 'data/dimensions',
        name: 'Dimensions',
        component: () => import('@/views/data/Dimensions.vue'),
        meta: { title: '维度管理' }
      },
      {
        path: 'data/wide-tables',
        name: 'WideTables',
        component: () => import('@/views/data/WideTables.vue'),
        meta: { title: '数据模型' }
      },
      {
        path: 'data/chart-components',
        name: 'ChartComponents',
        component: () => import('@/views/data/ChartComponents.vue'),
        meta: { title: '组件化图表库' }
      },
      // 规则管理
      {
        path: 'rules/management',
        name: 'RuleManagement',
        component: () => import('@/views/rules/RuleManagement.vue'),
        meta: { title: '规则管理' }
      },
      {
        path: 'rules/rule-results',
        name: 'RuleResults',
        component: () => import('@/views/rules/RuleResults.vue'),
        meta: { title: '规则执行结果管理' }
      },
      {
        path: 'rules/third-party-models',
        name: 'ThirdPartyModels',
        component: () => import('@/views/rules/ThirdPartyModels.vue'),
        meta: { title: '第三方模型结果接入' }
      },
      {
        path: 'rules/intelligent-audit',
        name: 'IntelligentAudit',
        component: () => import('@/views/rules/IntelligentAudit.vue'),
        meta: { title: '智能审核规则配置' }
      },
      {
        path: 'rules/workflow-config',
        name: 'WorkflowConfig',
        component: () => import('@/views/rules/WorkflowConfig.vue'),
        meta: { title: '预警流程配置' }
      },
      // 消息中心
      {
        path: 'alerts/dashboard',
        name: 'AlertsDashboard',
        component: () => import('@/views/alerts/AlertsDashboard.vue'),
        meta: { title: '预警看板' }
      },
      {
        path: 'alerts/workbench',
        name: 'AlertWorkbench',
        component: () => import('@/views/alerts/AlertWorkbench.vue'),
        meta: { title: '预警工作台' }
      },
      {
        path: 'alerts/tasks',
        name: 'AlertTasks',
        component: () => import('@/views/alerts/Tasks.vue'),
        meta: { title: '我的待办' }
      },
      {
        path: 'alerts/external',
        name: 'ExternalAlerts',
        component: () => import('@/views/alerts/ExternalAlerts.vue'),
        meta: { title: '外部预警信息' }
      },
      {
        path: 'alerts/treasury',
        name: 'TreasuryAlerts',
        component: () => import('@/views/alerts/TreasuryAlerts.vue'),
        meta: { title: '司库预警信息' }
      },
      // 穿透式监管
      {
        path: 'regulatory/overview',
        name: 'RegulatoryOverview',
        component: () => import('@/views/regulatory/Overview.vue'),
        meta: { title: '监管总览' }
      },
      {
        path: 'regulatory/financial',
        name: 'FinancialAnalysis',
        component: () => import('@/views/regulatory/FinancialAnalysis.vue'),
        meta: { title: '财务风险分析' }
      },
      {
        path: 'regulatory/related',
        name: 'RelatedParty',
        component: () => import('@/views/regulatory/RelatedParty.vue'),
        meta: { title: '关联交易分析' }
      },
      {
        path: 'regulatory/fund',
        name: 'FundFlow',
        component: () => import('@/views/regulatory/FundFlow.vue'),
        meta: { title: '资金流向分析' }
      },
      {
        path: 'regulatory/report',
        name: 'Report',
        component: () => import('@/views/regulatory/Report.vue'),
        meta: { title: '智能报告' }
      },
      {
        path: 'regulatory/false-trade',
        name: 'FalseTrade',
        component: () => import('@/views/regulatory/FalseTrade.vue'),
        meta: { title: '虚假贸易专题' }
      },
      {
        path: 'regulatory/capital-management',
        name: 'CapitalManagement',
        component: () => import('@/views/regulatory/CapitalManagement.vue'),
        meta: { title: '资金管理专题' }
      },
      {
        path: 'regulatory/debt-risk',
        name: 'DebtRisk',
        component: () => import('@/views/regulatory/DebtRisk.vue'),
        meta: { title: '债务风险专题' }
      },
      {
        path: 'regulatory/financial-issues',
        name: 'FinancialIssues',
        component: () => import('@/views/regulatory/FinancialIssues.vue'),
        meta: { title: '财务问题专题' }
      },
      {
        path: 'regulatory/topic-config',
        name: 'TopicConfig',
        component: () => import('@/views/regulatory/TopicConfig.vue'),
        meta: { title: '专题配置管理' }
      },
      // 全面风险管理
      {
        path: 'risk/dashboard',
        name: 'RiskDashboard',
        component: () => import('@/views/risk/Dashboard.vue'),
        meta: { title: '全风驾驶舱' }
      },
      {
        path: 'risk/credit-risk',
        name: 'CreditRisk',
        component: () => import('@/views/risk/CreditRisk.vue'),
        meta: { title: '信用风险' }
      },
      {
        path: 'risk/liquidity-risk',
        name: 'LiquidityRisk',
        component: () => import('@/views/risk/LiquidityRisk.vue'),
        meta: { title: '流动性风险' }
      },
      {
        path: 'risk/market-risk',
        name: 'MarketRisk',
        component: () => import('@/views/risk/MarketRisk.vue'),
        meta: { title: '市场风险' }
      },
      {
        path: 'risk/operational-risk',
        name: 'OperationalRisk',
        component: () => import('@/views/risk/OperationalRisk.vue'),
        meta: { title: '操作风险' }
      },
      {
        path: 'risk/tech-risk',
        name: 'TechRisk',
        component: () => import('@/views/risk/TechRisk.vue'),
        meta: { title: '信息科技风险' }
      },
      {
        path: 'risk/tech-indicators',
        name: 'TechRiskIndicators',
        component: () => import('@/views/risk/TechRiskIndicators.vue'),
        meta: { title: '信息科技风险指标' }
      },
      {
        path: 'risk/compliance-risk',
        name: 'ComplianceRisk',
        component: () => import('@/views/risk/ComplianceRisk.vue'),
        meta: { title: '法律与合规风险' }
      },
      {
        path: 'risk/reputation-risk',
        name: 'ReputationRisk',
        component: () => import('@/views/risk/ReputationRisk.vue'),
        meta: { title: '声誉风险' }
      },
      {
        path: 'risk/strategic-risk',
        name: 'StrategicRisk',
        component: () => import('@/views/risk/StrategicRisk.vue'),
        meta: { title: '战略风险' }
      },
      {
        path: 'risk/policy-query',
        name: 'PolicyQuery',
        component: () => import('@/views/risk/PolicyQuery.vue'),
        meta: { title: '政策法规查询' }
      },
      {
        path: 'risk/risk-report',
        name: 'RiskReport',
        component: () => import('@/views/risk/RiskReport.vue'),
        meta: { title: '风险报告管理' }
      },
      {
        path: 'risk/tag-customer',
        name: 'TagCustomerManagement',
        component: () => import('@/views/risk/TagCustomerManagement.vue'),
        meta: { title: '标签客户群管理' }
      },
      {
        path: 'risk/member-directory',
        name: 'MemberDirectoryManagement',
        component: () => import('@/views/risk/MemberDirectoryManagement.vue'),
        meta: { title: '成员单位名录备案管理' }
      },
      // 成员分析
      {
        path: 'member/enterprise',
        name: 'MemberEnterprise',
        component: () => import('@/views/analysis/MemberEnterprise.vue'),
        meta: { title: '成员企业分析' }
      },
      {
        path: 'member/secondary-unit',
        name: 'SecondaryUnit',
        component: () => import('@/views/analysis/SecondaryUnit.vue'),
        meta: { title: '二级单位分析' }
      },
      {
        path: 'member/external-partner',
        name: 'ExternalPartner',
        component: () => import('@/views/analysis/ExternalPartner.vue'),
        meta: { title: '外部客商分析' }
      },
      // 自助分析
      {
        path: 'analysis/market',
        name: 'IndicatorMarket',
        component: () => import('@/views/analysis/IndicatorMarket.vue'),
        meta: { title: '指标超市' }
      },
      {
        path: 'analysis/canvas',
        name: 'Canvas',
        component: () => import('@/views/analysis/Canvas.vue'),
        meta: { title: '自定义画布' }
      },
      {
        path: 'analysis/relation',
        name: 'RelationGraph',
        component: () => import('@/views/analysis/RelationGraph.vue'),
        meta: { title: '关系图谱' }
      },
      {
        path: 'analysis/report-query',
        name: 'ReportQuery',
        component: () => import('@/views/analysis/ReportQuery.vue'),
        meta: { title: '报表查询' }
      },
      // 集成管理
      {
        path: 'integration/apps',
        name: 'Apps',
        component: () => import('@/views/integration/Apps.vue'),
        meta: { title: '应用接入' }
      },
      {
        path: 'integration/ai',
        name: 'AIConfig',
        component: () => import('@/views/integration/AIConfig.vue'),
        meta: { title: '大模型配置' }
      },
      {
        path: 'integration/auth-management',
        name: 'AuthManagement',
        component: () => import('@/views/integration/AuthManagement.vue'),
        meta: { title: '统一认证登录管理' }
      },
      {
        path: 'integration/directory',
        name: 'Directory',
        component: () => import('@/views/integration/Directory.vue'),
        meta: { title: '目录管理' }
      },
      {
        path: 'integration/homepage-config',
        name: 'HomepageConfig',
        component: () => import('@/views/integration/HomepageConfig.vue'),
        meta: { title: '个性化首页管理' }
      },
      {
        path: 'integration/mcp-registry',
        name: 'MCPRegistry',
        component: () => import('@/views/integration/MCPRegistry.vue'),
        meta: { title: 'MCP注册管理' }
      },
      {
        path: 'integration/knowledge-base',
        name: 'KnowledgeBase',
        component: () => import('@/views/integration/KnowledgeBase.vue'),
        meta: { title: '知识库管理' }
      },
      {
        path: 'integration/data-interface',
        name: 'DataInterface',
        component: () => import('@/views/integration/DataInterface.vue'),
        meta: { title: '数据接口管理' }
      },
      {
        path: 'integration/schedule-integration',
        name: 'ScheduleIntegration',
        component: () => import('@/views/integration/ScheduleIntegration.vue'),
        meta: { title: '调度中心对接' }
      },
      // 系统管理
      {
        path: 'system/users',
        name: 'Users',
        component: () => import('@/views/system/Users.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'system/roles',
        name: 'Roles',
        component: () => import('@/views/system/Roles.vue'),
        meta: { title: '角色管理' }
      },
      {
        path: 'system/audit',
        name: 'Audit',
        component: () => import('@/views/system/Audit.vue'),
        meta: { title: '审计日志' }
      },
      {
        path: 'system/organizations',
        name: 'Organizations',
        component: () => import('@/views/system/Organizations.vue'),
        meta: { title: '机构管理' }
      },
      {
        path: 'system/permissions',
        name: 'Permissions',
        component: () => import('@/views/system/Permissions.vue'),
        meta: { title: '权限管理' }
      },
      {
        path: 'system/data-dictionary',
        name: 'DataDictionary',
        component: () => import('@/views/system/DataDictionary.vue'),
        meta: { title: '数据字典' }
      },
      {
        path: 'system/system-config',
        name: 'SystemConfig',
        component: () => import('@/views/system/SystemConfig.vue'),
        meta: { title: '系统配置' }
      },
      {
        path: 'system/system-monitor',
        name: 'SystemMonitor',
        component: () => import('@/views/system/SystemMonitor.vue'),
        meta: { title: '系统监控' }
      },
      {
        path: 'system/data-manager',
        name: 'DataManager',
        component: () => import('@/views/system/DataManager.vue'),
        meta: { title: '数据管理中心' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')

  // 未登录且访问非登录页，跳转到登录页
  if (to.path !== '/login' && !token) {
    next('/login')
  }
  // 已登录且访问登录页，跳转到首页
  else if (to.path === '/login' && token) {
    next('/dashboard')
  }
  // 其他情况正常放行
  else {
    next()
  }
})

export default router
