<template>
  <div class="operational-risk">
    <el-card shadow="hover" class="header-card">
      <div class="card-header">
        <div class="title-section">
          <h2>操作风险</h2>
          <p class="subtitle">监测内部流程、人员、系统等操作风险</p>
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
          <div class="metric-trend" :class="metric.trendClass">
            <el-icon><component :is="metric.trendIcon" /></el-icon>
            <span>{{ metric.trend }}</span>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <el-col :xs="24" :md="12">
        <el-card>
          <template #header><span>信贷业务操作指标</span></template>
          <div ref="creditOperationRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="12">
        <el-card>
          <template #header><span>结算业务操作指标</span></template>
          <div ref="settlementOperationRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <el-col :xs="24" :md="12">
        <el-card>
          <template #header><span>金融市场业务指标</span></template>
          <div ref="financialMarketRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="12">
        <el-card>
          <template #header><span>财务管理指标</span></template>
          <div ref="financialMgmtRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-card>
      <template #header><span>操作风险事件统计</span></template>
      <el-table :data="operationEvents" stripe>
        <el-table-column prop="eventDate" label="事件日期" width="120" />
        <el-table-column prop="eventType" label="事件类型" />
        <el-table-column prop="department" label="涉及部门" />
        <el-table-column prop="lossAmount" label="损失金额(万元)" sortable />
        <el-table-column prop="level" label="风险等级">
          <template #default="{ row }">
            <el-tag :type="getLevelTagType(row.level)">{{ row.level }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="处理状态">
          <template #default="{ row }">
            <el-tag :type="row.status === '已处理' ? 'success' : 'warning'">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增：大额交易监测 -->
    <el-card class="large-transaction-card">
      <template #header>
        <div class="card-header">
          <span>大额交易监测</span>
          <el-tag type="danger" v-if="largeTransactions.filter(t => t.exceeded).length > 0">
            {{ largeTransactions.filter(t => t.exceeded).length }} 笔超限
          </el-tag>
        </div>
      </template>
      <el-table :data="largeTransactions" stripe>
        <el-table-column prop="transactionId" label="交易编号" width="150" />
        <el-table-column prop="payer" label="付款方" width="150" />
        <el-table-column prop="payee" label="收款方" width="150" />
        <el-table-column prop="amount" label="交易金额(万元)" sortable align="right">
          <template #default="{ row }">
            <span :class="{ 'exceed-amount': row.exceeded }">{{ row.amount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="limit" label="限额(万元)" width="120" align="right" />
        <el-table-column prop="exceededAmount" label="超限金额(万元)" width="130" align="right">
          <template #default="{ row }">
            <span v-if="row.exceededAmount > 0" class="exceed-amount">{{ row.exceededAmount }}</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="time" label="交易时间" width="160" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.exceeded ? 'danger' : 'success'" size="small">
              {{ row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="viewTransactionDetail(row)">详情</el-button>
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
                      <span class="metric-label">事件增长率</span>
                      <span class="metric-value">{{ scenario.eventGrowth }}</span>
                    </div>
                    <div class="metric-item">
                      <span class="metric-label">损失增长</span>
                      <span class="metric-value">{{ scenario.lossGrowth }}</span>
                    </div>
                    <div class="metric-item">
                      <span class="metric-label">系统故障率</span>
                      <span class="metric-value">{{ scenario.systemFailure }}</span>
                    </div>
                  </div>
                  <div class="scenario-result">
                    <div class="result-item">
                      <span class="result-label">预计损失</span>
                      <span class="result-value" :class="scenario.lossClass">{{ scenario.estimatedLoss }}</span>
                    </div>
                  </div>
                </div>
              </el-card>
            </el-col>
          </el-row>

          <el-row :gutter="20" class="chart-row">
            <el-col :xs="24" :md="12">
              <el-card>
                <template #header><span>压力情景下的操作风险事件</span></template>
                <div ref="stressEventRef" class="chart-container"></div>
              </el-card>
            </el-col>
            <el-col :xs="24" :md="12">
              <el-card>
                <template #header><span>压力情景下的损失金额</span></template>
                <div ref="stressLossRef" class="chart-container"></div>
              </el-card>
            </el-col>
          </el-row>

          <el-card>
            <template #header><span>压力测试结果汇总</span></template>
            <el-table :data="stressTestResults" stripe>
              <el-table-column prop="scenario" label="压力情景" width="120" />
              <el-table-column prop="baselineEvents" label="基准事件数" width="120" />
              <el-table-column prop="stressedEvents" label="压力事件数" width="120" />
              <el-table-column prop="eventChange" label="事件变化" width="120">
                <template #default="{ row }">
                  <span :class="row.changeClass">{{ row.eventChange }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="baselineLoss" label="基准损失(万元)" width="130" />
              <el-table-column prop="stressedLoss" label="压力损失(万元)" width="130" />
              <el-table-column prop="lossIncrease" label="损失增长(万元)" width="130" />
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
import { Download, Refresh, ArrowUp, ArrowDown } from '@element-plus/icons-vue'

const activeTab = ref('overview')

const keyMetrics = ref([
  { id: 1, name: '操作风险事件数', value: '28', trend: '较上月-5', trendIcon: 'ArrowDown', trendClass: 'trend-down' },
  { id: 2, name: '操作损失金额', value: '156万', trend: '较上月+23万', trendIcon: 'ArrowUp', trendClass: 'trend-up' },
  { id: 3, name: '业务差错率', value: '0.12%', trend: '较上月-0.03%', trendIcon: 'ArrowDown', trendClass: 'trend-down' },
  { id: 4, name: '系统异常次数', value: '15', trend: '较上月-3', trendIcon: 'ArrowDown', trendClass: 'trend-down' }
])

const operationEvents = ref([
  { eventDate: '2024-01-15', eventType: '录入错误', department: '信贷部', lossAmount: 5.2, level: '低', status: '已处理' },
  { eventDate: '2024-01-18', eventType: '流程违规', department: '运营部', lossAmount: 12.5, level: '中', status: '处理中' },
  { eventDate: '2024-01-20', eventType: '系统故障', department: '科技部', lossAmount: 28.0, level: '高', status: '已处理' }
])

// 新增：大额交易监测数据
const largeTransactions = ref([
  {
    transactionId: 'TXN20240120001',
    payer: 'XX公司',
    payee: 'YY公司',
    amount: 520,
    limit: 500,
    exceededAmount: 20,
    time: '2024-01-20 10:30:15',
    status: '预警',
    exceeded: true
  },
  {
    transactionId: 'TXN20240120002',
    payer: 'ZZ集团',
    payee: 'AA实业',
    amount: 480,
    limit: 500,
    exceededAmount: 0,
    time: '2024-01-20 11:15:22',
    status: '正常',
    exceeded: false
  },
  {
    transactionId: 'TXN20240119003',
    payer: 'BB投资',
    payee: 'CC基金',
    amount: 650,
    limit: 500,
    exceededAmount: 150,
    time: '2024-01-19 14:20:33',
    status: '预警',
    exceeded: true
  },
  {
    transactionId: 'TXN20240119004',
    payer: 'DD科技',
    payee: 'EE研发',
    amount: 495,
    limit: 500,
    exceededAmount: 0,
    time: '2024-01-19 16:45:10',
    status: '正常',
    exceeded: false
  }
])

// 查看交易详情
const viewTransactionDetail = (row) => {
  ElMessage.info(`查看交易详情: ${row.transactionId}`)
}

// 压力测试情景数据
const stressScenarios = ref([
  {
    id: 1,
    name: '轻度压力',
    type: 'light',
    typeLabel: '轻度',
    description: '业务量增加30%，人员配备不变，系统负载上升',
    eventGrowth: '+15%',
    lossGrowth: '+20%',
    systemFailure: '2%',
    estimatedLoss: '+180万',
    lossClass: 'loss-warning'
  },
  {
    id: 2,
    name: '中度压力',
    type: 'moderate',
    typeLabel: '中度',
    description: '业务量增加50%，关键人员流失，系统老化',
    eventGrowth: '+35%',
    lossGrowth: '+45%',
    systemFailure: '5%',
    estimatedLoss: '+380万',
    lossClass: 'loss-danger'
  },
  {
    id: 3,
    name: '重度压力',
    type: 'severe',
    typeLabel: '重度',
    description: '业务量翻倍，系统重大故障，人员严重不足',
    eventGrowth: '+80%',
    lossGrowth: '+120%',
    systemFailure: '15%',
    estimatedLoss: '+850万',
    lossClass: 'loss-critical'
  }
])

// 压力测试结果
const stressTestResults = ref([
  {
    scenario: '轻度压力',
    baselineEvents: '28',
    stressedEvents: '32',
    eventChange: '+14.3%',
    changeClass: 'change-danger',
    baselineLoss: '156',
    stressedLoss: '336',
    lossIncrease: '+180',
    riskLevel: '低',
    recommendation: '适当增加人员培训，优化流程'
  },
  {
    scenario: '中度压力',
    baselineEvents: '28',
    stressedEvents: '38',
    eventChange: '+35.7%',
    changeClass: 'change-danger',
    baselineLoss: '156',
    stressedLoss: '536',
    lossIncrease: '+380',
    riskLevel: '中',
    recommendation: '增加人员配备，升级系统设备'
  },
  {
    scenario: '重度压力',
    baselineEvents: '28',
    stressedEvents: '50',
    eventChange: '+78.6%',
    changeClass: 'change-critical',
    baselineLoss: '156',
    stressedLoss: '1006',
    lossIncrease: '+850',
    riskLevel: '高',
    recommendation: '立即启动应急预案，增加人员和系统冗余'
  }
])

const creditOperationRef = ref()
const settlementOperationRef = ref()
const financialMarketRef = ref()
const financialMgmtRef = ref()
const stressEventRef = ref()
const stressLossRef = ref()

let creditOperationChart = null
let settlementOperationChart = null
let financialMarketChart = null
let financialMgmtChart = null
let stressEventChart = null
let stressLossChart = null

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

const getLevelTagType = (level) => {
  const map = { '高': 'danger', '中': 'warning', '低': 'info' }
  return map[level] || 'info'
}

const initCreditOperationChart = () => {
  creditOperationChart = echarts.init(creditOperationRef.value)
  creditOperationChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月', '6月'] },
    yAxis: { type: 'value', name: '差错率(%)' },
    series: [{
      name: '信贷差错率',
      type: 'line',
      smooth: true,
      data: [0.18, 0.15, 0.16, 0.14, 0.13, 0.12]
    }]
  })
}

const initSettlementOperationChart = () => {
  settlementOperationChart = echarts.init(settlementOperationRef.value)
  settlementOperationChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月', '6月'] },
    yAxis: { type: 'value', name: '笔数' },
    series: [{
      name: '结算差错',
      type: 'bar',
      data: [8, 6, 7, 5, 4, 5]
    }]
  })
}

const initFinancialMarketChart = () => {
  financialMarketChart = echarts.init(financialMarketRef.value)
  financialMarketChart.setOption({
    tooltip: { trigger: 'item' },
    legend: { top: 'top' },
    series: [{
      type: 'pie',
      radius: '60%',
      data: [
        { value: 12, name: '交易失误' },
        { value: 8, name: '流程错误' },
        { value: 5, name: '系统异常' },
        { value: 3, name: '其他' }
      ]
    }]
  })
}

const initFinancialMgmtChart = () => {
  financialMgmtChart = echarts.init(financialMgmtRef.value)
  financialMgmtChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月', '6月'] },
    yAxis: { type: 'value', name: '件数' },
    series: [{
      name: '财务异常',
      type: 'line',
      step: 'middle',
      data: [5, 3, 4, 2, 3, 2]
    }]
  })
}

