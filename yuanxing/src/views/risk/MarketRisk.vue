<template>
  <div class="market-risk">
    <el-card shadow="hover" class="header-card">
      <div class="card-header">
        <div class="title-section">
          <h2>市场风险</h2>
          <p class="subtitle">监测市场变动对投资组合的影响</p>
        </div>
        <div class="action-section">
          <el-button @click="exportData"><el-icon><Download /></el-icon>导出数据</el-button>
          <el-button type="primary" @click="refreshData"><el-icon><Refresh /></el-icon>刷新数据</el-button>
        </div>
      </div>
    </el-card>

    <el-card class="tabs-card">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="风险概览" name="overview">
          <el-row :gutter="20" class="metrics-row">
      <el-col :xs="24" :sm="12" :md="6" v-for="metric in keyMetrics" :key="metric.id">
        <el-card class="metric-card">
          <div class="metric-value">{{ metric.value }}</div>
          <div class="metric-name">{{ metric.name }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <el-col :xs="24" :md="12">
        <el-card>
          <template #header><span>投资业务市值变动</span></template>
          <div ref="marketValueRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="12">
        <el-card>
          <template #header><span>同业业务利率风险</span></template>
          <div ref="interestRateRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <el-col :xs="24" :md="12">
        <el-card>
          <template #header><span>外汇业务汇率风险</span></template>
          <div ref="exchangeRateRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="12">
        <el-card>
          <template #header><span>敞口风险分析</span></template>
          <div ref="exposureRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-card>
      <template #header><span>止盈止损监控</span></template>
      <el-table :data="stopLossData" stripe>
        <el-table-column prop="product" label="产品名称" />
        <el-table-column prop="currentValue" label="当前市值(万元)" sortable />
        <el-table-column prop="profitLoss" label="盈亏(万元)" sortable>
          <template #default="{ row }">
            <span :style="{ color: row.profitLoss >= 0 ? '#67c23a' : '#f56c6c' }">
              {{ row.profitLoss >= 0 ? '+' : '' }}{{ row.profitLoss }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="profitRatio" label="盈亏比例(%)" sortable />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === '正常' ? 'success' : 'danger'">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增：加权成本收益分析 -->
    <el-card class="cost-benefit-card">
      <template #header>
        <div class="card-header">
          <span>加权成本收益分析</span>
          <el-tag type="success">净息差: {{ costBenefitData.netInterestMargin }}%</el-tag>
        </div>
      </template>
      <el-row :gutter="20">
        <el-col :xs="24" :sm="12" :md="6" v-for="item in costBenefitData.items" :key="item.label">
          <div class="cost-benefit-item">
            <div class="cb-label">{{ item.label }}</div>
            <div class="cb-value" :style="{ color: item.type === 'cost' ? '#f56c6c' : '#67c23a' }">
              {{ item.value }}%
            </div>
            <div class="cb-comparison" v-if="item.comparison">
              <span class="comparison-label">{{ item.comparison.label }}:</span>
              <span class="comparison-value">{{ item.comparison.value }}%</span>
            </div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 新增：利率趋势分析 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :xs="24" :md="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>LPR利率趋势</span>
              <el-radio-group v-model="lprTimeRange" size="small">
                <el-radio-button label="1Y">1年期</el-radio-button>
                <el-radio-button label="5Y">5年期</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="lprTrendRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>国债收益率曲线</span>
              <el-select v-model="bondYieldType" size="small" style="width: 120px">
                <el-option label="1年期" value="1Y" />
                <el-option label="10年期" value="10Y" />
              </el-select>
            </div>
          </template>
          <div ref="bondYieldRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 新增：汇率趋势分析 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :xs="24" :md="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>人民币汇率趋势分析</span>
              <el-radio-group v-model="exchangeRateTimeRange" size="small">
                <el-radio-button label="1Y">近1年</el-radio-button>
                <el-radio-button label="2Y">近2年</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="exchangeRateTrendRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="12">
        <el-card>
          <template #header><span>汇率变动对公司业务影响分析</span></template>
          <div class="impact-analysis">
            <div class="impact-item">
              <div class="impact-label">进出口业务影响</div>
              <div class="impact-value">
                <span class="impact-number">125.8</span>
                <span class="impact-unit">亿元</span>
              </div>
              <div class="impact-trend">
                <el-icon><TrendCharts /></el-icon>
                <span>较上月+2.3%</span>
              </div>
            </div>
            <div class="impact-item">
              <div class="impact-label">外汇敞口影响</div>
              <div class="impact-value">
                <span class="impact-number">45.2</span>
                <span class="impact-unit">亿元</span>
              </div>
              <div class="impact-trend">
                <el-icon><TrendCharts /></el-icon>
                <span>较上月+1.8%</span>
              </div>
            </div>
            <div class="impact-item">
              <div class="impact-label">汇率风险准备金</div>
              <div class="impact-value">
                <span class="impact-number">8.5</span>
                <span class="impact-unit">亿元</span>
              </div>
              <div class="impact-trend neutral">
                <el-icon><Minus /></el-icon>
                <span>与上月持平</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 新增：市场重大事项变动风险 -->
    <el-card class="material-events-card">
      <template #header>
        <div class="card-header">
          <span>市场重大事项变动风险</span>
          <el-tag :type="getEventCountType()">
            {{ materialEvents.filter(e => e.severity !== '低').length }} 项重要事项
          </el-tag>
        </div>
      </template>
      <el-table :data="materialEvents" stripe>
        <el-table-column prop="eventType" label="事项类型" width="180" />
        <el-table-column prop="description" label="事项描述" show-overflow-tooltip />
        <el-table-column prop="relatedParty" label="关联方" width="150" />
        <el-table-column prop="severity" label="严重程度" width="100">
          <template #default="{ row }">
            <el-tag :type="getSeverityTagType(row.severity)" size="small">
              {{ row.severity }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="occurDate" label="发生日期" width="110" />
        <el-table-column prop="impact" label="影响评估" width="150" />
        <el-table-column prop="status" label="处置状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === '已完成' ? 'success' : 'warning'" size="small">
              {{ row.status }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
        </el-tab-pane>

        <el-tab-pane label="压力测试" name="stress-test">
          <!-- 压力测试内容 -->
          <el-row :gutter="20" class="metrics-row">
            <el-col :xs="24" :sm="12" :md="8" v-for="scenario in stressScenarios" :key="scenario.id">
              <el-card class="scenario-card" :class="`scenario-${scenario.type}`">
                <div class="scenario-header">
                  <h3>{{ scenario.name }}</h3>
                  <el-tag :type="getScenarioTypeTag(scenario.type)">{{ scenario.typeLabel }}</el-tag>
                </div>
                <div class="scenario-content">
                  <p class="scenario-desc">{{ scenario.description }}</p>
                  <div class="scenario-metrics">
                    <div class="metric-item">
                      <span class="metric-label">利率冲击</span>
                      <span class="metric-value">{{ scenario.impactRate }}</span>
                    </div>
                    <div class="metric-item">
                      <span class="metric-label">汇率冲击</span>
                      <span class="metric-value">{{ scenario.impactFx }}</span>
                    </div>
                    <div class="metric-item">
                      <span class="metric-label">股价冲击</span>
                      <span class="metric-value">{{ scenario.impactStock }}</span>
                    </div>
                  </div>
                  <div class="scenario-result">
                    <div class="result-item">
                      <span class="result-label">VaR变化</span>
                      <span class="result-value" :class="scenario.varClass">{{ scenario.varChange }}</span>
                    </div>
                  </div>
                </div>
              </el-card>
            </el-col>
          </el-row>

          <el-row :gutter="20" class="chart-row">
            <el-col :xs="24" :md="12">
              <el-card>
                <template #header><span>压力情景下的VaR变化</span></template>
                <div ref="stressVarRef" class="chart-container"></div>
              </el-card>
            </el-col>
            <el-col :xs="24" :md="12">
              <el-card>
                <template #header><span>压力情景下的组合价值变化</span></template>
                <div ref="stressValueRef" class="chart-container"></div>
              </el-card>
            </el-col>
          </el-row>

          <el-card>
            <template #header><span>压力测试结果汇总</span></template>
            <el-table :data="stressTestResults" stripe>
              <el-table-column prop="scenario" label="压力情景" width="120" />
              <el-table-column prop="baselineVar" label="基准VaR(亿元)" width="130" />
              <el-table-column prop="stressedVar" label="压力VaR(亿元)" width="130" />
              <el-table-column prop="varChange" label="VaR变化" width="120">
                <template #default="{ row }">
                  <span :class="row.varChangeClass">{{ row.varChange }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="portfolioValue" label="组合价值(亿元)" width="130" />
              <el-table-column prop="lossAmount" label="预计损失(亿元)" width="130" />
              <el-table-column prop="riskLevel" label="风险等级" width="100">
                <template #default="{ row }">
                  <el-tag :type="getRiskLevelTag(row.riskLevel)">{{ row.riskLevel }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="recommendation" label="建议措施" show-overflow-tooltip />
            </el-table>
          </el-card>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, watch, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { Download, Refresh, TrendCharts, Minus } from '@element-plus/icons-vue'

const activeTab = ref('overview')

const keyMetrics = ref([
  { id: 1, name: 'VaR(95%,1日)', value: '2.5亿' },
  { id: 2, name: '债券久期', value: '3.2年' },
  { id: 3, name: '外汇敞口', value: '12.8亿美元' },
  { id: 4, name: '利率敏感性', value: '150bp/1%' }
])

const stopLossData = ref([
  { product: '债券A', currentValue: 52000, profitLoss: 2000, profitRatio: 4.0, status: '正常' },
  { product: '基金B', currentValue: 38000, profitLoss: -1500, profitRatio: -3.8, status: '预警' },
  { product: '股票C', currentValue: 45000, profitLoss: 3500, profitRatio: 8.4, status: '正常' }
])

// 新增：加权成本收益分析数据
const costBenefitData = ref({
  netInterestMargin: 3.1,
  items: [
    {
      label: '存款平均利率',
      value: 2.1,
      type: 'cost',
      comparison: { label: 'LPR 1年', value: 3.45 }
    },
    {
      label: '贷款平均利率',
      value: 5.2,
      type: 'income',
      comparison: { label: 'LPR 1年', value: 3.45 }
    },
    {
      label: '同业平均利率',
      value: 2.8,
      type: 'cost',
      comparison: { label: 'MLF', value: 2.5 }
    },
    {
      label: '投资收益率',
      value: 3.8,
      type: 'income',
      comparison: { label: '国债10年', value: 2.75 }
    }
  ]
})

// 新增：利率趋势分析配置
const lprTimeRange = ref('1Y')
const bondYieldType = ref('10Y')

// 新增：汇率趋势分析配置
const exchangeRateTimeRange = ref('1Y')

// 新增：市场重大事项数据
const materialEvents = ref([
  {
    eventType: '发行人被立案调查',
    description: 'XX债券发行人因信息披露违法违规被证监会立案调查',
    relatedParty: 'XX公司',
    severity: '重大',
    occurDate: '2024-01-18',
    impact: '债券价格下跌15%',
    status: '处置中'
  },
  {
    eventType: '评级下调',
    description: 'YY公司主体信用评级由AA+下调至AA',
    relatedParty: 'YY公司',
    severity: '高',
    occurDate: '2024-01-15',
    impact: '估值损失约2000万',
    status: '已完成'
  },
  {
    eventType: '经营和财务状况下滑',
    description: 'ZZ公司发布业绩预告，净利润同比下降50%',
    relatedParty: 'ZZ公司',
    severity: '中',
    occurDate: '2024-01-12',
    impact: '密切关注',
    status: '监控中'
  },
  {
    eventType: '不能按时偿付本息',
    description: 'AA债券发生实质性违约，未能按期支付利息',
    relatedParty: 'AA集团',
    severity: '重大',
    occurDate: '2024-01-10',
    impact: '本息损失5000万',
    status: '处置中'
  }
])

// 压力测试情景数据
const stressScenarios = ref([
  {
    id: 1,
    name: '轻度冲击',
    type: 'light',
    typeLabel: '轻度',
    description: '利率上升50BP，汇率贬值2%，股市下跌5%',
    impactRate: '+50BP',
    impactFx: '-2%',
    impactStock: '-5%',
    varChange: '+15%',
    varClass: 'var-warning'
  },
  {
    id: 2,
    name: '中度冲击',
    type: 'moderate',
    typeLabel: '中度',
    description: '利率上升100BP，汇率贬值5%，股市下跌10%',
    impactRate: '+100BP',
    impactFx: '-5%',
    impactStock: '-10%',
    varChange: '+35%',
    varClass: 'var-danger'
  },
  {
    id: 3,
    name: '重度冲击',
    type: 'severe',
    typeLabel: '重度',
    description: '利率上升200BP，汇率贬值10%，股市下跌20%',
    impactRate: '+200BP',
    impactFx: '-10%',
    impactStock: '-20%',
    varChange: '+75%',
    varClass: 'var-critical'
  }
])

// 压力测试结果
const stressTestResults = ref([
  {
    scenario: '轻度冲击',
    baselineVar: '2.5',
    stressedVar: '2.88',
    varChange: '+15.2%',
    varChangeClass: 'change-danger',
    portfolioValue: '635',
    lossAmount: '-12.5',
    riskLevel: '低',
    recommendation: '保持当前仓位，适当关注利率风险'
  },
  {
    scenario: '中度冲击',
    baselineVar: '2.5',
    stressedVar: '3.38',
    varChange: '+35.2%',
    varChangeClass: 'change-danger',
    portfolioValue: '635',
    lossAmount: '-45.8',
    riskLevel: '中',
    recommendation: '建议降低利率敏感资产仓位，增加对冲'
  },
  {
    scenario: '重度冲击',
    baselineVar: '2.5',
    stressedVar: '4.38',
    varChange: '+75.2%',
    varChangeClass: 'change-critical',
    portfolioValue: '635',
    lossAmount: '-125.5',
    riskLevel: '高',
    recommendation: '立即启动应急预案，大幅降低风险敞口'
  }
])

const marketValueRef = ref()
const interestRateRef = ref()
const exchangeRateRef = ref()
const exposureRef = ref()
const stressVarRef = ref()
const stressValueRef = ref()
const lprTrendRef = ref()
const bondYieldRef = ref()
const exchangeRateTrendRef = ref()

let marketValueChart = null
let interestRateChart = null
let exchangeRateChart = null
let exposureChart = null
let stressVarChart = null
let stressValueChart = null
let lprTrendChart = null
let bondYieldChart = null
let exchangeRateTrendChart = null

// 获取情景类型标签颜色
const getScenarioTypeTag = (type) => {
  const colors = { light: 'success', moderate: 'warning', severe: 'danger' }
  return colors[type] || 'info'
}

// 获取风险等级标签颜色
const getRiskLevelTag = (level) => {
  const colors = { '低': 'success', '中': 'warning', '高': 'danger' }
  return colors[level] || 'info'
}

// 新增：市场重大事项辅助函数
const getSeverityTagType = (severity) => {
  const types = {
    '重大': 'danger',
    '高': 'danger',
    '中': 'warning',
    '低': 'info'
  }
  return types[severity] || 'info'
}

const getEventCountType = () => {
  const importantCount = materialEvents.value.filter(e => e.severity !== '低').length
  if (importantCount === 0) return 'success'
  if (importantCount <= 2) return 'warning'
  return 'danger'
}

const initMarketValueChart = () => {
  marketValueChart = echarts.init(marketValueRef.value)
  marketValueChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { top: 'top' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月', '6月'] },
    yAxis: { type: 'value', name: '亿元' },
    series: [{
      name: '投资市值',
      type: 'line',
      smooth: true,
      data: [580, 595, 610, 605, 620, 635],
      areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(84, 112, 198, 0.5)' }, { offset: 1, color: 'rgba(84, 112, 198, 0.1)' }]) }
    }]
  })
}

const initInterestRateChart = () => {
  interestRateChart = echarts.init(interestRateRef.value)
  interestRateChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月', '6月'] },
    yAxis: { type: 'value', name: '%' },
    series: [{
      name: 'SHIBOR',
      type: 'line',
      smooth: true,
      data: [2.5, 2.6, 2.55, 2.7, 2.65, 2.8]
    }]
  })
}

const initExchangeRateChart = () => {
  exchangeRateChart = echarts.init(exchangeRateRef.value)
  exchangeRateChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月', '6月'] },
    yAxis: { type: 'value', name: '汇率' },
    series: [{
      name: '美元/人民币',
      type: 'line',
      smooth: true,
      data: [7.15, 7.18, 7.12, 7.20, 7.22, 7.25]
    }]
  })
}

const initExposureChart = () => {
  exposureChart = echarts.init(exposureRef.value)
  exposureChart.setOption({
    tooltip: { trigger: 'item' },
    legend: { top: 'top' },
    series: [{
      type: 'pie',
      radius: '60%',
      data: [
        { value: 450, name: '利率风险敞口' },
        { value: 320, name: '汇率风险敞口' },
        { value: 280, name: '商品风险敞口' },
        { value: 150, name: '股票风险敞口' }
      ]
    }]
  })
}

const initStressVarChart = () => {
  if (!stressVarRef.value) return
  stressVarChart = echarts.init(stressVarRef.value)
  stressVarChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { top: 'top' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: ['基准', '轻度', '中度', '重度'] },
    yAxis: { type: 'value', name: '亿元' },
    series: [
      {
        name: 'VaR',
        type: 'bar',
        data: [2.5, 2.88, 3.38, 4.38],
        itemStyle: {
          color: (params) => {
            const colors = ['#67c23a', '#e6a23c', '#f56c6c', '#cc0000']
            return colors[params.dataIndex]
          }
        }
      }
    ]
  })
}

