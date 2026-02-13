<template>
  <div class="reputation-risk">
    <el-card shadow="hover" class="header-card">
      <div class="card-header">
        <div class="title-section">
          <h2>声誉风险分析</h2>
          <p class="subtitle">监测负面舆情和声誉风险事件</p>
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
          <div class="metric-value" :class="getMetricValueClass(metric.id)">{{ metric.value }}</div>
          <div class="metric-name">{{ metric.name }}</div>
          <div class="metric-threshold" v-if="metric.threshold">目标：{{ metric.threshold }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <el-col :xs="24" :md="12">
        <el-card>
          <template #header><span>负面舆情监测</span></template>
          <div ref="negativeSentimentRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="12">
        <el-card>
          <template #header><span>客户投诉统计</span></template>
          <div ref="complaintRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <el-col :xs="24" :md="12">
        <el-card>
          <template #header><span>媒体报道分析</span></template>
          <div ref="mediaReportRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="12">
        <el-card>
          <template #header><span>声誉风险事件趋势</span></template>
          <div ref="eventTrendRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-card>
      <template #header>
        <div class="card-header">
          <span>声誉风险事件列表（9类事件监测）</span>
          <el-button type="primary" size="small" @click="addEvent">
            <el-icon><Plus /></el-icon> 录入事件
          </el-button>
        </div>
      </template>
      <el-table :data="reputationEvents" stripe>
        <el-table-column prop="eventDate" label="事件日期" width="120" />
        <el-table-column prop="eventType" label="事件类型" width="180">
          <template #default="{ row }">
            <el-tag :type="getEventTypeTagType(row.level)">{{ row.eventType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="eventTitle" label="事件标题" show-overflow-tooltip />
        <el-table-column prop="level" label="事件等级" width="100">
          <template #default="{ row }">
            <el-tag :type="getLevelTagType(row.level)">{{ row.level }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="influence" label="影响范围" width="100">
          <template #default="{ row }">
            <el-tag :type="getInfluenceTagType(row.influence)">{{ row.influence }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="source" label="信息来源" width="120" />
        <el-table-column prop="status" label="处置状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === '已处置' ? 'success' : 'warning'">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="viewDetail(row)">查看详情</el-button>
            <el-button link size="small" @click="handleEvent(row)">处置</el-button>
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
  { id: 1, name: '负面舆情数', value: '12条' },
  { id: 2, name: '客户投诉量', value: '85件' },
  { id: 3, name: '声誉风险事件', value: '3起' },
  { id: 4, name: '媒体曝光度', value: '中等' },
  { id: 5, name: '重大事件', value: '1起', threshold: '0' },
  { id: 6, name: '较大事件', value: '2起', threshold: '≤3' },
  { id: 7, name: '一般事件', value: '5起', threshold: '≤10' }
])

const reputationEvents = ref([
  {
    id: 1,
    eventDate: '2024-01-18',
    eventType: '媒体负面舆情',
    eventTitle: '某产品收益不达预期引发客户不满，在社交媒体形成负面舆情',
    influence: '较大',
    source: '社交媒体',
    status: '处理中',
    level: '较大'
  },
  {
    id: 2,
    eventDate: '2024-01-15',
    eventType: '聚众上访',
    eventTitle: '因业务办理流程问题，部分客户到网点聚集反映诉求',
    influence: '一般',
    source: '现场投诉',
    status: '已处置',
    level: '一般'
  },
  {
    id: 3,
    eventDate: '2024-01-12',
    eventType: '自然灾害',
    eventTitle: '因暴雨灾害导致部分网点服务中断，引发客户关注',
    influence: '一般',
    source: '新闻报道',
    status: '已处置',
    level: '一般'
  },
  {
    id: 4,
    eventDate: '2024-01-08',
    eventType: '监管部门处罚',
    eventTitle: '因某项业务违规受到监管部门行政处罚',
    influence: '重大',
    source: '监管通报',
    status: '处置中',
    level: '重大'
  },
  {
    id: 5,
    eventDate: '2024-01-05',
    eventType: '重大诉讼案件',
    eventTitle: '涉及重大合同纠纷案件，可能形成重大舆情',
    influence: '较大',
    source: '司法文书',
    status: '处理中',
    level: '较大'
  },
  {
    id: 6,
    eventDate: '2023-12-28',
    eventType: '高管被采取措施',
    eventTitle: '某部门负责人因个人问题被司法机关采取强制措施',
    influence: '较大',
    source: '内部报告',
    status: '已处置',
    level: '较大'
  },
  {
    id: 7,
    eventDate: '2023-12-20',
    eventType: '员工非正常死亡',
    eventTitle: '某员工因个人原因非正常死亡，引发社会关注',
    influence: '较大',
    source: '新闻报道',
    status: '已处置',
    level: '较大'
  },
  {
    id: 8,
    eventDate: '2023-12-15',
    eventType: '高级管理人员集体辞职',
    eventTitle: '某部门多名核心员工同时辞职，可能影响经营管理',
    influence: '较大',
    source: '内部报告',
    status: '已处置',
    level: '较大'
  },
  {
    id: 9,
    eventDate: '2023-12-10',
    eventType: '股东危机',
    eventTitle: '公司股东出现经营困难，对公司造成重大影响',
    influence: '重大',
    source: '公告披露',
    status: '处置中',
    level: '重大'
  }
])

const negativeSentimentRef = ref()
const complaintRef = ref()
const mediaReportRef = ref()
const eventTrendRef = ref()

let negativeSentimentChart = null
let complaintChart = null
let mediaReportChart = null
let eventTrendChart = null

const getInfluenceTagType = (influence) => {
  const map = { '重大': 'danger', '较大': 'warning', '一般': 'info' }
  return map[influence] || 'info'
}

const getLevelTagType = (level) => {
  const map = { '重大': 'danger', '较大': 'warning', '一般': 'info' }
  return map[level] || 'info'
}

const getEventTypeTagType = (level) => {
  const map = { '重大': 'danger', '较大': 'warning', '一般': 'info' }
  return map[level] || ''
}

const getMetricValueClass = (id) => {
  // 重大事件(id=5) 显示红色，较大事件(id=6) 显示橙色
  if (id === 5) return 'metric-danger'
  if (id === 6) return 'metric-warning'
  return ''
}

const addEvent = () => {
  ElMessage.info('打开声誉风险事件录入对话框')
}

const viewDetail = (row) => {
  ElMessage.info(`查看声誉风险事件详情：${row.eventType}`)
}

const handleEvent = (row) => {
  ElMessage.success(`开始处置声誉风险事件：${row.eventType}`)
  row.status = '处置中'
}

const initNegativeSentimentChart = () => {
  negativeSentimentChart = echarts.init(negativeSentimentRef.value)
  negativeSentimentChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月', '6月'] },
    yAxis: { type: 'value', name: '条数' },
    series: [{
      name: '负面舆情',
      type: 'line',
      smooth: true,
      data: [8, 12, 10, 15, 11, 12],
      itemStyle: { color: '#f56c6c' }
    }]
  })
}

const initComplaintChart = () => {
  complaintChart = echarts.init(complaintRef.value)
  complaintChart.setOption({
    tooltip: { trigger: 'item' },
    legend: { top: 'top' },
    series: [{
      type: 'pie',
      radius: '60%',
      data: [
        { value: 35, name: '产品质量投诉' },
        { value: 25, name: '服务态度投诉' },
        { value: 20, name: '流程效率投诉' },
        { value: 20, name: '其他投诉' }
      ]
    }]
  })
}

const initMediaReportChart = () => {
  mediaReportChart = echarts.init(mediaReportRef.value)
  mediaReportChart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'value', name: '篇数' },
    yAxis: { type: 'category', data: ['网络媒体', '电视媒体', '报纸媒体', '广播媒体'] },
    series: [{
      name: '报道数量',
      type: 'bar',
      data: [125, 45, 32, 15],
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
          { offset: 0, color: '#83bff6' },
          { offset: 1, color: '#188df0' }
        ])
      }
    }]
  })
}

