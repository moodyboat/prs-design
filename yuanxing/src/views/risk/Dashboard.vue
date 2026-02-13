<template>
  <div class="risk-dashboard">
    <!-- 全风驾驶舱头部 -->
    <div class="dashboard-header">
      <div class="header-content">
        <h1 class="dashboard-title">全面风险管理驾驶舱</h1>
        <div class="header-info">
          <span class="update-time">数据更新时间：{{ updateTime }}</span>
          <el-button type="primary" @click="refreshData" :loading="refreshing">
            <el-icon><Refresh /></el-icon>
            刷新数据
          </el-button>
        </div>
      </div>
    </div>

    <!-- 关键监管指标监测 -->
    <el-card class="metrics-card">
      <template #header>
        <div class="card-header">
          <span>关键监管指标监测（16项）</span>
          <div class="header-actions">
            <el-tag type="info" size="small">点击指标查看详情和穿透分析</el-tag>
            <el-button type="primary" size="small" @click="$router.push('/system/data-manager')">
              <el-icon><Setting /></el-icon>
              数据管理
            </el-button>
          </div>
        </div>
      </template>
      <div class="metrics-grid">
        <div
          v-for="metric in keyMetricsWithAlerts"
          :key="metric.id"
          class="metric-item"
          :class="`metric-${metric.level}`"
          @click="goToMetricDetail(metric)"
        >
          <div class="metric-icon">
            <el-icon :size="28">
              <component :is="metric.icon" />
            </el-icon>
          </div>
          <div class="metric-info">
            <div class="metric-value">{{ metric.value }}</div>
            <div class="metric-name">{{ metric.name }}</div>
            <div class="metric-trend" :class="metric.trendClass">
              <el-icon :size="14"><component :is="metric.trendIcon" /></el-icon>
              <span>{{ metric.trend }}</span>
            </div>
          </div>
          <div class="metric-hint">
            <el-icon><ArrowRight /></el-icon>
            点击查看详情
          </div>
        </div>
      </div>
    </el-card>

    <!-- 监管评级定量指标分析 -->
    <el-card class="rating-card">
      <template #header>
        <div class="card-header">
          <span>监管评级定量指标（18项）- 自动得分计算</span>
          <div class="header-actions">
            <el-tag type="success" size="small">总得分: {{ totalRatingScore }}分</el-tag>
            <el-tag :type="getFinalRatingTagType(finalRating)" size="large" style="font-size: 14px;">最终评级: {{ finalRating }}</el-tag>
          </div>
        </div>
      </template>
      <el-row :gutter="20">
        <el-col :xs="24" :sm="12" :md="8" :lg="6" v-for="indicator in ratingIndicators" :key="indicator.code">
          <div class="rating-indicator-card" :class="`rating-${indicator.scoreLevel}`">
            <div class="indicator-header">
              <span class="indicator-code">{{ indicator.code }}</span>
              <el-tag :type="getScoreTagType(indicator.score)" size="small">{{ indicator.score }}分</el-tag>
            </div>
            <div class="indicator-name">{{ indicator.name }}</div>
            <div class="indicator-value">{{ indicator.value }}</div>
            <div class="indicator-footer">
              <span class="indicator-weight">权重 {{ indicator.weight }}%</span>
              <span class="indicator-desc">{{ indicator.description }}</span>
            </div>
            <div class="score-bar">
              <div class="score-bar-fill" :style="{ width: `${indicator.score}%`, backgroundColor: getScoreColor(indicator.score) }"></div>
            </div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 八大风险实时监控仪表板 -->
    <el-card class="risk-monitor-card">
      <template #header>
        <div class="card-header">
          <span>八大风险实时监控</span>
          <el-radio-group v-model="monitorPeriod" size="small">
            <el-radio-button label="day">今日</el-radio-button>
            <el-radio-button label="week">本周</el-radio-button>
            <el-radio-button label="month">本月</el-radio-button>
          </el-radio-group>
        </div>
      </template>
      <el-row :gutter="20">
        <el-col :xs="24" :sm="12" :md="8" :lg="6" v-for="risk in eightRisks" :key="risk.id">
          <div class="risk-monitor-item" @click="goToRiskDetail(risk.path)">
            <div class="risk-gauge-container">
              <div :ref="el => setGaugeRef(el, risk.id)" class="risk-gauge"></div>
              <div class="risk-score">{{ risk.score }}分</div>
            </div>
            <div class="risk-info">
              <h4>{{ risk.name }}</h4>
              <el-tag :type="getRiskTagType(risk.level)" size="small">{{ risk.level }}</el-tag>
            </div>
            <div class="risk-stats">
              <div class="stat-item">
                <span class="label">预警数</span>
                <span class="value">{{ risk.alertCount }}</span>
              </div>
              <div class="stat-item">
                <span class="label">事件数</span>
                <span class="value">{{ risk.eventCount }}</span>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 年度主要经营指标预算执行 -->
    <el-row :gutter="20" class="budget-row">
      <el-col :xs="24" :md="16">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>年度主要经营指标预算执行</span>
              <el-select v-model="budgetYear" size="small" style="width: 120px">
                <el-option label="2024年" value="2024" />
                <el-option label="2023年" value="2023" />
              </el-select>
            </div>
          </template>
          <div ref="budgetChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="8">
        <el-card>
          <template #header>
            <span>公司主要业务监控</span>
          </template>
          <div ref="businessChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 各业务板块收入利润明细 -->
    <el-card class="business-detail-card">
      <template #header>
        <div class="card-header">
          <span>各业务板块收入利润明细</span>
          <el-radio-group v-model="businessViewMode" size="small">
            <el-radio-button label="summary">汇总</el-radio-button>
            <el-radio-button label="detail">详细</el-radio-button>
          </el-radio-group>
        </div>
      </template>
      <el-table :data="businessSegmentData" stripe>
        <el-table-column prop="name" label="业务板块" width="120" />
        <el-table-column label="收入" align="right">
          <el-table-column prop="income.current" label="当前（亿）" width="100" align="right" />
          <el-table-column prop="income.budget" label="预算（亿）" width="100" align="right" />
          <el-table-column prop="income.completion" label="完成率" width="80" align="right">
            <template #default="{ row }">
              <el-tag :type="getCompletionTagType(row.income.completion)">{{ row.income.completion }}%</el-tag>
            </template>
          </el-table-column>
        </el-table-column>
        <el-table-column label="利润" align="right">
          <el-table-column prop="profit.current" label="当前（亿）" width="100" align="right" />
          <el-table-column prop="profit.budget" label="预算（亿）" width="100" align="right" />
          <el-table-column prop="profit.completion" label="完成率" width="80" align="right">
            <template #default="{ row }">
              <el-tag :type="getCompletionTagType(row.profit.completion)">{{ row.profit.completion }}%</el-tag>
            </template>
          </el-table-column>
        </el-table-column>
        <el-table-column prop="balance" label="余额（亿）" width="100" align="right" />
        <el-table-column prop="avgRate" label="平均收益率%" width="120" align="right" />
      </el-table>
    </el-card>

    <!-- 客户群分析 -->
    <el-row :gutter="20" class="customer-row">
      <el-col :xs="24" :md="16">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>客户群分析</span>
              <el-select v-model="customerSegmentType" size="small" style="width: 150px">
                <el-option label="按价值贡献" value="value" />
                <el-option label="按信用等级" value="credit" />
                <el-option label="按风险等级" value="risk" />
              </el-select>
            </div>
          </template>
          <div ref="customerSegmentChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="8">
        <el-card>
          <template #header>
            <span>客户群统计</span>
          </template>
          <div class="customer-stats">
            <div v-for="(segment, key) in customerSegments" :key="key" class="customer-stat-item">
              <div class="stat-header">
                <span class="stat-name">{{ segment.name }}</span>
                <el-tag :type="getCustomerTagType(segment.level)" size="small">
                  {{ segment.count }}家
                </el-tag>
              </div>
              <div class="stat-metrics">
                <div class="stat-metric">
                  <span class="label">{{ segment.metric1Label }}</span>
                  <span class="value">{{ segment.metric1Value }}</span>
                </div>
                <div class="stat-metric" v-if="segment.metric2Label">
                  <span class="label">{{ segment.metric2Label }}</span>
                  <span class="value">{{ segment.metric2Value }}</span>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 各类风险预警信息推送区 -->
    <el-card class="alert-push-card">
      <template #header>
        <div class="card-header">
          <span>风险预警推送</span>
          <el-button link type="primary" @click="$router.push('/alerts/management')">
            查看全部
          </el-button>
        </div>
      </template>
      <el-row :gutter="20">
        <el-col :xs="24" :sm="12" :md="8" v-for="alert in recentAlerts" :key="alert.id">
          <div class="alert-push-item" :class="`alert-${alert.level}`">
            <div class="alert-header">
              <el-icon :size="20"><Warning /></el-icon>
              <span class="alert-type">{{ alert.type }}</span>
              <el-tag :type="getAlertTagType(alert.level)" size="small">
                {{ alert.level }}
              </el-tag>
            </div>
            <div class="alert-content">{{ alert.content }}</div>
            <div class="alert-footer">
              <span class="alert-time">{{ alert.time }}</span>
              <el-button link size="small" type="primary" @click="goToAlertDetail(alert)">查看详情</el-button>
            </div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 风险抵补能力监测 -->
    <el-row :gutter="20" class="capability-row">
      <el-col :xs="24" :md="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>资本充足率趋势分析</span>
              <el-radio-group v-model="capitalComparePeriod" size="small">
                <el-radio-button label="yoy">同比</el-radio-button>
                <el-radio-button label="mom">环比</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="capitalTrendChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="12">
        <el-card>
          <template #header>
            <span>风险抵补能力综合评估</span>
          </template>
          <div ref="capabilityRadarChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 风险趋势分析 -->
    <el-row :gutter="20" class="trend-row">
      <el-col :xs="24" :md="12">
        <el-card>
          <template #header>
            <span>风险等级分布趋势</span>
          </template>
          <div ref="riskTrendChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="12">
        <el-card>
          <template #header>
            <span>风险处置效率分析</span>
          </template>
          <div ref="handleEfficiencyChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 指标穿透对话框 -->
    <DrillDownDialog
      v-model="drillDialogVisible"
      :type="drillType"
      :title="drillTitle"
      :data="drillData"
      @drillDown="handleDrillDown"
      @refresh="refreshData"
      @export="handleExport"
    />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import DrillDownDialog from '@/components/DrillDownDialog.vue'
