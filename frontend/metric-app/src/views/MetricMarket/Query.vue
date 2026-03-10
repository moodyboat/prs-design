<template>
  <div class="metric-market">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>指标超市 - 指标查询与分析</span>
        </div>
      </template>

      <el-alert
        type="info"
        :closable="false"
        style="margin-bottom: 20px"
      >
        <template #title>
          <strong>功能说明：</strong>
        </template>
        <div style="margin-top: 8px">
          <strong>单指标下钻：</strong>选择单个指标，按维度下钻查看明细数据<br>
          <strong>多指标宽表：</strong>拖拽多个指标，生成自定义宽表，支持导出
        </div>
      </el-alert>

      <!-- 功能模式选择 -->
      <el-tabs v-model="activeMode" type="border-card" @tab-change="handleModeChange">
        <!-- 单指标下钻 -->
        <el-tab-pane label="单指标下钻" name="single">
          <el-form :model="singleQuery" label-width="120px" style="max-width: 1000px">
            <el-form-item label="选择指标" required>
              <el-select
                v-model="singleQuery.metricCode"
                filterable
                placeholder="请选择指标"
                style="width: 100%"
                @change="handleMetricChange"
              >
                <el-option
                  v-for="metric in metricList"
                  :key="metric.metricCode"
                  :label="`${metric.metricName} (${metric.metricCode})`"
                  :value="metric.metricCode"
                />
              </el-select>
            </el-form-item>

            <el-form-item label="下钻维度" v-if="singleQuery.metricCode">
              <el-cascader
                v-model="singleQuery.dimensionPath"
                :options="dimensionTree"
                :props="{ checkStrictly: true, expandTrigger: 'hover' }"
                placeholder="选择下钻维度路径"
                style="width: 100%"
                clearable
              />
              <div class="form-tip">
                按层级选择维度进行下钻分析，例如：机构 → 部门 → 产品
              </div>
            </el-form-item>

            <el-form-item label="时间范围" required>
              <el-date-picker
                v-model="singleQuery.dateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </el-form-item>

            <el-form-item label="维度筛选">
              <el-button @click="addDimensionFilter" :icon="Plus" circle />
              <div v-for="(filter, index) in singleQuery.dimensionFilters" :key="index" style="display: flex; gap: 10px; margin-top: 10px">
                <el-select v-model="filter.dimField" placeholder="维度字段" style="width: 200px">
                  <el-option
                    v-for="dim in availableDimensions"
                    :key="dim.fieldCode"
                    :label="dim.fieldName"
                    :value="dim.fieldCode"
                  />
                </el-select>
                <el-select v-model="filter.operator" placeholder="操作符" style="width: 120px">
                  <el-option label="等于" value="=" />
                  <el-option label="不等于" value="!=" />
                  <el-option label="包含" value="LIKE" />
                </el-select>
                <el-input v-model="filter.value" placeholder="筛选值" style="width: 200px" />
                <el-button @click="removeDimensionFilter(index)" :icon="Delete" circle type="danger" />
              </div>
            </el-form-item>

            <el-form-item>
              <el-button type="primary" size="large" @click="querySingleMetricData" :loading="singleLoading">
                <el-icon><Search /></el-icon>
                查询数据
              </el-button>
              <el-button size="large" @click="resetSingleQuery">
                <el-icon><RefreshLeft /></el-icon>
                重置
              </el-button>
            </el-form-item>
          </el-form>

          <!-- 单指标查询结果 -->
          <div v-if="singleResult.length > 0">
            <el-divider content-position="left">
              <el-icon><DataAnalysis /></el-icon>
              查询结果
              <el-button type="primary" link @click="exportSingleResult" style="margin-left: 10px">
                <el-icon><Download /></el-icon>
                导出
              </el-button>
            </el-divider>

            <!-- 数据可视化 -->
            <el-card shadow="never" style="margin-bottom: 20px">
              <div ref="singleChartRef" style="width: 100%; height: 400px"></div>
            </el-card>

            <!-- 数据表格 -->
            <el-table
              :data="singleResult"
              border
              max-height="500"
              style="width: 100%"
            >
              <el-table-column prop="dataDate" label="数据日期" width="120" fixed />
              <el-table-column
                v-for="dim in singleDimensions"
                :key="dim.fieldCode"
                :prop="dim.fieldCode"
                :label="dim.fieldName"
                width="150"
              />
              <el-table-column prop="metricValue" label="指标值" width="150" align="right">
                <template #default="{ row }">
                  <el-tag type="success">{{ formatNumber(row.metricValue) }}</el-tag>
                </template>
              </el-table-column>
            </el-table>

            <el-pagination
              v-model:current-page="singlePagination.page"
              v-model:page-size="singlePagination.pageSize"
              :page-sizes="[10, 20, 50, 100]"
              :total="singlePagination.total"
              layout="total, sizes, prev, pager, next, jumper"
              style="margin-top: 20px; justify-content: flex-end"
              @size-change="handleSingleSizeChange"
              @current-change="handleSinglePageChange"
            />
          </div>
        </el-tab-pane>

        <!-- 多指标宽表 -->
        <el-tab-pane label="多指标宽表" name="wide">
          <el-row :gutter="20">
            <!-- 左侧：指标选择器 -->
            <el-col :span="8">
              <el-card shadow="never">
                <template #header>
                  <span>指标列表</span>
                  <el-input
                    v-model="metricSearchKeyword"
                    placeholder="搜索指标"
                    :prefix-icon="Search"
                    clearable
                    style="margin-top: 10px"
                  />
                </template>

                <div style="max-height: 500px; overflow-y: auto">
                  <div
                    v-for="metric in filteredMetricList"
                    :key="metric.metricCode"
                    draggable="true"
                    @dragstart="handleDragStart($event, metric)"
                    style="
                      padding: 10px;
                      margin-bottom: 10px;
                      background: #f5f7fa;
                      border-radius: 4px;
                      cursor: move;
                      transition: all 0.3s;
                    "
                    @mouseover="handleMouseOver($event)"
                    @mouseout="handleMouseOut($event)"
                  >
                    <div style="font-weight: 600">{{ metric.metricName }}</div>
                    <div style="font-size: 12px; color: #909399">{{ metric.metricCode }}</div>
                    <el-tag size="small" style="margin-top: 5px">
                      {{ metric.metricType === 'BASE' ? '基础指标' : '复合指标' }}
                    </el-tag>
                  </div>
                </div>
              </el-card>
            </el-col>

            <!-- 右侧：选中的指标 -->
            <el-col :span="16">
              <el-card shadow="never">
                <template #header>
                  <div style="display: flex; justify-content: space-between; align-items: center">
                    <span>已选指标 ({{ wideQuery.selectedMetrics.length }})</span>
                    <el-button
                      type="danger"
                      link
                      @click="clearSelectedMetrics"
                      v-if="wideQuery.selectedMetrics.length > 0"
                    >
                      清空
                    </el-button>
                  </div>
                </template>

                <div
                  @drop="handleDrop"
                  @dragover.prevent
                  @dragenter.prevent
                  style="
                    min-height: 200px;
                    border: 2px dashed #d9d9d9;
                    border-radius: 4px;
                    padding: 20px;
                    background: #fafafa;
                    margin-bottom: 20px;
                  "
                >
                  <div v-if="wideQuery.selectedMetrics.length === 0" style="text-align: center; color: #909399; padding: 60px 0">
                    <el-icon :size="40"><Upload /></el-icon>
                    <div style="margin-top: 10px">拖拽指标到此处</div>
                  </div>
                  <div v-else>
                    <el-tag
                      v-for="(metric, index) in wideQuery.selectedMetrics"
                      :key="metric.metricCode"
                      closable
                      @close="removeMetric(index)"
                      style="margin: 5px"
                      size="large"
                    >
                      {{ metric.metricName }}
                    </el-tag>
                  </div>
                </div>

                <!-- 时间范围 -->
                <el-form :model="wideQuery" label-width="120px">
                  <el-form-item label="时间范围" required>
                    <el-date-picker
                      v-model="wideQuery.dateRange"
                      type="daterange"
                      range-separator="至"
                      start-placeholder="开始日期"
                      end-placeholder="结束日期"
                      value-format="YYYY-MM-DD"
                      style="width: 100%"
                    />
                  </el-form-item>

                  <el-form-item label="公共维度">
                    <el-select
                      v-model="wideQuery.commonDimensions"
                      multiple
                      placeholder="选择公共维度"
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

                  <el-form-item>
                    <el-button
                      type="primary"
                      size="large"
                      @click="queryWideTableData"
                      :loading="wideLoading"
                      :disabled="wideQuery.selectedMetrics.length === 0"
                    >
                      <el-icon><Grid /></el-icon>
                      生成宽表
                    </el-button>
                    <el-button
                      size="large"
                      @click="exportWideResult"
                      :disabled="wideResult.length === 0"
                    >
                      <el-icon><Download /></el-icon>
                      导出Excel
                    </el-button>
                  </el-form-item>
                </el-form>
              </el-card>
            </el-col>
          </el-row>

          <!-- 宽表结果 -->
          <div v-if="wideResult.length > 0" style="margin-top: 20px">
            <el-divider content-position="left">
              <el-icon><Grid /></el-icon>
              宽表数据 (共 {{ wideResult.length }} 行)
            </el-divider>

            <el-table
              :data="wideResult"
              border
              max-height="500"
              style="width: 100%"
            >
              <el-table-column prop="dataDate" label="数据日期" width="120" fixed />
              <el-table-column
                v-for="dim in wideQuery.commonDimensions"
                :key="dim"
                :prop="dim"
                :label="dim"
                width="150"
              />
              <el-table-column
                v-for="metric in wideQuery.selectedMetrics"
                :key="metric.metricCode"
                :prop="metric.metricCode"
                :label="metric.metricName"
                width="150"
                align="right"
              >
                <template #default="{ row }">
                  <el-tag type="success">{{ formatNumber(row[metric.metricCode]) }}</el-tag>
                </template>
              </el-table-column>
            </el-table>

            <el-pagination
              v-model:current-page="widePagination.page"
              v-model:page-size="widePagination.pageSize"
              :page-sizes="[10, 20, 50, 100]"
              :total="widePagination.total"
              layout="total, sizes, prev, pager, next, jumper"
              style="margin-top: 20px; justify-content: flex-end"
              @size-change="handleWideSizeChange"
              @current-change="handleWidePageChange"
            />
          </div>
        </el-tab-pane>

        <!-- 复杂条件查询（新增） -->
        <el-tab-pane label="复杂条件查询" name="advanced">
          <!-- 查询配置组件 -->
          <MarketQueryConfig
            ref="queryConfigRef"
            v-model="advancedQuery"
            :loading="advancedLoading"
            :statistics="advancedStatistics"
            @query="handleAdvancedQuery"
            @reset="handleAdvancedReset"
            @export="handleAdvancedExport"
          />

          <!-- 查询结果 -->
          <div v-if="advancedResult.length > 0">
            <el-divider content-position="left">
              <el-icon><DataAnalysis /></el-icon>
              查询结果 (共 {{ advancedPagination.total }} 条记录)
            </el-divider>

            <!-- 数据表格 -->
            <el-table
              :data="advancedResult"
              border
              max-height="500"
              stripe
              style="width: 100%"
            >
              <el-table-column prop="metricCode" label="指标编码" width="150" fixed />
              <el-table-column prop="metricName" label="指标名称" width="200" />
              <el-table-column prop="dataDate" label="数据日期" width="120" />
              <el-table-column
                v-for="col in advancedColumns"
                :key="col.code"
                :prop="col.code"
                :label="col.name"
                :width="col.width"
              />
              <el-table-column prop="metricValue" label="指标值" width="150" align="right" fixed="right">
                <template #default="{ row }">
                  <el-tag type="success">{{ formatNumber(row.metricValue) }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="etlDate" label="ETL日期" width="120" />
            </el-table>

            <!-- 分页 -->
            <el-pagination
              v-model:current-page="advancedPagination.page"
              v-model:page-size="advancedPagination.pageSize"
              :page-sizes="[10, 20, 50, 100]"
              :total="advancedPagination.total"
              layout="total, sizes, prev, pager, next, jumper"
              style="margin-top: 20px; display: flex; justify-content: flex-end"
              @size-change="handleAdvancedSizeChange"
              @current-change="handleAdvancedPageChange"
            />
          </div>
        </el-tab-pane>

        <!-- 下钻分析（新增） -->
        <el-tab-pane label="下钻分析" name="drilldown">
          <el-form :model="drillDownQuery" label-width="120px" style="max-width: 1000px">
            <el-form-item label="选择指标" required>
              <el-select
                v-model="drillDownQuery.metricCode"
                filterable
                placeholder="请选择指标"
                style="width: 100%"
              >
                <el-option
                  v-for="metric in metricList"
                  :key="metric.metricCode"
                  :label="`${metric.metricName} (${metric.metricCode})`"
                  :value="metric.metricCode"
                />
              </el-select>
            </el-form-item>

            <el-form-item label="时间范围">
              <el-date-picker
                v-model="drillDownQuery.dateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </el-form-item>

            <el-form-item label="聚合类型">
              <el-select v-model="drillDownQuery.aggregationType" placeholder="选择聚合类型" style="width: 200px">
                <el-option label="求和 (SUM)" value="SUM" />
                <el-option label="平均 (AVG)" value="AVG" />
                <el-option label="计数 (COUNT)" value="COUNT" />
                <el-option label="最大值 (MAX)" value="MAX" />
                <el-option label="最小值 (MIN)" value="MIN" />
              </el-select>
            </el-form-item>

            <el-form-item>
              <el-button type="primary" @click="startDrillDown" :disabled="!drillDownQuery.metricCode">
                <el-icon><DataAnalysis /></el-icon>
                开始下钻
              </el-button>
              <el-button @click="resetDrillDown">
                <el-icon><RefreshLeft /></el-icon>
                重置
              </el-button>
            </el-form-item>
          </el-form>

          <!-- 下钻树组件 -->
          <div v-if="isDrillDownActive" style="margin-top: 20px">
            <el-divider content-position="left">
              <el-icon><DataAnalysis /></el-icon>
              下钻分析结果
            </el-divider>
            <DrillDownTree
              ref="drillDownTreeRef"
              :metric-code="drillDownQuery.metricCode"
              :drill-path="drillDownPath"
              :parent-filters="drillDownFilters"
              :date-range="drillDownQuery.dateRange"
              :aggregation-type="drillDownQuery.aggregationType"
              @drill-down="handleDrillDownEvent"
              @level-change="handleLevelChangeEvent"
            />
          </div>
        </el-tab-pane>

        <!-- 多指标报表（新增） -->
        <el-tab-pane label="多指标报表" name="report">
          <ReportViewer
            ref="reportViewerRef"
            :initial-metrics="[]"
            :initial-dimensions="[]"
            @report-generated="handleReportGenerated"
          />
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import {
  Search,
  RefreshLeft,
  Download,
  DataAnalysis,
  Grid,
  Upload,
  Plus,
  Delete
} from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import {
  listMetricsForSelector,
  querySingleMetric,
  queryWideTable,
  getMetricDimensions,
  exportQueryResult,
  // ❌ 已删除：getMetricTrend（后端未实现，前端未使用）
  queryMarket,
  drillDown
} from '@/api/metric-market'
import MarketQueryConfig from '@/components/Metric/MarketQueryConfig.vue'
import DrillDownTree from '@/components/Metric/DrillDownTree.vue'
import ReportViewer from '@/components/Metric/ReportViewer.vue'

// 数据定义
const activeMode = ref('single')
const metricList = ref([])
const metricSearchKeyword = ref('')
const singleLoading = ref(false)
const wideLoading = ref(false)
const singleChartRef = ref(null)
let singleChart = null

// 单指标查询
const singleQuery = reactive({
  metricCode: '',
  dimensionPath: [],
  dateRange: [new Date(Date.now() - 30 * 24 * 60 * 60 * 1000), new Date()],
  dimensionFilters: []
})

const singleResult = ref([])
const singleDimensions = ref([])
const singlePagination = reactive({
  page: 1,
  pageSize: 20,
  total: 0
})

// 多指标宽表
const wideQuery = reactive({
  selectedMetrics: [],
  dateRange: [new Date(Date.now() - 30 * 24 * 60 * 60 * 1000), new Date()],
  commonDimensions: []
})

const wideResult = ref([])
const widePagination = reactive({
  page: 1,
  pageSize: 20,
  total: 0
})

// 复杂条件查询（新增）
const queryConfigRef = ref(null)
const advancedQuery = ref({})
const advancedLoading = ref(false)
const advancedResult = ref([])
const advancedColumns = ref([])
const advancedStatistics = ref(null)
const advancedPagination = reactive({
  page: 1,
  pageSize: 20,
  total: 0
})

// 下钻分析（新增）
const drillDownTreeRef = ref(null)
const isDrillDownActive = ref(false)
const drillDownQuery = reactive({
  metricCode: '',
  dateRange: [],
  aggregationType: 'SUM'
})
const drillDownPath = ref([])
const drillDownFilters = ref({})

// 多指标报表（新增）
const reportViewerRef = ref(null)

// 维度数据
const dimensionTree = ref([
  {
    value: 'org',
    label: '机构',
    children: [
      { value: 'org_level_1', label: '一级机构' },
      { value: 'org_level_2', label: '二级机构' }
    ]
  },
  {
    value: 'product',
    label: '产品',
    children: [
      { value: 'product_type', label: '产品类型' },
      { value: 'product_code', label: '产品编码' }
    ]
  },
  {
    value: 'time',
    label: '时间',
    children: [
      { value: 'year', label: '年' },
      { value: 'month', label: '月' }
    ]
  }
])

const availableDimensions = ref([
  { fieldCode: 'org_id', fieldName: '机构ID' },
  { fieldCode: 'org_name', fieldName: '机构名称' },
  { fieldCode: 'product_type', fieldName: '产品类型' },
  { fieldCode: 'product_code', fieldName: '产品编码' },
  { fieldCode: 'customer_type', fieldName: '客户类型' }
])

// 计算属性
const filteredMetricList = computed(() => {
  if (!metricSearchKeyword.value) return metricList.value
  const keyword = metricSearchKeyword.value.toLowerCase()
  return metricList.value.filter(m =>
    m.metricName.toLowerCase().includes(keyword) ||
    m.metricCode.toLowerCase().includes(keyword)
  )
})

// 方法
const loadMetricList = async () => {
  try {
    const res = await listMetricsForSelector({ current: 1, size: 100 })
    metricList.value = res.records || []
  } catch (error) {
    console.error('加载指标列表失败:', error)
    ElMessage.error('加载指标列表失败：' + (error.message || '未知错误'))
    metricList.value = []
  }
}

const handleModeChange = () => {
  // 切换模式时重置数据
  singleResult.value = []
  wideResult.value = []
}

const handleMetricChange = async (metricCode) => {
  if (!metricCode) return

  try {
    const res = await getMetricDimensions(metricCode)
    singleDimensions.value = res.data || []
  } catch (error) {
    console.error('加载指标维度失败:', error)
    singleDimensions.value = availableDimensions.value.slice(0, 3)
  }
}

const addDimensionFilter = () => {
  singleQuery.dimensionFilters.push({
    dimField: '',
    operator: '=',
    value: ''
  })
}

const removeDimensionFilter = (index) => {
  singleQuery.dimensionFilters.splice(index, 1)
}

const querySingleMetricData = async () => {
  if (!singleQuery.metricCode) {
    ElMessage.warning('请选择指标')
    return
  }

  if (!singleQuery.dateRange || singleQuery.dateRange.length !== 2) {
    ElMessage.warning('请选择时间范围')
    return
  }

  singleLoading.value = true

  try {
    const params = {
      metricCode: singleQuery.metricCode,
      dimensionPath: singleQuery.dimensionPath,
      startDate: singleQuery.dateRange[0],
      endDate: singleQuery.dateRange[1],
      dimensionFilters: singleQuery.dimensionFilters.filter(f => f.dimField && f.value),
      page: singlePagination.page,
      pageSize: singlePagination.pageSize
    }

    const res = await querySingleMetric(params)
    singleResult.value = res.data || []
    singlePagination.total = res.total || 0

    // 渲染图表
    await nextTick()
    renderSingleChart()

    ElMessage.success('查询成功')
  } catch (error) {
    console.error('查询失败:', error)
    ElMessage.error('查询失败：' + (error.message || '未知错误'))
    singleResult.value = []
  } finally {
    singleLoading.value = false
  }
}

const renderSingleChart = () => {
  if (!singleChartRef.value) return

  if (!singleChart) {
    singleChart = echarts.init(singleChartRef.value)
  }

  const dates = singleResult.value.map(item => item.dataDate)
  const values = singleResult.value.map(item => item.metricValue)

  const option = {
    title: {
      text: '指标趋势图',
      left: 'center'
    },
    tooltip: {
      trigger: 'axis'
    },
    xAxis: {
      type: 'category',
      data: dates,
      axisLabel: {
        rotate: 45
      }
    },
    yAxis: {
      type: 'value',
      axisLabel: {
        formatter: formatNumber
      }
    },
    series: [
      {
        name: '指标值',
        type: 'line',
        data: values,
        smooth: true,
        itemStyle: {
          color: '#1890ff'
        },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(24, 144, 255, 0.3)' },
            { offset: 1, color: 'rgba(24, 144, 255, 0.05)' }
          ])
        }
      }
    ],
    grid: {
      bottom: '15%'
    }
  }

  singleChart.setOption(option)
}

