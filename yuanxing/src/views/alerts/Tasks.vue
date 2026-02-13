<template>
  <div class="message-tasks">
    <!-- 顶部统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="12" :sm="6" v-for="stat in statistics" :key="stat.label">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" :style="{ background: stat.iconBg }">
              <el-icon :size="24" :color="stat.iconColor">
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

    <!-- 主卡片 -->
    <el-card shadow="hover" class="main-card">
      <template #header>
        <div class="card-header">
          <span>我的待办</span>
          <div class="header-actions">
            <el-button @click="handleRefresh">
              <el-icon><Refresh /></el-icon>
              刷新
            </el-button>
            <el-button type="primary" @click="handleAddTask">
              <el-icon><Plus /></el-icon>
              新建任务
            </el-button>
          </div>
        </div>
      </template>

      <!-- Tab标签页 -->
      <el-tabs v-model="activeTab" class="task-tabs">
        <!-- 预警待办 -->
        <el-tab-pane name="alert">
          <template #label>
            <span class="tab-label">
              <el-icon><Warning /></el-icon>
              预警待办
              <el-badge v-if="alertStats.pending > 0" :value="alertStats.pending" class="tab-badge" />
            </span>
          </template>

          <!-- 预警待办统计 -->
          <el-row :gutter="15" class="alert-stats">
            <el-col :xs="12" :sm="6">
              <div class="alert-stat-item">
                <span class="label">待处理</span>
                <span class="value">{{ alertStats.pending }}</span>
              </div>
            </el-col>
            <el-col :xs="12" :sm="6">
              <div class="alert-stat-item">
                <span class="label">处理中</span>
                <span class="value">{{ alertStats.processing }}</span>
              </div>
            </el-col>
            <el-col :xs="12" :sm="6">
              <div class="alert-stat-item warning">
                <span class="label">今日到期</span>
                <span class="value">{{ alertStats.todayDue }}</span>
              </div>
            </el-col>
            <el-col :xs="12" :sm="6">
              <div class="alert-stat-item danger">
                <span class="label">已逾期</span>
                <span class="value">{{ alertStats.overdue }}</span>
              </div>
            </el-col>
          </el-row>

          <!-- 筛选器 -->
          <div class="filter-bar">
            <el-select v-model="alertFilter.status" placeholder="状态" clearable style="width: 120px">
              <el-option label="待处理" value="pending" />
              <el-option label="处理中" value="processing" />
              <el-option label="已完成" value="completed" />
            </el-select>
            <el-select v-model="alertFilter.level" placeholder="风险等级" clearable style="width: 120px">
              <el-option label="严重" value="严重" />
              <el-option label="高" value="高" />
              <el-option label="中" value="中" />
              <el-option label="低" value="低" />
            </el-select>
            <el-select v-model="alertFilter.type" placeholder="预警类型" clearable style="width: 140px">
              <el-option label="财务预警" value="财务预警" />
              <el-option label="交易预警" value="交易预警" />
              <el-option label="合规预警" value="合规预警" />
              <el-option label="风险预警" value="风险预警" />
            </el-select>
          </div>

          <!-- 预警待办表格 -->
          <el-table :data="filteredAlertTasks" stripe>
            <el-table-column prop="alertId" label="预警编号" width="140" />
            <el-table-column prop="type" label="预警类型" width="120">
              <template #default="{ row }">
                <el-tag :type="getAlertTypeColor(row.type)">{{ row.type }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="title" label="预警标题" min-width="200" show-overflow-tooltip />
            <el-table-column prop="target" label="预警对象" width="150" show-overflow-tooltip />
            <el-table-column prop="level" label="风险等级" width="100">
              <template #default="{ row }">
                <el-tag :type="getLevelColor(row.level)">{{ row.level }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="触发时间" width="160" />
            <el-table-column prop="deadline" label="截止时间" width="160" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getAlertStatusColor(row.status)">{{ getAlertStatusText(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" fixed="right" width="180">
              <template #default="{ row }">
                <el-button link type="primary" size="small" @click="handleAlertView(row)">查看</el-button>
                <el-button
                  v-if="row.status === 'pending'"
                  link
                  type="success"
                  size="small"
                  @click="handleAlertProcess(row)"
                >
                  开始处理
                </el-button>
                <el-button
                  v-if="row.status === 'processing'"
                  link
                  type="success"
                  size="small"
                  @click="handleAlertComplete(row)"
                >
                  提交完成
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <!-- 分页 -->
          <el-pagination
            v-model:current-page="alertPagination.page"
            v-model:page-size="alertPagination.size"
            :total="alertPagination.total"
            layout="total, sizes, prev, pager, next"
            style="margin-top: 20px"
          />
        </el-tab-pane>

        <!-- 权限审核 -->
        <el-tab-pane name="permission">
          <template #label>
            <span class="tab-label">
              <el-icon><Lock /></el-icon>
              权限审核
              <el-badge v-if="permissionStats.pending > 0" :value="permissionStats.pending" class="tab-badge" />
            </span>
          </template>

          <!-- 权限审核统计 -->
          <el-row :gutter="15" class="alert-stats">
            <el-col :xs="12" :sm="8">
              <div class="alert-stat-item">
                <span class="label">待审核</span>
                <span class="value">{{ permissionStats.pending }}</span>
              </div>
            </el-col>
            <el-col :xs="12" :sm="8">
              <div class="alert-stat-item warning">
                <span class="label">今日新增</span>
                <span class="value">{{ permissionStats.todayNew }}</span>
              </div>
            </el-col>
            <el-col :xs="12" :sm="8">
              <div class="alert-stat-item success">
                <span class="label">本周完成</span>
                <span class="value">{{ permissionStats.weekCompleted }}</span>
              </div>
            </el-col>
          </el-row>

          <!-- 筛选器 -->
          <div class="filter-bar">
            <el-select v-model="permissionFilter.status" placeholder="状态" clearable style="width: 120px">
              <el-option label="待审核" value="pending" />
              <el-option label="已通过" value="approved" />
              <el-option label="已拒绝" value="rejected" />
            </el-select>
            <el-select v-model="permissionFilter.type" placeholder="审核类型" clearable style="width: 140px">
              <el-option label="用户权限" value="用户权限" />
              <el-option label="角色权限" value="角色权限" />
              <el-option label="数据权限" value="数据权限" />
              <el-option label="功能权限" value="功能权限" />
            </el-select>
          </div>

          <!-- 权限审核表格 -->
          <el-table :data="filteredPermissionTasks" stripe>
            <el-table-column prop="taskId" label="申请编号" width="140" />
            <el-table-column prop="type" label="审核类型" width="120">
              <template #default="{ row }">
                <el-tag :type="getPermissionTypeColor(row.type)">{{ row.type }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="title" label="申请标题" min-width="200" show-overflow-tooltip />
            <el-table-column prop="applicant" label="申请人" width="120" />
            <el-table-column prop="department" label="所属部门" width="150" />
            <el-table-column prop="applyTime" label="申请时间" width="160" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getPermissionStatusColor(row.status)">{{ getPermissionStatusText(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" fixed="right" width="180">
              <template #default="{ row }">
                <el-button link type="primary" size="small" @click="handlePermissionView(row)">查看</el-button>
                <el-button
                  v-if="row.status === 'pending'"
                  link
                  type="success"
                  size="small"
                  @click="handlePermissionApprove(row)"
                >
                  通过
                </el-button>
                <el-button
                  v-if="row.status === 'pending'"
                  link
                  type="danger"
                  size="small"
                  @click="handlePermissionReject(row)"
                >
                  拒绝
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <!-- 分页 -->
          <el-pagination
            v-model:current-page="permissionPagination.page"
            v-model:page-size="permissionPagination.size"
            :total="permissionPagination.total"
            layout="total, sizes, prev, pager, next"
            style="margin-top: 20px"
          />
        </el-tab-pane>

        <!-- 质量处置 -->
        <el-tab-pane name="quality">
          <template #label>
            <span class="tab-label">
              <el-icon><Memo /></el-icon>
              质量处置
              <el-badge v-if="qualityStats.pending > 0" :value="qualityStats.pending" class="tab-badge" />
            </span>
          </template>

          <!-- 质量处置统计 -->
          <el-row :gutter="15" class="alert-stats">
            <el-col :xs="12" :sm="8">
              <div class="alert-stat-item">
                <span class="label">待处置</span>
                <span class="value">{{ qualityStats.pending }}</span>
              </div>
            </el-col>
            <el-col :xs="12" :sm="8">
              <div class="alert-stat-item warning">
                <span class="label">处置中</span>
                <span class="value">{{ qualityStats.processing }}</span>
              </div>
            </el-col>
            <el-col :xs="12" :sm="8">
              <div class="alert-stat-item success">
                <span class="label">本月完成</span>
                <span class="value">{{ qualityStats.monthCompleted }}</span>
              </div>
            </el-col>
          </el-row>

          <!-- 筛选器 -->
          <div class="filter-bar">
            <el-select v-model="qualityFilter.status" placeholder="状态" clearable style="width: 120px">
              <el-option label="待处置" value="pending" />
              <el-option label="处置中" value="processing" />
              <el-option label="已完成" value="completed" />
            </el-select>
            <el-select v-model="qualityFilter.level" placeholder="质量等级" clearable style="width: 120px">
              <el-option label="严重" value="严重" />
              <el-option label="重要" value="重要" />
              <el-option label="一般" value="一般" />
            </el-select>
            <el-select v-model="qualityFilter.type" placeholder="问题类型" clearable style="width: 140px">
              <el-option label="数据缺失" value="数据缺失" />
              <el-option label="数据错误" value="数据错误" />
              <el-option label="规则冲突" value="规则冲突" />
              <el-option label="接口异常" value="接口异常" />
            </el-select>
          </div>

          <!-- 质量处置表格 -->
          <el-table :data="filteredQualityTasks" stripe>
            <el-table-column prop="issueId" label="问题编号" width="140" />
            <el-table-column prop="type" label="问题类型" width="120">
              <template #default="{ row }">
                <el-tag :type="getQualityTypeColor(row.type)">{{ row.type }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="title" label="问题标题" min-width="200" show-overflow-tooltip />
            <el-table-column prop="level" label="质量等级" width="100">
              <template #default="{ row }">
                <el-tag :type="getQualityLevelColor(row.level)">{{ row.level }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="source" label="数据来源" width="150" />
            <el-table-column prop="createTime" label="发现时间" width="160" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getQualityStatusColor(row.status)">{{ getQualityStatusText(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" fixed="right" width="180">
              <template #default="{ row }">
                <el-button link type="primary" size="small" @click="handleQualityView(row)">查看</el-button>
                <el-button
                  v-if="row.status === 'pending'"
                  link
                  type="success"
                  size="small"
                  @click="handleQualityStart(row)"
                >
                  开始处置
                </el-button>
                <el-button
                  v-if="row.status === 'processing'"
                  link
                  type="success"
                  size="small"
                  @click="handleQualityComplete(row)"
                >
                  完成处置
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <!-- 分页 -->
          <el-pagination
            v-model:current-page="qualityPagination.page"
            v-model:page-size="qualityPagination.size"
            :total="qualityPagination.total"
            layout="total, sizes, prev, pager, next"
            style="margin-top: 20px"
          />
        </el-tab-pane>

        <!-- 手工任务 -->
        <el-tab-pane name="manual">
          <template #label>
            <span class="tab-label">
              <el-icon><List /></el-icon>
              手工任务
            </span>
          </template>

          <!-- 筛选器 -->
          <div class="filter-bar">
            <el-select v-model="manualFilter.status" placeholder="状态" clearable style="width: 120px">
              <el-option label="待处理" value="待处理" />
              <el-option label="进行中" value="进行中" />
              <el-option label="已完成" value="已完成" />
            </el-select>
            <el-select v-model="manualFilter.type" placeholder="任务类型" clearable style="width: 120px">
              <el-option label="审核" value="审核" />
              <el-option label="配置" value="配置" />
              <el-option label="报告" value="报告" />
              <el-option label="维护" value="维护" />
              <el-option label="培训" value="培训" />
            </el-select>
            <el-select v-model="manualFilter.priority" placeholder="优先级" clearable style="width: 120px">
              <el-option label="紧急" value="紧急" />
              <el-option label="高" value="高" />
              <el-option label="中" value="中" />
              <el-option label="低" value="低" />
            </el-select>
          </div>

          <!-- 手工任务表格 -->
          <el-table :data="filteredManualTasks" stripe>
            <el-table-column type="selection" width="55" />
            <el-table-column prop="title" label="任务名称" min-width="250" show-overflow-tooltip />
            <el-table-column prop="type" label="任务类型" width="100">
              <template #default="{ row }">
                <el-tag>{{ row.type }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="priority" label="优先级" width="100">
              <template #default="{ row }">
                <el-tag :type="getManualPriorityType(row.priority)">{{ row.priority }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="deadline" label="截止时间" width="160" />
            <el-table-column prop="assignee" label="负责人" width="120" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getManualStatusType(row.status)">{{ row.status }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" fixed="right" width="200">
              <template #default="{ row }">
                <el-button link type="primary" size="small" @click="handleManualView(row)">查看</el-button>
                <el-button
                  v-if="row.status === '待处理'"
                  link
                  type="success"
                  size="small"
                  @click="handleManualStart(row)"
                >
                  开始任务
                </el-button>
                <el-button
                  v-if="row.status === '进行中'"
                  link
                  type="success"
                  size="small"
                  @click="handleManualComplete(row)"
                >
                  完成任务
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <!-- 分页 -->
          <el-pagination
            v-model:current-page="manualPagination.page"
            v-model:page-size="manualPagination.size"
            :total="manualPagination.total"
            layout="total, sizes, prev, pager, next"
            style="margin-top: 20px"
          />
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="任务详情" width="800px">
      <el-descriptions :column="2" border v-if="currentTask">
        <el-descriptions-item label="任务编号">{{ currentTask.id }}</el-descriptions-item>
        <el-descriptions-item label="任务类型">{{ currentTask.type }}</el-descriptions-item>
        <el-descriptions-item label="任务标题" :span="2">{{ currentTask.title }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ currentTask.createTime }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusColor(currentTask.status)">{{ currentTask.status }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="任务描述" :span="2">{{ currentTask.description }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button type="primary" @click="handleProcessTask">立即处理</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import {
  Warning, Lock, Memo, List, Refresh, Plus, CirclePlus, CircleCheck, Calendar
} from '@element-plus/icons-vue'

// Tab页
const activeTab = ref('alert')

// 统计数据
const statistics = ref([
  { label: '总待办', value: 45, icon: List, iconBg: '#ecf5ff', iconColor: '#409eff' },
  { label: '今日新增', value: 12, icon: CirclePlus, iconBg: '#f0f9ff', iconColor: '#67c23a' },
  { label: '今日完成', value: 8, icon: CircleCheck, iconBg: '#f0f9ff', iconColor: '#67c23a' },
  { label: '本月完成', value: 156, icon: Calendar, iconBg: '#fef0f0', iconColor: '#f56c6c' }
])

// 预警待办数据
const alertStats = ref({
  pending: 23,
  processing: 12,
  todayDue: 5,
  overdue: 3
})

const alertFilter = ref({
  status: '',
  level: '',
  type: ''
})

const alertPagination = ref({
  page: 1,
  size: 10,
  total: 0
})

const alertTasks = ref([
  {
    id: 'ALT20240115001',
    alertId: 'ALT20240115001',
    type: '财务预警',
    title: '资产负债率超过预警阈值',
    target: 'XX集团有限公司',
    level: '严重',
    createTime: '2024-01-15 10:30:00',
    deadline: '2024-01-17 10:30:00',
    status: 'pending'
  },
  {
    id: 'ALT20240115002',
    alertId: 'ALT20240115002',
    type: '交易预警',
    title: '疑似关联交易',
    target: 'YY供应链公司',
    level: '高',
    createTime: '2024-01-15 09:15:00',
    deadline: '2024-01-16 09:15:00',
    status: 'processing'
  }
])

// 权限审核数据
const permissionStats = ref({
  pending: 8,
  todayNew: 3,
  weekCompleted: 15
})

const permissionFilter = ref({
  status: '',
  type: ''
})

const permissionPagination = ref({
  page: 1,
  size: 10,
  total: 0
})

const permissionTasks = ref([
  {
    id: 'PERM20240115001',
    taskId: 'PERM20240115001',
    type: '用户权限',
    title: '新增用户权限申请 - 张三',
    applicant: '李四',
    department: '财务部',
    applyTime: '2024-01-15 14:20:00',
    status: 'pending'
  },
  {
    id: 'PERM20240115002',
    taskId: 'PERM20240115002',
    type: '数据权限',
    title: '财务数据访问权限申请',
    applicant: '王五',
    department: '审计部',
    applyTime: '2024-01-15 11:30:00',
    status: 'pending'
  }
])

// 质量处置数据
const qualityStats = ref({
  pending: 14,
  processing: 6,
  monthCompleted: 32
})

const qualityFilter = ref({
  status: '',
  level: '',
  type: ''
})

const qualityPagination = ref({
  page: 1,
  size: 10,
  total: 0
})

const qualityTasks = ref([
  {
    id: 'QUAL20240115001',
    issueId: 'QUAL20240115001',
    type: '数据缺失',
    title: '成员企业财务数据缺失',
    level: '严重',
    source: '财务数据源',
    createTime: '2024-01-15 08:30:00',
    status: 'pending'
  },
  {
    id: 'QUAL20240115002',
    issueId: 'QUAL20240115002',
    type: '规则冲突',
    title: '信用风险规则配置冲突',
    level: '重要',
    source: '规则引擎',
    createTime: '2024-01-14 16:45:00',
    status: 'processing'
  }
])

// 手工任务数据
const manualFilter = ref({
  status: '',
  type: '',
  priority: ''
})

const manualPagination = ref({
  page: 1,
  size: 10,
  total: 0
})

const manualTasks = ref([
  {
    id: 'TASK20240115001',
    title: '完成月度风险评估报告',
    type: '报告',
    priority: '紧急',
    deadline: '2024-01-20 18:00:00',
    assignee: '张三',
    status: '进行中'
  },
  {
    id: 'TASK20240115002',
    title: '系统配置检查与维护',
    type: '维护',
    priority: '中',
    deadline: '2024-01-25 18:00:00',
    assignee: '李四',
    status: '待处理'
  }
])

// 详情对话框
const detailVisible = ref(false)
const currentTask = ref(null)

// 计算属性 - 过滤后的数据
const filteredAlertTasks = computed(() => {
  let result = alertTasks.value
  if (alertFilter.value.status) {
    result = result.filter(item => item.status === alertFilter.value.status)
  }
  if (alertFilter.value.level) {
    result = result.filter(item => item.level === alertFilter.value.level)
  }
  if (alertFilter.value.type) {
    result = result.filter(item => item.type === alertFilter.value.type)
  }
  alertPagination.value.total = result.length
  return result
})

const filteredPermissionTasks = computed(() => {
  let result = permissionTasks.value
  if (permissionFilter.value.status) {
    result = result.filter(item => item.status === permissionFilter.value.status)
  }
  if (permissionFilter.value.type) {
    result = result.filter(item => item.type === permissionFilter.value.type)
  }
  permissionPagination.value.total = result.length
  return result
})

const filteredQualityTasks = computed(() => {
  let result = qualityTasks.value
  if (qualityFilter.value.status) {
    result = result.filter(item => item.status === qualityFilter.value.status)
  }
  if (qualityFilter.value.level) {
    result = result.filter(item => item.level === qualityFilter.value.level)
  }
  if (qualityFilter.value.type) {
    result = result.filter(item => item.type === qualityFilter.value.type)
  }
  qualityPagination.value.total = result.length
  return result
})

const filteredManualTasks = computed(() => {
  let result = manualTasks.value
  if (manualFilter.value.status) {
    result = result.filter(item => item.status === manualFilter.value.status)
  }
  if (manualFilter.value.type) {
    result = result.filter(item => item.type === manualFilter.value.type)
  }
  if (manualFilter.value.priority) {
    result = result.filter(item => item.priority === manualFilter.value.priority)
  }
  manualPagination.value.total = result.length
  return result
})

// 辅助函数
const getAlertTypeColor = (type) => {
  const map = { '财务预警': 'danger', '交易预警': 'warning', '合规预警': 'primary', '风险预警': 'success' }
  return map[type] || 'info'
}

const getLevelColor = (level) => {
  const map = { '严重': 'danger', '高': 'warning', '中': 'primary', '低': 'info' }
  return map[level] || 'info'
}

const getAlertStatusColor = (status) => {
  const map = { pending: 'danger', processing: 'warning', completed: 'success' }
  return map[status] || 'info'
}

const getAlertStatusText = (status) => {
  const map = { pending: '待处理', processing: '处理中', completed: '已完成' }
  return map[status] || status
}

const getPermissionTypeColor = (type) => {
  const map = { '用户权限': 'primary', '角色权限': 'success', '数据权限': 'warning', '功能权限': 'info' }
  return map[type] || 'info'
}

const getPermissionStatusColor = (status) => {
  const map = { pending: 'warning', approved: 'success', rejected: 'danger' }
  return map[status] || 'info'
}

const getPermissionStatusText = (status) => {
  const map = { pending: '待审核', approved: '已通过', rejected: '已拒绝' }
  return map[status] || status
}

const getQualityTypeColor = (type) => {
  const map = { '数据缺失': 'danger', '数据错误': 'warning', '规则冲突': 'primary', '接口异常': 'info' }
  return map[type] || 'info'
}

const getQualityLevelColor = (level) => {
  const map = { '严重': 'danger', '重要': 'warning', '一般': 'info' }
  return map[level] || 'info'
}

const getQualityStatusColor = (status) => {
  const map = { pending: 'danger', processing: 'warning', completed: 'success' }
  return map[status] || 'info'
}

const getQualityStatusText = (status) => {
  const map = { pending: '待处置', processing: '处置中', completed: '已完成' }
  return map[status] || status
}

const getManualPriorityType = (priority) => {
  const map = { '紧急': 'danger', '高': 'warning', '中': 'primary', '低': 'info' }
  return map[priority] || 'info'
}

const getManualStatusType = (status) => {
  const map = { '待处理': 'info', '进行中': 'warning', '已完成': 'success' }
  return map[status] || 'info'
}

const getStatusColor = (status) => {
  const map = { '待处理': 'info', '进行中': 'warning', '已完成': 'success' }
  return map[status] || 'info'
}

// 操作处理函数
const handleRefresh = () => {
  ElMessage.success('刷新成功')
}

const handleAddTask = () => {
  ElMessage.info('新建任务功能开发中')
}

const handleAlertView = (row) => {
  currentTask.value = row
  detailVisible.value = true
}

const handleAlertProcess = (row) => {
  ElMessage.success(`开始处理预警：${row.alertId}`)
}

const handleAlertComplete = (row) => {
  ElMessage.success(`预警已完成：${row.alertId}`)
}

const handlePermissionView = (row) => {
  currentTask.value = row
  detailVisible.value = true
}

const handlePermissionApprove = (row) => {
  ElMessage.success(`已通过权限申请：${row.taskId}`)
}

const handlePermissionReject = (row) => {
  ElMessage.success(`已拒绝权限申请：${row.taskId}`)
}

const handleQualityView = (row) => {
  currentTask.value = row
  detailVisible.value = true
}

const handleQualityStart = (row) => {
  ElMessage.success(`开始处置质量问题：${row.issueId}`)
}

const handleQualityComplete = (row) => {
  ElMessage.success(`质量问题已完成处置：${row.issueId}`)
}

const handleManualView = (row) => {
  currentTask.value = row
  detailVisible.value = true
}

const handleManualStart = (row) => {
  ElMessage.success(`开始任务：${row.title}`)
}

const handleManualComplete = (row) => {
  ElMessage.success(`任务已完成：${row.title}`)
}

const handleProcessTask = () => {
  detailVisible.value = false
  ElMessage.success('开始处理任务')
}
</script>

<style scoped lang="scss">
.message-tasks {
  .stats-row {
    margin-bottom: 20px;

    .stat-card {
      margin-bottom: 10px;
      transition: all 0.3s;

      &:hover {
        transform: translateY(-2px);
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
      }

      .stat-content {
        display: flex;
        align-items: center;
        padding: 10px;

        .stat-icon {
          width: 48px;
          height: 48px;
          border-radius: 8px;
          display: flex;
          align-items: center;
          justify-content: center;
          margin-right: 15px;
        }

        .stat-info {
          flex: 1;

          .stat-value {
            font-size: 24px;
            font-weight: bold;
            margin-bottom: 4px;
          }

          .stat-label {
            font-size: 14px;
            color: #909399;
          }
        }
      }
    }
  }

  .main-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .header-actions {
        display: flex;
        gap: 10px;
      }
    }

    .task-tabs {
      ::v-deep(.el-tabs__content) {
        padding-top: 20px;
      }

      .tab-label {
        display: flex;
        align-items: center;
        gap: 5px;

        .tab-badge {
          margin-left: 5px;
        }
      }
    }

    .alert-stats {
      margin-bottom: 20px;
      padding: 15px;
      background: #f5f7fa;
      border-radius: 4px;

      .alert-stat-item {
        text-align: center;
        padding: 15px;
        background: #fff;
        border-radius: 4px;
        border: 1px solid #e4e7ed;

        .label {
          display: block;
          font-size: 14px;
          color: #909399;
          margin-bottom: 8px;
        }

        .value {
          display: block;
          font-size: 24px;
          font-weight: bold;
          color: #409eff;
        }

        &.warning .value {
          color: #e6a23c;
        }

        &.danger .value {
          color: #f56c6c;
        }

        &.success .value {
          color: #67c23a;
        }
      }
    }

    .filter-bar {
      margin-bottom: 20px;
      padding: 15px;
      background: #f5f7fa;
      border-radius: 4px;
      display: flex;
      gap: 10px;
      flex-wrap: wrap;
    }
  }
}

// 响应式布局
@media (max-width: 768px) {
  .message-tasks {
    .stats-row,
    .alert-stats {
      .el-col {
        margin-bottom: 10px;
      }
    }

    .filter-bar {
      flex-direction: column;

      .el-select {
        width: 100% !important;
      }
    }
  }
}
</style>
