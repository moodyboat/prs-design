<template>
  <div class="fact-field-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>事实表字段管理 - {{ tableName || tableCode }}</span>
          <div>
            <el-button @click="handleBack">
              <el-icon><ArrowLeft /></el-icon>
              返回
            </el-button>
            <el-button type="primary" @click="handleSyncMetadata" :loading="syncing">
              <el-icon><Refresh /></el-icon>
              同步元数据
            </el-button>
            <el-button type="warning" @click="handleDataQualityCheck" :loading="checking">
              <el-icon><DocumentChecked /></el-icon>
              数据质量检核
            </el-button>
            <el-button type="success" @click="handleSave" :loading="saving">
              <el-icon><Check /></el-icon>
              保存
            </el-button>
          </div>
        </div>
      </template>

      <!-- 字段配置说明 -->
      <el-alert
        type="info"
        :closable="false"
        style="margin-bottom: 15px"
      >
        <template #title>
          <strong>📝 字段配置说明</strong>
        </template>
        <div style="margin-top: 8px; font-size: 13px; line-height: 1.6">
          <div>• <strong>维度</strong>：作为分析维度使用，可绑定维度字段</div>
          <div>• <strong>度量</strong>：作为度量字段使用，用于聚合计算</div>
        </div>
      </el-alert>

      <el-table :data="tableData" v-loading="loading" border
                style="width: 100%">
        <el-table-column label="序号" min-width="70" align="center">
          <template #default="{ $index }">
            {{ $index + 1 }}
          </template>
        </el-table-column>
        <el-table-column prop="fieldCode" label="字段编码" min-width="150" show-overflow-tooltip />
        <el-table-column prop="columnName" label="列名" min-width="150" show-overflow-tooltip />
        <el-table-column prop="fieldAlias" label="字段别名" min-width="150">
          <template #default="{ row }">
            <el-input
              v-model="row.fieldAlias"
              placeholder="输入别名"
              size="small"
              clearable
            />
          </template>
        </el-table-column>
        <el-table-column prop="fieldType" label="字段类型" min-width="120" show-overflow-tooltip />
        <el-table-column label="字段用途" min-width="120" align="center">
          <template #default="{ row }">
            <el-select
              v-model="row.fieldUsage"
              size="small"
              placeholder="请选择"
              clearable
              @change="handleFieldUsageChange(row)"
            >
              <el-option label="维度" value="dimension" />
              <el-option label="度量" value="measure" />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="绑定维度" min-width="200">
          <template #default="{ row }">
            <el-select
              v-model="row.dimensionFieldCode"
              :disabled="row.fieldUsage !== 'dimension'"
              filterable
              clearable
              placeholder="选择维度"
              size="small"
            >
              <el-option
                v-for="dim in dimensionOptions"
                :key="dim.fieldCode"
                :label="`${dim.dimensionName} (${dim.fieldCode})`"
                :value="dim.fieldCode"
              />
            </el-select>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 数据质量检核对话框 -->
    <el-dialog
      v-model="qualityCheckDialogVisible"
      title="数据质量检核结果"
      width="80%"
      :close-on-click-modal="false"
    >
      <div v-loading="checking">
        <!-- 检核汇总 -->
        <el-alert
          :type="qualityCheckSummary.hasIssue ? 'warning' : 'success'"
          :closable="false"
          style="margin-bottom: 20px"
        >
          <template #title>
            <strong>{{ qualityCheckSummary.hasIssue ? '⚠️ 发现数据质量问题' : '✅ 数据质量检核通过' }}</strong>
          </template>
          <div style="margin-top: 10px">
            <div>检核字段数：{{ qualityCheckSummary.totalFields }}</div>
            <div>问题字段数：{{ qualityCheckSummary.issueFields }}</div>
          </div>
        </el-alert>

        <!-- 字段检核结果列表 -->
        <el-table :data="qualityCheckResults" border max-height="400">
          <el-table-column prop="fieldCode" label="字段编码" width="150" fixed />
          <el-table-column prop="fieldAlias" label="字段别名" width="150" />
          <el-table-column prop="dimensionName" label="绑定维度" width="120" />
          <el-table-column label="检核状态" width="120" align="center">
            <template #default="{ row }">
              <el-tag v-if="row.status === 'pass'" type="success">通过</el-tag>
              <el-tag v-else-if="row.status === 'warning'" type="warning">警告</el-tag>
              <el-tag v-else type="danger">失败</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="nullCount" label="空值数" width="100" align="center" />
          <el-table-column prop="totalCount" label="总记录数" width="100" align="center" />
          <el-table-column prop="dimensionValueCount" label="维度表枚举数" width="120" align="center" />
          <el-table-column prop="factValueCount" label="事实表枚举数" width="120" align="center" />
          <el-table-column prop="outOfRangeCount" label="超范围数量" width="110" align="center" />
          <el-table-column prop="outOfRangeRatio" label="超范围比例" width="110" align="center" />
          <el-table-column label="超出范围值" width="150" align="center">
            <template #default="{ row }">
              <el-button
                v-if="row.outOfRangeValues && row.outOfRangeValues.length > 0"
                type="warning"
                size="small"
                                link
                @click="handleShowOutOfRangeValues(row)"
              >
                查看{{ row.outOfRangeValues.length }}个
              </el-button>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column prop="message" label="说明" show-overflow-tooltip />
        </el-table>
      </div>

      <template #footer>
        <el-button @click="qualityCheckDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="handleExportCheckReport">导出报告</el-button>
      </template>
    </el-dialog>

    <!-- 超范围值详情对话框 -->
    <el-dialog
      v-model="outOfRangeDialogVisible"
      :title="`超范围值详情 - ${currentOutOfRangeField?.fieldAlias || ''} (${currentOutOfRangeField?.fieldCode || ''})`"
      width="600px"
    >
      <div v-if="currentOutOfRangeField">
        <el-alert
          :type="currentOutOfRangeField.outOfRangeValues?.length > 0 ? 'warning' : 'success'"
          :closable="false"
          style="margin-bottom: 20px"
        >
          <template #title>
            <strong>{{ currentOutOfRangeField.outOfRangeValues?.length || 0 }} 个超出范围的值</strong>
          </template>
          <div style="margin-top: 10px">
            <div>绑定维度：{{ currentOutOfRangeField.dimensionName || '-' }}</div>
            <div>超范围比例：{{ currentOutOfRangeField.outOfRangeRatio || '-' }}</div>
          </div>
        </el-alert>

        <el-table :data="paginatedOutOfRangeValues" border max-height="400">
          <el-table-column label="序号" type="index" width="80" align="center" />
          <el-table-column prop="value" label="超出范围的值" min-width="200" />
        </el-table>

        <el-pagination
          v-if="currentOutOfRangeField.outOfRangeValues?.length > 10"
          v-model:current-page="outOfRangePagination.current"
          v-model:page-size="outOfRangePagination.size"
          :total="currentOutOfRangeField.outOfRangeValues?.length || 0"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          style="margin-top: 20px; justify-content: flex-end"
        />
      </div>

      <template #footer>
        <el-button @click="outOfRangeDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, Check, Refresh, DocumentChecked } from '@element-plus/icons-vue'
