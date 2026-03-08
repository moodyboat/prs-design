<template>
  <div class="fact-field-list">
    <el-card class="header-card">
      <div class="header">
        <el-button @click="handleBack" :icon="ArrowLeft">返回</el-button>
        <div class="title">
          <h2>{{ tableName }} - 字段配置</h2>
          <p>表编码: {{ tableCode }}</p>
        </div>
      </div>
    </el-card>

    <el-card class="table-card">
      <div class="table-header">
        <el-button type="primary" @click="handleAdd">新增字段</el-button>
        <el-button type="success" @click="handleBatchImport">批量导入</el-button>
      </div>

      <el-table :data="tableData" border stripe v-loading="loading" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" />
        <el-table-column prop="fieldCode" label="字段编码" width="180" />
        <el-table-column prop="columnName" label="列名" width="180" />
        <el-table-column prop="fieldAlias" label="字段别名" width="150">
          <template #default="{ row }">
            <el-input v-model="row.fieldAlias" placeholder="输入别名" @blur="handleAliasChange(row)" />
          </template>
        </el-table-column>
        <el-table-column prop="dataType" label="数据类型" width="120" />
        <el-table-column label="字段用途" width="130">
          <template #default="{ row }">
            <el-select v-model="row.fieldUsage" @change="handleFieldUsageChange(row)" placeholder="选择用途">
              <el-option label="维度" value="dimension" />
              <el-option label="度量" value="measure" />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="绑定维度" width="200">
          <template #default="{ row }">
            <el-select
              v-model="row.dimensionFieldCode"
              :disabled="row.fieldUsage !== 'dimension'"
              filterable
              clearable
              placeholder="选择维度"
              @change="handleDimensionChange(row)"
            >
              <el-option
                v-for="dim in dimensionOptions"
                :key="dim.fieldCode"
                :label="`${dim.fieldAlias} (${dim.fieldCode})`"
                :value="dim.fieldCode"
              />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column prop="fieldComment" label="说明" min-width="200" show-overflow-tooltip />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.isEnable === 1 ? 'success' : 'info'">
              {{ row.isEnable === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <div class="operation-buttons">
              <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
              <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <!-- 批量操作栏 -->
      <div v-if="showBatchActions" class="batch-actions">
        <span class="selected-count">已选择 {{ selectedRows.length }} 项</span>
        <el-button type="primary" @click="handleBatchSetDimension">批量设置维度</el-button>
        <el-button type="success" @click="handleBatchSave">批量保存</el-button>
        <el-button @click="handleClearSelection">取消选择</el-button>
      </div>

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
    <FactFieldForm
      v-if="formVisible"
      :visible="formVisible"
      :table-code="tableCode"
      :form-data="formData"
      @close="formVisible = false"
      @refresh="loadTableData"
    />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import { useRouter, useRoute } from 'vue-router'
import { listFactFields, deleteFactField, batchUpdateFields } from '@/api/factTable'
import { listDimensionFields } from '@/api/dimension'
import FactFieldForm from './components/FactFieldForm.vue'
import { useConfigStore } from '@/stores/config'

const configStore = useConfigStore()

const router = useRouter()
const route = useRoute()

const tableCode = ref(route.params.tableCode || '')
const tableName = ref(route.query.tableName || '未知表')

// 表格数据
const tableData = ref([])
const loading = ref(false)

// 维度选项
const dimensionOptions = ref([])

// 选中的行（批量操作）
const selectedRows = ref([])

// 分页
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 表单
const formVisible = ref(false)
const formData = ref(null)

// 计算属性：是否显示批量操作栏
const showBatchActions = computed(() => selectedRows.value.length > 0)

// 加载数据
const loadTableData = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      tableCode: tableCode.value
    }
    const res = await listFactFields(params)
    tableData.value = res.records || []
    pagination.total = res.total || 0
  } catch (error) {
    console.error('加载数据失败:', error)
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

// 返回
const handleBack = () => {
  router.back()
}

// 新增
const handleAdd = () => {
  console.log('[FieldList] handleAdd 被调用')
  formData.value = null
  formVisible.value = true
  console.log('[FieldList] formVisible 已设置为:', formVisible.value)
}

// 批量导入
const handleBatchImport = () => {
  ElMessage.info('批量导入功能开发中...')
}

// 编辑
const handleEdit = (row) => {
  formData.value = { ...row }
  formVisible.value = true
}

// 加载维度选项
const loadDimensionOptions = async () => {
  try {
    const res = await listDimensionFields({ current: 1, size: 100 })
    dimensionOptions.value = res.records || []
    console.log('[FieldList] 维度选项加载成功:', dimensionOptions.value.length)
  } catch (error) {
    console.error('[FieldList] 加载维度选项失败:', error)
    ElMessage.warning('加载维度选项失败，维度绑定功能可能无法使用')
  }
}

// 选择变化
const handleSelectionChange = (selection) => {
  selectedRows.value = selection
}

// 清除选择
const handleClearSelection = () => {
  selectedRows.value = []
}

// 批量设置维度
const handleBatchSetDimension = () => {
  if (selectedRows.value.length === 0) return

  // 检查是否都是维度类型
  const nonDimensions = selectedRows.value.filter(row => row.fieldUsage !== 'dimension')
  if (nonDimensions.length > 0) {
    ElMessage.warning(`只能为维度字段绑定维度，已排除 ${nonDimensions.length} 个非维度字段`)
    // 过滤出只有维度类型的行
    selectedRows.value = selectedRows.value.filter(row => row.fieldUsage === 'dimension')
  }

  if (selectedRows.value.length === 0) {
    ElMessage.warning('没有可绑定的维度字段')
    return
  }

  // 弹出对话框选择维度
  ElMessageBox.prompt('请选择要绑定的维度字段编码', '批量设置维度', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputPattern: /^[A-Z_]+$/,
    inputErrorMessage: '请输入有效的维度字段编码（大写字母和下划线）'
  }).then(({ value: dimensionFieldCode }) => {
    // 批量设置维度
    selectedRows.value.forEach(row => {
      row.dimensionFieldCode = dimensionFieldCode
    })
    ElMessage.success(`已为 ${selectedRows.value.length} 个字段设置维度绑定`)
  }).catch(() => {
    // 取消
  })
}