const initStressValueChart = () => {
  if (!stressValueRef.value) return
  stressValueChart = echarts.init(stressValueRef.value)
  stressValueChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { top: 'top' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: ['基准', '轻度', '中度', '重度'] },
    yAxis: { type: 'value', name: '亿元' },
    series: [
      {
        name: '组合价值',
        type: 'line',
        smooth: true,
        data: [635, 622.5, 589.2, 509.5],
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(64, 158, 255, 0.5)' },
            { offset: 1, color: 'rgba(64, 158, 255, 0.1)' }
          ])
        }
      }
    ]
  })
}

// 新增：初始化LPR利率趋势图
const initLprTrendChart = () => {
  if (!lprTrendRef.value) return
  lprTrendChart = echarts.init(lprTrendRef.value)

  const data1Y = [4.31, 4.15, 3.85, 3.70, 3.45, 3.45]
  const data5Y = [4.85, 4.65, 4.35, 4.30, 3.95, 3.95]
  const months = ['2019', '2020', '2021', '2022', '2023', '2024']

  lprTrendChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { top: 'top' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: months },
    yAxis: { type: 'value', name: '%' },
    series: [
      {
        name: '1年期LPR',
        type: 'line',
        smooth: true,
        data: data1Y,
        itemStyle: { color: '#5470c6' }
      },
      {
        name: '5年期LPR',
        type: 'line',
        smooth: true,
        data: data5Y,
        itemStyle: { color: '#91cc75' }
      }
    ]
  })
}

