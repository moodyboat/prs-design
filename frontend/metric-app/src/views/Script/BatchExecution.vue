<template>
  <div class="batch-execution">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>脚本批量执行</span>
        </div>
      </template>

      <el-alert
        type="info"
        :closable="false"
        style="margin-bottom: 20px"
      >
        <template #title>
          <strong>执行说明：</strong>
        </template>
        <div style="margin-top: 8px">
          <strong>层级执行顺序：</strong>L0 (基础指标) → L1 (一级复合) → L2 (二级复合) → L3 (三级复合)<br>
          系统将按层级依赖关系自动执行所有启用的脚本
        </div>
      </el-alert>

      <!-- 执行配置 -->
      <el-form :model="executionConfig" label-width="140px" style="max-width: 800px">
        <el-divider content-position="left">
          <el-icon><Setting /></el-icon>
          执行配置
        </el-divider>

        <el-form-item label="执行层级" required>
          <el-checkbox-group v-model="executionConfig.levels">
            <el-checkbox :label="0">L0 - 基础指标</el-checkbox>
            <el-checkbox :label="1">L1 - 一级复合</el-checkbox>
            <el-checkbox :label="2">L2 - 二级复合</el-checkbox>
            <el-checkbox :label="3">L3 - 三级复合</el-checkbox>
          </el-checkbox-group>
          <div class="form-tip">
            选择要执行的指标层级，系统将按依赖顺序自动执行
          </div>
        </el-form-item>

        <el-form-item label="执行模式" required>
          <el-radio-group v-model="executionConfig.mode">
            <el-radio value="single">单日执行</el-radio>
            <el-radio value="range">日期范围执行</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item v-if="executionConfig.mode === 'single'" label="执行日期" required>
          <el-date-picker
            v-model="executionConfig.execDate"
            type="date"
            placeholder="选择执行日期"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
          <div class="form-tip">
            选择要执行的ETL日期
          </div>
        </el-form-item>

        <el-form-item v-if="executionConfig.mode === 'range'" label="日期范围" required>
          <el-date-picker
            v-model="executionConfig.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
          <div class="form-tip">
            系统将按日期顺序逐日执行所有脚本
          </div>
        </el-form-item>

        <el-form-item label="执行选项">
          <el-checkbox v-model="executionConfig.stopOnError">遇到错误时停止</el-checkbox>
          <el-checkbox v-model="executionConfig.dryRun">试运行（不实际执行）</el-checkbox>
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            size="large"
            :loading="executing"
            @click="handleExecute"
            style="width: 200px"
          >
            <el-icon><VideoPlay /></el-icon>
            开始执行
          </el-button>
          <el-button
            v-if="executing"
            type="danger"
            size="large"
            @click="handleStop"
          >
            <el-icon><VideoPause /></el-icon>
            停止执行
          </el-button>
        </el-form-item>
      </el-form>

      <!-- 执行进度 -->
      <el-divider content-position="left">
        <el-icon><DataLine /></el-icon>
        执行进度
      </el-divider>

      <el-card v-if="executionStatus.total > 0" shadow="never" style="margin-bottom: 20px">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-statistic title="总任务数" :value="executionStatus.total" />
          </el-col>
          <el-col :span="6">
            <el-statistic title="已完成" :value="executionStatus.completed">
              <template #suffix>
                <span style="font-size: 14px; color: #67C23A">✓</span>
              </template>
            </el-statistic>
          </el-col>
          <el-col :span="6">
            <el-statistic title="执行中" :value="executionStatus.running">
              <template #suffix>
                <span style="font-size: 14px; color: #E6A23C">⟳</span>
              </template>
            </el-statistic>
          </el-col>
          <el-col :span="6">
            <el-statistic title="失败" :value="executionStatus.failed">
              <template #suffix>
                <span style="font-size: 14px; color: #F56C6C">✗</span>
              </template>
            </el-statistic>
          </el-col>
        </el-row>

        <el-progress
          :percentage="progressPercentage"
          :status="progressStatus"
          :stroke-width="20"
          style="margin-top: 20px"
        />
      </el-card>

      <!-- 执行日志 -->
      <el-table
        v-if="executionLogs.length > 0"
        :data="executionLogs"
        border
        max-height="400"
        style="width: 100%"
      >
        <el-table-column prop="level" label="层级" width="80" align="center">
          <template #default="{ row }">
            <el-tag size="small" :type="getLevelType(row.level)">L{{ row.level }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="scriptName" label="脚本名称" width="200" />
        <el-table-column prop="execDate" label="执行日期" width="120" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="duration" label="耗时(ms)" width="100" align="right">
          <template #default="{ row }">
            {{ row.duration || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="affectedRows" label="影响行数" width="100" align="right">
          <template #default="{ row }">
            {{ row.affectedRows || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="message" label="执行信息" show-overflow-tooltip />
      </el-table>

      <!-- 执行结果汇总 -->
      <el-card v-if="executionResult" shadow="never" style="margin-top: 20px">
        <template #header>
          <div style="display: flex; justify-content: space-between; align-items: center">
            <span>执行结果汇总</span>
            <el-button type="primary" link @click="exportResult">
              <el-icon><Download /></el-icon>
              导出报告
            </el-button>
          </div>
        </template>

        <el-descriptions :column="3" border>
          <el-descriptions-item label="执行模式">
            {{ executionConfig.mode === 'single' ? '单日执行' : '日期范围执行' }}
          </el-descriptions-item>
          <el-descriptions-item label="执行日期">
            {{ executionConfig.mode === 'single' ? executionConfig.execDate :
               `${executionConfig.dateRange[0]} 至 ${executionConfig.dateRange[1]}` }}
          </el-descriptions-item>
          <el-descriptions-item label="执行层级">
            L{{ executionConfig.levels.join(', L') }}
          </el-descriptions-item>
          <el-descriptions-item label="开始时间">
            {{ executionResult.startTime }}
          </el-descriptions-item>
          <el-descriptions-item label="结束时间">
            {{ executionResult.endTime || '执行中...' }}
          </el-descriptions-item>
          <el-descriptions-item label="总耗时">
            {{ executionResult.totalDuration || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="成功数">
            <el-tag type="success">{{ executionResult.successCount }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="失败数">
            <el-tag type="danger">{{ executionResult.failedCount }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="成功率">
            <el-progress
              :percentage="executionResult.successRate"
              :color="getProgressColor(executionResult.successRate)"
              :stroke-width="15"
            />
          </el-descriptions-item>
        </el-descriptions>
      </el-card>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Setting,
  VideoPlay,
  VideoPause,
  DataLine,
  Download
} from '@element-plus/icons-vue'

// 数据定义
const executing = ref(false)
const executionConfig = reactive({
  levels: [0, 1, 2, 3],
  mode: 'single',
  execDate: new Date().toISOString().split('T')[0],
  dateRange: [],
  stopOnError: true,
  dryRun: false
})

const executionStatus = reactive({
  total: 0,
  completed: 0,
  running: 0,
  failed: 0
})

const executionLogs = ref([])
const executionResult = ref(null)

const progressPercentage = computed(() => {
  if (executionStatus.total === 0) return 0
  return Math.round((executionStatus.completed / executionStatus.total) * 100)
})

const progressStatus = computed(() => {
  if (executionStatus.failed > 0) return 'exception'
  if (executionStatus.completed === executionStatus.total && executionStatus.total > 0) return 'success'
  return ''
})

// 方法
const getLevelType = (level) => {
  const types = { 0: 'success', 1: 'primary', 2: 'warning', 3: 'danger' }
  return types[level] || 'info'
}

const getStatusType = (status) => {
  const types = {
    PENDING: 'info',
    RUNNING: 'warning',
    SUCCESS: 'success',
    FAILED: 'danger'
  }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = {
    PENDING: '待执行',
    RUNNING: '执行中',
    SUCCESS: '成功',
    FAILED: '失败'
  }
  return texts[status] || status
}

const getProgressColor = (percentage) => {
  if (percentage >= 90) return '#67C23A'
  if (percentage >= 70) return '#E6A23C'
  return '#F56C6C'
}

const validateConfig = () => {
  if (executionConfig.levels.length === 0) {
    ElMessage.warning('请至少选择一个执行层级')
    return false
  }

  if (executionConfig.mode === 'single' && !executionConfig.execDate) {
    ElMessage.warning('请选择执行日期')
    return false
  }

  if (executionConfig.mode === 'range' && (!executionConfig.dateRange || executionConfig.dateRange.length !== 2)) {
    ElMessage.warning('请选择日期范围')
    return false
  }

  return true
}

const handleExecute = async () => {
  if (!validateConfig()) return

  try {
    await ElMessageBox.confirm(
      executionConfig.mode === 'single'
        ? `确认执行 ${executionConfig.execDate} 的脚本吗？`
        : `确认执行 ${executionConfig.dateRange[0]} 至 ${executionConfig.dateRange[1]} 的脚本吗？`,
      '执行确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    startExecution()
  } catch {
    // 用户取消
  }
}

const startExecution = async () => {
  executing.value = true
  executionLogs.value = []
  executionResult.value = {
    startTime: new Date().toLocaleString(),
    endTime: null,
    totalDuration: null,
    successCount: 0,
    failedCount: 0,
    successRate: 0
  }

  // 模拟执行过程
  const mockScripts = [
    { level: 0, name: 'L0_存款余额脚本', date: '2026-02-17' },
    { level: 0, name: 'L0_贷款余额脚本', date: '2026-02-17' },
    { level: 1, name: 'L1_资产负债率脚本', date: '2026-02-17' },
    { level: 2, name: 'L2_综合评分脚本', date: '2026-02-17' }
  ]

  executionStatus.total = mockScripts.length
  executionStatus.completed = 0
  executionStatus.running = 0
  executionStatus.failed = 0

  for (const script of mockScripts) {
    if (!executing.value) break

    executionStatus.running = 1

    // 添加执行日志
    const log = {
      ...script,
      status: 'RUNNING',
      message: '正在执行...',
      duration: null,
      affectedRows: null
    }
    executionLogs.value.push(log)

    // 模拟执行延迟
    await new Promise(resolve => setTimeout(resolve, 1000 + Math.random() * 1000))

    // 模拟执行结果
    const success = Math.random() > 0.2 // 80%成功率
    log.status = success ? 'SUCCESS' : 'FAILED'
    log.duration = Math.floor(1000 + Math.random() * 3000)
    log.affectedRows = success ? Math.floor(100 + Math.random() * 1000) : 0
    log.message = success ? '执行成功' : '执行失败: 模拟错误'

    executionStatus.running = 0
    executionStatus.completed++
    if (!success) {
      executionStatus.failed++
    }

    if (!success && executionConfig.stopOnError) {
      ElMessage.error('执行失败，已停止后续执行')
      break
    }
  }

  // 更新执行结果
  executionResult.value.endTime = new Date().toLocaleString()
  executionResult.value.successCount = executionStatus.completed - executionStatus.failed
  executionResult.value.failedCount = executionStatus.failed
  executionResult.value.successRate = Math.round(
    (executionResult.value.successCount / executionStatus.total) * 100
  )

  executing.value = false
  ElMessage.success('批量执行完成')
}

const handleStop = () => {
  executing.value = false
  ElMessage.warning('已停止执行')
}

const exportResult = () => {
  if (!executionResult.value) return

  // 生成报告文本
  const report = `
脚本批量执行报告
================

执行时间: ${executionResult.value.startTime} - ${executionResult.value.endTime}
执行模式: ${executionConfig.mode === 'single' ? '单日执行' : '日期范围执行'}
执行日期: ${executionConfig.mode === 'single' ? executionConfig.execDate :
           `${executionConfig.dateRange[0]} 至 ${executionConfig.dateRange[1]}`}
执行层级: L${executionConfig.levels.join(', L')}

执行统计:
- 总任务数: ${executionStatus.total}
- 成功数: ${executionResult.value.successCount}
- 失败数: ${executionResult.value.failedCount}
- 成功率: ${executionResult.value.successRate}%

详细日志:
${executionLogs.value.map(log =>
  `[L${log.level}] ${log.scriptName} - ${log.status} - ${log.message}`
).join('\n')}
  `.trim()

  // 下载报告
  const blob = new Blob([report], { type: 'text/plain;charset=utf-8' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = `执行报告_${new Date().toISOString().split('T')[0]}.txt`
  link.click()
  URL.revokeObjectURL(url)

  ElMessage.success('报告已导出')
}
</script>

<style scoped>
.batch-execution {
  height: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.form-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 5px;
  line-height: 1.5;
}

:deep(.el-divider__text) {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  color: #303133;
}

:deep(.el-checkbox-group) {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

:deep(.el-statistic__content) {
  font-size: 24px;
  font-weight: 600;
}
</style>
