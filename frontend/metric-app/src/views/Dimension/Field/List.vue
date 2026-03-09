<template>
  <div class="dim-field-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>维度字段管理 - {{ route.query.tableName || route.query.tableCode }}</span>
          <div>
            <el-button @click="handleBack">返回</el-button>
            <el-button type="primary" @click="handleSyncMetadata" :loading="syncing">
              <el-icon><Refresh /></el-icon>
              同步元数据
            </el-button>
            <el-button type="success" @click="handleSave" :loading="saving">
              <el-icon><Check /></el-icon>
              保存
            </el-button>
          </div>
        </div>
      </template>

      <!-- 维度配置说明 -->
      <el-alert
        type="info"
        :closable="false"
        style="margin-bottom: 15px"
      >
        <template #title>
          <strong>📝 维度配置说明</strong>
        </template>
        <div style="margin-top: 8px; font-size: 13px; line-height: 1.6">
          <div>• <strong>字段类型</strong>可选择：维度、属性、请选择（默认）</div>
          <div>• <strong>维度</strong>：作为分析维度使用，必须填写维度名称</div>
          <div>• <strong>属性</strong>：作为属性字段使用，不需要维度名称</div>
        </div>
      </el-alert>

      <el-table :data="tableData" v-loading="loading" border
                style="width: 100%"
                table-layout="fixed">
        <el-table-column type="selection" width="55" />
        <el-table-column label="序号" width="70" align="center">
          <template #default="{ $index }">
            {{ $index + 1 }}
          </template>
        </el-table-column>
        <el-table-column prop="fieldCode" label="字段编码" width="120">
          <template #default="{ row }">
            <span>{{ row.fieldCode }}</span>
            <el-tag v-if="row.isTopLevel === 1" type="danger" size="small" style="margin-left: 5px">末级</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="columnName" label="列名" width="120" />
        <el-table-column prop="fieldComment" label="列中文名" width="180" show-overflow-tooltip />
        <el-table-column prop="fieldType" label="字段类型" width="100" />
        <el-table-column label="枚举数量" width="90" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.enumCount != null" type="primary" size="small">
              {{ row.enumCount }}
            </el-tag>
            <span v-else style="color: #999; font-size: 12px">-</span>
          </template>
        </el-table-column>
        <el-table-column label="字段类型" width="150" align="center">
          <template #default="{ row }">
            <el-select
              v-model="row.isDimension"
              size="small"
              placeholder="请选择"
              @change="handleFieldTypeChange(row)"
            >
              <el-option label="维度" :value="1" />
              <el-option label="属性" :value="0" />
            </el-select>
            <el-button
              v-if="row.isDimension !== null && row.isDimension !== undefined"
              link
              type="danger"
              size="small"
              style="margin-left: 5px"
              @click="clearFieldType(row)"
            >
              <el-icon><Close /></el-icon>
            </el-button>
          </template>
        </el-table-column>
        <el-table-column label="维度名称" width="180">
          <template #default="{ row }">
            <!-- 维度：手动输入维度名称 -->
            <el-input
              v-if="row.isDimension === 1"
              v-model="row.dimensionName"
              placeholder="请输入维度名称（必填）"
              size="small"
              clearable
              :class="{ 'required-field': !row.dimensionName || row.dimensionName.trim() === '' }"
            >
              <template #prefix>
                <span style="color: #f56c6c; font-weight: bold">*</span>
              </template>
            </el-input>
            <!-- 属性或未选择：显示横线 -->
            <span v-else style="color: #999; font-size: 12px">-</span>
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
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { useRoute, useRouter } from 'vue-router'
import { Refresh, Check, Close } from '@element-plus/icons-vue'
import { listDimFields, updateDimField, syncTableFields } from '@/api/dimField.js'

const route = useRoute()
const router = useRouter()

// 数据
const tableData = ref([])
const loading = ref(false)
const syncing = ref(false)
const saving = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 返回
const handleBack = () => {
  router.back()
}

