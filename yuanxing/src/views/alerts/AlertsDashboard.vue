<template>
  <div class="alerts-dashboard">
    <!-- 头部卡片 -->
    <el-card class="header-card" shadow="hover">
      <div class="header-content">
        <div class="title-section">
          <h2>预警管理平台</h2>
          <p class="subtitle">实时监控、统计分析、事件处置一体化管理</p>
        </div>
      </div>
    </el-card>

    <!-- Tab结构 -->
    <el-tabs v-model="activeTab" class="dashboard-tabs">
      <!-- Tab 1: 监控概览 -->
      <el-tab-pane label="监控概览" name="overview">
        <div class="tab-content">
          <el-row :gutter="20">
            <el-col :span="6" v-for="stat in alertStats" :key="stat.title">
              <el-card class="stat-card" shadow="hover">
                <div class="stat-content">
                  <div class="stat-icon" :style="{ background: stat.color }">
                    <el-icon :size="28" color="#fff">
                      <component :is="stat.icon" />
                    </el-icon>
                  </div>
                  <div class="stat-info">
                    <div class="stat-value">{{ stat.value }}</div>
                    <div class="stat-title">{{ stat.title }}</div>
                  </div>
                </div>
              </el-card>
            </el-col>
          </el-row>

          <el-row :gutter="20" class="mt-20">
            <el-col :span="12">
              <el-card shadow="hover">
                <template #header>
                  <div class="card-header">
                    <span>预警趋势</span>
                    <el-radio-group v-model="trendPeriod" size="small">
                      <el-radio-button label="week">周</el-radio-button>
                      <el-radio-button label="month">月</el-radio-button>
                      <el-radio-button label="quarter">季度</el-radio-button>
                    </el-radio-group>
                  </div>
                </template>
                <div ref="trendChartRef" style="height: 350px"></div>
              </el-card>
            </el-col>
            <el-col :span="12">
              <el-card shadow="hover">
                <template #header>
                  <span>预警级别分布</span>
                </template>
                <div ref="levelDistRef" style="height: 350px"></div>
              </el-card>
            </el-col>
          </el-row>

          <el-row :gutter="20" class="mt-20">
            <el-col :span="12">
              <el-card shadow="hover">
                <template #header>
                  <span>预警来源统计</span>
                </template>
                <div ref="sourceChartRef" style="height: 300px"></div>
              </el-card>
            </el-col>
            <el-col :span="12">
              <el-card shadow="hover">
                <template #header>
                  <span>处置情况</span>
                </template>
                <div ref="statusChartRef" style="height: 300px"></div>
              </el-card>
            </el-col>
          </el-row>

          <el-card shadow="hover" class="mt-20">
            <template #header>
              <div class="card-header">
                <span>实时预警</span>
                <el-button link type="primary" @click="activeTab = 'management'">
                  查看全部
                </el-button>
              </div>
            </template>
            <el-timeline>
              <el-timeline-item
                v-for="alert in recentAlerts"
                :key="alert.id"
                :timestamp="alert.time"
                placement="top"
                :type="getTimelineType(alert.level)"
              >
                <el-card>
                  <div class="timeline-content">
                    <div class="timeline-header">
                      <span class="alert-title">{{ alert.title }}</span>
                      <el-tag :type="getLevelType(alert.level)" size="small">{{ alert.level }}</el-tag>
                    </div>
                    <div class="timeline-footer">
                      <span class="alert-source">{{ alert.source }}</span>
                      <el-tag :type="getStatusType(alert.status)" size="small">{{ alert.status }}</el-tag>
                    </div>
                  </div>
                </el-card>
              </el-timeline-item>
            </el-timeline>
          </el-card>
        </div>
      </el-tab-pane>

      <!-- Tab 2: 事件管理 -->
      <el-tab-pane label="事件管理" name="management">
        <div class="tab-content">
          <el-card shadow="hover" class="management-header-card">
            <div class="card-header">
              <div class="title-section">
                <h3>风险事件清单</h3>
                <p class="subtitle">查看和管理所有风险事件及处置情况</p>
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
              <el-form-item label="事件类型">
                <el-select v-model="filterForm.eventType" placeholder="全部类型" style="width: 150px" clearable>
                  <el-option label="信用风险" value="credit" />
                  <el-option label="市场风险" value="market" />
                  <el-option label="操作风险" value="operational" />
                  <el-option label="合规风险" value="compliance" />
                </el-select>
              </el-form-item>
              <el-form-item label="风险等级">
                <el-select v-model="filterForm.riskLevel" placeholder="全部等级" style="width: 150px" clearable>
                  <el-option label="高" value="high" />
                  <el-option label="中" value="medium" />
                  <el-option label="低" value="low" />
                </el-select>
              </el-form-item>
              <el-form-item label="处置状态">
                <el-select v-model="filterForm.status" placeholder="全部状态" style="width: 150px" clearable>
                  <el-option label="待处置" value="pending" />
                  <el-option label="处置中" value="processing" />
                  <el-option label="已完成" value="completed" />
                </el-select>
              </el-form-item>
              <el-form-item label="发生时间">
                <el-date-picker
                  v-model="filterForm.dateRange"
                  type="daterange"
                  range-separator="至"
                  start-placeholder="开始日期"
                  end-placeholder="结束日期"
                  style="width: 300px"
                />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handleFilter">查询</el-button>
                <el-button @click="handleReset">重置</el-button>
              </el-form-item>
            </el-form>
          </el-card>

          <el-row :gutter="20" class="stats-row">
            <el-col :xs="12" :sm="6" v-for="stat in riskStats" :key="stat.id">
              <el-card class="stat-card" :class="`stat-${stat.type}`">
                <div class="stat-value">{{ stat.value }}</div>
                <div class="stat-label">{{ stat.label }}</div>
              </el-card>
            </el-col>
          </el-row>

          <el-card class="table-card">
            <template #header>
              <div class="card-header">
                <span>风险事件列表</span>
                <el-button link type="primary" @click="generateReport">
                  <el-icon><Document /></el-icon>
                  生成风险监测报告
                </el-button>
              </div>
            </template>
            <el-table :data="filteredEvents" stripe v-loading="eventLoading">
              <el-table-column type="expand">
                <template #default="{ row }">
                  <div class="expand-content">
                    <el-descriptions :column="2" border>
                      <el-descriptions-item label="事件描述">{{ row.description }}</el-descriptions-item>
                      <el-descriptions-item label="影响范围">{{ row.impactScope }}</el-descriptions-item>
                      <el-descriptions-item label="涉及金额">{{ row.amount }}</el-descriptions-item>
                      <el-descriptions-item label="责任部门">{{ row.department }}</el-descriptions-item>
                      <el-descriptions-item label="处置措施">{{ row.measures }}</el-descriptions-item>
                      <el-descriptions-item label="备注">{{ row.remark }}</el-descriptions-item>
                    </el-descriptions>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="eventDate" label="发生时间" width="120" />
              <el-table-column prop="eventType" label="事件类型" width="120">
                <template #default="{ row }">
                  <el-tag>{{ getEventTypeName(row.eventType) }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="eventTitle" label="事件标题" show-overflow-tooltip />
              <el-table-column prop="riskLevel" label="风险等级" width="100">
                <template #default="{ row }">
                  <el-tag :type="getRiskLevelTagType(row.riskLevel)" effect="dark">
                    {{ row.riskLevel }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="department" label="责任部门" width="120" />
              <el-table-column prop="status" label="处置状态" width="100">
                <template #default="{ row }">
                  <el-tag :type="getEventStatusTagType(row.status)">{{ getEventStatusName(row.status) }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="handler" label="处置人" width="100" />
              <el-table-column prop="dueDate" label="要求完成时间" width="120" />
              <el-table-column label="操作" width="180" fixed="right">
                <template #default="{ row }">
                  <el-button link type="primary" size="small" @click="handleEvent(row)">处置</el-button>
                  <el-button link size="small" @click="viewDetail(row)">详情</el-button>
                  <el-button link type="danger" size="small" @click="deleteEvent(row)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>

            <el-pagination
              v-model:current-page="eventPagination.currentPage"
              v-model:page-size="eventPagination.pageSize"
              :page-sizes="[10, 20, 50, 100]"
              :total="eventPagination.total"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="handleEventSizeChange"
              @current-change="handleEventCurrentChange"
              style="margin-top: 20px; justify-content: flex-end"
            />
          </el-card>
        </div>
      </el-tab-pane>

      <!-- Tab 3: 工作台 -->
      <el-tab-pane label="工作台" name="workspace">
        <div class="tab-content workspace">
          <el-row :gutter="20">
            <el-col :span="24">
              <h3 class="section-title">快捷操作</h3>
            </el-col>
          </el-row>

          <el-row :gutter="20" class="mb-20">
            <el-col :span="8">
              <el-card class="quick-action-card" shadow="hover" @click="createAlert">
                <div class="action-content">
                  <el-icon :size="40" color="#409eff"><Warning /></el-icon>
                  <div class="action-title">创建预警</div>
                  <div class="action-desc">手动创建新的预警事件</div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="8">
              <el-card class="quick-action-card" shadow="hover" @click="reportEvent">
                <div class="action-content">
                  <el-icon :size="40" color="#67c23a"><Document /></el-icon>
                  <div class="action-title">上报事件</div>
                  <div class="action-desc">上报风险事件信息</div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="8">
              <el-card class="quick-action-card" shadow="hover" @click="generateWorkspaceReport">
                <div class="action-content">
                  <el-icon :size="40" color="#e6a23c"><Files /></el-icon>
                  <div class="action-title">生成报告</div>
                  <div class="action-desc">生成统计分析报告</div>
                </div>
              </el-card>
            </el-col>
          </el-row>

          <el-row :gutter="20">
            <el-col :span="24">
              <h3 class="section-title">我的待办任务</h3>
            </el-col>
          </el-row>

          <el-row :gutter="20">
            <el-col :span="16">
              <el-card shadow="hover">
                <template #header>
                  <div class="card-header">
                    <span>待办任务列表</span>
                    <el-button link type="primary" @click="$router.push('/alerts/tasks')">
                      查看全部
                      <el-icon><ArrowRight /></el-icon>
                    </el-button>
                  </div>
                </template>
                <el-table :data="todoTasks" stripe>
                  <el-table-column prop="taskName" label="任务名称" show-overflow-tooltip />
                  <el-table-column prop="priority" label="优先级" width="100">
                    <template #default="{ row }">
                      <el-tag :type="getPriorityType(row.priority)" size="small">{{ row.priority }}</el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column prop="dueDate" label="截止时间" width="120" />
                  <el-table-column prop="status" label="状态" width="100">
                    <template #default="{ row }">
                      <el-tag :type="getTodoStatusType(row.status)" size="small">{{ row.status }}</el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column label="操作" width="100">
                    <template #default="{ row }">
                      <el-button link type="primary" size="small" @click="handleTodo(row)">处理</el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </el-card>
            </el-col>

            <el-col :span="8">
              <el-card shadow="hover">
                <template #header>
                  <span>任务统计</span>
                </template>
                <div class="task-stats">
                  <div class="task-stat-item" v-for="stat in taskStats" :key="stat.label">
                    <div class="stat-icon-circle" :style="{ background: stat.color }">
                      {{ stat.value }}
                    </div>
                    <div class="stat-info-text">
                      <div class="stat-label">{{ stat.label }}</div>
                      <div class="stat-desc">{{ stat.desc }}</div>
                    </div>
                  </div>
                </div>
              </el-card>
            </el-col>
          </el-row>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Download, Refresh, Document, Warning, Files, ArrowRight } from '@element-plus/icons-vue'
import { mockAlerts } from '@/utils/mockData'

const router = useRouter()
const activeTab = ref('overview')
const trendPeriod = ref('month')
const trendChartRef = ref()
const levelDistRef = ref()
const sourceChartRef = ref()
const statusChartRef = ref()

let trendChart = null
let levelDistChart = null
let sourceChart = null
let statusChart = null

// 监控概览数据
const alertStats = [
  { title: '今日预警', value: '23', icon: 'Warning', color: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)' },
  { title: '待处置', value: '12', icon: 'Clock', color: 'linear-gradient(135deg, #fa709a 0%, #fee140 100%)' },
  { title: '处置中', value: '8', icon: 'Loading', color: 'linear-gradient(135deg, #30cfd0 0%, #330867 100%)' },
  { title: '已完成', value: '156', icon: 'CircleCheck', color: 'linear-gradient(135deg, #a8edea 0%, #fed6e3 100%)' }
]

const recentAlerts = mockAlerts.slice(0, 5)

// 事件管理数据
const eventLoading = ref(false)
const filterForm = reactive({
  eventType: '',
  riskLevel: '',
  status: '',
  dateRange: []
})

const eventPagination = reactive({
  currentPage: 1,
  pageSize: 20,
  total: 0
})

const riskStats = ref([
  { id: 1, label: '总事件数', value: '156', type: 'primary' },
  { id: 2, label: '待处置', value: '23', type: 'warning' },
  { id: 3, label: '处置中', value: '45', type: 'info' },
  { id: 4, label: '已完成', value: '88', type: 'success' }
])

const allEvents = ref([
  {
    id: 1,
    eventDate: '2024-01-20',
    eventType: 'credit',
    eventTitle: '某客户信用评级下调导致授信风险增加',
    description: '客户A因经营状况恶化，信用评级从AA下调至A，授信风险显著增加',
    riskLevel: '高',
    department: '信贷管理部',
    status: 'processing',
    handler: '张三',
    dueDate: '2024-02-20',
    impactScope: '授信余额5000万元',
    amount: '5000万元',
    measures: '已要求补充担保物，压缩授信额度',
    remark: '持续监控中'
  },
  {
    id: 2,
    eventDate: '2024-01-18',
    eventType: 'operational',
    eventTitle: '系统升级导致部分业务中断',
    description: '核心业务系统升级过程中出现故障，导致部分业务中断2小时',
    riskLevel: '中',
    department: '科技部',
    status: 'completed',
    handler: '李四',
    dueDate: '2024-01-20',
    impactScope: '全行部分业务',
    amount: '无直接损失',
    measures: '紧急回滚，修复故障',
    remark: '已制定改进措施'
  },
  {
    id: 3,
    eventDate: '2024-01-15',
    eventType: 'compliance',
    eventTitle: '反洗钱系统预警数量异常增加',
    description: '反洗钱系统预警数量比上月增加30%，需排查原因',
    riskLevel: '中',
    department: '合规部',
    status: 'processing',
    handler: '王五',
    dueDate: '2024-02-15',
    impactScope: '全行反洗钱管理',
    amount: '待评估',
    measures: '正在排查可疑交易',
    remark: '已启动专项检查'
  }
])

const filteredEvents = computed(() => {
  return allEvents.value.slice(0, eventPagination.pageSize)
})

eventPagination.total = allEvents.value.length

// 工作台数据
const todoTasks = ref([
  { id: 1, taskName: '处理信用风险预警事件', priority: '高', dueDate: '2024-02-02', status: '待处理' },
  { id: 2, taskName: '完成月度风险报告', priority: '中', dueDate: '2024-02-05', status: '进行中' },
  { id: 3, taskName: '审核合规检查结果', priority: '高', dueDate: '2024-02-03', status: '待处理' },
  { id: 4, taskName: '更新风险指标配置', priority: '低', dueDate: '2024-02-10', status: '待处理' }
])

const taskStats = ref([
  { label: '待处理', value: '12', desc: '需要立即处理', color: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)' },
  { label: '进行中', value: '5', desc: '正在跟进中', color: 'linear-gradient(135deg, #30cfd0 0%, #330867 100%)' },
  { label: '已完成', value: '28', desc: '本周已完成', color: 'linear-gradient(135deg, #a8edea 0%, #fed6e3 100%)' },
  { label: '已逾期', value: '2', desc: '需要优先处理', color: 'linear-gradient(135deg, #fa709a 0%, #fee140 100%)' }
])

// 监控概览方法
const getLevelType = (level) => {
  const map = { 严重: 'danger', 警告: 'warning', 提示: 'info' }
  return map[level] || 'info'
}

const getStatusType = (status) => {
  const map = { 待处置: 'danger', 处置中: 'warning', 已完成: 'success' }
  return map[status] || 'info'
}

const getTimelineType = (level) => {
  const map = { 严重: 'danger', 警告: 'warning', 提示: 'primary' }
  return map[level] || 'primary'
}

// 事件管理方法
const getEventTypeName = (type) => {
  const map = {
    credit: '信用风险',
    market: '市场风险',
    operational: '操作风险',
    compliance: '合规风险'
  }
  return map[type] || type
}

const getRiskLevelTagType = (level) => {
  const map = { 高: 'danger', 中: 'warning', 低: 'info' }
  return map[level] || 'info'
}

const getEventStatusTagType = (status) => {
  const map = { pending: 'warning', processing: 'primary', completed: 'success' }
  return map[status] || 'info'
}

const getEventStatusName = (status) => {
  const map = { pending: '待处置', processing: '处置中', completed: '已完成' }
  return map[status] || status
}

const handleFilter = () => {
  eventLoading.value = true
  setTimeout(() => {
    eventLoading.value = false
    ElMessage.success('查询成功')
  }, 500)
}

const handleReset = () => {
  Object.assign(filterForm, {
    eventType: '',
    riskLevel: '',
    status: '',
    dateRange: []
  })
  ElMessage.info('已重置筛选条件')
}

const refreshData = () => {
  eventLoading.value = true
  setTimeout(() => {
    eventLoading.value = false
    ElMessage.success('数据刷新成功')
  }, 500)
}

const exportData = () => {
  ElMessage.success('数据导出成功')
}

const generateReport = () => {
  ElMessage.success('正在生成风险监测报告...')
}

const handleEvent = (row) => {
  ElMessage.info(`处置事件：${row.eventTitle}`)
}

const viewDetail = (row) => {
  ElMessage.info(`查看事件详情：${row.eventTitle}`)
}

const deleteEvent = (row) => {
  ElMessageBox.confirm(`确定要删除事件"${row.eventTitle}"吗？`, '提示', {
    type: 'warning'
  }).then(() => {
    ElMessage.success('删除成功')
  })
}

const handleEventSizeChange = (val) => {
  eventPagination.pageSize = val
}

const handleEventCurrentChange = (val) => {
  eventPagination.currentPage = val
}

// 工作台方法
const getPriorityType = (priority) => {
  const map = { 高: 'danger', 中: 'warning', 低: 'info' }
  return map[priority] || 'info'
}

const getTodoStatusType = (status) => {
  const map = { 待处理: 'warning', 进行中: 'primary', 已完成: 'success' }
  return map[status] || 'info'
}

const createAlert = () => {
  ElMessage.info('打开创建预警对话框')
}

const reportEvent = () => {
  ElMessage.info('打开上报事件对话框')
}

const generateWorkspaceReport = () => {
  ElMessage.success('正在生成报告...')
}

const handleTodo = (row) => {
  ElMessage.info(`处理任务：${row.taskName}`)
}

// 图表初始化
const initTrendChart = () => {
  trendChart = echarts.init(trendChartRef.value)
  const option = {
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
    },
    yAxis: { type: 'value' },
    series: [
      {
        name: '预警数量',
        type: 'line',
        smooth: true,
        data: [12, 18, 15, 23, 20, 8, 5],
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(245, 87, 108, 0.5)' },
            { offset: 1, color: 'rgba(245, 87, 108, 0.1)' }
          ])
        },
        lineStyle: { color: '#f5576c', width: 2 },
        itemStyle: { color: '#f5576c' }
      }
    ]
  }
  trendChart.setOption(option)
}

