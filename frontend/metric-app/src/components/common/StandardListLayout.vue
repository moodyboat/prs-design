<template>
  <div class="standard-list-layout">
    <el-card>
      <!-- 卡片Header：标题 + 操作按钮 -->
      <template #header v-if="title || showAddButton">
        <div class="layout-header">
          <span class="layout-title">{{ title }}</span>
          <div class="layout-actions">
            <slot name="header-actions">
              <el-button v-if="showAddButton" type="primary" @click="handleAdd">
                <el-icon><Plus /></el-icon>
                {{ addButtonText }}
              </el-button>
            </slot>
          </div>
        </div>
      </template>

      <!-- 查询表单区域 -->
      <div v-if="showSearch" class="search-section">
        <el-form :inline="true" :model="searchForm" class="search-form">
          <slot name="search-form"></slot>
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
      </div>

      <!-- 额外内容区域（如统计信息） -->
      <div v-if="$slots['extra-content']" class="extra-content">
        <slot name="extra-content"></slot>
      </div>

      <!-- 表格区域 -->
      <div class="table-section">
        <el-table
          :data="tableData"
          v-loading="loading"
          :border="border"
          :stripe="stripe"
          :height="tableHeight"
          style="width: 100%"
        >
          <slot name="table-columns"></slot>
          <slot name="table-actions-column">
            <el-table-column v-if="showActions" label="操作" :width="actionsWidth" fixed="right" align="center">
              <template #default="{ row }">
                <div class="operation-buttons">
                  <slot name="row-actions" :row="row"></slot>
                </div>
              </template>
            </el-table-column>
          </slot>
        </el-table>
      </div>

      <!-- 分页区域 -->
      <div v-if="showPagination" class="pagination-section">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="pageSizes"
          :layout="paginationLayout"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { Plus, Search, RefreshLeft } from '@element-plus/icons-vue'

defineProps({
  // 标题
  title: {
    type: String,
    default: ''
  },
  // 是否显示新增按钮
  showAddButton: {
    type: Boolean,
    default: true
  },
  // 新增按钮文本
  addButtonText: {
    type: String,
    default: '新增'
  },
  // 是否显示查询区域
  showSearch: {
    type: Boolean,
    default: true
  },
  // 查询表单数据
  searchForm: {
    type: Object,
    default: () => ({})
  },
  // 表格数据
  tableData: {
    type: Array,
    default: () => []
  },
  // 是否加载中
  loading: {
    type: Boolean,
    default: false
  },
  // 表格是否带边框
  border: {
    type: Boolean,
    default: true
  },
  // 表格是否斑马纹
  stripe: {
    type: Boolean,
    default: true
  },
  // 表格高度
  tableHeight: {
    type: [String, Number],
    default: undefined
  },
  // 是否显示操作列
  showActions: {
    type: Boolean,
    default: true
  },
  // 操作列宽度
  actionsWidth: {
    type: [String, Number],
    default: 280
  },
  // 是否显示分页
  showPagination: {
    type: Boolean,
    default: true
  },
  // 分页数据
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
  },
  // 分页布局
  paginationLayout: {
    type: String,
    default: 'total, sizes, prev, pager, next, jumper'
  }
})

const emit = defineEmits(['add', 'search', 'reset', 'size-change', 'current-change'])

const handleAdd = () => {
  emit('add')
}

const handleSearch = () => {
  emit('search')
}

const handleReset = () => {
  emit('reset')
}

const handleSizeChange = (size) => {
  emit('size-change', size)
}

const handleCurrentChange = (current) => {
  emit('current-change', current)
}
</script>

<style scoped lang="scss">
.standard-list-layout {
  padding: 20px;

  .layout-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    .layout-title {
      font-size: 16px;
      font-weight: 600;
      color: #303133;
    }

    .layout-actions {
      display: flex;
      gap: 10px;
    }
  }

  .search-section {
    margin-bottom: 20px;
    padding: 20px;
    background-color: #f5f7fa;
    border-radius: 4px;

    .search-form {
      margin: 0;

      :deep(.el-form-item) {
        margin-bottom: 0;
      }
    }
  }

  .extra-content {
    margin-bottom: 20px;
  }

  .table-section {
    margin-bottom: 20px;

    .operation-buttons {
      display: flex;
      gap: 8px;
      justify-content: center;
      flex-wrap: wrap;
    }
  }

  .pagination-section {
    display: flex;
    justify-content: flex-end;
  }
}
</style>