const resetSingleQuery = () => {
  singleQuery.metricCode = ''
  singleQuery.dimensionPath = []
  singleQuery.dateRange = [new Date(Date.now() - 30 * 24 * 60 * 60 * 1000), new Date()]
  singleQuery.dimensionFilters = []
  singleResult.value = []
  singlePagination.page = 1
}

const exportSingleResult = async () => {
  try {
    const params = {
      metricCode: singleQuery.metricCode,
      data: singleResult.value
    }

    const res = await exportQueryResult(params)
    downloadFile(res, '单指标下钻结果.xlsx')
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error('导出失败')
  }
}

// 多指标宽表相关方法
const handleDragStart = (event, metric) => {
  event.dataTransfer.setData('metric', JSON.stringify(metric))
}

const handleDrop = (event) => {
  event.preventDefault()
  const metricData = JSON.parse(event.dataTransfer.getData('metric'))

  // 检查是否已存在
  if (wideQuery.selectedMetrics.find(m => m.metricCode === metricData.metricCode)) {
    ElMessage.warning('该指标已存在')
    return
  }

  wideQuery.selectedMetrics.push(metricData)
}

const removeMetric = (index) => {
  wideQuery.selectedMetrics.splice(index, 1)
}

const clearSelectedMetrics = () => {
  wideQuery.selectedMetrics = []
  wideResult.value = []
}

