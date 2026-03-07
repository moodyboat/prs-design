<template>
  <div class="report-viewer">
    <!-- 报表配置 -->
    <el-card shadow="never" class="config-card">
      <template #header>
        <div class="card-header">
          <span>报表配置</span>
          <el-button type="primary" @click="handleGenerateReport" :loading="loading">
            <el-icon><Document /></el-icon>
            生成报表
          </el-button>
        </div>
      </template>

      <el-form :model="reportConfig" label-width="120px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="选择指标" required>
              <MetricSelector
                v-model="reportConfig.metricCodes"
                mode="multiple"
                placeholder="请选择要生成报表的指标"
              />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="时间范围">
              <el-date-picker
                v-model="reportConfig.dateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="行维度">
              <el-select
                v-model="reportConfig.rowDimensions"
                multiple
                placeholder="选择行维度（用于分组）"
                style="width: 100%"
              >
                <el-option
                  v-for="dim in availableDimensions"
                  :key="dim.fieldCode"
                  :label="dim.fieldName"
                  :value="dim.fieldCode"
                />
              </el-select>
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="报表类型">
              <el-select v-model="reportConfig.reportType" placeholder="选择报表类型" style="width: 100%">
                <el-option label="表格" value="TABLE" />
                <el-option label="图表" value="CHART" />
                <el-option label="透视表" value="PIVOT" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="显示百分比">
              <el-switch v-model="reportConfig.showPercentage" />
            </el-form-item>
          </el-col>

          <el-col :span="8">
            <el-form-item label="显示环比">
              <el-switch v-model="reportConfig.showYoY" />
            </el-form-item>
          </el-col>

          <el-col :span="8">
            <el-form-item label="分页大小">
              <el-input-number
                v-model="reportConfig.pageSize"
                :min="0"
                :max="1000"
                :step="10"
                placeholder="0表示不分页"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
    </el-card>

    <!-- 报表数据展示 -->
    <el-card shadow="never" class="report-card" v-if="reportData">
      <template #header>
        <div class="card-header">
          <span>报表数据</span>
          <div class="header-actions">
            <el-tag type="info" v-if="reportData.statistics">
              生成耗时: {{ reportData.statistics.generationTime }}ms
            </el-tag>
            <el-button type="primary" link @click="exportReport">
              <el-icon><Download /></el-icon>
              导出报表
            </el-button>
          </div>
        </div>
      </template>

      <!-- 统计信息 -->
      <div class="statistics-bar" v-if="reportData.statistics">
        <el-descriptions :column="4" size="small" border>
          <el-descriptions-item label="总行数">
            {{ reportData.statistics.totalRows }}
          </el-descriptions-item>
          <el-descriptions-item label="总列数">
            {{ reportData.statistics.totalColumns }}
          </el-descriptions-item>
          <el-descriptions-item label="时间范围">
            {{ reportData.statistics.dateRange }}
          </el-descriptions-item>
          <el-descriptions-item label="报表类型">
            {{ reportData.reportType }}
          </el-descriptions-item>
        </el-descriptions>
      </div>

      <!-- 总计行 -->
      <div class="totals-bar" v-if="reportData.totals">
        <span class="totals-label">总计：</span>
        <el-tag
          v-for="(value, key) in reportData.totals"
          :key="key"
          type="success"
          style="margin-left: 10px"
        >
          {{ key }}: {{ formatNumber(value) }}
        </el-tag>
      </div>

      <!-- 数据表格 -->
      <el-table
        :data="reportData.records"
        border
        stripe
        max-height="600"
        style="width: 100%; margin-top: 20px"
      >
        <!-- 序号列 -->
        <el-table-column
          type="index"
          label="序号"
          width="60"
          fixed
        />

        <!-- 维度列 -->
        <el-table-column
          v-for="dim in reportData.rowDimensions"
          :key="dim"
          :prop="`dimensionValues.${dim}`"
          :label="dim"
          width="150"
          fixed
        >
          <template #default="{ row }">
            {{ row.dimensionValues[dim] || '-' }}
          </template>
        </el-table-column>

        <!-- 指标列 -->
        <el-table-column
          v-for="metric in reportData.metrics"
          :key="metric.metricCode"
          :label="metric.metricName"
          width="150"
          align="right"
        >
          <template #default="{ row }">
            <el-tag type="success">
              {{ formatNumber(row.metricValues[metric.metricCode]) }}
            </el-tag>
          </template>
        </el-table-column>

        <!-- 百分比列 -->
        <el-table-column
          v-for="metric in reportData.metrics"
          v-if="reportConfig.showPercentage"
          :key="`${metric.metricCode}_pct`"
          :label="`${metric.metricName}占比`"
          width="120"
          align="right"
        >
          <template #default="{ row }">
            <el-tag type="warning">
              {{ calculatePercentage(row.metricValues[metric.metricCode], reportData.totals[metric.metricCode]) }}%
            </el-tag>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-if="reportData.pageSize > 0"
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="reportData.total"
        layout="total, sizes, prev, pager, next, jumper"
        style="margin-top: 20px; display: flex; justify-content: flex-end"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { Document, Download } from '@element-plus/icons-vue'
