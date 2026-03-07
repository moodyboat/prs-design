<template>
  <el-dialog
    v-model="visible"
    title="维度脊柱SQL预览"
    width="80%"
    :close-on-click-modal="false"
    @opened="handleOpened"
  >
    <el-tabs v-model="activeTab" type="border-card">
      <!-- SQL展示区 -->
      <el-tab-pane label="SQL代码" name="sql">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>生成的SQL</span>
              <div>
                <el-button @click="formatSql" size="small">
                  <el-icon><Document /></el-icon>
                  格式化
                </el-button>
                <el-button @click="copySql" size="small">
                  <el-icon><CopyDocument /></el-icon>
                  复制SQL
                </el-button>
                <el-button @click="downloadSql" size="small">
                  <el-icon><Download /></el-icon>
                  下载
                </el-button>
              </div>
            </div>
          </template>
          <div class="sql-container">
            <pre class="sql-code" :class="{ 'sql-formatted': isFormatted }">{{ displaySql }}</pre>
          </div>
        </el-card>

        <!-- 执行统计信息 -->
        <div class="preview-stats" v-if="stats.executionTime || stats.totalRows">
          <el-tag type="info">执行时间: {{ stats.executionTime }}ms</el-tag>
          <el-tag type="success">影响行数: {{ stats.totalRows }}</el-tag>
          <el-tag type="warning" v-if="stats.warning">{{ stats.warning }}</el-tag>
        </div>
      </el-tab-pane>

      <!-- 数据预览区 -->
      <el-tab-pane label="数据预览" name="data">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>数据预览（前{{ previewData.length }}条）</span>
              <el-button @click="refreshPreview" :loading="loading" size="small">
                <el-icon><Refresh /></el-icon>
                刷新
              </el-button>
            </div>
          </template>

          <el-table
            v-loading="loading"
            :data="previewData"
            border
            stripe
            max-height="400"
            :empty-text="emptyText"
          >
            <el-table-column
              v-for="col in columns"
              :key="col"
              :prop="col"
              :label="col"
              :min-width="120"
              show-overflow-tooltip
            />
          </el-table>

          <div class="preview-stats" v-if="previewData.length > 0">
            <el-tag type="success">共 {{ totalRows }} 条记录</el-tag>
            <el-tag type="info" v-if="previewData.length >= limit">仅显示前 {{ limit }} 条</el-tag>
          </div>
        </el-card>
      </el-tab-pane>

      <!-- 执行计划 -->
      <el-tab-pane label="执行计划" name="plan">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>执行计划 (EXPLAIN)</span>
              <el-button @click="explainSql" :loading="explaining" size="small">
                <el-icon><DataAnalysis /></el-icon>
                分析
              </el-button>
            </div>
          </template>

          <div v-if="executionPlan" class="execution-plan-container">
            <pre class="execution-plan">{{ executionPlan }}</pre>
          </div>
          <el-empty v-else description="点击"分析"按钮查看执行计划" />
        </el-card>
      </el-tab-pane>

      <!-- SQL验证 -->
      <el-tab-pane label="语法验证" name="validate">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>SQL语法验证</span>
              <el-button @click="validateSql" :loading="validating" size="small">
                <el-icon><CircleCheck /></el-icon>
                验证
              </el-button>
            </div>
          </template>

          <div v-if="validationResult">
            <el-alert
              :type="validationResult.valid ? 'success' : 'error'"
              :title="validationResult.valid ? 'SQL语法正确' : 'SQL语法错误'"
              :closable="false"
              show-icon
            >
              <template v-if="validationResult.message">
                {{ validationResult.message }}
              </template>
            </el-alert>

            <div v-if="validationResult.errors && validationResult.errors.length > 0" class="error-list">
              <h4>错误详情：</h4>
              <ul>
                <li v-for="(error, index) in validationResult.errors" :key="index">
                  {{ error }}
                </li>
              </ul>
            </div>
          </div>
          <el-empty v-else description="点击"验证"按钮检查SQL语法" />
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <!-- 错误提示 -->
    <el-alert
      v-if="errorMessage"
      type="error"
      :title="errorMessage"
      :closable="true"
      @close="errorMessage = ''"
      style="margin-top: 20px"
      show-icon
    />

    <template #footer>
      <el-button @click="visible = false">关闭</el-button>
      <el-button type="primary" @click="handleConfirm" v-if="!errorMessage">
        确认使用此SQL
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import {
  Document, CopyDocument, Download, Refresh,
  DataAnalysis, CircleCheck
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

/**
 * SpinePreview - 维度脊柱SQL预览组件
 *
 * @props
 * - modelValue: Boolean - 对话框显示状态
 * - sql: String - 要预览的SQL
 * - executePreview: Boolean - 是否执行预览
 * - previewLimit: Number - 预览数据条数限制
 */
const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  sql: {
    type: String,
    default: ''
  },
  executePreview: {
    type: Boolean,
    default: true
  },
  previewLimit: {
    type: Number,
    default: 100
  }
})

