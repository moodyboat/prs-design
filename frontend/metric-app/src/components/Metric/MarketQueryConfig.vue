<template>
  <div class="market-query-config">
    <el-form :inline="true" :model="queryForm" class="query-form">
      <!-- 指标选择 -->
      <el-form-item label="指标">
        <el-select
          v-model="queryForm.metricCodes"
          multiple
          collapse-tags
          collapse-tags-tooltip
          placeholder="选择指标"
          style="width: 280px"
        >
          <el-option
            v-for="metric in availableMetrics"
            :key="metric.metricCode"
            :label="`${metric.metricName} (${metric.metricCode})`"
            :value="metric.metricCode"
          />
        </el-select>
      </el-form-item>

      <!-- 时间范围 -->
      <el-form-item label="时间范围">
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          format="YYYY-MM-DD"
          value-format="YYYY-MM-DD"
          @change="handleDateChange"
        />
      </el-form-item>

      <!-- 维度筛选 -->
      <el-form-item label="维度筛选">
        <el-button
          :type="hasDimensionFilters ? 'primary' : 'default'"
          @click="showDimensionFilterDialog = true"
        >
          <el-icon><Filter /></el-icon>
          筛选条件 ({{ dimensionFilterCount }})
        </el-button>
      </el-form-item>

      <!-- 排序 -->
      <el-form-item label="排序">
        <el-select v-model="queryForm.orderBy" placeholder="排序字段" style="width: 150px">
          <el-option label="数据日期" value="data_date" />
          <el-option label="指标值" value="metric_value" />
          <el-option label="ETL日期" value="etl_date" />
        </el-select>
        <el-select v-model="queryForm.orderDirection" style="width: 100px; margin-left: 5px">
          <el-option label="升序" value="ASC" />
          <el-option label="降序" value="DESC" />
        </el-select>
      </el-form-item>

      <!-- 操作按钮 -->
      <el-form-item>
        <el-button type="primary" @click="handleQuery" :loading="loading">
          <el-icon><Search /></el-icon>
          查询
        </el-button>
        <el-button @click="handleReset">
          <el-icon><RefreshLeft /></el-icon>
          重置
        </el-button>
        <el-button @click="handleExport" :disabled="!hasData">
          <el-icon><Download /></el-icon>
          导出
        </el-button>
      </el-form-item>
    </el-form>

    <!-- 维度筛选对话框 -->
    <el-dialog
      v-model="showDimensionFilterDialog"
      title="维度筛选条件"
      width="600px"
    >
      <el-table
        :data="dimensionFilters"
        border
        max-height="400"
        style="width: 100%"
      >
        <el-table-column prop="dimField" label="维度字段" width="150" />
        <el-table-column label="操作符" width="100">
          <template #default="{ row }">
            <el-select v-model="row.operator" size="small">
              <el-option label="等于" value="=" />
              <el-option label="不等于" value="!=" />
              <el-option label="包含" value="LIKE" />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column prop="value" label="值">
          <template #default="{ row }">
            <el-input v-model="row.value" placeholder="输入值" size="small" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="80">
          <template #default="{ $index }">
            <el-button
              type="danger"
              size="small"
              link
              @click="removeDimensionFilter($index)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <template #footer>
        <el-button @click="addDimensionFilter" type="primary" link>
          <el-icon><Plus /></el-icon>
          添加条件
        </el-button>
        <div style="flex: 1"></div>
        <el-button @click="showDimensionFilterDialog = false">取消</el-button>
        <el-button type="primary" @click="applyDimensionFilters">确定</el-button>
      </template>
    </el-dialog>

    <!-- 统计信息 -->
    <div v-if="statistics" class="query-statistics">
      <el-tag type="info">执行时间: {{ statistics.executionTime }}ms</el-tag>
      <el-tag type="success">总记录数: {{ statistics.totalRecords }}</el-tag>
      <el-tag type="warning">指标数量: {{ statistics.metricCount }}</el-tag>
      <el-tag>维度数量: {{ statistics.dimensionCount }}</el-tag>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { Filter, Search, RefreshLeft, Download, Plus } from '@element-plus/icons-vue'