import MetricSelector from '@/components/Metric/MetricSelector.vue'
import { generateReport } from '@/api/metric-market'

/**
 * ReportViewer - 多指标报表查看器
 *
 * 支持功能：
 * - 多指标选择
 * - 行维度配置
 * - 报表类型选择（表格、图表、透视表）
 * - 百分比、环比显示
 * - 分页查询
 * - 报表导出
 */
const props = defineProps({
  // 预设指标编码列表
  initialMetrics: {
    type: Array,
    default: () => []
  },
  // 预设维度列表
  initialDimensions: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['report-generated'])

// 响应式数据
const loading = ref(false)
const reportData = ref(null)
const currentPage = ref(1)
const pageSize = ref(20)

// 报表配置
const reportConfig = reactive({
  metricCodes: props.initialMetrics,
  dateRange: [],
  rowDimensions: props.initialDimensions,
  columnDimensions: [],
  showPercentage: false,
  showYoY: false,
  reportType: 'TABLE',
  orderBy: '',
  orderDirection: 'ASC',
  pageSize: 20,
  currentPage: 1
})

// 可用维度列表（示例，实际应从API获取）
const availableDimensions = ref([
  { fieldCode: 'org_id', fieldName: '机构ID' },
  { fieldCode: 'org_name', fieldName: '机构名称' },
  { fieldCode: 'product_type', fieldName: '产品类型' },
  { fieldCode: 'product_code', fieldName: '产品编码' },
  { fieldCode: 'customer_type', fieldName: '客户类型' }
])

// 生成报表
const handleGenerateReport = async () => {
  if (!reportConfig.metricCodes || reportConfig.metricCodes.length === 0) {
    ElMessage.warning('请至少选择一个指标')
    return
  }

  loading.value = true

  try {
    const request = {
      metricCodes: reportConfig.metricCodes,
      startDate: reportConfig.dateRange?.[0] || '',
      endDate: reportConfig.dateRange?.[1] || '',
      rowDimensions: reportConfig.rowDimensions,
      columnDimensions: reportConfig.columnDimensions,
      showPercentage: reportConfig.showPercentage,
      showYoY: reportConfig.showYoY,
      reportType: reportConfig.reportType,
      orderBy: reportConfig.orderBy,
      orderDirection: reportConfig.orderDirection,
      pageSize: reportConfig.pageSize,
      currentPage: currentPage.value
    }

    const response = await generateReport(request)
    reportData.value = response

    emit('report-generated', response)

    ElMessage.success(`报表生成成功，共 ${response.total || 0} 条记录`)
  } catch (error) {
    console.error('生成报表失败:', error)
    ElMessage.error('生成报表失败：' + (error.message || '未知错误'))
    reportData.value = null
  } finally {
    loading.value = false
  }
}

// 导出报表
const exportReport = () => {
  // TODO: 实现报表导出功能
  ElMessage.info('报表导出功能开发中...')
}

// 格式化数字
const formatNumber = (value) => {
  if (!value && value !== 0) return '0'
  return Number(value).toLocaleString('zh-CN', { maximumFractionDigits: 2 })
}

// 计算百分比
const calculatePercentage = (value, total) => {
  if (!total || total === 0) return '0.00'
  const percentage = (value / total) * 100
  return percentage.toFixed(2)
}

// 分页处理
const handleSizeChange = () => {
  reportConfig.pageSize = pageSize.value
  handleGenerateReport()
}

const handlePageChange = () => {
  reportConfig.currentPage = currentPage.value
  handleGenerateReport()
}

// 暴露方法
defineExpose({
  generateReport: handleGenerateReport,
  refresh: handleGenerateReport
})
</script>

<style scoped>
.report-viewer {
  width: 100%;
}

.config-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.statistics-bar {
  margin-bottom: 20px;
}

.totals-bar {
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 4px;
  margin-bottom: 15px;
}

.totals-label {
  font-weight: 600;
  color: #303133;
}

:deep(.el-descriptions) {
  margin-bottom: 0;
}
</style>
