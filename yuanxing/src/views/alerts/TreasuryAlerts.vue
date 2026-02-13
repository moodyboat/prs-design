<template>
  <div class="treasury-alerts">
    <!-- 顶部统计卡片 -->
    <el-row :gutter="20" class="statistics-row">
      <el-col :xs="12" :sm="6" :md="4" v-for="stat in statistics" :key="stat.key">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" :style="{ backgroundColor: stat.color }">
              <el-icon :size="24">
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

    <!-- 核心指标监控 -->
    <el-card shadow="hover" class="metrics-card">
      <template #header>
        <div class="card-header">
          <span>司库核心指标监控</span>
          <el-date-picker
            v-model="metricsDate"
            type="date"
            placeholder="选择日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            @change="loadMetricsData"
          />
        </div>
      </template>

      <el-row :gutter="20">
        <el-col :xs="24" :sm="12" :md="8" v-for="metric in coreMetrics" :key="metric.key">
          <div class="metric-item" :class="`level-${metric.level}`">
            <div class="metric-header">
              <span class="metric-title">{{ metric.title }}</span>
              <el-tag :type="getMetricTagType(metric.level)" size="small">
                {{ getMetricLevelText(metric.level) }}
              </el-tag>
            </div>
            <div class="metric-value">
              <span class="value">{{ formatMetricValue(metric.value, metric.unit) }}</span>
              <span class="trend" :class="metric.trend">
                <el-icon><component :is="getTrendIcon(metric.trend)" /></el-icon>
                {{ metric.changePercent }}%
              </span>
            </div>
            <div class="metric-threshold">
              <span>阈值: {{ metric.threshold }}</span>
              <el-progress
                :percentage="getThresholdPercent(metric.value, metric.threshold, metric.max)"
                :color="getThresholdColor(metric.value, metric.threshold, metric.max)"
                :show-text="false"
                :stroke-width="4"
              />
            </div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 主内容区 -->
    <el-card shadow="hover" class="main-card">
      <template #header>
        <div class="card-header">
          <span>司库预警列表</span>
          <div class="header-actions">
            <el-button @click="handleRefresh" :icon="Refresh">刷新</el-button>
            <el-button type="primary" @click="handleSyncTreasuryData" :loading="syncing">
              <el-icon><Refresh /></el-icon>
              同步司库数据
            </el-button>
            <el-button @click="handleExport" :icon="Download">导出报告</el-button>
          </div>
        </div>
      </template>

      <!-- 筛选工具栏 -->
      <div class="filter-toolbar">
        <div class="filter-left">
          <el-select v-model="filters.alertCategory" placeholder="预警类别" clearable style="width: 140px" @change="handleFilter">
            <el-option label="全部类别" value="" />
            <el-option label="资金头寸预警" value="cash_position" />
            <el-option label="资金集中度预警" value="cash_concentration" />
            <el-option label="资金流向预警" value="cash_flow" />
            <el-option label="融资预警" value="financing" />
            <el-option label="资金使用效率预警" value="efficiency" />
            <el-option label="资金安全预警" value="security" />
          </el-select>

          <el-select v-model="filters.alertType" placeholder="预警类型" clearable style="width: 160px" @change="handleFilter">
            <el-option label="全部类型" value="" />
            <el-option v-for="type in alertTypes" :key="type.value" :label="type.label" :value="type.value" />
          </el-select>

          <el-select v-model="filters.level" placeholder="风险等级" clearable style="width: 120px" @change="handleFilter">
            <el-option label="全部等级" value="" />
            <el-option label="严重" value="critical" />
            <el-option label="重要" value="major" />
            <el-option label="一般" value="minor" />
          </el-select>

          <el-select v-model="filters.status" placeholder="处理状态" clearable style="width: 120px" @change="handleFilter">
            <el-option label="全部状态" value="" />
            <el-option label="待处理" value="pending" />
            <el-option label="处理中" value="processing" />
            <el-option label="已处置" value="resolved" />
            <el-option label="已忽略" value="ignored" />
          </el-select>

          <el-input
            v-model="filters.keyword"
            placeholder="搜索企业/内容"
            clearable
            style="width: 200px"
            @input="handleFilter"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </div>
        <div class="filter-right">
          <el-button type="primary" @click="handleBatchProcess" :disabled="selectedRows.length === 0">
            批量处置 ({{ selectedRows.length }})
          </el-button>
        </div>
      </div>

      <!-- 数据表格 -->
      <el-table
        :data="filteredAlerts"
        stripe
        v-loading="loading"
        @selection-change="handleSelectionChange"
        class="alerts-table"
      >
        <el-table-column type="selection" width="55" />

        <el-table-column prop="alertId" label="预警编号" width="150" fixed="left">
          <template #default="{ row }">
            <el-link type="primary" @click="handleViewDetail(row)">{{ row.alertId }}</el-link>
          </template>
        </el-table-column>

        <el-table-column prop="alertCategory" label="预警类别" width="140">
          <template #default="{ row }">
            <el-tag :type="getCategoryTagType(row.alertCategory)">
              {{ getCategoryName(row.alertCategory) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="alertType" label="预警类型" width="180" />

        <el-table-column prop="enterpriseName" label="关联企业" width="180" show-overflow-tooltip />

        <el-table-column prop="description" label="预警描述" min-width="250" show-overflow-tooltip />

        <el-table-column prop="currentValue" label="当前值" width="120" align="right">
          <template #default="{ row }">
            {{ formatValue(row.currentValue, row.unit) }}
          </template>
        </el-table-column>

        <el-table-column prop="thresholdValue" label="阈值" width="120" align="right">
          <template #default="{ row }">
            {{ formatValue(row.thresholdValue, row.unit) }}
          </template>
        </el-table-column>

        <el-table-column prop="deviation" label="偏差率" width="100" align="center">
          <template #default="{ row }">
            <span :class="getDeviationClass(row.deviation)">
              {{ row.deviation }}%
            </span>
          </template>
        </el-table-column>

        <el-table-column prop="level" label="风险等级" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getLevelTagType(row.level)" effect="dark">
              {{ getLevelName(row.level) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="triggerTime" label="触发时间" width="160" />

        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)">{{ getStatusName(row.status) }}</el-tag>
          </template>
        </el-table-column>

        <el-table-column label="操作" fixed="right" width="200">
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
              处置
            </el-button>
            <el-button
              v-if="row.status === 'pending'"
              link
              type="info"
              size="small"
              @click="handleIgnore(row)"
            >
              忽略
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.currentPage"
          v-model:page-size="pagination.pageSize"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      :title="`司库预警详情 - ${currentAlert.alertId}`"
      width="1000px"
      destroy-on-close
    >
      <div v-if="currentAlert.alertId" class="alert-detail">
        <!-- 基本信息 -->
        <el-descriptions title="基本信息" :column="2" border>
          <el-descriptions-item label="预警编号">{{ currentAlert.alertId }}</el-descriptions-item>
          <el-descriptions-item label="预警类别">
            <el-tag :type="getCategoryTagType(currentAlert.alertCategory)">
              {{ getCategoryName(currentAlert.alertCategory) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="预警类型">{{ currentAlert.alertType }}</el-descriptions-item>
          <el-descriptions-item label="风险等级">
            <el-tag :type="getLevelTagType(currentAlert.level)" effect="dark">
              {{ getLevelName(currentAlert.level) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="关联企业">{{ currentAlert.enterpriseName }}</el-descriptions-item>
          <el-descriptions-item label="触发时间">{{ currentAlert.triggerTime }}</el-descriptions-item>
          <el-descriptions-item label="当前值">
            {{ formatValue(currentAlert.currentValue, currentAlert.unit) }}
          </el-descriptions-item>
          <el-descriptions-item label="阈值">
            {{ formatValue(currentAlert.thresholdValue, currentAlert.unit) }}
          </el-descriptions-item>
          <el-descriptions-item label="偏差率">
            <span :class="getDeviationClass(currentAlert.deviation)">
              {{ currentAlert.deviation }}%
            </span>
          </el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusTagType(currentAlert.status)">
              {{ getStatusName(currentAlert.status) }}
            </el-tag>
          </el-descriptions-item>
        </el-descriptions>

        <!-- 详细描述 -->
        <el-divider content-position="left">预警详情</el-divider>
        <div class="detail-content">
          <h4>{{ currentAlert.description }}</h4>
          <p class="content-text">{{ currentAlert.detailContent }}</p>

          <!-- 趋势图 -->
          <div v-if="currentAlert.trendData" class="trend-chart">
            <h5>趋势分析（近30天）</h5>
            <div ref="trendChartRef" style="width: 100%; height: 300px;"></div>
          </div>

          <!-- 关联数据 -->
          <el-descriptions :column="2" border class="detail-meta">
            <el-descriptions-item label="司库账户">{{ currentAlert.treasuryAccount || '-' }}</el-descriptions-item>
            <el-descriptions-item label="资金池">{{ currentAlert.cashPool || '-' }}</el-descriptions-item>
            <el-descriptions-item label="影响金额" v-if="currentAlert.impactAmount">
              <span class="amount-text">¥{{ formatAmount(currentAlert.impactAmount) }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="建议措施">{{ currentAlert.suggestion || '-' }}</el-descriptions-item>
          </el-descriptions>
        </div>

        <!-- 历史记录 -->
        <el-divider content-position="left">历史记录</el-divider>
        <el-timeline>
          <el-timeline-item
            v-for="record in currentAlert.handleRecords"
            :key="record.id"
            :timestamp="record.time"
            placement="top"
          >
            <el-card>
              <h4>{{ record.action }}</h4>
              <p>{{ record.content }}</p>
              <p class="record-user">操作人: {{ record.operator }}</p>
            </el-card>
          </el-timeline-item>
        </el-timeline>
      </div>

      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
        <el-button
          v-if="currentAlert.status === 'pending'"
          type="primary"
          @click="handleProcessFromDetail"
        >
          立即处置
        </el-button>
      </template>
    </el-dialog>

    <!-- 处置对话框 -->
    <el-dialog
      v-model="processDialogVisible"
      title="处置司库预警"
      width="700px"
      destroy-on-close
    >
      <el-form :model="processForm" :rules="processRules" ref="processFormRef" label-width="100px">
        <el-form-item label="处置措施" prop="measures">
          <el-checkbox-group v-model="processForm.measures">
            <el-checkbox label="adjust">调整资金配置</el-checkbox>
            <el-checkbox label="transfer">资金调拨</el-checkbox>
            <el-checkbox label="notify">通知企业</el-checkbox>
            <el-checkbox label="report">上报管理层</el-checkbox>
            <el-checkbox label="review">定期跟踪</el-checkbox>
          </el-checkbox-group>
        </el-form-item>

        <el-form-item label="处置说明" prop="description">
          <el-input
            v-model="processForm.description"
            type="textarea"
            :rows="4"
            placeholder="请详细描述处置措施和计划"
          />
        </el-form-item>

        <el-form-item label="资金调拨" v-if="processForm.measures.includes('transfer')">
          <el-table :data="processForm.transfers" style="width: 100%">
            <el-table-column prop="from" label="调出账户" width="180" />
            <el-table-column prop="to" label="调入账户" width="180" />
            <el-table-column prop="amount" label="金额" width="150">
              <template #default="{ row }">
                ¥{{ formatAmount(row.amount) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="100">
              <template #default="{ $index }">
                <el-button link type="danger" size="small" @click="removeTransfer($index)">
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-button type="primary" link @click="addTransfer" style="margin-top: 10px">
            + 添加调拨记录
          </el-button>
        </el-form-item>

        <el-form-item label="完成期限" prop="deadline">
          <el-date-picker
            v-model="processForm.deadline"
            type="date"
            placeholder="选择完成期限"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="processDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleConfirmProcess">确认处置</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Refresh, Download, Search, ArrowUp, ArrowDown, Minus,
  Warning, Money, TrendCharts, DataAnalysis,
  CircleCheck, CircleClose, Clock
} from '@element-plus/icons-vue'
import * as echarts from 'echarts'

// 统计数据
const statistics = ref([
  { key: 'total', label: '预警总数', value: 0, color: '#409eff', icon: 'Warning' },
  { key: 'critical', label: '严重预警', value: 0, color: '#f56c6c', icon: 'CircleClose' },
  { key: 'processing', label: '处理中', value: 0, color: '#e6a23c', icon: 'Clock' },
  { key: 'resolved', label: '已处置', value: 0, color: '#67c23a', icon: 'CircleCheck' },
  { key: 'cashPosition', label: '资金头寸', value: 0, color: '#409eff', icon: 'Money' },
  { key: 'efficiency', label: '使用效率', value: 0, color: '#909399', icon: 'TrendCharts' }
])

// 核心指标
const metricsDate = ref(new Date().toISOString().split('T')[0])
const coreMetrics = ref([])

// 筛选条件
const filters = reactive({
  alertCategory: '',
  alertType: '',
  level: '',
  status: '',
  keyword: ''
})

// 预警类型选项
const alertTypes = ref([
  { label: '资金头寸不足', value: 'cash_insufficient' },
  { label: '资金集中度过低', value: 'concentration_low' },
  { label: '资金流向异常', value: 'flow_abnormal' },
  { label: '融资成本过高', value: 'financing_high' },
  { label: '融资期限错配', value: 'financing_mismatch' },
  { label: '资金闲置过多', value: 'funds_idle' },
  { label: '资金周转缓慢', value: 'turnover_slow' },
  { label: '账户余额异常', value: 'balance_abnormal' },
  { label: '内部借款逾期', value: 'internal_overdue' },
  { label: '资金支付异常', value: 'payment_abnormal' }
])

// 数据列表
const alerts = ref([])
const loading = ref(false)
const selectedRows = ref([])

// 分页
const pagination = reactive({
  currentPage: 1,
  pageSize: 20,
  total: 0
})

// 对话框
const detailDialogVisible = ref(false)
const processDialogVisible = ref(false)

// 当前选中的预警
const currentAlert = ref({})

// 处置表单
const processFormRef = ref()
const processForm = reactive({
  measures: [],
  description: '',
  transfers: [],
  deadline: ''
})

const processRules = {
  measures: [{ required: true, message: '请选择处置措施', trigger: 'change' }],
  description: [{ required: true, message: '请输入处置说明', trigger: 'blur' }]
}

// 同步状态
const syncing = ref(false)

// 图表引用
const trendChartRef = ref(null)
let trendChart = null

// 计算属性
const filteredAlerts = computed(() => {
  let result = alerts.value

  if (filters.alertCategory) {
    result = result.filter(item => item.alertCategory === filters.alertCategory)
  }
  if (filters.alertType) {
    result = result.filter(item => item.alertType === filters.alertType)
  }
  if (filters.level) {
    result = result.filter(item => item.level === filters.level)
  }
  if (filters.status) {
    result = result.filter(item => item.status === filters.status)
  }
  if (filters.keyword) {
    const keyword = filters.keyword.toLowerCase()
    result = result.filter(item =>
      item.enterpriseName?.toLowerCase().includes(keyword) ||
      item.description?.toLowerCase().includes(keyword)
    )
  }

  return result
})

// 初始化数据
onMounted(() => {
  loadMockData()
  loadMetricsData()
})

// 加载模拟数据
const loadMockData = () => {
  alerts.value = [
    {
      alertId: 'TRS202501010001',
      alertCategory: 'cash_position',
      alertType: 'cash_insufficient',
      enterpriseName: '某集团有限公司A',
      description: '资金头寸低于安全储备线',
      detailContent: '企业当前可动用资金5000万元，低于安全储备线8000万元，存在流动性风险。建议及时调拨资金或调整支付计划。',
      currentValue: 5000,
      thresholdValue: 8000,
      unit: '万元',
      deviation: -37.5,
      level: 'critical',
      triggerTime: '2025-01-01 09:00:00',
      status: 'pending',
      treasuryAccount: '工商银行-结算户',
      cashPool: '集团资金池',
      impactAmount: 30000000,
      suggestion: '建议从集团资金池调拨3000万元',
      trendData: generateTrendData(5000, 8000, 'down')
    },
    {
      alertId: 'TRS202501010002',
      alertCategory: 'cash_concentration',
      alertType: 'concentration_low',
      enterpriseName: '某科技有限公司B',
      description: '资金集中度低于监管要求',
      detailContent: '企业资金集中度仅为65%，低于集团要求的80%，影响集团资金整体调配效率。',
      currentValue: 65,
      thresholdValue: 80,
      unit: '%',
      deviation: -18.75,
      level: 'major',
      triggerTime: '2025-01-01 10:15:00',
      status: 'pending',
      treasuryAccount: '建设银行-专用户',
      cashPool: '集团资金池',
      suggestion: '建议及时归集资金至集团资金池',
      trendData: generateTrendData(65, 80, 'down')
    },
    {
      alertId: 'TRS202501010003',
      alertCategory: 'financing',
      alertType: 'financing_high',
      enterpriseName: '某贸易公司C',
      description: '融资成本持续上升',
      detailContent: '企业综合融资成本6.5%，较集团平均水平4.8%高出1.7个百分点，需优化融资结构。',
      currentValue: 6.5,
      thresholdValue: 5.5,
      unit: '%',
      deviation: 18.18,
      level: 'major',
      triggerTime: '2025-01-01 11:30:00',
      status: 'processing',
      treasuryAccount: '中国银行-贷款户',
      suggestion: '建议通过集团统一融资平台降低成本',
      trendData: generateTrendData(6.5, 5.5, 'up'),
      handleRecords: [
        {
          id: 1,
          action: '开始处置',
          content: '已联系企业财务部，正在制定融资优化方案',
          time: '2025-01-01 14:00:00',
          operator: '张三'
        }
      ]
    },
    {
      alertId: 'TRS202501010004',
      alertCategory: 'efficiency',
      alertType: 'funds_idle',
      enterpriseName: '某投资公司D',
      description: '资金闲置过多',
      detailContent: '企业活期存款余额2亿元，闲置率达60%，资金使用效率偏低。',
      currentValue: 60,
      thresholdValue: 30,
      unit: '%',
      deviation: 100,
      level: 'minor',
      triggerTime: '2025-01-01 13:45:00',
      status: 'pending',
      treasuryAccount: '工商银行-活期户',
      suggestion: '建议将闲置资金转入通知存款或理财产品',
      trendData: generateTrendData(60, 30, 'up')
    },
    {
      alertId: 'TRS202501010005',
      alertCategory: 'cash_flow',
      alertType: 'flow_abnormal',
      enterpriseName: '某制造企业E',
      description: '资金流向异常波动',
      detailContent: '企业近7天资金流出较历史同期增长150%，且大额支付频繁，需核实是否存在异常交易。',
      currentValue: 150,
      thresholdValue: 50,
      unit: '%',
      deviation: 200,
      level: 'critical',
      triggerTime: '2025-01-01 15:20:00',
      status: 'resolved',
      treasuryAccount: '农业银行-结算户',
      suggestion: '建议核实交易背景，防范资金风险',
      trendData: generateTrendData(150, 50, 'up'),
      handleRecords: [
        {
          id: 1,
          action: '核实确认',
          content: '经核实，大额支付为正常采购付款',
          time: '2025-01-01 16:00:00',
          operator: '李四'
        },
        {
          id: 2,
          action: '处置完成',
          content: '已确认交易合规，解除预警',
          time: '2025-01-01 17:30:00',
          operator: '王五'
        }
      ]
    }
  ]

  updateStatistics()
}

// 加载核心指标数据
const loadMetricsData = () => {
  coreMetrics.value = [
    {
      key: 'totalBalance',
      title: '资金余额',
      value: 125800,
      unit: '万元',
      threshold: '≥100000',
      max: 200000,
      level: 'normal',
      trend: 'up',
      changePercent: 5.2
    },
    {
      key: 'concentration',
      title: '资金集中度',
      value: 82.5,
      unit: '%',
      threshold: '≥80',
      max: 100,
      level: 'normal',
      trend: 'up',
      changePercent: 2.1
    },
    {
      key: 'financingCost',
      title: '综合融资成本',
      value: 4.8,
      unit: '%',
      threshold: '≤5.5',
      max: 8,
      level: 'normal',
      trend: 'down',
      changePercent: -0.3
    },
    {
      key: 'idleRate',
      title: '资金闲置率',
      value: 28.5,
      unit: '%',
      threshold: '≤30',
      max: 50,
      level: 'normal',
      trend: 'down',
      changePercent: -5.2
    },
    {
      key: 'turnoverDays',
      title: '资金周转天数',
      value: 45,
      unit: '天',
      threshold: '≤60',
      max: 90,
      level: 'warning',
      trend: 'up',
      changePercent: 12.5
    },
    {
      key: 'internalLoan',
      title: '内部借款余额',
      value: 35600,
      unit: '万元',
      threshold: '≤50000',
      max: 80000,
      level: 'normal',
      trend: 'down',
      changePercent: -8.3
    }
  ]
}

// 生成趋势数据
const generateTrendData = (current, threshold, trend) => {
  const data = []
  const days = 30
  let value = threshold * (1 + (trend === 'up' ? 0.1 : -0.1))

  for (let i = 0; i < days; i++) {
    const change = (Math.random() - 0.5) * 0.05 * threshold
    value = value + change

    if (i === days - 1) {
      value = current
    }

    data.push({
      date: `1-${i + 1}`,
      value: Math.max(0, value)
    })
  }

  return data
}

// 更新统计数据
const updateStatistics = () => {
  statistics.value[0].value = alerts.value.length
  statistics.value[1].value = alerts.value.filter(a => a.level === 'critical').length
  statistics.value[2].value = alerts.value.filter(a => a.status === 'processing').length
  statistics.value[3].value = alerts.value.filter(a => a.status === 'resolved').length

  const cashPositionAlerts = alerts.value.filter(a => a.alertCategory === 'cash_position')
  statistics.value[4].value = cashPositionAlerts.length

  const efficiencyAlerts = alerts.value.filter(a => a.alertCategory === 'efficiency')
  statistics.value[5].value = efficiencyAlerts.length

  pagination.total = alerts.value.length
}

// 辅助函数
const formatValue = (value, unit) => {
  if (!value && value !== 0) return '-'
  return `${value.toLocaleString()} ${unit || ''}`
}

const formatAmount = (amount) => {
  if (!amount) return '0'
  return amount.toLocaleString('zh-CN')
}

const formatMetricValue = (value, unit) => {
  if (!value && value !== 0) return '-'
  return `${value.toLocaleString()} ${unit || ''}`
}

const getDeviationClass = (deviation) => {
  if (deviation > 50) return 'deviation-critical'
  if (deviation > 20) return 'deviation-warning'
  if (deviation < -20) return 'deviation-good'
  return ''
}

const getCategoryName = (category) => {
  const map = {
    cash_position: '资金头寸预警',
    cash_concentration: '资金集中度预警',
    cash_flow: '资金流向预警',
    financing: '融资预警',
    efficiency: '资金使用效率预警',
    security: '资金安全预警'
  }
  return map[category] || category
}

const getCategoryTagType = (category) => {
  const map = {
    cash_position: 'danger',
    cash_concentration: 'warning',
    cash_flow: 'danger',
    financing: 'warning',
    efficiency: 'info',
    security: 'danger'
  }
  return map[category] || ''
}

const getLevelName = (level) => {
  const map = {
    critical: '严重',
    major: '重要',
    minor: '一般'
  }
  return map[level] || level
}

const getLevelTagType = (level) => {
  const map = {
    critical: 'danger',
    major: 'warning',
    minor: 'info'
  }
  return map[level] || ''
}

const getStatusName = (status) => {
  const map = {
    pending: '待处理',
    processing: '处理中',
    resolved: '已处置',
    ignored: '已忽略'
  }
  return map[status] || status
}

const getStatusTagType = (status) => {
  const map = {
    pending: 'warning',
    processing: 'primary',
    resolved: 'success',
    ignored: 'info'
  }
  return map[status] || ''
}

const getMetricTagType = (level) => {
  const map = {
    normal: 'success',
    warning: 'warning',
    critical: 'danger'
  }
  return map[level] || ''
}

const getMetricLevelText = (level) => {
  const map = {
    normal: '正常',
    warning: '预警',
    critical: '严重'
  }
  return map[level] || level
}

const getTrendIcon = (trend) => {
  const map = {
    up: ArrowUp,
    down: ArrowDown,
    stable: Minus
  }
  return map[trend] || Minus
}

const getThresholdPercent = (value, threshold, max) => {
  if (!max) return 0
  const percent = (value / max) * 100
  const thresholdPercent = (threshold / max) * 100
  return Math.max(0, Math.min(100, (percent / thresholdPercent) * 100))
}

const getThresholdColor = (value, threshold, max) => {
  const percent = getThresholdPercent(value, threshold, max)
  if (percent >= 100) return '#67c23a'
  if (percent >= 80) return '#e6a23c'
  return '#f56c6c'
}

// 事件处理
const handleRefresh = () => {
  loading.value = true
  setTimeout(() => {
    loadMockData()
    loadMetricsData()
    ElMessage.success('数据已刷新')
    loading.value = false
  }, 1000)
}

const handleSyncTreasuryData = () => {
  syncing.value = true

  setTimeout(() => {
    // 模拟同步数据
    const newAlert = {
      alertId: `TRS${Date.now()}`,
      alertCategory: 'cash_position',
      alertType: 'cash_insufficient',
      enterpriseName: '某新采公司',
      description: '资金头寸不足预警',
      detailContent: '企业资金低于安全储备线',
      currentValue: 3000,
      thresholdValue: 5000,
      unit: '万元',
      deviation: -40,
      level: 'major',
      triggerTime: new Date().toLocaleString('zh-CN'),
      status: 'pending'
    }

    alerts.value.unshift(newAlert)
    updateStatistics()

    syncing.value = false
    ElMessage.success('司库数据同步成功，发现1条新预警')
  }, 2000)
}

const handleFilter = () => {
  pagination.currentPage = 1
}

const handleSelectionChange = (selection) => {
  selectedRows.value = selection
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
}

const handleCurrentChange = (page) => {
  pagination.currentPage = page
}

const handleViewDetail = async (row) => {
  currentAlert.value = { ...row }
  detailDialogVisible.value = true

  await nextTick()

  // 初始化图表
  if (trendChartRef.value && currentAlert.value.trendData) {
    if (!trendChart) {
      trendChart = echarts.init(trendChartRef.value)
    }

    const data = currentAlert.value.trendData
    trendChart.setOption({
      tooltip: { trigger: 'axis' },
      xAxis: {
        type: 'category',
        data: data.map(d => d.date)
      },
      yAxis: {
        type: 'value',
        name: currentAlert.value.unit
      },
      series: [{
        name: '数值',
        type: 'line',
        data: data.map(d => d.value),
        smooth: true,
        markLine: {
          data: [{ yAxis: currentAlert.value.thresholdValue, name: '阈值' }]
        },
        itemStyle: { color: '#409eff' }
      }]
    })
  }
}

const handleProcess = (row) => {
  currentAlert.value = { ...row }
  processForm.measures = []
  processForm.description = ''
  processForm.transfers = []
  processForm.deadline = ''
  processDialogVisible.value = true
}

const handleProcessFromDetail = () => {
  detailDialogVisible.value = false
  processForm.measures = []
  processForm.description = ''
  processForm.transfers = []
  processForm.deadline = ''
  processDialogVisible.value = true
}

const handleConfirmProcess = () => {
  processFormRef.value.validate((valid) => {
    if (valid) {
      const index = alerts.value.findIndex(a => a.alertId === currentAlert.value.alertId)
      if (index > -1) {
        alerts.value[index].status = 'processing'

        const record = {
          id: Date.now(),
          action: '开始处置',
          content: processForm.description,
          time: new Date().toLocaleString('zh-CN'),
          operator: '当前用户'
        }

        if (!alerts.value[index].handleRecords) {
          alerts.value[index].handleRecords = []
        }
        alerts.value[index].handleRecords.unshift(record)

        updateStatistics()
      }

      ElMessage.success('处置提交成功')
      processDialogVisible.value = false
    }
  })
}

const handleIgnore = (row) => {
  ElMessageBox.confirm('确认忽略该预警吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = alerts.value.findIndex(a => a.alertId === row.alertId)
    if (index > -1) {
      alerts.value[index].status = 'ignored'
      updateStatistics()
    }
    ElMessage.success('已忽略该预警')
  }).catch(() => {})
}

const handleBatchProcess = () => {
  ElMessageBox.confirm(`确认批量处置${selectedRows.value.length}条预警吗？`, '批量处置', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    selectedRows.value.forEach(row => {
      const index = alerts.value.findIndex(a => a.alertId === row.alertId)
      if (index > -1 && alerts.value[index].status === 'pending') {
        alerts.value[index].status = 'processing'
      }
    })
    selectedRows.value = []
    updateStatistics()
    ElMessage.success('批量处置成功')
  }).catch(() => {})
}

const handleExport = () => {
  ElMessage.success('导出功能开发中')
}

const addTransfer = () => {
  processForm.transfers.push({
    from: '',
    to: '',
    amount: 0
  })
}

const removeTransfer = (index) => {
  processForm.transfers.splice(index, 1)
}
</script>

<style scoped lang="scss">
.treasury-alerts {
  padding: 20px;

  .statistics-row {
    margin-bottom: 20px;

    .stat-card {
      .stat-content {
        display: flex;
        align-items: center;
        gap: 15px;

        .stat-icon {
          width: 56px;
          height: 56px;
          border-radius: 12px;
          display: flex;
          align-items: center;
          justify-content: center;
          color: #fff;
        }

        .stat-info {
          flex: 1;

          .stat-value {
            font-size: 24px;
            font-weight: 600;
            color: #303133;
            line-height: 1.2;
          }

          .stat-label {
            font-size: 14px;
            color: #909399;
            margin-top: 4px;
          }
        }
      }
    }
  }

  .metrics-card {
    margin-bottom: 20px;

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .metric-item {
      padding: 16px;
      border-radius: 8px;
      background: #f5f7fa;
      margin-bottom: 16px;

      &.level-normal {
        border-left: 4px solid #67c23a;
      }

      &.level-warning {
        border-left: 4px solid #e6a23c;
      }

      &.level-critical {
        border-left: 4px solid #f56c6c;
      }

      .metric-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 12px;

        .metric-title {
          font-size: 14px;
          font-weight: 600;
          color: #303133;
        }
      }

      .metric-value {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 12px;

        .value {
          font-size: 24px;
          font-weight: 600;
          color: #409eff;
        }

        .trend {
          display: flex;
          align-items: center;
          gap: 4px;
          font-size: 14px;

          &.up {
            color: #f56c6c;
          }

          &.down {
            color: #67c23a;
          }

          &.stable {
            color: #909399;
          }
        }
      }

      .metric-threshold {
        font-size: 12px;
        color: #909399;
      }
    }
  }

  .main-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .filter-toolbar {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 20px;
      flex-wrap: wrap;
      gap: 15px;

      .filter-left {
        display: flex;
        gap: 10px;
        flex-wrap: wrap;
      }
    }

    .alerts-table {
      .deviation-critical {
        color: #f56c6c;
        font-weight: 600;
      }

      .deviation-warning {
        color: #e6a23c;
        font-weight: 600;
      }

      .deviation-good {
        color: #67c23a;
      }

      .amount-text {
        font-weight: 600;
        color: #f56c6c;
      }
    }

    .pagination {
      margin-top: 20px;
      display: flex;
      justify-content: flex-end;
    }
  }

  .alert-detail {
    .detail-content {
      h4 {
        font-size: 16px;
        font-weight: 600;
        margin-bottom: 12px;
        color: #303133;
      }

      .content-text {
        font-size: 14px;
        line-height: 1.8;
        color: #606266;
        margin-bottom: 16px;
      }

      .trend-chart {
        margin: 20px 0;

        h5 {
          font-size: 14px;
          color: #606266;
          margin-bottom: 12px;
        }
      }

      .detail-meta {
        margin-top: 16px;
      }
    }

    .record-user {
      font-size: 12px;
      color: #909399;
      margin-top: 8px;
    }
  }
}
</style>
