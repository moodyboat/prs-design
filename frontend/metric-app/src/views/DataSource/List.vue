<template>
  <StandardListLayout
    title="数据源管理"
    add-button-text="新增数据源"
    :search-form="searchForm"
    :table-data="tableData"
    :loading="loading"
    :pagination="pagination"
    @add="handleAdd"
    @search="handleQuery"
    @reset="handleReset"
    @size-change="handleSizeChange"
    @current-change="handleCurrentChange"
  >
    <template #search-form>
      <el-form-item label="数据源名称">
        <el-input v-model="searchForm.sourceName" placeholder="请输入数据源名称" clearable style="width: 200px" />
      </el-form-item>
    </template>

    <template #table-columns>
      <el-table-column prop="sourceName" label="数据源名称" min-width="180" show-overflow-tooltip />
      <el-table-column prop="sourceType" label="数据源类型" min-width="100" />
      <el-table-column prop="host" label="主机地址" min-width="150" show-overflow-tooltip />
      <el-table-column prop="port" label="端口" width="90" />
      <el-table-column prop="databaseName" label="数据库名" min-width="130" show-overflow-tooltip />
      <el-table-column prop="username" label="用户名" min-width="110" />
      <el-table-column label="状态" width="90" align="center">
        <template #default="scope">
          <el-tag :type="scope.row.status === 'ACTIVE' ? 'success' : 'info'">
            {{ scope.row.statusName || '未激活' }}
          </el-tag>
        </template>
      </el-table-column>
    </template>

    <template #row-actions="{ row }">
      <el-button link type="primary" @click="handleTest(row)">测试连接</el-button>
      <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
      <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
    </template>
  </StandardListLayout>

  <!-- 新增/编辑对话框 -->
  <DataSourceForm
    v-model="formVisible"
    :data="currentRow"
    @save="handleSave"
  />
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import StandardListLayout from '@/components/common/StandardListLayout.vue'
import DataSourceForm from './Form.vue'
import * as api from '@/api/datasource'

const loading = ref(false)
const tableData = ref([])
const formVisible = ref(false)
const currentRow = ref(null)
const searchForm = reactive({
  sourceName: ''
})
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const fetchData = async () => {
  loading.value = true
  try {
    const response = await api.listDataSources({
      current: pagination.current,
      size: pagination.size,
      sourceName: searchForm.sourceName
    })
    tableData.value = response.records || []
    pagination.total = response.total || 0
  } catch (error) {
    ElMessage.error('查询失败')
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  pagination.current = 1
  fetchData()
}

const handleReset = () => {
  searchForm.sourceName = ''
  pagination.current = 1
  fetchData()
}

const handleAdd = () => {
  currentRow.value = null
  formVisible.value = true
}

const handleEdit = (row) => {
  currentRow.value = { ...row }
  formVisible.value = true
}

const handleSave = async (data) => {
  try {
    if (data.id) {
      await api.updateDataSource(data)
      ElMessage.success('更新成功')
    } else {
      await api.createDataSource(data)
      ElMessage.success('新增成功')
    }
    formVisible.value = false
    fetchData()
  } catch (error) {
    // 错误已在拦截器中处理
  }
}

const handleTest = async (row) => {
  try {
    await api.testConnection(row.id)
    ElMessage.success('连接测试成功')
  } catch (error) {
    // 错误已在拦截器中处理
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确认删除该数据源吗？', '提示', {
      type: 'warning'
    })
    await api.deleteDataSource(row.id)
    ElMessage.success('删除成功')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      // 错误已在拦截器中处理
    }
  }
}

const handleSizeChange = (size) => {
  pagination.size = size
  fetchData()
}

const handleCurrentChange = (current) => {
  pagination.current = current
  fetchData()
}

onMounted(() => {
  fetchData()
})
</script>