import { listMetricsForSelector, queryMarket, exportQueryResult } from '@/api/metric-market'
import { SELECTOR_SIZE } from '@/constants/pagination'

const props = defineProps({
  modelValue: Object,
  loading: Boolean,
  statistics: Object
})

const emit = defineEmits(['update:modelValue', 'query', 'reset', 'export'])

// 响应式数据
const queryForm = reactive({
  metricCodes: [],
  startDate: '',
  endDate: '',
  dimensionFilters: {},
  orderBy: 'data_date',
  orderDirection: 'DESC',
  current: 1,
  size: 20,
  aggregate: false,
  aggregateBy: []
})

const dateRange = ref([])
const showDimensionFilterDialog = ref(false)
const dimensionFilters = ref([])
const availableMetrics = ref([])
const hasData = ref(false)

// 计算属性
const hasDimensionFilters = computed(() => {
  return Object.keys(queryForm.dimensionFilters).length > 0
})

const dimensionFilterCount = computed(() => {
  return Object.keys(queryForm.dimensionFilters).length
})

// 加载可用指标列表
const loadAvailableMetrics = async () => {
  try {
    const res = await listMetricsForSelector({ current: 1, size: SELECTOR_SIZE })
    availableMetrics.value = res.records || []
  } catch (error) {
    console.error('加载指标列表失败', error)
  }
}

// 日期范围变化
const handleDateChange = (values) => {
  if (values && values.length === 2) {
    queryForm.startDate = values[0]
    queryForm.endDate = values[1]
  } else {
    queryForm.startDate = ''
    queryForm.endDate = ''
  }
}

// 执行查询
const handleQuery = () => {
  // 转换维度过滤器格式
  const filters = {}
  dimensionFilters.value.forEach(filter => {
    if (filter.value) {
      filters[filter.dimField] = filter.value
    }
  })
  queryForm.dimensionFilters = filters

  emit('update:modelValue', { ...queryForm })
  emit('query', { ...queryForm })
}

// 重置查询
const handleReset = () => {
  queryForm.metricCodes = []
  queryForm.startDate = ''
  queryForm.endDate = ''
  queryForm.dimensionFilters = {}
  queryForm.orderBy = 'data_date'
  queryForm.orderDirection = 'DESC'
  dateRange.value = []
  dimensionFilters.value = []
  hasData.value = false

  emit('update:modelValue', { ...queryForm })
  emit('reset')
}

// 导出数据
const handleExport = () => {
  emit('export', { ...queryForm })
}

// 添加维度筛选条件
const addDimensionFilter = () => {
  dimensionFilters.value.push({
    dimField: '',
    operator: '=',
    value: ''
  })
}

// 删除维度筛选条件
const removeDimensionFilter = (index) => {
  dimensionFilters.value.splice(index, 1)
}

// 应用维度筛选
const applyDimensionFilters = () => {
  const filters = {}
  dimensionFilters.value.forEach(filter => {
    if (filter.dimField && filter.value) {
      filters[filter.dimField] = filter.value
    }
  })
  queryForm.dimensionFilters = filters
  showDimensionFilterDialog.value = false
}

// 暴露方法
defineExpose({
  setHasData: (value) => {
    hasData.value = value
  },
  getQueryForm: () => ({ ...queryForm })
})

// 生命周期
onMounted(() => {
  loadAvailableMetrics()

  // 如果有初始值，设置表单
  if (props.modelValue) {
    Object.assign(queryForm, props.modelValue)
  }
})
</script>

<style scoped>
.market-query-config {
  background-color: #fff;
  padding: 20px;
  border-radius: 4px;
}

.query-form {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.query-statistics {
  display: flex;
  gap: 10px;
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px solid #ebeef5;
}
</style>
