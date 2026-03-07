<template>
  <div class="drill-down-container">
    <!-- 下钻面包屑导航 -->
    <div class="breadcrumb-nav" v-if="drillPath.length > 0">
      <el-breadcrumb separator=">">
        <el-breadcrumb-item
          v-for="(item, index) in drillPath"
          :key="index"
          :to="index < drillPath.length - 1 ? '' : ''"
          @click="handleBreadcrumbClick(index)"
        >
          {{ item.label }}
        </el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <!-- 下钻数据表格 -->
    <el-table
      :data="drillData"
      v-loading="loading"
      border
      stripe
      :row-class-name="tableRowClassName"
      @row-click="handleRowClick"
      style="width: 100%; margin-top: 15px"
    >
      <el-table-column
        v-for="col in columns"
        :key="col.prop"
        :prop="col.prop"
        :label="col.label"
        :width="col.width"
        :sortable="col.sortable"
      >
        <template #default="{ row }">
          <!-- 维度值列 - 可点击下钻 -->
          <template v-if="col.prop === 'dimension_value'">
            <div class="dimension-cell">
              <el-button
                v-if="row.hasChildren"
                type="primary"
                link
                @click.stop="handleDrillDown(row)"
              >
                <el-icon><ArrowRight /></el-icon>
                {{ row.dimensionValue }}
              </el-button>
              <span v-else>{{ row.dimensionValue }}</span>
            </div>
          </template>

          <!-- 指标值列 -->
          <template v-else-if="col.prop === 'metric_value'">
            <el-tag type="success">{{ formatNumber(row.metricValue) }}</el-tag>
          </template>

          <!-- 占比列 -->
          <template v-else-if="col.prop === 'percentage'">
            <el-progress
              :percentage="row.percentage || 0"
              :color="getPercentageColor(row.percentage)"
              :stroke-width="8"
            />
          </template>

          <!-- 其他列 -->
          <template v-else>
            {{ row[col.prop] }}
          </template>
        </template>
      </el-table-column>
    </el-table>

    <!-- 统计信息 -->
    <div v-if="statistics" class="statistics-panel">
      <el-descriptions :column="4" border size="small">
        <el-descriptions-item label="总计值">
          <el-tag type="primary">{{ formatNumber(statistics.totalValue) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="平均值">
          <el-tag type="info">{{ formatNumber(statistics.avgValue) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="最大值">
          <el-tag type="success">{{ formatNumber(statistics.maxValue) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="记录数">
          <el-tag>{{ statistics.recordCount }}</el-tag>
        </el-descriptions-item>
      </el-descriptions>
    </div>

    <!-- 下一级维度提示 -->
    <div v-if="nextLevels && nextLevels.length > 0" class="next-levels-hint">
      <el-alert type="info" :closable="false">
        <template #title>
          <el-icon><InfoFilled /></el-icon>
          可下钻维度：
          <el-tag
            v-for="level in nextLevels"
            :key="level.dimensionCode"
            style="margin-left: 5px"
            @click="handleDrillDownByDimension(level)"
          >
            {{ level.dimensionName }}
          </el-tag>
        </template>
      </el-alert>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { ArrowRight, InfoFilled } from '@element-plus/icons-vue'
import { drillDown } from '@/api/metric-market'

/**
 * DrillDownTree - 指标下钻组件
 *
 * 支持按维度层级逐级下钻分析数据
 */
const props = defineProps({
  // 指标编码
  metricCode: {
    type: String,
    required: true
  },
  // 下钻路径
  drillPath: {
    type: Array,
    default: () => []
  },
  // 父级过滤条件
  parentFilters: {
    type: Object,
    default: () => ({})
  },
  // 时间范围
  dateRange: {
    type: Array,
    default: () => []
  },
  // 聚合类型
  aggregationType: {
    type: String,
    default: 'SUM'
  }
})

const emit = defineEmits(['drill-down', 'level-change'])

// 响应式数据
const loading = ref(false)
const drillData = ref([])
const statistics = ref(null)
const nextLevels = ref([])
const currentLevel = ref(0)
const currentDimension = ref('')

// 表格列定义
const columns = computed(() => {
  return [
    { prop: 'dimension_value', label: currentDimension.value || '维度值', width: 250, sortable: true },
    { prop: 'metric_value', label: '指标值', width: 150, sortable: true },
    { prop: 'percentage', label: '占比(%)', width: 200 },
    { prop: 'record_count', label: '记录数', width: 100 }
  ]
})

// 加载下钻数据
const loadData = async (level = null) => {
  if (level !== null) {
    currentLevel.value = level
  }

  loading.value = true

  try {
    const request = {
      metricCode: props.metricCode,
      drillPath: props.drillPath,
      currentLevel: currentLevel.value,
      parentFilters: props.parentFilters,
      startDate: props.dateRange?.[0] || '',
      endDate: props.dateRange?.[1] || '',
      aggregationType: props.aggregationType,
      limit: 50
    }

    const response = await drillDown(request)

    drillData.value = response.records || []
    statistics.value = response.statistics
    nextLevels.value = response.nextLevels || []
    currentDimension.value = response.levelInfo?.currentLevelName || ''

    emit('level-change', {
      level: currentLevel.value,
      dimension: currentDimension.value,
      totalRecords: drillData.value.length
    })

  } catch (error) {
    console.error('加载下钻数据失败', error)
    ElMessage.error('加载失败：' + (error.message || '未知错误'))
  } finally {
    loading.value = false
  }
}

// 点击行下钻
const handleRowClick = (row) => {
  if (row.hasChildren && row.dimensionValue) {
    handleDrillDown(row)
  }
}

// 下钻到下一级
const handleDrillDown = (row) => {
  const newFilters = {
    ...props.parentFilters,
    [currentDimension.value]: row.dimensionValue
  }

  emit('drill-down', {
    level: currentLevel.value + 1,
    filters: newFilters,
    dimensionValue: row.dimensionValue
  })

  // 更新父级过滤条件并重新加载
  Object.assign(props.parentFilters, newFilters)
  loadData(currentLevel.value + 1)
}

// 按维度下钻
const handleDrillDownByDimension = (levelInfo) => {
  emit('drill-down', {
    level: currentLevel.value + 1,
    dimensionCode: levelInfo.dimensionCode
  })

  loadData(currentLevel.value + 1)
}

// 面包屑导航点击
const handleBreadcrumbClick = (index) => {
  // 重置到指定层级
  currentLevel.value = index
  loadData(index)
}

// 格式化数字
const formatNumber = (value) => {
  if (!value && value !== 0) return '0'
  return Number(value).toLocaleString('zh-CN', { maximumFractionDigits: 2 })
}

// 获取占比颜色
const getPercentageColor = (percentage) => {
  if (percentage >= 50) return '#67c23a'
  if (percentage >= 20) return '#e6a23c'
  return '#f56c6c'
}

// 行样式
const tableRowClassName = ({ row }) => {
  return row.hasChildren ? 'has-children-row' : ''
}

// 监听 props 变化
watch(() => props.metricCode, () => {
  if (props.metricCode) {
    loadData(0)
  }
}, { immediate: true })

// 暴露方法
defineExpose({
  refresh: () => loadData(),
  drillDown: (level) => loadData(level),
  goUp: (level) => loadData(level)
})
</script>

<style scoped>
.drill-down-container {
  width: 100%;
}

.breadcrumb-nav {
  margin-bottom: 15px;
  padding: 10px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.dimension-cell {
  display: flex;
  align-items: center;
  gap: 5px;
}

:deep(.has-children-row) {
  background-color: #f0f9ff;
  cursor: pointer;
}

:deep(.has-children-row:hover) {
  background-color: #e6f7ff;
}

.statistics-panel {
  margin-top: 20px;
  padding: 15px;
  background-color: #fafafa;
  border-radius: 4px;
}

.next-levels-hint {
  margin-top: 15px;
}

:deep(.next-levels-hint .el-tag) {
  cursor: pointer;
  margin: 0 5px;
}

:deep(.next-levels-hint .el-tag:hover) {
  opacity: 0.8;
}
</style>
