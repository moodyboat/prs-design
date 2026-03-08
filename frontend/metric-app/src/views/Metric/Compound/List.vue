<template>
  <div class="metric-compound-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>复合指标列表</span>
          <el-button type="primary" @click="handleCreate">
            <el-icon><Plus /></el-icon>
            新增复合指标
          </el-button>
        </div>
      </template>

      <!-- 搜索表单 -->
      <el-form :model="queryParams" inline class="search-form">
        <el-form-item label="指标编码">
          <el-input
            v-model="queryParams.metricCode"
            placeholder="请输入指标编码"
            clearable
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="指标名称">
          <el-input
            v-model="queryParams.metricName"
            placeholder="请输入指标名称"
            clearable
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>

      <!-- 数据表格 -->
      <el-table
        v-loading="loading"
        :data="tableData"
        border
        stripe
        style="width: 100%; margin-top: 20px"
      >
        <el-table-column prop="metricCode" label="指标编码" width="180" fixed />
        <el-table-column prop="metricName" label="指标名称" width="220" />
        <el-table-column prop="metricType" label="指标类型" width="120" align="center">
          <template #default="{ row }">
            <el-tag :type="row.metricType === 'COMPOUND' ? 'warning' : 'success'">
              {{ row.metricType === 'COMPOUND' ? '复合指标' : '基础指标' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="formula" label="公式表达式" min-width="300" show-overflow-tooltip />
        <el-table-column prop="isActive" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.isActive === 1 ? 'success' : 'danger'">
              {{ row.isActive === 1 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="metricComment" label="备注" min-width="200" show-overflow-tooltip />
        <el-table-column label="操作" width="200" fixed="right" align="center">
          <template #default="{ row }">
            <div class="operation-buttons">
              <el-button type="primary" link @click="handleEdit(row)">
                <el-icon><Edit /></el-icon>
                编辑
              </el-button>
              <el-button type="danger" link @click="handleDelete(row)">
                <el-icon><Delete /></el-icon>
                删除
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="queryParams.current"
        v-model:page-size="queryParams.size"
        :total="total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        style="margin-top: 20px; justify-content: flex-end"
        @size-change="handleQuery"
        @current-change="handleQuery"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Plus,
  Search,
  Refresh,
  Edit,
  Delete
} from '@element-plus/icons-vue'
import {
  listMetricBase,
  deleteMetricBase
} from '@/api/metric-base'

const router = useRouter()

// 数据定义
const loading = ref(false)
const tableData = ref([])
const total = ref(0)

const queryParams = reactive({
  current: 1,
  size: 10,
  metricCode: '',
  metricName: ''
})

// 方法
const handleQuery = async () => {
  loading.value = true
  try {
    const res = await listMetricBase({
      ...queryParams,
      metricType: 'COMPOUND'
    })
    tableData.value = res.records || []
    total.value = res.total || 0
  } catch (error) {
    console.error('查询失败:', error)
  } finally {
    loading.value = false
  }
}

const handleReset = () => {
  queryParams.current = 1
  queryParams.metricCode = ''
  queryParams.metricName = ''
  handleQuery()
}

const handleCreate = () => {
  router.push('/metric/compound/form')
}

const handleEdit = (row) => {
  router.push(`/metric/compound/form/${row.id}`)
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确认删除指标【${row.metricName}】吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await deleteMetricBase(row.id)
    ElMessage.success('删除成功')
    handleQuery()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

// 生命周期
onMounted(() => {
  handleQuery()
})
</script>

<style scoped>
.metric-compound-list {
  height: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 10px;
}

:deep(.el-form-item) {
  margin-bottom: 10px;
}

:deep(.el-table) {
  font-size: 13px;
}

:deep(.el-pagination) {
  display: flex;
}
</style>