// 同步元数据
const handleSyncMetadata = async () => {
  syncing.value = true
  try {
    const res = await syncTableFields(route.query.tableCode)
    ElMessage.success(`同步成功，共获取 ${res.total || 0} 个字段`)
    loadData()
  } catch (error) {
    ElMessage.error('同步失败：' + (error.message || '未知错误'))
  } finally {
    syncing.value = false
  }
}

// 保存配置
const handleSave = async () => {
  saving.value = true
  try {
    // 验证：维度字段必须填写维度名称
    const dimensionFields = tableData.value.filter(row => row.isDimension === 1)
    const emptyDimensionNames = []

    for (const field of dimensionFields) {
      if (!field.dimensionName || field.dimensionName.trim() === '') {
        emptyDimensionNames.push(`字段 [${field.fieldCode}]`)
      }
    }

    // 如果有必填项为空，显示错误并阻止保存
    if (emptyDimensionNames.length > 0) {
      ElMessage.error({
        message: `以下维度字段必须填写维度名称：\n${emptyDimensionNames.join('\n')}`,
        duration: 5000,
        showClose: true
      })
      saving.value = false
      return
    }

    // 批量更新所有字段
    const updatePromises = tableData.value.map((row) => {
      // 构建更新数据
      const updateData = {
        tableCode: row.tableCode,
        fieldCode: row.fieldCode,
        columnName: row.columnName,
        fieldComment: row.fieldComment,
        fieldType: row.fieldType,
        isDimension: row.isDimension === null || row.isDimension === undefined ? null : row.isDimension
      }

      // 维度字段设置维度名称，属性字段清空维度名称
      if (row.isDimension === 1) {
        updateData.dimensionName = row.dimensionName || row.fieldComment || row.fieldCode
      } else {
        updateData.dimensionName = null
      }

      console.log(`[保存] 字段 ID=${row.id}, fieldCode=${row.fieldCode}, isDimension=${updateData.isDimension}, dimensionName=${updateData.dimensionName}`)

      return updateDimField(row.id, updateData)
    })

    await Promise.all(updatePromises)

    ElMessage.success('保存成功')

    // 重新加载数据
    await loadData()

  } catch (error) {
    console.error('保存失败:', error)
    console.error('错误详情:', error.response?.data || error.message)
    ElMessage.error({
      message: '保存失败：' + (error.response?.data?.message || error.message || '未知错误'),
      duration: 5000,
      showClose: true
    })
  } finally {
    saving.value = false
  }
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

// 计算属性：关联维度列表
const relatedDimensions = computed(() => {
  return tableData.value.filter(f => f.isDimension === 1)
})

// 清空字段类型
const clearFieldType = (row) => {
  row.isDimension = null
  row.dimensionName = null
}

// 切换字段类型（维度/属性）
const handleFieldTypeChange = (row) => {
  if (row.isDimension === 1) {
    // 选择"维度"：自动填充维度名称（如果为空）
    if (!row.dimensionName || row.dimensionName.trim() === '') {
      const dimensionName = row.fieldComment || row.fieldCode
      row.dimensionName = dimensionName
    }
  } else {
    // 选择"属性"或清空：清空维度名称
    row.dimensionName = null
  }
}

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const res = await listDimFields({
      tableCode: route.query.tableCode,
      current: currentPage.value,
      size: pageSize.value
    })

    // 为每行数据初始化dimensionName字段
    tableData.value = (res.records || []).map(row => ({
      ...row,
      dimensionName: row.dimensionName || null,
      isDimension: row.isDimension // 保留原始值，可能是 null、undefined、0、1
    }))

    total.value = res.total || 0
  } catch (error) {
    ElMessage.error('加载数据失败：' + (error.message || '未知错误'))
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.dim-field-list {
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

/* 必填字段为空时的红色边框提示 */
.required-field:deep(.el-input__wrapper) {
  box-shadow: 0 0 0 1px #f56c6c inset !important;
}

.required-field:deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #f56c6c inset !important;
}
</style>
