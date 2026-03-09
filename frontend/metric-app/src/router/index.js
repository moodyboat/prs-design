import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    redirect: '/datasource'
  },
  {
    path: '/dimension',
    name: 'Dimension',
    redirect: '/dimension/table'
  },
  {
    path: '/dimension/table',
    name: 'DimTableList',
    component: () => import('@/views/Dimension/Table/List.vue')
  },
  {
    path: '/dimension/table/form/:id?',
    name: 'DimTableForm',
    component: () => import('@/views/Dimension/Table/Form.vue')
  },
  {
    path: '/dimension/field',
    name: 'DimFieldList',
    component: () => import('@/views/Dimension/Field/List.vue')
  },
  // {
  //   path: '/dimension/relation',
  //   name: 'DimensionRelationList',
  //   component: () => import('@/views/Dimension/Relation/List.vue')
  // },
  {
    path: '/datasource',
    name: 'DataSource',
    component: () => import('@/views/DataSource/List.vue')
  },
  {
    path: '/fact-table',
    name: 'FactTableList',
    component: () => import('@/views/FactTable/List.vue')
  },
  {
    path: '/fact-table/field/:tableCode',
    name: 'FactTableField',
    component: () => import('@/views/FactTable/FieldList.vue')
  },
  {
    path: '/metric',
    name: 'MetricList',
    component: () => import('@/views/Metric/List.vue'),
    meta: { title: '指标定义列表' }
  },
  {
    path: '/metric/base',
    redirect: '/metric'
  },
  {
    path: '/metric/base/form/:id?',
    name: 'MetricBaseForm',
    component: () => import('@/views/Metric/Base/Form.vue'),
    meta: { title: '基础指标表单' }
  },
  {
    path: '/metric/compound',
    redirect: '/metric'
  },
  {
    path: '/metric/compound/form/:id?',
    name: 'MetricCompoundForm',
    component: () => import('@/views/Metric/Compound/FormEnhanced.vue'),
    meta: { title: '复合指标表单' }
  },
  {
    path: '/script',
    name: 'ScriptList',
    component: () => import('@/views/Script/List.vue'),
    meta: { title: '脚本列表' }
  },
  {
    path: '/script/execution',
    name: 'ScriptExecution',
    component: () => import('@/views/Script/Execution.vue'),
    meta: { title: '执行日志' }
  },
  {
    path: '/script/batch-execution',
    name: 'BatchExecution',
    component: () => import('@/views/Script/BatchExecution.vue'),
    meta: { title: '批量执行' }
  },
  {
    path: '/metric-market',
    name: 'MetricMarket',
    component: () => import('@/views/MetricMarket/Query.vue'),
    meta: { title: '指标超市' }
  },
  {
    path: '/calc-result',
    name: 'CalcResult',
    component: () => import('@/views/Calc/List.vue'),
    meta: { title: '计算结果' }
  },
  {
    path: '/version',
    name: 'VersionList',
    component: () => import('@/views/Metric/Version/List.vue'),
    meta: { title: '版本管理' }
  },
  {
    path: '/version/compare',
    name: 'VersionCompare',
    component: () => import('@/views/Metric/Version/Compare.vue'),
    meta: { title: '版本对比' }
  },
  {
    path: '/data-quality',
    name: 'DataQualityCheck',
    component: () => import('@/views/DataQuality/Check.vue'),
    meta: { title: '数据质量检查' }
  },
  {
    path: '/cache/stats',
    name: 'CacheStats',
    component: () => import('@/views/Cache/Stats.vue'),
    meta: { title: '缓存统计' }
  },
  {
    path: '/style-config',
    name: 'StyleConfig',
    component: () => import('@/views/System/StyleConfig/List.vue'),
    meta: { title: '样式配置管理' }
  },
  {
    path: '/style-config-test',
    name: 'StyleConfigTest',
    component: () => import('@/views/System/StyleConfig/Test.vue'),
    meta: { title: '样式配置测试' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