// 新增：初始化国债收益率曲线图
const initBondYieldChart = () => {
  if (!bondYieldRef.value) return
  bondYieldChart = echarts.init(bondYieldRef.value)

  const data1Y = [2.35, 2.50, 2.45, 2.30, 2.40, 2.35]
  const data10Y = [2.75, 2.90, 2.85, 2.70, 2.80, 2.75]
  const months = ['1月', '2月', '3月', '4月', '5月', '6月']

  bondYieldChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { top: 'top' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: months },
    yAxis: { type: 'value', name: '%' },
    series: [
      {
        name: '1年期国债收益率',
        type: 'line',
        smooth: true,
        data: data1Y,
        itemStyle: { color: '#fac858' }
      },
      {
        name: '10年期国债收益率',
        type: 'line',
        smooth: true,
        data: data10Y,
        itemStyle: { color: '#ee6666' }
      }
    ]
  })
}

// 新增：初始化汇率趋势分析图
const initExchangeRateTrendChart = () => {
  if (!exchangeRateTrendRef.value) return
  exchangeRateTrendChart = echarts.init(exchangeRateTrendRef.value)

  // 生成近2年的月度数据
  const data1Y = {
    months: ['2024-02', '2024-04', '2024-06', '2024-08', '2024-10', '2024-12', '2025-02'],
    usdCny: [7.19, 7.24, 7.26, 7.17, 7.12, 7.25, 7.28],
    eurCny: [7.82, 7.88, 7.85, 7.78, 7.72, 7.85, 7.90],
    jpyCny: [0.048, 0.049, 0.047, 0.046, 0.045, 0.047, 0.048]
  }

  const data2Y = {
    months: ['2023-02', '2023-05', '2023-08', '2023-11', '2024-02', '2024-05', '2024-08', '2024-11', '2025-02'],
    usdCny: [6.90, 7.05, 7.18, 7.24, 7.19, 7.24, 7.26, 7.17, 7.28],
    eurCny: [7.45, 7.58, 7.72, 7.85, 7.82, 7.88, 7.85, 7.78, 7.90],
    jpyCny: [0.051, 0.052, 0.050, 0.049, 0.048, 0.049, 0.047, 0.046, 0.048]
  }

  const currentData = exchangeRateTimeRange.value === '1Y' ? data1Y : data2Y

  exchangeRateTrendChart.setOption({
    tooltip: {
      trigger: 'axis',
      formatter: (params) => {
        let result = params[0].axisValue + '<br/>'
        params.forEach(item => {
          result += `${item.marker} ${item.seriesName}: ${item.value}<br/>`
        })
        return result
      }
    },
    legend: { top: 'top' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: currentData.months,
      axisLabel: { rotate: 30 }
    },
    yAxis: { type: 'value', name: '汇率' },
    series: [
      {
        name: '美元/人民币',
        type: 'line',
        smooth: true,
        data: currentData.usdCny,
        itemStyle: { color: '#5470c6' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(84, 112, 198, 0.3)' },
            { offset: 1, color: 'rgba(84, 112, 198, 0.05)' }
          ])
        }
      },
      {
        name: '欧元/人民币',
        type: 'line',
        smooth: true,
        data: currentData.eurCny,
        itemStyle: { color: '#91cc75' }
      },
      {
        name: '100日元/人民币',
        type: 'line',
        smooth: true,
        data: currentData.jpyCny,
        itemStyle: { color: '#fac858' }
      }
    ]
  })
}

