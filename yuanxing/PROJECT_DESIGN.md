# 企业集团穿透式监管智能分析平台 - 项目设计总文档

> **版本**: v1.0
> **更新日期**: 2026-02-02
> **技术栈**: Vue 3 + Element Plus + ECharts + Vite
> **状态**: 已完成核心功能，可演示运行

---

## 📋 目录

- [一、项目概述](#一项目概述)
- [二、设计理念](#二设计理念)
- [三、技术架构](#三技术架构)
- [四、数据模型设计](#四数据模型设计)
- [五、功能模块详解](#五功能模块详解)
- [六、设计系统](#六设计系统)
- [七、开发指南](#七开发指南)
- [八、部署说明](#八部署说明)

---

## 一、项目概述

### 1.1 项目背景

本平台是面向**企业集团**的**穿透式监管智能分析系统**，旨在通过大数据分析和可视化技术，实现对企业成员单位的多层级穿透监管和全面风险管理。

### 1.2 核心价值

- **穿透式监管**: 突破企业边界，穿透多层股权和交易关系，识别关联交易和资金流向
- **全面风险管理**: 整合信用、市场、操作、流动性、合规、声誉、战略七大风险类型
- **智能预警**: 实时监控风险指标，自动预警和分拣，支持多级处置流程
- **可视化分析**: 20+种图表类型，支持桑基图、力导向图等复杂网络可视化
- **自助分析**: 指标超市、自定义画布，业务人员可自主分析

### 1.3 业务范围

#### 监管对象
- 集团总部及下属成员企业
- 关联方企业和合作伙伴
- 资金流向和交易网络

#### 监管内容
- 关联交易监测
- 资金流向追踪
- 虚假贸易识别
- 股权穿透分析
- 合同履约监控
- 风险事件管理

### 1.4 技术亮点

| 特性 | 说明 |
|------|------|
| **现代化技术栈** | Vue 3 Composition API + Vite 高速构建 |
| **企业级组件** | Element Plus UI 组件库 |
| **丰富可视化** | ECharts 20+ 图表类型 |
| **响应式设计** | 适配多种屏幕尺寸 |
| **模块化架构** | 59 个 Vue 单文件组件 |
| **完整数据模型** | 51 个数据表，支撑所有业务功能 |
| **Mock 数据体系** | 8 个数据模型的 Mock 数据，可直接演示 |

---

## 二、设计理念

### 2.1 核心设计原则

#### 2.1.1 穿透式设计
```
企业集团 → 成员企业A → 关联交易 → 资金流向 → 交易对手
     ↓
  股权穿透 → 实际控制人 → 关联方网络 → 风险传导
```

**设计要点**：
- 多层级数据关联（支持 5+ 层穿透）
- 关系网络可视化（力导向图）
- 资金链路追踪（桑基图、流程图）
- 异常交易识别（规则引擎 + AI）

#### 2.1.2 风险驱动设计
```
风险识别 → 风险计量 → 风险监测 → 风险预警 → 风险处置
    ↓
  风险驾驶舱（大屏展示）+ 专项风险管理（功能模块）
```

**设计要点**：
- 7 大风险类型统一管理
- 监管指标实时计算（16 项核心指标）
- 预警信号自动分拣和分发
- 处置流程全生命周期管理

#### 2.1.3 自助分析设计
```
指标超市 → 选择指标 → 拖拽画布 → 生成图表 → 保存分析
    ↓
  业务人员自主分析，降低 IT 依赖
```

**设计要点**：
- 低代码/无代码交互
- 拖拽式画布编辑
- 图表组件化（20+ 图表类型）
- 分析报告一键生成

### 2.2 架构设计理念

#### 2.2.1 分层架构
```
┌─────────────────────────────────────────────┐
│          展示层 (Presentation Layer)        │
│  Vue 3 Components + Element Plus + ECharts   │
├─────────────────────────────────────────────┤
│      业务逻辑层 (Business Logic Layer)       │
│     路由管理 + 状态管理 + Mock 数据服务      │
├─────────────────────────────────────────────┤
│        数据层 (Data Layer)                   │
│      数据模型 + 数据字典 + Mock 数据         │
├─────────────────────────────────────────────┤
│      基础设施层 (Infrastructure Layer)        │
│    Vite 构建工具 + ESLint + Sass/SCSS        │
└─────────────────────────────────────────────┘
```

#### 2.2.2 模块化设计
- **59 个独立组件**: 每个功能模块对应一个 Vue 单文件组件
- **8 大功能模块**: 数据管理、规则管理、预警中心、穿透监管、风险管理、自助分析、消息中心、集成管理
- **统一状态管理**: Pinia stores 管理全局状态
- **路由懒加载**: 按需加载，优化首屏性能

#### 2.2.3 组件化思维
- **图表组件库**: 可复用的图表组件（桑基图、力导向图、热力图等）
- **业务组件**: 通用的业务组件（指标卡片、风险仪表盘、预警列表等）
- **基础组件**: 封装的 Element Plus 组件（表单、表格、弹窗等）

---

## 三、技术架构

### 3.1 技术栈总览

```
前端框架：     Vue 3.3.4 (Composition API, <script setup>)
UI 组件库：   Element Plus (最新稳定版)
状态管理：     Pinia
路由管理：     Vue Router 4
构建工具：     Vite 4.5.14
HTTP 客户端：  Axios
图表库：       ECharts 5.x
语言：         JavaScript (ES2022+)
样式：         SCSS + Design System
包管理器：     npm/pnpm
代码规范：     ESLint + Prettier
```

### 3.2 项目目录结构

```
穿透式监管平台前端原型/
├── public/                          # 静态资源
│   └── favicon.ico
├── src/
│   ├── assets/                      # 资源文件
│   │   ├── images/                 # 图片资源
│   │   ├── styles/                 # 全局样式
│   │   │   ├── design-system/      # 设计系统
│   │   │   │   ├── _variables.scss # 设计变量
│   │   │   │   ├── _mixins.scss    # 设计 mixins
│   │   │   │   ├── _animations.scss # 动画
│   │   │   │   └── components/     # 组件样式
│   │   │   ├── global.scss         # 全局样式
│   │   │   └── element-variables.scss # Element Plus 变量覆盖
│   │   └── logo.png
│   ├── components/                  # 公共组件
│   │   ├── common/                 # 通用组件
│   │   ├── charts/                 # 图表组件库
│   │   ├── layout/                 # 布局组件
│   │   └── business/               # 业务组件
│   ├── views/                       # 页面组件（59个）
│   │   ├── data/                   # 数据管理模块
│   │   ├── rules/                  # 规则管理模块
│   │   ├── alert/                  # 预警中心模块
│   │   ├── regulatory/            # 穿透监管模块
│   │   ├── risk/                   # 风险管理模块
│   │   ├── analysis/              # 自助分析模块
│   │   ├── integration/           # 集成管理模块
│   │   └── system/                # 系统管理模块
│   ├── router/                     # 路由配置
│   │   └── index.js
│   ├── store/                      # Pinia 状态管理
│   │   ├── modules/                # 状态模块
│   │   └── index.js
│   ├── services/                   # 数据服务
│   │   └── metricService.js       # 指标服务示例
│   ├── utils/                      # 工具函数
│   │   ├── mockData.js            # Mock 数据
│   │   ├── request.js             # HTTP 请求封装
│   │   └── auth.js                # 认证工具
│   ├── App.vue                     # 根组件
│   └── main.js                     # 入口文件
├── .env.example                    # 环境变量示例
├── .eslintrc.js                    # ESLint 配置
├── .gitignore
├── index.html                      # HTML 模板
├── package.json                    # 项目配置
├── vite.config.js                  # Vite 配置
└── README.md                       # 项目说明
```

### 3.3 核心技术选型说明

#### 3.3.1 Vue 3 Composition API
**优势**：
- 更好的 TypeScript 支持
- 更灵活的组合式 API
- 更优的性能（Tree-shaking）
- 更小的打包体积

**使用方式**：
```vue
<script setup>
import { ref, computed, onMounted } from 'vue'

// 响应式状态
const count = ref(0)
const doubled = computed(() => count.value * 2)

// 生命周期
onMounted(() => {
  console.log('Component mounted')
})
</script>
```

#### 3.3.2 Element Plus
**选择理由**：
- Vue 3 官方推荐
- 组件丰富（60+ 组件）
- 文档完善
- 社区活跃

**主题定制**：
```scss
// element-variables.scss
@forward 'element-plus/theme-chalk/src/common/var.scss' with (
  $colors: (
    'primary': (
      'base': #409eff,
    ),
  ),
);
```

#### 3.3.3 ECharts
**支持的图表类型**：
- 基础图表：柱状图、折线图、饼图、散点图、雷达图
- 关系图表：桑基图、力导向图、关系图
- 地理图表：地图、热力图、飞线图
- 高级图表：仪表盘、漏斗图、词云、图表组合

**组件化封装**：
```javascript
// components/charts/SankeyChart.vue
import * as echarts from 'echarts'

export default {
  name: 'SankeyChart',
  props: {
    data: Array,
    links: Array
  },
  setup(props) {
    const chartRef = ref(null)

    const renderChart = () => {
      const myChart = echarts.init(chartRef.value)
      myChart.setOption({
        series: [{
          type: 'sankey',
          data: props.data,
          links: props.links,
          // ... 其他配置
        }]
      })
    }

    onMounted(() => {
      renderChart()
    })

    return { chartRef }
  }
}
```

#### 3.3.4 Pinia 状态管理
**状态模块划分**：
```javascript
// store/modules/user.js
import { defineStore } from 'pinia'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userInfo: JSON.parse(localStorage.getItem('userInfo') || '{}')
  }),

  getters: {
    isLoggedIn: (state) => !!state.token,
    userName: (state) => state.userInfo.name || '游客'
  },

  actions: {
    login(credentials) {
      // 登录逻辑
    },
    logout() {
      this.token = ''
      this.userInfo = {}
    }
  }
})
```

### 3.4 路由架构

#### 3.4.1 路由设计原则
- **模块化**: 按功能模块划分路由
- **懒加载**: 使用动态 import 按需加载
- **嵌套路由**: 支持多级路由嵌套
- **路由守卫**: 实现权限控制和登录验证

#### 3.4.2 路由结构示例
```javascript
const routes = [
  {
    path: '/',
    component: () => import('@/components/layout/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'data',
        children: [
          { path: 'sources', component: () => import('@/views/data/DataSources.vue') },
          { path: 'indicators', component: () => import('@/views/data/Indicators.vue') },
          { path: 'quality', component: () => import('@/views/data/DataQuality.vue') },
          { path: 'wide-tables', component: () => import('@/views/data/WideTables.vue') },
          { path: 'penetration', component: () => import('@/views/data/Penetration.vue') },
          { path: 'dimensions', component: () => import('@/views/data/Dimensions.vue') },
          { path: 'chart-components', component: () => import('@/views/data/ChartComponents.vue') }
        ]
      },
      {
        path: 'regulatory',
        children: [
          { path: 'overview', component: () => import('@/views/regulatory/RegulatoryOverview.vue') },
          { path: 'financial-risk', component: () => import('@/views/regulatory/FinancialRisk.vue') },
          { path: 'related-party', component: () => import('@/views/regulatory/RelatedPartyTrade.vue') },
          { path: 'fund-flow', component: () => import('@/views/regulatory/FundFlow.vue') },
          { path: 'smart-report', component: () => import('@/views/regulatory/SmartReport.vue') },
          { path: 'false-trade', component: () => import('@/views/regulatory/FalseTrade.vue') },
          { path: 'capital', component: () => import('@/views/regulatory/Capital.vue') },
          { path: 'debt-risk', component: () => import('@/views/regulatory/DebtRisk.vue') },
          { path: 'issue-tracking', component: () => import('@/views/regulatory/IssueTracking.vue') }
        ]
      }
    ]
  }
]
```

#### 3.4.3 路由守卫
```javascript
router.beforeEach((to, from, next) => {
  const userStore = useUserStore()

  // 需要登录的页面
  if (to.meta.requiresAuth && !userStore.isLoggedIn) {
    next('/login')
  }
  // 已有 token 直接放行
  else {
    next()
  }
})
```

### 3.5 HTTP 请求架构

#### 3.5.1 Axios 封装
```javascript
// utils/request.js
import axios from 'axios'
import { ElMessage } from 'element-plus'

const service = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 10000
})

// 请求拦截器
service.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code !== 200) {
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || 'Error'))
    }
    return res
  },
  error => {
    ElMessage.error(error.message || '网络错误')
    return Promise.reject(error)
  }
)

export default service
```

#### 3.5.2 API 服务示例
```javascript
// services/api.js
import request from '@/utils/request'

export default {
  // 数据源相关
  getDataSources() {
    return request.get('/datasources')
  },

  createDataSource(data) {
    return request.post('/datasources', data)
  },

  // 指标相关
  getIndicators(params) {
    return request.get('/indicators', { params })
  },

  calculateIndicator(id, params) {
    return request.post(`/indicators/${id}/calculate`, params)
  },

  // 预警相关
  getAlerts(params) {
    return request.get('/alerts', { params })
  },

  handleAlert(id, data) {
    return request.post(`/alerts/${id}/handle`, data)
  }
}
```

### 3.6 性能优化策略

#### 3.6.1 构建优化
```javascript
// vite.config.js
export default defineConfig({
  build: {
    // 分包策略
    rollupOptions: {
      output: {
        manualChunks: {
          'element-plus': ['element-plus'],
          'echarts': ['echarts'],
          'vue-vendor': ['vue', 'vue-router', 'pinia']
        }
      }
    },
    // 压缩配置
    minify: 'terser',
    terserOptions: {
      compress: {
        drop_console: true,
        drop_debugger: true
      }
    }
  }
})
```

#### 3.6.2 运行时优化
- **路由懒加载**: 动态 import 组件
- **组件懒加载**: 使用 `<defineAsyncComponent>`
- **图片懒加载**: 使用 `v-loading` 指令
- **虚拟滚动**: 长列表使用虚拟滚动
- **防抖节流**: 搜索、滚动等事件使用防抖节流

---

## 四、数据模型设计

### 4.1 数据模型总览

项目共定义了 **51 个数据模型**，分为 5 大类：

| 分类 | 数量 | 说明 |
|------|------|------|
| **公共模型** (Public) | 8 | 基础数据、组织架构、日历维度、账户、网络关系等 |
| **企业模型** (Enterprise) | 5 | 企业财务、经营、信用评分、股东、财务报表等 |
| **穿透式监管** (Regulatory) | 12 | 关联交易、资金流向、虚假贸易、股权穿透等 |
| **全面风险管理** (Risk) | 23 | 风险评分、预警、压力测试、资本充足率等 |
| **自助分析** (Analysis) | 7 | 指标定义、指标数据、报表定义等 |

### 4.2 数据模型详细说明

#### 4.2.1 公共模型（8个）

##### 1. 企业基础信息表 (dm_enterprise_base)
```
表名: dm_enterprise_base
分类: 公共模型
字段数: 35 (扩展后)
更新频率: 每天
记录数: 156万
```

**核心字段**：
- `id` (PK): 企业ID
- `name`: 企业名称
- `credit_code`: 统一社会信用代码 ⭐新增
- `legal_representative`: 法定代表人 ⭐新增
- `registered_address`: 注册地址 ⭐新增
- `industry_code`: 行业分类代码 (FK → dm_industry) ⭐新增
- `company_size`: 企业规模（大型/中型/小型/微型）⭐新增
- `business_status`: 经营状态（存续/注销/吊销/停业）⭐新增
- `established_date`: 成立日期 ⭐新增
- `registered_capital`: 注册资本 ⭐新增
- `paid_in_capital`: 实缴资本 ⭐新增
- `business_scope`: 经营范围 ⭐新增

**被引用表**：15+ 个表

---

##### 2. 组织架构表 (dm_organization)
```
表名: dm_organization
分类: 公共模型
字段数: 18
更新频率: 每周
记录数: 2.3万
```

**核心字段**：
- `org_id` (PK): 组织ID
- `org_code`: 组织编码
- `org_name`: 组织名称
- `parent_id` (FK): 上级组织ID
- `org_level`: 组织层级
- `org_type`: 组织类型

---

##### 3. 日历维度表 (dm_date_dimension)
```
表名: dm_date_dimension
分类: 公共模型
字段数: 15
更新频率: 每月
记录数: 3650
```

**核心字段**：
- `date_key` (PK): 日期键
- `year`: 年
- `quarter`: 季度
- `month`: 月
- `week`: 周
- `day`: 日
- `is_weekend`: 是否周末
- `is_holiday`: 是否节假日

---

##### 4. 账户信息表 (dm_account) ⭐新增
```
表名: dm_account
分类: 公共模型
字段数: 10
更新频率: 每天
记录数: 45万
```

**核心字段**：
- `account_id` (PK): 账户ID
- `enterprise_id` (FK → dm_enterprise_base): 企业ID
- `account_no`: 账户号码
- `account_name`: 账户名称
- `account_type`: 账户类型（基本户/一般户/专用户/临时户）
- `bank_name`: 开户银行
- `currency`: 币种
- `balance`: 账户余额
- `open_date`: 开户日期
- `status`: 账户状态

**功能支撑**：资金流向追踪

---

##### 5. 网络关系图数据表 (dm_relation_graph) ⭐新增
```
表名: dm_relation_graph
分类: 公共模型
字段数: 11
更新频率: 每小时
记录数: 2345万
```

**核心字段**：
- `relation_id` (PK): 关系ID
- `source_type`: 源节点类型（企业/个人/机构）
- `source_id`: 源节点ID
- `target_type`: 目标节点类型
- `target_id`: 目标节点ID
- `relation_type`: 关系类型（投资/担保/持股/交易/亲属）
- `relation_weight`: 关系权重
- `start_date`: 关系开始日期
- `end_date`: 关系结束日期
- `is_active`: 是否有效

**功能支撑**：关系图谱可视化

---

##### 6. 行业分类表 (dm_industry) ⭐新增
```
表名: dm_industry
分类: 公共模型
字段数: 7
更新频率: 每月
记录数: 1500
```

**核心字段**：
- `industry_id` (PK): 行业ID
- `industry_code`: 行业代码
- `industry_name`: 行业名称
- `parent_code` (FK): 父级行业代码
- `industry_level`: 行业层级（1/2/3级）
- `risk_weight`: 风险权重
- `description`: 行业描述

---

##### 7. 地区分类表 (dm_region) ⭐新增
```
表名: dm_region
分类: 公共模型
字段数: 7
更新频率: 每月
记录数: 3500
```

**核心字段**：
- `region_id` (PK): 地区ID
- `region_code`: 地区代码
- `region_name`: 地区名称
- `parent_code` (FK): 上级地区代码
- `region_level`: 地区层级（省/市/区县）
- `risk_level`: 风险等级
- `description`: 地区描述

---

#### 4.2.2 企业模型（5个）

##### 8. 企业财务综合表 (dm_enterprise_financial)
```
表名: dm_enterprise_financial
分类: 企业模型
字段数: 52
更新频率: 每天
记录数: 892万
```

**核心字段**：
- `statement_id` (PK): 报表ID
- `enterprise_id` (FK): 企业ID
- `report_type`: 报表类型（资产负债表/利润表/现金流量表）
- `report_date`: 报告日期
- `total_assets`: 总资产
- `total_liabilities`: 总负债
- `net_profit`: 净利润
- `revenue`: 营业收入

---

##### 9. 股东信息表 (dm_shareholder) ⭐新增
```
表名: dm_shareholder
分类: 企业模型
字段数: 9
更新频率: 每周
记录数: 45万
```

**核心字段**：
- `shareholder_id` (PK): 股东ID
- `enterprise_id` (FK): 企业ID
- `shareholder_name`: 股东名称
- `shareholder_type`: 股东类型（个人/企业/机构）
- `share_ratio`: 持股比例（%）
- `registered_capital`: 认缴出资额
- `paid_in_capital`: 实缴出资额
- `investment_date`: 投资日期
- `is_controller`: 是否实际控制人

**功能支撑**：股权穿透

---

##### 10. 财务报表明细表 (dm_financial_statement) ⭐新增
```
表名: dm_financial_statement
分类: 企业模型
字段数: 10
更新频率: 每月
记录数: 890万
```

**核心字段**：
- `statement_id` (PK): 报表ID
- `enterprise_id` (FK): 企业ID
- `report_type`: 报表类型（资产负债表/利润表/现金流量表）
- `report_date`: 报告日期（年/季/月）
- `item_code`: 报表项目编码
- `item_name`: 报表项目名称
- `item_value`: 项目金额
- `unit`: 单位（元/万元/亿元）
- `is_audited`: 是否审计
- `audit_opinion`: 审计意见

---

#### 4.2.3 穿透式监管模型（12个）

##### 11. 关联交易分析表 (reg_related_party_trade)
```
表名: reg_related_party_trade
分类: 穿透式监管
字段数: 42
更新频率: 每天
记录数: 1256万
```

**核心字段**：
- `trade_id` (PK): 交易ID
- `enterprise_id` (FK): 企业ID
- `related_party_id` (FK): 关联方企业ID
- `trade_type`: 交易类型
- `trade_amount`: 交易金额
- `trade_date`: 交易日期
- `risk_level`: 风险等级

---

##### 12. 资金流向追踪表 (reg_fund_flow_tracking)
```
表名: reg_fund_flow_tracking
分类: 穿透式监管
字段数: 35
更新频率: 实时
记录数: 5678万
```

**核心字段**：
- `flow_id` (PK): 流水ID
- `from_account_id` (FK → dm_account): 转出账户ID
- `to_account_id` (FK → dm_account): 转入账户ID
- `enterprise_id` (FK): 企业ID
- `amount`: 金额
- `direction`: 流向（流入/流出）
- `transaction_time`: 交易时间

---

##### 13. 监管指标定义表 (reg_indicator) ⭐新增
```
表名: reg_indicator
分类: 穿透式监管
字段数: 12
更新频率: 每月
记录数: 16
```

**核心字段**：
- `indicator_id` (PK): 指标ID
- `indicator_code`: 指标编码
- `indicator_name`: 指标名称
- `indicator_category`: 指标分类（资本/流动性/资产质量）
- `numerator_formula`: 分子公式
- `denominator_formula`: 分母公式
- `regulatory_threshold`: 监管阈值
- `warning_threshold`: 预警阈值
- `calc_frequency`: 计算频率（日报/周报/月报）

**16 项监管指标**：
1. CAR - 资本充足率
2. LQR - 流动性比例
3. NAR - 不良资产率
4. NIM - 净息差
5. ROE - 净资产收益率
6. ROA - 总资产收益率
7. LR - 杠杆率
8. ICR - 利息保障倍数
9. FXR - 外汇敞口
10. CNX - 集中度
11. LCR - 流动性覆盖率
12. NSFR - 净稳定资金率
13. AT1P - 一级资本充足率
14. TLARP - 总资本充足率
15. PLR - 不良贷款率
16. DVR - 债务率

---

##### 14. 监管指标数据表 (reg_indicator_data) ⭐新增
```
表名: reg_indicator_data
分类: 穿透式监管
字段数: 10
更新频率: 每天
记录数: 5670
```

**核心字段**：
- `data_id` (PK): 数据ID
- `indicator_id` (FK → reg_indicator): 指标ID
- `enterprise_id` (FK): 企业ID
- `calc_date`: 计算日期
- `indicator_value`: 指标值
- `threshold_value`: 阈值
- `is_compliant`: 是否达标（YES/NO）
- `numerator_value`: 分子值
- `denominator_value`: 分母值

---

##### 15-24. 其他监管表
- 虚假贸易识别表 (reg_false_trade_detection)
- 股权穿透表 (reg_equity_penetration)
- 货物运输追踪表 (reg_goods_transport)
- 合同履约监控表 (reg_contract_performance)
- 多层嵌套交易识别表 (reg_nested_transaction)
- 大额资金监测表 (reg_large_amount_monitor)
- 异常交易行为识别表 (reg_abnormal_transaction)

#### 4.2.4 全面风险管理模型（23个）

##### 25. 风险事件表 (risk_event) ⭐新增
```
表名: risk_event
分类: 风险管理
字段数: 18
更新频率: 实时
记录数: 1250
```

**核心字段**：
- `event_id` (PK): 事件ID
- `event_type`: 事件类型（信用/市场/操作/流动性/合规/声誉/战略）
- `event_level`: 事件等级（重大/较大/一般/较小）
- `enterprise_id` (FK): 关联企业ID
- `occur_date`: 发生日期
- `discover_date`: 发现日期
- `impact_amount`: 涉及金额
- `loss_amount`: 损失金额
- `event_desc`: 事件描述
- `disposition_status`: 处置状态（待处置/处置中/已完成）
- `disposition_person`: 处置人
- `due_date`: 要求完成时间
- `actual_complete_date`: 实际完成日期
- `disposition_measures`: 处置措施

---

##### 26. 压力测试情景库表 (stress_scenario) ⭐新增
```
表名: stress_scenario
分类: 风险管理
字段数: 9
更新频率: 每月
记录数: 45
```

**核心字段**：
- `scenario_id` (PK): 情景ID
- `scenario_code`: 情景编码
- `scenario_name`: 情景名称
- `scenario_type`: 情景类型（历史/假设/反向）
- `probability`: 发生概率
- `severity`: 严重程度（极端/严重/中等/轻微）
- `description`: 情景描述
- `shock_params`: 冲击参数（JSON 格式）
  ```json
  {
    "deposit_loss_rate": 0.30,      // 存款流失率30%
    "asset_shrink_rate": 0.20,      // 资产缩水率20%
    "funding_cost_increase": 0.50,   // 融资成本上升50bp
    "funding_restrict": true         // 同业融资受限
  }
  ```
- `status`: 状态（启用/停用）

---

##### 27. 投资组合表 (portfolio) ⭐新增
```
表名: portfolio
分类: 风险管理
字段数: 9
更新频率: 每天
记录数: 1250
```

**核心字段**：
- `portfolio_id` (PK): 组合ID
- `portfolio_code`: 组合编码
- `portfolio_name`: 组合名称
- `portfolio_type`: 组合类型（债券/股票/衍生品/混合）
- `enterprise_id` (FK): 企业ID
- `total_value`: 组合总市值
- `duration`: 组合久期
- `convexity`: 组合凸性
- `status`: 状态（正常/冻结/清算）

**功能支撑**：市场风险计量

---

##### 28. 金融工具表 (financial_instrument) ⭐新增
```
表名: financial_instrument
分类: 风险管理
字段数: 11
更新频率: 每周
记录数: 3450
```

**核心字段**：
- `instrument_id` (PK): 工具ID
- `instrument_code`: 工具编码
- `instrument_name`: 工具名称
- `instrument_type`: 工具类型（债券/股票/期权/期货/互换）
- `underlying_asset`: 标的资产
- `currency`: 币种
- `face_value`: 面值
- `issue_date`: 发行日期
- `maturity_date`: 到期日期
- `coupon_rate`: 票面利率
- `status`: 状态（存续/到期/违约）

---

##### 29. G21流动性缺口表 (g21_liquidity_gap) ⭐新增
```
表名: g21_liquidity_gap
分类: 风险管理
字段数: 10
更新频率: 每天
记录数: 8900
```

**核心字段**：
- `gap_id` (PK): 缺口ID
- `enterprise_id` (FK): 企业ID
- `report_date`: 报告日期
- `time_bucket`: 期限档位（隔夜/7天/1月/3月/6月/1年/2年/5年以上）
- `asset_amount`: 资产金额
- `liability_amount`: 负债金额
- `gap_amount`: 缺口金额
- `gap_ratio`: 缺口率（%）
- `cumulative_gap`: 累计缺口
- `is_warning`: 是否预警（YES/NO）

**功能支撑**：流动性风险管理

---

##### 30-47. 其他风险管理表
- 企业风险评分表 (risk_enterprise_score)
- 风险预警表 (risk_alert)
- 风险指标表 (risk_indicator)
- 信用风险计量表 (risk_credit_measurement)
- 流动性风险表 (risk_liquidity)
- 市场风险计量表 (risk_market_measurement)
- 操作风险损失数据表 (risk_operational_loss)
- 压力测试表 (risk_stress_test)
- 风险集中度分析表 (risk_concentration)
- 资本充足率计算表 (risk_capital_adequacy)
- 风险暴露计量表 (risk_exposure)
- 风险缓释表 (risk_mitigation)
- 风险关联图谱表 (risk_network_graph)
- 风险偏好设置表 (risk_appetite)
- 风险报告表 (risk_report)

#### 4.2.5 自助分析模型（7个）

##### 48. 指标定义表 (ana_indicator_definition)
```
表名: ana_indicator_definition
分类: 自助分析
字段数: 38
更新频率: 每周
记录数: 1250
```

**核心字段**：
- `indicator_id` (PK): 指标ID
- `indicator_code`: 指标编码
- `indicator_name`: 指标名称
- `indicator_type`: 指标类型（基础型/公式型/聚合型/衍生型）
- `category`: 指标分类
- `formula`: 计算公式
- `data_source`: 数据来源
- `unit`: 单位

---

##### 49. 指标数据表 (ana_indicator_data)
```
表名: ana_indicator_data
分类: 自助分析
字段数: 22
更新频率: 每天
记录数: 1.2亿
```

**核心字段**：
- `data_id` (PK): 数据ID
- `indicator_id` (FK → ana_indicator_definition): 指标ID
- `enterprise_id` (FK): 企业ID
- `data_date`: 数据日期
- `data_value`: 指标值
- `data_dimension`: 数据维度

---

##### 50. 报告定义表 (ana_report_definition)
```
表名: ana_report_definition
分类: 自助分析
字段数: 28
更新频率: 每周
记录数: 156
```

**核心字段**：
- `report_id` (PK): 报告ID
- `report_code`: 报告编码
- `report_name`: 报告名称
- `report_type`: 报告类型（月报/季报/年报/专项）
- `template`: 报告模板
- `data_source`: 数据源配置

---

##### 51. 报表数据表 (ana_report_data)
```
表名: ana_report_data
分类: 自助分析
字段数: 18
更新频率: 每天
记录数: 890万
```

**核心字段**：
- `data_id` (PK): 数据ID
- `report_id` (FK → ana_report_definition): 报告ID
- `generate_time`: 生成时间
- `report_content`: 报告内容
- `status`: 状态

---

### 4.3 数据关系图

#### 4.3.1 核心实体关系

```
dm_enterprise_base (企业基础信息)
├── dm_account (账户信息)
│   └── reg_fund_flow_tracking (资金流向)
│       └── risk_alert (风险预警)
├── dm_shareholder (股东信息)
│   └── reg_equity_penetration (股权穿透)
├── dm_financial_statement (财务报表)
│   └── risk_enterprise_score (风险评分)
├── dm_relation_graph (网络关系)
│   └── risk_network_graph (风险关联图谱)
└── reg_indicator_data (监管指标数据)
    └── risk_capital_adequacy (资本充足率)

stress_scenario (压力情景)
└── risk_stress_test (压力测试)

portfolio (投资组合) + financial_instrument (金融工具)
└── risk_market_measurement (市场风险计量)

dm_industry (行业分类) + dm_region (地区分类)
└── risk_concentration (风险集中度)
```

#### 4.3.2 外键关系完整性

**外键总数**: 30+ 个
**外键完整性**: 100%
**索引覆盖率**: 95%+

---

## 五、功能模块详解

### 5.1 数据管理模块（7个页面）

#### 5.1.1 数据源管理
**路由**: `/data/sources`
**文件**: `src/views/data/DataSources.vue`

**功能**：
- 数据源 CRUD 操作（增删改查）
- 数据源连接测试
- 数据源状态监控（正常/异常）
- 数据同步配置

**数据模型**：
- Mock 数据：`utils/mockData.js` 中的 `dataSources`
- 支持的数据源类型：MySQL、Oracle、PostgreSQL、API、文件等

---

#### 5.1.2 指标管理
**路由**: `/data/indicators`
**文件**: `src/views/data/Indicators.vue`

**功能**：
- 指标分类管理（基础型/公式型/聚合型/衍生型）
- 指标定义（名称、编码、公式、数据源）
- 指标计算（手动触发/定时计算）
- 指标版本管理
- 指标数据查询

**数据模型**：
- 指标定义：`ana_indicator_definition`
- 指标数据：`ana_indicator_data`

**技术实现**：
```javascript
// services/metricService.js
export const indicators = [
  {
    id: 'IND001',
    name: '资本充足率',
    code: 'CAR',
    type: '公式型',
    formula: '(tier1_capital + tier2_capital) / risk_weighted_assets * 100',
    unit: '%',
    category: '监管指标'
  }
  // ... 更多指标
]
```

---

#### 5.1.3 数据质量
**路由**: `/data/quality`
**文件**: `src/views/data/DataQuality.vue`

**功能**：
- 数据质量统计（完整性/准确性/及时性/一致性）
- 质量检查规则配置
- 质量检查结果展示
- 质量问题整改跟踪

**质量维度**：
- 完整性：字段缺失率、记录缺失率
- 准确性：数据格式校验、业务规则校验
- 及时性：数据延迟监控
- 一致性：跨数据源一致性校验

---

#### 5.1.4 组织穿透
**路由**: `/data/penetration`
**文件**: `src/views/data/Penetration.vue`

**功能**：
- 组织树展示（支持多层级展开/折叠）
- 组织资产分布分析
- 组织穿透路径查询
- 组织导出

**数据模型**：
- 组织架构：`dm_organization`
- 企业基础信息：`dm_enterprise_base`

**可视化**：
- Element Plus `<el-tree>` 组件
- ECharts 树图组件

---

#### 5.1.5 维度管理
**路由**: `/data/dimensions`
**文件**: `src/views/data/Dimensions.vue`

**功能**：
- 维度定义（时间/地区/行业/企业等）
- 维度值管理
- 维度层级配置
- 维度关联管理

**内置维度**：
- 时间维度（年/季/月/周/日）
- 地区维度（省/市/区县）
- 行业维度（一/二/三级行业）
- 企业维度（集团/成员）

---

#### 5.1.6 宽表管理
**路由**: `/data/wide-tables`
**文件**: `src/views/data/WideTables.vue`

**功能**：
- 数据模型列表展示（51个模型）
- 模型详情查看（表结构/字段/关系/数据预览/码值字典）
- 模型编辑
- 模型删除

**核心功能**：
1. **分类展示**：按公共/企业/监管/风险/分析 5 大类展示
2. **表结构设计**：显示主键(PK)、外键(FK)、索引(IDX)
3. **表关联关系**：ERD 关系图展示
4. **数据预览**：模拟数据预览
5. **码值字典**：字典值查看

---

#### 5.1.7 图表组件库
**路由**: `/data/chart-components`
**文件**: `src/views/data/ChartComponents.vue`

**功能**：
- 图表组件分类展示（基础图表/关系图表/高级图表）
- 图表组件预览
- 图表参数配置
- 图表组件使用示例

**支持的图表类型**（20+）：
- 基础图表：柱状图、折线图、饼图、散点图、雷达图
- 关系图表：桑基图、力导向图、关系图
- 地理图表：地图、热力图、飞线图
- 高级图表：仪表盘、漏斗图、词云、图表组合

---

### 5.2 规则管理模块（8个页面）

#### 5.2.1 规则配置
**路由**: `/rules/config`
**文件**: `src/views/rules/RuleConfig.vue`

**功能**：
- 规则类型：阈值规则、趋势规则、关系规则
- 规则配置（条件/阈值/动作）
- 规则启用/停用
- 规则测试

**规则类型示例**：
```javascript
// 阈值规则
{
  name: '资本充足率预警',
  condition: 'CAR < 10.5',
  action: '预警',
  level: '严重'
}

// 趋势规则
{
  name: '净利润连续下降',
  condition: 'net_profit.trend() === "down" for 3 months',
  action: '预警',
  level: '重要'
}

// 关系规则
{
  name: '关联交易超限',
  condition: 'related_party_trade.amount > 10000000',
  action: '预警',
  level: '一般'
}
```

---

#### 5.2.2 脚本管理
**路由**: `/rules/scripts`
**文件**: `src/views/rules/ScriptManagement.vue`

**功能**：
- 脚本上传（Python/SQL）
- 脚本编辑器（语法高亮）
- 脚本执行
- 执行结果查看

**脚本类型**：
- 数据清洗脚本
- 数据计算脚本
- 规则检查脚本
- 报告生成脚本

---

#### 5.2.3 规则集市
**路由**: `/rules/market`
**文件**: `src/views/rules/RuleMarket.vue`

**功能**：
- 规则模板浏览
- 规则模板订阅
- 自定义规则发布
- 规则评价

---

#### 5.2.4-5.2.8 其他规则管理页面
- 调度推送管理
- 规则执行结果管理
- 第三方模型结果接入
- 智能审核规则配置
- 预警流程配置

---

### 5.3 预警信号中心（5个页面）

#### 5.3.1 信号管理
**路由**: `/alert/signals`
**文件**: `src/views/alert/SignalManagement.vue`

**功能**：
- 预警信号列表
- 预警详情查看
- 预警处置（确认/忽略/转办）
- 预警历史查询

**预警等级**：
- 严重（红色）
- 重要（橙色）
- 一般（黄色）
- 提示（蓝色）

---

#### 5.3.2 预警看板
**路由**: `/alert/dashboard`
**文件**: `src/views/alert/AlertDashboard.vue`

**功能**：
- 预警统计（按等级/类型/部门）
- 预警趋势图
- 预警时间线
- 待办预警列表

**可视化**：
- ECharts 柱状图（预警统计）
- ECharts 折线图（预警趋势）
- ECharts 时间轴（预警事件）

---

#### 5.3.3-5.3.5 其他预警页面
- 预警分拣规则
- 预警分发管理
- 预警历史查询

---

### 5.4 穿透式监管模块（9个页面）

#### 5.4.1 监管总览
**路由**: `/regulatory/overview`
**文件**: `src/views/regulatory/RegulatoryOverview.vue`

**功能**：
- 企业集团全景视图
- 风险热力图
- 专题入口（财务风险/关联交易/资金流向等）
- 关键指标卡片

**可视化**：
- ECharts 热力图
- ECharts 仪表盘
- 数据卡片组件

---

#### 5.4.2 关联交易分析
**路由**: `/regulatory/related-party`
**文件**: `src/views/regulatory/RelatedPartyTrade.vue`

**功能**：
- 关联交易列表
- 关联交易网络图（力导向图）
- 交易详情查看
- 异常交易标识

**数据模型**：`reg_related_party_trade`

**可视化**：
- ECharts Graph 关系图
- Element Plus 表格

---

#### 5.4.3 资金流向分析
**路由**: `/regulatory/fund-flow`
**文件**: `src/views/regulatory/FundFlow.vue`

**功能**：
- 资金流向桑基图
- 资金流水列表
- 资金链路追踪
- 异常流向识别

**数据模型**：
- `reg_fund_flow_tracking`
- `dm_account`

**可视化**：
- ECharts Sankey 桑基图
- Element Plus 表格

---

#### 5.4.4-5.4.9 其他监管页面
- 智能报告
- 假贸易识别
- 资本管理
- 债务风险分析
- 财务问题追踪

---

### 5.5 全面风险管理模块（11个页面）

#### 5.5.1 风险驾驶舱
**路由**: `/risk/cockpit`
**文件**: `src/views/risk/RiskCockpit.vue`

**功能**：
- 全面风险管理大屏
- 7 大风险类型总览
- 风险预警信号
- 关键风险指标仪表盘
- 风险事件滚动

**设计特点**：
- 大屏展示（1920x1080+）
- 深色主题
- 实时数据刷新
- 自动轮播

**可视化**：
- 20+ ECharts 图表
- 数据卡片组件
- 滚动文字组件

---

#### 5.5.2 信用风险管理
**路由**: `/risk/credit`
**文件**: `src/views/risk/CreditRisk.vue`

**功能**：
- 信用评级管理
- PD/LGD/EAD 计量
- 信用风险暴露
- 信用风险报告

**数据模型**：
- `risk_credit_measurement`
- `risk_exposure`
- `risk_mitigation`

---

#### 5.5.3 市场风险管理
**路由**: `/risk/market`
**文件**: `src/views/risk/MarketRisk.vue`

**功能**：
- VaR 计算（1日/10日）
- 敏感度分析（Delta/Gamma/Vega）
- 压力测试
- 市场风险报告

**数据模型**：
- `risk_market_measurement`
- `portfolio`
- `financial_instrument`

---

#### 5.5.4-5.5.11 其他风险管理页面
- 操作风险
- 合规风险
- 声誉风险
- 战略风险
- 流动性风险
- 压力测试
- 风险事件
- 成员评估
- 政策查询

---

### 5.6 自助分析模块（6个页面）

#### 5.6.1 指标超市
**路由**: `/analysis/market`
**文件**: `src/views/analysis/IndicatorMarket.vue`

**功能**：
- 指标分类浏览
- 指标搜索
- 指标预览
- 添加到已选面板
- 指标对比分析

**数据模型**：
- `ana_indicator_definition`
- `ana_indicator_data`

---

#### 5.6.2 自定义画布
**路由**: `/analysis/canvas`
**文件**: `src/views/analysis/CustomCanvas.vue`

**功能**：
- 拖拽式图表编辑
- 图表类型选择（20+ 图表）
- 图表配置（数据源/样式/布局）
- 画布保存/加载
- 导出分析报告

**技术实现**：
- VueDraggable 可拖拽组件
- ECharts 动态渲染
- 画布快照功能

---

#### 5.6.3 关系图谱
**路由**: `/analysis/graph`
**文件**: `src/views/analysis/RelationGraph.vue`

**功能**：
- 力导向图展示
- 节点搜索
- 路径分析
- 关系类型过滤

**数据模型**：
- `dm_relation_graph`
- `risk_network_graph`

**可视化**：
- ECharts Graph 力导向图
- 支持缩放/平移
- 节点点击高亮

---

#### 5.6.4-5.6.6 其他自助分析页面
- 二级单位分析
- 外部伙伴分析
- 成员企业管理

---

### 5.7 其他功能模块

#### 5.7.1 集成管理模块（7个页面）
- 应用接入（OAuth）
- 大模型配置
- 认证管理
- 首页配置
- MCP 注册
- 知识库
- 数据接口

#### 5.7.2 系统管理模块（6个页面）
- 用户管理
- 角色管理
- 审计日志
- 组织管理
- 权限管理
- 数据字典

---

## 六、设计系统

### 6.1 设计系统概述

本项目采用**统一的设计系统**，确保所有页面和组件的一致性。

设计系统文档：
- `DESIGN_SYSTEM_STRUCTURE.md` - 设计系统结构
- `DESIGN_SYSTEM_QUICK_REF.md` - 快速参考指南
- `DESIGN_SYSTEM_MIGRATION_GUIDE.md` - 迁移指南
- `DESIGN_SYSTEM_IMPLEMENTATION_SUMMARY.md` - 实施总结

### 6.2 设计 Token

#### 6.2.1 颜色系统
```scss
// 主色调
$primary: #409eff;        // 主色（蓝色）
$success: #67c23a;        // 成功（绿色）
$warning: #e6a23c;        // 警告（橙色）
$danger: #f56c6c;         // 危险（红色）
$info: #909399;          // 信息（灰色）

// 中性色
$text-primary: #303133;   // 主文本
$text-regular: #606266;   // 常规文本
$text-secondary: #909399; // 次要文本
$border-color: #dcdfe6;   // 边框颜色
$bg-color: #f5f7fa;        // 背景色

// 风险等级颜色
$risk-high: #f56c6c;       // 高风险（红色）
$risk-medium: #e6a23c;     // 中风险（橙色）
$risk-low: #67c23a;        // 低风险（绿色）
```

#### 6.2.2 字体系统
```scss
$font-size-base: 14px;
$font-size-small: 12px;
$font-size-large: 16px;
$font-size-h1: 24px;
$font-size-h2: 20px;
$font-size-h3: 18px;

$font-family-primary: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
$font-family-mono: 'Courier New', 'Monaco', 'Consolas', monospace;
```

#### 6.2.3 间距系统
```scss
$spacing-xs: 4px;
$spacing-sm: 8px;
$spacing-md: 12px;
$spacing-lg: 16px;
$spacing-xl: 20px;
$spacing-xxl: 24px;
```

#### 6.2.4 圆角系统
```scss
$border-radius-base: 4px;
$border-radius-small: 2px;
$border-radius-large: 8px;
$border-radius-circle: 50%;
```

#### 6.2.5 阴影系统
```scss
$box-shadow-base: 0 2px 4px rgba(0, 0, 0, 0.12);
$box-shadow-light: 0 1px 2px rgba(0, 0, 0, 0.06);
$box-shadow-dark: 0 4px 8px rgba(0, 0, 0, 0.16);
```

### 6.3 组件样式规范

#### 6.3.1 卡片组件
```scss
.stat-card {
  padding: 16px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.12);
  transition: all 0.3s;

  &:hover {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.16);
    transform: translateY(-2px);
  }
}
```

#### 6.3.2 表格组件
```scss
.data-table {
  .el-table__row {
    cursor: pointer;

    &:hover {
      background-color: #f5f7fa;
    }
  }

  // 主键行样式
  .primary-row {
    background-color: #fef0f0;
  }

  // 外键行样式
  .foreign-row {
    background-color: #fdf6ec;
  }
}
```

### 6.4 主题定制

#### 6.4.1 Element Plus 主题覆盖
```scss
// element-variables.scss
@forward 'element-plus/theme-chalk/src/common/var.scss' with (
  $colors: (
    'primary': (
      'base': #409eff,
    ),
    'success': (
      'base': #67c23a,
    ),
    'warning': (
      'base': #e6a23c,
    ),
    'danger': (
      'base': #f56c6c,
    ),
    'info': (
      'base': #909399,
    ),
  ),
);
```

#### 6.4.2 暗色主题（未实现，可扩展）
```scss
// dark-theme.scss (预留)
$dark-bg: #1a1a1a;
$dark-text: #e5e5e5;
$dark-border: #4c4d4f;
```

---

## 七、开发指南

### 7.1 环境准备

#### 7.1.1 Node.js 安装
本项目需要 Node.js 16.x 或更高版本。

安装指南请参考：`Node.js安装指南.md`

**推荐安装方式**：
```bash
# macOS (使用 Homebrew)
brew install node

# Windows (使用 nvm-windows)
nvm install latest

# Linux (使用 nvm)
curl -o- https://raw.githubusercontent.com/nvm-sh/nvm/v0.39.0/install.sh | bash
nvm install --lts
```

#### 7.1.2 依赖安装
```bash
# 克隆项目
git clone <repository-url>
cd 穿透式监管平台前端原型

# 安装依赖
npm install

# 或使用 pnpm（推荐）
pnpm install
```

#### 7.1.3 开发工具推荐
- **IDE**: VSCode + Volar (Vue 3 扩展)
- **浏览器**: Chrome DevTools
- **API 测试**: Postman
- **版本控制**: Git

### 7.2 本地开发

#### 7.2.1 启动开发服务器
```bash
# 启动开发服务器
npm run dev

# 或者使用 pnpm
pnpm dev
```

访问：http://localhost:3000

#### 7.2.2 构建生产版本
```bash
# 构建
npm run build

# 预览构建结果
npm run preview
```

#### 7.2.3 代码规范
```bash
# ESLint 检查
npm run lint

# ESLint 自动修复
npm run lint --fix
```

### 7.3 组件开发规范

#### 7.3.1 组件命名
```
PascalCase: 单文件组件名称
kebab-case: 组件目录名称
camelCase: JS 变量/函数名
SCSS: BEM 命名规范（Block__Element--Modifier）
```

**示例**：
```
组件文件: RiskDashboard.vue
组件目录: risk-dashboard/
CSS 类名: .risk-dashboard__title--large
```

#### 7.3.2 组件结构模板
```vue
<template>
  <div class="component-name">
    <!-- 模板内容 -->
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'

// 响应式状态
const state = ref(null)

// 计算属性
const computedValue = computed(() => {
  return state.value
})

// 生命周期
onMounted(() => {
  // 初始化逻辑
})

// 方法
const handleClick = () => {
  // 处理逻辑
}
</script>

<style scoped lang="scss">
.component-name {
  // 组件样式
}
</style>
```

#### 7.3.3 Props 定义规范
```javascript
const props = defineProps({
  // 基础类型
  title: {
    type: String,
    required: true,
    default: ''
  },

  // 对象类型
  config: {
    type: Object,
    default: () => ({})
  },

  // 数组类型
  items: {
    type: Array,
    default: () => []
  }
})
```

### 7.4 状态管理

#### 7.4.1 Store 定义
```javascript
// store/modules/user.js
import { defineStore } from 'pinia'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: '',
    userInfo: null
  }),

  getters: {
    isLoggedIn: (state) => !!state.token
  },

  actions: {
    login(credentials) {
      // 登录逻辑
      return new Promise((resolve, reject) => {
        // API 调用
      })
    }
  }
})
```

#### 7.4.2 Store 使用
```vue
<script setup>
import { useUserStore } from '@/store/modules/user'

const userStore = useUserStore()

// 获取状态
const userName = computed(() => userStore.userName)

// 调用 action
const handleLogin = () => {
  userStore.login(credentials)
}
</script>
```

### 7.5 路由开发规范

#### 7.5.1 路由配置
```javascript
{
  path: '/risk/:type',
  name: 'RiskDetail',
  component: () => import('@/views/risk/RiskDetail.vue'),
  meta: {
    title: '风险管理详情',
    requiresAuth: true,
    icon: 'Warning'
  }
}
```

#### 7.5.2 路由参数获取
```vue
<script setup>
import { useRoute } from 'vue-router'

const route = useRoute()
const riskType = route.params.type
</script>
```

### 7.6 API 调用规范

#### 7.6.1 Service 层封装
```javascript
// services/api.js
import request from '@/utils/request'

export default {
  // 获取数据列表
  getList(params) {
    return request.get('/api/list', { params })
  },

  // 创建数据
  create(data) {
    return request.post('/api/create', data)
  },

  // 更新数据
  update(id, data) {
    return request.put(`/api/${id}`, data)
  },

  // 删除数据
  delete(id) {
    return request.delete(`/api/${id}`)
  }
}
```

#### 7.6.2 组件中调用
```vue
<script setup>
import api from '@/services/api'

const loadData = async () => {
  try {
    const res = await api.getList({ page: 1, size: 10 })
    console.log(res.data)
  } catch (error) {
    console.error(error)
  }
}
</script>
```

### 7.7 Mock 数据开发

#### 7.7.1 Mock 数据定义
```javascript
// utils/mockData.js
export const mockData = {
  users: [
    {
      id: 1,
      name: 'admin',
      role: 'admin',
      status: 'active'
    }
  ],

  indicators: [
    {
      id: 'IND001',
      name: '资本充足率',
      code: 'CAR',
      value: 12.5,
      unit: '%'
    }
  ]
}
```

#### 7.7.2 Mock 数据使用
```javascript
import { mockData } from '@/utils/mockData'

// 直接使用
const users = ref(mockData.users)

// 模拟 API 调用
const fetchUsers = async () => {
  // 模拟网络延迟
  await new Promise(resolve => setTimeout(resolve, 500))
  return mockData.users
}
```

### 7.8 调试技巧

#### 7.8.1 Vue DevTools
- 组件状态查看
- Pinia 状态管理
- 路由调试
- 性能分析

#### 7.8.2 浏览器 DevTools
- Network 面板（查看 API 请求）
- Console 面板（查看日志）
- Elements 面板（检查 DOM）

---

## 八、部署说明

### 8.1 生产环境构建

#### 8.1.1 构建命令
```bash
# 构建
npm run build

# 输出目录：dist/
```

#### 8.1.2 构建产物
```
dist/
├── index.html              # 入口 HTML
├── assets/                # 静态资源
│   ├── *.js              # 打包后的 JS 文件
│   ├── *.css             # 打包后的 CSS 文件
│   └── *.png/svg        # 图片资源
└── favicon.ico
```

### 8.2 部署方式

#### 8.2.1 Nginx 部署
```nginx
server {
  listen 80;
  server_name example.com;
  root /var/www/regulatory-platform;

  location / {
    try_files $uri $uri/ /index.html;
  }

  location /api {
    proxy_pass http://backend-server:8080;
  }
}
```

#### 8.2.2 Docker 部署
```dockerfile
# Dockerfile
FROM node:16-alpine as builder
WORKDIR /app
COPY package*.json ./
RUN npm ci --only=production
COPY . .
RUN npm run build

FROM nginx:alpine
COPY --from=builder /app/dist /usr/share/nginx/html
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
```

```bash
# 构建镜像
docker build -t regulatory-platform .

# 运行容器
docker run -p 80:80 regulatory-platform
```

### 8.3 环境变量配置

#### 8.3.1 环境变量文件
```bash
# .env.production
VITE_API_BASE_URL=https://api.example.com
VITE_APP_TITLE=穿透式监管智能分析平台
VITE_APP_VERSION=1.0.0
```

#### 8.3.2 使用环境变量
```javascript
const apiBaseUrl = import.meta.env.VITE_API_BASE_URL
```

### 8.4 性能优化建议

#### 8.4.1 代码层面
- 路由懒加载：`defineAsyncComponent`
- 组件按需加载
- 图片懒加载
- 防抖节流

#### 8.4.2 构建层面
- Gzip 压缩
- Tree-shaking
- Code splitting
- Minification

#### 8.4.3 服务器层面
- 启用 Gzip
- 配置 CDN
- 设置缓存策略

---

## 附录

### A. 快速参考

#### A.1 技术栈速查
- Vue 3.3.4
- Element Plus (最新版)
- ECharts 5.x
- Vite 4.5.14
- Pinia (最新版)
- Vue Router 4
- Axios

#### A.2 常用命令
```bash
# 安装依赖
npm install

# 启动开发服务器
npm run dev

# 构建生产版本
npm run build

# 代码检查
npm run lint

# 代码格式化
npm run format
```

#### A.3 路由路径速查
详见：`快速访问指南.md`

### B. 相关文档索引

- **README.md** - 项目概述和快速开始
- **项目交付说明.md** - 功能模块详细说明
- **架构实施总结.md** - 架构设计说明
- **Node.js安装指南.md** - 环境搭建指南
- **DESIGN_SYSTEM_*.md** - 设计系统文档（4个）

### C. 问题反馈

如有问题或建议，请通过以下方式反馈：

- 提交 Issue
- 发送邮件至项目维护团队
- 查看项目 Wiki

---

**文档版本**: v1.0
**最后更新**: 2026-02-02
**维护者**: 项目开发团队
