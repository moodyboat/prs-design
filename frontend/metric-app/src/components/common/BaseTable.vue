<template>
  <div class="common-table">
    <el-table
      :data="tableData"
      :border="border"
      :stripe="stripe"
      :size="size"
      :height="height"
      :max-height="maxHeight"
      :fit="fit"
      :show-header="showHeader"
      :highlight-current-row="highlightCurrentRow"
      :row-class-name="rowClassName"
      :row-style="rowStyle"
      :cell-class-name="cellClassName"
      :cell-style="cellStyle"
      :header-row-class-name="headerRowClassName"
      :header-row-style="headerRowStyle"
      :header-cell-class-name="headerCellClassName"
      :header-cell-style="headerCellStyle"
      :empty-text="emptyText"
      :default-expand-all="defaultExpandAll"
      :expand-row-keys="expandRowKeys"
      :default-sort="defaultSort"
      :tooltip-effect="tooltipEffect"
      :show-summary="showSummary"
      :sum-text="sumText"
      :summary-method="summaryMethod"
      :span-method="spanMethod"
      :select-on-indeterminate="selectOnIndeterminate"
      :indent="indent"
  懒加载
      :lazy="lazy"
      :load="load"
      @select="handleSelect"
      @select-all="handleSelectAll"
      @selection-change="handleSelectionChange"
      @cell-mouse-enter="handleCellMouseEnter"
      @cell-mouse-leave="handleCellMouseLeave"
      @cell-click="handleCellClick"
      @cell-dblclick="handleCellDblclick"
      @row-click="handleRowClick"
      @row-contextmenu="handleRowContextmenu"
      @row-dblclick="handleRowDblclick"
      @header-click="handleHeaderClick"
      @header-contextmenu="handleHeaderContextmenu"
      @sort-change="handleSortChange"
      @filter-change="handleFilterChange"
      @current-change="handleCurrentChange"
      @header-dragend="handleHeaderDragend"
      @expand-change="handleExpandChange"
    >
      <slot></slot>
    </el-table>

    <div v-if="showPagination" class="pagination-container">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="pageSizes"
        :total="total"
        :layout="paginationLayout"
        :background="paginationBackground"
        :small="paginationSmall"
        :hide-on-single-page="hideOnSinglePage"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'

