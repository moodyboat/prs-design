<template>
  <div class="metric-unified-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>指标定义列表</span>
          <div class="header-actions">
            <el-button type="primary" @click="handleCreateBase">
              <el-icon><Plus /></el-icon>
              新增基础指标
            </el-button>
            <el-button type="success" @click="handleCreateCompound">
              <el-icon><Plus /></el-icon>
              新增复合指标
            </el-button>
          </div>
        </div>
      </template>

      <!-- 搜索表单 -->
      <el-form :model="queryParams" inline class="search-form">
        <el-form-item label="指标编码">
          <el-input
            v-model="queryParams.metricCode"
            placeholder="请输入指标编码"
            clearable
            style="width: 200px"
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="指标名称">
          <el-input
            v-model="queryParams.metricName"
            placeholder="请输入指标名称"
            clearable
            style="width: 200px"
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="指标类型">
          <el-select
            v-model="queryParams.metricType"
            placeholder="全部类型"
            clearable
            style="width: 150px"
          >
            <el-option label="基础指标" value="BASE" />
            <el-option label="复合指标" value="COMPOUND" />
            <el-option label="衍生指标" value="DERIVED" />
          </el-select>
        </el-form-item>
        <el-form-item label="指标层级">
          <el-select
            v-model="queryParams.metricLevel"
            placeholder="全部层级"
            clearable
            style="width: 120px"
          >
            <el-option label="L0 - 基础" :value="0" />
            <el-option label="L1 - 一级" :value="1" />
            <el-option label="L2 - 二级" :value="2" />
            <el-option label="L3 - 三级" :value="3" />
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
        <el-table-column prop="metricCode" label="指标编码" min-width="140" show-overflow-tooltip />
        <el-table-column prop="metricName" label="指标名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="metricLevel" label="指标层级" width="85" align="center">
          <template #default="{ row }">
            <el-tag :type="getLevelTagType(row.metricLevel)">
              L{{ row.metricLevel }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="metricType" label="指标类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getTypeTagType(row.metricType)">
              {{ getTypeLabel(row.metricType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="factTableCode" label="事实表编码" min-width="130" show-overflow-tooltip>
          <template #default="{ row }">
            {{ row.factTableCode || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="aggregationType" label="聚合函数" width="100" align="center">
          <template #default="{ row }">
            {{ row.aggregationType || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="formulaExpression" label="公式" min-width="180" show-overflow-tooltip>
          <template #default="{ row }">
            {{ row.formulaExpression || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="metricUnit" label="单位" width="70" align="center" />
        <el-table-column prop="statusName" label="状态" width="70" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 'ACTIVE' ? 'success' : 'danger'">
              {{ row.statusName || '未知' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="180" show-overflow-tooltip />
        <el-table-column label="操作" width="320" fixed="right" align="center">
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

const router = useRouter()

// 数据定义
const loading = ref(false)
const tableData = ref([])
const total = ref(0)

const queryParams = reactive({
  current: 1,
  size: 10,
  metricCode: '',
  metricName: '',
  metricType: null,
  metricLevel: null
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

const getTypeTagType = (type) => {
  const types = {
    'BASE': 'success',
    'COMPOUND': 'primary',
    'DERIVED': 'warning'
  }
  return types[type] || 'info'
}

const getTypeLabel = (type) => {
  const labels = {
    'BASE': '基础指标',
    'COMPOUND': '复合指标',
    'DERIVED': '衍生指标'
  }
  return labels[type] || type
}

const handleQuery = async () => {
  loading.value = true
  try {
    const res = await listMetricBase(queryParams)
    // API返回结构: { code: 0, data: { records: [], total: 0 } }
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (error) {
    console.error('查询失败:', error)
    ElMessage.error('查询失败')
  } finally {
    loading.value = false
  }
}

const handleReset = () => {
  queryParams.current = 1
  queryParams.metricCode = ''
  queryParams.metricName = ''
  queryParams.metricType = null
  queryParams.metricLevel = null
  handleQuery()
}

const handleCreateBase = () => {
  router.push('/metric/base/form')
}

const handleCreateCompound = () => {
  router.push('/metric/compound/form')
}

const handleEdit = (row) => {
  // 根据指标类型跳转到不同的编辑页面
  if (row.metricType === 'BASE') {
    router.push(`/metric/base/form/${row.id}`)
  } else {
    router.push(`/metric/compound/form/${row.id}`)
  }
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

// 初始化
onMounted(() => {
  handleQuery()
})
</script>

<style scoped lang="scss">
.metric-unified-list {
  padding: 20px;
  color: var(--text-primary);

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    span {
      font-size: var(--el-font-size-large);
      font-weight: 600;
      color: var(--text-primary);
    }

    .header-actions {
      display: flex;
      gap: var(--el-spacing-sm);
    }
  }

  .search-form {
    margin-bottom: var(--el-spacing-md);
    padding: var(--el-spacing-md);
    background: var(--bg-card);
    border-radius: var(--el-border-radius-base);

    :deep(.el-form-item__label) {
      color: var(--text-primary);
      font-weight: 500;
    }
  }

  // 表格优化
  :deep(.el-table) {
    font-size: var(--el-font-size-base);

    th.el-table__cell {
      background: var(--bg-card);
      color: var(--text-primary);
      font-weight: 600;
    }

    td.el-table__cell {
      color: var(--text-secondary);
    }

    .el-table__row:hover {
      background-color: #f1f5f9 !important;
    }
  }

  // 标签优化 - 使用更柔和的颜色
  :deep(.el-tag) {
    font-weight: 500;
    padding: 4px 10px;
    font-size: 13px;
  }

  // 按钮优化
  :deep(.el-button) {
    font-weight: 500;
  }

  // 分页优化
  :deep(.el-pagination) {
    color: var(--text-secondary);
    font-weight: 500;

    .el-pagination__total,
    .el-pagination__jump {
      color: var(--text-secondary);
    }
  }
}
</style>
