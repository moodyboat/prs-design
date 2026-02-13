<template>
  <div class="datasource-page">
    <!-- 左侧分类树 -->
    <div class="left-sidebar">
      <div class="sidebar-header">
        <span class="sidebar-title">数据源管理</span>
        <div class="sidebar-actions">
          <el-icon class="action-icon" @click="handleRefresh" title="刷新">
            <Refresh />
          </el-icon>
          <el-icon class="action-icon" @click="handleAddCategory" title="添加分类">
            <Plus />
          </el-icon>
        </div>
      </div>

      <div class="search-box">
        <el-input
          v-model="categorySearchText"
          placeholder="请输入关键字"
          size="small"
          clearable
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
      </div>

      <div class="category-tree">
        <el-tree
          ref="categoryTreeRef"
          :data="filteredCategories"
          :props="treeProps"
          :highlight-current="true"
          :expand-on-click-node="false"
          node-key="id"
          @node-click="handleCategoryClick"
          default-expand-all
        >
          <template #default="{ node, data }">
            <div class="tree-node">
              <el-icon class="folder-icon">
                <Folder />
              </el-icon>
              <span class="node-label">{{ node.label }}</span>
              <el-dropdown trigger="click" @command="(cmd) => handleCategoryCommand(cmd, data)">
                <el-icon class="more-icon">
                  <MoreFilled />
                </el-icon>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="edit">编辑分类</el-dropdown-item>
                    <el-dropdown-item command="delete">删除分类</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </template>
        </el-tree>
      </div>
    </div>

    <!-- 右侧主内容区 -->
    <div class="main-content">
      <!-- 顶部操作栏 -->
      <div class="content-header">
        <div class="header-left">
          <span class="content-title">数据源列表</span>
        </div>
        <div class="header-right">
          <el-input
            v-model="datasourceSearchText"
            placeholder="输入数据源名称,按Enter键搜索"
            size="small"
            clearable
            class="search-input"
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-button size="small" class="batch-btn" @click="handleBatchDelete">
            批量删除
          </el-button>
          <el-button size="small" class="batch-btn" @click="handleBatchDisable">
            批量停用
          </el-button>
          <el-button type="primary" size="small" @click="handleAdd">
            新增数据源
          </el-button>
          <el-dropdown trigger="click">
            <el-icon class="setting-icon">
              <Setting />
            </el-icon>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item>显示/隐藏列</el-dropdown-item>
                <el-dropdown-item>导出数据</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>

      <!-- 数据表格 -->
      <div class="table-wrapper">
        <el-table
          ref="tableRef"
          :data="paginatedDataSources"
          stripe
          @selection-change="handleSelectionChange"
        >
          <el-table-column type="selection" width="55" />
          <el-table-column type="index" label="序号" width="80" />
          <el-table-column prop="name" label="数据源名称" width="180" />
          <el-table-column prop="description" label="数据源描述" width="180" />
          <el-table-column prop="database" label="数据库/schema" width="200" />
          <el-table-column prop="type" label="数据源类型" width="140">
            <template #default="{ row }">
              <el-tag size="small">{{ row.type }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="connection" label="数据源连接" min-width="250" show-overflow-tooltip />
          <el-table-column prop="categoryName" label="所属分类" width="140" />
          <el-table-column prop="systemName" label="关联系统" width="140">
            <template #default="{ row }">
              <el-link type="primary">{{ row.systemName || '--' }}</el-link>
            </template>
          </el-table-column>
          <el-table-column label="有效状态" width="100">
            <template #default="{ row }">
              <el-switch
                v-model="row.active"
                :active-value="true"
                :inactive-value="false"
                @change="handleStatusChange(row)"
              />
            </template>
          </el-table-column>
          <el-table-column label="操作" width="240" fixed="right">
            <template #default="{ row }">
              <el-link type="primary" @click="handleEdit(row)" class="action-link">编辑</el-link>
              <el-divider direction="vertical" />
              <el-link type="danger" @click="handleDelete(row)" class="action-link">删除</el-link>
              <el-divider direction="vertical" />
              <el-link type="primary" @click="handleCopy(row)" class="action-link">复制</el-link>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <!-- 分页控件 -->
      <div class="pagination-wrapper">
        <span class="total-info">共 {{ filteredDataSources.length }} 条</span>
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="filteredDataSources.length"
          layout="sizes, prev, pager, next, jumper"
          small
        />
      </div>
    </div>

    <!-- 添加/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="700px"
      :close-on-click-modal="false"
    >
      <el-form :model="form" :rules="formRules" ref="formRef" label-width="140px">
        <el-form-item label="数据源名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入数据源名称" />
        </el-form-item>
        <el-form-item label="数据源描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="2" placeholder="请输入数据源描述" />
        </el-form-item>
        <el-form-item label="数据源分类" prop="categoryId">
          <el-cascader
            v-model="form.categoryPath"
            :options="categoryOptions"
            :props="cascaderProps"
            placeholder="请选择分类"
            clearable
            @change="handleCategoryChange"
          />
        </el-form-item>
        <el-form-item label="数据库类型" prop="type">
          <el-select v-model="form.type" placeholder="请选择数据库类型">
            <el-option label="MySQL" value="MySQL" />
            <el-option label="Oracle" value="Oracle" />
            <el-option label="PostgreSQL" value="PostgreSQL" />
            <el-option label="Hive" value="Hive" />
            <el-option label="SQL Server" value="SQL Server" />
          </el-select>
        </el-form-item>
        <el-form-item label="数据库/schema" prop="database">
          <el-input v-model="form.database" placeholder="请输入数据库名称" />
        </el-form-item>
        <el-form-item label="主机地址" prop="host">
          <el-input v-model="form.host" placeholder="请输入主机地址" />
        </el-form-item>
        <el-form-item label="端口" prop="port">
          <el-input v-model="form.port" placeholder="请输入端口号" />
        </el-form-item>
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" />
        </el-form-item>
        <el-form-item label="关联系统" prop="systemName">
          <el-input v-model="form.systemName" placeholder="请输入关联系统名称" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  mockDataSources,
  mockDataSourceCategories
} from '@/utils/mockData'

