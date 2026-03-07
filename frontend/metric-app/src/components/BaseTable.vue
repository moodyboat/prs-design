<template>
  <div class="base-table">
    <el-table
      :data="tableData"
      v-loading="loading"
      :height="height"
      :max-height="maxHeight"
      :stripe="stripe"
      :border="border"
      :size="size"
      :fit="fit"
      :show-header="showHeader"
      :highlight-current-row="highlightCurrentRow"
      :row-key="rowKey"
      :empty-text="emptyText"
      :default-expand-all="defaultExpandAll"
      :expand-row-keys="expandRowKeys"
      @selection-change="handleSelectionChange"
      @current-change="handleCurrentChange"
      @row-click="handleRowClick"
      @row-dblclick="handleRowDblclick"
      @sort-change="handleSortChange"
    >
      <!-- 多选列 -->
      <el-table-column
        v-if="selection"
        type="selection"
        width="55"
        :selectable="selectable"
      />

      <!-- 序号列 -->
      <el-table-column
        v-if="showIndex"
        type="index"
        label="序号"
        width="60"
        :index="indexMethod"
      />

      <!-- 动态列 -->
      <slot />
    </el-table>

    <!-- 分页 -->
    <div v-if="showPagination" class="pagination-container">
      <el-pagination
        :current-page="pagination.current"
        :page-size="pagination.size"
        :page-sizes="pageSizes"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, watch, computed } from 'vue'

const props = defineProps({
  // 表格数据
  data: {
    type: Array,
    default: () => []
  },
  // 加载状态
  loading: {
    type: Boolean,
    default: false
  },
  // 表格高度
  height: {
    type: [String, Number]
  },
  // 最大高度
  maxHeight: {
    type: [String, Number]
  },
  // 是否带斑马纹
  stripe: {
    type: Boolean,
    default: true
  },
  // 是否带边框
  border: {
    type: Boolean,
    default: true
  },
  // 尺寸
  size: {
    type: String,
    default: 'default'
  },
  // 列宽度是否自撑开
  fit: {
    type: Boolean,
    default: true
  },
  // 是否显示表头
  showHeader: {
    type: Boolean,
    default: true
  },
  // 是否高亮当前行
  highlightCurrentRow: {
    type: Boolean,
    default: false
  },
  // 行数据的 Key，用于优化 Table 的渲染
  rowKey: {
    type: [String, Function]
  },
  // 空数据时显示的文本
  emptyText: {
    type: String,
    default: '暂无数据'
  },
  // 是否默认展开所有行
  defaultExpandAll: {
    type: Boolean,
    default: false
  },
  // 可以通过该属性设置当前展开的行，数组包含元素
  expandRowKeys: {
    type: Array
  },
  // 是否显示多选列
  selection: {
    type: Boolean,
    default: false
  },
  // 仅对 type=selection 的列有效，类型为 Function
  selectable: {
    type: Function
  },
  // 是否显示序号列
  showIndex: {
    type: Boolean,
    default: true
  },
  // 自定义序号方法
  indexMethod: {
    type: Function
  },
  // 是否显示分页
  showPagination: {
    type: Boolean,
    default: true
  },
  // 分页信息
  pagination: {
    type: Object,
    default: () => ({
      current: 1,
      size: 10,
      total: 0
    })
  },
  // 分页大小选项
  pageSizes: {
    type: Array,
    default: () => [10, 20, 50, 100]
  }
})

const emit = defineEmits([
  'selection-change',
  'current-change',
  'row-click',
  'row-dblclick',
  'sort-change',
  'page-change',
  'size-change'
])

const tableData = computed(() => props.data)

// 多选变化
const handleSelectionChange = (selection) => {
  emit('selection-change', selection)
}

// 当前行变化
const handleCurrentChange = (currentRow, oldCurrentRow) => {
  emit('current-change', currentRow, oldCurrentRow)
}

// 行点击
const handleRowClick = (row, column, event) => {
  emit('row-click', row, column, event)
}

// 行双击
const handleRowDblclick = (row, column, event) => {
  emit('row-dblclick', row, column, event)
}

// 排序变化
const handleSortChange = (sort) => {
  emit('sort-change', sort)
}

// 页码变化
const handlePageChange = (page) => {
  emit('page-change', page)
}

// 每页数量变化
const handleSizeChange = (size) => {
  emit('size-change', size)
}
</script>

<style scoped>
.base-table {
  width: 100%;
}

.pagination-container {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>
