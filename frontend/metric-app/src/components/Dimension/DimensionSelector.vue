<template>
  <div class="dimension-selector">
    <!-- 搜索区域 -->
    <el-input
      v-model="searchKeyword"
      placeholder="搜索维度表、字段名、编码..."
      clearable
      @input="handleSearch"
    >
      <template #prefix>
        <el-icon><Search /></el-icon>
      </template>
    </el-input>

    <!-- 主内容区域 -->
    <div class="selector-content">
      <!-- 左侧：维度树 -->
      <div class="dimension-tree-panel">
        <div class="panel-header">
          <span>可选维度</span>
          <el-tag v-if="mode === 'multiple'" size="small" type="info">
            已选 {{ selectedDimensions.length }} / {{ maxSelect || '∞' }}
          </el-tag>
        </div>

        <el-tree
          ref="treeRef"
          v-loading="loading"
          :data="filteredTreeData"
          show-checkbox
          node-key="id"
          :check-strictly="mode === 'single'"
          :default-checked-keys="defaultCheckedKeys"
          :props="treeProps"
          :filter-node-method="filterNode"
          @check="handleCheck"
          @check-change="handleCheckChange"
        >
          <template #default="{ node, data }">
            <div class="tree-node">
              <!-- 表节点 -->
              <template v-if="data.type === 'table'">
                <el-icon><Folder /></el-icon>
                <span class="node-label">{{ data.tableName }}</span>
                <el-tag size="small" type="info">{{ data.tableCode }}</el-tag>
              </template>

              <!-- 字段节点 -->
              <template v-else>
                <el-icon><Key /></el-icon>
                <span class="node-label">{{ data.fieldName }}</span>
                <el-tag size="small" type="warning">{{ data.fieldCode }}</el-tag>
              </template>
            </div>
          </template>
        </el-tree>
      </div>

      <!-- 右侧：已选维度预览 -->
      <div class="selected-panel" v-if="mode === 'multiple' || selectedDimensions.length > 0">
        <div class="panel-header">
          <span>已选维度</span>
          <div>
            <el-button
              v-if="showPreview"
              size="small"
              @click="handlePreviewSql"
              :disabled="selectedDimensions.length === 0"
            >
              <el-icon><View /></el-icon>
              预览SQL
            </el-button>
            <el-button size="small" @click="handleClear" v-if="mode === 'multiple'">
              <el-icon><Delete /></el-icon>
              清空
            </el-button>
          </div>
        </div>

        <!-- 多选模式：可拖拽排序列表 -->
        <el-scrollbar v-if="mode === 'multiple'" height="300">
          <div class="selected-list">
            <div
              v-for="(dim, index) in selectedDimensions"
              :key="dim.id"
              class="selected-item"
              draggable="true"
              @dragstart="handleDragStart(index, $event)"
              @dragover.prevent
              @drop="handleDrop(index, $event)"
            >
              <el-icon class="drag-handle"><Rank /></el-icon>
              <div class="item-content">
                <span class="item-label">{{ dim.fieldName }}</span>
                <el-tag size="small">{{ dim.fieldCode }}</el-tag>
              </div>
              <el-button
                type="danger"
                size="small"
                circle
                @click="handleRemove(index)"
              >
                <el-icon><Close /></el-icon>
              </el-button>
            </div>
            <el-empty v-if="selectedDimensions.length === 0" description="暂无已选维度" />
          </div>
        </el-scrollbar>

        <!-- 单选模式：显示当前选择 -->
        <div v-else class="selected-single">
          <div v-if="selectedDimensions.length > 0" class="selected-item">
            <div class="item-content">
              <span class="item-label">{{ selectedDimensions[0].fieldName }}</span>
              <el-tag size="small">{{ selectedDimensions[0].fieldCode }}</el-tag>
            </div>
            <el-button
              type="danger"
              size="small"
              circle
              @click="handleClear"
            >
              <el-icon><Close /></el-icon>
            </el-button>
          </div>
          <el-empty v-else description="未选择维度" />
        </div>
      </div>
    </div>

    <!-- SQL预览对话框 -->
    <el-dialog
      v-model="previewVisible"
      title="维度脊柱SQL预览"
      width="80%"
      :close-on-click-modal="false"
    >
      <el-card>
        <template #header>
          <div class="card-header">
            <span>生成的SQL</span>
            <div>
              <el-button @click="copySql">复制SQL</el-button>
              <el-button @click="downloadSql">下载</el-button>
            </div>
          </div>
        </template>
        <pre class="sql-code">{{ generatedSql }}</pre>
      </el-card>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted, nextTick } from 'vue'
import { Search, Folder, Key, View, Delete, Close, Rank } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { listDimTables } from '@/api/dimension'
import { listDimFields } from '@/api/dimField'
import { getMetricDimensions } from '@/api/metric-dimension'
import { SELECTOR_SIZE } from '@/constants/pagination'