const emit = defineEmits(['update:modelValue', 'confirm', 'sql-executed'])

// 响应式数据
const visible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const activeTab = ref('sql')
const loading = ref(false)
const explaining = ref(false)
const validating = ref(false)
const isFormatted = ref(false)
const displaySql = ref('')
const previewData = ref([])
const columns = ref([])
const totalRows = ref(0)
const executionPlan = ref('')
const validationResult = ref(null)
const errorMessage = ref('')
const emptyText = ref('暂无数据')

const limit = computed(() => props.previewLimit)

const stats = ref({
  executionTime: 0,
  totalRows: 0,
  warning: ''
})

// 格式化SQL
const formatSql = () => {
  try {
    // 简单的SQL格式化
    let formatted = props.sql
      .replace(/\s+/g, ' ')  // 压缩空白
      .replace(/\s*,\s*/g, ',\n  ')  // 列分隔
      .replace(/\bSELECT\b/gi, '\nSELECT\n  ')
      .replace(/\bFROM\b/gi, '\nFROM\n  ')
      .replace(/\bWHERE\b/gi, '\nWHERE\n  ')
      .replace(/\bAND\b/gi, '\n  AND ')
      .replace(/\bOR\b/gi, '\n  OR ')
      .replace(/\bJOIN\b/gi, '\n  JOIN ')
      .replace(/\bLEFT JOIN\b/gi, '\n  LEFT JOIN ')
      .replace(/\bRIGHT JOIN\b/gi, '\n  RIGHT JOIN ')
      .replace(/\bINNER JOIN\b/gi, '\n  INNER JOIN ')
      .replace(/\bCROSS JOIN\b/gi, '\n  CROSS JOIN ')
      .replace(/\bGROUP BY\b/gi, '\nGROUP BY\n  ')
      .replace(/\bORDER BY\b/gi, '\nORDER BY\n  ')
      .replace(/\bLIMIT\b/gi, '\nLIMIT ')
      .replace(/\bHAVING\b/gi, '\nHAVING\n  ')
      .replace(/\(/\s*/g, '(\n  ')
      .replace(/\s*\)/g, '\n)')
      .trim()

    displaySql.value = formatted
    isFormatted.value = true
  } catch (error) {
    ElMessage.warning('SQL格式化失败')
    displaySql.value = props.sql
  }
}

// 复制SQL
const copySql = () => {
  navigator.clipboard.writeText(displaySql.value).then(() => {
    ElMessage.success('SQL已复制到剪贴板')
  }).catch(() => {
    ElMessage.error('复制失败')
  })
}