// 批量保存
const handleBatchSave = async () => {
  if (selectedRows.value.length === 0) return

  try {
    const fieldsToUpdate = selectedRows.value.map(row => ({
      id: row.id,
      fieldAlias: row.fieldAlias,
      fieldUsage: row.fieldUsage,
      dimensionFieldCode: row.dimensionFieldCode
    }))

    const res = await batchUpdateFields(fieldsToUpdate)
    if (res === true || res === 'true') {
      ElMessage.success(`成功保存 ${selectedRows.value.length} 个字段`)
      handleClearSelection()
      loadTableData()
    } else {
      ElMessage.error('批量保存失败')
    }
  } catch (error) {
    console.error('[FieldList] 批量保存失败:', error)
    ElMessage.error('批量保存失败：' + (error.message || '未知错误'))
  }
}

// 别名变更
const handleAliasChange = async (row) => {
  try {
    const res = await batchUpdateFields([{
      id: row.id,
      fieldAlias: row.fieldAlias
    }])
    if (res === true || res === 'true') {
      ElMessage.success('别名已更新')
    }
  } catch (error) {
    console.error('[FieldList] 更新别名失败:', error)
    // 静默失败，不打扰用户
  }
}

// 维度绑定变更
const handleDimensionChange = async (row) => {
  try {
    const res = await batchUpdateFields([{
      id: row.id,
      dimensionFieldCode: row.dimensionFieldCode
    }])
    if (res === true || res === 'true') {
      ElMessage.success('维度绑定已更新')
    }
  } catch (error) {
    console.error('[FieldList] 更新维度绑定失败:', error)
    ElMessage.error('维度绑定更新失败')
  }
}

// 字段用途变更
const handleFieldUsageChange = async (row) => {
  try {
    const res = await saveFieldUsage({
      id: row.id,
      fieldUsage: row.fieldUsage
    })
    if (res === true || res === 'true') {
      ElMessage.success('保存成功')
    } else {
      ElMessage.error('保存失败')
    }
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败')
  }
}

// 删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该字段吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const res = await deleteFactField(row.id)
    if (res === true || res === 'true') {
      ElMessage.success('删除成功')
      loadTableData()
    } else {
      ElMessage.error('删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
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
  console.log('[FieldList] 组件已挂载')
  loadTableData()
  loadDimensionOptions()
})

// 监控formVisible变化
watch(formVisible, (newVal, oldVal) => {
  console.log('[FieldList] formVisible 变化:', { old: oldVal, new: newVal })
})

// 监控formData变化
watch(formData, (newVal) => {
  console.log('[FieldList] formData 变化:', newVal)
})
</script>

<style lang="scss" scoped>
.fact-field-list {
  padding: 20px;

  .header-card {
    margin-bottom: 20px;

    .header {
      display: flex;
      align-items: center;
      gap: 16px;

      .title {
        flex: 1;

        h2 {
          margin: 0 0 8px 0;
          font-size: 20px;
          font-weight: 600;
        }

        p {
          margin: 0;
          color: #666;
          font-size: 14px;
        }
      }
    }
  }

  .table-card {
    .table-header {
      margin-bottom: 16px;
    }

    .batch-actions {
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 12px 16px;
      margin-bottom: 16px;
      background-color: #f0f9ff;
      border: 1px solid #d1e5ff;
      border-radius: 4px;

      .selected-count {
        font-weight: 500;
        color: #409eff;
        margin-right: auto;
      }
    }

    .pagination {
      margin-top: 16px;
      display: flex;
      justify-content: flex-end;
    }
  }
}
</style>
