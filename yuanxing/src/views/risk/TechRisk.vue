<template>
  <div class="tech-risk">
    <el-card shadow="hover" class="header-card">
      <div class="card-header">
        <div class="title-section">
          <h2>信息科技风险分析</h2>
          <p class="subtitle">监测IT系统运行状况和科技风险</p>
        </div>
        <div class="action-section">
          <el-button @click="exportData"><el-icon><Download /></el-icon>导出数据</el-button>
          <el-button type="primary" @click="refreshData"><el-icon><Refresh /></el-icon>刷新数据</el-button>
        </div>
      </div>
    </el-card>

    <el-row :gutter="20" class="metrics-row">
      <el-col :xs="24" :sm="12" :md="6" :lg="4" v-for="metric in keyMetrics" :key="metric.id">
        <el-card class="metric-card">
          <div class="metric-value" :class="getMetricStatus(metric.value, metric.threshold)">{{ metric.value }}</div>
          <div class="metric-name">{{ metric.name }}</div>
          <div class="metric-threshold" v-if="metric.threshold">目标：{{ metric.threshold }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <el-col :xs="24" :md="12">
        <el-card>
          <template #header><span>系统可用性监测</span></template>
          <div ref="availabilityRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="12">
        <el-card>
          <template #header><span>RPO/RTO达标情况</span></template>
          <div ref="rpoRtoRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <el-col :xs="24" :md="12">
        <el-card>
          <template #header><span>机房环境监测</span></template>
          <div ref="datacenterRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="12">
        <el-card>
          <template #header><span>网络安全事件统计</span></template>
          <div ref="securityRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-card>
      <template #header><span>数据备份完整性</span></template>
      <el-table :data="backupData" stripe>
        <el-table-column prop="systemName" label="系统名称" />
        <el-table-column prop="backupDate" label="备份日期" width="120" />
        <el-table-column prop="backupType" label="备份类型" />
        <el-table-column prop="size" label="备份大小(GB)" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === '成功' ? 'success' : 'danger'">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 重大外包风险事件监测 -->
    <el-card style="margin-top: 20px;">
      <template #header>
        <div class="card-header">
          <span>重大外包风险事件监测</span>
          <el-button type="primary" size="small" @click="addOutsourcingEvent">
            <el-icon><Plus /></el-icon> 录入事件
          </el-button>
        </div>
      </template>
      <el-table :data="outsourcingEvents" stripe>
        <el-table-column prop="eventDate" label="发生日期" width="120" />
        <el-table-column prop="eventType" label="事件类型" width="200">
          <template #default="{ row }">
            <el-tag :type="getEventTagType(row.level)">{{ row.eventType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="provider" label="服务提供商" width="180" />
        <el-table-column prop="description" label="事件描述" show-overflow-tooltip />
        <el-table-column prop="impact" label="影响程度" width="120">
          <template #default="{ row }">
            <el-tag :type="row.impact === '重大' ? 'danger' : 'warning'">{{ row.impact }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="处置状态" width="120">
          <template #default="{ row }">
            <el-tag :type="row.status === '已处置' ? 'success' : 'warning'">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="viewEventDetail(row)">查看</el-button>
            <el-button link size="small" @click="handleEvent(row)">处置</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 重大运营中断事件监测 -->
    <el-card style="margin-top: 20px;">
      <template #header>
        <div class="card-header">
          <span>重大运营中断事件监测</span>
          <el-button type="primary" size="small" @click="addInterruptionEvent">
            <el-icon><Plus /></el-icon> 录入事件
          </el-button>
        </div>
      </template>
      <el-table :data="interruptionEvents" stripe>
        <el-table-column prop="eventDate" label="发生日期" width="120" />
        <el-table-column prop="level" label="事件等级" width="120">
          <template #default="{ row }">
            <el-tag :type="row.level === 'I级' ? 'danger' : 'warning'">{{ row.level }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="systemName" label="影响系统" width="180" />
        <el-table-column prop="duration" label="中断时长" width="120" />
        <el-table-column prop="description" label="事件描述" show-overflow-tooltip />
        <el-table-column prop="businessImpact" label="业务影响" width="200" />
        <el-table-column prop="status" label="处置状态" width="120">
          <template #default="{ row }">
            <el-tag :type="row.status === '已恢复' ? 'success' : 'danger'">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="viewInterruptionDetail(row)">查看</el-button>
            <el-button link size="small" @click="handleInterruption(row)">处置</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { Download, Refresh, Plus } from '@element-plus/icons-vue'

const keyMetrics = ref([
  { id: 1, name: '系统可用率', value: '99.95%', threshold: '≥99.85%' },
  { id: 2, name: 'RPO', value: '5分钟', threshold: '≤15分钟' },
  { id: 3, name: 'RTO', value: '30分钟', threshold: '≤60分钟' },
  { id: 4, name: '安全事件数', value: '3', threshold: '0' },
  { id: 5, name: '基础设施不可用事件数', value: '0', threshold: '0' },
  { id: 6, name: '信息科技突发事件数', value: '1', threshold: '0' },
  { id: 7, name: '监管发布缺陷计划修复率', value: '100%', threshold: '100%' },
  { id: 8, name: '服务水平符合率', value: '98.5%', threshold: '≥80%' },
  { id: 9, name: '问题计划解决率', value: '95%', threshold: '≥80%' },
  { id: 10, name: '变更成功率', value: '99.2%', threshold: '≥81%' },
  { id: 11, name: '信息安全事件处置率', value: '100%', threshold: '100%' },
  { id: 12, name: '防病毒软件安装覆盖率', value: '100%', threshold: '100%' },
  { id: 13, name: '外包合同安全保密条款覆盖率', value: '100%', threshold: '100%' },
  { id: 14, name: '信息科技投入占比', value: '6.5%', threshold: '≥5%' },
  { id: 15, name: '信息安全投入占比', value: '5.8%', threshold: '≥5%' },
  { id: 16, name: '信息科技员工占比', value: '3.2%', threshold: '≥2.5%' },
  { id: 17, name: '信息科技正式员工年流失率', value: '8%', threshold: '≤10%' },
  { id: 18, name: '信息科技正式员工净流失率', value: '4%', threshold: '≤5%' },
  { id: 19, name: '信息科技关键岗位员工流失率', value: '3%', threshold: '≤5%' },
  { id: 20, name: '风险发现整改率', value: '92%', threshold: '≥80%' },
  { id: 21, name: '审计发现整改率', value: '95%', threshold: '≥90%' },
  { id: 22, name: '数据中心审计覆盖率', value: '100%', threshold: '100%' },
  { id: 23, name: '重要信息系统审计覆盖率', value: '100%', threshold: '100%' },
  { id: 24, name: '重大项目审计覆盖率', value: '100%', threshold: '100%' },
  { id: 25, name: '重要信息系统可用率', value: '99.9%', threshold: '≥99.85%' },
  { id: 26, name: '重要信息系统监控覆盖率', value: '100%', threshold: '100%' },
  { id: 27, name: '员工信息安全培训覆盖率', value: '100%', threshold: '100%' },
  { id: 28, name: '近三年业务影响分析开展次数', value: '3次', threshold: '≥1' },
  { id: 29, name: '重要信息系统灾备覆盖率', value: '100%', threshold: '100%' },
  { id: 30, name: '重要信息系统应急预案覆盖率', value: '100%', threshold: '100%' },
  { id: 31, name: '近三年业务连续性演练覆盖率', value: '100%', threshold: '100%' },
  { id: 32, name: '重要业务真实接管率', value: '40%', threshold: '≥35%' },
  { id: 33, name: '重要外包尽职调查覆盖率', value: '100%', threshold: '100%' },
  { id: 34, name: '外包项目合同签订率', value: '100%', threshold: '100%' },
  { id: 35, name: '重要外包项目应急预案制定覆盖率', value: '100%', threshold: '100%' }
])

const backupData = ref([
  { systemName: '核心业务系统', backupDate: '2024-01-20', backupType: '增量备份', size: 125.6, status: '成功' },
  { systemName: '信贷管理系统', backupDate: '2024-01-20', backupType: '全量备份', size: 89.2, status: '成功' },
  { systemName: '财务系统', backupDate: '2024-01-19', backupType: '增量备份', size: 45.8, status: '成功' }
])

// 重大外包风险事件
const outsourcingEvents = ref([
  {
    id: 1,
    eventDate: '2024-01-15',
    eventType: '服务提供商系统遭受网络攻击',
    provider: 'XX科技发展有限公司',
    description: '外包服务提供商的信息系统遭受网络攻击，可能导致公司重要数据泄露',
    impact: '重大',
    level: '高',
    status: '处置中'
  },
  {
    id: 2,
    eventDate: '2024-01-10',
    eventType: '外包服务非正常中断',
    provider: 'YY信息技术有限公司',
    description: '重要外包服务非正常中断，持续时间2小时',
    impact: '较大',
    level: '中',
    status: '已处置'
  }
])

// 重大运营中断事件
const interruptionEvents = ref([
  {
    id: 1,
    eventDate: '2024-01-18',
    level: 'I级',
    systemName: '核心业务系统',
    duration: '4小时',
    description: '由于硬件故障导致核心业务系统服务中断，影响全公司范围内的所有重要业务',
    businessImpact: '造成重大经济损失和负面影响',
    status: '已恢复'
  },
  {
    id: 2,
    eventDate: '2024-01-05',
    level: 'II级',
    systemName: '信贷管理系统',
    duration: '15小时',
    description: '信贷管理系统服务中断，影响部分重要业务开展',
    businessImpact: '对公司利益造成严重损害',
    status: '已恢复'
  }
])

const availabilityRef = ref()
const rpoRtoRef = ref()
const datacenterRef = ref()
const securityRef = ref()

let availabilityChart = null
let rpoRtoChart = null
let datacenterChart = null
let securityChart = null

const initAvailabilityChart = () => {
  availabilityChart = echarts.init(availabilityRef.value)
  availabilityChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'] },
    yAxis: { type: 'value', name: '%' },
    series: [{
      name: '可用率',
      type: 'line',
      smooth: true,
      data: [99.92, 99.95, 99.98, 99.95, 99.93, 99.99, 99.98],
      markLine: {
        data: [{ yAxis: 99.9, name: '达标线', lineStyle: { type: 'dashed', color: '#67c23a' } }]
      }
    }]
  })
}

const initRpoRtoChart = () => {
  rpoRtoChart = echarts.init(rpoRtoRef.value)
  rpoRtoChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { top: 'top' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: ['核心系统', '信贷系统', '财务系统', 'OA系统'] },
    yAxis: { type: 'value', name: '分钟' },
    series: [
      { name: 'RPO', type: 'bar', data: [5, 10, 15, 20] },
      { name: 'RTO', type: 'bar', data: [30, 45, 60, 90] }
    ]
  })
}

const initDatacenterChart = () => {
  datacenterChart = echarts.init(datacenterRef.value)
  datacenterChart.setOption({
    tooltip: { formatter: '{b}: {c}°C' },
    series: [{
      type: 'gauge',
      min: 0,
      max: 40,
      splitNumber: 8,
      axisLine: {
        lineStyle: {
          width: 20,
          color: [[0.3, '#67e0e3'], [0.7, '#37a2da'], [1, '#fd666d']]
        }
      },
      pointer: { itemStyle: { color: 'auto' } },
      detail: { valueAnimation: true, formatter: '{value}°C' },
      data: [{ value: 22.5, name: '机房温度' }]
    }]
  })
}

const initSecurityChart = () => {
  securityChart = echarts.init(securityRef.value)
  securityChart.setOption({
    tooltip: { trigger: 'item' },
    legend: { top: 'top' },
    series: [{
      type: 'pie',
      radius: '60%',
      data: [
        { value: 45, name: '网络攻击' },
        { value: 30, name: '病毒木马' },
        { value: 15, name: '数据泄露' },
        { value: 10, name: '其他' }
      ]
    }]
  })
}

const refreshData = () => {
  ElMessage.success('数据刷新成功')
}

const exportData = () => {
  ElMessage.success('数据导出成功')
}

const getMetricStatus = (value, threshold) => {
  // 简单的判断逻辑，实际应该根据阈值类型判断
  if (value.includes('100%') || value.includes('100')) return 'status-success'
  if (value === '0' || value === '0次') return 'status-success'
  return ''
}

const getEventTagType = (level) => {
  if (level === '高' || level === '重大') return 'danger'
  if (level === '中' || level === '较大') return 'warning'
  return 'info'
}

const addOutsourcingEvent = () => {
  ElMessage.info('打开外包风险事件录入对话框')
}

const addInterruptionEvent = () => {
  ElMessage.info('打开运营中断事件录入对话框')
}

const viewEventDetail = (row) => {
  ElMessage.info(`查看外包事件详情：${row.eventType}`)
}

const viewInterruptionDetail = (row) => {
  ElMessage.info(`查看运营中断事件详情：${row.level} - ${row.systemName}`)
}

const handleEvent = (row) => {
  ElMessage.success(`开始处置外包事件：${row.eventType}`)
  row.status = '处置中'
}

const handleInterruption = (row) => {
  ElMessage.success(`开始处置运营中断事件：${row.level}`)
}

const handleResize = () => {
  availabilityChart?.resize()
  rpoRtoChart?.resize()
  datacenterChart?.resize()
  securityChart?.resize()
}

onMounted(() => {
  nextTick(() => {
    initAvailabilityChart()
    initRpoRtoChart()
    initDatacenterChart()
    initSecurityChart()
  })
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  availabilityChart?.dispose()
  rpoRtoChart?.dispose()
  datacenterChart?.dispose()
  securityChart?.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped lang="scss">
.tech-risk {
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
  .metric-value {
    font-size: 24px;
    font-weight: 600;
    color: #409eff;
    margin-bottom: 8px;
    &.status-success { color: #67c23a; }
    &.status-warning { color: #e6a23c; }
    &.status-danger { color: #f56c6c; }
  }
  .metric-name { font-size: 13px; color: #666; margin-bottom: 4px; line-height: 1.4; min-height: 36px; display: flex; align-items: center; justify-content: center; }
  .metric-threshold { font-size: 11px; color: #999; }
  .chart-container { width: 100%; height: 350px; }
}
@media (max-width: 768px) {
  .tech-risk .chart-container { height: 250px; }
}
</style>