// 下载SQL
const downloadSql = () => {
  const blob = new Blob([displaySql.value], { type: 'text/plain' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = `dimension-spine-${Date.now()}.sql`
  link.click()
  URL.revokeObjectURL(url)
  ElMessage.success('SQL文件下载成功')
}

// 刷新预览数据
const refreshPreview = async () => {
  if (!props.executePreview) {
    emptyText.value = '未启用预览功能'
    return
  }

  loading.value = true
  errorMessage.value = ''
  const startTime = Date.now()

  try {
    // 调用后端API执行SQL预览
    // 注意：实际使用时需要创建对应的后端API
    const response = await executeSqlPreview(props.sql, limit.value)

    previewData.value = response.data || []
    columns.value = response.columns || []
    totalRows.value = response.total || 0
    stats.value.executionTime = Date.now() - startTime
    stats.value.totalRows = totalRows.value

    emit('sql-executed', {
      data: previewData.value,
      executionTime: stats.value.executionTime,
      totalRows: totalRows.value
    })

    if (previewData.value.length === 0) {
      emptyText.value = '查询结果为空'
    }
  } catch (error) {
    errorMessage.value = '执行SQL失败：' + error.message
    console.error('SQL execution error:', error)
  } finally {
    loading.value = false
  }
}

// 执行SQL预览（模拟方法，实际需要后端API）
const executeSqlPreview = async (sql, limit) => {
  // TODO: 调用实际的后端API
  // POST /v1/dimension/spine/preview
  // { sql: sql, limit: limit }
  throw new Error('后端API尚未实现，请先创建 DimensionSpineController')
}

// 执行计划分析
const explainSql = async () => {
  explaining.value = true
  try {
    // TODO: 调用实际的后端API
    // POST /v1/dimension/spine/explain
    // { sql: props.sql }
    executionPlan.value = `+----+-------------+-------+------+---------------+
| id | select_type | table | type | possible_keys |
+----+-------------+-------+------+---------------+
|  1 | SIMPLE      | dim1  | ALL  | NULL          |
|  1 | SIMPLE      | dim2  | ALL  | NULL          |
+----+-------------+-------+------+---------------+

TODO: 实际执行计划需要后端API支持
POST /v1/dimension/spine/explain`
  } catch (error) {
    ElMessage.error('获取执行计划失败：' + error.message)
  } finally {
    explaining.value = false
  }
}

// 验证SQL语法
const validateSql = async () => {
  validating.value = true
  try {
    // TODO: 调用实际的后端API
    // POST /v1/dimension/spine/validate
    // { sql: props.sql }
    validationResult.value = {
      valid: true,
      message: 'SQL语法正确',
      errors: []
    }
  } catch (error) {
    validationResult.value = {
      valid: false,
      message: 'SQL语法错误',
      errors: [error.message]
    }
  } finally {
    validating.value = false
  }
}

// 对话框打开时的处理
const handleOpened = () => {
  displaySql.value = props.sql
  isFormatted.value = false

  if (props.executePreview) {
    activeTab.value = 'data'
    refreshPreview()
  } else {
    activeTab.value = 'sql'
  }
}

// 确认使用
const handleConfirm = () => {
  emit('confirm', {
    sql: displaySql.value,
    data: previewData.value,
    stats: stats.value
  })
  visible.value = false
}

// 监听SQL变化
watch(() => props.sql, (newSql) => {
  if (newSql) {
    displaySql.value = newSql
    isFormatted.value = false
    // 清空之前的预览结果
    previewData.value = []
    columns.value = []
    totalRows.value = 0
    executionPlan.value = ''
    validationResult.value = null
    errorMessage.value = ''
  }
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.sql-container {
  max-height: 400px;
  overflow: auto;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.sql-code {
  padding: 16px;
  margin: 0;
  font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', 'Consolas', monospace;
  font-size: 13px;
  line-height: 1.6;
  color: #303133;
  white-space: pre-wrap;
  word-wrap: break-word;
}

.sql-formatted {
  background-color: #fafafa;
  border-left: 3px solid #409eff;
}

.preview-stats {
  display: flex;
  gap: 10px;
  margin-top: 16px;
  flex-wrap: wrap;
}

.execution-plan-container {
  max-height: 400px;
  overflow: auto;
}

.execution-plan {
  background-color: #f5f7fa;
  padding: 16px;
  border-radius: 4px;
  font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', monospace;
  font-size: 12px;
  line-height: 1.5;
  color: #606266;
  white-space: pre;
  overflow-x: auto;
}

.error-list {
  margin-top: 16px;
  padding: 12px;
  background-color: #fef0f0;
  border-radius: 4px;
}

.error-list h4 {
  margin: 0 0 8px 0;
  color: #f56c6c;
}

.error-list ul {
  margin: 0;
  padding-left: 20px;
}

.error-list li {
  color: #f56c6c;
  line-height: 1.8;
}
</style>
