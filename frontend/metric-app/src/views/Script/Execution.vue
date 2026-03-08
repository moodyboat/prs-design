<template>
  <div class="script-execution">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>脚本执行</span>
          <el-button type="primary" @click="handleRefresh">
            <el-icon><Refresh /></el-icon>
            刷新
          </el-button>
        </div>
      </template>

      <el-alert
        type="info"
        :closable="false"
        style="margin-bottom: 20px"
      >
        <template #title>
          <strong>说明：</strong>
        </template>
        <div style="margin-top: 8px">
          此页面显示脚本执行的历史记录。您可以查看执行状态、执行时间、影响行数等信息。
        </div>
      </el-alert>

      <!-- 筛选表单 -->
      <el-form :model="queryParams" inline class="search-form">
        <el-form-item label="执行状态">
          <el-select v-model="queryParams.execStatus" placeholder="全部" clearable>
            <el-option label="运行中" value="RUNNING" />
            <el-option label="成功" value="SUCCESS" />
            <el-option label="失败" value="FAILED" />
          </el-select>
        </el-form-item>
        <el-form-item label="执行类型">
          <el-select v-model="queryParams.execType" placeholder="全部" clearable>
            <el-option label="手工执行" value="MANUAL" />
            <el-option label="调度执行" value="SCHEDULE" />
          </el-select>
        </el-form-item>
        <el-form-item label="执行日期">
          <el-date-picker
            v-model="queryParams.execDate"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>

      <!-- 数据表格 -->
      <el-table
        v-loading="loading"
        :data="tableData"
        border
        stripe
        style="width: 100%; margin-top: 20px"
      >
        <el-table-column prop="scriptId" label="脚本ID" width="100" />
        <el-table-column prop="execDate" label="执行日期" width="120" />
        <el-table-column prop="execType" label="执行类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.execType === 'MANUAL' ? 'primary' : 'success'">
              {{ row.execType === 'MANUAL' ? '手工' : '调度' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="execStatus" label="执行状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag
              :type="getStatusType(row.execStatus)"
              :effect="row.execStatus === 'RUNNING' ? 'dark' : 'light'"
            >
              {{ getStatusText(row.execStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="execStartTime" label="开始时间" width="180" />
        <el-table-column prop="execEndTime" label="结束时间" width="180" />
        <el-table-column prop="execDurationMs" label="耗时(ms)" width="100" align="right">
          <template #default="{ row }">
            {{ row.execDurationMs ? row.execDurationMs.toLocaleString() : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="affectedRows" label="影响行数" width="100" align="right">
          <template #default="{ row }">
            {{ row.affectedRows ? row.affectedRows.toLocaleString() : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="executedBy" label="执行人" width="120" />
        <el-table-column label="操作" width="140" fixed="right" align="center">
          <template #default="{ row }">
            <div class="operation-buttons">
              <el-button
                v-if="row.execStatus === 'FAILED'"
                type="danger"
                link
                @click="showError(row)"
              >
                <el-icon><Warning /></el-icon>
                查看错误
              </el-button>
              <el-button
                v-else
                type="primary"
                link
                @click="showDetail(row)"
              >
                <el-icon><View /></el-icon>
                详情
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="queryParams.current"
        v-model:page-size="queryParams.size"
        :total="total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        style="margin-top: 20px; justify-content: flex-end"
        @size-change="handleQuery"
        @current-change="handleQuery"
      />
    </el-card>

    <!-- 错误信息对话框 -->
    <el-dialog
      v-model="errorDialogVisible"
      title="错误信息"
      width="60%"
      :close-on-click-modal="false"
    >
      <el-alert type="error" :closable="false">
        <pre style="white-space: pre-wrap; word-wrap: break-word">{{ currentError }}</pre>
      </el-alert>
      <template #footer>
        <el-button @click="errorDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="copyError">
          <el-icon><CopyDocument /></el-icon>
          复制错误信息
        </el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="执行详情"
      width="60%"
      :close-on-click-modal="false"
    >
      <el-descriptions v-if="currentDetail" :column="2" border>
        <el-descriptions-item label="脚本ID">{{ currentDetail.scriptId }}</el-descriptions-item>
        <el-descriptions-item label="执行日期">{{ currentDetail.execDate }}</el-descriptions-item>
        <el-descriptions-item label="执行类型">
          <el-tag :type="currentDetail.execType === 'MANUAL' ? 'primary' : 'success'">
            {{ currentDetail.execType === 'MANUAL' ? '手工执行' : '调度执行' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="执行状态">
          <el-tag :type="getStatusType(currentDetail.execStatus)">
            {{ getStatusText(currentDetail.execStatus) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="开始时间">{{ currentDetail.execStartTime }}</el-descriptions-item>
        <el-descriptions-item label="结束时间">{{ currentDetail.execEndTime }}</el-descriptions-item>
        <el-descriptions-item label="执行耗时">{{ currentDetail.execDurationMs }} ms</el-descriptions-item>
        <el-descriptions-item label="影响行数">{{ currentDetail.affectedRows }}</el-descriptions-item>
        <el-descriptions-item label="执行人">{{ currentDetail.executedBy }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ currentDetail.createdTime }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  Refresh,
  Search,
  Warning,
  View,
  CopyDocument
} from '@element-plus/icons-vue'
import { listScriptExecLogs } from '@/api/script'

// 数据定义
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const errorDialogVisible = ref(false)
const detailDialogVisible = ref(false)
const currentError = ref('')
const currentDetail = ref(null)

const queryParams = reactive({
  current: 1,
  size: 10,
  scriptCode: '',
  execStatus: '',
  createdBy: ''
})

// 方法
const getStatusType = (status) => {
  const types = {
    RUNNING: 'warning',
    SUCCESS: 'success',
    FAILED: 'danger'
  }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = {
    RUNNING: '运行中',
    SUCCESS: '成功',
    FAILED: '失败'
  }
  return texts[status] || status
}

const handleQuery = async () => {
  loading.value = true
  try {
    const response = await listScriptExecLogs(queryParams)
    tableData.value = response.records || []
    total.value = response.total || 0
  } catch (error) {
    console.error('查询失败:', error)
    ElMessage.error('查询失败：' + (error.message || '未知错误'))
  } finally {
    loading.value = false
  }
}

const handleReset = () => {
  queryParams.current = 1
  queryParams.execStatus = ''
  queryParams.execType = ''
  queryParams.execDate = null
  handleQuery()
}

const handleRefresh = () => {
  handleQuery()
  ElMessage.success('已刷新')
}

const showError = (row) => {
  currentError.value = row.errorMessage || '无错误信息'
  errorDialogVisible.value = true
}

const showDetail = (row) => {
  currentDetail.value = row
  detailDialogVisible.value = true
}

const copyError = () => {
  navigator.clipboard.writeText(currentError.value).then(() => {
    ElMessage.success('错误信息已复制到剪贴板')
  }).catch(() => {
    ElMessage.error('复制失败')
  })
}

// 生命周期
onMounted(() => {
  handleQuery()
})
</script>

<style scoped>
.script-execution {
  height: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 10px;
}

:deep(.el-form-item) {
  margin-bottom: 10px;
}

:deep(.el-table) {
  font-size: 13px;
}

:deep(.el-pagination) {
  display: flex;
}

pre {
  margin: 0;
  font-family: 'Courier New', monospace;
  font-size: 13px;
}
</style>