const props = defineProps({
  // 表格数据
  tableData: {
    type: Array,
    default: () => []
  },
  // 表格尺寸
  size: {
    type: String,
    default: 'default'
  },
  // 是否带有纵向边框
  border: {
    type: Boolean,
    default: true
  },
  // 是否为斑马纹 table
  stripe: {
    type: Boolean,
    default: true
  },
  // Table 的高度
  height: {
    type: [String, Number],
    default: null
  },
  // Table 的最大高度
  maxHeight: {
    type: [String, Number],
    default: null
  },
  // 列的宽度是否自撑开
  fit: {
    type: Boolean,
    default: true
  },
  // 是否显示表头
  showHeader: {
    type: Boolean,
    default: true
  },
  // 是否要高亮当前行
  highlightCurrentRow: {
    type: Boolean,
    default: false
  },
  // 行的 className 的回调方法
  rowClassName: {
    type: [String, Function],
    default: ''
  },
  // 行的 style 的回调方法
  rowStyle: {
    type: [Object, Function],
    default: () => ({})
  },
  // 单元格的 className 的回调方法
  cellClassName: {
    type: [String, Function],
    default: ''
  },
  // 单元格的 style 的回调方法
  cellStyle: {
    type: [Object, Function],
    default: () => ({})
  },
  // 表头行的 className 的回调方法
  headerRowClassName: {
    type: [String, Function],
    default: ''
  },
  // 表头行的 style 的回调方法
  headerRowStyle: {
    type: [Object, Function],
    default: () => ({})
  },
  // 表头单元格的 className 的回调方法
  headerCellClassName: {
    type: [String, Function],
    default: ''
  },
  // 表头单元格的 style 的回调方法
  headerCellStyle: {
    type: [Object, Function],
    default: () => ({})
  },
  // 空数据时显示的文本内容
  emptyText: {
    type: String,
    default: '暂无数据'
  },
  // 是否默认展开所有行
  defaultExpandAll: {
    type: Boolean,
    default: false
  },
  // 可以通过该属性设置目前展开的行
  expandRowKeys: {
    type: Array,
    default: () => []
  },
  // 默认的排序列的 prop 和顺序
  defaultSort: {
    type: Object,
    default: () => ({ prop: '', order: '' })
  },
  // tooltip effect 属性
  tooltipEffect: {
    type: String,
    default: 'dark'
  },
  // 是否在表尾显示合计行
  showSummary: {
    type: Boolean,
    default: false
  },
  // 合计行第一列的文本
  sumText: {
    type: String,
    default: '合计'
  },
  // 自定义的合计计算方法
  summaryMethod: {
    type: Function,
    default: null
  },
  // 合并行或列的计算方法
  spanMethod: {
    type: Function,
    default: null
  },
  // 在多选表格中，当仅有部分行被选中时的点击行为
  selectOnIndeterminate: {
    type: Boolean,
    default: false
  },
  // 展示树形数据时，树节点的缩进
  indent: {
    type: Number,
    default: 16
  },
  // 是否懒加载子节点数据
  lazy: {
    type: Boolean,
    default: false
  },
  // 加载子节点数据的函数
  load: {
    type: Function,
    default: null
  },

  // 分页配置
  showPagination: {
    type: Boolean,
    default: true
  },
  currentPage: {
    type: Number,
    default: 1
  },
  pageSize: {
    type: Number,
    default: 10
  },
  pageSizes: {
    type: Array,
    default: () => [10, 20, 50, 100]
  },
  total: {
    type: Number,
    default: 0
  },
  paginationLayout: {
    type: String,
    default: 'total, sizes, prev, pager, next, jumper'
  },
  paginationBackground: {
    type: Boolean,
    default: true
  },
  paginationSmall: {
    type: Boolean,
    default: false
  },
  hideOnSinglePage: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits([
  'select',
  'select-all',
  'selection-change',
  'cell-mouse-enter',
  'cell-mouse-leave',
  'cell-click',
  'cell-dblclick',
  'row-click',
  'row-contextmenu',
  'row-dblclick',
  'header-click',
  'header-contextmenu',
  'sort-change',
  'filter-change',
  'current-change',
  'header-dragend',
  'expand-change',
  'size-change',
  'page-change'
])

const handleSelect = (selection, row) => {
  emit('select', selection, row)
}

const handleSelectAll = (selection) => {
  emit('select-all', selection)
}

const handleSelectionChange = (selection) => {
  emit('selection-change', selection)
}

const handleCellMouseEnter = (row, column, cell, event) => {
  emit('cell-mouse-enter', row, column, cell, event)
}

const handleCellMouseLeave = (row, column, cell, event) => {
  emit('cell-mouse-leave', row, column, cell, event)
}

const handleCellClick = (row, column, cell, event) => {
  emit('cell-click', row, column, cell, event)
}

const handleCellDblclick = (row, column, cell, event) => {
  emit('cell-dblclick', row, column, cell, event)
}

const handleRowClick = (row, column, event) => {
  emit('row-click', row, column, event)
}

const handleRowContextmenu = (row, column, event) => {
  emit('row-contextmenu', row, column, event)
}

const handleRowDblclick = (row, column, event) => {
  emit('row-dblclick', row, column, event)
}

const handleHeaderClick = (column, event) => {
  emit('header-click', column, event)
}

const handleHeaderContextmenu = (column, event) => {
  emit('header-contextmenu', column, event)
}

const handleSortChange = (sort) => {
  emit('sort-change', sort)
}

const handleFilterChange = (filters) => {
  emit('filter-change', filters)
}

const handleCurrentChange = (currentRow, oldCurrentRow) => {
  emit('current-change', currentRow, oldCurrentRow)
}

const handleHeaderDragend = (newWidth, oldWidth, column, event) => {
  emit('header-dragend', newWidth, oldWidth, column, event)
}

const handleExpandChange = (row, expandedRows) => {
  emit('expand-change', row, expandedRows)
}

const handleSizeChange = (val) => {
  emit('size-change', val)
}

const handlePageChange = (val) => {
  emit('page-change', val)
}
</script>

<style scoped>
.common-table {
  width: 100%;
}

.pagination-container {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>