const refreshData = () => {
  ElMessage.success('数据刷新成功')
}

const exportData = () => {
  ElMessage.success('数据导出成功')
}

const handleResize = () => {
  marketValueChart?.resize()
  interestRateChart?.resize()
  exchangeRateChart?.resize()
  exposureChart?.resize()
  stressVarChart?.resize()
  stressValueChart?.resize()
  lprTrendChart?.resize()
  bondYieldChart?.resize()
  exchangeRateTrendChart?.resize()
}

onMounted(() => {
  nextTick(() => {
    initMarketValueChart()
    initInterestRateChart()
    initExchangeRateChart()
    initExposureChart()
    initLprTrendChart()
    initBondYieldChart()
    initExchangeRateTrendChart()
  })
  window.addEventListener('resize', handleResize)
})

// 监听Tab切换，初始化压力测试图表
const initStressTestCharts = () => {
  nextTick(() => {
    if (activeTab.value === 'stress-test') {
      initStressVarChart()
      initStressValueChart()
    }
  })
}

// 监听activeTab变化
watch(activeTab, (newVal) => {
  if (newVal === 'stress-test') {
    nextTick(() => {
      initStressVarChart()
      initStressValueChart()
    })
  }
})

// 监听汇率时间范围变化
watch(exchangeRateTimeRange, () => {
  nextTick(() => {
    initExchangeRateTrendChart()
  })
})

