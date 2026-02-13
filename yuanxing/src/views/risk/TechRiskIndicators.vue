<template>
  <div class="tech-risk-indicators">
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

    <!-- 指标分类切换 -->
    <el-card shadow="hover" class="category-tabs-card">
      <el-radio-group v-model="activeCategory" @change="handleCategoryChange">
        <el-radio-button label="all">全部指标 (32)</el-radio-button>
        <el-radio-button label="security">信息安全 (8)</el-radio-button>
        <el-radio-button label="availability">系统可用性 (6)</el-radio-button>
        <el-radio-button label="data">数据保护 (5)</el-radio-button>
        <el-radio-button label="compliance">合规管理 (5)</el-radio-button>
        <el-radio-button label="project">项目管理 (4)</el-radio-button>
        <el-radio-button label="operations">运维管理 (4)</el-radio-button>
      </el-radio-group>
    </el-card>

    <!-- 指标列表 -->
    <el-card shadow="hover" class="indicators-card">
      <template #header>
        <div class="card-header">
          <span>信息科技风险指标 - {{ getCategoryName(activeCategory) }}</span>
          <div class="header-actions">
            <el-date-picker
              v-model="reportDate"
              type="month"
              placeholder="报告月份"
              format="YYYY年MM月"
              value-format="YYYY-MM"
              @change="loadIndicatorData"
            />
            <el-button @click="handleRefresh" :icon="Refresh">刷新</el-button>
            <el-button type="primary" @click="handleExport" :icon="Download">导出报告</el-button>
          </div>
        </div>
      </template>

      <!-- 筛选工具栏 -->
      <div class="filter-toolbar">
        <div class="filter-left">
          <el-select v-model="filters.level" placeholder="风险等级" clearable style="width: 120px" @change="handleFilter">
            <el-option label="全部等级" value="" />
            <el-option label="高风险" value="high" />
            <el-option label="中风险" value="medium" />
            <el-option label="低风险" value="low" />
          </el-select>

          <el-select v-model="filters.trend" placeholder="趋势" clearable style="width: 120px" @change="handleFilter">
            <el-option label="全部趋势" value="" />
            <el-option label="上升" value="up" />
            <el-option label="下降" value="down" />
            <el-option label="平稳" value="stable" />
          </el-select>

          <el-input
            v-model="filters.keyword"
            placeholder="搜索指标名称"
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
          <el-button type="primary" @click="handleBatchAssess" :disabled="selectedRows.length === 0">
            批量评估 ({{ selectedRows.length }})
          </el-button>
        </div>
      </div>

      <!-- 数据表格 -->
      <el-table
        :data="filteredIndicators"
        stripe
        v-loading="loading"
        @selection-change="handleSelectionChange"
        class="indicators-table"
      >
        <el-table-column type="selection" width="55" />

        <el-table-column prop="code" label="指标编号" width="100" fixed="left" />

        <el-table-column prop="name" label="指标名称" width="200" fixed="left" show-overflow-tooltip>
          <template #default="{ row }">
            <el-link type="primary" @click="handleViewDetail(row)">{{ row.name }}</el-link>
          </template>
        </el-table-column>

        <el-table-column prop="category" label="分类" width="120">
          <template #default="{ row }">
            <el-tag :type="getCategoryTagType(row.category)" effect="plain">
              {{ getCategoryName(row.category) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="currentValue" label="当前值" width="120" align="right">
          <template #default="{ row }">
            <span :class="getValueClass(row.currentValue, row.threshold)">
              {{ formatValue(row.currentValue, row.unit) }}
            </span>
          </template>
        </el-table-column>

        <el-table-column prop="threshold" label="阈值" width="120" align="right">
          <template #default="{ row }">
            {{ formatValue(row.threshold, row.unit) }}
          </template>
        </el-table-column>

        <el-table-column prop="completion" label="完成率" width="120" align="center">
          <template #default="{ row }">
            <el-progress
              :percentage="row.completion"
              :color="getCompletionColor(row.completion)"
              :stroke-width="6"
            />
          </template>
        </el-table-column>

        <el-table-column prop="level" label="风险等级" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getLevelTagType(row.level)" effect="dark">
              {{ getLevelName(row.level) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="trend" label="趋势" width="80" align="center">
          <template #default="{ row }">
            <el-icon :size="20" :class="getTrendClass(row.trend)">
              <component :is="getTrendIcon(row.trend)" />
            </el-icon>
          </template>
        </el-table-column>

        <el-table-column prop="score" label="评分" width="80" align="center">
          <template #default="{ row }">
            <span :class="getScoreClass(row.score)">{{ row.score }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="responsible" label="责任人" width="100" show-overflow-tooltip />

        <el-table-column prop="dueDate" label="截止日期" width="120" />

        <el-table-column label="操作" fixed="right" width="200">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleViewDetail(row)">
              详情
            </el-button>
            <el-button link type="primary" size="small" @click="handleAssess(row)">
              评估
            </el-button>
            <el-button link type="primary" size="small" @click="handleHistory(row)">
              历史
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
      :title="`指标详情 - ${currentIndicator.name}`"
      width="900px"
      destroy-on-close
    >
      <div v-if="currentIndicator.code" class="indicator-detail">
        <!-- 基本信息 -->
        <el-descriptions title="基本信息" :column="2" border>
          <el-descriptions-item label="指标编号">{{ currentIndicator.code }}</el-descriptions-item>
          <el-descriptions-item label="指标分类">
            <el-tag :type="getCategoryTagType(currentIndicator.category)" effect="plain">
              {{ getCategoryName(currentIndicator.category) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="指标名称" :span="2">{{ currentIndicator.name }}</el-descriptions-item>
          <el-descriptions-item label="当前值">
            <span :class="getValueClass(currentIndicator.currentValue, currentIndicator.threshold)">
              {{ formatValue(currentIndicator.currentValue, currentIndicator.unit) }}
            </span>
          </el-descriptions-item>
          <el-descriptions-item label="阈值">
            {{ formatValue(currentIndicator.threshold, currentIndicator.unit) }}
          </el-descriptions-item>
          <el-descriptions-item label="完成率" :span="2">
            <el-progress
              :percentage="currentIndicator.completion"
              :color="getCompletionColor(currentIndicator.completion)"
            />
          </el-descriptions-item>
          <el-descriptions-item label="风险等级">
            <el-tag :type="getLevelTagType(currentIndicator.level)" effect="dark">
              {{ getLevelName(currentIndicator.level) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="评分">
            <span :class="getScoreClass(currentIndicator.score)">{{ currentIndicator.score }}分</span>
          </el-descriptions-item>
          <el-descriptions-item label="责任人">{{ currentIndicator.responsible || '-' }}</el-descriptions-item>
          <el-descriptions-item label="截止日期">{{ currentIndicator.dueDate || '-' }}</el-descriptions-item>
        </el-descriptions>

        <!-- 指标说明 -->
        <el-divider content-position="left">指标说明</el-divider>
        <div class="detail-content">
          <p><strong>定义：</strong>{{ currentIndicator.definition }}</p>
          <p><strong>计算方法：</strong>{{ currentIndicator.calculation }}</p>
          <p><strong>标准依据：</strong>{{ currentIndicator.standard }}</p>
        </div>

        <!-- 趋势分析 -->
        <el-divider content-position="left">趋势分析（近12个月）</el-divider>
        <div ref="trendChartRef" style="width: 100%; height: 300px;"></div>

        <!-- 改进措施 -->
        <el-divider content-position="left">改进措施</el-divider>
        <div class="improvement-actions">
          <h4>建议措施：</h4>
          <ul>
            <li v-for="(action, index) in currentIndicator.improvements" :key="index">
              {{ action }}
            </li>
          </ul>
        </div>
      </div>

      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="handleAssessFromDetail">
          立即评估
        </el-button>
      </template>
    </el-dialog>

    <!-- 评估对话框 -->
    <el-dialog
      v-model="assessDialogVisible"
      title="指标评估"
      width="700px"
      destroy-on-close
    >
      <el-form :model="assessForm" :rules="assessRules" ref="assessFormRef" label-width="100px">
        <el-form-item label="评估日期" prop="assessDate">
          <el-date-picker
            v-model="assessForm.assessDate"
            type="date"
            placeholder="选择日期"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="指标值" prop="value">
          <el-input-number
            v-model="assessForm.value"
            :precision="2"
            :step="0.01"
            style="width: 200px"
          />
          <span style="margin-left: 10px">{{ currentIndicator.unit || '' }}</span>
        </el-form-item>

        <el-form-item label="完成率" prop="completion">
          <el-slider
            v-model="assessForm.completion"
            :step="5"
            :marks="{ 0: '0%', 50: '50%', 100: '100%' }"
          />
        </el-form-item>

        <el-form-item label="风险等级" prop="level">
          <el-radio-group v-model="assessForm.level">
            <el-radio label="high">高风险</el-radio>
            <el-radio label="medium">中风险</el-radio>
            <el-radio label="low">低风险</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="评分" prop="score">
          <el-input-number
            v-model="assessForm.score"
            :min="0"
            :max="100"
            :step="1"
            style="width: 200px"
          />
          <span style="margin-left: 10px">分</span>
        </el-form-item>

        <el-form-item label="评估说明" prop="comment">
          <el-input
            v-model="assessForm.comment"
            type="textarea"
            :rows="4"
            placeholder="请输入评估说明"
          />
        </el-form-item>

        <el-form-item label="改进措施" prop="actions">
          <el-input
            v-model="assessForm.actions"
            type="textarea"
            :rows="3"
            placeholder="请输入改进措施"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="assessDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleConfirmAssess">确认评估</el-button>
      </template>
    </el-dialog>

    <!-- 历史记录对话框 -->
    <el-dialog
      v-model="historyDialogVisible"
      title="指标历史记录"
      width="1000px"
      destroy-on-close
    >
      <el-table :data="historyData" stripe>
        <el-table-column prop="assessDate" label="评估日期" width="120" />
        <el-table-column prop="value" label="指标值" width="120" align="right">
          <template #default="{ row }">
            {{ formatValue(row.value, row.unit) }}
          </template>
        </el-table-column>
        <el-table-column prop="completion" label="完成率" width="120" align="center">
          <template #default="{ row }">
            {{ row.completion }}%
          </template>
        </el-table-column>
        <el-table-column prop="level" label="风险等级" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getLevelTagType(row.level)" effect="dark">
              {{ getLevelName(row.level) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="score" label="评分" width="80" align="center" />
        <el-table-column prop="comment" label="评估说明" min-width="250" show-overflow-tooltip />
        <el-table-column prop="assessor" label="评估人" width="100" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import {
  Refresh, Download, Search, ArrowUp, ArrowDown, Minus,
  Warning, Lock, Monitor, DataAnalysis, Check, Clock,
  TrendCharts, CircleCheck, CircleClose
} from '@element-plus/icons-vue'
import * as echarts from 'echarts'

// 统计数据
const statistics = ref([
  { key: 'total', label: '指标总数', value: 32, color: '#409eff', icon: 'DataAnalysis' },
  { key: 'high', label: '高风险', value: 0, color: '#f56c6c', icon: 'CircleClose' },
  { key: 'medium', label: '中风险', value: 0, color: '#e6a23c', icon: 'Warning' },
  { key: 'low', label: '低风险', value: 0, color: '#67c23a', icon: 'CircleCheck' },
  { key: 'avgScore', label: '平均评分', value: 0, color: '#909399', icon: 'TrendCharts' },
  { key: 'completion', label: '平均完成率', value: 0, color: '#409eff', icon: 'Check' }
])

// 当前激活的分类
const activeCategory = ref('all')
const reportDate = ref(new Date().toISOString().slice(0, 7))

// 筛选条件
const filters = reactive({
  level: '',
  trend: '',
  keyword: ''
})

// 指标数据列表
const indicators = ref([])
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
const assessDialogVisible = ref(false)
const historyDialogVisible = ref(false)

// 当前选中的指标
const currentIndicator = ref({})

// 评估表单
const assessFormRef = ref()
const assessForm = reactive({
  assessDate: new Date().toISOString().split('T')[0],
  value: 0,
  completion: 80,
  level: 'medium',
  score: 80,
  comment: '',
  actions: ''
})

const assessRules = {
  value: [{ required: true, message: '请输入指标值', trigger: 'blur' }],
  level: [{ required: true, message: '请选择风险等级', trigger: 'change' }],
  score: [{ required: true, message: '请输入评分', trigger: 'blur' }]
}

// 历史数据
const historyData = ref([])

// 图表引用
const trendChartRef = ref(null)
let trendChart = null

// 计算属性
const filteredIndicators = computed(() => {
  let result = indicators.value

  if (activeCategory.value !== 'all') {
    result = result.filter(item => item.category === activeCategory.value)
  }
  if (filters.level) {
    result = result.filter(item => item.level === filters.level)
  }
  if (filters.trend) {
    result = result.filter(item => item.trend === filters.trend)
  }
  if (filters.keyword) {
    const keyword = filters.keyword.toLowerCase()
    result = result.filter(item =>
      item.name?.toLowerCase().includes(keyword) ||
      item.code?.toLowerCase().includes(keyword)
    )
  }

  return result
})

// 初始化数据
onMounted(() => {
  loadIndicatorData()
})

// 加载指标数据
const loadIndicatorData = () => {
  indicators.value = getAllIndicators()
  updateStatistics()
}

// 获取所有32个指标
const getAllIndicators = () => {
  return [
    // 信息安全（8个）
    {
      code: 'SEC001',
      name: '信息安全事故率',
      category: 'security',
      currentValue: 0.5,
      threshold: 1,
      unit: '次/百万元',
      completion: 95,
      level: 'low',
      trend: 'down',
      score: 95,
      responsible: '安全部-张三',
      dueDate: '2025-03-31',
      definition: '每百万元IT资产发生的信息安全事故次数',
      calculation: '事故次数 / IT资产总额(百万元)',
      standard: 'ISO27001、等保2.0',
      improvements: [
        '加强安全培训和意识教育',
        '完善安全防护体系',
        '定期进行安全检查和渗透测试'
      ],
      trendData: generateTrendData('SEC001')
    },
    {
      code: 'SEC002',
      name: '病毒感染率',
      category: 'security',
      currentValue: 2.1,
      threshold: 5,
      unit: '%',
      completion: 90,
      level: 'low',
      trend: 'down',
      score: 90,
      responsible: '安全部-李四',
      dueDate: '2025-03-31',
      definition: '感染病毒的终端设备占比',
      calculation: '感染终端数 / 总终端数 × 100%',
      standard: '等保2.0',
      improvements: [
        '部署终端安全管理系统',
        '定期更新病毒库',
        '加强USB等外设管理'
      ],
      trendData: generateTrendData('SEC002')
    },
    {
      code: 'SEC003',
      name: '漏洞修复及时率',
      category: 'security',
      currentValue: 85,
      threshold: 90,
      unit: '%',
      completion: 85,
      level: 'medium',
      trend: 'up',
      score: 82,
      responsible: '安全部-王五',
      dueDate: '2025-03-31',
      definition: '高危漏洞在规定时间内完成修复的比例',
      calculation: '及时修复的漏洞数 / 发现的漏洞总数 × 100%',
      standard: '等保2.0',
      improvements: [
        '建立漏洞管理流程',
        '引入漏洞管理工具',
        '加强漏洞通报机制'
      ],
      trendData: generateTrendData('SEC003')
    },
    {
      code: 'SEC004',
      name: '安全策略合规率',
      category: 'security',
      currentValue: 88,
      threshold: 95,
      unit: '%',
      completion: 88,
      level: 'medium',
      trend: 'stable',
      score: 85,
      responsible: '安全部-赵六',
      dueDate: '2025-03-31',
      definition: '符合安全策略要求的系统比例',
      calculation: '合规系统数 / 总系统数 × 100%',
      standard: 'ISO27001',
      improvements: [
        '完善安全策略体系',
        '加强安全审计',
        '定期开展合规检查'
      ],
      trendData: generateTrendData('SEC004')
    },
    {
      code: 'SEC005',
      name: '安全培训覆盖率',
      category: 'security',
      currentValue: 92,
      threshold: 100,
      unit: '%',
      completion: 92,
      level: 'low',
      trend: 'up',
      score: 88,
      responsible: '人力部-钱七',
      dueDate: '2025-03-31',
      definition: '完成安全培训的员工比例',
      calculation: '培训人数 / 总员工数 × 100%',
      standard: '等保2.0',
      improvements: [
        '制定年度培训计划',
        '丰富培训内容和形式',
        '建立培训考核机制'
      ],
      trendData: generateTrendData('SEC005')
    },
    {
      code: 'SEC006',
      name: '异常事件响应时间',
      category: 'security',
      currentValue: 25,
      threshold: 30,
      unit: '分钟',
      completion: 95,
      level: 'low',
      trend: 'down',
      score: 92,
      responsible: '安全部-孙八',
      dueDate: '2025-03-31',
      definition: '从发现安全事件到开始处置的平均时间',
      calculation: 'Σ响应时间 / 事件总数',
      standard: 'ISO27001',
      improvements: [
        '建立7×24小时监控体系',
        '优化事件响应流程',
        '引入自动化响应工具'
      ],
      trendData: generateTrendData('SEC006')
    },
    {
      code: 'SEC007',
      name: '密码策略符合率',
      category: 'security',
      currentValue: 95,
      threshold: 100,
      unit: '%',
      completion: 95,
      level: 'low',
      trend: 'up',
      score: 93,
      responsible: '安全部-周九',
      dueDate: '2025-03-31',
      definition: '符合复杂度要求的密码账户比例',
      calculation: '合规账户数 / 总账户数 × 100%',
      standard: '等保2.0',
      improvements: [
        '强制密码复杂度策略',
        '定期强制密码更换',
        '部署多因素认证'
      ],
      trendData: generateTrendData('SEC007')
    },
    {
      code: 'SEC008',
      name: '权限审计完成率',
      category: 'security',
      currentValue: 78,
      threshold: 100,
      unit: '%',
      completion: 78,
      level: 'medium',
      trend: 'stable',
      score: 78,
      responsible: '安全部-吴十',
      dueDate: '2025-03-31',
      definition: '按计划完成权限审计的系统比例',
      calculation: '已审计系统数 / 计划审计系统数 × 100%',
      standard: 'ISO27001',
      improvements: [
        '制定权限审计计划',
        '建立权限定期审查机制',
        '加强权限变更管理'
      ],
      trendData: generateTrendData('SEC008')
    },

    // 系统可用性（6个）
    {
      code: 'AVL001',
      name: '核心系统可用率',
      category: 'availability',
      currentValue: 99.8,
      threshold: 99.5,
      unit: '%',
      completion: 100,
      level: 'low',
      trend: 'stable',
      score: 98,
      responsible: '运维部-郑十一',
      dueDate: '2025-03-31',
      definition: '核心系统正常运行时间占比',
      calculation: '(总时间 - 故障时间) / 总时间 × 100%',
      standard: 'SLA承诺',
      improvements: [
        '加强系统监控',
        '完善容灾备份',
        '优化故障应急流程'
      ],
      trendData: generateTrendData('AVL001')
    },
    {
      code: 'AVL002',
      name: '平均故障间隔时间',
      category: 'availability',
      currentValue: 720,
      threshold: 720,
      unit: '小时',
      completion: 100,
      level: 'low',
      trend: 'up',
      score: 95,
      responsible: '运维部-王十二',
      dueDate: '2025-03-31',
      definition: '系统两次故障之间的平均时间',
      calculation: '总运行时间 / 故障次数',
      standard: 'ITIL',
      improvements: [
        '提高系统稳定性',
        '加强预防性维护',
        '优化架构设计'
      ],
      trendData: generateTrendData('AVL002')
    },
    {
      code: 'AVL003',
      name: '平均恢复时间',
      category: 'availability',
      currentValue: 1.5,
      threshold: 2,
      unit: '小时',
      completion: 100,
      level: 'low',
      trend: 'down',
      score: 94,
      responsible: '运维部-冯十三',
      dueDate: '2025-03-31',
      definition: '从故障发生到恢复正常的平均时间',
      calculation: 'Σ恢复时间 / 故障次数',
      standard: 'ITIL',
      improvements: [
        '完善应急预案',
        '加强应急演练',
        '引入快速恢复技术'
      ],
      trendData: generateTrendData('AVL003')
    },
    {
      code: 'AVL004',
      name: '计划内维护按时完成率',
      category: 'availability',
      currentValue: 92,
      threshold: 95,
      unit: '%',
      completion: 92,
      level: 'medium',
      trend: 'stable',
      score: 88,
      responsible: '运维部-陈十四',
      dueDate: '2025-03-31',
      definition: '按计划完成的维护任务比例',
      calculation: '按时完成数 / 计划总数 × 100%',
      standard: 'ITIL',
      improvements: [
        '优化维护计划',
        '加强维护过程管理',
        '提升维护技能'
      ],
      trendData: generateTrendData('AVL004')
    },
    {
      code: 'AVL005',
      name: '容量预警触发次数',
      category: 'availability',
      currentValue: 3,
      threshold: 5,
      unit: '次/月',
      completion: 90,
      level: 'low',
      trend: 'down',
      score: 90,
      responsible: '运维部-褚十五',
      dueDate: '2025-03-31',
      definition: '每月因容量不足触发预警的次数',
      calculation: '统计当月容量预警次数',
      standard: 'ITIL',
      improvements: [
        '加强容量规划',
        '优化资源使用',
        '建立容量预测模型'
      ],
      trendData: generateTrendData('AVL005')
    },
    {
      code: 'AVL006',
      name: '灾难恢复演练完成率',
      category: 'availability',
      currentValue: 80,
      threshold: 100,
      unit: '%',
      completion: 80,
      level: 'medium',
      trend: 'up',
      score: 82,
      responsible: '运维部-卫十六',
      dueDate: '2025-03-31',
      definition: '按计划完成灾备演练的系统比例',
      calculation: '已演练系统数 / 计划演练系统数 × 100%',
      standard: 'BCP/DRP',
      improvements: [
        '制定年度演练计划',
        '完善灾备预案',
        '加强演练效果评估'
      ],
      trendData: generateTrendData('AVL006')
    },

    // 数据保护（5个）
    {
      code: 'DAT001',
      name: '数据备份成功率',
      category: 'data',
      currentValue: 98,
      threshold: 99,
      unit: '%',
      completion: 98,
      level: 'medium',
      trend: 'stable',
      score: 86,
      responsible: '数据部-蒋十七',
      dueDate: '2025-03-31',
      definition: '数据备份任务成功执行的比例',
      calculation: '成功备份次数 / 总备份次数 × 100%',
      standard: '数据安全法',
      improvements: [
        '优化备份策略',
        '加强备份监控',
        '完善备份基础设施'
      ],
      trendData: generateTrendData('DAT001')
    },
    {
      code: 'DAT002',
      name: '敏感数据加密率',
      category: 'data',
      currentValue: 90,
      threshold: 100,
      unit: '%',
      completion: 90,
      level: 'medium',
      trend: 'up',
      score: 87,
      responsible: '数据部-沈十八',
      dueDate: '2025-03-31',
      definition: '已加密的敏感数据占比',
      calculation: '已加密数据量 / 敏感数据总量 × 100%',
      standard: '数据安全法、等保2.0',
      improvements: [
        '全面识别敏感数据',
        '部署加密工具',
        '建立加密管理流程'
      ],
      trendData: generateTrendData('DAT002')
    },
    {
      code: 'DAT003',
      name: '数据恢复验证通过率',
      category: 'data',
      currentValue: 85,
      threshold: 90,
      unit: '%',
      completion: 85,
      level: 'medium',
      trend: 'stable',
      score: 84,
      responsible: '数据部-韩十九',
      dueDate: '2025-03-31',
      definition: '备份恢复测试成功的比例',
      calculation: '恢复成功次数 / 测试总次数 × 100%',
      standard: 'BCP/DRP',
      improvements: [
        '定期开展恢复测试',
        '优化恢复流程',
        '加强恢复演练'
      ],
      trendData: generateTrendData('DAT003')
    },
    {
      code: 'DAT004',
      name: '数据访问审计覆盖率',
      category: 'data',
      currentValue: 75,
      threshold: 100,
      unit: '%',
      completion: 75,
      level: 'medium',
      trend: 'up',
      score: 80,
      responsible: '数据部-杨二十',
      dueDate: '2025-03-31',
      definition: '已部署审计的数据资源比例',
      calculation: '已审计资源数 / 总数据资源数 × 100%',
      standard: '数据安全法',
      improvements: [
        '完善审计策略',
        '部署审计工具',
        '加强日志分析'
      ],
      trendData: generateTrendData('DAT004')
    },
    {
      code: 'DAT005',
      name: '数据质量得分',
      category: 'data',
      currentValue: 82,
      threshold: 85,
      unit: '分',
      completion: 82,
      level: 'medium',
      trend: 'stable',
      score: 82,
      responsible: '数据部-朱二一',
      dueDate: '2025-03-31',
      definition: '数据完整性、准确性、及时性的综合评分',
      calculation: '综合评估得分',
      standard: '数据质量管理规范',
      improvements: [
        '建立数据质量标准',
        '加强数据校验',
        '完善数据治理体系'
      ],
      trendData: generateTrendData('DAT005')
    },

    // 合规管理（5个）
    {
      code: 'CMP001',
      name: '等保合规率',
      category: 'compliance',
      currentValue: 88,
      threshold: 100,
      unit: '%',
      completion: 88,
      level: 'medium',
      trend: 'up',
      score: 85,
      responsible: '合规部-秦二二',
      dueDate: '2025-03-31',
      definition: '符合等保要求的系统比例',
      calculation: '合规系统数 / 总系统数 × 100%',
      standard: '等保2.0',
      improvements: [
        '推进等保测评工作',
        '落实整改要求',
        '建立长效机制'
      ],
      trendData: generateTrendData('CMP001')
    },
    {
      code: 'CMP002',
      name: '软件正版化率',
      category: 'compliance',
      currentValue: 95,
      threshold: 100,
      unit: '%',
      completion: 95,
      level: 'low',
      trend: 'up',
      score: 92,
      responsible: '合规部-尤二三',
      dueDate: '2025-03-31',
      definition: '使用正版软件的终端比例',
      calculation: '正版终端数 / 总终端数 × 100%',
      standard: '知识产权法',
      improvements: [
        '建立软件资产管理制度',
        '加强软件采购管理',
        '开展正版化检查'
      ],
      trendData: generateTrendData('CMP002')
    },
    {
      code: 'CMP003',
      name: '个人信息保护合规率',
      category: 'compliance',
      currentValue: 82,
      threshold: 90,
      unit: '%',
      completion: 82,
      level: 'medium',
      trend: 'up',
      score: 83,
      responsible: '合规部-许二四',
      dueDate: '2025-03-31',
      definition: '符合个保法要求的应用系统比例',
      calculation: '合规系统数 / 总系统数 × 100%',
      standard: '个人信息保护法',
      improvements: [
        '开展个人信息影响评估',
        '完善隐私政策',
        '加强个人信息保护技术措施'
      ],
      trendData: generateTrendData('CMP003')
    },
    {
      code: 'CMP004',
      name: '监管要求完成率',
      category: 'compliance',
      currentValue: 90,
      threshold: 100,
      unit: '%',
      completion: 90,
      level: 'low',
      trend: 'stable',
      score: 88,
      responsible: '合规部-何二五',
      dueDate: '2025-03-31',
      definition: '按期完成的监管要求比例',
      calculation: '按时完成数 / 监管要求数 × 100%',
      standard: '银监会、证监会等监管要求',
      improvements: [
        '建立监管要求跟踪机制',
        '加强部门协同',
        '完善监管报告流程'
      ],
      trendData: generateTrendData('CMP004')
    },
    {
      code: 'CMP005',
      name: 'IT审计发现问题整改率',
      category: 'compliance',
      currentValue: 78,
      threshold: 90,
      unit: '%',
      completion: 78,
      level: 'medium',
      trend: 'up',
      score: 80,
      responsible: '合规部-吕二六',
      dueDate: '2025-03-31',
      definition: '已整改的审计问题比例',
      calculation: '已整改问题数 / 发现问题总数 × 100%',
      standard: '内部审计规范',
      improvements: [
        '建立问题整改台账',
        '加强整改跟踪',
        '完善整改考核'
      ],
      trendData: generateTrendData('CMP005')
    },

    // 项目管理（4个）
    {
      code: 'PRJ001',
      name: '项目按时交付率',
      category: 'project',
      currentValue: 82,
      threshold: 90,
      unit: '%',
      completion: 82,
      level: 'medium',
      trend: 'stable',
      score: 84,
      responsible: '项目部-施二七',
      dueDate: '2025-03-31',
      definition: '按计划时间交付的项目比例',
      calculation: '按时交付项目数 / 总项目数 × 100%',
      standard: '项目管理规范',
      improvements: [
        '加强项目计划管理',
        '优化资源配置',
        '强化项目监控'
      ],
      trendData: generateTrendData('PRJ001')
    },
    {
      code: 'PRJ002',
      name: '项目预算执行偏差率',
      category: 'project',
      currentValue: 12,
      threshold: 10,
      unit: '%',
      completion: 88,
      level: 'medium',
      trend: 'down',
      score: 86,
      responsible: '项目部-张二八',
      dueDate: '2025-03-31',
      definition: '项目实际支出与预算的偏差程度',
      calculation: '|实际支出 - 预算| / 预算 × 100%',
      standard: '财务管理规范',
      improvements: [
        '细化预算编制',
        '加强预算控制',
        '建立预算调整机制'
      ],
      trendData: generateTrendData('PRJ002')
    },
    {
      code: 'PRJ003',
      name: '项目质量合格率',
      category: 'project',
      currentValue: 88,
      threshold: 95,
      unit: '%',
      completion: 88,
      level: 'medium',
      trend: 'up',
      score: 85,
      responsible: '项目部-孔二九',
      dueDate: '2025-03-31',
      definition: '验收合格的项目交付物比例',
      calculation: '合格交付物数 / 总交付物数 × 100%',
      standard: '质量管理规范',
      improvements: [
        '加强质量管控',
        '完善测试流程',
        '建立质量标准'
      ],
      trendData: generateTrendData('PRJ003')
    },
    {
      code: 'PRJ004',
      name: '项目需求变更率',
      category: 'project',
      currentValue: 18,
      threshold: 20,
      unit: '%',
      completion: 90,
      level: 'low',
      trend: 'down',
      score: 89,
      responsible: '项目部-曹三十',
      dueDate: '2025-03-31',
      definition: '项目执行过程中需求变更的比例',
      calculation: '变更需求数 / 初始需求数 × 100%',
      standard: '项目管理规范',
      improvements: [
        '加强需求分析',
        '完善需求评审',
        '建立变更控制流程'
      ],
      trendData: generateTrendData('PRJ004')
    },

    // 运维管理（4个）
    {
      code: 'OPS001',
      name: '用户满意度',
      category: 'operations',
      currentValue: 85,
      threshold: 90,
      unit: '分',
      completion: 85,
      level: 'medium',
      trend: 'up',
      score: 85,
      responsible: '运维部-严三一',
      dueDate: '2025-03-31',
      definition: 'IT服务用户满意度调查评分',
      calculation: '满意度问卷平均分',
      standard: 'ITIL',
      improvements: [
        '提升服务响应速度',
        '加强服务沟通',
        '优化服务流程'
      ],
      trendData: generateTrendData('OPS001')
    },
    {
      code: 'OPS002',
      name: '服务请求按时处理率',
      category: 'operations',
      currentValue: 92,
      threshold: 95,
      unit: '%',
      completion: 92,
      level: 'low',
      trend: 'stable',
      score: 91,
      responsible: '运维部-华三二',
      dueDate: '2025-03-31',
      definition: '在SLA时间内处理完成的服务请求比例',
      calculation: '按时处理数 / 总请求数 × 100%',
      standard: 'ITIL',
      improvements: [
        '优化服务流程',
        '提升处理效率',
        '加强SLA管理'
      ],
      trendData: generateTrendData('OPS002')
    },
    {
      code: 'OPS003',
      name: '自动化运维覆盖率',
      category: 'operations',
      currentValue: 65,
      threshold: 80,
      unit: '%',
      completion: 65,
      level: 'medium',
      trend: 'up',
      score: 80,
      responsible: '运维部-金三三',
      dueDate: '2025-03-31',
      definition: '实现自动化运维的日常任务比例',
      calculation: '自动化任务数 / 总任务数 × 100%',
      standard: 'ITIL',
      improvements: [
        '推广运维自动化工具',
        '开发自动化脚本',
        '建设自动化平台'
      ],
      trendData: generateTrendData('OPS003')
    },
    {
      code: 'OPS004',
      name: '知识库文档完整率',
      category: 'operations',
      currentValue: 78,
      threshold: 90,
      unit: '%',
      completion: 78,
      level: 'medium',
      trend: 'up',
      score: 81,
      responsible: '运维部-魏三四',
      dueDate: '2025-03-31',
      definition: '已建立知识库文档的系统比例',
      calculation: '有文档的系统数 / 总系统数 × 100%',
      standard: 'ITIL',
      improvements: [
        '完善知识库建设',
        '加强文档管理',
        '建立知识共享机制'
      ],
      trendData: generateTrendData('OPS004')
    }
  ]
}

// 生成趋势数据
const generateTrendData = (code) => {
  const data = []
  const months = ['2024-04', '2024-05', '2024-06', '2024-07', '2024-08', '2024-09',
                  '2024-10', '2024-11', '2024-12', '2025-01', '2025-02', '2025-03']

  for (let i = 0; i < 12; i++) {
    data.push({
      date: months[i],
      value: 75 + Math.random() * 20
    })
  }

  return data
}

// 更新统计数据
const updateStatistics = () => {
  const allIndicators = indicators.value

  statistics.value[1].value = allIndicators.filter(i => i.level === 'high').length
  statistics.value[2].value = allIndicators.filter(i => i.level === 'medium').length
  statistics.value[3].value = allIndicators.filter(i => i.level === 'low').length

  const avgScore = allIndicators.reduce((sum, i) => sum + i.score, 0) / allIndicators.length
  statistics.value[4].value = avgScore.toFixed(1)

  const avgCompletion = allIndicators.reduce((sum, i) => sum + i.completion, 0) / allIndicators.length
  statistics.value[5].value = avgCompletion.toFixed(1)

  pagination.total = filteredIndicators.value.length
}

// 辅助函数
const formatValue = (value, unit) => {
  if (!value && value !== 0) return '-'
  if (unit === '%') return `${value}%`
  if (unit === '分') return `${value}分`
  return value
}

const getCategoryName = (category) => {
  const map = {
    all: '全部指标',
    security: '信息安全',
    availability: '系统可用性',
    data: '数据保护',
    compliance: '合规管理',
    project: '项目管理',
    operations: '运维管理'
  }
  return map[category] || category
}

const getCategoryTagType = (category) => {
  const map = {
    security: 'danger',
    availability: 'warning',
    data: 'success',
    compliance: 'primary',
    project: 'info',
    operations: ''
  }
  return map[category] || ''
}

const getLevelName = (level) => {
  const map = {
    high: '高',
    medium: '中',
    low: '低'
  }
  return map[level] || level
}

const getLevelTagType = (level) => {
  const map = {
    high: 'danger',
    medium: 'warning',
    low: 'success'
  }
  return map[level] || ''
}

const getTrendIcon = (trend) => {
  const map = {
    up: ArrowUp,
    down: ArrowDown,
    stable: Minus
  }
  return map[trend] || Minus
}

const getTrendClass = (trend) => {
  const map = {
    up: 'trend-up',
    down: 'trend-down',
    stable: 'trend-stable'
  }
  return map[trend] || ''
}

const getCompletionColor = (completion) => {
  if (completion >= 90) return '#67c23a'
  if (completion >= 80) return '#e6a23c'
  return '#f56c6c'
}

const getValueClass = (current, threshold) => {
  if (!threshold) return ''
  if (current > threshold) return 'value-warning'
  return ''
}

const getScoreClass = (score) => {
  if (score >= 90) return 'score-excellent'
  if (score >= 80) return 'score-good'
  if (score >= 60) return 'score-fair'
  return 'score-poor'
}

// 事件处理
const handleRefresh = () => {
  loading.value = true
  setTimeout(() => {
    loadIndicatorData()
    ElMessage.success('数据已刷新')
    loading.value = false
  }, 1000)
}

const handleCategoryChange = () => {
  pagination.currentPage = 1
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
  currentIndicator.value = { ...row }
  detailDialogVisible.value = true

  await nextTick()

  // 初始化图表
  if (trendChartRef.value && currentIndicator.value.trendData) {
    if (!trendChart) {
      trendChart = echarts.init(trendChartRef.value)
    }

    const data = currentIndicator.value.trendData
    trendChart.setOption({
      tooltip: { trigger: 'axis' },
      xAxis: {
        type: 'category',
        data: data.map(d => d.date)
      },
      yAxis: {
        type: 'value'
      },
      series: [{
        name: currentIndicator.value.name,
        type: 'line',
        data: data.map(d => d.value),
        smooth: true,
        markLine: {
          data: [{ yAxis: currentIndicator.value.threshold, name: '阈值' }]
        },
        itemStyle: { color: '#409eff' }
      }]
    })
  }
}

const handleAssess = (row) => {
  currentIndicator.value = { ...row }
  assessForm.assessDate = new Date().toISOString().split('T')[0]
  assessForm.value = row.currentValue
  assessForm.completion = row.completion
  assessForm.level = row.level
  assessForm.score = row.score
  assessForm.comment = ''
  assessForm.actions = ''
  assessDialogVisible.value = true
}

const handleAssessFromDetail = () => {
  detailDialogVisible.value = false
  assessForm.assessDate = new Date().toISOString().split('T')[0]
  assessForm.value = currentIndicator.value.currentValue
  assessForm.completion = currentIndicator.value.completion
  assessForm.level = currentIndicator.value.level
  assessForm.score = currentIndicator.value.score
  assessForm.comment = ''
  assessForm.actions = ''
  assessDialogVisible.value = true
}

const handleConfirmAssess = () => {
  assessFormRef.value.validate((valid) => {
    if (valid) {
      const index = indicators.value.findIndex(i => i.code === currentIndicator.value.code)
      if (index > -1) {
        indicators.value[index].currentValue = assessForm.value
        indicators.value[index].completion = assessForm.completion
        indicators.value[index].level = assessForm.level
        indicators.value[index].score = assessForm.score
        updateStatistics()
      }

      ElMessage.success('评估提交成功')
      assessDialogVisible.value = false
    }
  })
}

const handleHistory = (row) => {
  currentIndicator.value = { ...row }
  // 生成模拟历史数据
  historyData.value = [
    {
      assessDate: '2025-01-31',
      value: row.currentValue,
      unit: row.unit,
      completion: row.completion,
      level: row.level,
      score: row.score,
      comment: '正常指标',
      assessor: '张三'
    },
    {
      assessDate: '2024-12-31',
      value: row.currentValue * 0.98,
      unit: row.unit,
      completion: row.completion - 2,
      level: row.level,
      score: row.score - 1,
      comment: '小幅波动',
      assessor: '李四'
    },
    {
      assessDate: '2024-11-30',
      value: row.currentValue * 0.95,
      unit: row.unit,
      completion: row.completion - 5,
      level: row.level === 'high' ? 'high' : 'medium',
      score: row.score - 3,
      comment: '需要关注',
      assessor: '王五'
    }
  ]
  historyDialogVisible.value = true
}

const handleBatchAssess = () => {
  ElMessage.success(`批量评估${selectedRows.value.length}项指标`)
}

const handleExport = () => {
  ElMessage.success('导出功能开发中')
}
</script>

<style scoped lang="scss">
.tech-risk-indicators {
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

  .category-tabs-card {
    margin-bottom: 20px;
    text-align: center;
  }

  .indicators-card {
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

    .indicators-table {
      .value-warning {
        color: #f56c6c;
        font-weight: 600;
      }

      .score-excellent {
        color: #67c23a;
        font-weight: 600;
      }

      .score-good {
        color: #409eff;
      }

      .score-fair {
        color: #e6a23c;
      }

      .score-poor {
        color: #f56c6c;
        font-weight: 600;
      }

      .trend-up {
        color: #f56c6c;
      }

      .trend-down {
        color: #67c23a;
      }

      .trend-stable {
        color: #909399;
      }
    }

    .pagination {
      margin-top: 20px;
      display: flex;
      justify-content: flex-end;
    }
  }

  .indicator-detail {
    .detail-content {
      p {
        margin-bottom: 12px;
        line-height: 1.8;
        color: #606266;
      }
    }

    .improvement-actions {
      h4 {
        font-size: 14px;
        font-weight: 600;
        margin-bottom: 12px;
        color: #303133;
      }

      ul {
        padding-left: 20px;

        li {
          margin-bottom: 8px;
          line-height: 1.6;
          color: #606266;
        }
      }
    }
  }
}
</style>