const initStressEventChart = () => {
  if (!stressEventRef.value) return
  stressEventChart = echarts.init(stressEventRef.value)
  stressEventChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { top: 'top' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: ['基准', '轻度', '中度', '重度'] },
    yAxis: { type: 'value', name: '件数' },
    series: [
      {
        name: '操作风险事件',
        type: 'bar',
        data: [28, 32, 38, 50],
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

const initStressLossChart = () => {
  if (!stressLossRef.value) return
  stressLossChart = echarts.init(stressLossRef.value)
  stressLossChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { top: 'top' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: ['基准', '轻度', '中度', '重度'] },
    yAxis: { type: 'value', name: '万元' },
    series: [
      {
        name: '损失金额',
        type: 'line',
        smooth: true,
        data: [156, 336, 536, 1006],
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(245, 108, 108, 0.5)' },
            { offset: 1, color: 'rgba(245, 108, 108, 0.1)' }
          ])
        }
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
  creditOperationChart?.resize()
  settlementOperationChart?.resize()
  financialMarketChart?.resize()
  financialMgmtChart?.resize()
  stressEventChart?.resize()
  stressLossChart?.resize()
}

onMounted(() => {
  nextTick(() => {
    initCreditOperationChart()
    initSettlementOperationChart()
    initFinancialMarketChart()
    initFinancialMgmtChart()
  })
  window.addEventListener('resize', handleResize)
})

// 监听activeTab变化
watch(activeTab, (newVal) => {
  if (newVal === 'stress-test') {
    nextTick(() => {
      initStressEventChart()
      initStressLossChart()
    })
  }
})

onUnmounted(() => {
  creditOperationChart?.dispose()
  settlementOperationChart?.dispose()
  financialMarketChart?.dispose()
  financialMgmtChart?.dispose()
  stressEventChart?.dispose()
  stressLossChart?.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped lang="scss">
.operational-risk {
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
  .metric-name { font-size: 14px; color: #666; margin-bottom: 8px; }
  .metric-trend {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 4px;
    font-size: 12px;
    &.trend-up { color: #f56c6c; }
    &.trend-down { color: #67c23a; }
  }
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

            &.loss-warning { color: #e6a23c; }
            &.loss-danger { color: #f56c6c; }
            &.loss-critical { color: #cc0000; }
          }
        }
      }
    }
  }

  .change-danger { color: #f56c6c; }
  .change-critical { color: #cc0000; }

  // 新增：大额交易监测样式
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .large-transaction-card {
    margin-bottom: 20px;
  }

  .exceed-amount {
    color: #f56c6c;
    font-weight: 600;
  }
}
@media (max-width: 768px) {
  .operational-risk .chart-container { height: 250px; }
}
</style>
