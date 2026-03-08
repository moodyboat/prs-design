<template>
  <div class="metric-selector">
    <!-- 对话框模式 -->
    <el-dialog
      v-if="mode === 'single'"
      v-model="visible"
      title="选择指标"
      width="80%"
      :close-on-click-modal="false"
      @opened="handleOpened"
    >
      <div class="selector-container">
        <!-- 搜索区域 -->
        <el-form :inline="true" :model="searchForm" class="search-form">
          <el-form-item label="关键词">
            <el-input
              v-model="searchForm.keyword"
              placeholder="指标编码/名称/拼音"
              clearable
              @keyup.enter="handleSearch"
              style="width: 200px"
            />
          </el-form-item>
          <el-form-item label="指标类型">
            <el-select v-model="searchForm.metricType" placeholder="全部" clearable>
              <el-option label="基础指标" value="BASE" />
              <el-option label="复合指标" value="COMPOUND" />
            </el-select>
          </el-form-item>
          <el-form-item label="指标层级">
            <el-select v-model="searchForm.metricLevel" placeholder="全部" clearable>
              <el-option label="L0 基础" :value="0" />
              <el-option label="L1 一级复合" :value="1" />
              <el-option label="L2 二级复合" :value="2" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">
              <el-icon><Search /></el-icon>
              查询
            </el-button>
            <el-button @click="handleReset">
              <el-icon><RefreshLeft /></el-icon>
              重置
            </el-button>
          </el-form-item>
        </el-form>

        <!-- 指标列表（折叠面板分类） -->
        <div class="metric-categories">
          <el-collapse v-model="activeCategories" accordion>
            <!-- 常用指标 -->
            <el-collapse-item title="常用指标" name="recent">
              <MetricList
                :metrics="recentMetrics"
                :selectable="true"
                @select="handleMetricSelect"
              />
            </el-collapse-item>

            <!-- 收藏指标 -->
            <el-collapse-item title="收藏指标" name="favorite">
              <MetricList
                :metrics="favoriteMetrics"
                :selectable="true"
                @select="handleMetricSelect"
              />
            </el-collapse-item>

            <!-- 全部指标 -->
            <el-collapse-item title="全部指标" name="all">
              <el-table
                v-loading="loading"
                :data="metricList"
                highlight-current-row
                @current-change="handleCurrentChange"
                max-height="400"
              >
                <el-table-column type="index" width="50" />
                <el-table-column prop="metricCode" label="指标编码" width="180" />
                <el-table-column prop="metricName" label="指标名称" width="200" />
                <el-table-column prop="metricLevel" label="层级" width="100">
                  <template #default="{ row }">
                    <el-tag :type="getLevelTagType(row.metricLevel)">
                      L{{ row.metricLevel }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="metricType" label="类型" width="120">
                  <template #default="{ row }">
                    {{ row.metricType === 'BASE' ? '基础' : '复合' }}
                  </template>
                </el-table-column>
                <el-table-column prop="aggregationType" label="聚合函数" width="120" />
                <el-table-column prop="description" label="描述" show-overflow-tooltip />
                <el-table-column label="操作" width="120" fixed="right">
                  <template #default="{ row }">
                    <el-button
                      type="primary"
                      size="small"
                      @click="handleMetricSelect(row)"
                      v-if="showConfig"
                    >
                      配置
                    </el-button>
                    <el-button
                      type="primary"
                      size="small"
                      @click="handleMetricSelect(row)"
                      v-else
                    >
                      选择
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>

              <el-pagination
                v-model:current-page="pagination.current"
                v-model:page-size="pagination.size"
                :page-sizes="[10, 20, 50, 100]"
                :total="pagination.total"
                layout="total, sizes, prev, pager, next, jumper"
                style="margin-top: 20px; text-align: right"
                @size-change="handleSearch"
                @current-change="handleSearch"
              />
            </el-collapse-item>
          </el-collapse>
        </div>
      </div>

      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" :disabled="!selectedMetric" @click="handleConfirm">
          确定
        </el-button>
      </template>
    </el-dialog>

    <!-- 侧边栏多选模式 -->
    <div v-else class="metric-selector-multiple">
      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-input
          v-model="searchForm.keyword"
          placeholder="搜索指标..."
          clearable
          @input="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <div class="actions">
          <el-button size="small" @click="handleSelectAll">全选</el-button>
          <el-button size="small" @click="handleInvertSelect">反选</el-button>
          <el-button size="small" @click="handleClearSelection">清空</el-button>
        </div>
      </div>

      <!-- 分类选择 -->
      <div class="category-tabs">
        <el-radio-group v-model="activeCategory" size="small">
          <el-radio-button label="recent">常用</el-radio-button>
          <el-radio-button label="favorite">收藏</el-radio-button>
          <el-radio-button label="base">基础指标</el-radio-button>
          <el-radio-button label="compound">复合指标</el-radio-button>
          <el-radio-button label="all">全部</el-radio-button>
        </el-radio-group>
      </div>

      <!-- 指标列表 -->
      <div class="metric-list-container">
        <div
          v-for="metric in displayMetrics"
          :key="metric.id"
          class="metric-item"
          :class="{ selected: isMetricSelected(metric) }"
          draggable="true"
          @dragstart="handleDragStart(metric.id, $event)"
          @dragover.prevent
          @drop="handleDrop(metric.id, $event)"
          @click="toggleMetricSelection(metric)"
        >
          <el-checkbox
            :model-value="isMetricSelected(metric)"
            @change="toggleMetricSelection(metric)"
          />
          <div class="metric-info">
            <div class="metric-name">{{ metric.metricName }}</div>
            <div class="metric-meta">
              <el-tag size="small" :type="getLevelTagType(metric.metricLevel)">
                L{{ metric.metricLevel }}
              </el-tag>
              <span class="metric-code">{{ metric.metricCode }}</span>
            </div>
          </div>
          <el-button
            v-if="showConfig && metric.metricType === 'COMPOUND'"
            size="small"
            @click.stop="handleConfig(metric)"
          >
            <el-icon><Setting /></el-icon>
            配置
          </el-button>
          <el-icon class="drag-handle"><Rank /></el-icon>
        </div>
      </div>

      <!-- 已选统计 -->
      <div class="selection-summary">
        <span>已选 {{ selectedMetrics.length }} 个</span>
        <span v-if="maxSelect">/ {{ maxSelect }}</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, watch, onMounted } from 'vue'