// 数据源列表
const dataSources = ref(mockDataSources)
const dataSourceCategories = ref(mockDataSourceCategories)
const categorySearchText = ref('')
const datasourceSearchText = ref('')
const selectedCategoryId = ref(null)
const currentPage = ref(1)
const pageSize = ref(10)
const selectedRows = ref([])

// 树形组件配置
const treeProps = {
  children: 'children',
  label: 'name'
}

// 级联选择器配置
const cascaderProps = {
  value: 'id',
  label: 'name',
  children: 'children',
  checkStrictly: true,
  emitPath: false
}

// 对话框相关
const dialogVisible = ref(false)
const dialogTitle = ref('新增数据源')
const formRef = ref(null)
const form = ref({
  name: '',
  description: '',
  type: '',
  host: '',
  port: '',
  database: '',
  username: '',
  password: '',
  categoryId: '',
  categoryPath: [],
  systemName: ''
})

// 表单验证规则
const formRules = {
  name: [{ required: true, message: '请输入数据源名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择数据源分类', trigger: 'change' }],
  type: [{ required: true, message: '请选择数据库类型', trigger: 'change' }],
  host: [{ required: true, message: '请输入主机地址', trigger: 'blur' }],
  port: [{ required: true, message: '请输入端口号', trigger: 'blur' }],
  database: [{ required: true, message: '请输入数据库名称', trigger: 'blur' }],
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

// 计算属性：过滤后的分类列表
const filteredCategories = computed(() => {
  if (!categorySearchText.value) {
    return dataSourceCategories.value
  }
  const filter = (list) => {
    return list.reduce((acc, item) => {
      if (item.name.toLowerCase().includes(categorySearchText.value.toLowerCase())) {
        acc.push(item)
      } else if (item.children && item.children.length > 0) {
        const filteredChildren = filter(item.children)
        if (filteredChildren.length > 0) {
          acc.push({ ...item, children: filteredChildren })
        }
      }
      return acc
    }, [])
  }
  return filter(dataSourceCategories.value)
})

// 计算属性：级联选择器选项
const categoryOptions = computed(() => {
  return dataSourceCategories.value.map(category => ({
    ...category,
    children: category.children?.map(sub => ({
      ...sub,
      children: undefined
    }))
  }))
})

// 计算属性：过滤后的数据源列表
const filteredDataSources = computed(() => {
  let result = dataSources.value

  // 按分类过滤
  if (selectedCategoryId.value) {
    result = result.filter(ds => ds.categoryId === selectedCategoryId.value)
  }

  // 按搜索关键词过滤
  if (datasourceSearchText.value) {
    const keyword = datasourceSearchText.value.toLowerCase()
    result = result.filter(ds =>
      ds.name?.toLowerCase().includes(keyword) ||
      ds.description?.toLowerCase().includes(keyword) ||
      ds.database?.toLowerCase().includes(keyword)
    )
  }

  return result
})

// 计算属性：分页后的数据源列表
const paginatedDataSources = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredDataSources.value.slice(start, end)
})

