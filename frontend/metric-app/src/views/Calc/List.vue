<template>
  <div class="calc-result-container">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>计算结果列表</span>
        </div>
      </template>

      <!-- 查询条件 -->
      <el-form :model="queryForm" inline class="query-form">
        <el-form-item label="指标名称">
          <el-input
            v-model="queryForm.metricName"
            placeholder="请输入指标名称"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="指标编码">
          <el-input
            v-model="queryForm.metricCode"
            placeholder="请输入指标编码"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="执行状态">
          <el-select
            v-model="queryForm.status"
            placeholder="请选择状态"
            clearable
            style="width: 150px"
          >
            <el-option label="成功" value="SUCCESS" />
            <el-option label="失败" value="FAILED" />
            <el-option label="执行中" value="RUNNING" />
          </el-select>
        </el-form-item>
        <el-form-item label="计算时间">
          <el-date-picker
            v-model="queryForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 260px"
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

      <!-- 结果列表 -->
      <el-table
        v-loading="loading"
        :data="tableData"
        border
        stripe
        style="width: 100%; margin-top: 20px"
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="metricCode" label="指标编码" width="150" />
        <el-table-column prop="metricName" label="指标名称" width="200" />
        <el-table-column prop="calcDate" label="计算日期" width="120" />
        <el-table-column label="执行状态" width="100">
          <template #default="{ row }">
            <el-tag
              :type="getStatusType(row.status)"
              effect="dark"
            >
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="recordCount" label="结果行数" width="100" />
        <el-table-column prop="execTime" label="执行耗时(ms)" width="120" />
        <el-table-column prop="createdTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <el-button
              type="primary"
              size="small"
              @click="handleView(row)"
            >
              查看
            </el-button>
            <el-button
              type="success"
              size="small"
              @click="handleChart(row)"
              :disabled="row.status !== 'SUCCESS'"
            >
              图表
            </el-button>
            <el-button
              type="warning"
              size="small"
              @click="handleExport(row)"
              :disabled="row.status !== 'SUCCESS'"
            >
              导出
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :page-sizes="[10, 20, 50, 100]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        style="margin-top: 20px; justify-content: flex-end"
        @size-change="handleQuery"
        @current-change="handleQuery"
      />
    </el-card>

    <!-- 详情对话框 -->
    <el-dialog
      v-model="detailVisible"
      title="计算结果详情"
      width="80%"
      :close-on-click-modal="false"
    >
      <div v-if="currentRow">
        <el-descriptions :column="3" border>
          <el-descriptions-item label="指标编码">
            {{ currentRow.metricCode }}
          </el-descriptions-item>
          <el-descriptions-item label="指标名称">
            {{ currentRow.metricName }}
          </el-descriptions-item>
          <el-descriptions-item label="计算日期">
            {{ currentRow.calcDate }}
          </el-descriptions-item>
          <el-descriptions-item label="执行状态">
            <el-tag :type="getStatusType(currentRow.status)">
              {{ getStatusText(currentRow.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="结果行数">
            {{ currentRow.recordCount }}
          </el-descriptions-item>
          <el-descriptions-item label="执行耗时">
            {{ currentRow.execTime }} ms
          </el-descriptions-item>
        </el-descriptions>

        <el-divider content-position="left">结果数据</el-divider>

        <el-table
          v-loading="detailLoading"
          :data="detailData"
          border
          stripe
          max-height="500"
          style="margin-top: 20px"
        >
          <el-table-column
            v-for="col in detailColumns"
            :key="col.prop"
            :prop="col.prop"
            :label="col.label"
            :width="col.width"
          />
        </el-table>

        <el-pagination
          v-model:current-page="detailPagination.current"
          v-model:page-size="detailPagination.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="detailPagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          style="margin-top: 20px; justify-content: flex-end"
          @size-change="loadDetailData"
          @current-change="loadDetailData"
        />
      </div>
    </el-dialog>

    <!-- 图表对话框 -->
    <el-dialog
      v-model="chartVisible"
      title="结果可视化"
      width="80%"
      :close-on-click-modal="false"
    >
      <div v-if="currentRow">
        <el-form :model="chartForm" inline style="margin-bottom: 20px">
          <el-form-item label="维度字段">
            <el-select
              v-model="chartForm.dimensionField"
              placeholder="请选择维度字段"
              style="width: 200px"
              @change="renderChart"
            >
              <el-option
                v-for="col in chartableColumns"
                :key="col.value"
                :label="col.label"
                :value="col.value"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="度量字段">
            <el-select
              v-model="chartForm.measureField"
              placeholder="请选择度量字段"
              style="width: 200px"
              @change="renderChart"
            >
              <el-option
                v-for="col in numericColumns"
                :key="col.value"
                :label="col.label"
                :value="col.value"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="图表类型">
            <el-select
              v-model="chartForm.chartType"
              placeholder="请选择图表类型"
              style="width: 150px"
              @change="renderChart"
            >
              <el-option label="柱状图" value="bar" />
              <el-option label="折线图" value="line" />
              <el-option label="饼图" value="pie" />
            </el-select>
          </el-form-item>
        </el-form>

        <div ref="chartRef" style="width: 100%; height: 500px"></div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import {
  getCalcResultList,
  getCalcResultDetail,
  exportCalcResult
} from '@/api/calcResult'

// 查询表单
const queryForm = reactive({
  metricName: '',
  metricCode: '',
  status: '',
  dateRange: []
})

// 分页
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 表格数据
const loading = ref(false)
const tableData = ref([])

// 详情对话框
const detailVisible = ref(false)
const detailLoading = ref(false)
const currentRow = ref(null)
const detailData = ref([])
const detailColumns = ref([])
const detailPagination = reactive({
  current: 1,
  size: 20,
  total: 0
})

// 图表对话框
const chartVisible = ref(false)
const chartRef = ref(null)
const chartInstance = ref(null)
const chartForm = reactive({
  dimensionField: '',
  measureField: '',
  chartType: 'bar'
})
const chartData = ref([])

// 计算属性：可用于图表的列
const chartableColumns = computed(() => {
  return detailColumns.value
    .filter(col => !isNumericColumn(col.prop))
    .map(col => ({ label: col.label, value: col.prop }))
})

const numericColumns = computed(() => {
  return detailColumns.value
    .filter(col => isNumericColumn(col.prop))
    .map(col => ({ label: col.label, value: col.prop }))
})

// 判断是否为数值列
const isNumericColumn = (field) => {
  if (!detailData.value || detailData.value.length === 0) return false
  const value = detailData.value[0][field]
  return typeof value === 'number'
}

// 获取状态类型
const getStatusType = (status) => {
  const map = {
    'SUCCESS': 'success',
    'FAILED': 'danger',
    'RUNNING': 'warning'
  }
  return map[status] || 'info'
}

// 获取状态文本
const getStatusText = (status) => {
  const map = {
    'SUCCESS': '成功',
    'FAILED': '失败',
    'RUNNING': '执行中'
  }
  return map[status] || status
}

// 查询
const handleQuery = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      metricName: queryForm.metricName,
      metricCode: queryForm.metricCode,
      status: queryForm.status
    }

    if (queryForm.dateRange && queryForm.dateRange.length === 2) {
      params.startDate = queryForm.dateRange[0]
      params.endDate = queryForm.dateRange[1]
    }

    const response = await getCalcResultList(params)
    tableData.value = response.records
    pagination.total = response.total
  } catch (error) {
    ElMessage.error('查询失败: ' + error.message)
  } finally {
    loading.value = false
  }
}