import { regulatoryIndicatorRules, regulatoryRatingRules, getAlertLevel } from '@/config/alertRules'
import {
  Refresh, Warning, TrendCharts, ArrowUp, ArrowDown, ArrowRight,
  DataLine, Coin, Money, WarningFilled, Setting
} from '@element-plus/icons-vue'

const router = useRouter()
const refreshing = ref(false)
const updateTime = ref(new Date().toLocaleString('zh-CN'))
const monitorPeriod = ref('day')
const budgetYear = ref('2024')
const capitalComparePeriod = ref('yoy')

// 生成5年（60个月）的历史数据
const generateTrendData = (baseValue, variance, months = 60) => {
  const data = []
  let currentValue = baseValue
  for (let i = 0; i < months; i++) {
    // 添加一些随机波动
    const fluctuation = (Math.random() - 0.5) * variance
    currentValue = currentValue + fluctuation
    data.push(parseFloat(currentValue.toFixed(2)))
  }
  return data
}

// 生成月份标签
const generateMonthLabels = (years = 5) => {
  const labels = []
  const currentYear = new Date().getFullYear()
  for (let y = years - 1; y >= 0; y--) {
    for (let m = 1; m <= 12; m++) {
      labels.push(`${currentYear - y}-${m.toString().padStart(2, '0')}`)
    }
  }
  return labels
}

// 历史数据月份标签
const trendMonths = generateMonthLabels(5)

// 图表引用
const gaugeRefs = reactive(new Map())
const setGaugeRef = (el, id) => {
  if (el) gaugeRefs.set(id, el)
  else gaugeRefs.delete(id)
}

const budgetChartRef = ref()
const businessChartRef = ref()
const riskTrendChartRef = ref()
const handleEfficiencyChartRef = ref()
const capitalTrendChartRef = ref()
const capabilityRadarChartRef = ref()
const customerSegmentChartRef = ref()

let budgetChart = null
let businessChart = null
let riskTrendChart = null
let handleEfficiencyChart = null
let capitalTrendChart = null
let capabilityRadarChart = null
let customerSegmentChart = null
let gaugeCharts = new Map()