import { Search, RefreshLeft, Setting, Rank } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { listMetricBase } from '@/api/metric-base'

/**
 * MetricSelector - 通用指标选择器组件
 *
 * @props
 * - modelValue: [Array, Object] - v-model绑定的已选指标
 * - mode: String - 选择模式 ('single' | 'multiple')
 * - excludeCodes: Array - 排除的指标编码
 * - maxSelect: Number - 最大选择数量（多选模式）
 * - showConfig: Boolean - 是否显示配置按钮
 * - metrics: Array - 外部传入指标列表
 * - autoLoad: Boolean - 是否自动加载
 */
const props = defineProps({
  modelValue: {
    type: [Array, Object],
    default: () => []
  },
  mode: {
    type: String,
    default: 'single',
    validator: (val) => ['single', 'multiple'].includes(val)
  },
  excludeCodes: {
    type: Array,
    default: () => []
  },
  maxSelect: {
    type: Number,
    default: null
  },
  showConfig: {
    type: Boolean,
    default: false
  },
  metrics: {
    type: Array,
    default: null
  },
  autoLoad: {
    type: Boolean,
    default: true
  }
})

const emit = defineEmits(['update:modelValue', 'select', 'config', 'remove'])

// 响应式数据
const visible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const loading = ref(false)
const searchForm = reactive({
  keyword: '',
  metricType: '',
  metricLevel: null
})
const pagination = reactive({
  current: 1,
  size: 20,
  total: 0
})

const metricList = ref([])
const selectedMetric = ref(null)
const selectedMetrics = ref([])
const activeCategories = ref(['all'])
const activeCategory = ref('all')
const recentMetrics = ref([])
const favoriteMetrics = ref([])
const dragMetricId = ref(null)