// 重置
const handleReset = () => {
  queryForm.metricName = ''
  queryForm.metricCode = ''
  queryForm.status = ''
  queryForm.dateRange = []
  pagination.current = 1
  handleQuery()
}

// 查看详情
const handleView = async (row) => {
  currentRow.value = row
  detailVisible.value = true
  detailPagination.current = 1
  await loadDetailData()
}

// 加载详情数据
const loadDetailData = async () => {
  if (!currentRow.value) return

  detailLoading.value = true
  try {
    const response = await getCalcResultDetail({
      resultId: currentRow.value.id,
      current: detailPagination.current,
      size: detailPagination.size
    })

    detailData.value = response.records
    detailPagination.total = response.total

    // 动态生成列
    if (response.records && response.records.length > 0) {
      const firstRow = response.records[0]
      detailColumns.value = Object.keys(firstRow).map(key => ({
        prop: key,
        label: key,
        width: typeof firstRow[key] === 'number' ? 120 : 150
      }))
    }
  } catch (error) {
    ElMessage.error('加载详情失败: ' + error.message)
  } finally {
    detailLoading.value = false
  }
}

// 查看图表
const handleChart = async (row) => {
  currentRow.value = row
  chartVisible.value = true

  // 加载完整数据用于图表
  try {
    const response = await getCalcResultDetail({
      resultId: row.id,
      current: 1,
      size: 1000 // 获取足够多的数据用于图表
    })
    chartData.value = response.records || []

    // 自动选择第一个维度和度量字段
    if (chartData.value.length > 0) {
      const keys = Object.keys(chartData.value[0])
      const dimField = keys.find(k => !isNumericColumn(k))
      const measField = keys.find(k => isNumericColumn(k))

      if (dimField) chartForm.dimensionField = dimField
      if (measField) chartForm.measureField = measField

      await loadDetailData() // 加载列信息

      if (chartForm.dimensionField && chartForm.measureField) {
        renderChart()
      }
    }
  } catch (error) {
    ElMessage.error('加载图表数据失败: ' + error.message)
  }
}