// 16个关键监管指标
const keyMetrics = ref([
  {
    id: 1,
    name: '资本充足率',
    code: 'CAR',
    value: '14.5%',
    icon: 'Coin',
    trend: '+0.3%',
    trendIcon: 'ArrowUp',
    trendClass: 'trend-up',
    level: 'safe',
    status: '正常',
    frequency: '日频',
    type: 'formula',
    formula: '资本净额 / 加权风险资产',
    regulatoryThreshold: '≥10.5%',
    industryAverage: '13.8%',
    rank: '15',
    totalCompanies: '248',
    trendData: generateTrendData(13.8, 0.3),
    components: [
      { metricId: 101, code: 'NET_CAPITAL', name: '资本净额', value: '1200亿元', type: 'aggregate', canDrill: true },
      { metricId: 102, code: 'RISK_ASSET', name: '加权风险资产', value: '8276亿元', type: 'aggregate', canDrill: true }
    ]
  },
  {
    id: 2,
    name: '流动性比例',
    code: 'LR',
    value: '62.8%',
    icon: 'DataLine',
    trend: '+5.2%',
    trendIcon: 'ArrowUp',
    trendClass: 'trend-up',
    level: 'safe',
    status: '正常',
    frequency: '日频',
    type: 'formula',
    formula: '流动性资产 / 流动性负债',
    regulatoryThreshold: '≥25%',
    industryAverage: '58.5%',
    rank: '38',
    totalCompanies: '248',
    trendData: generateTrendData(13.8, 0.3),
    components: [
      { metricId: 103, code: 'LIQUID_ASSET', name: '流动性资产', value: '1800亿元', type: 'aggregate', canDrill: true },
      { metricId: 104, code: 'LIQUID_LIAB', name: '流动性负债', value: '2866亿元', type: 'aggregate', canDrill: true }
    ]
  },
  {
    id: 3,
    name: '不良资产率',
    code: 'NAR',
    value: '1.82%',
    icon: 'WarningFilled',
    trend: '-0.12%',
    trendIcon: 'ArrowDown',
    trendClass: 'trend-down',
    level: 'safe',
    status: '正常',
    frequency: '月频',
    type: 'formula',
    formula: '不良资产 / 资产总额',
    regulatoryThreshold: '≤4%',
    industryAverage: '2.1%',
    rank: '85',
    totalCompanies: '248',
    trendData: generateTrendData(13.8, 0.3),
    components: [
      { metricId: 105, code: 'NPA', name: '不良资产余额', value: '144亿元', type: 'aggregate', canDrill: true },
      { metricId: 106, code: 'TA', name: '资产总额', value: '7895亿元', type: 'aggregate', canDrill: true }
    ]
  },
  {
    id: 4,
    name: '不良贷款率',
    code: 'NPL',
    value: '1.65%',
    icon: 'WarningFilled',
    trend: '-0.15%',
    trendIcon: 'ArrowDown',
    trendClass: 'trend-down',
    level: 'warning',
    status: '正常',
    frequency: '月频',
    type: 'formula',
    formula: '不良贷款 / 各项贷款余额',
    regulatoryThreshold: '≤5%',
    industryAverage: '1.85%',
    rank: '72',
    totalCompanies: '248',
    trendData: generateTrendData(13.8, 0.3),
    components: [
      { metricId: 107, code: 'NPL_BAL', name: '不良贷款余额', value: '59.4亿元', type: 'aggregate', canDrill: true },
      { metricId: 108, code: 'TL_BAL', name: '各项贷款余额', value: '3600亿元', type: 'aggregate', canDrill: true }
    ]
  },
  {
    id: 5,
    name: '拨备覆盖率',
    code: 'PCR',
    value: '185.3%',
    icon: 'Money',
    trend: '+2.1%',
    trendIcon: 'ArrowUp',
    trendClass: 'trend-up',
    level: 'safe',
    status: '正常',
    frequency: '月频',
    type: 'formula',
    formula: '贷款损失准备 / 不良贷款',
    regulatoryThreshold: '≥150%',
    industryAverage: '175.5%',
    rank: '68',
    totalCompanies: '248',
    trendData: generateTrendData(13.8, 0.3),
    components: [
      { metricId: 109, code: 'LLP', name: '贷款损失准备', value: '110亿元', type: 'aggregate', canDrill: true },
      { metricId: 107, code: 'NPL_BAL', name: '不良贷款余额', value: '59.4亿元', type: 'aggregate', canDrill: true }
    ]
  },
  {
    id: 6,
    name: '流动性覆盖率',
    code: 'LCR',
    value: '135.6%',
    icon: 'TrendCharts',
    trend: '+5.2%',
    trendIcon: 'ArrowUp',
    trendClass: 'trend-up',
    level: 'safe',
    status: '正常',
    frequency: '日频',
    type: 'formula',
    formula: '优质流动性资产 / 未来30天现金净流出',
    regulatoryThreshold: '≥100%',
    industryAverage: '128.5%',
    rank: '55',
    totalCompanies: '248',
    trendData: generateTrendData(13.8, 0.3),
    components: [
      { metricId: 110, code: 'HQLA', name: '优质流动性资产', value: '3859亿元', type: 'aggregate', canDrill: true },
      { metricId: 111, code: 'NET_CASH_OUT', name: '未来30天现金净流出', value: '2846亿元', type: 'aggregate', canDrill: true }
    ]
  },
  {
    id: 7,
    name: '核心一级资本充足率',
    code: 'CET1AR',
    value: '12.3%',
    icon: 'Coin',
    trend: '+0.5%',
    trendIcon: 'ArrowUp',
    trendClass: 'trend-up',
    level: 'safe',
    status: '正常',
    frequency: '日频',
    type: 'formula',
    formula: '核心一级资本 / 加权风险资产',
    regulatoryThreshold: '≥7.5%',
    industryAverage: '11.5%',
    rank: '42',
    totalCompanies: '248',
    trendData: generateTrendData(13.8, 0.3),
    components: [
      { metricId: 112, code: 'CET1', name: '核心一级资本', value: '1018亿元', type: 'aggregate', canDrill: true },
      { metricId: 102, code: 'RISK_ASSET', name: '加权风险资产', value: '8276亿元', type: 'aggregate', canDrill: true }
    ]
  },
  {
    id: 8,
    name: '贷款比例',
    code: 'LAR',
    value: '45.6%',
    icon: 'DataLine',
    trend: '-2.1%',
    trendIcon: 'ArrowDown',
    trendClass: 'trend-down',
    level: 'safe',
    status: '正常',
    frequency: '日频',
    type: 'formula',
    formula: '各项贷款余额 / 资产总额',
    regulatoryThreshold: '≤70%',
    industryAverage: '52.3%',
    rank: '95',
    totalCompanies: '248',
    trendData: generateTrendData(13.8, 0.3),
    components: [
      { metricId: 108, code: 'TL_BAL', name: '各项贷款余额', value: '3600亿元', type: 'aggregate', canDrill: true },
      { metricId: 106, code: 'TA', name: '资产总额', value: '7895亿元', type: 'aggregate', canDrill: true }
    ]
  },
  {
    id: 9,
    name: '集团外负债总额/资本净额',
    code: 'ODR',
    value: '85.2%',
    icon: 'TrendCharts',
    trend: '+3.5%',
    trendIcon: 'ArrowUp',
    trendClass: 'trend-up',
    level: 'warning',
    status: '正常',
    frequency: '日频',
    type: 'formula',
    formula: '集团外负债总额 / 资本净额',
    regulatoryThreshold: '≤200%',
    industryAverage: '92.5%',
    rank: '78',
    totalCompanies: '248',
    trendData: generateTrendData(13.8, 0.3),
    components: [
      { metricId: 113, code: 'ODL', name: '集团外负债总额', value: '1022亿元', type: 'aggregate', canDrill: true },
      { metricId: 101, code: 'NET_CAPITAL', name: '资本净额', value: '1200亿元', type: 'aggregate', canDrill: true }
    ]
  },
  {
    id: 10,
    name: '贷款拨备率',
    code: 'LPR',
    value: '3.06%',
    icon: 'Money',
    trend: '+0.15%',
    trendIcon: 'ArrowUp',
    trendClass: 'trend-up',
    level: 'safe',
    status: '正常',
    frequency: '月频',
    type: 'formula',
    formula: '贷款损失准备 / 各项贷款余额',
    regulatoryThreshold: '≥1.5%',
    industryAverage: '2.85%',
    rank: '62',
    totalCompanies: '248',
    trendData: generateTrendData(13.8, 0.3),
    components: [
      { metricId: 109, code: 'LLP', name: '贷款损失准备', value: '110亿元', type: 'aggregate', canDrill: true },
      { metricId: 108, code: 'TL_BAL', name: '各项贷款余额', value: '3600亿元', type: 'aggregate', canDrill: true }
    ]
  },
  {
    id: 11,
    name: '自有固定资产比例',
    code: 'FAR',
    value: '2.8%',
    icon: 'DataLine',
    trend: '-0.3%',
    trendIcon: 'ArrowDown',
    trendClass: 'trend-down',
    level: 'safe',
    status: '正常',
    frequency: '日频',
    type: 'formula',
    formula: '自有固定资产 / 资本净额',
    regulatoryThreshold: '≤40%',
    industryAverage: '3.5%',
    rank: '58',
    totalCompanies: '248',
    trendData: generateTrendData(13.8, 0.3),
    components: [
      { metricId: 114, code: 'FA', name: '自有固定资产', value: '33.6亿元', type: 'aggregate', canDrill: true },
      { metricId: 101, code: 'NET_CAPITAL', name: '净资产', value: '1200亿元', type: 'aggregate', canDrill: true }
    ]
  },
  {
    id: 12,
    name: '投资比例',
    code: 'IR',
    value: '65.2%',
    icon: 'TrendCharts',
    trend: '+1.5%',
    trendIcon: 'ArrowUp',
    trendClass: 'trend-up',
    level: 'warning',
    status: '正常',
    frequency: '日频',
    type: 'formula',
    formula: '投资总额 / 资本净额',
    regulatoryThreshold: '≤70%',
    industryAverage: '68.5%',
    rank: '88',
    totalCompanies: '248',
    trendData: generateTrendData(13.8, 0.3),
    components: [
      { metricId: 115, code: 'TI', name: '投资总额', value: '782.4亿元', type: 'aggregate', canDrill: true },
      { metricId: 101, code: 'NET_CAPITAL', name: '资本净额', value: '1200亿元', type: 'aggregate', canDrill: true }
    ]
  },
  {
    id: 13,
    name: '票据承兑余额/资产总额',
    code: 'BAAR',
    value: '8.5%',
    icon: 'DataLine',
    trend: '+0.8%',
    trendIcon: 'ArrowUp',
    trendClass: 'trend-up',
    level: 'safe',
    status: '正常',
    frequency: '日频',
    type: 'formula',
    formula: '票据承兑余额 / 资产总额',
    regulatoryThreshold: '≤15%',
    industryAverage: '9.2%',
    rank: '92',
    totalCompanies: '248',
    trendData: generateTrendData(13.8, 0.3),
    components: [
      { metricId: 116, code: 'BA_BAL', name: '票据承兑余额', value: '671亿元', type: 'aggregate', canDrill: true },
      { metricId: 106, code: 'TA', name: '资产总额', value: '7895亿元', type: 'aggregate', canDrill: true }
    ]
  },
  {
    id: 14,
    name: '票据承兑余额/存放同业',
    code: 'BADR',
    value: '35.8%',
    icon: 'TrendCharts',
    trend: '+1.2%',
    trendIcon: 'ArrowUp',
    trendClass: 'trend-up',
    level: 'safe',
    status: '正常',
    frequency: '日频',
    type: 'formula',
    formula: '票据承兑余额 / 存放同业',
    regulatoryThreshold: '≤40%',
    industryAverage: '38.5%',
    rank: '82',
    totalCompanies: '248',
    trendData: generateTrendData(13.8, 0.3),
    components: [
      { metricId: 116, code: 'BA_BAL', name: '票据承兑余额', value: '671亿元', type: 'aggregate', canDrill: true },
      { metricId: 117, code: 'IB_BAL', name: '存放同业余额', value: '1874亿元', type: 'aggregate', canDrill: true }
    ]
  },
  {
    id: 15,
    name: '（票据承兑+转贴现）/资本净额',
    code: 'BDAR',
    value: '75.5%',
    icon: 'DataLine',
    trend: '+2.5%',
    trendIcon: 'ArrowUp',
    trendClass: 'trend-up',
    level: 'warning',
    status: '正常',
    frequency: '日频',
    type: 'formula',
    formula: '（票据承兑+转贴现）余额 / 资本净额',
    regulatoryThreshold: '≤80%',
    industryAverage: '78.5%',
    rank: '75',
    totalCompanies: '248',
    trendData: generateTrendData(13.8, 0.3),
    components: [
      { metricId: 118, code: 'BAD_BAL', name: '票据承兑+转贴现总额', value: '906亿元', type: 'aggregate', canDrill: true },
      { metricId: 101, code: 'NET_CAPITAL', name: '资本净额', value: '1200亿元', type: 'aggregate', canDrill: true }
    ]
  },
  {
    id: 16,
    name: '承兑汇票保证金余额/存款总额',
    code: 'DGDR',
    value: '12.5%',
    icon: 'Money',
    trend: '+0.6%',
    trendIcon: 'ArrowUp',
    trendClass: 'trend-up',
    level: 'safe',
    status: '正常',
    frequency: '日频',
    type: 'formula',
    formula: '承兑汇票保证金余额 / 存款总额',
    regulatoryThreshold: '≤20%',
    industryAverage: '13.8%',
    rank: '70',
    totalCompanies: '248',
    trendData: generateTrendData(13.8, 0.3),
    components: [
      { metricId: 119, code: 'DG_BAL', name: '承兑汇票保证金余额', value: '450亿元', type: 'aggregate', canDrill: true },
      { metricId: 120, code: 'TD', name: '存款总额', value: '3600亿元', type: 'aggregate', canDrill: true }
    ]
  }
])

