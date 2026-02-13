<template>
  <div class="strategic-risk">
    <el-card shadow="hover" class="header-card">
      <div class="card-header">
        <div class="title-section">
          <h2>战略风险分析</h2>
          <p class="subtitle">监测战略目标达成和业务结构合理性</p>
        </div>
        <div class="action-section">
          <el-button @click="exportData"><el-icon><Download /></el-icon>导出数据</el-button>
          <el-button type="primary" @click="refreshData"><el-icon><Refresh /></el-icon>刷新数据</el-button>
        </div>
      </div>
    </el-card>

    <el-row :gutter="20" class="metrics-row">
      <el-col :xs="24" :sm="12" :md="6" v-for="metric in keyMetrics" :key="metric.id">
        <el-card class="metric-card">
          <div class="metric-value">{{ metric.value }}</div>
          <div class="metric-name">{{ metric.name }}</div>
          <div class="metric-progress">
            <el-progress :percentage="metric.progress" :color="getProgressColor(metric.progress)" />
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <el-col :xs="24" :md="12">
        <el-card>
          <template #header><span>战略目标达成率</span></template>
          <div ref="strategicGoalRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="12">
        <el-card>
          <template #header><span>业务结构合理性</span></template>
          <div ref="businessStructureRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <el-col :xs="24" :md="12">
        <el-card>
          <template #header><span>新业务拓展情况</span></template>
          <div ref="newBusinessRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="12">
        <el-card>
          <template #header><span>战略风险事件趋势</span></template>
          <div ref="riskEventRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-card>
      <template #header><span>战略目标执行情况</span></template>
      <el-table :data="strategicGoals" stripe>
        <el-table-column prop="goalName" label="战略目标" />
        <el-table-column prop="targetValue" label="目标值" />
        <el-table-column prop="currentValue" label="当前值" />
        <el-table-column prop="completionRate" label="完成率" sortable>
          <template #default="{ row }">
            <el-progress :percentage="row.completionRate" :color="getProgressColor(row.completionRate)" />
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增：战略风险事件监测 -->
    <el-card class="strategic-event-card">
      <template #header>
        <div class="card-header">
          <span>战略风险事件监测</span>
          <el-tag :type="strategicRisks.filter(r => r.mitigationStatus !== '已完成').length > 0 ? 'warning' : 'success'">
            {{ strategicRisks.filter(r => r.mitigationStatus !== '已完成').length }} 项进行中
          </el-tag>
        </div>
      </template>
      <el-table :data="strategicRisks" stripe>
        <el-table-column prop="riskType" label="风险类型" width="200" />
        <el-table-column prop="description" label="风险描述" show-overflow-tooltip />
        <el-table-column prop="impact" label="影响程度" width="100">
          <template #default="{ row }">
            <el-tag :type="getImpactTagType(row.impact)" size="small">
              {{ row.impact }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="relatedDepartment" label="涉及部门" width="120" />
        <el-table-column prop="occurDate" label="发生日期" width="110" />
        <el-table-column prop="mitigationStatus" label="处置状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getMitigationTagType(row.mitigationStatus)" size="small">
              {{ row.mitigationStatus }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="responsiblePerson" label="责任人" width="100" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { Download, Refresh } from '@element-plus/icons-vue'

const keyMetrics = ref([
  { id: 1, name: '整体战略达成率', value: '78%', progress: 78 },
  { id: 2, name: '收入目标达成率', value: '82%', progress: 82 },
  { id: 3, name: '利润目标达成率', value: '75%', progress: 75 },
  { id: 4, name: '市场份额目标', value: '68%', progress: 68 }
])

const strategicGoals = ref([
  { goalName: '数字化转型', targetValue: '100%', currentValue: '85%', completionRate: 85, status: '正常' },
  { goalName: '业务多元化', targetValue: '40%', currentValue: '32%', completionRate: 80, status: '正常' },
  { goalName: '客户增长', targetValue: '20%', currentValue: '15%', completionRate: 75, status: '滞后' },
  { goalName: '成本控制', targetValue: '15%', currentValue: '12%', completionRate: 80, status: '正常' }
])

const strategicGoalRef = ref()
const businessStructureRef = ref()
const newBusinessRef = ref()
const riskEventRef = ref()

let strategicGoalChart = null
let businessStructureChart = null
let newBusinessChart = null
let riskEventChart = null

const getProgressColor = (percentage) => {
  if (percentage >= 80) return '#67c23a'
  if (percentage >= 60) return '#e6a23c'
  return '#f56c6c'
}

const getStatusTagType = (status) => {
  const map = { '正常': 'success', '滞后': 'warning', '严重滞后': 'danger' }
  return map[status] || 'info'
}

// 新增：战略风险事件监测数据
const strategicRisks = ref([
  {
    riskType: '发展规划决策风险',
    description: 'XX战略规划与实际执行存在偏差，需要调整战略方向',
    impact: '较大',
    relatedDepartment: '战略规划部',
    occurDate: '2024-01-15',
    mitigationStatus: '进行中',
    responsiblePerson: '张总'
  },
  {
    riskType: '集团产业调整影响',
    description: '集团调整产业布局可能影响业务开展，需重新评估合作模式',
    impact: '中等',
    relatedDepartment: '业务发展部',
    occurDate: '2024-01-10',
    mitigationStatus: '监控中',
    responsiblePerson: '李经理'
  },
  {
    riskType: '宏观经济政策变化',
    description: '利率市场化改革可能影响净息差，需调整定价策略',
    impact: '中等',
    relatedDepartment: '风险管理部',
    occurDate: '2024-01-08',
    mitigationStatus: '监控中',
    responsiblePerson: '王总监'
  },
  {
    riskType: '监管政策变化',
    description: '新的监管要求可能增加合规成本，需完善内控制度',
    impact: '较大',
    relatedDepartment: '合规部',
    occurDate: '2024-01-05',
    mitigationStatus: '准备中',
    responsiblePerson: '赵经理'
  },
  {
    riskType: '财务公司定位调整',
    description: '集团对财务公司功能定位调整，可能影响业务范围',
    impact: '重大',
    relatedDepartment: '综合管理部',
    occurDate: '2024-01-02',
    mitigationStatus: '规划中',
    responsiblePerson: '孙总'
  }
])

// 新增：辅助函数
const getImpactTagType = (impact) => {
  const types = {
    '重大': 'danger',
    '较大': 'warning',
    '中等': 'info',
    '较小': 'info'
  }
  return types[impact] || 'info'
}

const getMitigationTagType = (status) => {
  const types = {
    '已完成': 'success',
    '进行中': 'warning',
    '监控中': 'info',
    '准备中': 'warning',
    '规划中': 'warning'
  }
  return types[status] || 'info'
}

const initStrategicGoalChart = () => {
  strategicGoalChart = echarts.init(strategicGoalRef.value)
  strategicGoalChart.setOption({
    tooltip: { trigger: 'axis' },
    radar: {
      indicator: [
        { name: '收入增长', max: 100 },
        { name: '利润增长', max: 100 },
        { name: '市场份额', max: 100 },
        { name: '客户满意度', max: 100 },
        { name: '创新能力', max: 100 }
      ]
    },
    series: [{
      type: 'radar',
      data: [
        { value: [82, 75, 68, 85, 78], name: '当前完成' },
        { value: [90, 85, 80, 90, 85], name: '年度目标' }
      ]
    }]
  })
}

const initBusinessStructureChart = () => {
  businessStructureChart = echarts.init(businessStructureRef.value)
  businessStructureChart.setOption({
    tooltip: { trigger: 'item' },
    legend: { top: 'top' },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      data: [
        { value: 45, name: '传统业务' },
        { value: 30, name: '新兴业务' },
        { value: 15, name: '创新业务' },
        { value: 10, name: '其他业务' }
      ]
    }]
  })
}

