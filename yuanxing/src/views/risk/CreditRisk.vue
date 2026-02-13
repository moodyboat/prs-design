<template>
  <div class="credit-risk">
    <el-card shadow="hover" class="header-card">
      <div class="card-header">
        <div class="title-section">
          <h2>信用风险分析</h2>
          <p class="subtitle">监测集团信用风险暴露和资产质量</p>
        </div>
        <div class="action-section">
          <el-button @click="exportData">
            <el-icon><Download /></el-icon>
            导出数据
          </el-button>
          <el-button type="primary" @click="refreshData">
            <el-icon><Refresh /></el-icon>
            刷新数据
          </el-button>
        </div>
      </div>
    </el-card>

    <el-card shadow="hover" class="filter-card">
      <el-form :inline="true" :model="filterForm">
        <el-form-item label="选择企业">
          <el-select v-model="filterForm.companyId" placeholder="请选择企业" style="width: 250px">
            <el-option v-for="company in companies" :key="company.id" :label="company.name" :value="company.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="时间区间">
          <el-date-picker v-model="filterForm.dateRange" type="daterange" style="width: 300px" />
        </el-form-item>
        <el-form-item label="行业类型">
          <el-select v-model="filterForm.industry" placeholder="全部行业" style="width: 150px">
            <el-option label="制造业" value="manufacturing" />
            <el-option label="金融业" value="finance" />
            <el-option label="服务业" value="service" />
          </el-select>
        </el-form-item>
      </el-form>
    </el-card>

    <el-row :gutter="20" class="metrics-row">
      <el-col :xs="24" :sm="12" :md="6" v-for="metric in keyMetrics" :key="metric.id">
        <el-card class="metric-card" :class="`metric-${metric.level}`">
          <div class="metric-content">
            <div class="metric-value">{{ metric.value }}</div>
            <div class="metric-name">{{ metric.name }}</div>
            <div class="metric-trend" :class="metric.trendClass">
              <el-icon><component :is="metric.trendIcon" /></el-icon>
              <span>{{ metric.trend }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <el-col :xs="24" :md="12">
        <el-card>
          <template #header><span>客户信用评级分布</span></template>
          <div ref="ratingDistRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="12">
        <el-card>
          <template #header><span>行业板块风险分布</span></template>
          <div ref="industryRiskRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <el-col :xs="24" :md="12">
        <el-card>
          <template #header><span>地区风险分布</span></template>
          <div ref="regionRiskRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="12">
        <el-card>
          <template #header><span>不良贷款率趋势</span></template>
          <div ref="nplTrendRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-card>
      <template #header><span>前十大客户集中度</span></template>
      <div ref="topConcentrationRef" class="chart-container"></div>
    </el-card>

    <!-- 新增：贷款质量迁徙率 -->
    <el-card>
      <template #header>
        <div class="card-header">
          <span>贷款质量迁徙率</span>
          <el-select v-model="migrationPeriod" size="small" style="width: 150px">
            <el-option label="2024Q4" value="2024Q4" />
            <el-option label="2024Q3" value="2024Q3" />
            <el-option label="2024Q2" value="2024Q2" />
          </el-select>
        </div>
      </template>
      <div ref="migrationRateRef" class="chart-container"></div>
    </el-card>

    <!-- 新增：风险集中度监测 -->
    <el-row :gutter="20" class="metrics-row">
      <el-col :xs="24" :sm="12" :md="8" v-for="metric in concentrationMetrics" :key="metric.id">
        <el-card class="metric-card" :class="`metric-${metric.level}`">
          <div class="metric-content">
            <div class="metric-header">
              <span class="metric-name">{{ metric.name }}</span>
              <el-tag :type="metric.level === 'danger' ? 'danger' : (metric.level === 'warning' ? 'warning' : 'success')" size="small">
                {{ metric.status }}
              </el-tag>
            </div>
            <div class="metric-value-row">
              <span class="metric-value">{{ metric.value }}</span>
              <span class="metric-threshold">{{ metric.limit }}</span>
            </div>
            <div class="metric-footer" v-if="metric.exceeded">
              <el-icon color="#f56c6c"><Warning /></el-icon>
              <span class="exceed-amount">超限 {{ metric.exceedAmount }}{{ metric.unit }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 新增：单一股东贷款超限监测 -->
    <el-card class="alert-card">
      <template #header>
        <div class="card-header">
          <span>单一股东贷款超限监测</span>
          <el-tag type="danger" v-if="shareholderLimitExceedList.length > 0">
            {{ shareholderLimitExceedList.length }} 家超限
          </el-tag>
        </div>
      </template>
      <el-table :data="shareholderLimitExceedList" stripe>
        <el-table-column prop="shareholderName" label="股东名称" width="200" />
        <el-table-column prop="shareholdingRatio" label="持股比例(%)" width="120" align="right" />
        <el-table-column prop="loanAmount" label="贷款余额(亿)" width="120" align="right" />
        <el-table-column prop="registeredCapital" label="注册资本(亿)" width="120" align="right" />
        <el-table-column prop="limitRatio" label="监管限额(%)" width="120" align="right" />
        <el-table-column prop="exceededAmount" label="超限金额(亿)" width="120" align="right">
          <template #default="{ row }">
            <span :class="{ 'exceed-value': row.exceededAmount > 0 }">{{ row.exceededAmount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="riskLevel" label="风险等级" width="100">
          <template #default="{ row }">
            <el-tag :type="row.exceededAmount > 0 ? 'danger' : 'success'" size="small">
              {{ row.exceededAmount > 0 ? '高风险' : '正常' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="lastUpdate" label="最后更新" width="110" />
      </el-table>
    </el-card>

    <el-card class="table-card">
      <template #header><span>授信集中度分析</span></template>
      <el-table :data="concentrationData" stripe>
        <el-table-column prop="clientName" label="客户名称" />
        <el-table-column prop="creditAmount" label="授信金额(万元)" sortable />
        <el-table-column prop="ratio" label="占比(%)" sortable />
        <el-table-column prop="rating" label="信用评级">
          <template #default="{ row }">
            <el-tag :type="getRatingTagType(row.rating)">{{ row.rating }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, nextTick, watch } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { Download, Refresh, ArrowUp, ArrowDown, Warning } from '@element-plus/icons-vue'

const filterForm = reactive({
  companyId: 1,
  dateRange: [],
  industry: ''
})

const companies = ref([
  { id: 1, name: '集团总部' },
  { id: 2, name: 'A子公司' },
  { id: 3, name: 'B子公司' }
])

const keyMetrics = ref([
  { id: 1, name: '不良贷款率', value: '1.82%', trend: '较上月-0.12%', trendIcon: 'ArrowDown', trendClass: 'trend-down', level: 'safe' },
  { id: 2, name: '关注类贷款占比', value: '2.35%', trend: '较上月+0.08%', trendIcon: 'ArrowUp', trendClass: 'trend-up', level: 'warning' },
  { id: 3, name: '拨备覆盖率', value: '185.3%', trend: '较上月+2.1%', trendIcon: 'ArrowUp', trendClass: 'trend-up', level: 'safe' },
  { id: 4, name: '信用风险敞口', value: '1250亿', trend: '较上月+50亿', trendIcon: 'ArrowUp', trendClass: 'trend-up', level: 'warning' }
])

const concentrationData = ref([
  { clientName: '客户A', creditAmount: 50000, ratio: 8.5, rating: 'AAA' },
  { clientName: '客户B', creditAmount: 45000, ratio: 7.6, rating: 'AA+' },
  { clientName: '客户C', creditAmount: 38000, ratio: 6.4, rating: 'AA' },
  { clientName: '客户D', creditAmount: 32000, ratio: 5.4, rating: 'AA' },
  { clientName: '客户E', creditAmount: 28000, ratio: 4.7, rating: 'A+' }
])

// 新增：贷款质量迁徙率
const migrationPeriod = ref('2024Q4')
const migrationRateData = ref({
  '2024Q4': {
    normalToSpecial: 0.5,
    specialToSubclass: 1.2,
    subclassToDoubtful: 2.8,
    doubtfulToLoss: 15.5
  },
  '2024Q3': {
    normalToSpecial: 0.6,
    specialToSubclass: 1.5,
    subclassToDoubtful: 3.2,
    doubtfulToLoss: 18.2
  },
  '2024Q2': {
    normalToSpecial: 0.7,
    specialToSubclass: 1.8,
    subclassToDoubtful: 3.5,
    doubtfulToLoss: 20.1
  }
})

// 新增：风险集中度监测指标
const concentrationMetrics = ref([
  {
    id: 1,
    name: '前十大借款人集中度',
    value: '68.5%',
    limit: '限额: 60%',
    threshold: 60,
    current: 68.5,
    status: '超限',
    level: 'danger',
    exceeded: true,
    exceedAmount: 8.5,
    unit: '%'
  },
  {
    id: 2,
    name: '单一行业集中度（制造业）',
    value: '27.9%',
    limit: '限额: 30%',
    threshold: 30,
    current: 27.9,
    status: '正常',
    level: 'safe',
    exceeded: false,
    exceedAmount: 0,
    unit: '%'
  },
  {
    id: 3,
    name: '单一集团客户授信集中度',
    value: '15.2%',
    limit: '限额: 15%',
    threshold: 15,
    current: 15.2,
    status: '预警',
    level: 'warning',
    exceeded: true,
    exceedAmount: 0.2,
    unit: '%'
  }
])

// 新增：单一股东贷款超限监测
const shareholderLimitExceedList = ref([
  {
    shareholderName: 'XX集团',
    shareholdingRatio: 55.2,
    loanAmount: 720,
    registeredCapital: 1000,
    limitRatio: 50,
    exceededAmount: 20,
    riskLevel: '高风险',
    lastUpdate: '2024-01-20'
  },
  {
    shareholderName: 'YY投资公司',
    shareholdingRatio: 48.5,
    loanAmount: 520,
    registeredCapital: 980,
    limitRatio: 50,
    exceededAmount: 0,
    riskLevel: '正常',
    lastUpdate: '2024-01-19'
  },
  {
    shareholderName: 'ZZ实业',
    shareholdingRatio: 52.0,
    loanAmount: 580,
    registeredCapital: 1050,
    limitRatio: 50,
    exceededAmount: 5,
    riskLevel: '高风险',
    lastUpdate: '2024-01-18'
  }
])

const ratingDistRef = ref()
const industryRiskRef = ref()
const regionRiskRef = ref()
const nplTrendRef = ref()
const topConcentrationRef = ref()
const migrationRateRef = ref()

let ratingDistChart = null
let industryRiskChart = null
let regionRiskChart = null
let nplTrendChart = null
let topConcentrationChart = null
let migrationRateChart = null

const getRatingTagType = (rating) => {
  if (rating.startsWith('AAA')) return 'success'
  if (rating.startsWith('AA')) return ''
  return 'warning'
}

const initRatingDistChart = () => {
  ratingDistChart = echarts.init(ratingDistRef.value)
  ratingDistChart.setOption({
    tooltip: { trigger: 'item' },
    legend: { top: 'top' },
    series: [{
      type: 'pie',
      radius: '60%',
      data: [
        { value: 35, name: 'AAA' },
        { value: 40, name: 'AA' },
        { value: 20, name: 'A' },
        { value: 5, name: 'BBB及以下' }
      ]
    }]
  })
}

const initIndustryRiskChart = () => {
  industryRiskChart = echarts.init(industryRiskRef.value)
  industryRiskChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: ['制造业', '金融业', '服务业', '房地产', '其他'] },
    yAxis: { type: 'value', name: '风险敞口(亿元)' },
    series: [{
      type: 'bar',
      data: [350, 280, 220, 180, 220],
      itemStyle: { color: '#5470c6' }
    }]
  })
}

const initRegionRiskChart = () => {
  regionRiskChart = echarts.init(regionRiskRef.value)
  regionRiskChart.setOption({
    tooltip: { trigger: 'item' },
    series: [{
      type: 'pie',
      radius: [0, '60%'],
      data: [
        { value: 450, name: '华东' },
        { value: 320, name: '华北' },
        { value: 280, name: '华南' },
        { value: 200, name: '其他' }
      ]
    }]
  })
}

const initNplTrendChart = () => {
  nplTrendChart = echarts.init(nplTrendRef.value)
  nplTrendChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月', '6月'] },
    yAxis: { type: 'value', name: '%' },
    series: [{
      name: '不良贷款率',
      type: 'line',
      smooth: true,
      data: [1.95, 1.90, 1.88, 1.85, 1.83, 1.82]
    }]
  })
}

const initTopConcentrationChart = () => {
  topConcentrationChart = echarts.init(topConcentrationRef.value)
  topConcentrationChart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'value', name: '亿元' },
    yAxis: { type: 'category', data: ['客户E', '客户D', '客户C', '客户B', '客户A'] },
    series: [{
      type: 'bar',
      data: [2.8, 3.2, 3.8, 4.5, 5.0],
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
          { offset: 0, color: '#83bff6' },
          { offset: 1, color: '#188df0' }
        ])
      }
    }]
  })
}