// ==================== 监管评级定量指标（18项）- 自动得分计算 ====================

// 根据指标值和评分规则自动计算得分
const calculateScore = (value, scoreLevels) => {
  for (const level of scoreLevels) {
    if (value >= level.min && value < level.max) {
      return level.score
    }
  }
  return scoreLevels[scoreLevels.length - 1].score // 默认返回最低分
}

// 根据得分获取等级
const getScoreLevel = (score) => {
  if (score >= 90) return 'excellent'  // 优秀
  if (score >= 80) return 'good'       // 良好
  if (score >= 70) return 'fair'       // 中等
  return 'poor'                         // 较差
}

// 根据得分获取颜色
const getScoreColor = (score) => {
  if (score >= 90) return '#67c23a'    // 绿色
  if (score >= 80) return '#409eff'    // 蓝色
  if (score >= 70) return '#e6a23c'    // 橙色
  return '#f56c6c'                     // 红色
}

// 根据得分获取标签类型
const getScoreTagType = (score) => {
  if (score >= 90) return 'success'
  if (score >= 80) return 'primary'
  if (score >= 70) return 'warning'
  return 'danger'
}

// 18项监管评级定量指标（模拟数据）
const ratingIndicatorsData = ref([
  {
    code: 'RR001',
    name: '半年平均全口径资金集中度',
    value: 92.5,
    weight: 10,
    description: '反映资金归集能力'
  },
  {
    code: 'RR002',
    name: '不良资产率',
    value: 0.45,
    weight: 8,
    description: '反映资产质量'
  },
  {
    code: 'RR003',
    name: '境内账户集中比例',
    value: 95.2,
    weight: 6,
    description: '反映账户管理能力'
  },
  {
    code: 'RR004',
    name: '不良贷款率',
    value: 0.82,
    weight: 10,
    description: '反映信贷资产质量'
  },
  {
    code: 'RR005',
    name: '结算收支比',
    value: 97.8,
    weight: 6,
    description: '反映结算服务质量'
  },
  {
    code: 'RR006',
    name: '拨备覆盖率',
    value: 185.3,
    weight: 10,
    description: '反映风险抵补能力'
  },
  {
    code: 'RR007',
    name: '贷款拨备率',
    value: 3.15,
    weight: 8,
    description: '反映拨备计提水平'
  },
  {
    code: 'RR008',
    name: '资本充足率',
    value: 14.5,
    weight: 15,
    description: '反映资本充足程度'
  },
  {
    code: 'RR009',
    name: '流动性比例',
    value: 62.8,
    weight: 12,
    description: '反映流动性安全边际'
  },
  {
    code: 'RR010',
    name: '一级资本充足率',
    value: 13.2,
    weight: 10,
    description: '反映核心资本充足程度'
  },
  {
    code: 'RR011',
    name: '贷款比例',
    value: 45.6,
    weight: 8,
    description: '反映贷款业务占比'
  },
  {
    code: 'RR012',
    name: '核心一级资本充足率',
    value: 12.3,
    weight: 10,
    description: '反映核心一级资本充足程度'
  },
  {
    code: 'RR013',
    name: '集团外负债比例',
    value: 85.2,
    weight: 8,
    description: '反映集团外负债规模'
  },
  {
    code: 'RR014',
    name: '资产负债率',
    value: 72.5,
    weight: 8,
    description: '反映资产负债结构'
  },
  {
    code: 'RR015',
    name: '净资产收益率',
    value: 16.8,
    weight: 10,
    description: '反映盈利能力'
  },
  {
    code: 'RR016',
    name: '现金流动负债比率',
    value: 32.5,
    weight: 8,
    description: '反映短期偿债能力'
  },
  {
    code: 'RR017',
    name: '投资比例',
    value: 65.2,
    weight: 8,
    description: '反映投资业务占比'
  },
  {
    code: 'RR018',
    name: '自有固定资产比例',
    value: 2.8,
    weight: 6,
    description: '反映固定资产占比'
  }
])

// 计算后的评级指标（包含得分）
const ratingIndicators = ref([])

// 总评分
const totalRatingScore = ref(0)

// 最终评级
const finalRating = ref('')

// 计算所有指标的得分
const calculateAllScores = () => {
  let totalWeightedScore = 0
  let totalWeight = 0

  ratingIndicators.value = ratingIndicatorsData.value.map(indicator => {
    const rule = regulatoryRatingRules[indicator.code]
    if (rule) {
      const score = calculateScore(indicator.value, rule.scoreLevels)
      const scoreLevel = getScoreLevel(score)

      // 计算加权得分
      totalWeightedScore += score * (rule.weight / 100)
      totalWeight += rule.weight

      return {
        ...indicator,
        score,
        scoreLevel
      }
    }
    return {
      ...indicator,
      score: 60,
      scoreLevel: 'poor'
    }
  })

  // 计算总得分（加权平均）
  totalRatingScore.value = Math.round(totalWeightedScore)

  // 根据总得分确定最终评级
  if (totalRatingScore.value >= 90) {
    finalRating.value = '1级'
  } else if (totalRatingScore.value >= 80) {
    finalRating.value = '2级'
  } else if (totalRatingScore.value >= 70) {
    finalRating.value = '3级'
  } else if (totalRatingScore.value >= 60) {
    finalRating.value = '4级'
  } else {
    finalRating.value = '5级'
  }
}

// 获取最终评级标签类型
const getFinalRatingTagType = (rating) => {
  const map = {
    '1级': 'success',
    '2级': 'primary',
    '3级': 'warning',
    '4级': 'danger',
    '5级': 'danger'
  }
  return map[rating] || 'info'
}

// 计算关键指标的预警级别
const keyMetricsWithAlerts = ref([])