const initLevelDistChart = () => {
  levelDistChart = echarts.init(levelDistRef.value)
  const option = {
    tooltip: { trigger: 'item' },
    series: [
      {
        name: '预警级别',
        type: 'pie',
        radius: ['40%', '70%'],
        data: [
          { value: 312, name: '严重', itemStyle: { color: '#f56c6c' } },
          { value: 234, name: '警告', itemStyle: { color: '#e6a23c' } },
          { value: 535, name: '提示', itemStyle: { color: '#909399' } }
        ],
        label: { formatter: '{b}: {c} ({d}%)' }
      }
    ]
  }
  levelDistChart.setOption(option)
}

const initSourceChart = () => {
  sourceChart = echarts.init(sourceChartRef.value)
  const option = {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'value' },
    yAxis: {
      type: 'category',
      data: ['资产负债率预警', '营收异常波动', '关联交易监控', '大额支付监测', '现金流异常']
    },
    series: [
      {
        name: '触发次数',
        type: 'bar',
        data: [156, 89, 234, 312, 45],
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
            { offset: 0, color: '#667eea' },
            { offset: 1, color: '#764ba2' }
          ])
        }
      }
    ]
  }
  sourceChart.setOption(option)
}

const initStatusChart = () => {
  statusChart = echarts.init(statusChartRef.value)
  const option = {
    tooltip: { trigger: 'item' },
    legend: { orient: 'vertical', left: 'left' },
    series: [
      {
        name: '处置状态',
        type: 'pie',
        radius: '60%',
        data: [
          { value: 12, name: '待处置', itemStyle: { color: '#f56c6c' } },
          { value: 8, name: '处置中', itemStyle: { color: '#e6a23c' } },
          { value: 156, name: '已完成', itemStyle: { color: '#67c23a' } }
        ]
      }
    ]
  }
  statusChart.setOption(option)
}