const queryWideTableData = async () => {
  if (wideQuery.selectedMetrics.length === 0) {
    ElMessage.warning('请至少选择一个指标')
    return
  }

  if (!wideQuery.dateRange || wideQuery.dateRange.length !== 2) {
    ElMessage.warning('请选择时间范围')
    return
  }

  wideLoading.value = true

  try {
    const params = {
      metricCodes: wideQuery.selectedMetrics.map(m => m.metricCode),
      commonDimensions: wideQuery.commonDimensions,
      startDate: wideQuery.dateRange[0],
      endDate: wideQuery.dateRange[1],
      page: widePagination.page,
      pageSize: widePagination.pageSize
    }

    const res = await queryWideTable(params)
    wideResult.value = res.data || []
    widePagination.total = res.total || 0

    ElMessage.success('生成宽表成功')
  } catch (error) {
    console.error('查询失败:', error)
    ElMessage.error('查询失败：' + (error.message || '未知错误'))
    wideResult.value = []
  } finally {
    wideLoading.value = false
  }
}

const exportWideResult = async () => {
  try {
    const params = {
      metricCodes: wideQuery.selectedMetrics.map(m => m.metricCode),
      data: wideResult.value
    }

    const res = await exportQueryResult(params)
    downloadFile(res, '多指标宽表.xlsx')
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error('导出失败')
  }
}

