<template>
  <div class="dim-table-list">
    <el-card>
      <template #header>
        <el-tabs v-model="activeTab" class="dimension-tabs">
          <el-tab-pane label="维度表管理" name="table">
            <!-- 维度表管理内容 -->
          </el-tab-pane>
          <el-tab-pane label="维度关系维护" name="relation">
            <!-- 维度关系维护内容 -->
          </el-tab-pane>
          <el-tab-pane label="维度列表查询" name="query">
            <!-- 维度列表查询内容 -->
          </el-tab-pane>
        </el-tabs>
      </template>

      <!-- 维度表管理内容 -->
      <div v-show="activeTab === 'table'">
        <div class="tab-header">
          <el-button type="primary" @click="handleAdd">新增维度表</el-button>
        </div>

        <!-- 筛选查询区域 -->
        <div class="filter-section">
          <el-form :inline="true" :model="filterForm" class="filter-form">
            <el-form-item label="表编码">
              <el-input
                v-model="filterForm.tableCode"
                placeholder="请输入表编码"
                clearable
                @keyup.enter="handleSearch"
                style="width: 200px"
              />
            </el-form-item>
            <el-form-item label="表名称">
              <el-input
                v-model="filterForm.tableName"
                placeholder="请输入表名称"
                clearable
                @keyup.enter="handleSearch"
                style="width: 200px"
              />
            </el-form-item>
            <el-form-item label="表中文名">
              <el-input
                v-model="filterForm.tableComment"
                placeholder="请输入表中文名"
                clearable
                @keyup.enter="handleSearch"
                style="width: 200px"
              />
            </el-form-item>
            <el-form-item label="表类型">
              <el-select
                v-model="filterForm.tableType"
                placeholder="请选择表类型"
                clearable
                style="width: 150px"
              >
                <el-option label="全部" value="" />
                <el-option label="默认" value="default" />
                <el-option label="自定义" value="custom" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSearch">查询</el-button>
              <el-button @click="handleReset">重置</el-button>
            </el-form-item>
          </el-form>
        </div>

        <el-table :data="tableData" v-loading="loading" border style="width: 100%">
          <el-table-column prop="tableCode" label="表编码" min-width="130" show-overflow-tooltip />
          <el-table-column prop="tableName" label="表名称" min-width="160" show-overflow-tooltip />
          <el-table-column prop="tableComment" label="表中文名" min-width="200" show-overflow-tooltip />
          <el-table-column prop="tableType" label="表类型" min-width="90" align="center">
            <template #default="{ row }">
              <el-tag v-if="row.tableType === 'default'" type="info">默认</el-tag>
              <el-tag v-else type="success">自定义</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="sourceName" label="数据源" min-width="150" show-overflow-tooltip />
          <el-table-column label="操作" width="280" align="center">
            <template #default="{ row }">
              <div class="operation-buttons">
                <el-button link type="primary" @click="handlePreview(row)">预览</el-button>
                <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
                <el-button link type="primary" @click="handleManageFields(row)">字段</el-button>
                <el-popconfirm
                  title="确定删除该维度表吗？"
                  confirm-button-text="确定"
                  cancel-button-text="取消"
                  @confirm="handleDelete(row)"
                >
                  <template #reference>
                    <el-button link type="danger">删除</el-button>
                  </template>
                </el-popconfirm>
              </div>
            </template>
          </el-table-column>
        </el-table>

        <div class="pagination">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :total="total"
            :page-sizes="[10, 20, 50, 100]"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
          />
        </div>
      </div>

      <!-- 维度关系维护内容 -->
      <div v-show="activeTab === 'relation'">
        <DimensionRelation />
      </div>

      <!-- 维度列表查询内容 -->
      <div v-show="activeTab === 'query'">
        <el-empty description="功能开发中，敬请期待">
          <el-button type="primary" @click="handleBackToTable">返回维度表管理</el-button>
        </el-empty>
      </div>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="800px"
      @close="handleDialogClose"
    >
      <UniversalTableForm
        table-type="dimension"
        :model-value="formData"
        :is-edit="!!formData.id"
        @save="handleSave"
        @cancel="handleCancel"
      />
    </el-dialog>

    <!-- 预览对话框 -->
    <el-dialog
      v-model="previewDialogVisible"
      title="维度表预览"
      width="90%"
      @close="handlePreviewDialogClose"
    >
      <div v-loading="previewLoading">
        <!-- 表基本信息 -->
        <el-descriptions :column="2" border class="preview-section">
          <el-descriptions-item label="表编码">{{ previewData.tableCode }}</el-descriptions-item>
          <el-descriptions-item label="表名称">{{ previewData.tableName }}</el-descriptions-item>
          <el-descriptions-item label="表中文名">{{ previewData.tableComment || '-' }}</el-descriptions-item>
          <el-descriptions-item label="数据源">{{ previewData.sourceName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="记录数">
            <el-tag type="success">{{ previewRecordCount }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="previewData.isActive === 1 ? 'success' : 'info'">
              {{ previewData.isActive === 1 ? '启用' : '停用' }}
            </el-tag>
          </el-descriptions-item>
        </el-descriptions>

        <!-- 字段列表 -->
        <div class="preview-section">
          <h4>配置字段列表 ({{ previewFields.length }}个)</h4>
          <el-table :data="previewFields" border size="small" max-height="300">
            <el-table-column prop="fieldCode" label="字段编码" width="150" />
            <el-table-column prop="columnName" label="列名" width="150" />
            <el-table-column prop="fieldType" label="字段类型" width="100" />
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
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { listDimTables, createDimTable, updateDimTable, deleteDimTable, previewDimTable } from '@/api/dimension.js'
import UniversalTableForm from '@/components/UniversalTableForm/index.vue'
import DimensionRelation from '@/components/DimensionRelation/index.vue'

const router = useRouter()

// 页签状态
const activeTab = ref('table')

// 数据
const tableData = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 筛选表单
const filterForm = ref({
  tableCode: '',
  tableName: '',
  tableComment: '',
  tableType: ''
})

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('新增维度表')

// 表单数据
const formData = ref({
  id: null,
  tableCode: '',
  tableName: '',
  tableType: 'custom',
  tableComment: ''
})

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
const loadData = async () => {
  loading.value = true
  try {
    const params = {
      current: currentPage.value,
      size: pageSize.value
    }

    // 添加筛选条件
    if (filterForm.value.tableCode) {
      params.tableCode = filterForm.value.tableCode
    }
    if (filterForm.value.tableName) {
      params.tableName = filterForm.value.tableName
    }
    if (filterForm.value.tableComment) {
      params.tableComment = filterForm.value.tableComment
    }
    if (filterForm.value.tableType) {
      params.tableType = filterForm.value.tableType
    }

    const res = await listDimTables(params)
    // 排序：默认表在前，自定义表在后
    const records = res.records || []
    records.sort((a, b) => {
      // 默认表(default)排在自定义表(custom)前面
      if (a.tableType === 'default' && b.tableType === 'custom') {
        return -1
      }
      if (a.tableType === 'custom' && b.tableType === 'default') {
        return 1
      }
      // 相同类型按ID排序
      return a.id - b.id
    })
    tableData.value = records
    total.value = res.total || 0
  } catch (error) {
    ElMessage.error('加载数据失败：' + (error.message || '未知错误'))
  } finally {
    loading.value = false
  }
}

// 查询
const handleSearch = () => {
  currentPage.value = 1
  loadData()
}

// 重置
const handleReset = () => {
  filterForm.value = {
    tableCode: '',
    tableName: '',
    tableComment: '',
    tableType: ''
  }
  currentPage.value = 1
  loadData()
}

// 新增
const handleAdd = () => {
  dialogTitle.value = '新增维度表'
  formData.value = {
    id: null,
    tableCode: '',
    tableName: '',
    tableType: 'custom',
    tableComment: ''
  }
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row) => {
  dialogTitle.value = '编辑维度表'
  formData.value = { ...row }
  dialogVisible.value = true
}

// 管理字段
const handleManageFields = (row) => {
  // 跳转到字段管理页面
  router.push({
    path: '/dimension/field',
    query: {
      tableCode: row.tableCode,
      tableName: row.tableName
    }
  })
}

// 删除
const handleDelete = async (row) => {
  try {
    await deleteDimTable(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    ElMessage.error('删除失败：' + (error.message || '未知错误'))
  }
}

// 保存表单
const handleSave = async (data) => {
  try {
    if (formData.value.id) {
      // 编辑模式：将id合并到data对象中
      await updateDimTable({ id: formData.value.id, ...data })
      ElMessage.success('修改成功')
    } else {
      await createDimTable(data)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (error) {
    // 错误已在拦截器中处理
  }
}

// 取消表单
const handleCancel = () => {
  dialogVisible.value = false
}

// 关闭对话框
const handleDialogClose = () => {
  // 重置表单数据
  if (!formData.value.id) {
    formData.value = {
      id: null,
      tableCode: '',
      tableName: '',
      tableType: 'custom',
      tableComment: ''
    }
  }
}

// 预览
const handlePreview = async (row) => {
  previewDialogVisible.value = true
  previewLoading.value = true
  previewError.value = ''

  try {
    const res = await previewDimTable(row.id)

    previewData.value = res.tableDef || row
    previewFields.value = res.fields || []
    previewSampleData.value = res.sampleData || []
    previewError.value = res.error || ''
  } catch (error) {
    ElMessage.error('预览失败：' + (error.message || '未知错误'))
    previewError.value = '预览失败：' + (error.message || '未知错误')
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

// 分页
const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1
  loadData()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  loadData()
}

// 返回维度表管理
const handleBackToTable = () => {
  activeTab.value = 'table'
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.dim-table-list {
  padding: 20px;
}

.dimension-tabs {
  margin-bottom: 0;
}

.tab-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.filter-section {
  margin-bottom: 20px;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.filter-form {
  margin: 0;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.preview-section {
  margin-bottom: 20px;
}

.preview-section h4 {
  margin: 15px 0 10px;
  color: #303133;
  font-size: 14px;
  font-weight: 600;
}

/* 修复页签样式 */
:deep(.el-tabs__header) {
  margin-bottom: 0;
}

:deep(.el-tabs__content) {
  display: none;
}

:deep(.el-card__body) {
  padding-top: 0;
}

/* 维度列表查询页签样式 */
:deep(.el-empty) {
  padding: 60px 0;
}

:deep(.el-empty__description) {
  margin-top: 20px;
  color: #909399;
  font-size: 14px;
}
</style>
