<template>
  <div class="financial-issues">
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
      <!-- 财务问题趋势 -->
      <el-col :xs="24" :lg="16">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>财务问题检出趋势</span>
              <el-radio-group v-model="timeRange" size="small">
                <el-radio-button label="quarter">季度</el-radio-button>
                <el-radio-button label="halfyear">半年</el-radio-button>
                <el-radio-button label="year">全年</el-radio-button>
              </el-radio-group>
            </div>
          </template>

          <div ref="trendChartRef" style="height: 300px"></div>
        </el-card>
      </el-col>

      <!-- 问题分类 -->
      <el-col :xs="24" :lg="8">
        <el-card shadow="hover">
          <template #header>
            <span>财务问题分类</span>
          </template>

          <div ref="categoryChartRef" style="height: 300px"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <!-- 财务异常记录 -->
      <el-col :xs="24">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>财务异常记录</span>
              <div>
                <el-select
                  v-model="filterType"
                  placeholder="问题类型"
                  size="small"
                  style="width: 150px; margin-right: 10px"
                  clearable
                >
                  <el-option label="收入确认问题" value="收入确认问题" />
                  <el-option label="费用核算问题" value="费用核算问题" />
                  <el-option label="资产减值问题" value="资产减值问题" />
                  <el-option label="关联交易问题" value="关联交易问题" />
                  <el-option label="税务问题" value="税务问题" />
                </el-select>
                <el-button type="primary" size="small" @click="handleExport">
                  <el-icon><Download /></el-icon>
                  导出
                </el-button>
              </div>
            </div>
          </template>

          <el-table :data="filteredIssues" stripe>
            <el-table-column prop="issueId" label="问题编号" width="150" />
            <el-table-column prop="company" label="企业名称" width="180" />
            <el-table-column prop="type" label="问题类型" width="150">
              <template #default="{ row }">
                <el-tag :type="getTypeColor(row.type)">{{ row.type }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="description" label="问题描述" show-overflow-tooltip />
            <el-table-column prop="impact" label="影响金额" width="120">
              <template #default="{ row }">
                <span style="color: #f56c6c; font-weight: bold">{{ row.impact }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="severity" label="严重程度" width="100">
              <template #default="{ row }">
                <el-tag :type="getSeverityColor(row.severity)">{{ row.severity }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="discoverDate" label="发现日期" width="120" />
            <el-table-column prop="status" label="处理状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getStatusColor(row.status)">{{ row.status }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" fixed="right" width="200">
              <template #default="{ row }">
                <el-button link type="primary" size="small" @click="handleViewDetail(row)">
                  详情
                </el-button>
                <el-button
                  v-if="row.status === '待处理'"
                  link
                  type="warning"
                  size="small"
                  @click="handleRectify(row)"
                >
                  整改
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <div class="pagination">
            <el-pagination
              v-model:current-page="currentPage"
              v-model:page-size="pageSize"
              :total="total"
              :page-sizes="[10, 20, 50, 100]"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
            />
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="财务问题详情" width="900px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="问题编号">{{ currentIssue.issueId }}</el-descriptions-item>
        <el-descriptions-item label="企业名称">{{ currentIssue.company }}</el-descriptions-item>
        <el-descriptions-item label="问题类型">
          <el-tag>{{ currentIssue.type }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="严重程度">
          <el-tag :type="getSeverityColor(currentIssue.severity)">
            {{ currentIssue.severity }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="影响金额">{{ currentIssue.impact }}</el-descriptions-item>
        <el-descriptions-item label="发现日期">{{ currentIssue.discoverDate }}</el-descriptions-item>
        <el-descriptions-item label="处理状态" :span="2">
          <el-tag :type="getStatusColor(currentIssue.status)">{{ currentIssue.status }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="问题描述" :span="2">
          {{ currentIssue.description }}
        </el-descriptions-item>
        <el-descriptions-item label="风险分析" :span="2">
          {{ currentIssue.riskAnalysis }}
        </el-descriptions-item>
        <el-descriptions-item label="整改建议" :span="2">
          {{ currentIssue.suggestion || '暂无' }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { Warning, TrendCharts, Document, DataAnalysis } from '@element-plus/icons-vue'

const timeRange = ref('year')
const filterType = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(89)

const statistics = ref([
  { label: '财务问题总数', value: '89', icon: 'Warning', color: '#f56c6c' },
  { label: '本月新增', value: '12', icon: 'TrendCharts', color: '#e6a23c' },
  { label: '待整改', value: '34', icon: 'Document', color: '#409eff' },
  { label: '已完成', value: '43', icon: 'DataAnalysis', color: '#67c23a' }
])

const issues = ref([
  {
    id: 1,
    issueId: 'FIN20240115001',
    company: 'XX制造集团',
    type: '收入确认问题',
    description: '提前确认收入，不符合权责发生制原则',
    impact: '2,500万元',
    severity: '严重',
    discoverDate: '2024-01-15',
    status: '待处理',
    riskAnalysis: '该问题可能导致财务报表虚增利润，影响投资者决策，存在重大财务风险。',
    suggestion: '建议调整会计处理，严格按照权责发生制确认收入'
  },
  {
    id: 2,
    issueId: 'FIN20240115002',
    company: 'YY贸易公司',
    type: '费用核算问题',
    description: '费用跨期核算，影响当期损益',
    impact: '800万元',
    severity: '中等',
    discoverDate: '2024-01-14',
    status: '整改中',
    riskAnalysis: '费用核算不准确会影响利润真实性，需及时纠正。',
    suggestion: '建议完善费用核算制度，确保费用归集准确'
  },
  {
    id: 3,
    issueId: 'FIN20240115003',
    company: 'ZZ投资控股',
    type: '关联交易问题',
    description: '关联交易定价不公允，存在利益输送嫌疑',
    impact: '1,200万元',
    severity: '严重',
    discoverDate: '2024-01-13',
    status: '待处理',
    riskAnalysis: '关联交易定价不公允可能涉及利益输送，存在合规风险。',
    suggestion: '建议聘请第三方评估机构对交易价格进行评估'
  },
  {
    id: 4,
    issueId: 'FIN20240115004',
    company: 'AA科技公司',
    type: '资产减值问题',
    description: '未及时计提资产减值准备',
    impact: '560万元',
    severity: '中等',
    discoverDate: '2024-01-12',
    status: '已完成',
    riskAnalysis: '资产减值计提不及时会导致资产价值虚高。',
    suggestion: '建议建立资产减值评估机制，定期进行减值测试'
  },
  {
    id: 5,
    issueId: 'FIN20240115005',
    company: 'BB供应链公司',
    type: '税务问题',
    description: '增值税发票开具与实际业务不符',
    impact: '350万元',
    severity: '严重',
    discoverDate: '2024-01-11',
    status: '待处理',
    riskAnalysis: '发票问题可能涉及税务违法，存在重大法律风险。',
    suggestion: '建议立即停止违规开票行为，完善发票管理制度'
  }
])

const detailVisible = ref(false)
const currentIssue = ref({})
const trendChartRef = ref(null)
const categoryChartRef = ref(null)

const filteredIssues = computed(() => {
  if (!filterType.value) {
    return issues.value
  }
  return issues.value.filter((item) => item.type === filterType.value)
})

const getTypeColor = (type) => {
  const colorMap = {
    '收入确认问题': 'danger',
    '费用核算问题': 'warning',
    '资产减值问题': 'primary',
    '关联交易问题': 'danger',
    '税务问题': 'danger'
  }
  return colorMap[type] || 'info'
}

const getSeverityColor = (severity) => {
  const colorMap = {
    '严重': 'danger',
    '中等': 'warning',
    '轻微': 'info'
  }
  return colorMap[severity] || 'info'
}

const getStatusColor = (status) => {
  const colorMap = {
    '待处理': 'danger',
    '整改中': 'warning',
    '已完成': 'success'
  }
  return colorMap[status] || 'info'
}

const handleExport = () => {
  ElMessage.success('正在导出数据...')
}

const handleViewDetail = (row) => {
  currentIssue.value = row
  detailVisible.value = true
}

const handleRectify = (row) => {
  ElMessage.success(`已发起整改流程: ${row.issueId}`)
}

const handleSizeChange = (size) => {
  pageSize.value = size
}

const handleCurrentChange = (page) => {
  currentPage.value = page
}

const initTrendChart = () => {
  if (!trendChartRef.value) return

  const chart = echarts.init(trendChartRef.value)
  const option = {
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['财务问题数', '已整改数']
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
      data: ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月']
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '财务问题数',
        type: 'line',
        data: [8, 10, 12, 9, 11, 13, 10, 9, 12, 10, 11, 12],
        smooth: true,
        itemStyle: { color: '#f56c6c' }
      },
      {
        name: '已整改数',
        type: 'line',
        data: [5, 7, 8, 7, 9, 10, 8, 7, 9, 8, 9, 10],
        smooth: true,
        itemStyle: { color: '#67c23a' }
      }
    ]
  }
  chart.setOption(option)

  window.addEventListener('resize', () => {
    chart.resize()
  })
}

const initCategoryChart = () => {
  if (!categoryChartRef.value) return

  const chart = echarts.init(categoryChartRef.value)
  const option = {
    tooltip: {
      trigger: 'item'
    },
    series: [
      {
        name: '问题分类',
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
          formatter: '{b}: {c} ({d}%)'
        },
        data: [
          { value: 28, name: '收入确认问题', itemStyle: { color: '#f56c6c' } },
          { value: 22, name: '费用核算问题', itemStyle: { color: '#e6a23c' } },
          { value: 18, name: '资产减值问题', itemStyle: { color: '#409eff' } },
          { value: 15, name: '关联交易问题', itemStyle: { color: '#f56c6c' } },
          { value: 6, name: '税务问题', itemStyle: { color: '#909399' } }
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
  initCategoryChart()
})

watch(timeRange, () => {
  initTrendChart()
})
</script>

<style scoped lang="scss">
.financial-issues {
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

  .pagination {
    margin-top: 20px;
    display: flex;
    justify-content: flex-end;
  }
}
</style>