// 工具方法
const formatNumber = (value) => {
  if (!value) return '0'
  return Number(value).toLocaleString('zh-CN')
}

const downloadFile = (blob, filename) => {
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = filename
  link.click()
  URL.revokeObjectURL(url)
}

const handleSingleSizeChange = () => {
  querySingleMetricData()
}

const handleSinglePageChange = () => {
  querySingleMetricData()
}

const handleWideSizeChange = () => {
  queryWideTableData()
}

const handleWidePageChange = () => {
  queryWideTableData()
}

const handleMouseOver = (event) => {
  event.currentTarget.style.background = '#e6f7ff'
}

const handleMouseOut = (event) => {
  event.currentTarget.style.background = '#f5f7fa'
}

// 复杂条件查询方法（新增）
const handleAdvancedQuery = async (params) => {
  advancedLoading.value = true

  try {
    const request = {
      ...params,
      current: advancedPagination.page,
      size: advancedPagination.pageSize
    }

    const res = await queryMarket(request)
    advancedResult.value = res.records || []
    advancedColumns.value = res.columns || []
    advancedStatistics.value = res.statistics
    advancedPagination.total = res.total || 0

    if (queryConfigRef.value) {
      queryConfigRef.setHasData(true)
    }

    ElMessage.success(`查询成功，共找到 ${res.total || 0} 条记录`)
  } catch (error) {
    console.error('查询失败:', error)
    ElMessage.error('查询失败：' + (error.message || '未知错误'))
    advancedResult.value = []
    advancedColumns.value = []
    advancedPagination.total = 0
  } finally {
    advancedLoading.value = false
  }
}

