<template>
  <div class="dim-table-list">
    <el-card>
      <template #header>
        <el-tabs v-model="activeTab" class="dimension-tabs">
          <el-tab-pane label="维度表管理" name="table">
            <!-- 维度表管理内容 -->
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

      <!-- 维度列表查询内容 -->
      <div v-show="activeTab === 'query'">
        <div class="query-container">
          <!-- 统计信息 -->
          <div class="stats-section">
            <el-row :gutter="20">
              <el-col :span="6">
                <el-card class="stat-card">
                  <div class="stat-content">
                    <div class="stat-value">{{ dimensionListStats.tableCount }}</div>
                    <div class="stat-label">维度表数量</div>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card class="stat-card">
                  <div class="stat-content">
                    <div class="stat-value">{{ dimensionListStats.totalDimensionCount }}</div>
                    <div class="stat-label">维度总数</div>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card class="stat-card">
                  <div class="stat-content">
                    <div class="stat-value">{{ dimensionListStats.totalAttributeCount }}</div>
                    <div class="stat-label">属性总数</div>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card class="stat-card">
                  <el-button type="primary" @click="loadDimensionList" :loading="queryLoading">
                    <el-icon><Refresh /></el-icon>
                    刷新数据
                  </el-button>
                </el-card>
              </el-col>
            </el-row>
          </div>

          <!-- 主内容区：左右分栏 -->
          <div class="dimension-query-content">
            <!-- 左侧：维度列表 -->
            <div class="dimension-sidebar">
              <div class="sidebar-header">
                <h4>维度列表</h4>
                <el-input
                  v-model="dimensionSearch"
                  placeholder="搜索维度..."
                  clearable
                  size="small"
                  style="margin-top: 10px"
                >
                  <template #prefix>
                    <el-icon><Search /></el-icon>
                  </template>
                </el-input>
                <div class="sidebar-actions" style="margin-top: 10px">
                  <el-button
                    type="primary"
                    size="small"
                    :disabled="selectedDimensions.length === 0"
                    @click="generateDimensionSpine"
                    :loading="generatingSpine"
                  >
                    <el-icon><Operation /></el-icon>
                    生成维度脊柱 ({{ selectedDimensions.length }})
                  </el-button>
                  <el-button size="small" @click="clearSelection">
                    清空选择
                  </el-button>
                </div>
              </div>
              <div class="dimension-list-items">
                <div
                  v-for="dimension in filteredDimensions"
                  :key="dimension.id"
                  :class="['dimension-item', { active: selectedDimension?.id === dimension.id }]"
                >
                  <el-checkbox
                    :model-value="isDimensionSelected(dimension)"
                    @change="toggleDimensionSelection(dimension, $event)"
                    class="dimension-checkbox"
                  />
                  <div class="dimension-item-main" @click="selectDimension(dimension)">
                    <el-icon class="dimension-icon"><Grid /></el-icon>
                    <span class="dimension-name">{{ dimension.dimensionName || dimension.fieldComment }}</span>
                    <el-tag size="small" type="success" style="margin-left: auto">{{ dimension.tableCode }}</el-tag>
                  </div>
                </div>
                <el-empty v-if="filteredDimensions.length === 0" description="暂无维度" :image-size="80" />
              </div>
            </div>

            <!-- 右侧：SQL预览和查询结果 -->
            <div class="dimension-detail-panel">
              <el-empty v-if="!selectedDimension && !isSpineMode" description="请选择左侧维度查看详情" :image-size="120" />

              <div v-else class="dimension-detail-content">
                <!-- SQL预览区 -->
                <div class="sql-preview-section">
                  <div class="section-header">
                    <h4>SQL预览</h4>
                    <el-button-group>
                      <el-button size="small" @click="copySql">
                        <el-icon><DocumentCopy /></el-icon>
                        复制
                      </el-button>
                      <el-button size="small" type="primary" @click="executeSql" :loading="executingSql">
                        <el-icon><VideoPlay /></el-icon>
                        执行查询
                      </el-button>
                    </el-button-group>
                  </div>
                  <div class="sql-preview-content">
                    <el-input
                      type="textarea"
                      :model-value="currentSql"
                      :rows="8"
                      readonly
                      placeholder="点击维度后显示SQL预览..."
                    />
                  </div>
                </div>

                <!-- SQL查询结果 -->
                <div class="sql-result-section">
                  <div class="section-header">
                    <h4>查询结果</h4>
                    <el-tag v-if="queryResult.length > 0" type="info" size="small">
                      共 {{ queryResult.length }} 条记录
                    </el-tag>
                  </div>
                  <div class="sql-result-content">
                    <el-table
                      :data="queryResult"
                      border
                      stripe
                      size="small"
                      max-height="400"
                      v-loading="executingSql"
                    >
                      <el-table-column
                        v-for="(column, index) in queryResultColumns"
                        :key="index"
                        :prop="column"
                        :label="column"
                        min-width="120"
                        show-overflow-tooltip
                      />
                      <el-empty v-if="queryResult.length === 0 && !executingSql" description='点击"执行查询"按钮查看结果' />
                    </el-table>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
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
import { ref, onMounted, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { Refresh, Grid, List, Search, DocumentCopy, VideoPlay, Operation } from '@element-plus/icons-vue'
import { listDimTables, createDimTable, updateDimTable, deleteDimTable, previewDimTable, getDimensionList, generateDimensionSql, executeDimensionQuery, generateDimensionSpineSql } from '@/api/dimension.js'
import UniversalTableForm from '@/components/UniversalTableForm/index.vue'

const router = useRouter()

// 页签状态
const activeTab = ref('table')

// 维度列表查询相关
const dimensionList = ref([])
const queryLoading = ref(false)
const dimensionSearch = ref('')
const selectedDimension = ref(null)
const selectedDimensions = ref([]) // 多选维度列表
const currentSql = ref('')
const spineTableCode = ref('') // 维度脊柱的主tableCode（用于获取数据源配置）
const isSpineMode = ref(false) // 标识当前是否是脊柱SQL模式
const queryResult = ref([])
const queryResultColumns = ref([])
const executingSql = ref(false)
const generatingSpine = ref(false)

// 扁平化的维度列表（用于左侧显示）
const flatDimensions = computed(() => {
  const result = []
  let idCounter = 1

  for (const table of dimensionList.value) {
    if (table.dimensions && table.dimensions.length > 0) {
      for (const dimension of table.dimensions) {
        result.push({
          id: `dim-${idCounter++}`,
          ...dimension,
          tableCode: table.tableCode,
          tableName: table.tableName,
          tableComment: table.tableComment
        })
      }
    }
  }

  return result
})

// 筛选后的维度列表
const filteredDimensions = computed(() => {
  let result = flatDimensions.value

  if (dimensionSearch.value) {
    const searchLower = dimensionSearch.value.toLowerCase()
    result = result.filter(dim =>
      (dim.dimensionName && dim.dimensionName.toLowerCase().includes(searchLower)) ||
      (dim.fieldComment && dim.fieldComment.toLowerCase().includes(searchLower)) ||
      (dim.tableCode && dim.tableCode.toLowerCase().includes(searchLower))
    )
  }

  return result
})

// 将按表分组的维度列表转换为树形结构
const dimensionTreeData = computed(() => {
  const result = []
  let idCounter = 1

  // 用于记录已经处理过的表的属性
  const processedTableAttributes = new Set()

  for (const table of dimensionList.value) {
    // 处理维度（作为父节点）
    if (table.dimensions && table.dimensions.length > 0) {
      for (let i = 0; i < table.dimensions.length; i++) {
        const dimension = table.dimensions[i]
        const isFirstDimension = i === 0

        const dimensionNode = {
          id: `dimension-${idCounter++}`,
          isDimension: true,
          hasChildren: true, // 标记有子节点
          fieldName: dimension.dimensionName || dimension.fieldComment,
          fieldCode: dimension.fieldCode,
          columnName: dimension.columnName,
          tableCode: table.tableCode,
          tableName: table.tableName,
          tableComment: table.tableComment,
          dimensionName: dimension.dimensionName,
          fieldComment: dimension.fieldComment,
          fieldType: dimension.fieldType,
          enumCount: dimension.enumCount,
          children: []
        }

        // 只在第一个维度下添加属性（避免重复）
        if (isFirstDimension && table.attributes && table.attributes.length > 0) {
          for (const attribute of table.attributes) {
            const attributeNode = {
              id: `attribute-${idCounter++}`,
              isDimension: false,
              fieldName: attribute.fieldComment || attribute.fieldCode,
              fieldCode: attribute.fieldCode,
              columnName: attribute.columnName,
              tableCode: table.tableCode,
              tableName: table.tableName,
              tableComment: table.tableComment,
              dimensionName: null,
              fieldComment: attribute.fieldComment,
              fieldType: attribute.fieldType,
              enumCount: attribute.enumCount
            }
            dimensionNode.children.push(attributeNode)
          }
          processedTableAttributes.add(table.tableCode)
        }

        result.push(dimensionNode)
      }
    }

    // 如果某个表只有属性没有维度，也要显示
    if ((!table.dimensions || table.dimensions.length === 0) &&
        (table.attributes && table.attributes.length > 0)) {
      for (const attribute of table.attributes) {
        result.push({
          id: `attribute-only-${idCounter++}`,
          isDimension: false,
          hasChildren: false,
          fieldName: attribute.fieldComment || attribute.fieldCode,
          fieldCode: attribute.fieldCode,
          columnName: attribute.columnName,
          tableCode: table.tableCode,
          tableName: table.tableName,
          tableComment: table.tableComment,
          dimensionName: null,
          fieldComment: attribute.fieldComment,
          fieldType: attribute.fieldType,
          enumCount: attribute.enumCount
        })
      }
    }
  }

  return result
})

// 筛选后的树形数据
const filteredDimensionTree = computed(() => {
  let result = dimensionTreeData.value

  // 按表名称筛选
  if (queryFilterForm.value.tableName) {
    const searchLower = queryFilterForm.value.tableName.toLowerCase()
    result = result.filter(node => {
      const tableMatch = (node.tableName && node.tableName.toLowerCase().includes(searchLower)) ||
                       (node.tableComment && node.tableComment.toLowerCase().includes(searchLower))
      return tableMatch
    })
  }

  return result
})

// 展开行控制
const expandedRows = ref([])

const handleExpandChange = (row, expandedRows) => {
  // 可以在这里添加展开逻辑
}

// 移除旧的 flatDimensionFields 和 filteredDimensionFields

const dimensionListStats = computed(() => {
  const tableCount = dimensionList.value.length
  const totalDimensionCount = dimensionList.value.reduce((sum, table) => sum + (table.dimensionCount || 0), 0)
  const totalAttributeCount = dimensionList.value.reduce((sum, table) => sum + (table.attributeCount || 0), 0)

  return {
    tableCount,
    totalDimensionCount,
    totalAttributeCount
  }
})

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

// 加载维度列表
const loadDimensionList = async () => {
  queryLoading.value = true
  try {
    const res = await getDimensionList()
    dimensionList.value = res || []
  } catch (error) {
    ElMessage.error('加载维度列表失败：' + (error.message || '未知错误'))
  } finally {
    queryLoading.value = false
  }
}

// 选择维度
const selectDimension = async (dimension) => {
  // 如果当前是脊柱模式，退出脊柱模式
  if (isSpineMode.value) {
    isSpineMode.value = false
    spineTableCode.value = ''
    ElMessage.info('已退出脊柱模式，切换到单维度查询')
  }

  selectedDimension.value = dimension

  // 调用后端API生成SQL预览，而不是前端硬编码
  await generateSqlPreview(dimension)
  queryResult.value = []
  queryResultColumns.value = []
}

// 判断维度是否被选中
const isDimensionSelected = (dimension) => {
  return selectedDimensions.value.some(d => d.id === dimension.id)
}

// 切换维度选择状态
const toggleDimensionSelection = (dimension, checked) => {
  console.log('toggleDimensionSelection调用:', {
    dimensionId: dimension.id,
    dimensionName: dimension.dimensionName,
    checked: checked,
    dimensionTableCode: dimension.tableCode
  })

  if (checked) {
    // 选中时，添加维度及其所有属性
    const tableWithAttributes = dimensionList.value.find(t => t.tableCode === dimension.tableCode)
    console.log('查找对应的表:', tableWithAttributes ? tableWithAttributes.tableCode : '未找到')

    if (tableWithAttributes && tableWithAttributes.attributes && tableWithAttributes.attributes.length > 0) {
      // 添加维度
      selectedDimensions.value.push(dimension)
      console.log('添加维度到selectedDimensions')

      // 添加该维度的所有属性
      tableWithAttributes.attributes.forEach(attr => {
        selectedDimensions.value.push({
          id: `attr-${dimension.id}-${attr.fieldCode}`,
          ...attr,
          tableCode: tableWithAttributes.tableCode,
          tableName: tableWithAttributes.tableName,
          tableComment: tableWithAttributes.tableComment,
          isAttribute: true,
          parentDimensionId: dimension.id
        })
      })
      console.log('添加属性后，selectedDimensions总数:', selectedDimensions.value.length)

      ElMessage.success(`已选择维度"${dimension.dimensionName || dimension.fieldComment}"及其${tableWithAttributes.attributes.length}个属性`)
    } else {
      selectedDimensions.value.push(dimension)
      console.log('表无属性，直接添加维度。selectedDimensions总数:', selectedDimensions.value.length)
    }
  } else {
    // 取消选中时，移除维度及其所有属性
    const beforeCount = selectedDimensions.value.length
    selectedDimensions.value = selectedDimensions.value.filter(d => {
      // 保留不属于该维度的项
      if (d.id !== dimension.id && d.parentDimensionId !== dimension.id) {
        return true
      }
      return false
    })
    console.log('取消选择，从', beforeCount, '减少到', selectedDimensions.value.length)
  }

  console.log('最终selectedDimensions:', selectedDimensions.value.length)
}

// 清空选择
const clearSelection = () => {
  selectedDimensions.value = []
  ElMessage.info('已清空所有选择')
}

// 生成维度脊柱
const generateDimensionSpine = async () => {
  console.log('开始生成维度脊柱...')
  console.log('selectedDimensions.value.length:', selectedDimensions.value.length)

  if (selectedDimensions.value.length === 0) {
    ElMessage.warning('请先选择至少一个维度')
    return
  }

  generatingSpine.value = true
  try {
    // 提取选中的维度（用于检查）
    const selectedDimensionsOnly = selectedDimensions.value.filter(d => !d.isAttribute)
    console.log('筛选后的维度（不含属性）:', selectedDimensionsOnly.length)

    if (selectedDimensionsOnly.length === 0) {
      ElMessage.warning('请至少选择一个维度（不能只选择属性）')
      return
    }

    // 调用后端API生成维度脊柱SQL（包含维度和所有属性）
    const dimensionFields = selectedDimensions.value.map(d => ({
      tableCode: d.tableCode,
      columnName: d.columnName,
      dimensionName: d.dimensionName || d.fieldComment || d.columnName
    }))

    console.log('调用API生成脊柱SQL，包含维度和属性，总字段数:', dimensionFields.length)

    const res = await generateDimensionSpineSql({ dimensionFields })
    console.log('API返回结果:', res)

    if (res && res.sql) {
      currentSql.value = res.sql
      console.log('脊柱SQL已生成并设置到currentSql:', res.sql.substring(0, 100))

      // 保存脊柱的主tableCode（第一个维度的tableCode）
      spineTableCode.value = selectedDimensionsOnly[0].tableCode

      // 标记为脊柱模式
      isSpineMode.value = true
      console.log('isSpineMode已设置为: true')

      // 不要设置selectedDimension，避免触发selectDimension方法重新生成单维度SQL

      ElMessage.success(`维度脊柱SQL已生成，包含${selectedDimensionsOnly.length}个维度和${dimensionFields.length - selectedDimensionsOnly.length}个属性`)
    } else {
      console.error('API返回失败，res:', res)
      ElMessage.error('生成维度脊柱SQL失败')
    }
  } catch (error) {
    console.error('生成维度脊柱异常:', error)
    ElMessage.error('生成维度脊柱失败：' + (error.message || '未知错误'))
  } finally {
    generatingSpine.value = false
  }
}

// 删除前端临时实现的generateSpineSqlPreview方法

const generateSqlPreview = async (dimension) => {
  try {
    const res = await generateDimensionSql({
      tableCode: dimension.tableCode,
      columnName: dimension.columnName,
      dimensionName: dimension.dimensionName
    })

    if (res && res.sql) {
      currentSql.value = res.sql
    } else {
      currentSql.value = 'SQL生成失败'
    }
  } catch (error) {
    console.error('生成SQL失败:', error)
    currentSql.value = 'SQL生成失败: ' + (error.message || '未知错误')
  }
}

// 复制SQL
const copySql = () => {
  navigator.clipboard.writeText(currentSql.value).then(() => {
    ElMessage.success('SQL已复制到剪贴板')
  }).catch(() => {
    ElMessage.error('复制失败')
  })
}

// 执行SQL查询
const executeSql = async () => {
  // 脊柱模式下只需要spineTableCode，单维度模式下需要selectedDimension
  if (isSpineMode.value && !spineTableCode.value) return
  if (!isSpineMode.value && !selectedDimension.value) return

  executingSql.value = true
  try {
    // 如果是脊柱SQL，使用spineTableCode；否则使用selectedDimension的tableCode
    const tableCode = spineTableCode.value || selectedDimension.value.tableCode

    console.log('执行查询 - SQL模式:', isSpineMode.value ? '脊柱SQL' : '单维度SQL')
    console.log('执行查询 - tableCode:', tableCode)
    console.log('执行查询 - SQL前100字符:', currentSql.value.substring(0, 100))

    // 调用后端API执行SQL查询
    const res = await executeDimensionQuery({
      sql: currentSql.value,
      tableCode: tableCode
    })

    if (res && res.data && res.data.length > 0) {
      queryResult.value = res.data
      queryResultColumns.value = Object.keys(res.data[0])
      ElMessage.success(`查询成功，共 ${res.data.length} 条记录`)
    } else {
      queryResult.value = []
      queryResultColumns.value = []
      ElMessage.warning('查询成功，但没有返回数据')
    }
  } catch (error) {
    queryResult.value = []
    queryResultColumns.value = []
    ElMessage.error('查询失败：' + (error.message || '未知错误'))
  } finally {
    executingSql.value = false
  }
}

// 监听页签切换，加载维度列表数据
const handleTabChange = (tabName) => {
  if (tabName === 'query' && dimensionList.value.length === 0) {
    loadDimensionList()
  }
}

// 监听activeTab变化
watch(activeTab, (newTab) => {
  handleTabChange(newTab)
})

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

/* 维度列表查询样式 */
.query-container {
  padding: 0;
}

.stats-section {
  margin-bottom: 20px;
}

.stat-card {
  text-align: center;
}

.stat-content {
  padding: 10px;
}

.stat-value {
  font-size: 32px;
  font-weight: bold;
  color: #409eff;
  margin-bottom: 10px;
}

.stat-label {
  font-size: 14px;
  color: #606266;
}

.dimension-query-content {
  display: flex;
  gap: 20px;
  height: 600px;
}

.dimension-sidebar {
  width: 280px;
  flex-shrink: 0;
  border-right: 1px solid #dcdfe6;
  padding-right: 20px;
}

.sidebar-header {
  margin-bottom: 15px;
}

.sidebar-header h4 {
  margin: 0 0 10px 0;
  font-size: 16px;
  color: #303133;
}

.sidebar-actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.dimension-list-items {
  height: calc(100% - 140px);
  overflow-y: auto;
}

.dimension-item {
  display: flex;
  align-items: center;
  padding: 10px 12px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  margin-bottom: 8px;
  cursor: pointer;
  transition: all 0.3s;
  gap: 8px;
}

.dimension-item:hover {
  border-color: #409eff;
  background-color: #f0f9ff;
}

.dimension-item.active {
  border-color: #409eff;
  background-color: #e6f7ff;
}

.dimension-checkbox {
  flex-shrink: 0;
  margin: 0;
}

.dimension-item-main {
  display: flex;
  align-items: center;
  flex: 1;
  gap: 8px;
  min-width: 0;
}

.dimension-icon {
  color: #67c23a;
  flex-shrink: 0;
  font-size: 18px;
}

.dimension-name {
  font-weight: 500;
  color: #303133;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.dimension-item-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.enum-count {
  font-size: 12px;
  color: #909399;
}

.dimension-detail-panel {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.dimension-detail-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.sql-preview-section,
.sql-result-section {
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  padding: 15px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.section-header h4 {
  margin: 0;
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.sql-preview-content {
  margin-top: 0;
}

.sql-result-content {
  flex: 1;
}

:deep(.el-empty) {
  padding: 60px 0;
}

:deep(.el-empty__description) {
  margin-top: 20px;
  color: #909399;
  font-size: 14px;
}
</style>