onUnmounted(() => {
  marketValueChart?.dispose()
  interestRateChart?.dispose()
  exchangeRateChart?.dispose()
  exposureChart?.dispose()
  stressVarChart?.dispose()
  stressValueChart?.dispose()
  lprTrendChart?.dispose()
  bondYieldChart?.dispose()
  exchangeRateTrendChart?.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped lang="scss">
.market-risk {
  .header-card { margin-bottom: 20px; }
  .tabs-card {
    .el-tabs {
      :deep(.el-tabs__content) {
        padding-top: 20px;
      }
    }
  }
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    .title-section h2 { margin: 0 0 8px 0; font-size: 20px; font-weight: 600; color: #333; }
    .subtitle { margin: 0; font-size: 13px; color: #999; }
    .action-section { display: flex; gap: 12px; }
  }
  .metrics-row, .chart-row { margin-bottom: 20px; }
  .metric-card { margin-bottom: 20px; text-align: center; }
  .metric-value { font-size: 28px; font-weight: 600; color: #409eff; margin-bottom: 8px; }
  .metric-name { font-size: 14px; color: #666; }
  .chart-container { width: 100%; height: 350px; }

  // 压力测试样式
  .scenario-card {
    margin-bottom: 20px;
    border-left: 4px solid;

    &.scenario-light { border-left-color: #67c23a; }
    &.scenario-moderate { border-left-color: #e6a23c; }
    &.scenario-severe { border-left-color: #f56c6c; }

    .scenario-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 16px;

      h3 { margin: 0; font-size: 16px; font-weight: 600; }
    }

    .scenario-content {
      .scenario-desc {
        margin: 0 0 16px 0;
        font-size: 14px;
        color: #666;
        line-height: 1.5;
      }

      .scenario-metrics {
        display: flex;
        flex-direction: column;
        gap: 12px;
        margin-bottom: 16px;

        .metric-item {
          display: flex;
          justify-content: space-between;
          padding: 8px 12px;
          background: #f5f7fa;
          border-radius: 4px;

          .metric-label { font-size: 13px; color: #666; }
          .metric-value { font-size: 14px; font-weight: 600; color: #333; }
        }
      }

      .scenario-result {
        padding-top: 12px;
        border-top: 1px solid #ebeef5;

        .result-item {
          display: flex;
          justify-content: space-between;
          align-items: center;

          .result-label { font-size: 13px; color: #666; }
          .result-value {
            font-size: 16px;
            font-weight: 600;

            &.var-warning { color: #e6a23c; }
            &.var-danger { color: #f56c6c; }
            &.var-critical { color: #cc0000; }
          }
        }
      }
    }
  }

  .change-danger { color: #f56c6c; }
  .change-critical { color: #cc0000; }

  // 新增：P0核心功能样式
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .cost-benefit-card {
    margin-bottom: 20px;

    .cost-benefit-item {
      padding: 16px;
      border: 1px solid #ebeef5;
      border-radius: 8px;
      background: #fafafa;

      .cb-label {
        font-size: 13px;
        color: #666;
        margin-bottom: 8px;
      }

      .cb-value {
        font-size: 24px;
        font-weight: 600;
        margin-bottom: 4px;
      }

      .cb-comparison {
        font-size: 12px;
        color: #909399;

        .comparison-label {
          margin-right: 4px;
        }

        .comparison-value {
          font-weight: 600;
        }
      }
    }
  }

  .material-events-card {
    margin-bottom: 20px;
  }

  // 新增：汇率影响分析样式
  .impact-analysis {
    display: flex;
    flex-direction: column;
    gap: 20px;

    .impact-item {
      padding: 20px;
      border: 1px solid #ebeef5;
      border-radius: 8px;
      background: linear-gradient(135deg, #fafafa 0%, #f5f7fa 100%);
      transition: all 0.3s ease;

      &:hover {
        box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
        transform: translateY(-2px);
      }

      .impact-label {
        font-size: 14px;
        color: #666;
        margin-bottom: 12px;
        font-weight: 500;
      }

      .impact-value {
        margin-bottom: 8px;

        .impact-number {
          font-size: 32px;
          font-weight: 600;
          color: #409eff;
          line-height: 1;
        }

        .impact-unit {
          font-size: 16px;
          color: #909399;
          margin-left: 4px;
        }
      }

      .impact-trend {
        display: flex;
        align-items: center;
        gap: 6px;
        font-size: 13px;
        color: #67c23a;

        .el-icon {
          font-size: 16px;
        }

        &.neutral {
          color: #909399;
        }
      }
    }
  }
}
@media (max-width: 768px) {
  .market-risk .chart-container { height: 250px; }
}
</style>