const initEventTrendChart = () => {
  eventTrendChart = echarts.init(eventTrendRef.value)
  eventTrendChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月', '6月'] },
    yAxis: { type: 'value', name: '起数' },
    series: [
      { name: '重大事件', type: 'line', smooth: true, data: [1, 0, 1, 2, 1, 1] },
      { name: '一般事件', type: 'line', smooth: true, data: [3, 4, 3, 5, 4, 3] }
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
  negativeSentimentChart?.resize()
  complaintChart?.resize()
  mediaReportChart?.resize()
  eventTrendChart?.resize()
}

onMounted(() => {
  nextTick(() => {
    initNegativeSentimentChart()
    initComplaintChart()
    initMediaReportChart()
    initEventTrendChart()
  })
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  negativeSentimentChart?.dispose()
  complaintChart?.dispose()
  mediaReportChart?.dispose()
  eventTrendChart?.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped lang="scss">
.reputation-risk {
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
    &.metric-danger { color: #f56c6c; }
    &.metric-warning { color: #e6a23c; }
  }
  .metric-name { font-size: 13px; color: #666; line-height: 1.4; min-height: 36px; display: flex; align-items: center; justify-content: center; }
  .metric-threshold { font-size: 11px; color: #999; margin-top: 4px; }
  .chart-container { width: 100%; height: 350px; }
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
@media (max-width: 768px) {
  .reputation-risk .chart-container { height: 250px; }
}
</style>