const handleResize = () => {
  trendChart?.resize()
  levelDistChart?.resize()
  sourceChart?.resize()
  statusChart?.resize()
}

onMounted(() => {
  setTimeout(() => {
    initTrendChart()
    initLevelDistChart()
    initSourceChart()
    initStatusChart()
  }, 100)
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  trendChart?.dispose()
  levelDistChart?.dispose()
  sourceChart?.dispose()
  statusChart?.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped lang="scss">
.alerts-dashboard {
  .header-card {
    margin-bottom: 20px;
    .header-content {
      .title-section h2 {
        margin: 0 0 8px 0;
        font-size: 24px;
        font-weight: 600;
        color: #333;
      }
      .subtitle {
        margin: 0;
        font-size: 14px;
        color: #999;
      }
    }
  }

  .dashboard-tabs {
    :deep(.el-tabs__content) {
      padding-top: 20px;
    }
  }

  .tab-content {
    .stat-card {
      .stat-content {
        display: flex;
        align-items: center;
        gap: 16px;

        .stat-icon {
          width: 60px;
          height: 60px;
          border-radius: 12px;
          display: flex;
          align-items: center;
          justify-content: center;
        }

        .stat-info {
          .stat-value {
            font-size: 28px;
            font-weight: 600;
            color: #333;
          }

          .stat-title {
            font-size: 14px;
            color: #999;
          }
        }
      }

      &.stat-primary {
        border-left: 4px solid #409eff;
        text-align: center;
        .stat-value {
          font-size: 28px;
          font-weight: 600;
          color: #409eff;
          margin-bottom: 8px;
        }
        .stat-label {
          font-size: 14px;
          color: #666;
        }
      }

      &.stat-warning {
        border-left: 4px solid #e6a23c;
        text-align: center;
        .stat-value {
          font-size: 28px;
          font-weight: 600;
          color: #e6a23c;
          margin-bottom: 8px;
        }
        .stat-label {
          font-size: 14px;
          color: #666;
        }
      }

      &.stat-info {
        border-left: 4px solid #909399;
        text-align: center;
        .stat-value {
          font-size: 28px;
          font-weight: 600;
          color: #909399;
          margin-bottom: 8px;
        }
        .stat-label {
          font-size: 14px;
          color: #666;
        }
      }

      &.stat-success {
        border-left: 4px solid #67c23a;
        text-align: center;
        .stat-value {
          font-size: 28px;
          font-weight: 600;
          color: #67c23a;
          margin-bottom: 8px;
        }
        .stat-label {
          font-size: 14px;
          color: #666;
        }
      }
    }

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .timeline-content {
      .timeline-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 8px;

        .alert-title {
          font-weight: 600;
          color: #333;
        }
      }

      .timeline-footer {
        display: flex;
        justify-content: space-between;
        align-items: center;
        font-size: 13px;

        .alert-source {
          color: #666;
        }
      }
    }

    .management-header-card {
      margin-bottom: 20px;
      .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        .title-section h3 {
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
        .action-section {
          display: flex;
          gap: 12px;
        }
      }
    }

    .filter-card {
      margin-bottom: 20px;
    }

    .stats-row {
      margin-bottom: 20px;
    }

    .table-card {
      margin-bottom: 20px;
      .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
      }
    }

    .expand-content {
      padding: 20px;
      background: #f5f7fa;
      border-radius: 4px;
    }

    &.workspace {
      .section-title {
        font-size: 18px;
        font-weight: 600;
        color: #333;
        margin-bottom: 16px;
      }

      .quick-action-card {
        cursor: pointer;
        transition: all 0.3s;
        &:hover {
          transform: translateY(-4px);
          box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
        }

        .action-content {
          text-align: center;
          padding: 20px 0;

          .action-title {
            font-size: 18px;
            font-weight: 600;
            color: #333;
            margin-top: 16px;
            margin-bottom: 8px;
          }

          .action-desc {
            font-size: 14px;
            color: #999;
          }
        }
      }

      .task-stats {
        .task-stat-item {
          display: flex;
          align-items: center;
          gap: 16px;
          padding: 16px 0;
          border-bottom: 1px solid #f0f0f0;

          &:last-child {
            border-bottom: none;
          }

          .stat-icon-circle {
            width: 50px;
            height: 50px;
            border-radius: 50%;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 20px;
            font-weight: 600;
            color: #fff;
          }

          .stat-info-text {
            .stat-label {
              font-size: 16px;
              font-weight: 600;
              color: #333;
              margin-bottom: 4px;
            }

            .stat-desc {
              font-size: 13px;
              color: #999;
            }
          }
        }
      }
    }
  }

  .mt-20 {
    margin-top: 20px;
  }

  .mb-20 {
    margin-bottom: 20px;
  }
}
</style>
