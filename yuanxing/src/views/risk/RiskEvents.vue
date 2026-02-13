<template>
  <div class="risk-events">
    <el-card shadow="hover" class="header-card">
      <div class="card-header">
        <div class="title-section">
          <h2>风险事件清单</h2>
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
      <el-col :xs="12" :sm="6" v-for="stat in stats" :key="stat.id">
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
      <el-table :data="filteredEvents" stripe v-loading="loading">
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
            <el-tag :type="getLevelTagType(row.riskLevel)" effect="dark">
              {{ row.riskLevel }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="department" label="责任部门" width="120" />
        <el-table-column prop="status" label="处置状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)">{{ getStatusName(row.status) }}</el-tag>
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
        v-model:current-page="pagination.currentPage"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Download, Refresh, Document } from '@element-plus/icons-vue'

const filterForm = reactive({
  eventType: '',
  riskLevel: '',
  status: '',
  dateRange: []
})

const pagination = reactive({
  currentPage: 1,
  pageSize: 20,
  total: 0
})

const loading = ref(false)

const stats = ref([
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
  return allEvents.value.slice(0, pagination.pageSize)
})

pagination.total = allEvents.value.length

const getEventTypeName = (type) => {
  const map = {
    credit: '信用风险',
    market: '市场风险',
    operational: '操作风险',
    compliance: '合规风险'
  }
  return map[type] || type
}

const getLevelTagType = (level) => {
  const map = { 高: 'danger', 中: 'warning', 低: 'info' }
  return map[level] || 'info'
}

const getStatusTagType = (status) => {
  const map = { pending: 'warning', processing: 'primary', completed: 'success' }
  return map[status] || 'info'
}

const getStatusName = (status) => {
  const map = { pending: '待处置', processing: '处置中', completed: '已完成' }
  return map[status] || status
}

const handleFilter = () => {
  loading.value = true
  setTimeout(() => {
    loading.value = false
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
  loading.value = true
  setTimeout(() => {
    loading.value = false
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

const handleSizeChange = (val) => {
  pagination.pageSize = val
}

const handleCurrentChange = (val) => {
  pagination.currentPage = val
}
</script>

<style scoped lang="scss">
.risk-events {
  .header-card {
    margin-bottom: 20px;
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      .title-section h2 { margin: 0 0 8px 0; font-size: 20px; font-weight: 600; color: #333; }
      .subtitle { margin: 0; font-size: 13px; color: #999; }
      .action-section { display: flex; gap: 12px; }
    }
  }

  .filter-card { margin-bottom: 20px; }

  .stats-row { margin-bottom: 20px; }
  .stat-card {
    margin-bottom: 20px;
    text-align: center;
    &.stat-primary { border-left: 4px solid #409eff; }
    &.stat-warning { border-left: 4px solid #e6a23c; }
    &.stat-info { border-left: 4px solid #909399; }
    &.stat-success { border-left: 4px solid #67c23a; }
    .stat-value { font-size: 28px; font-weight: 600; color: #409eff; margin-bottom: 8px; }
    .stat-label { font-size: 14px; color: #666; }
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
}
</style>
