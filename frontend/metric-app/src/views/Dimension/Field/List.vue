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

      <!-- 关联维度说明 -->
      <el-alert
        v-if="relatedDimensions.length > 1"
        type="info"
        :closable="false"
        style="margin-bottom: 15px"
      >
        <template #title>
          <strong>关联维度说明：</strong>
        </template>
        <div style="margin-top: 8px">
          当前表已定义 <strong>{{ relatedDimensions.length }}</strong> 个关联维度：
          <el-tag
            v-for="dim in relatedDimensions"
            :key="dim.fieldCode"
            type="success"
            size="small"
            style="margin-right: 5px; margin-bottom: 5px"
          >
            {{ dim.dimensionName || dim.fieldComment || dim.fieldCode }}
          </el-tag>
          <div style="margin-top: 8px; font-size: 12px; color: #666">
            ✓ 这些维度来自同一张表，生成维度脊柱时只会CROSS JOIN一次，不会重复取表
          </div>
        </div>
      </el-alert>

      <!-- 同质维度配置说明 -->
      <el-alert
        type="warning"
        :closable="false"
        style="margin-bottom: 15px"
      >
        <template #title>
          <strong>📝 维度配置说明</strong>
        </template>
        <div style="margin-top: 8px; font-size: 13px; line-height: 1.6">
          <div>• <strong>同质字段组</strong>（枚举数相同的字段）会自动合并为一行显示</div>
          <div>• <strong>每一行都可以独立选择是否作为维度</strong>，根据业务需求决定</div>
          <div>• <strong>维度配置</strong>列用于选择该维度使用哪个字段作为显示字段（用于UI展示）</div>
          <div>• 配置维度时必须填写<strong>维度名称</strong>（如"年维度"、"季度维度"等）</div>
        </div>
      </el-alert>

      <el-table :data="displayData" v-loading="loading" border
                :span-method="handleSpanMethod"
                :key="tableKey"
                style="width: 100%"
                table-layout="auto">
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
        <el-table-column prop="fieldComment" label="列中文名" min-width="120" show-overflow-tooltip />
        <el-table-column prop="fieldType" label="字段类型" width="100" />
        <el-table-column label="枚举数量" width="90" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.enumCount != null" type="primary" size="small">
              {{ row.enumCount }}
            </el-tag>
            <span v-else style="color: #999; font-size: 12px">-</span>
          </template>
        </el-table-column>
        <el-table-column label="字段类型" width="120" align="center">
          <template #default="{ row }">
            <el-select
              v-model="row.isDimension"
              size="small"
              @change="handleFieldTypeChange(row)"
            >
              <el-option label="维度" :value="1" />
              <el-option label="继承维度" :value="2" />
              <el-option label="度量" :value="0" />
            </el-select>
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
                <span style="color: #f56c6; font-weight: bold">*</span>
              </template>
            </el-input>
            <!-- 继承维度：下拉选择已存在的维度 -->
            <el-select
              v-if="row.isDimension === 2"
              v-model="row.inheritedDimensionName"
              placeholder="请选择继承的维度"
              size="small"
              clearable
              filterable
              :class="{ 'required-field': !row.inheritedDimensionName || row.inheritedDimensionName.trim() === '' }"
            >
              <el-option
                v-for="dim in availableDimensions"
                :key="dim.dimensionName"
                :label="`${dim.dimensionName} (${dim.tableCode}.${dim.fieldCode})`"
                :value="dim.dimensionName"
              />
            </el-select>
            <!-- 度量：显示横线 -->
            <span v-else style="color: #999; font-size: 12px">-</span>
          </template>
        </el-table-column>
        <el-table-column label="维度配置" width="180">
          <template #default="{ row }">
            <!-- 如果是合并组的主行且组内有维度字段，显示下拉框 -->
            <el-select
              v-if="row._isGroupMain && row._relatedFields && row._relatedFields.some(f => f.isDimension === 1)"
              v-model="row.displayFieldCode"
              size="small"
              @change="handleUpdateDisplayField(row)"
            >
              <el-option
                v-for="field in row._relatedFields"
                :key="field.id"
                :label="field.fieldCode"
                :value="field.fieldCode"
              />
            </el-select>
            <!-- 如果是合并组的非主行，不显示任何内容（单元格已合并） -->
            <span v-else-if="row._isMerged && !row._isGroupMain" />
            <!-- 如果不是合并组但是维度，显示字段编码 -->
            <span v-else-if="!row._isMerged && row.isDimension === 1" style="font-size: 12px; color: #333">
              {{ row.fieldCode }}
            </span>
            <!-- 如果不是维度，显示横线 -->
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
import { Refresh, Check } from '@element-plus/icons-vue'
import { listDimFields, updateDimField, syncTableFields } from '@/api/dimField.js'