const calculateAlertLevels = () => {
  keyMetricsWithAlerts.value = keyMetrics.value.map(metric => {
    // 从value中提取数值（如 '14.5%' -> 14.5）
    const numericValue = parseFloat(metric.value.replace('%', ''))

    // 根据指标名称匹配规则代码
    const ruleCodeMap = {
      '资本充足率': 'capitalAdequacyRatio',
      '流动性比例': 'liquidityRatio',
      '不良资产率': 'riskAssetRatio',
      '不良贷款率': 'nonPerformingLoanRatio',
      '拨备覆盖率': 'provisionCoverageRatio',
      '流动性覆盖率': 'liquidityCoverageRatio',
      '核心一级资本充足率': 'coreTier1CapitalRatio',
      '贷款比例': 'loanRatio',
      '集团外负债总额/资本净额': 'groupExternalDebtRatio',
      '贷款拨备率': 'loanProvisionRatio',
      '自有固定资产比例': 'fixedAssetRatio',
      '投资比例': 'investmentRatio',
      '票据承兑余额/资产总额': 'billAcceptanceToAssets',
      '票据承兑余额/存放同业': 'billAcceptanceToDueFromBanks',
      '（票据承兑+转贴现）/资本净额': 'billAcceptanceAndDiscountToCapital',
      '承兑汇票保证金余额/存款总额': 'billMarginToDeposits'
    }

    const ruleCode = ruleCodeMap[metric.name]
    let alertLevel = 'info'

    if (ruleCode) {
      alertLevel = getAlertLevel(ruleCode, numericValue)
    }

    // 根据预警级别确定显示的level
    const levelMap = {
      'critical': 'danger',
      'alert': 'warning',
      'warning': 'warning',
      'normal': 'safe',
      'info': 'safe'
    }

    return {
      ...metric,
      alertLevel,
      level: levelMap[alertLevel] || metric.level
    }
  })
}

// 穿透对话框相关
const drillDialogVisible = ref(false)
const drillType = ref('indicator')
const drillTitle = ref('指标详情')
const selectedMetric = ref(null)
const drillData = ref({})

// 八大风险
const eightRisks = ref([
  { id: 1, name: '信用风险', score: 72, level: '中风险', alertCount: 12, eventCount: 28, path: '/risk/credit-risk' },
  { id: 2, name: '流动性风险', score: 88, level: '低风险', alertCount: 5, eventCount: 8, path: '/risk/liquidity-risk' },
  { id: 3, name: '市场风险', score: 65, level: '中风险', alertCount: 18, eventCount: 35, path: '/risk/market-risk' },
  { id: 4, name: '操作风险', score: 78, level: '中风险', alertCount: 9, eventCount: 15, path: '/risk/operational-risk' },
  { id: 5, name: '信息科技风险', score: 82, level: '低风险', alertCount: 4, eventCount: 7, path: '/risk/tech-risk' },
  { id: 6, name: '声誉风险', score: 90, level: '低风险', alertCount: 2, eventCount: 3, path: '/risk/reputation-risk' },
  { id: 7, name: '法律合规风险', score: 75, level: '中风险', alertCount: 7, eventCount: 12, path: '/risk/compliance-risk' },
  { id: 8, name: '战略风险', score: 80, level: '低风险', alertCount: 3, eventCount: 6, path: '/risk/strategic-risk' }
])

// 最近预警
const recentAlerts = ref([
  {
    id: 1,
    type: '信用风险预警',
    content: '某客户信用评级下调，可能影响授信质量',
    level: '中',
    time: '10分钟前'
  },
  {
    id: 2,
    type: '流动性风险预警',
    content: '未来7天大额支付预计超出流动性储备',
    level: '中',
    time: '35分钟前'
  },
  {
    id: 3,
    type: '市场风险预警',
    content: '利率波动导致债券投资浮盈下降',
    level: '低',
    time: '1小时前'
  },
  {
    id: 4,
    type: '操作风险预警',
    content: '某业务系统异常操作次数增加',
    level: '中',
    time: '2小时前'
  },
  {
    id: 5,
    type: '合规风险预警',
    content: '新监管政策发布，需及时更新相关制度',
    level: '高',
    time: '3小时前'
  },
  {
    id: 6,
    type: '资本充足率预警',
    content: '资本充足率监测指标略低于预期目标',
    level: '低',
    time: '5小时前'
  }
])

// 获取风险标签类型
const getRiskTagType = (level) => {
  const map = { '低风险': 'success', '中风险': 'warning', '高风险': 'danger' }
  return map[level] || 'info'
}

// 获取预警标签类型
const getAlertTagType = (level) => {
  const map = { '高': 'danger', '中': 'warning', '低': 'info' }
  return map[level] || 'info'
}

// 跳转到风险详情
const goToRiskDetail = (path) => {
  router.push(path)
}

// 跳转到关键指标详情
const goToMetricDetail = (metric) => {
  // 打开穿透对话框查看指标详情
  selectedMetric.value = metric
  drillType.value = 'indicator'
  drillTitle.value = metric.name

  // 构建穿透数据
  drillData.value = {
    ...metric,
    yoy: metric.trend,
    yoyClass: metric.trendClass,
    qoq: metric.trend,
    qoqClass: metric.trendClass,
    breadcrumb: [{ name: '全风驾驶舱', path: '/risk/dashboard' }, { name: metric.name }]
  }

  // 打开穿透对话框
  drillDialogVisible.value = true

  // 延迟设置数据以确保对话框已打开
  setTimeout(() => {
    const dialogComponent = document.querySelector('.drill-content')
    if (dialogComponent && dialogComponent.__vueParentComponent) {
      const drillDialog = dialogComponent.__vueParentComponent.ctx
      if (drillDialog && drillDialog.open) {
        drillDialog.open(drillData)
      }
    }
  }, 100)
}

// 处理穿透事件
const handleDrillDown = ({ rowData, type }) => {
  console.log('穿透到:', rowData, type)
  // 这里可以添加更深的穿透逻辑
}

// 导出
const handleExport = () => {
  ElMessage.success('数据导出成功')
}

// 跳转到预警详情
const goToAlertDetail = (alert) => {
  // 跳转到预警管理页面，并传递预警类型参数
  router.push({
    path: '/alerts/management',
    query: {
      type: alert.type,
      level: alert.level
    }
  })
}

// 初始化仪表盘图表
const initGaugeCharts = () => {
  eightRisks.value.forEach(risk => {
    const chartRef = gaugeRefs.get(risk.id)
    if (chartRef) {
      const chart = echarts.init(chartRef)
      const option = {
        series: [{
          type: 'gauge',
          startAngle: 180,
          endAngle: 0,
          min: 0,
          max: 100,
          radius: '80%',
          center: ['50%', '70%'],
          splitNumber: 5,
          axisLine: {
            lineStyle: {
              width: 10,
              color: [[0.3, '#67e0e3'], [0.7, '#37a2da'], [1, '#fd666d']]
            }
          },
          pointer: {
            itemStyle: { color: 'auto' },
            length: '60%',
            width: 4
          },
          axisTick: { distance: -10, length: 4 },
          splitLine: { distance: -10, length: 10 },
          axisLabel: { distance: -20, color: '#999', fontSize: 10 },
          detail: { show: false },
          data: [{ value: risk.score }]
        }]
      }
      chart.setOption(option)
      gaugeCharts.set(risk.id, chart)
    }
  })
}

// 初始化预算执行图表
const initBudgetChart = () => {
  if (!budgetChartRef.value) return
  budgetChart = echarts.init(budgetChartRef.value)
  const option = {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    legend: { top: 'top' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: ['营业收入', '净利润', '资产总额', '负债总额', '所有者权益']
    },
    yAxis: [
      { type: 'value', name: '金额（万元）' },
      { type: 'value', name: '完成率（%）', max: 100 }
    ],
    series: [
      {
        name: '预算数',
        type: 'bar',
        data: [5000, 800, 10000, 6000, 4000],
        itemStyle: { color: '#91cc75' }
      },
      {
        name: '实际数',
        type: 'bar',
        data: [4800, 750, 9800, 5900, 3900],
        itemStyle: { color: '#5470c6' }
      },
      {
        name: '完成率',
        type: 'line',
        yAxisIndex: 1,
        data: [96, 93.75, 98, 98.33, 97.5],
        itemStyle: { color: '#fac858' }
      }
    ]
  }
  budgetChart.setOption(option)
  budgetChart.resize() // 立即调整大小

  // 添加点击事件 - 下钻到预算执行详情
  budgetChart.on('click', (params) => {
    router.push({
      path: '/analysis/budget-execution',
      query: { indicator: params.name }
    })
    ElMessage.info(`正在查看${params.name}的预算执行详情`)
  })
}

