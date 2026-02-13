<template>
  <div class="false-trade">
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
      <!-- 可疑交易列表 -->
      <el-col :xs="24" :lg="16">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>疑似虚假贸易交易</span>
              <el-button type="primary" size="small" @click="handleRefresh">
                <el-icon><Refresh /></el-icon>
                刷新
              </el-button>
            </div>
          </template>

          <el-table :data="suspiciousTrades" stripe>
            <el-table-column prop="tradeId" label="交易编号" width="150" />
            <el-table-column prop="company" label="交易主体" width="180" />
            <el-table-column prop="amount" label="交易金额" width="120">
              <template #default="{ row }">
                <span style="color: #f56c6c; font-weight: bold">{{ row.amount }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="riskScore" label="风险评分" width="120">
              <template #default="{ row }">
                <el-progress
                  :percentage="row.riskScore"
                  :color="getRiskColor(row.riskScore)"
                  :stroke-width="10"
                />
              </template>
            </el-table-column>
            <el-table-column prop="indicators" label="异常指标" width="200" show-overflow-tooltip />
            <el-table-column prop="date" label="交易日期" width="120" />
            <el-table-column label="操作" fixed="right" width="150">
              <template #default="{ row }">
                <el-button link type="primary" size="small" @click="handleViewDetail(row)">
                  详情
                </el-button>
                <el-button link type="danger" size="small" @click="handleReport(row)">
                  上报
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>

      <!-- 风险分析 -->
      <el-col :xs="24" :lg="8">
        <el-card shadow="hover">
          <template #header>
            <span>虚假贸易特征分析</span>
          </template>

          <div ref="chartRef" style="height: 300px"></div>
        </el-card>

        <el-card shadow="hover" style="margin-top: 20px">
          <template #header>
            <span>高风险企业排行</span>
          </template>

          <el-table :data="highRiskCompanies" stripe>
            <el-table-column prop="rank" label="排名" width="60" />
            <el-table-column prop="name" label="企业名称" show-overflow-tooltip />
            <el-table-column prop="riskCount" label="风险次数" width="100">
              <template #default="{ row }">
                <el-tag type="danger">{{ row.riskCount }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="交易详情" width="900px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="交易编号">{{ currentTrade.tradeId }}</el-descriptions-item>
        <el-descriptions-item label="交易主体">{{ currentTrade.company }}</el-descriptions-item>
        <el-descriptions-item label="交易金额">{{ currentTrade.amount }}</el-descriptions-item>
        <el-descriptions-item label="交易日期">{{ currentTrade.date }}</el-descriptions-item>
        <el-descriptions-item label="风险评分">
          <el-tag :type="currentTrade.riskScore >= 80 ? 'danger' : 'warning'">
            {{ currentTrade.riskScore }}分
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="交易类型">{{ currentTrade.type }}</el-descriptions-item>
        <el-descriptions-item label="异常指标" :span="2">
          {{ currentTrade.indicators }}
        </el-descriptions-item>
        <el-descriptions-item label="详细分析" :span="2">
          {{ currentTrade.analysis }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { Warning, TrendCharts, DataAnalysis, Document } from '@element-plus/icons-vue'

const statistics = ref([
  { label: '疑似虚假贸易', value: '156', icon: 'Warning', color: '#f56c6c' },
  { label: '本月新增', value: '23', icon: 'TrendCharts', color: '#409eff' },
  { label: '已核实', value: '89', icon: 'DataAnalysis', color: '#67c23a' },
  { label: '待核实', value: '44', icon: 'Document', color: '#e6a23c' }
])

const suspiciousTrades = ref([
  {
    id: 1,
    tradeId: 'TRD20240115001',
    company: 'XX贸易有限公司',
    amount: '2,500万元',
    riskScore: 92,
    indicators: '交易金额异常、关联方交易、资金回流',
    date: '2024-01-15',
    type: '货物贸易',
    analysis: '该交易存在多个异常特征：交易金额远超正常范围、交易双方存在关联关系、资金流向存在回流迹象，疑似虚构交易背景。'
  },
  {
    id: 2,
    tradeId: 'TRD20240115002',
    company: 'YY供应链公司',
    amount: '1,800万元',
    riskScore: 85,
    indicators: '交易时间异常、发票金额不符',
    date: '2024-01-14',
    type: '服务贸易',
    analysis: '交易时间集中在月末，发票金额与合同金额存在差异，存在虚假交易风险。'
  },
  {
    id: 3,
    tradeId: 'TRD20240115003',
    company: 'ZZ实业集团',
    amount: '3,200万元',
    riskScore: 78,
    indicators: '资金流向异常、单据缺失',
    date: '2024-01-13',
    type: '货物贸易',
    analysis: '资金流向与贸易背景不符，部分关键单据缺失，需进一步核实。'
  }
])

const highRiskCompanies = ref([
  { rank: 1, name: 'XX贸易有限公司', riskCount: 12 },
  { rank: 2, name: 'YY供应链公司', riskCount: 9 },
  { rank: 3, name: 'ZZ实业集团', riskCount: 7 },
  { rank: 4, name: 'AA控股公司', riskCount: 5 },
  { rank: 5, name: 'BB进出口公司', riskCount: 4 }
])

const detailVisible = ref(false)
const currentTrade = ref({})
const chartRef = ref(null)

const getRiskColor = (score) => {
  if (score >= 90) return '#f56c6c'
  if (score >= 75) return '#e6a23c'
  return '#409eff'
}

const handleRefresh = () => {
  ElMessage.success('刷新成功')
}

const handleViewDetail = (row) => {
  currentTrade.value = row
  detailVisible.value = true
}

const handleReport = (row) => {
  ElMessage.success(`已上报交易: ${row.tradeId}`)
}

const initChart = () => {
  if (!chartRef.value) return

  const chart = echarts.init(chartRef.value)
  const option = {
    tooltip: {
      trigger: 'item'
    },
    legend: {
      orient: 'vertical',
      left: 'left'
    },
    series: [
      {
        name: '虚假贸易特征',
        type: 'pie',
        radius: '50%',
        data: [
          { value: 45, name: '资金回流' },
          { value: 32, name: '关联交易' },
          { value: 28, name: '金额异常' },
          { value: 25, name: '单据不符' },
          { value: 18, name: '时间异常' },
          { value: 8, name: '其他' }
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

onMounted(() => {
  initChart()
})
</script>

<style scoped lang="scss">
.false-trade {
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
