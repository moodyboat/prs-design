<template>
  <StandardListLayout
    title="事实表管理"
    add-button-text="新增事实表"
    :search-form="queryForm"
    :table-data="tableData"
    :loading="loading"
    :pagination="pagination"
    :actions-width="280"
    @add="handleAdd"
    @search="handleQuery"
    @reset="handleReset"
    @size-change="handleSizeChange"
    @current-change="handleCurrentChange"
  >
    <template #search-form>
      <el-form-item label="表编码">
        <el-input v-model="queryForm.tableCode" placeholder="请输入表编码" clearable style="width: 200px" />
      </el-form-item>
      <el-form-item label="表名称">
        <el-input v-model="queryForm.tableName" placeholder="请输入表名称" clearable style="width: 200px" />
      </el-form-item>
    </template>

    <template #table-columns>
      <el-table-column prop="tableCode" label="表编码" min-width="180" show-overflow-tooltip />
      <el-table-column prop="tableName" label="表名称" min-width="200" show-overflow-tooltip />
      <el-table-column prop="tableComment" label="表说明" min-width="250" show-overflow-tooltip />
      <el-table-column prop="sourceName" label="数据源" width="150" show-overflow-tooltip />
      <el-table-column label="状态" width="90" align="center">
        <template #default="{ row }">
          <el-tag :type="row.status === 'ACTIVE' ? 'success' : 'danger'">
            {{ row.statusName || (row.status === 'ACTIVE' ? '启用' : '停用') }}
          </el-tag>
        </template>
      </el-table-column>
    </template>

    <template #row-actions="{ row }">
      <el-button link type="primary" @click="handlePreview(row)">预览</el-button>
      <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
      <el-button link type="primary" @click="handleViewFields(row)">字段</el-button>
      <el-popconfirm
        title="确定要删除该事实表吗？"
        confirm-button-text="确定"
        cancel-button-text="取消"
        @confirm="handleDelete(row)"
      >
        <template #reference>
          <el-button link type="danger">删除</el-button>
        </template>
      </el-popconfirm>
    </template>
  </StandardListLayout>

  <!-- 新增/编辑对话框 -->
  <FactTableForm
    v-if="formVisible"
    :visible="formVisible"
    :form-data="formData"
    @close="formVisible = false"
    @refresh="loadTableData"
  />

  <!-- 预览对话框 -->
  <el-dialog
    v-model="previewDialogVisible"
    title="事实表预览"
    width="90%"
    @close="handlePreviewDialogClose"
  >
    <div v-loading="previewLoading">
      <!-- 表基本信息 -->
      <el-descriptions :column="2" border class="preview-section">
        <el-descriptions-item label="表编码">{{ previewData.tableCode }}</el-descriptions-item>
        <el-descriptions-item label="表名称">{{ previewData.tableName }}</el-descriptions-item>
        <el-descriptions-item label="表说明">{{ previewData.tableComment || '-' }}</el-descriptions-item>
        <el-descriptions-item label="数据源">{{ previewData.sourceName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="记录数">
          <el-tag type="success">{{ previewRecordCount }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="previewData.status === 'ACTIVE' ? 'success' : 'info'">
            {{ previewData.statusName || '未激活' }}
          </el-tag>
        </el-descriptions-item>
      </el-descriptions>

      <!-- 字段列表 -->
      <div class="preview-section">
        <h4>配置字段列表 ({{ previewFields.length }}个)</h4>
        <el-table :data="previewFields" border size="small" max-height="300">
          <el-table-column prop="fieldCode" label="字段编码" width="150" />
          <el-table-column prop="columnName" label="列名" width="150" />
          <el-table-column prop="fieldType" label="字段类型" width="120" />
          <el-table-column prop="fieldComment" label="字段说明" show-overflow-tooltip />
          <el-table-column label="主键" width="80" align="center">
            <template #default="{ row }">
              <el-tag v-if="row.isPrimaryKey === 1" type="success" size="small">是</el-tag>
              <el-tag v-else type="info" size="small">否</el-tag>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <!-- 示例数据 -->
      <div class="preview-section">
        <h4>示例数据 (前10条)</h4>
        <el-table :data="previewSampleData" border size="small" max-height="400">
          <el-table-column
            v-for="(key, index) in previewSampleColumns"
            :key="index"
            :prop="key"
            :label="key"
            min-width="120"
            show-overflow-tooltip
          />
        </el-table>
        <el-empty v-if="previewSampleData.length === 0" description="暂无数据" />
      </div>

      <!-- 错误信息 -->
      <el-alert
        v-if="previewError"
        type="error"
        :title="previewError"
        :closable="false"
        class="preview-section"
      />
    </div>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listFactTables, deleteFactTable, previewFactTable } from '@/api/factTable'
import { useRouter } from 'vue-router'
import StandardListLayout from '@/components/common/StandardListLayout.vue'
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

// 预览相关
const previewDialogVisible = ref(false)
const previewLoading = ref(false)
const previewData = ref({})
const previewFields = ref([])
const previewSampleData = ref([])
const previewError = ref('')

// 计算属性
const previewRecordCount = computed(() => {
  return previewData.value.recordCount || 0
})

const previewSampleColumns = computed(() => {
  if (previewSampleData.value.length === 0) return []
  return Object.keys(previewSampleData.value[0])
})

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

// 预览
const handlePreview = async (row) => {
  previewDialogVisible.value = true
  previewLoading.value = true
  previewError.value = ''

  try {
    // 调用预览API
    const res = await previewFactTable(row.id)

    // 后端直接返回数据对象，不需要检查 code 或 success
    previewData.value = res.tableDef || row
    previewFields.value = res.fields || []
    previewSampleData.value = res.sampleData || []
    previewError.value = res.error || ''
  } catch (error) {
    console.error('预览失败:', error)
    previewError.value = '预览失败：' + (error.message || '未知错误')
    // 预览失败时，至少显示基本信息
    previewData.value = row
    previewFields.value = []
    previewSampleData.value = []
  } finally {
    previewLoading.value = false
  }
}

// 关闭预览对话框
const handlePreviewDialogClose = () => {
  previewData.value = {}
  previewFields.value = []
  previewSampleData.value = []
  previewError.value = ''
}

// 删除
const handleDelete = async (row) => {
  try {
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

<style scoped lang="scss">
.preview-section {
  margin-bottom: 20px;
}

.preview-section h4 {
  margin: 15px 0 10px;
  color: #303133;
  font-size: 14px;
  font-weight: 600;
}
</style>