// 初始化业务监控图表
const initBusinessChart = () => {
  if (!businessChartRef.value) return
  businessChart = echarts.init(businessChartRef.value)
  const option = {
    tooltip: { trigger: 'item' },
    legend: { top: 'top', orient: 'vertical', right: '5%' },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      center: ['40%', '50%'],
      data: [
        { value: 45, name: '存贷业务' },
        { value: 25, name: '投资业务' },
        { value: 15, name: '中间业务' },
        { value: 10, name: '同业业务' },
        { value: 5, name: '其他业务' }
      ],
      emphasis: {
        itemStyle: {
          shadowBlur: 10,
          shadowOffsetX: 0,
          shadowColor: 'rgba(0, 0, 0, 0.5)'
        }
      }
    }]
  }
  businessChart.setOption(option)
  businessChart.resize() // 立即调整大小

  // 添加点击事件 - 下钻到业务详情
  businessChart.on('click', (params) => {
    router.push({
      path: '/analysis/business-detail',
      query: { businessType: params.name }
    })
    ElMessage.info(`正在查看${params.name}的详细数据`)
  })
}

// 初始化风险趋势图表
const initRiskTrendChart = () => {
  if (!riskTrendChartRef.value) return
  riskTrendChart = echarts.init(riskTrendChartRef.value)
  const option = {
    tooltip: { trigger: 'axis' },
    legend: { top: 'top' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: ['1月', '2月', '3月', '4月', '5月', '6月']
    },
    yAxis: { type: 'value' },
    series: [
      {
        name: '高风险',
        type: 'line',
        smooth: true,
        data: [5, 8, 6, 7, 5, 4],
        itemStyle: { color: '#fd666d' }
      },
      {
        name: '中风险',
        type: 'line',
        smooth: true,
        data: [15, 18, 20, 17, 19, 16],
        itemStyle: { color: '#fac858' }
      },
      {
        name: '低风险',
        type: 'line',
        smooth: true,
        data: [25, 28, 30, 32, 35, 38],
        itemStyle: { color: '#67e0e3' }
      }
    ]
  }
  riskTrendChart.setOption(option)
  riskTrendChart.resize() // 立即调整大小

  // 添加点击事件 - 下钻到风险趋势详情
  riskTrendChart.on('click', (params) => {
    router.push({
      path: '/risk/trend-analysis',
      query: { riskLevel: params.seriesName }
    })
    ElMessage.info(`正在查看${params.seriesName}的趋势详情`)
  })
}

// 初始化处置效率图表
const initHandleEfficiencyChart = () => {
  if (!handleEfficiencyChartRef.value) return
  handleEfficiencyChart = echarts.init(handleEfficiencyChartRef.value)
  const option = {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    legend: { top: 'top' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: ['信用风险', '市场风险', '操作风险', '流动性风险', '合规风险']
    },
    yAxis: { type: 'value', name: '小时' },
    series: [
      {
        name: '平均处置时间',
        type: 'bar',
        data: [48, 24, 36, 12, 72],
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#83bff6' },
            { offset: 0.5, color: '#188df0' },
            { offset: 1, color: '#188df0' }
          ])
        }
      }
    ]
  }
  handleEfficiencyChart.setOption(option)
  handleEfficiencyChart.resize() // 立即调整大小

  // 添加点击事件 - 下钻到处置效率详情
  handleEfficiencyChart.on('click', (params) => {
    router.push({
      path: '/risk/handle-efficiency',
      query: { riskType: params.name }
    })
    ElMessage.info(`正在查看${params.name}的处置效率详情`)
  })
}

// 初始化资本充足率趋势图表
const initCapitalTrendChart = () => {
  if (!capitalTrendChartRef.value) return
  capitalTrendChart = echarts.init(capitalTrendChartRef.value)

  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'cross' }
    },
    legend: { top: 'top' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: ['2024-07', '2024-08', '2024-09', '2024-10', '2024-11', '2024-12']
    },
    yAxis: [
      {
        type: 'value',
        name: '%',
        min: 8,
        position: 'left'
      },
      {
        type: 'value',
        name: '%',
        min: 150,
        position: 'right'
      }
    ],
    series: [
      {
        name: '资本充足率',
        type: 'line',
        smooth: true,
        yAxisIndex: 0,
        data: [14.2, 14.3, 14.1, 14.5, 14.4, 14.5],
        itemStyle: { color: '#5470c6' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(84, 112, 198, 0.3)' },
            { offset: 1, color: 'rgba(84, 112, 198, 0.05)' }
          ])
        }
      },
      {
        name: '监管红线',
        type: 'line',
        yAxisIndex: 0,
        lineStyle: { type: 'dashed', color: '#ff6b6b' },
        data: [10.5, 10.5, 10.5, 10.5, 10.5, 10.5]
      },
      {
        name: '拨备覆盖率',
        type: 'line',
        yAxisIndex: 1,
        smooth: true,
        data: [180.5, 182.3, 179.8, 185.2, 183.1, 186.5],
        itemStyle: { color: '#91cc75' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(145, 204, 117, 0.3)' },
            { offset: 1, color: 'rgba(145, 204, 117, 0.05)' }
          ])
        }
      }
    ]
  }
  capitalTrendChart.setOption(option)
  capitalTrendChart.resize() // 立即调整大小

  // 添加点击事件 - 下钻到资本充足率详情
  capitalTrendChart.on('click', (params) => {
    router.push({
      path: '/risk/capital-adequacy',
      query: { month: params.name }
    })
    ElMessage.info(`正在查看${params.name}的${params.seriesName}详情`)
  })
}

// 初始化风险抵补能力雷达图
const initCapabilityRadarChart = () => {
  if (!capabilityRadarChartRef.value) return
  capabilityRadarChart = echarts.init(capabilityRadarChartRef.value)

  const option = {
    tooltip: { trigger: 'item' },
    legend: {
      top: 'top',
      data: ['当前值', '监管标准']
    },
    radar: {
      indicator: [
        { name: '资本充足率', max: 20 },
        { name: '拨备覆盖率', max: 200 },
        { name: '杠杆率', max: 10 },
        { name: '流动性覆盖率', max: 150 },
        { name: '核心一级资本充足率', max: 15 }
      ],
      radius: '60%',
      splitNumber: 4,
      axisName: {
        color: '#333',
        fontSize: 12
      },
      splitLine: {
        lineStyle: {
          color: '#ddd'
        }
      },
      splitArea: {
        areaStyle: {
          color: ['rgba(114, 172, 209, 0.1)', 'rgba(114, 172, 209, 0.05)']
        }
      }
    },
    series: [
      {
        name: '风险抵补能力',
        type: 'radar',
        data: [
          {
            value: [14.5, 186.5, 6.8, 135.6, 12.3],
            name: '当前值',
            itemStyle: { color: '#5470c6' },
            areaStyle: {
              color: 'rgba(84, 112, 198, 0.3)'
            }
          },
          {
            value: [10.5, 150, 10, 100, 7.5],
            name: '监管标准',
            itemStyle: { color: '#91cc75' },
            areaStyle: {
              color: 'rgba(145, 204, 117, 0.2)'
            }
          }
        ]
      }
    ]
  }
  capabilityRadarChart.setOption(option)
  capabilityRadarChart.resize() // 立即调整大小

  // 添加点击事件 - 下钻到风险抵补能力详情
  capabilityRadarChart.on('click', (params) => {
    router.push({
      path: '/risk/capability-analysis',
      query: { indicator: params.seriesName }
    })
    ElMessage.info(`正在查看${params.seriesName}的风险抵补能力详情`)
  })
}

