<template>
  <div class="metric-base-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>基础指标列表</span>
          <el-button type="primary" @click="handleCreate">
            <el-icon><Plus /></el-icon>
            新增基础指标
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
        <el-form-item label="事实表">
          <el-select
            v-model="queryParams.factTableCode"
            placeholder="请选择事实表"
            clearable
            filterable
          >
            <el-option
              v-for="item in factTableList"
              :key="item.tableCode"
              :label="item.tableName"
              :value="item.tableCode"
            />
          </el-select>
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
        <el-table-column prop="metricCode" label="指标编码" width="150" fixed />
        <el-table-column prop="metricName" label="指标名称" width="200" />
        <el-table-column prop="metricLevel" label="指标层级" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getLevelTagType(row.metricLevel)">
              L{{ row.metricLevel }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="metricType" label="指标类型" width="120" align="center">
          <template #default="{ row }">
            <el-tag :type="row.metricType === 'ATOMIC' ? 'success' : 'warning'">
              {{ row.metricType === 'ATOMIC' ? '原子指标' : '衍生指标' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="factTableCode" label="事实表编码" width="150" />
        <el-table-column prop="aggregationType" label="聚合函数" width="180" />
        <el-table-column prop="metricUnit" label="单位" width="80" align="center" />
        <el-table-column prop="isActive" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.isActive === 1 ? 'success' : 'danger'">
              {{ row.isActive === 1 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
        <el-table-column label="操作" width="280" fixed="right" align="center">
          <template #default="{ row }">
            <div class="operation-buttons">
              <el-button type="primary" link @click="handleEdit(row)">
                <el-icon><Edit /></el-icon>
                编辑
              </el-button>
              <el-button type="info" link @click="handlePreviewSql(row)">
                <el-icon><View /></el-icon>
                SQL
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

    <!-- SQL预览对话框 -->
    <el-dialog
      v-model="sqlDialogVisible"
      title="SQL预览"
      width="70%"
      :close-on-click-modal="false"
    >
      <el-input
        v-model="generatedSql"
        type="textarea"
        :rows="20"
        readonly
        placeholder="SQL将在这里显示..."
      />
      <template #footer>
        <el-button @click="sqlDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="handleCopySql">
          <el-icon><CopyDocument /></el-icon>
          复制SQL
        </el-button>
      </template>
    </el-dialog>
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
  Delete,
  View,
  CopyDocument
} from '@element-plus/icons-vue'
import {
  listMetricBase,
  deleteMetricBase,
  generateMetricSql
} from '@/api/metric-base'
import { listFactTables } from '@/api/factTable'
import { SELECTOR_SIZE } from '@/constants/pagination'

const router = useRouter()

// 数据定义
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const factTableList = ref([])

const queryParams = reactive({
  current: 1,
  size: 10,
  metricCode: '',
  metricName: '',
  factTableCode: ''
})

const sqlDialogVisible = ref(false)
const generatedSql = ref('')

// 方法
const getLevelTagType = (level) => {
  const types = {
    0: 'success',
    1: 'primary',
    2: 'warning',
    3: 'danger'
  }
  return types[level] || 'info'
}

const handleQuery = async () => {
  loading.value = true
  try {
    const res = await listMetricBase(queryParams)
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
  queryParams.factTableCode = ''
  handleQuery()
}

const handleCreate = () => {
  router.push('/metric/base/form')
}

const handleEdit = (row) => {
  router.push(`/metric/base/form/${row.id}`)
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

const handlePreviewSql = async (row) => {
  try {
    const sql = await generateMetricSql(row.metricCode)
    generatedSql.value = sql
    sqlDialogVisible.value = true
  } catch (error) {
    ElMessage.error('生成SQL失败')
  }
}

const handleCopySql = () => {
  navigator.clipboard.writeText(generatedSql.value).then(() => {
    ElMessage.success('SQL已复制到剪贴板')
  }).catch(() => {
    ElMessage.error('复制失败')
  })
}

const loadFactTables = async () => {
  try {
    const res = await listFactTables({ current: 1, size: SELECTOR_SIZE })
    factTableList.value = res.records || []
  } catch (error) {
    console.error('加载事实表失败:', error)
  }
}

// 生命周期
onMounted(() => {
  handleQuery()
  loadFactTables()
})
</script>

<style scoped>
.metric-base-list {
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