// 渲染图表
const renderChart = () => {
  if (!chartRef.value || !chartForm.dimensionField || !chartForm.measureField) {
    return
  }

  if (chartInstance.value) {
    chartInstance.value.dispose()
  }

  chartInstance.value = echarts.init(chartRef.value)

  const dimensionData = chartData.value.map(item => item[chartForm.dimensionField])
  const measureData = chartData.value.map(item => item[chartForm.measureField])

  let option = {}

  if (chartForm.chartType === 'pie') {
    option = {
      title: {
        text: currentRow.value.metricName,
        left: 'center'
      },
      tooltip: {
        trigger: 'item',
        formatter: '{b}: {c} ({d}%)'
      },
      legend: {
        orient: 'vertical',
        left: 'left',
        top: 'middle'
      },
      series: [
        {
          name: chartForm.measureField,
          type: 'pie',
          radius: '50%',
          data: chartData.value.map(item => ({
            name: item[chartForm.dimensionField],
            value: item[chartForm.measureField]
          })),
          emphasis: {
            itemStyle: {
              shadowBlur: 10,
              shadowOffsetX: 0,
              shadowColor: 'rgba(0, 0, 0, 0.5)'
            }
          }
        }
      ]
    }
  } else {
    option = {
      title: {
        text: currentRow.value.metricName,
        left: 'center'
      },
      tooltip: {
        trigger: 'axis',
        axisPointer: {
          type: 'shadow'
        }
      },
      xAxis: {
        type: 'category',
        data: dimensionData,
        axisLabel: {
          rotate: 45,
          interval: 0
        }
      },
      yAxis: {
        type: 'value',
        name: chartForm.measureField
      },
      series: [
        {
          name: chartForm.measureField,
          type: chartForm.chartType,
          data: measureData,
          smooth: chartForm.chartType === 'line',
          itemStyle: {
            color: '#409EFF'
          }
        }
      ],
      grid: {
        bottom: 100
      }
    }
  }

  chartInstance.value.setOption(option)
}

// 导出
const handleExport = async (row) => {
  try {
    await ElMessageBox.confirm(
      '确认导出该计算结果吗？',
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    const response = await exportCalcResult(row.id)

    // 创建下载链接
    const blob = new Blob([response], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `计算结果_${row.metricName}_${row.calcDate}.xlsx`
    link.click()
    window.URL.revokeObjectURL(url)

    ElMessage.success('导出成功')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('导出失败: ' + error.message)
    }
  }
}

onMounted(() => {
  handleQuery()
})
</script>

<style scoped>
.calc-result-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.query-form {
  margin-top: 20px;
}
</style>
