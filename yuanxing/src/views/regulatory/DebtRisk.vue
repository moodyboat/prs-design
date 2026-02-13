<template>
  <div class="debt-risk">
    <el-row :gutter="20">
      <!-- 统计卡片 -->
      <el-col :xs="24" :sm="12" :md="6" v-for="stat in statistics" :key="stat.label">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" :style="{ background: stat.color }">
              <el-icon :size="30" color="#fff">
                <component :is="stat.icon" />
              </el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stat.value }}</div>
              <div class="stat-label">{{ stat.label }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <!-- 债务风险趋势 -->
      <el-col :xs="24" :lg="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>债务风险趋势</span>
              <el-radio-group v-model="timeRange" size="small">
                <el-radio-button label="halfyear">半年</el-radio-button>
                <el-radio-button label="year">一年</el-radio-button>
                <el-radio-button label="threeyear">三年</el-radio-button>
              </el-radio-group>
            </div>
          </template>

          <div ref="trendChartRef" style="height: 300px"></div>
        </el-card>
      </el-col>

      <!-- 债务结构 -->
      <el-col :xs="24" :lg="12">
        <el-card shadow="hover">
          <template #header>
            <span>债务结构分析</span>
          </template>

          <div ref="structureChartRef" style="height: 300px"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <!-- 高风险企业列表 -->
      <el-col :xs="24" :lg="16">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>高风险企业债务预警</span>
              <el-button type="primary" size="small" @click="handleAnalyze">
                <el-icon><DataAnalysis /></el-icon>
                批量分析
              </el-button>
            </div>
          </template>

          <el-table :data="highRiskCompanies" stripe>
            <el-table-column prop="company" label="企业名称" width="200" />
            <el-table-column prop="totalDebt" label="债务总额" width="120">
              <template #default="{ row }">
                <span style="color: #f56c6c; font-weight: bold">{{ row.totalDebt }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="debtRatio" label="资产负债率" width="120">
              <template #default="{ row }">
                <el-progress
                  :percentage="row.debtRatio"
                  :color="getRatioColor(row.debtRatio)"
                  :stroke-width="10"
                />
              </template>
            </el-table-column>
            <el-table-column prop="riskLevel" label="风险等级" width="100">
              <template #default="{ row }">
                <el-tag :type="getRiskLevelColor(row.riskLevel)">{{ row.riskLevel }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="overdue" label="逾期金额" width="120">
              <template #default="{ row }">
                <span>{{ row.overdue }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="dueDate" label="近期到期" width="120" />
            <el-table-column label="操作" fixed="right" width="200">
              <template #default="{ row }">
                <el-button link type="primary" size="small" @click="handleViewDetail(row)">
                  详情
                </el-button>
                <el-button link type="warning" size="small" @click="handleWarn(row)">
                  预警
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>

      <!-- 风险分布 -->
      <el-col :xs="24" :lg="8">
        <el-card shadow="hover">
          <template #header>
            <span>风险等级分布</span>
          </template>

          <div ref="riskDistChartRef" style="height: 250px"></div>
        </el-card>

        <el-card shadow="hover" style="margin-top: 20px">
          <template #header>
            <span>债务风险指标</span>
          </template>

          <el-descriptions :column="1" border>
            <el-descriptions-item label="平均资产负债率">
              <el-progress :percentage="68" :stroke-width="10" />
            </el-descriptions-item>
            <el-descriptions-item label="逾期率">
              <el-progress :percentage="12" :stroke-width="10" color="#f56c6c" />
            </el-descriptions-item>
            <el-descriptions-item label="不良债务率">
              <el-progress :percentage="8" :stroke-width="10" color="#e6a23c" />
            </el-descriptions-item>
            <el-descriptions-item label="短期偿债能力">
              <el-tag type="success">良好</el-tag>
            </el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
    </el-row>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="企业债务详情" width="900px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="企业名称">{{ currentCompany.company }}</el-descriptions-item>
        <el-descriptions-item label="风险等级">
          <el-tag :type="getRiskLevelColor(currentCompany.riskLevel)">
            {{ currentCompany.riskLevel }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="债务总额">{{ currentCompany.totalDebt }}</el-descriptions-item>
        <el-descriptions-item label="资产负债率">
          {{ currentCompany.debtRatio }}%
        </el-descriptions-item>
        <el-descriptions-item label="逾期金额">{{ currentCompany.overdue }}</el-descriptions-item>
        <el-descriptions-item label="近期到期">{{ currentCompany.dueDate }}</el-descriptions-item>
        <el-descriptions-item label="短期借款">{{ currentCompany.shortTerm }}</el-descriptions-item>
        <el-descriptions-item label="长期借款">{{ currentCompany.longTerm }}</el-descriptions-item>
        <el-descriptions-item label="应付债券">{{ currentCompany.bonds }}</el-descriptions-item>
        <el-descriptions-item label="利息保障倍数">{{ currentCompany.icr }}</el-descriptions-item>
      </el-descriptions>

      <el-divider>债务明细</el-divider>

      <el-table :data="currentCompany.debtDetails || []" stripe>
        <el-table-column prop="type" label="债务类型" />
        <el-table-column prop="amount" label="金额" />
        <el-table-column prop="dueDate" label="到期日" />
        <el-table-column prop="lender" label="债权人" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { Warning, Money, TrendCharts, DataAnalysis } from '@element-plus/icons-vue'

const timeRange = ref('year')

const statistics = ref([
  { label: '债务总额', value: '156.8亿', icon: 'Money', color: '#409eff' },
  { label: '高风险企业', value: '23家', icon: 'Warning', color: '#f56c6c' },
  { label: '逾期金额', value: '12.5亿', icon: 'TrendCharts', color: '#e6a23c' },
  { label: '近期到期', value: '28.6亿', icon: 'DataAnalysis', color: '#67c23a' }
])

const highRiskCompanies = ref([
  {
    id: 1,
    company: 'XX重工集团',
    totalDebt: '15.6亿',
    debtRatio: 85,
    riskLevel: '高',
    overdue: '2.3亿',
    dueDate: '2024-03-15',
    shortTerm: '8.5亿',
    longTerm: '5.2亿',
    bonds: '1.9亿',
    icr: '1.2倍',
    debtDetails: [
      { type: '银行借款', amount: '8.5亿', dueDate: '2024-06-30', lender: '工商银行' },
      { type: '公司债券', amount: '5.2亿', dueDate: '2024-12-31', lender: '市场发行' },
      { type: '融资租赁', amount: '1.9亿', dueDate: '2024-09-30', lender: '租赁公司' }
    ]
  },
  {
    id: 2,
    company: 'YY房地产公司',
    totalDebt: '12.8亿',
    debtRatio: 92,
    riskLevel: '高',
    overdue: '3.5亿',
    dueDate: '2024-02-28',
    shortTerm: '7.2亿',
    longTerm: '4.8亿',
    bonds: '0.8亿',
    icr: '0.8倍',
    debtDetails: []
  },
  {
    id: 3,
    company: 'ZZ进出口贸易',
    totalDebt: '8.9亿',
    debtRatio: 78,
    riskLevel: '中',
    overdue: '0.8亿',
    dueDate: '2024-04-15',
    shortTerm: '5.6亿',
    longTerm: '2.5亿',
    bonds: '0.8亿',
    icr: '1.5倍',
    debtDetails: []
  }
])

const detailVisible = ref(false)
const currentCompany = ref({})
const trendChartRef = ref(null)
const structureChartRef = ref(null)
const riskDistChartRef = ref(null)

const getRatioColor = (ratio) => {
  if (ratio >= 80) return '#f56c6c'
  if (ratio >= 60) return '#e6a23c'
  return '#67c23a'
}

const getRiskLevelColor = (level) => {
  const colorMap = {
    '高': 'danger',
    '中': 'warning',
    '低': 'success'
  }
  return colorMap[level] || 'info'
}

const handleAnalyze = () => {
  ElMessage.success('正在批量分析债务风险...')
}

const handleViewDetail = (row) => {
  currentCompany.value = row
  detailVisible.value = true
}

const handleWarn = (row) => {
  ElMessage.success(`已发送预警通知: ${row.company}`)
}

const initTrendChart = () => {
  if (!trendChartRef.value) return

  const chart = echarts.init(trendChartRef.value)
  const option = {
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['债务总额', '资产负债率']
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: ['Q1', 'Q2', 'Q3', 'Q4']
    },
    yAxis: [
      {
        type: 'value',
        name: '债务总额(亿元)'
      },
      {
        type: 'value',
        name: '资产负债率(%)'
      }
    ],
    series: [
      {
        name: '债务总额',
        type: 'line',
        data: [142, 148, 152, 156.8],
        smooth: true,
        itemStyle: { color: '#409eff' }
      },
      {
        name: '资产负债率',
        type: 'line',
        yAxisIndex: 1,
        data: [65, 68, 70, 72],
        smooth: true,
        itemStyle: { color: '#f56c6c' }
      }
    ]
  }
  chart.setOption(option)

  window.addEventListener('resize', () => {
    chart.resize()
  })
}

const initStructureChart = () => {
  if (!structureChartRef.value) return

  const chart = echarts.init(structureChartRef.value)
  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{a} <br/>{b}: {c}亿 ({d}%)'
    },
    legend: {
      orient: 'vertical',
      left: 'left'
    },
    series: [
      {
        name: '债务结构',
        type: 'pie',
        radius: '60%',
        data: [
          { value: 85.6, name: '银行借款' },
          { value: 38.2, name: '应付债券' },
          { value: 22.5, name: '融资租赁' },
          { value: 7.8, name: '信托贷款' },
          { value: 2.7, name: '其他' }
        ],
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        }
      }
    ]
  }
  chart.setOption(option)

  window.addEventListener('resize', () => {
    chart.resize()
  })
}

const initRiskDistChart = () => {
  if (!riskDistChartRef.value) return

  const chart = echarts.init(riskDistChartRef.value)
  const option = {
    tooltip: {
      trigger: 'item'
    },
    series: [
      {
        name: '风险等级',
        type: 'pie',
        radius: ['40%', '70%'],
        data: [
          { value: 23, name: '高风险', itemStyle: { color: '#f56c6c' } },
          { value: 45, name: '中风险', itemStyle: { color: '#e6a23c' } },
          { value: 89, name: '低风险', itemStyle: { color: '#67c23a' } }
        ],
        label: {
          show: true,
          formatter: '{b}: {c}家'
        }
      }
    ]
  }
  chart.setOption(option)

  window.addEventListener('resize', () => {
    chart.resize()
  })
}

onMounted(() => {
  initTrendChart()
  initStructureChart()
  initRiskDistChart()
})

watch(timeRange, () => {
  initTrendChart()
})
</script>

<style scoped lang="scss">
.debt-risk {
  .stat-card {
    margin-bottom: 20px;

    .stat-content {
      display: flex;
      align-items: center;

      .stat-icon {
        width: 60px;
        height: 60px;
        border-radius: 8px;
        display: flex;
        align-items: center;
        justify-content: center;
        margin-right: 16px;
      }

      .stat-info {
        flex: 1;

        .stat-value {
          font-size: 24px;
          font-weight: bold;
          color: #333;
          margin-bottom: 4px;
        }

        .stat-label {
          font-size: 14px;
          color: #909399;
        }
      }
    }
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