// 新增：初始化贷款质量迁徙率图表
const initMigrationRateChart = () => {
  if (!migrationRateRef.value) return
  migrationRateChart = echarts.init(migrationRateRef.value)

  const data = migrationRateData.value[migrationPeriod.value]
  migrationRateChart.setOption({
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' },
      formatter: (params) => {
        let result = params[0].name + '<br/>'
        params.forEach(item => {
          result += `${item.marker}${item.seriesName}: ${item.value}%<br/>`
        })
        return result
      }
    },
    legend: { top: 'top' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: ['正常→关注', '关注→次级', '次级→可疑', '可疑→损失']
    },
    yAxis: {
      type: 'value',
      name: '迁徙率(%)',
      axisLabel: {
        formatter: '{value}%'
      }
    },
    series: [
      {
        name: '迁徙率',
        type: 'bar',
        data: [
          { value: data.normalToSpecial, itemStyle: { color: '#67c23a' } },
          { value: data.specialToSubclass, itemStyle: { color: '#e6a23c' } },
          { value: data.subclassToDoubtful, itemStyle: { color: '#f56c6c' } },
          { value: data.doubtfulToLoss, itemStyle: { color: '#909399' } }
        ],
        label: {
          show: true,
          position: 'top',
          formatter: '{c}%'
        }
      }
    ]
  })
}

