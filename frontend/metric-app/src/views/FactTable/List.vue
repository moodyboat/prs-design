<template>
  <div class="fact-table-list">
    <el-card class="search-card">
      <el-form :inline="true" :model="queryForm" class="search-form">
        <el-form-item label="表编码">
          <el-input v-model="queryForm.tableCode" placeholder="请输入表编码" clearable />
        </el-form-item>
        <el-form-item label="表名称">
          <el-input v-model="queryForm.tableName" placeholder="请输入表名称" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <div class="table-header">
        <el-button type="primary" @click="handleAdd">新增事实表</el-button>
      </div>

      <el-table :data="tableData" v-loading="loading" border stripe style="width: 100%">
        <el-table-column prop="tableCode" label="表编码" min-width="180" show-overflow-tooltip />
        <el-table-column prop="tableName" label="表名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="tableComment" label="表说明" min-width="250" show-overflow-tooltip />
        <el-table-column prop="sourceName" label="数据源" width="150" show-overflow-tooltip />
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.isActive === 1 ? 'success' : 'danger'">
              {{ row.isActive === 1 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="340" fixed="right" align="center">
          <template #default="{ row }">
            <div class="operation-buttons">
              <el-button link type="primary" @click="handleViewFields(row)">配置字段</el-button>
              <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
              <el-button link type="warning" @click="handleSyncSchema(row)">同步结构</el-button>
              <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        class="pagination"
      />
    </el-card>

    <!-- 新增/编辑对话框 -->
    <FactTableForm
      v-if="formVisible"
      :visible="formVisible"
      :form-data="formData"
      @close="formVisible = false"
      @refresh="loadTableData"
    />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listFactTables, deleteFactTable, syncSchema } from '@/api/factTable'
import { useRouter } from 'vue-router'
import FactTableForm from './components/FactTableForm.vue'

const router = useRouter()

// 查询表单
const queryForm = reactive({
  tableCode: '',
  tableName: ''
})

// 表格数据
const tableData = ref([])
const loading = ref(false)

// 分页
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 表单
const formVisible = ref(false)
const formData = ref(null)

// 加载数据
const loadTableData = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      tableCode: queryForm.tableCode,
      tableName: queryForm.tableName
    }
    const res = await listFactTables(params)
    tableData.value = res.records || []
    pagination.total = res.total || 0
  } catch (error) {
    console.error('加载数据失败:', error)
    ElMessage.error('加载数据失败：' + (error.message || '未知错误'))
  } finally {
    loading.value = false
  }
}

// 查询
const handleQuery = () => {
  pagination.current = 1
  loadTableData()
}

// 重置
const handleReset = () => {
  queryForm.tableCode = ''
  queryForm.tableName = ''
  handleQuery()
}

// 新增
const handleAdd = () => {
  formData.value = null
  formVisible.value = true
}

// 编辑
const handleEdit = (row) => {
  formData.value = { ...row }
  formVisible.value = true
}

// 配置字段
const handleViewFields = (row) => {
  router.push({
    name: 'FactTableField',
    params: { tableCode: row.tableCode },
    query: { tableName: row.tableName }
  })
}

// 同步结构
const handleSyncSchema = async (row) => {
  try {
    await ElMessageBox.confirm('确定要同步表结构吗？此操作将更新字段信息。', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await syncSchema(row.tableCode)
    ElMessage.success('同步成功')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('同步失败:', error)
      ElMessage.error('同步失败：' + (error.message || '未知错误'))
    }
  }
}

// 删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该事实表吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteFactTable(row.id)
    ElMessage.success('删除成功')
    loadTableData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败：' + (error.message || '未知错误'))
    }
  }
}

// 分页
const handleSizeChange = (size) => {
  pagination.size = size
  loadTableData()
}

const handleCurrentChange = (current) => {
  pagination.current = current
  loadTableData()
}

onMounted(() => {
  loadTableData()
})
</script>

<style lang="scss" scoped>
.fact-table-list {
  padding: 20px;

  .search-card {
    margin-bottom: 20px;
  }

  .table-card {
    .table-header {
      margin-bottom: 16px;
    }

    .pagination {
      margin-top: 16px;
      display: flex;
      justify-content: flex-end;
    }
  }
}
</style>