const initNewBusinessChart = () => {
  newBusinessChart = echarts.init(newBusinessRef.value)
  newBusinessChart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: ['数字金融', '绿色金融', '普惠金融', '供应链金融'] },
    yAxis: { type: 'value', name: '亿元' },
    series: [
      { name: '新业务收入', type: 'bar', data: [85, 65, 45, 55] },
      { name: '收入占比', type: 'line', data: [15, 12, 8, 10] }
    ]
  })
}

const initRiskEventChart = () => {
  riskEventChart = echarts.init(riskEventRef.value)
  riskEventChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月', '6月'] },
    yAxis: { type: 'value', name: '件数' },
    series: [{
      name: '战略风险事件',
      type: 'line',
      smooth: true,
      data: [2, 3, 1, 2, 1, 1]
    }]
  })
}

const refreshData = () => {
  ElMessage.success('数据刷新成功')
}

const exportData = () => {
  ElMessage.success('数据导出成功')
}

const handleResize = () => {
  strategicGoalChart?.resize()
  businessStructureChart?.resize()
  newBusinessChart?.resize()
  riskEventChart?.resize()
}

onMounted(() => {
  nextTick(() => {
    initStrategicGoalChart()
    initBusinessStructureChart()
    initNewBusinessChart()
    initRiskEventChart()
  })
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  strategicGoalChart?.dispose()
  businessStructureChart?.dispose()
  newBusinessChart?.dispose()
  riskEventChart?.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped lang="scss">
.strategic-risk {
  .header-card { margin-bottom: 20px; }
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
  .metric-name { font-size: 14px; color: #666; margin-bottom: 12px; }
  .metric-progress { padding: 0 20px; }
  .chart-container { width: 100%; height: 350px; }

  // 新增：战略风险事件监测样式
  .strategic-event-card {
    margin-bottom: 20px;
  }
}
@media (max-width: 768px) {
  .strategic-risk .chart-container { height: 250px; }
}
</style>