const route = useRoute()
const router = useRouter()

// 数据
const tableData = ref([])
const displayData = ref([]) // 用于表格展示的数据（已合并同质维度）
const tableKey = ref(0) // 强制表格重新渲染的key
const loading = ref(false)
const syncing = ref(false)
const saving = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const availableDimensions = ref([]) // 可继承的维度列表

// 返回
const handleBack = () => {
  router.back()
}

// 加载可继承的维度列表（所有isDimension=1的维度）
const loadAvailableDimensions = async () => {
  try {
    const res = await listDimFields({
      isDimension: 1,
      current: 1,
      size: 1000 // 获取所有维度
    })
    // 过滤出有维度名称的记录
    availableDimensions.value = (res.records || []).filter(
      dim => dim.dimensionName && dim.dimensionName.trim() !== ''
    )
    console.log('[可继承维度] 加载成功，共', availableDimensions.value.length, '个维度')
  } catch (error) {
    console.error('加载可继承维度失败:', error)
  }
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
    // 同步displayData的配置到tableData
    displayData.value.forEach(displayRow => {
      const targetRow = tableData.value.find(r => r.id === displayRow.id)
      if (targetRow) {
        // 每一行独立同步
        targetRow.isDimension = displayRow.isDimension
        targetRow.dimensionName = displayRow.dimensionName
        targetRow.inheritedDimensionName = displayRow.inheritedDimensionName
        // displayFieldCode已经在handleUpdateDisplayField中同步了，这里不需要再同步
      }
    })

    // 验证：维度和继承维度的必填项
    const dimensionFields = tableData.value.filter(row => row.isDimension === 1 || row.isDimension === 2)
    const emptyDimensionNames = []
    const emptyInheritedDimensions = []

    for (const field of dimensionFields) {
      // 维度：必须填写维度名称
      if (field.isDimension === 1) {
        if (!field.dimensionName || field.dimensionName.trim() === '') {
          emptyDimensionNames.push(`字段 [${field.fieldCode}] (维度)`)
        }
      }
      // 继承维度：必须选择继承的维度
      if (field.isDimension === 2) {
        if (!field.inheritedDimensionName || field.inheritedDimensionName.trim() === '') {
          emptyInheritedDimensions.push(`字段 [${field.fieldCode}] (继承维度)`)
        }
      }
    }

    // 如果有必填项为空，显示错误并阻止保存
    if (emptyDimensionNames.length > 0 || emptyInheritedDimensions.length > 0) {
      let errorMsg = ''
      if (emptyDimensionNames.length > 0) {
        errorMsg += `以下维度字段必须填写维度名称：\n${emptyDimensionNames.join('\n')}\n\n`
      }
      if (emptyInheritedDimensions.length > 0) {
        errorMsg += `以下继承维度必须选择继承的维度：\n${emptyInheritedDimensions.join('\n')}`
      }
      ElMessage.error({
        message: errorMsg,
        duration: 5000,
        showClose: true
      })
      saving.value = false
      return
    }

    // 批量更新所有字段
    const updatePromises = tableData.value.map((row) => {
      // 构建更新数据，过滤掉 undefined 和 null 值
      const updateData = {
        tableCode: row.tableCode,
        fieldCode: row.fieldCode,
        columnName: row.columnName,
        fieldComment: row.fieldComment,
        fieldType: row.fieldType,
        isDimension: row.isDimension || 0
      }

      // ⚠️ 维度字段设置维度名称，继承维度字段设置继承维度名称
      if (row.isDimension === 1) {
        // 维度：保存维度名称
        updateData.dimensionName = row.dimensionName || row.fieldComment || row.fieldCode
        updateData.inheritedDimensionName = null
      } else if (row.isDimension === 2) {
        // 继承维度：保存继承的维度名称，清空维度名称
        updateData.dimensionName = null
        updateData.inheritedDimensionName = row.inheritedDimensionName || null
      } else {
        // 度量：清空所有
        updateData.dimensionName = null
        updateData.inheritedDimensionName = null
      }

      // 其他字段：只有当有值时才添加
      if (row.displayFieldCode !== undefined && row.displayFieldCode !== null) {
        updateData.displayFieldCode = row.displayFieldCode
      }
      if (row.relatedGroupKey !== undefined && row.relatedGroupKey !== null) {
        updateData.relatedGroupKey = row.relatedGroupKey
      }

      console.log(`[保存] 字段 ID=${row.id}, fieldCode=${row.fieldCode}, isDimension=${updateData.isDimension}, dimensionName=${updateData.dimensionName}, inheritedDimensionName=${updateData.inheritedDimensionName}`)

      return updateDimField(row.id, updateData)
    })

    await Promise.all(updatePromises)

    ElMessage.success('保存成功')

    // ⚠️ 关键修复：等待数据重新加载完成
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

// 更新同质维度配置
const handleUpdateRelatedGroup = (row) => {
  if (row._isMerged && row._relatedFields) {
    // 如果是合并行，更新所有相关的原始字段
    row._relatedFields.forEach(field => {
      field.displayFieldCode = row.displayFieldCode
    })
  } else if (row.relatedGroupKey) {
    // 如果是普通行，查找并更新同组字段
    const relatedFields = tableData.value.filter(
      f => f.relatedGroupKey === row.relatedGroupKey
    )
    relatedFields.forEach(field => {
      if (field.id !== row.id) {
        field.displayFieldCode = row.displayFieldCode
      }
    })
  }
}

// 更新维度显示字段配置
const handleUpdateDisplayField = (row) => {
  console.log(`[维度配置更新] fieldCode=${row.fieldCode}, displayFieldCode=${row.displayFieldCode}`)

  // ⚠️ 关键修复：立即同步到tableData
  const targetRow = tableData.value.find(r => r.id === row.id)
  if (targetRow) {
    targetRow.displayFieldCode = row.displayFieldCode
    console.log(`  → 立即同步到tableData: id=${row.id}, displayFieldCode=${row.displayFieldCode}`)
  }

  if (row._isMerged && row._relatedFields) {
    // 更新同组所有字段的displayFieldCode
    // 由于_relatedFields现在是对tableData的引用，所以修改会自动同步
    row._relatedFields.forEach(field => {
      field.displayFieldCode = row.displayFieldCode
      console.log(`  → 更新_relatedFields: id=${field.id}, displayFieldCode=${row.displayFieldCode}`)
    })
  } else if (row.relatedGroupKey) {
    // 如果是普通行，查找并更新同组字段
    const relatedFields = tableData.value.filter(
      f => f.relatedGroupKey === row.relatedGroupKey
    )
    relatedFields.forEach(field => {
      field.displayFieldCode = row.displayFieldCode
    })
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
  return displayData.value.filter(f => f.isDimension === 1 || f.isDimension === 2)
})

// 切换字段类型（维度/继承维度/度量）
const handleFieldTypeChange = (row) => {
  if (row.isDimension === 1) {
    // 选择"维度"：自动填充维度名称（如果为空），清空继承维度
    if (!row.dimensionName || row.dimensionName.trim() === '') {
      const dimensionName = row.fieldComment || row.fieldCode
      row.dimensionName = dimensionName
    }
    row.inheritedDimensionName = null

    // 如果是合并行，需要同步到tableData中的所有相关字段
    if (row._isMerged && row._relatedFields) {
      const targetField = row._relatedFields.find(f => f.id === row.id)
      if (targetField) {
        targetField.isDimension = row.isDimension
        targetField.dimensionName = row.dimensionName
        targetField.inheritedDimensionName = null
      }
    }
  } else if (row.isDimension === 2) {
    // 选择"继承维度"：清空维度名称，等待用户选择继承的维度
    row.dimensionName = null
    // 不自动清空 inheritedDimensionName，保留用户可能已选择的内容

    // 如果是合并行，需要同步到tableData中的所有相关字段
    if (row._isMerged && row._relatedFields) {
      const targetField = row._relatedFields.find(f => f.id === row.id)
      if (targetField) {
        targetField.isDimension = row.isDimension
        targetField.dimensionName = null
      }
    }
  } else {
    // 选择"度量"：清空维度名称和继承维度
    row.dimensionName = null
    row.inheritedDimensionName = null

    // 如果是合并行，同步到tableData中的相关字段
    if (row._isMerged && row._relatedFields) {
      const targetField = row._relatedFields.find(f => f.id === row.id)
      if (targetField) {
        targetField.isDimension = 0
        targetField.dimensionName = null
        targetField.inheritedDimensionName = null
      }
    }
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

    console.log('[loadData] API返回数据:', res.records?.map(r => ({
      id: r.id,
      fieldCode: r.fieldCode,
      displayFieldCode: r.displayFieldCode,
      relatedGroupKey: r.relatedGroupKey
    })))

    // 为每行数据初始化dimensionName字段
    tableData.value = (res.records || []).map(row => ({
      ...row,
      dimensionName: row.dimensionName || row.fieldComment || row.fieldCode,
      isDimension: row.isDimension || 0
    }))

    console.log('[loadData] tableData赋值后:', tableData.value.map(r => ({
      id: r.id,
      fieldCode: r.fieldCode,
      displayFieldCode: r.displayFieldCode
    })))

    // 合并同质维度
    mergeHomogeneousDimensions()

    total.value = res.total || 0
  } catch (error) {
    ElMessage.error('加载数据失败：' + (error.message || '未知错误'))
  } finally {
    loading.value = false
  }
}

// 合并同质维度为一行展示
const spanMap = ref({}) // 存储单元格合并信息

const mergeHomogeneousDimensions = () => {
  console.log('[mergeHomogeneousDimensions] 开始合并，tableData前5条:', tableData.value.slice(0, 5).map(r => ({
    id: r.id,
    fieldCode: r.fieldCode,
    displayFieldCode: r.displayFieldCode,
    isTopLevel: r.isTopLevel
  })))

  // 先按枚举数量从大到小排序，然后按ID排序
  const sortedData = [...tableData.value].sort((a, b) => {
    // 优先排序：枚举数量降序
    const countA = a.enumCount || 0
    const countB = b.enumCount || 0
    if (countA !== countB) {
      return countB - countA
    }
    // 次要排序：ID升序
    return a.id - b.id
  })

  const merged = []
  const processedGroups = new Set()

  sortedData.forEach((row, index) => {
    // 只要有关联组key就合并（不要求是维度）
    if (row.relatedGroupKey) {
      const groupKey = row.relatedGroupKey

      // 如果这个组还没处理过
      if (!processedGroups.has(groupKey)) {
        processedGroups.add(groupKey)

        // 查找同组的所有字段（从排序后的数据中查找，不限制isDimension）
        const relatedFields = sortedData.filter(
          f => f.relatedGroupKey === groupKey
        ).sort((a, b) => a.id - b.id)

        if (relatedFields.length > 1) {
          // 为每个字段创建一行，但标记为合并组
          relatedFields.forEach((field, fieldIndex) => {
            // 创建displayRow，其中_relatedFields保存对tableData的引用
            const displayRow = {
              ...field,  // 复制所有字段（包括displayFieldCode）
              _isMerged: true,
              _isGroupMain: fieldIndex === 0, // 是否为组的主行
              _groupSize: relatedFields.length, // 组的大小
              _relatedFields: relatedFields.map(f => {
                // 返回tableData中的原始对象引用，而不是副本
                return tableData.value.find(t => t.id === f.id) || f
              })
            }

            if (fieldIndex === 0) {
              console.log('[mergeHomogeneousDimensions] 创建合并组主行:', {
                fieldCode: displayRow.fieldCode,
                displayFieldCode: displayRow.displayFieldCode,
                id: displayRow.id
              })
            }

            merged.push(displayRow)
          })
        } else {
          // 只有一个字段，不合并
          merged.push({ ...row, _isMerged: false })
        }
      } else {
        // 这个组已经处理过，跳过
        return
      }
    } else {
      // 没有关联组或不是维度，直接添加
      merged.push({ ...row, _isMerged: false })
    }
  })

  displayData.value = merged
  console.log('[mergeHomogeneousDimensions] displayData前3条:', displayData.value.slice(0, 3).map(r => ({
    id: r.id,
    fieldCode: r.fieldCode,
    displayFieldCode: r.displayFieldCode
  })))

  tableKey.value++ // 强制表格重新渲染
}

// 表格单元格合并方法
const handleSpanMethod = ({ row, column, rowIndex, columnIndex }) => {
  // 使用 column.label 来识别需要合并的列
  const mergeColumns = ['枚举数量', '字段类型', '维度名称', '维度配置']

  if (row._isMerged && mergeColumns.includes(column.label)) {
    if (row._isGroupMain) {
      // 主行，合并所有行
      return { rowspan: row._groupSize, colspan: 1 }
    } else {
      // 非主行，隐藏
      return { rowspan: 0, colspan: 0 }
    }
  }

  // 其他列不合并
  return { rowspan: 1, colspan: 1 }
}

onMounted(() => {
  loadAvailableDimensions()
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

.homogeneous-config {
  padding: 5px 0;
}

/* 修复合并单元格的边框显示问题 */
:deep(.el-table__body-wrapper) {
  /* 强制表格使用边框合并模式 */
}

:deep(.el-table__body tr td[rowspan]) {
  /* 合并的单元格不需要额外的下边框 */
  position: relative;
}

/* 移除合并单元格内部的伪元素边框 */
:deep(.el-table__body td::after) {
  display: none;
}

/* 必填字段为空时的红色边框提示 */
.required-field:deep(.el-input__wrapper) {
  box-shadow: 0 0 0 1px #f56c6c inset !important;
}

.required-field:deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #f56c6c inset !important;
}
</style>