/**
 * DimensionSelector - 通用维度选择器组件
 *
 * @props
 * - modelValue: Array - v-model绑定的已选维度列表
 * - mode: String - 选择模式 ('single' | 'multiple')
 * - excludeCodes: Array - 排除的维度编码
 * - maxSelect: Number - 最大选择数量（多选模式）
 * - showPreview: Boolean - 是否显示SQL预览按钮
 * - autoLoad: Boolean - 是否自动加载已保存配置
 * - dataSource: String - 数据来源 ('config' | 'manual')
 * - metricCode: String - 指标编码（从配置加载时使用）
 */
const props = defineProps({
  modelValue: {
    type: Array,
    default: () => []
  },
  mode: {
    type: String,
    default: 'multiple',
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
  showPreview: {
    type: Boolean,
    default: false
  },
  autoLoad: {
    type: Boolean,
    default: false
  },
  dataSource: {
    type: String,
    default: 'manual',
    validator: (val) => ['config', 'manual'].includes(val)
  },
  metricCode: {
    type: String,
    default: ''
  }
})

const emit = defineEmits(['update:modelValue', 'select', 'change', 'preview'])

// 响应式数据
const loading = ref(false)
const searchKeyword = ref('')
const treeRef = ref()
const dimensionTables = ref([])
const dimensionFields = ref([])
const selectedDimensions = ref([])
const filteredTreeData = ref([])
const previewVisible = ref(false)
const generatedSql = ref('')
const dragIndex = ref(null)

// 树形组件配置
const treeProps = {
  children: 'children',
  label: 'label',
  disabled: 'disabled'
}

// 计算属性：默认选中的节点key
const defaultCheckedKeys = computed(() => {
  return selectedDimensions.value.map(d => d.id)
})

// 初始化：加载数据
const loadData = async () => {
  loading.value = true
  try {
    // 加载维度表
    const tableRes = await listDimTables({ current: 1, size: SELECTOR_SIZE })
    dimensionTables.value = (tableRes.records || []).filter(
      t => !props.excludeCodes.includes(t.tableCode)
    )

    // 加载维度字段
    const fieldPromises = dimensionTables.value.map(table =>
      listDimFields({ tableCode: table.tableCode })
    )
    const fieldResults = await Promise.all(fieldPromises)

    dimensionFields.value = fieldResults.flatMap(res => res.records || [])

    // 自动加载已保存配置
    if (props.autoLoad && props.metricCode && props.dataSource === 'config') {
      await loadSavedConfig()
    } else {
      // 使用传入的 modelValue
      selectedDimensions.value = [...props.modelValue]
    }

    // 构建树形数据
    buildTreeData()
  } catch (error) {
    ElMessage.error('加载维度数据失败：' + error.message)
  } finally {
    loading.value = false
  }
}

// 加载已保存的配置
const loadSavedConfig = async () => {
  try {
    const res = await getMetricDimensions(props.metricCode)
    const savedDimensions = res.records || []

    // 匹配完整的维度字段信息
    selectedDimensions.value = savedDimensions
      .map(saved => dimensionFields.value.find(f => f.fieldCode === saved.dimFieldCode))
      .filter(Boolean)

    emit('update:modelValue', selectedDimensions.value)
  } catch (error) {
    console.warn('加载已保存配置失败，使用默认值', error)
  }
}

// 构建树形数据
const buildTreeData = () => {
  const tree = dimensionTables.value.map(table => {
    const fields = dimensionFields.value
      .filter(f => f.tableCode === table.tableCode)
      .filter(f => !props.excludeCodes.includes(f.fieldCode))
      .map(field => ({
        id: `field_${field.id}`,
        type: 'field',
        ...field,
        label: field.fieldName,
        disabled: props.mode === 'single' && selectedDimensions.value.length > 0 &&
                 !selectedDimensions.value.some(s => s.id === field.id)
      }))

    return {
      id: `table_${table.id}`,
      type: 'table',
      ...table,
      label: table.tableName,
      children: fields
    }
  }).filter(t => t.children.length > 0)

  filteredTreeData.value = tree
}

// 搜索过滤
const handleSearch = () => {
  treeRef.value?.filter(searchKeyword.value)
}

const filterNode = (value, data) => {
  if (!value) return true

  const keyword = value.toLowerCase()
  if (data.type === 'table') {
    return data.tableName?.toLowerCase().includes(keyword) ||
           data.tableCode?.toLowerCase().includes(keyword)
  } else {
    return data.fieldName?.toLowerCase().includes(keyword) ||
           data.fieldCode?.toLowerCase().includes(keyword)
  }
}

// 处理选中
const handleCheck = (data, { checkedNodes }) => {
  if (props.mode === 'single') {
    // 单选模式：只取最后一个选中的字段节点
    const selectedFields = checkedNodes.filter(n => n.type === 'field')
    if (selectedFields.length > 0) {
      selectedDimensions.value = [selectedFields[selectedFields.length - 1]]
      emit('update:modelValue', selectedDimensions.value)
      emit('select', selectedDimensions.value[0])
    }
  }
}

const handleCheckChange = (data, checked, indeterminate) => {
  if (props.mode === 'multiple' && data.type === 'field') {
    if (checked) {
      // 检查最大数量限制
      if (props.maxSelect && selectedDimensions.value.length >= props.maxSelect) {
        ElMessage.warning(`最多只能选择 ${props.maxSelect} 个维度`)
        nextTick(() => {
          treeRef.value.setChecked(data.id, false)
        })
        return
      }

      // 检查是否已存在
      if (!selectedDimensions.value.some(s => s.id === data.id)) {
        selectedDimensions.value.push(data)
      }
    } else {
      selectedDimensions.value = selectedDimensions.value.filter(s => s.id !== data.id)
    }

    emit('update:modelValue', selectedDimensions.value)
    emit('change', selectedDimensions.value)
  }
}

// 移除已选项
const handleRemove = (index) => {
  const removed = selectedDimensions.value[index]
  selectedDimensions.value.splice(index, 1)
  treeRef.value?.setChecked(removed.id, false)
  emit('update:modelValue', selectedDimensions.value)
  emit('change', selectedDimensions.value)
}

// 清空已选
const handleClear = () => {
  selectedDimensions.value.forEach(d => {
    treeRef.value?.setChecked(d.id, false)
  })
  selectedDimensions.value = []
  emit('update:modelValue', [])
  emit('change', [])
}

// 拖拽排序
const handleDragStart = (index, event) => {
  dragIndex.value = index
  event.dataTransfer.effectAllowed = 'move'
}

const handleDrop = (targetIndex, event) => {
  event.preventDefault()
  if (dragIndex.value === null || dragIndex.value === targetIndex) return

  const item = selectedDimensions.value[dragIndex.value]
  selectedDimensions.value.splice(dragIndex.value, 1)
  selectedDimensions.value.splice(targetIndex, 0, item)

  emit('update:modelValue', selectedDimensions.value)
  emit('change', selectedDimensions.value)
  dragIndex.value = null
}

// 预览SQL
const handlePreviewSql = () => {
  if (selectedDimensions.value.length === 0) {
    ElMessage.warning('请先选择维度')
    return
  }

  // 生成SQL预览（实际SQL生成需要后端支持）
  const fieldCodes = selectedDimensions.value.map(d => d.fieldCode)
  const tableCodes = [...new Set(selectedDimensions.value.map(d => d.tableCode))]

  generatedSql.value = `-- 维度脊柱SQL预览
SELECT DISTINCT
  ${fieldCodes.map(code => `DIM.${code}`).join(',\n  ')}
FROM (
  ${tableCodes.map((code, i) => {
    if (i === 0) return `  SELECT * FROM ${code}`
    return `  CROSS JOIN ${code}`
  }).join('\n  ')}
) DIM
-- WHERE 子句（可选的过滤条件）
-- ORDER BY ${fieldCodes[0]}
`

  previewVisible.value = true
  emit('preview', {
    dimensions: selectedDimensions.value,
    sql: generatedSql.value
  })
}

// 复制SQL
const copySql = () => {
  navigator.clipboard.writeText(generatedSql.value).then(() => {
    ElMessage.success('SQL已复制到剪贴板')
  })
}

// 下载SQL
const downloadSql = () => {
  const blob = new Blob([generatedSql.value], { type: 'text/plain' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = `dimension-spine-${Date.now()}.sql`
  link.click()
  URL.revokeObjectURL(url)
  ElMessage.success('SQL文件下载成功')
}

// 监听 modelValue 变化
watch(() => props.modelValue, (newVal) => {
  if (JSON.stringify(newVal) !== JSON.stringify(selectedDimensions.value)) {
    selectedDimensions.value = [...newVal]
  }
}, { deep: true })

// 生命周期
onMounted(() => {
  loadData()
})

// 暴露方法
defineExpose({
  refresh: loadData,
  getSelected: () => selectedDimensions.value,
  clearSelection: handleClear
})
</script>

<style scoped>
.dimension-selector {
  width: 100%;
  height: 100%;
}

.selector-content {
  display: flex;
  gap: 16px;
  margin-top: 16px;
  height: calc(100% - 32px);
}

.dimension-tree-panel,
.selected-panel {
  flex: 1;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 16px;
  background-color: #f5f7fa;
  border-bottom: 1px solid #dcdfe6;
  font-weight: 500;
}

.dimension-tree-panel :deep(.el-tree) {
  flex: 1;
  overflow-y: auto;
  padding: 10px;
}

.tree-node {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
}

.node-label {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.selected-panel {
  min-width: 250px;
}

.selected-list {
  padding: 10px;
}

.selected-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  background-color: #f5f7fa;
  border-radius: 4px;
  margin-bottom: 8px;
  transition: all 0.3s;
  cursor: move;
}

.selected-item:hover {
  background-color: #e6f7ff;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.drag-handle {
  cursor: move;
  color: #909399;
}

.item-content {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 8px;
}

.item-label {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.selected-single {
  padding: 10px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.sql-code {
  background-color: #f5f7fa;
  padding: 16px;
  border-radius: 4px;
  overflow-x: auto;
  font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', monospace;
  font-size: 13px;
  line-height: 1.6;
  color: #303133;
  max-height: 400px;
  overflow-y: auto;
}

/* 单选模式调整 */
.dimension-selector.mode-single .selected-panel {
  min-width: 200px;
}
</style>