// 计算属性：显示的指标列表
const displayMetrics = computed(() => {
  let metrics = props.metrics || metricList.value

  // 根据分类过滤
  if (props.mode === 'multiple') {
    switch (activeCategory.value) {
      case 'recent':
        metrics = recentMetrics.value
        break
      case 'favorite':
        metrics = favoriteMetrics.value
        break
      case 'base':
        metrics = metrics.filter(m => m.metricType === 'BASE')
        break
      case 'compound':
        metrics = metrics.filter(m => m.metricType === 'COMPOUND')
        break
    }
  }

  // 搜索过滤
  if (searchForm.keyword) {
    const keyword = searchForm.keyword.toLowerCase()
    metrics = metrics.filter(m =>
      m.metricCode?.toLowerCase().includes(keyword) ||
      m.metricName?.toLowerCase().includes(keyword)
    )
  }

  // 排除已选
  metrics = metrics.filter(m => !props.excludeCodes.includes(m.metricCode))

  return metrics
})

// 加载数据
const loadData = async () => {
  if (!props.autoLoad || props.metrics) return

  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      ...searchForm
    }
    const response = await listMetricBase(params)

    metricList.value = (response.records || []).filter(
      item => !props.excludeCodes.includes(item.metricCode)
    )
    pagination.total = response.total || 0

    // 加载常用和收藏指标（从localStorage）
    loadRecentAndFavorite()
  } catch (error) {
    ElMessage.error('查询失败：' + error.message)
  } finally {
    loading.value = false
  }
}

// 加载常用和收藏指标
const loadRecentAndFavorite = () => {
  try {
    const recent = JSON.parse(localStorage.getItem('recent_metrics') || '[]')
    const favorite = JSON.parse(localStorage.getItem('favorite_metrics') || '[]')

    recentMetrics.value = recent
      .map(code => metricList.value.find(m => m.metricCode === code))
      .filter(Boolean)

    favoriteMetrics.value = favorite
      .map(code => metricList.value.find(m => m.metricCode === code))
      .filter(Boolean)
  } catch (error) {
    console.warn('加载常用指标失败', error)
  }
}

// 搜索
const handleSearch = () => {
  if (props.mode === 'single') {
    pagination.current = 1
    loadData()
  }
}

// 重置
const handleReset = () => {
  searchForm.keyword = ''
  searchForm.metricType = ''
  searchForm.metricLevel = null
  pagination.current = 1
  handleSearch()
}

// 当前选择变化
const handleCurrentChange = (row) => {
  selectedMetric.value = row
}

// 选择指标
const handleMetricSelect = (metric) => {
  if (props.mode === 'single') {
    selectedMetric.value = metric
  } else {
    toggleMetricSelection(metric)
  }
}

// 确认选择
const handleConfirm = () => {
  if (props.mode === 'single') {
    if (!selectedMetric.value) {
      ElMessage.warning('请选择一个指标')
      return
    }
    emit('select', selectedMetric.value)

    // 添加到常用
    addToRecent(selectedMetric.value.metricCode)

    visible.value = false
    selectedMetric.value = null
  } else {
    emit('select', selectedMetrics.value)
  }
}

// 配置指标
const handleConfig = (metric) => {
  emit('config', metric)
}

// 添加到常用
const addToRecent = (metricCode) => {
  try {
    let recent = JSON.parse(localStorage.getItem('recent_metrics') || '[]')
    recent = recent.filter(code => code !== metricCode)
    recent.unshift(metricCode)
    recent = recent.slice(0, 10) // 只保留最近10个
    localStorage.setItem('recent_metrics', JSON.stringify(recent))
  } catch (error) {
    console.warn('保存常用指标失败', error)
  }
}

// 多选模式：判断是否已选
const isMetricSelected = (metric) => {
  return selectedMetrics.value.some(m => m.id === metric.id)
}

// 多选模式：切换选择状态
const toggleMetricSelection = (metric) => {
  const index = selectedMetrics.value.findIndex(m => m.id === metric.id)

  if (index > -1) {
    selectedMetrics.value.splice(index, 1)
  } else {
    // 检查最大数量限制
    if (props.maxSelect && selectedMetrics.value.length >= props.maxSelect) {
      ElMessage.warning(`最多只能选择 ${props.maxSelect} 个指标`)
      return
    }
    selectedMetrics.value.push(metric)
  }

  emit('update:modelValue', selectedMetrics.value)
}

// 全选
const handleSelectAll = () => {
  selectedMetrics.value = [...displayMetrics.value]
  emit('update:modelValue', selectedMetrics.value)
}

// 反选
const handleInvertSelect = () => {
  const selectedIds = new Set(selectedMetrics.value.map(m => m.id))
  selectedMetrics.value = displayMetrics.value
    .filter(m => !selectedIds.has(m.id))
  emit('update:modelValue', selectedMetrics.value)
}