// 初始化数据
const initData = () => {
  // 为数据源添加更多字段
  dataSources.value.forEach(ds => {
    ds.description = ds.description || '--'
    ds.active = ds.status === 'active'
    ds.connection = `jdbc:${ds.type.toLowerCase()}://${ds.host || 'localhost'}:${ds.port || '3306'}/${ds.database || 'db'}`
    ds.systemName = ds.systemName || '测试系统'
  })
}
initData()

// 获取分类名称
const getCategoryName = (categoryId) => {
  const findCategory = (list, id) => {
    for (const item of list) {
      if (item.id === id) return item.name
      if (item.children) {
        const found = findCategory(item.children, id)
        if (found) return found
      }
    }
    return null
  }
  return findCategory(dataSourceCategories.value, categoryId)
}

// 初始化分类名称
dataSources.value.forEach(ds => {
  ds.categoryName = getCategoryName(ds.categoryId)
})

// 点击分类节点
const handleCategoryClick = (data) => {
  selectedCategoryId.value = data.id
  currentPage.value = 1
}

// 分类选择变化
const handleCategoryChange = (value) => {
  form.value.categoryId = value
}

// 分类操作
const handleCategoryCommand = (command, data) => {
  if (command === 'edit') {
    ElMessage.prompt('请输入新的分类名称', '编辑分类', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputValue: data.name
    }).then(({ value }) => {
      if (value) {
        data.name = value
        ElMessage.success('更新成功')
      }
    }).catch(() => {})
  } else if (command === 'delete') {
    const count = dataSources.value.filter(ds => ds.categoryId === data.id).length
    if (count > 0) {
      ElMessage.warning(`该分类下有 ${count} 个数据源，无法删除`)
      return
    }
    ElMessageBox.confirm(`确定要删除分类"${data.name}"吗?`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      ElMessage.success('删除成功')
    }).catch(() => {})
  }
}

// 刷新
const handleRefresh = () => {
  ElMessage.success('刷新成功')
}

// 添加分类
const handleAddCategory = () => {
  ElMessage.prompt('请输入分类名称', '添加分类', {
    confirmButtonText: '确定',
    cancelButtonText: '取消'
  }).then(({ value }) => {
    if (value) {
      dataSourceCategories.value.push({
        id: `custom-${Date.now()}`,
        name: value,
        children: []
      })
      ElMessage.success('添加成功')
    }
  }).catch(() => {})
}

// 搜索
const handleSearch = () => {
  currentPage.value = 1
}

// 表格选择变化
const handleSelectionChange = (selection) => {
  selectedRows.value = selection
}

// 批量删除
const handleBatchDelete = () => {
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请先选择要删除的数据源')
    return
  }
  ElMessageBox.confirm(`确定要删除选中的 ${selectedRows.value.length} 个数据源吗?`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('删除成功')
    selectedRows.value = []
  }).catch(() => {})
}

// 批量停用
const handleBatchDisable = () => {
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请先选择要停用的数据源')
    return
  }
  ElMessageBox.confirm(`确定要停用选中的 ${selectedRows.value.length} 个数据源吗?`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    selectedRows.value.forEach(row => {
      row.active = false
      row.status = 'inactive'
    })
    ElMessage.success('停用成功')
    selectedRows.value = []
  }).catch(() => {})
}

// 状态切换
const handleStatusChange = (row) => {
  row.status = row.active ? 'active' : 'inactive'
  ElMessage.success(row.active ? '已启用' : '已停用')
}

const handleAdd = () => {
  dialogTitle.value = '新增数据源'
  form.value = {
    name: '',
    description: '',
    type: '',
    host: '',
    port: '',
    database: '',
    username: '',
    password: '',
    categoryId: '',
    categoryPath: [],
    systemName: ''
  }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑数据源'
  form.value = {
    ...row,
    categoryPath: row.categoryId
  }
  dialogVisible.value = true
}

const handleCopy = (row) => {
  dialogTitle.value = '复制数据源'
  form.value = {
    ...row,
    name: `${row.name}_副本`,
    categoryPath: row.categoryId
  }
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除数据源"${row.name}"吗?`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = dataSources.value.findIndex((item) => item.id === row.id)
    dataSources.value.splice(index, 1)
    ElMessage.success('删除成功')
  })
}

const handleSubmit = () => {
  formRef.value?.validate((valid) => {
    if (valid) {
      const submitData = {
        id: dialogTitle.value === '新增数据源' ? Date.now() : form.value.id,
        ...form.value,
        status: form.value.active !== undefined ? (form.value.active ? 'active' : 'inactive') : 'active',
        active: form.value.active !== undefined ? form.value.active : true,
        tables: form.value.tables || 0,
        lastUpdate: new Date().toISOString().split('T')[0],
        categoryName: getCategoryName(form.value.categoryId),
        connection: `jdbc:${form.value.type?.toLowerCase() || 'mysql'}://${form.value.host || 'localhost'}:${form.value.port || '3306'}/${form.value.database || 'db'}`
      }

      if (dialogTitle.value === '新增数据源') {
        dataSources.value.push(submitData)
        ElMessage.success('添加成功')
      } else {
        const index = dataSources.value.findIndex((item) => item.id === form.value.id)
        dataSources.value[index] = submitData
        ElMessage.success('更新成功')
      }
      dialogVisible.value = false
    }
  })
}
</script>