// 初始化客户群分析图表
const initCustomerSegmentChart = () => {
  if (!customerSegmentChartRef.value) return
  customerSegmentChart = echarts.init(customerSegmentChartRef.value)
  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{a} <br/>{b}: {c} ({d}%)'
    },
    legend: {
      top: 'top',
      left: 'center'
    },
    series: [{
      name: '客户群分布',
      type: 'pie',
      radius: ['40%', '70%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 10,
        borderColor: '#fff',
        borderWidth: 2
      },
      label: {
        show: true,
        formatter: '{b}: {c}个'
      },
      emphasis: {
        label: {
          show: true,
          fontSize: 16,
          fontWeight: 'bold'
        }
      },
      labelLine: {
        show: true
      },
      data: [
        { value: 45, name: '高净值客户', itemStyle: { color: '#ee6666' } },
        { value: 68, name: '高信用等级', itemStyle: { color: '#5470c6' } },
        { value: 156, name: '中小微企业', itemStyle: { color: '#91cc75' } },
        { value: 12, name: '高风险客户', itemStyle: { color: '#fac858' } },
        { value: 25, name: '战略性客户', itemStyle: { color: '#73c0de' } }
      ]
    }]
  }
  customerSegmentChart.setOption(option)
  customerSegmentChart.resize() // 立即调整大小
}

// 刷新数据
const refreshData = () => {
  refreshing.value = true
  setTimeout(() => {
    updateTime.value = new Date().toLocaleString('zh-CN')
    refreshing.value = false
    ElMessage.success('数据刷新成功')
  }, 1000)
}

// ==================== 新增：各业务板块收入利润明细 ====================
const businessViewMode = ref('summary')
const businessSegmentData = ref([
  {
    name: '信贷业务',
    income: { current: 2400, budget: 2500, completion: 96 },
    profit: { current: 960, budget: 1000, completion: 96 },
    balance: 3600,
    avgRate: 5.2
  },
  {
    name: '投资业务',
    income: { current: 750, budget: 800, completion: 93.75 },
    profit: { current: 450, budget: 500, completion: 90 },
    balance: 1200,
    avgRate: 6.25
  },
  {
    name: '同业业务',
    income: { current: 450, budget: 500, completion: 90 },
    profit: { current: 270, budget: 300, completion: 90 },
    balance: 600,
    avgRate: 6.0
  },
  {
    name: '中间业务',
    income: { current: 300, budget: 350, completion: 85.7 },
    profit: { current: 240, budget: 280, completion: 85.7 },
    balance: null,
    avgRate: null
  },
  {
    name: '其他业务',
    income: { current: 150, budget: 200, completion: 75 },
    profit: { current: 90, budget: 120, completion: 75 },
    balance: null,
    avgRate: null
  }
])

// ==================== 新增：客户群分析 ====================
const customerSegmentType = ref('value')
const customerSegments = ref({
  highValue: {
    name: '高净值客户',
    count: 45,
    level: 'high',
    metric1Label: '总收入',
    metric1Value: '1800亿',
    metric2Label: '总利润',
    metric2Value: '720亿'
  },
  highCredit: {
    name: '高信用等级（AAA-AA）',
    count: 68,
    level: 'good',
    metric1Label: '贷款总额',
    metric1Value: '2400亿',
    metric2Label: '平均授信',
    metric2Value: '35.3亿'
  },
  highRisk: {
    name: '高风险客户',
    count: 12,
    level: 'danger',
    metric1Label: '贷款余额',
    metric1Value: '180亿',
    metric2Label: '逾期金额',
    metric2Value: '15.6亿'
  },
  strategic: {
    name: '战略性客户',
    count: 25,
    level: 'info',
    metric1Label: '业务量',
    metric1Value: '3200亿',
    metric2Label: '支持度',
    metric2Value: '重点'
  }
})

// ==================== 辅助函数 ====================
const getCompletionTagType = (value) => {
  if (value >= 95) return 'success'
  if (value >= 85) return 'warning'
  return 'danger'
}

const getCustomerTagType = (level) => {
  const map = { high: 'danger', good: 'success', info: 'warning', danger: 'danger' }
  return map[level] || 'info'
}

// 响应式处理
const handleResize = () => {
  budgetChart?.resize()
  businessChart?.resize()
  riskTrendChart?.resize()
  handleEfficiencyChart?.resize()
  capitalTrendChart?.resize()
  capabilityRadarChart?.resize()
  customerSegmentChart?.resize()
  gaugeCharts.forEach(chart => chart.resize())
}

onMounted(() => {
  // 计算监管评级指标得分
  calculateAllScores()

  // 计算关键指标预警级别
  calculateAlertLevels()

  // 使用setTimeout确保DOM完全渲染
  setTimeout(() => {
    try {
      console.log('开始初始化图表...')

      // 初始化仪表盘图表
      initGaugeCharts()
      console.log('仪表盘图表初始化完成')

      // 初始化其他图表（带错误处理）
      if (budgetChartRef.value) {
        initBudgetChart()
        console.log('预算图表初始化完成')
      } else {
        console.warn('预算图表容器未找到')
      }

      if (businessChartRef.value) {
        initBusinessChart()
        console.log('业务监控图表初始化完成')
      } else {
        console.warn('业务监控图表容器未找到')
      }

      if (riskTrendChartRef.value) {
        initRiskTrendChart()
        console.log('风险趋势图表初始化完成')
      } else {
        console.warn('风险趋势图表容器未找到')
      }

      if (handleEfficiencyChartRef.value) {
        initHandleEfficiencyChart()
        console.log('处置效率图表初始化完成')
      } else {
        console.warn('处置效率图表容器未找到')
      }

      if (capitalTrendChartRef.value) {
        initCapitalTrendChart()
        console.log('资本充足率图表初始化完成')
      } else {
        console.warn('资本充足率图表容器未找到')
      }

      if (capabilityRadarChartRef.value) {
        initCapabilityRadarChart()
        console.log('风险抵补能力图表初始化完成')
      } else {
        console.warn('风险抵补能力图表容器未找到')
      }

      // 初始化客户群分析图表
      if (customerSegmentChartRef.value) {
        initCustomerSegmentChart()
        console.log('客户群分析图表初始化完成')
      }

      window.addEventListener('resize', handleResize)
    } catch (error) {
      console.error('图表初始化失败:', error)
      ElMessage.error('图表初始化失败，请刷新页面重试')
    }
  }, 300) // 延时300ms确保DOM完全渲染
})