// 监听迁徙率期间变化，重新渲染图表
watch(migrationPeriod, () => {
  if (migrationRateChart) {
    const data = migrationRateData.value[migrationPeriod.value]
    migrationRateChart.setOption({
      series: [{
        data: [
          { value: data.normalToSpecial, itemStyle: { color: '#67c23a' } },
          { value: data.specialToSubclass, itemStyle: { color: '#e6a23c' } },
          { value: data.subclassToDoubtful, itemStyle: { color: '#f56c6c' } },
          { value: data.doubtfulToLoss, itemStyle: { color: '#909399' } }
        ]
      }]
    })
  }
})

const refreshData = () => {
  ElMessage.success('数据刷新成功')
}

const exportData = () => {
  ElMessage.success('数据导出成功')
}

const handleResize = () => {
  ratingDistChart?.resize()
  industryRiskChart?.resize()
  regionRiskChart?.resize()
  nplTrendChart?.resize()
  topConcentrationChart?.resize()
  migrationRateChart?.resize()
}

onMounted(() => {
  nextTick(() => {
    initRatingDistChart()
    initIndustryRiskChart()
    initRegionRiskChart()
    initNplTrendChart()
    initTopConcentrationChart()
    initMigrationRateChart()
  })
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  ratingDistChart?.dispose()
  industryRiskChart?.dispose()
  regionRiskChart?.dispose()
  nplTrendChart?.dispose()
  topConcentrationChart?.dispose()
  migrationRateChart?.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped lang="scss">
.credit-risk {
  .header-card {
    margin-bottom: 20px;

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .title-section {
        h2 {
          margin: 0 0 8px 0;
          font-size: 20px;
          font-weight: 600;
          color: #333;
        }

        .subtitle {
          margin: 0;
          font-size: 13px;
          color: #999;
        }
      }

      .action-section {
        display: flex;
        gap: 12px;
      }
    }
  }

  .filter-card {
    margin-bottom: 20px;
  }

  .metrics-row, .chart-row {
    margin-bottom: 20px;
  }

  .metric-card {
    margin-bottom: 20px;
    text-align: center;

    .metric-value {
      font-size: 28px;
      font-weight: 600;
      color: #409eff;
      margin-bottom: 8px;
    }

    .metric-name {
      font-size: 14px;
      color: #666;
      margin-bottom: 8px;
    }

    .metric-trend {
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 4px;
      font-size: 12px;

      &.trend-up { color: #67c23a; }
      &.trend-down { color: #f56c6c; }
    }
  }

  .chart-container {
    width: 100%;
    height: 350px;
  }

  .table-card {
    margin-bottom: 20px;
  }

  // 新增样式
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .alert-card {
    margin-bottom: 20px;
    border: 2px solid #f56c6c;
  }

  .exceed-value {
    color: #f56c6c;
    font-weight: 600;
  }

  // 新增：风险集中度监测卡片样式
  .metric-card {
    .metric-content {
      padding: 16px;

      .metric-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 12px;

        .metric-name {
          font-size: 14px;
          font-weight: 600;
          color: #333;
        }
      }

      .metric-value-row {
        display: flex;
        justify-content: space-between;
        align-items: flex-end;
        margin-bottom: 8px;

        .metric-value {
          font-size: 24px;
          font-weight: 600;
          color: #409eff;
        }

        .metric-threshold {
          font-size: 12px;
          color: #909399;
        }
      }

      .metric-footer {
        display: flex;
        align-items: center;
        gap: 4px;
        margin-top: 8px;

        .exceed-amount {
          font-size: 13px;
          color: #f56c6c;
          font-weight: 500;
        }
      }
    }

    &.metric-safe .metric-value {
      color: #67c23a;
    }

    &.metric-warning .metric-value {
      color: #e6a23c;
    }

    &.metric-danger .metric-value {
      color: #f56c6c;
    }
  }
}

@media (max-width: 768px) {
  .credit-risk .chart-container {
    height: 250px;
  }
}
</style>
