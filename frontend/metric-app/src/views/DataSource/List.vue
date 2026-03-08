<template>
  <div class="datasource-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>数据源管理</span>
          <el-button type="primary" @click="handleAdd">新增数据源</el-button>
        </div>
      </template>

      <!-- 查询表单 -->
      <el-form :inline="true" class="search-form">
        <el-form-item label="数据源名称">
          <el-input v-model="searchForm.sourceName" placeholder="请输入数据源名称" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 数据表格 -->
      <el-table :data="tableData" v-loading="loading" border style="width: 100%">
        <el-table-column prop="sourceName" label="数据源名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="sourceType" label="数据源类型" min-width="100" />
        <el-table-column prop="host" label="主机地址" min-width="150" show-overflow-tooltip />
        <el-table-column prop="port" label="端口" width="90" />
        <el-table-column prop="databaseName" label="数据库名" min-width="130" show-overflow-tooltip />
        <el-table-column prop="username" label="用户名" min-width="110" />
        <el-table-column label="状态" width="90" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.isActive === 1 ? 'success' : 'info'">
              {{ scope.row.isActive === 1 ? '激活' : '未激活' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="300" fixed="right" align="center">
          <template #default="scope">
            <div class="operation-buttons">
              <el-button link type="primary" @click="handleTest(scope.row)">测试连接</el-button>
              <el-button link type="primary" @click="handleEdit(scope.row)">编辑</el-button>
              <el-button link type="danger" @click="handleDelete(scope.row)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="fetchData"
        @current-change="fetchData"
      />
    </el-card>

    <!-- 新增/编辑对话框 -->
    <DataSourceForm
      v-model="formVisible"
      :data="currentRow"
      @save="handleSave"
    />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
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

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.datasource-list {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 20px;
}

.el-pagination {
  margin-top: 20px;
  justify-content: flex-end;
}
</style>