const handleAdvancedReset = () => {
  advancedResult.value = []
  advancedColumns.value = []
  advancedStatistics.value = null
  advancedPagination.total = 0
  advancedPagination.page = 1
}

const handleAdvancedExport = async (params) => {
  try {
    const res = await exportQueryResult({
      metricCodes: params.metricCodes,
      dimensionFilters: params.dimensionFilters
    })
    downloadFile(res, `复杂查询结果_${Date.now()}.xlsx`)
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error('导出失败')
  }
}

const handleAdvancedSizeChange = () => {
  if (queryConfigRef.value) {
    handleAdvancedQuery(queryConfigRef.getQueryForm())
  }
}

const handleAdvancedPageChange = () => {
  if (queryConfigRef.value) {
    handleAdvancedQuery(queryConfigRef.getQueryForm())
  }
}


// 下钻分析方法（新增）
const startDrillDown = () => {
  if (!drillDownQuery.metricCode) {
    ElMessage.warning('请选择指标')
    return
  }

  isDrillDownActive.value = true
  drillDownPath.value = []
  drillDownFilters.value = {}

  ElMessage.success('开始下钻分析')
}

const resetDrillDown = () => {
  drillDownQuery.metricCode = ''
  drillDownQuery.dateRange = []
  drillDownQuery.aggregationType = 'SUM'
  drillDownPath.value = []
  drillDownFilters.value = {}
  isDrillDownActive.value = false
}

const handleDrillDownEvent = (data) => {
  console.log('下钻事件:', data)
  drillDownPath.value.push({
    label: data.dimensionValue,
    level: data.level
  })
  drillDownFilters.value = data.filters
}

const handleLevelChangeEvent = (data) => {
  console.log('层级变化:', data)
}

// 多指标报表处理方法（新增）
const handleReportGenerated = (reportData) => {
  console.log('报表生成成功:', reportData)
}

// 生命周期
onMounted(() => {
  loadMetricList()

  // 监听窗口大小变化，调整图表
  window.addEventListener('resize', () => {
    if (singleChart) {
      singleChart.resize()
    }
  })
})
</script>

<style scoped>
.metric-market {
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

:deep(.el-tabs__content) {
  padding: 20px 0;
}
</style>