onUnmounted(() => {
  budgetChart?.dispose()
  businessChart?.dispose()
  riskTrendChart?.dispose()
  handleEfficiencyChart?.dispose()
  capitalTrendChart?.dispose()
  capabilityRadarChart?.dispose()
  customerSegmentChart?.dispose()
  gaugeCharts.forEach(chart => chart.dispose())
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped lang="scss">
.risk-dashboard {
  .dashboard-header {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    padding: 24px;
    margin-bottom: 20px;
    border-radius: 8px;
    color: #fff;

    .header-content {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .dashboard-title {
        margin: 0;
        font-size: 24px;
        font-weight: 600;
      }

      .header-info {
        display: flex;
        align-items: center;
        gap: 16px;

        .update-time {
          font-size: 14px;
          opacity: 0.9;
        }
      }
    }
  }

  .metrics-row {
    margin-bottom: 20px;
  }

  .metrics-card {
    margin-bottom: 20px;

    .header-actions {
      display: flex;
      align-items: center;
      gap: 12px;
    }

    .metrics-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
      gap: 16px;
      margin-top: 20px;

      .metric-item {
        background: linear-gradient(135deg, #f5f7fa 0%, #ffffff 100%);
        border: 1px solid #e4e7ed;
        border-radius: 8px;
        padding: 16px;
        cursor: pointer;
        transition: all 0.3s ease;
        position: relative;
        display: flex;
        flex-direction: column;
        align-items: center;
        text-align: center;

        &:hover {
          transform: translateY(-4px);
          box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
          border-color: #409eff;

          .metric-hint {
            opacity: 1;
          }
        }

        &.metric-safe {
          border-left: 4px solid #67c23a;
        }

        &.metric-warning {
          border-left: 4px solid #e6a23c;
        }

        &.metric-danger {
          border-left: 4px solid #f56c6c;
        }

        .metric-icon {
          width: 56px;
          height: 56px;
          border-radius: 50%;
          display: flex;
          align-items: center;
          justify-content: center;
          margin-bottom: 12px;
          background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
          color: #fff;
        }

        .metric-info {
          flex: 1;
          width: 100%;

          .metric-value {
            font-size: 24px;
            font-weight: 700;
            color: #409eff;
            margin-bottom: 4px;
            line-height: 1;
          }

          .metric-name {
            font-size: 14px;
            font-weight: 600;
            color: #303133;
            margin-bottom: 6px;
          }

          .metric-trend {
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 4px;
            font-size: 12px;

            &.trend-up {
              color: #67c23a;
            }

            &.trend-down {
              color: #f56c6c;
            }
          }
        }

        .metric-hint {
          display: flex;
          align-items: center;
          gap: 4px;
          font-size: 11px;
          color: #909399;
          margin-top: 8px;
          opacity: 0;
          transition: opacity 0.3s ease;
        }
      }
    }
  }

  .metric-card {
    margin-bottom: 20px;
    transition: all 0.3s;
    cursor: pointer;

    &:hover {
      transform: translateY(-5px);
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
    }

    .metric-content {
      display: flex;
      align-items: center;
      gap: 16px;

      .metric-icon {
        width: 60px;
        height: 60px;
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        color: #fff;
      }

      .metric-info {
        flex: 1;

        .metric-value {
          font-size: 24px;
          font-weight: 600;
          color: #333;
          margin-bottom: 4px;
        }

        .metric-name {
          font-size: 14px;
          color: #666;
          margin-bottom: 4px;
        }

        .metric-trend {
          display: flex;
          align-items: center;
          gap: 4px;
          font-size: 12px;

          &.trend-up {
            color: #67c23a;
          }

          &.trend-down {
            color: #f56c6c;
          }
        }
      }
    }

    &.metric-warning .metric-icon {
      background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
    }
  }

  .risk-monitor-card {
    margin-bottom: 20px;

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .risk-monitor-item {
      text-align: center;
      padding: 16px;
      border: 1px solid #ebeef5;
      border-radius: 8px;
      cursor: pointer;
      transition: all 0.3s;

      &:hover {
        border-color: #409eff;
        box-shadow: 0 2px 8px rgba(64, 158, 255, 0.2);
      }

      .risk-gauge-container {
        position: relative;
        height: 150px;
        margin-bottom: 12px;

        .risk-gauge {
          width: 100%;
          height: 100%;
        }

        .risk-score {
          position: absolute;
          bottom: 0;
          left: 50%;
          transform: translateX(-50%);
          font-size: 20px;
          font-weight: 600;
          color: #333;
        }
      }

      .risk-info {
        margin-bottom: 12px;

        h4 {
          margin: 0 0 8px 0;
          font-size: 14px;
          color: #333;
        }
      }

      .risk-stats {
        display: flex;
        justify-content: space-around;
        font-size: 12px;

        .stat-item {
          display: flex;
          flex-direction: column;
          gap: 4px;

          .label {
            color: #999;
          }

          .value {
            font-weight: 600;
            color: #333;
          }
        }
      }
    }
  }

  .budget-row,
  .trend-row,
  .capability-row {
    margin-bottom: 20px;
  }

  .chart-container {
    width: 100%;
    height: 350px;
    min-height: 350px; /* 确保最小高度 */
    position: relative; /* 确保相对定位 */
  }

  // 修复el-card内的图表容器
  .el-card {
    .chart-container {
      height: 350px;
      min-height: 350px;
    }
  }

  .alert-push-card {
    margin-bottom: 20px;

    .alert-push-item {
      padding: 16px;
      border: 1px solid #ebeef5;
      border-radius: 8px;
      margin-bottom: 12px;
      transition: all 0.3s;

      &:hover {
        box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
      }

      &.alert-高 {
        border-left: 4px solid #f56c6c;
        background: #fef0f0;
      }

      &.alert-中 {
        border-left: 4px solid #e6a23c;
        background: #fdf6ec;
      }

      &.alert-低 {
        border-left: 4px solid #909399;
        background: #f4f4f5;
      }

      .alert-header {
        display: flex;
        align-items: center;
        gap: 8px;
        margin-bottom: 8px;

        .alert-type {
          flex: 1;
          font-weight: 600;
          color: #333;
        }
      }

      .alert-content {
        font-size: 13px;
        color: #666;
        margin-bottom: 8px;
        line-height: 1.5;
      }

      .alert-footer {
        display: flex;
        justify-content: space-between;
        align-items: center;

        .alert-time {
          font-size: 12px;
          color: #999;
        }
      }
    }
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  // 新增：监管评级指标卡片样式
  .rating-card {
    margin-bottom: 20px;

    .header-actions {
      display: flex;
      align-items: center;
      gap: 12px;
    }

    .rating-indicator-card {
      background: #fff;
      border: 1px solid #ebeef5;
      border-radius: 8px;
      padding: 16px;
      margin-bottom: 16px;
      transition: all 0.3s;
      cursor: pointer;

      &:hover {
        transform: translateY(-2px);
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
      }

      &.rating-excellent {
        border-left: 4px solid #67c23a;
        background: linear-gradient(135deg, #f0f9ff 0%, #ffffff 100%);
      }

      &.rating-good {
        border-left: 4px solid #409eff;
        background: linear-gradient(135deg, #f5f7fa 0%, #ffffff 100%);
      }

      &.rating-fair {
        border-left: 4px solid #e6a23c;
        background: linear-gradient(135deg, #fdf6ec 0%, #ffffff 100%);
      }

      &.rating-poor {
        border-left: 4px solid #f56c6c;
        background: linear-gradient(135deg, #fef0f0 0%, #ffffff 100%);
      }

      .indicator-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 8px;

        .indicator-code {
          font-size: 12px;
          font-weight: 600;
          color: #909399;
        }
      }

      .indicator-name {
        font-size: 14px;
        font-weight: 600;
        color: #303133;
        margin-bottom: 4px;
        min-height: 40px;
        line-height: 1.4;
      }

      .indicator-value {
        font-size: 24px;
        font-weight: 700;
        color: #409eff;
        margin-bottom: 8px;
      }

      .indicator-footer {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 12px;
        font-size: 12px;

        .indicator-weight {
          color: #909399;
          font-weight: 600;
        }

        .indicator-desc {
          color: #606266;
        }
      }

      .score-bar {
        width: 100%;
        height: 6px;
        background: #ebeef5;
        border-radius: 3px;
        overflow: hidden;

        .score-bar-fill {
          height: 100%;
          border-radius: 3px;
          transition: width 0.6s ease;
        }
      }
    }
  }

  // 新增样式：各业务板块收入利润明细
  .business-detail-card {
    margin-bottom: 20px;
  }

  // 新增样式：客户群分析
  .customer-row {
    margin-bottom: 20px;
  }

  .customer-stats {
    display: flex;
    flex-direction: column;
    gap: 16px;

    .customer-stat-item {
      padding: 12px;
      border: 1px solid #ebeef5;
      border-radius: 8px;
      transition: all 0.3s;

      &:hover {
        box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
      }

      .stat-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 8px;

        .stat-name {
          font-weight: 600;
          color: #333;
          font-size: 14px;
        }
      }

      .stat-metrics {
        display: flex;
        flex-direction: column;
        gap: 6px;

        .stat-metric {
          display: flex;
          justify-content: space-between;
          align-items: center;
          font-size: 13px;

          .label {
            color: #666;
          }

          .value {
            font-weight: 600;
            color: #333;
          }
        }
      }
    }
  }
}

@media (max-width: 768px) {
  .risk-dashboard {
    .dashboard-header {
      .header-content {
        flex-direction: column;
        gap: 12px;
        text-align: center;
      }
    }

    .chart-container {
      height: 250px;
    }
  }
}
</style>