import { useRouter, useRoute } from 'vue-router'
import { listFactFields, batchUpdateFields, syncSchema, deleteFactField, qualityCheck } from '@/api/factTable'
import { listDimensionFields } from '@/api/dimension'

const router = useRouter()
const route = useRoute()

const tableCode = ref(route.params.tableCode || '')
const tableName = ref(route.query.tableName || '未知表')

// 表格数据
const tableData = ref([])
const loading = ref(false)
const saving = ref(false)
const syncing = ref(false)
const checking = ref(false)

// 数据质量检核
const qualityCheckDialogVisible = ref(false)
const qualityCheckResults = ref([])
const qualityCheckSummary = ref({
  totalFields: 0,
  issueFields: 0,
  hasIssue: false
})

// 超范围值详情
const outOfRangeDialogVisible = ref(false)
const currentOutOfRangeField = ref(null)
const outOfRangePagination = reactive({
  current: 1,
  size: 10
})

// 分页后的超范围值
const paginatedOutOfRangeValues = ref([])

// 维度选项
const dimensionOptions = ref([])

// 分页
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 返回
const handleBack = () => {
  router.back()
}

// 同步元数据
const handleSyncMetadata = async () => {
  syncing.value = true
  try {
    const res = await syncSchema(tableCode.value)
    const createdCount = res.inserted || res.created || 0
    const updatedCount = res.updated || 0
    const totalCount = res.total || createdCount + updatedCount

    if (createdCount > 0 || updatedCount > 0) {
      ElMessage.success(`同步成功！新增 ${createdCount} 个字段，更新 ${updatedCount} 个字段`)
      // 同步成功后重新加载数据
      await loadTableData()
    } else {
      ElMessage.info('表结构未变化，无需同步')
    }
  } catch (error) {
    console.error('同步元数据失败:', error)
    ElMessage.error('同步失败：' + (error.message || '未知错误'))
  } finally {
    syncing.value = false
  }
}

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
    // ✅ 将 fieldUsage 为 "none" 的字段转换为空字符串（显示为未选择）
    tableData.value = (res.records || []).map(row => ({
      ...row,
      fieldUsage: row.fieldUsage === 'none' ? '' : row.fieldUsage
    }))
    pagination.total = res.total || 0
  } catch (error) {
    console.error('加载数据失败:', error)
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

// 加载维度选项
const loadDimensionOptions = async () => {
  try {
    // ✅ 只查询 field_usage_type = '维度' 的字段
    const res = await listDimensionFields({
      current: 1,
      size: 1000,
      fieldUsageType: '维度'  // 只查询维度类型的字段
    })
    dimensionOptions.value = res.records || []
  } catch (error) {
    console.error('加载维度选项失败:', error)
    ElMessage.warning('加载维度选项失败')
  }
}

// 字段用途变更
const handleFieldUsageChange = (row) => {
  if (row.fieldUsage !== 'dimension') {
    row.dimensionFieldCode = null
  }
}

// 保存配置
const handleSave = async () => {
  saving.value = true
  try {
    // 批量更新所有字段
    const fieldsToUpdate = tableData.value.map(row => ({
      id: row.id,
      fieldAlias: row.fieldAlias,
      // ✅ 处理字段用途：undefined 或 null 转换为空字符串
      fieldUsage: row.fieldUsage || '',
      dimensionFieldCode: row.dimensionFieldCode
    }))

    const res = await batchUpdateFields(fieldsToUpdate)
    if (res === true || res === 'true') {
      ElMessage.success(`成功保存 ${tableData.value.length} 个字段`)
      loadTableData()
    } else {
      ElMessage.error('保存失败')
    }
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败：' + (error.message || '未知错误'))
  } finally {
    saving.value = false
  }
}

// 数据质量检核
const handleDataQualityCheck = async () => {
  checking.value = true
  try {
    const res = await qualityCheck(tableCode.value)

    // 处理检核结果
    if (res && res.results) {
      qualityCheckResults.value = res.results || []
      qualityCheckSummary.value = {
        totalFields: res.summary?.totalFields || 0,
        issueFields: res.summary?.issueFields || 0,
        hasIssue: res.summary?.hasIssue || false
      }
      qualityCheckDialogVisible.value = true
    } else {
      ElMessage.error('数据质量检核失败')
    }
  } catch (error) {
    console.error('数据质量检核失败:', error)
    ElMessage.error('数据质量检核失败：' + (error.message || '未知错误'))
  } finally {
    checking.value = false
  }
}

// 导出检核报告
const handleExportCheckReport = () => {
  // TODO: 实现导出功能
  ElMessage.info('导出功能开发中')
}

// 显示超范围值详情
const handleShowOutOfRangeValues = (row) => {
  currentOutOfRangeField.value = row
  outOfRangePagination.current = 1
  outOfRangePagination.size = 10
  updatePaginatedOutOfRangeValues()
  outOfRangeDialogVisible.value = true
}

// 更新分页后的超范围值列表
const updatePaginatedOutOfRangeValues = () => {
  if (!currentOutOfRangeField.value?.outOfRangeValues) {
    paginatedOutOfRangeValues.value = []
    return
  }

  const start = (outOfRangePagination.current - 1) * outOfRangePagination.size
  const end = start + outOfRangePagination.size
  const values = currentOutOfRangeField.value.outOfRangeValues

  paginatedOutOfRangeValues.value = values
    .slice(start, end)
    .map(value => ({ value }))
}

// 监听分页变化
watch([() => outOfRangePagination.current, () => outOfRangePagination.size], () => {
  updatePaginatedOutOfRangeValues()
})

// 分页
const handleSizeChange = (size) => {
  pagination.size = size
  pagination.current = 1
  loadTableData()
}

const handleCurrentChange = (current) => {
  pagination.current = current
  loadTableData()
}

onMounted(async () => {
  // 先加载维度选项
  await loadDimensionOptions()

  // 加载字段数据
  await loadTableData()

  // ✅ 只在字段列表为空时，提示用户同步元数据
  if (tableData.value.length === 0) {
    ElMessage.info('该表尚未同步元数据，请点击"同步元数据"按钮')
  }
})
</script>

<style scoped lang="scss">
.fact-field-list {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
