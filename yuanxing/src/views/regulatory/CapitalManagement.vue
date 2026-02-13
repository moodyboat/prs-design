<template>
  <div class="capital-management">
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
      <!-- 资金监控图表 -->
      <el-col :xs="24" :lg="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>资金流入流出趋势</span>
              <el-radio-group v-model="timeRange" size="small">
                <el-radio-button label="week">周</el-radio-button>
                <el-radio-button label="month">月</el-radio-button>
                <el-radio-button label="quarter">季</el-radio-button>
              </el-radio-group>
            </div>
          </template>

          <div ref="trendChartRef" style="height: 300px"></div>
        </el-card>
      </el-col>

      <!-- 资金分布 -->
      <el-col :xs="24" :lg="12">
        <el-card shadow="hover">
          <template #header>
            <span>资金用途分布</span>
          </template>

          <div ref="distributionChartRef" style="height: 300px"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <!-- 资金异常记录 -->
      <el-col :xs="24" :lg="16">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>资金异常记录</span>
              <el-button type="primary" size="small" @click="handleExport">
                <el-icon><Download /></el-icon>
                导出
              </el-button>
            </div>
          </template>

          <el-table :data="abnormalRecords" stripe>
            <el-table-column prop="recordId" label="记录编号" width="150" />
            <el-table-column prop="company" label="企业名称" width="180" />
            <el-table-column prop="type" label="异常类型" width="120">
              <template #default="{ row }">
                <el-tag :type="getTypeColor(row.type)">{{ row.type }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="amount" label="涉及金额" width="120">
              <template #default="{ row }">
                <span style="color: #f56c6c; font-weight: bold">{{ row.amount }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="description" label="异常描述" show-overflow-tooltip />
            <el-table-column prop="date" label="发生日期" width="120" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === 'pending' ? 'danger' : 'success'">
                  {{ row.status === 'pending' ? '待处理' : '已处理' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" fixed="right" width="150">
              <template #default="{ row }">
                <el-button link type="primary" size="small" @click="handleViewDetail(row)">
                  详情
                </el-button>
                <el-button
                  v-if="row.status === 'pending'"
                  link
                  type="primary"
                  size="small"
                  @click="handleProcess(row)"
                >
                  处理
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>

      <!-- 重点监控账户 -->
      <el-col :xs="24" :lg="8">
        <el-card shadow="hover">
          <template #header>
            <span>重点监控账户</span>
          </template>

          <el-table :data="monitoredAccounts" stripe>
            <el-table-column prop="account" label="账户" show-overflow-tooltip />
            <el-table-column prop="balance" label="余额" width="120">
              <template #default="{ row }">
                <span>{{ row.balance }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="riskLevel" label="风险等级" width="100">
              <template #default="{ row }">
                <el-tag :type="getRiskLevelColor(row.riskLevel)">{{ row.riskLevel }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="异常记录详情" width="800px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="记录编号">{{ currentRecord.recordId }}</el-descriptions-item>
        <el-descriptions-item label="企业名称">{{ currentRecord.company }}</el-descriptions-item>
        <el-descriptions-item label="异常类型">
          <el-tag>{{ currentRecord.type }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="涉及金额">{{ currentRecord.amount }}</el-descriptions-item>
        <el-descriptions-item label="发生日期">{{ currentRecord.date }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="currentRecord.status === 'pending' ? 'danger' : 'success'">
            {{ currentRecord.status === 'pending' ? '待处理' : '已处理' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="异常描述" :span="2">
          {{ currentRecord.description }}
        </el-descriptions-item>
        <el-descriptions-item label="处理意见" :span="2">
          {{ currentRecord.remark || '无' }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { Money, TrendCharts, Warning, Document } from '@element-plus/icons-vue'

const timeRange = ref('month')

const statistics = ref([
  { label: '资金总额', value: '25.6亿', icon: 'Money', color: '#409eff' },
  { label: '本月流入', value: '8.2亿', icon: 'TrendCharts', color: '#67c23a' },
  { label: '本月流出', value: '7.5亿', icon: 'Document', color: '#e6a23c' },
  { label: '异常记录', value: '34', icon: 'Warning', color: '#f56c6c' }
])

const abnormalRecords = ref([
  {
    id: 1,
    recordId: 'CAP20240115001',
    company: 'XX投资有限公司',
    type: '大额转账',
    amount: '5000万元',
    description: '单笔转账金额超过预警阈值，资金用途不明确',
    date: '2024-01-15',
    status: 'pending',
    remark: ''
  },
  {
    id: 2,
    recordId: 'CAP20240115002',
    company: 'YY供应链公司',
    type: '频繁转账',
    amount: '2800万元',
    description: '短时间内频繁转账，疑似资金分拆',
    date: '2024-01-14',
    status: 'pending',
    remark: ''
  },
  {
    id: 3,
    recordId: 'CAP20240115003',
    company: 'ZZ实业集团',
    type: '异常流向',
    amount: '3200万元',
    description: '资金流向与企业经营业务不符',
    date: '2024-01-13',
    status: 'resolved',
    remark: '已核实，属于正常业务往来'
  }
])

const monitoredAccounts = ref([
  { account: 'XX投资有限公司-基本户', balance: '5,230万', riskLevel: '高' },
  { account: 'YY供应链公司-一般户', balance: '2,890万', riskLevel: '中' },
  { account: 'ZZ实业集团-基本户', balance: '8,560万', riskLevel: '高' },
  { account: 'AA控股公司-专用户', balance: '1,250万', riskLevel: '低' }
])

const detailVisible = ref(false)
const currentRecord = ref({})
const trendChartRef = ref(null)
const distributionChartRef = ref(null)

const getTypeColor = (type) => {
  const colorMap = {
    '大额转账': 'danger',
    '频繁转账': 'warning',
    '异常流向': 'primary',
    '资金回流': 'danger'
  }
  return colorMap[type] || 'info'
}

const getRiskLevelColor = (level) => {
  const colorMap = {
    '高': 'danger',
    '中': 'warning',
    '低': 'success'
  }
  return colorMap[level] || 'info'
}

const handleExport = () => {
  ElMessage.success('正在导出数据...')
}

const handleViewDetail = (row) => {
  currentRecord.value = row
  detailVisible.value = true
}

const handleProcess = (row) => {
  ElMessage.info(`处理异常记录: ${row.recordId}`)
}

const initTrendChart = () => {
  if (!trendChartRef.value) return

  const chart = echarts.init(trendChartRef.value)
  const option = {
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['资金流入', '资金流出']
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
      data: ['1月', '2月', '3月', '4月', '5月', '6月']
    },
    yAxis: {
      type: 'value',
      name: '金额(亿元)'
    },
    series: [
      {
        name: '资金流入',
        type: 'line',
        data: [6.5, 7.2, 8.1, 7.8, 8.5, 8.2],
        smooth: true,
        itemStyle: { color: '#67c23a' }
      },
      {
        name: '资金流出',
        type: 'line',
        data: [5.8, 6.5, 7.2, 7.0, 7.8, 7.5],
        smooth: true,
        itemStyle: { color: '#e6a23c' }
      }
    ]
  }
  chart.setOption(option)

  window.addEventListener('resize', () => {
    chart.resize()
  })
}

const initDistributionChart = () => {
  if (!distributionChartRef.value) return

  const chart = echarts.init(distributionChartRef.value)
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
        name: '资金用途',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false,
          position: 'center'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 20,
            fontWeight: 'bold'
          }
        },
        labelLine: {
          show: false
        },
        data: [
          { value: 8.5, name: '生产经营' },
          { value: 6.2, name: '投资活动' },
          { value: 5.8, name: '融资活动' },
          { value: 3.2, name: '资金归集' },
          { value: 1.9, name: '其他' }
        ]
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
  initDistributionChart()
})

watch(timeRange, () => {
  initTrendChart()
})
</script>

<style scoped lang="scss">
.capital-management {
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