<style scoped lang="scss">
.datasource-page {
  display: flex;
  width: 100%;
  height: calc(100vh - 60px);
  background-color: #f5f7fa;
}

// 左侧分类树
.left-sidebar {
  width: 220px;
  flex-shrink: 0;
  background-color: #ffffff;
  border-right: 1px solid #e8e8e8;
  display: flex;
  flex-direction: column;

  .sidebar-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 16px 16px 12px;
    border-bottom: 1px solid #e8e8e8;

    .sidebar-title {
      font-size: 14px;
      font-weight: 600;
      color: #333333;
    }

    .sidebar-actions {
      display: flex;
      gap: 8px;

      .action-icon {
        font-size: 16px;
        color: #666666;
        cursor: pointer;
        transition: color 0.2s;

        &:hover {
          color: #1890ff;
        }
      }
    }
  }

  .search-box {
    padding: 12px 16px;
  }

  .category-tree {
    flex: 1;
    overflow-y: auto;
    padding: 0 8px;

    :deep(.el-tree-node__content) {
      height: 36px;
      border-radius: 4px;
      transition: background-color 0.2s;

      &:hover {
        background-color: #f5f5f5;
      }
    }

    :deep(.el-tree-node.is-current > .el-tree-node__content) {
      background-color: #e6f7ff;

      .node-label {
        color: #1890ff;
      }
    }

    .tree-node {
      display: flex;
      align-items: center;
      gap: 6px;
      flex: 1;
      padding-right: 8px;

      .folder-icon {
        font-size: 14px;
        color: #666666;
      }

      .node-label {
        flex: 1;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
        font-size: 14px;
        color: #333333;
      }

      .more-icon {
        font-size: 14px;
        color: #666666;
        cursor: pointer;
        opacity: 0;
        transition: opacity 0.2s;

        &:hover {
          color: #1890ff;
        }
      }
    }

    :deep(.el-tree-node__content:hover) .more-icon {
      opacity: 1;
    }
  }
}

// 右侧主内容区
.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  padding: 16px;
  overflow: hidden;

  .content-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 16px;
    background-color: #ffffff;
    padding: 12px 16px;
    border-radius: 4px;

    .header-left {
      .content-title {
        font-size: 16px;
        font-weight: 600;
        color: #333333;
      }
    }

    .header-right {
      display: flex;
      align-items: center;
      gap: 12px;

      .search-input {
        width: 300px;
      }

      .batch-btn {
        background-color: #f5f5f5;
        border-color: #d9d9d9;
        color: #666666;

        &:hover {
          background-color: #e8e8e8;
        }
      }

      .setting-icon {
        font-size: 18px;
        color: #666666;
        cursor: pointer;

        &:hover {
          color: #1890ff;
        }
      }
    }
  }

  .table-wrapper {
    flex: 1;
    background-color: #ffffff;
    border-radius: 4px;
    overflow: hidden;
    display: flex;
    flex-direction: column;

    :deep(.el-table) {
      flex: 1;

      th {
        background-color: #f0f2f5;
        color: #333333;
        font-weight: 600;
      }

      td {
        color: #666666;
      }

      .el-table__row:hover {
        background-color: #f5f5f5;
      }

      .el-tag {
        background-color: #f0f2f5;
        border: none;
        color: #666666;
      }

      .action-link {
        margin: 0 4px;
      }

      .el-divider--vertical {
        margin: 0 8px;
      }
    }
  }

  .pagination-wrapper {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 12px 16px;
    background-color: #ffffff;
    border-top: 1px solid #e8e8e8;

    .total-info {
      font-size: 12px;
      color: #666666;
    }
  }
}

// 对话框样式调整
:deep(.el-dialog) {
  .el-dialog__header {
    padding: 16px 20px;
    border-bottom: 1px solid #e8e8e8;
  }

  .el-dialog__body {
    padding: 20px;
    max-height: 60vh;
    overflow-y: auto;
  }

  .el-dialog__footer {
    padding: 16px 20px;
    border-top: 1px solid #e8e8e8;
  }
}
</style>