// 清空选择
const handleClearSelection = () => {
  selectedMetrics.value = []
  emit('update:modelValue', [])
}

// 拖拽排序
const handleDragStart = (metricId, event) => {
  dragMetricId.value = metricId
  event.dataTransfer.effectAllowed = 'move'
}

const handleDrop = (targetMetricId, event) => {
  event.preventDefault()
  if (dragMetricId.value === null || dragMetricId.value === targetMetricId) return

  const fromIndex = selectedMetrics.value.findIndex(m => m.id === dragMetricId.value)
  const toIndex = selectedMetrics.value.findIndex(m => m.id === targetMetricId)

  if (fromIndex > -1 && toIndex > -1) {
    const item = selectedMetrics.value[fromIndex]
    selectedMetrics.value.splice(fromIndex, 1)
    selectedMetrics.value.splice(toIndex, 0, item)
    emit('update:modelValue', selectedMetrics.value)
  }

  dragMetricId.value = null
}

// 获取层级标签类型
const getLevelTagType = (level) => {
  const types = { 0: 'success', 1: 'warning', 2: 'danger' }
  return types[level] || 'info'
}

// 对话框打开时
const handleOpened = () => {
  loadData()
}

// 监听 modelValue 变化
watch(() => props.modelValue, (newVal) => {
  if (props.mode === 'single') {
    if (typeof newVal === 'boolean') {
      visible.value = newVal
    }
  } else {
    if (Array.isArray(newVal)) {
      selectedMetrics.value = [...newVal]
    }
  }
}, { immediate: true })

// 生命周期
onMounted(() => {
  if (props.mode === 'single') {
    loadData()
  }
})

// MetricList 子组件定义
const MetricList = {
  name: 'MetricList',
  props: {
    metrics: Array,
    selectable: Boolean
  },
  emits: ['select'],
  template: `
    <div class="metric-list-simple">
      <div
        v-for="metric in metrics"
        :key="metric.id"
        class="metric-item-simple"
        @click="$emit('select', metric)"
      >
        <span class="metric-name">{{ metric.metricName }}</span>
        <el-tag size="small">{{ metric.metricCode }}</el-tag>
      </div>
      <el-empty v-if="metrics.length === 0" description="暂无数据" />
    </div>
  `
}

// 暴露方法
defineExpose({
  refresh: loadData,
  getSelected: () => props.mode === 'single' ? selectedMetric.value : selectedMetrics.value,
  clearSelection: () => {
    if (props.mode === 'single') {
      selectedMetric.value = null
    } else {
      handleClearSelection()
    }
  }
})
</script>

<style scoped>
.selector-container {
  min-height: 400px;
}

.search-form {
  margin-bottom: 20px;
}

.metric-categories {
  margin-top: 20px;
}

/* 多选模式样式 */
.metric-selector-multiple {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.search-bar {
  display: flex;
  gap: 10px;
  margin-bottom: 10px;
}

.search-bar .el-input {
  flex: 1;
}

.actions {
  display: flex;
  gap: 5px;
}

.category-tabs {
  margin-bottom: 10px;
}

.metric-list-container {
  flex: 1;
  overflow-y: auto;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  padding: 10px;
}

.metric-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px;
  background-color: var(--el-bg-color);
  border: 1px solid #ebeef5;
  border-radius: 4px;
  margin-bottom: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.metric-item:hover {
  background-color: var(--el-fill-color-light, #f5f7fa);
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.metric-item.selected {
  background-color: var(--el-color-primary-light-9, #ecf5ff);
  border-color: var(--el-color-primary);
}

.metric-info {
  flex: 1;
}

.metric-name {
  font-weight: 500;
  margin-bottom: 4px;
}

.metric-meta {
  display: flex;
  align-items: center;
  gap: 8px;
}

.metric-code {
  font-size: 12px;
  color: #909399;
}

.drag-handle {
  cursor: move;
  color: #909399;
}

.selection-summary {
  padding: 10px;
  text-align: center;
  background-color: #f5f7fa;
  border-radius: 4px;
  font-weight: 500;
}

/* 简单列表样式 */
.metric-list-simple {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.metric-item-simple {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px;
  background-color: #f5f7fa;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
}

.metric-item-simple:hover {
  background-color: #e6f7ff;
}
</style>
