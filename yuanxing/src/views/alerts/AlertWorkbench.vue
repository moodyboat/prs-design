<template>
  <div class="alert-workbench">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>预警工作台</span>
          <div class="header-actions">
            <el-button type="primary" @click="handleRefresh">
              <el-icon><Refresh /></el-icon>
              刷新
            </el-button>
          </div>
        </div>
      </template>

      <!-- Tab标签页 -->
      <el-tabs v-model="activeTab" class="workbench-tabs">
        <!-- 待办预警标签页 -->
        <el-tab-pane label="待办预警" name="pending">
          <!-- 统计卡片 -->
          <el-row :gutter="20" class="statistics-row">
            <el-col :xs="12" :sm="6" v-for="stat in statistics" :key="stat.label">
              <el-card shadow="hover" class="mini-stat-card">
                <div class="mini-stat-content">
                  <div class="mini-stat-value" :style="{ color: stat.color }">{{ stat.value }}</div>
                  <div class="mini-stat-label">{{ stat.label }}</div>
                </div>
              </el-card>
            </el-col>
          </el-row>

          <!-- 筛选工具栏 -->
          <div class="filter-toolbar">
            <div class="filter-left">
              <el-select v-model="filterLevel" placeholder="预警级别" clearable style="width: 120px">
                <el-option label="全部" value="" />
                <el-option label="严重" value="严重" />
                <el-option label="警告" value="警告" />
                <el-option label="提示" value="提示" />
              </el-select>
              <el-select v-model="filterStatus" placeholder="处理状态" clearable style="width: 120px">
                <el-option label="全部" value="" />
                <el-option label="待处理" value="待处理" />
                <el-option label="处理中" value="处理中" />
                <el-option label="已完成" value="已完成" />
              </el-select>
              <el-select v-model="filterType" placeholder="预警类型" clearable style="width: 140px">
                <el-option label="全部" value="" />
                <el-option label="财务预警" value="财务预警" />
                <el-option label="交易预警" value="交易预警" />
                <el-option label="合规预警" value="合规预警" />
                <el-option label="风险预警" value="风险预警" />
              </el-select>
              <el-date-picker
                v-model="filterDateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                style="width: 240px"
              />
              <el-input
                v-model="searchKeyword"
                placeholder="搜索预警内容"
                clearable
                style="width: 200px"
              >
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
            </div>
            <div class="filter-right">
              <el-button type="primary" @click="handleBatchProcess" :disabled="selectedAlerts.length === 0">
                批量处理 ({{ selectedAlerts.length }})
              </el-button>
            </div>
          </div>

          <!-- 预警列表 -->
          <el-table
            :data="filteredAlerts"
            stripe
            @selection-change="handleSelectionChange"
            class="alerts-table"
          >
            <el-table-column type="selection" width="55" />
            <el-table-column prop="alertId" label="预警编号" width="150" />
            <el-table-column prop="type" label="预警类型" width="120">
              <template #default="{ row }">
                <el-tag :type="getTypeColor(row.type)">{{ row.type }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="title" label="预警内容" min-width="200" show-overflow-tooltip />
            <el-table-column prop="target" label="预警对象" width="150" show-overflow-tooltip />
            <el-table-column prop="level" label="风险等级" width="100">
              <template #default="{ row }">
                <el-tag :type="getLevelColor(row.level)">{{ row.level }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="source" label="来源" width="150" show-overflow-tooltip />
            <el-table-column prop="createTime" label="触发时间" width="180" />
            <el-table-column prop="handlerName" label="处理人" width="100" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getStatusColor(row.status)">{{ getStatusText(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" fixed="right" width="220">
              <template #default="{ row }">
                <el-button link type="primary" size="small" @click="handleView(row)">
                  查看
                </el-button>
                <el-button
                  v-if="row.status === 'pending'"
                  link
                  type="success"
                  size="small"
                  @click="handleClaim(row)"
                >
                  领取
                </el-button>
                <el-button
                  v-if="row.status === 'pending' || row.status === 'processing'"
                  link
                  type="primary"
                  size="small"
                  @click="handleProcess(row)"
                >
                  处理
                </el-button>
                <el-button
                  v-if="row.status === 'processing'"
                  link
                  type="success"
                  size="small"
                  @click="handleComplete(row)"
                >
                  完成
                </el-button>
                <el-button
                  v-if="row.status === 'pending'"
                  link
                  type="danger"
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
              v-model:current-page="currentPage"
              v-model:page-size="pageSize"
              :total="total"
              :page-sizes="[10, 20, 50, 100]"
              layout="total, sizes, prev, pager, next, jumper"
            />
          </div>
        </el-tab-pane>

        <!-- 历史记录标签页 -->
        <el-tab-pane label="历史记录" name="history">
          <!-- 搜索表单 -->
          <el-form :inline="true" :model="historySearchForm" class="search-form">
            <el-form-item label="预警编号">
              <el-input v-model="historySearchForm.alertId" placeholder="请输入预警编号" clearable />
            </el-form-item>
            <el-form-item label="预警类型">
              <el-select v-model="historySearchForm.alertType" placeholder="请选择" clearable>
                <el-option label="财务预警" value="财务预警" />
                <el-option label="交易预警" value="交易预警" />
                <el-option label="合规预警" value="合规预警" />
                <el-option label="风险预警" value="风险预警" />
              </el-select>
            </el-form-item>
            <el-form-item label="风险等级">
              <el-select v-model="historySearchForm.riskLevel" placeholder="请选择" clearable>
                <el-option label="严重" value="严重" />
                <el-option label="警告" value="警告" />
                <el-option label="提示" value="提示" />
              </el-select>
            </el-form-item>
            <el-form-item label="处理状态">
              <el-select v-model="historySearchForm.status" placeholder="请选择" clearable>
                <el-option label="待处理" value="pending" />
                <el-option label="处理中" value="processing" />
                <el-option label="已完成" value="completed" />
                <el-option label="已忽略" value="ignored" />
              </el-select>
            </el-form-item>
            <el-form-item label="时间范围">
              <el-date-picker
                v-model="historySearchForm.dateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleHistorySearch">
                <el-icon><Search /></el-icon>
                查询
              </el-button>
              <el-button @click="handleHistoryReset">重置</el-button>
              <el-button type="success" @click="handleHistoryExport">
                <el-icon><Download /></el-icon>
                导出
              </el-button>
            </el-form-item>
          </el-form>

          <!-- 统计卡片 -->
          <el-row :gutter="20" class="stats-row">
            <el-col :span="6">
              <el-card shadow="hover" class="stat-card">
                <div class="stat-content">
                  <div class="stat-value">{{ historyStats.total }}</div>
                  <div class="stat-label">总预警数</div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card shadow="hover" class="stat-card">
                <div class="stat-content">
                  <div class="stat-value danger">{{ historyStats.highRisk }}</div>
                  <div class="stat-label">高风险</div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card shadow="hover" class="stat-card">
                <div class="stat-content">
                  <div class="stat-value warning">{{ historyStats.pending }}</div>
                  <div class="stat-label">待处理</div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card shadow="hover" class="stat-card">
                <div class="stat-content">
                  <div class="stat-value success">{{ historyStats.resolved }}</div>
                  <div class="stat-label">已处理</div>
                </div>
              </el-card>
            </el-col>
          </el-row>

          <!-- 历史记录表格 -->
          <el-table :data="filteredHistory" stripe class="history-table">
            <el-table-column prop="alertId" label="预警编号" width="150" />
            <el-table-column prop="type" label="预警类型" width="120">
              <template #default="{ row }">
                <el-tag :type="getTypeColor(row.type)">{{ row.type }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="title" label="预警标题" width="200" show-overflow-tooltip />
            <el-table-column prop="target" label="预警对象" width="180" />
            <el-table-column prop="level" label="风险等级" width="100">
              <template #default="{ row }">
                <el-tag :type="getLevelColor(row.level)">{{ row.level }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间" width="180" />
            <el-table-column prop="status" label="处理状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getStatusColor(row.status)">{{ getStatusText(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="handlerName" label="处理人" width="100" />
            <el-table-column label="操作" fixed="right" width="180">
              <template #default="{ row }">
                <el-button link type="primary" size="small" @click="handleView(row)">
                  查看详情
                </el-button>
                <el-button
                  v-if="row.status === 'pending'"
                  link
                  type="primary"
                  size="small"
                  @click="handleProcess(row)"
                >
                  去处理
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <!-- 分页 -->
          <div class="pagination">
            <el-pagination
              v-model:current-page="historyCurrentPage"
              v-model:page-size="historyPageSize"
              :total="historyTotal"
              :page-sizes="[10, 20, 50, 100]"
              layout="total, sizes, prev, pager, next, jumper"
            />
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="预警详情" width="900px">
      <div v-if="currentAlert">
        <!-- 基本信息 -->
        <el-descriptions :column="2" border>
          <el-descriptions-item label="预警编号">{{ currentAlert.alertId }}</el-descriptions-item>
          <el-descriptions-item label="预警类型">
            <el-tag :type="getTypeColor(currentAlert.type)">{{ currentAlert.type }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="预警标题" :span="2">{{ currentAlert.title }}</el-descriptions-item>
          <el-descriptions-item label="预警对象">{{ currentAlert.target }}</el-descriptions-item>
          <el-descriptions-item label="风险等级">
            <el-tag :type="getLevelColor(currentAlert.level)">{{ currentAlert.level }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="预警来源">{{ currentAlert.source }}</el-descriptions-item>
          <el-descriptions-item label="触发时间">{{ currentAlert.createTime }}</el-descriptions-item>
          <el-descriptions-item label="当前状态">
            <el-tag :type="getStatusColor(currentAlert.status)">
              {{ getStatusText(currentAlert.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="处理人">{{ currentAlert.handlerName || '-' }}</el-descriptions-item>
        </el-descriptions>

        <el-divider />

        <!-- 预警描述 -->
        <div class="alert-detail">
          <h4>预警描述</h4>
          <p>{{ currentAlert.description || '暂无描述' }}</p>

          <h4>触发详情</h4>
          <p>{{ currentAlert.triggerDetail || '暂无触发详情' }}</p>
        </div>

        <el-divider />

        <!-- 处理记录 -->
        <div class="handle-records">
          <h4>处理记录</h4>
          <el-timeline v-if="currentAlert.handleRecords && currentAlert.handleRecords.length > 0">
            <el-timeline-item
              v-for="(record, index) in currentAlert.handleRecords"
              :key="index"
              :timestamp="record.time"
              placement="top"
            >
              <el-card>
                <p><strong>处理人：</strong>{{ record.handler }}</p>
                <p><strong>处理结果：</strong>{{ record.result }}</p>
                <p><strong>处理意见：</strong>{{ record.opinion }}</p>
              </el-card>
            </el-timeline-item>
          </el-timeline>
          <el-empty v-else description="暂无处理记录" :image-size="100" />
        </div>

        <el-divider />

        <!-- 附件列表 -->
        <div class="attachments">
          <h4>附件列表</h4>
          <el-empty v-if="!currentAlert.attachments || currentAlert.attachments.length === 0" description="暂无附件" :image-size="100" />
          <el-upload
            v-else
            action="#"
            :file-list="currentAlert.attachments"
            :auto-upload="false"
            disabled
          />
        </div>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button
          v-if="currentAlert && (currentAlert.status === 'pending' || currentAlert.status === 'processing')"
          type="primary"
          @click="handleProcessFromDetail"
        >
          立即处理
        </el-button>
      </template>
    </el-dialog>

    <!-- 处理对话框 -->
    <el-dialog v-model="processVisible" title="预警处理" width="700px">
      <el-form :model="processForm" label-width="120px">
        <el-form-item label="预警编号">
          <el-input v-model="processForm.alertId" disabled />
        </el-form-item>
        <el-form-item label="预警标题">
          <el-input v-model="processForm.title" disabled />
        </el-form-item>
        <el-form-item label="处理结果" required>
          <el-radio-group v-model="processForm.result">
            <el-radio label="resolved">已解决</el-radio>
            <el-radio label="ignored">忽略</el-radio>
            <el-radio label="escalated">升级处理</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="处理意见" required>
          <el-input
            v-model="processForm.opinion"
            type="textarea"
            :rows="5"
            placeholder="请输入处理意见"
          />
        </el-form-item>
        <el-form-item label="附件上传">
          <el-upload
            action="#"
            :auto-upload="false"
            :on-change="handleFileChange"
            :file-list="processForm.attachments"
            multiple
          >
            <el-button type="primary" link>
              <el-icon><Upload /></el-icon>
              点击上传
            </el-button>
            <template #tip>
              <div class="el-upload__tip">
                支持上传图片、PDF、Word等文件，单个文件不超过10MB
              </div>
            </template>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="processVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitProcess">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, Search, Upload, Download } from '@element-plus/icons-vue'

// TODO: 替换为实际的API调用
// import { getAlertList, getAlertStatistics, claimAlert, processAlert, completeAlert, ignoreAlert } from '@/api/alerts'

// 响应式数据
const activeTab = ref('pending')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const filterLevel = ref('')
const filterStatus = ref('')
const filterType = ref('')
const filterDateRange = ref([])
const searchKeyword = ref('')
const selectedAlerts = ref([])
const detailVisible = ref(false)
const processVisible = ref(false)
const currentAlert = ref(null)

// 历史记录相关
const historyCurrentPage = ref(1)
const historyPageSize = ref(10)
const historyTotal = ref(0)
const historySearchForm = ref({
  alertId: '',
  alertType: '',
  riskLevel: '',
  status: '',
  dateRange: []
})

// 统计数据
const statistics = ref([
  { label: '待处理预警', value: '23', color: '#f56c6c' },
  { label: '处理中预警', value: '12', color: '#e6a23c' },
  { label: '今日完成', value: '34', color: '#67c23a' },
  { label: '本月完成', value: '156', color: '#409eff' }
])

const historyStats = ref({
  total: 1523,
  highRisk: 156,
  pending: 234,
  resolved: 1133
})

// Mock数据 - 预警列表
const alertsData = ref([
  {
    id: 1,
    alertId: 'ALT20240115001',
    type: '财务预警',
    title: '资产负债率超过预警阈值',
    target: 'XX集团有限公司',
    level: '严重',
    source: '信用风险模块',
    createTime: '2024-01-15 10:30:00',
    status: 'pending',
    handler: '',
    handlerName: '',
    description: '该企业资产负债率达到78.5%，超过70%的预警阈值，存在较高的财务风险。建议进一步核查企业财务报表，关注其偿债能力。',
    triggerDetail: '触发条件：资产负债率 > 70%\n当前值：78.5%\n监测时间：2024-01-15 10:30:00',
    handleRecords: [],
    attachments: []
  },
  {
    id: 2,
    alertId: 'ALT20240115002',
    type: '交易预警',
    title: '疑似关联交易',
    target: 'YY供应链公司',
    level: '警告',
    source: '交易监测系统',
    createTime: '2024-01-15 09:15:00',
    status: 'processing',
    handler: 'user001',
    handlerName: '张三',
    description: '发现与关联方存在大额交易，交易金额超过阈值，需核实交易背景和商业合理性。',
    triggerDetail: '触发条件：关联交易金额 > 500万\n交易金额：680万\n交易对手：关联企业A',
    handleRecords: [
      {
        handler: '张三',
        time: '2024-01-15 10:00:00',
        result: '处理中',
        opinion: '已联系企业相关负责人，要求提供交易合同和相关证明材料'
      }
    ],
    attachments: []
  },
  {
    id: 3,
    alertId: 'ALT20240115003',
    type: '合规预警',
    title: '合同条款违规',
    target: 'ZZ实业股份',
    level: '严重',
    source: '合规管理系统',
    createTime: '2024-01-14 16:45:00',
    status: 'completed',
    handler: 'user002',
    handlerName: '李四',
    description: '合同部分条款不符合行业监管要求，存在合规风险，需要修改合同条款。',
    triggerDetail: '触发规则：合同条款合规检查\n违规条款：第3条第2款\n风险等级：高',
    handleRecords: [
      {
        handler: '李四',
        time: '2024-01-14 17:00:00',
        result: '处理中',
        opinion: '已通知法务部门审核'
      },
      {
        handler: '李四',
        time: '2024-01-15 09:30:00',
        result: '已解决',
        opinion: '已责令企业整改，对方已提交修订后的合同，经审核符合要求'
      }
    ],
    attachments: [
      {
        name: '合同修订版.pdf',
        url: '#'
      }
    ]
  }
])

// 历史记录数据
const historyData = ref([
  {
    id: 1,
    alertId: 'ALT20240115001',
    type: '财务预警',
    title: '财务指标异常波动',
    target: 'XX集团有限公司',
    level: '严重',
    createTime: '2024-01-15 10:30:00',
    status: 'pending',
    handler: '',
    handlerName: '-',
    description: '该企业财务指标出现异常波动，需重点关注',
    triggerDetail: '触发条件：资产负债率 > 70%',
    handleRecords: [],
    attachments: [],
    source: '财务监测系统'
  },
  {
    id: 2,
    alertId: 'ALT20240115002',
    type: '交易预警',
    title: '疑似关联交易',
    target: 'YY科技有限公司',
    level: '警告',
    createTime: '2024-01-15 09:15:00',
    status: 'processing',
    handler: 'user001',
    handlerName: '张三',
    description: '发现疑似关联交易行为',
    triggerDetail: '触发条件：关联交易金额 > 500万',
    handleRecords: [
      {
        handler: '张三',
        time: '2024-01-15 10:00:00',
        result: '处理中',
        opinion: '正在调查核实'
      }
    ],
    attachments: [],
    source: '交易监测系统'
  },
  {
    id: 3,
    alertId: 'ALT20240115003',
    type: '合规预警',
    title: '合同条款违规',
    target: 'ZZ实业有限公司',
    level: '严重',
    createTime: '2024-01-15 08:45:00',
    status: 'completed',
    handler: 'user002',
    handlerName: '李四',
    description: '合同条款存在合规问题',
    triggerDetail: '触发规则：合同条款合规检查',
    handleRecords: [
      {
        handler: '李四',
        time: '2024-01-15 09:00:00',
        result: '已解决',
        opinion: '已责令整改'
      }
    ],
    attachments: [],
    source: '合规管理系统'
  },
  {
    id: 4,
    alertId: 'ALT20240114001',
    type: '风险预警',
    title: '债务风险上升',
    target: 'AA控股公司',
    level: '警告',
    createTime: '2024-01-14 16:20:00',
    status: 'completed',
    handler: 'user003',
    handlerName: '王五',
    description: '债务风险指标上升',
    triggerDetail: '触发条件：债务率 > 60%',
    handleRecords: [
      {
        handler: '王五',
        time: '2024-01-14 17:00:00',
        result: '已解决',
        opinion: '已制定风险应对方案'
      }
    ],
    attachments: [],
    source: '风险预警系统'
  }
])

// 处理表单
const processForm = ref({
  alertId: '',
  title: '',
  result: 'resolved',
  opinion: '',
  attachments: []
})

// 计算属性 - 过滤后的预警列表
const filteredAlerts = computed(() => {
  let result = alertsData.value

  // 按级别筛选
  if (filterLevel.value) {
    result = result.filter(item => item.level === filterLevel.value)
  }

  // 按状态筛选
  if (filterStatus.value) {
    const statusMap = {
      '待处理': 'pending',
      '处理中': 'processing',
      '已完成': 'completed'
    }
    result = result.filter(item => item.status === statusMap[filterStatus.value])
  }

  // 按类型筛选
  if (filterType.value) {
    result = result.filter(item => item.type === filterType.value)
  }

  // 按日期范围筛选
  if (filterDateRange.value && filterDateRange.value.length === 2) {
    const [startDate, endDate] = filterDateRange.value
    result = result.filter(item => {
      const itemDate = new Date(item.createTime)
      return itemDate >= startDate && itemDate <= endDate
    })
  }

  // 按关键词搜索
  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    result = result.filter(item =>
      item.title.toLowerCase().includes(keyword) ||
      item.target.toLowerCase().includes(keyword) ||
      item.alertId.toLowerCase().includes(keyword)
    )
  }

  return result
})

// 历史记录过滤
const filteredHistory = computed(() => {
  let result = historyData.value

  if (historySearchForm.value.alertId) {
    result = result.filter(item => item.alertId.includes(historySearchForm.value.alertId))
  }

  if (historySearchForm.value.alertType) {
    result = result.filter(item => item.type === historySearchForm.value.alertType)
  }

  if (historySearchForm.value.riskLevel) {
    result = result.filter(item => item.level === historySearchForm.value.riskLevel)
  }

  if (historySearchForm.value.status) {
    result = result.filter(item => item.status === historySearchForm.value.status)
  }

  if (historySearchForm.value.dateRange && historySearchForm.value.dateRange.length === 2) {
    const [startDate, endDate] = historySearchForm.value.dateRange
    result = result.filter(item => {
      const itemDate = new Date(item.createTime)
      return itemDate >= startDate && itemDate <= endDate
    })
  }

  return result
})

// 获取类型颜色
const getTypeColor = (type) => {
  const colorMap = {
    '财务预警': 'danger',
    '交易预警': 'warning',
    '合规预警': 'primary',
    '风险预警': 'success'
  }
  return colorMap[type] || 'info'
}

// 获取级别颜色
const getLevelColor = (level) => {
  const colorMap = {
    '严重': 'danger',
    '警告': 'warning',
    '提示': 'info'
  }
  return colorMap[level] || 'info'
}

// 获取状态颜色
const getStatusColor = (status) => {
  const colorMap = {
    'pending': 'danger',
    'processing': 'warning',
    'completed': 'success',
    'ignored': 'info'
  }
  return colorMap[status] || 'info'
}

// 获取状态文本
const getStatusText = (status) => {
  const textMap = {
    'pending': '待处理',
    'processing': '处理中',
    'completed': '已完成',
    'ignored': '已忽略'
  }
  return textMap[status] || status
}

// 处理选择变化
const handleSelectionChange = (selection) => {
  selectedAlerts.value = selection
}

// 刷新
const handleRefresh = () => {
  ElMessage.success('刷新成功')
}

// 查看详情
const handleView = (row) => {
  currentAlert.value = row
  detailVisible.value = true
}

// 从详情对话框打开处理
const handleProcessFromDetail = () => {
  detailVisible.value = false
  handleProcess(currentAlert.value)
}

// 领取预警
const handleClaim = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确认领取预警 ${row.alertId} 吗？领取后将由您负责处理。`,
      '领取预警',
      {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    const index = alertsData.value.findIndex(item => item.id === row.id)
    if (index !== -1) {
      alertsData.value[index].status = 'processing'
      alertsData.value[index].handler = 'currentUser'
      alertsData.value[index].handlerName = '当前用户'

      if (!alertsData.value[index].handleRecords) {
        alertsData.value[index].handleRecords = []
      }
      alertsData.value[index].handleRecords.push({
        handler: '当前用户',
        time: new Date().toLocaleString('zh-CN'),
        result: '处理中',
        opinion: '已领取预警，开始处理'
      })
    }

    ElMessage.success('领取成功')
  } catch {
    // 用户取消
  }
}

// 处理预警
const handleProcess = (row) => {
  currentAlert.value = row
  processForm.value = {
    alertId: row.alertId,
    title: row.title,
    result: 'resolved',
    opinion: '',
    attachments: []
  }
  detailVisible.value = false
  processVisible.value = true
}

// 完成预警
const handleComplete = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确认完成预警 ${row.alertId} 的处理吗？`,
      '完成预警',
      {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        type: 'success'
      }
    )

    const index = alertsData.value.findIndex(item => item.id === row.id)
    if (index !== -1) {
      alertsData.value[index].status = 'completed'

      if (!alertsData.value[index].handleRecords) {
        alertsData.value[index].handleRecords = []
      }
      alertsData.value[index].handleRecords.push({
        handler: '当前用户',
        time: new Date().toLocaleString('zh-CN'),
        result: '已解决',
        opinion: '预警处理完成'
      })
    }

    ElMessage.success('已完成')
  } catch {
    // 用户取消
  }
}

// 忽略预警
const handleIgnore = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确认忽略预警 ${row.alertId} 吗？忽略后将不再提醒。`,
      '忽略预警',
      {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    const index = alertsData.value.findIndex(item => item.id === row.id)
    if (index !== -1) {
      alertsData.value[index].status = 'ignored'
    }

    ElMessage.success('已忽略')
  } catch {
    // 用户取消
  }
}

// 批量处理
const handleBatchProcess = () => {
  if (selectedAlerts.value.length === 0) {
    ElMessage.warning('请先选择要处理的预警')
    return
  }
  ElMessage.info(`批量处理功能开发中，已选择 ${selectedAlerts.value.length} 条预警`)
}

// 历史记录查询
const handleHistorySearch = () => {
  ElMessage.success('查询成功')
}

// 历史记录重置
const handleHistoryReset = () => {
  historySearchForm.value = {
    alertId: '',
    alertType: '',
    riskLevel: '',
    status: '',
    dateRange: []
  }
}

// 历史记录导出
const handleHistoryExport = () => {
  ElMessage.success('正在导出数据...')
}

// 文件变化处理
const handleFileChange = (file) => {
  processForm.value.attachments.push(file)
}

// 提交处理
const handleSubmitProcess = async () => {
  if (!processForm.value.opinion) {
    ElMessage.warning('请输入处理意见')
    return
  }

  try {
    const index = alertsData.value.findIndex(item => item.id === currentAlert.value.id)
    if (index !== -1) {
      if (processForm.value.result === 'resolved') {
        alertsData.value[index].status = 'completed'
      } else if (processForm.value.result === 'ignored') {
        alertsData.value[index].status = 'ignored'
      }

      if (!alertsData.value[index].handleRecords) {
        alertsData.value[index].handleRecords = []
      }

      const resultMap = {
        'resolved': '已解决',
        'ignored': '忽略',
        'escalated': '升级处理'
      }

      alertsData.value[index].handleRecords.push({
        handler: '当前用户',
        time: new Date().toLocaleString('zh-CN'),
        result: resultMap[processForm.value.result],
        opinion: processForm.value.opinion
      })
    }

    processVisible.value = false
    ElMessage.success('处理提交成功')
  } catch (error) {
    ElMessage.error('处理失败：' + error.message)
  }
}

// 页面挂载时加载数据
onMounted(() => {
  total.value = alertsData.value.length
  historyTotal.value = historyData.value.length
})
</script>

<style scoped lang="scss">
.alert-workbench {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    .header-actions {
      display: flex;
      gap: 10px;
    }
  }

  .workbench-tabs {
    ::v-deep(.el-tabs__content) {
      padding-top: 20px;
    }
  }

  .statistics-row {
    margin-bottom: 20px;

    .mini-stat-card {
      margin-bottom: 10px;
      transition: all 0.3s;

      &:hover {
        transform: translateY(-2px);
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
      }

      .mini-stat-content {
        text-align: center;
        padding: 15px 0;

        .mini-stat-value {
          font-size: 28px;
          font-weight: bold;
          margin-bottom: 8px;
        }

        .mini-stat-label {
          font-size: 14px;
          color: #909399;
        }
      }
    }
  }

  .stats-row {
    margin-bottom: 20px;

    .stat-card {
      .stat-content {
        text-align: center;

        .stat-value {
          font-size: 28px;
          font-weight: bold;
          margin-bottom: 8px;

          &.danger {
            color: #f56c6c;
          }

          &.warning {
            color: #e6a23c;
          }

          &.success {
            color: #67c23a;
          }
        }

        .stat-label {
          font-size: 14px;
          color: #909399;
        }
      }
    }
  }

  .search-form {
    margin-bottom: 20px;
    background: #f5f7fa;
    padding: 15px;
    border-radius: 4px;
  }

  .filter-toolbar {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    flex-wrap: wrap;
    gap: 15px;
    padding: 15px;
    background-color: #f5f7fa;
    border-radius: 4px;

    .filter-left,
    .filter-right {
      display: flex;
      gap: 10px;
      flex-wrap: wrap;
    }
  }

  .alerts-table,
  .history-table {
    margin-bottom: 20px;
  }

  .pagination {
    display: flex;
    justify-content: flex-end;
    margin-top: 20px;
  }

  .alert-detail,
  .handle-records,
  .attachments {
    h4 {
      margin: 15px 0 10px;
      color: #333;
      font-size: 16px;
      font-weight: 600;
    }

    p {
      color: #666;
      line-height: 1.8;
      margin-bottom: 10px;
      white-space: pre-line;
    }
  }

  .el-divider {
    margin: 20px 0;
  }

  .el-upload__tip {
    font-size: 12px;
    color: #909399;
    margin-top: 5px;
  }
}

// 响应式布局
@media (max-width: 768px) {
  .alert-workbench {
    .filter-toolbar,
    .search-form {
      flex-direction: column;
      align-items: stretch;

      .filter-left,
      .filter-right {
        width: 100%;

        .el-select,
        .el-date-picker,
        .el-input {
          flex: 1;
        }
      }
    }
  }
}
</style>
