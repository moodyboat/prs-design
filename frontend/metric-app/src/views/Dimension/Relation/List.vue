<!--
<template>
  <div class="relation-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>维度关联关系管理</span>
          <div class="header-actions">
            <el-button @click="handleImportExport">
              <el-icon><Download /></el-icon>
              导入/导出
            </el-button>
            <el-button @click="handleTemplate">
              <el-icon><Collection /></el-icon>
              配置模板
            </el-button>
            <el-button @click="handleValidate" :loading="validating">
              <el-icon><CircleCheck /></el-icon>
              配置验证
            </el-button>
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon>
              新增关联
            </el-button>
          </div>
        </div>
      </template>

      <!-- 视图切换：表格视图 / 可视化视图 -->
      <div class="view-switch">
        <el-radio-group v-model="viewMode" size="small">
          <el-radio-button label="table">表格视图</el-radio-button>
          <el-radio-button label="visual">可视化视图</el-radio-button>
          <el-radio-button label="split">分屏视图</el-radio-button>
        </el-radio-group>
        <el-button v-if="viewMode !== 'table'" size="small" @click="refreshVisual">
          <el-icon><Refresh /></el-icon>
          刷新图表
        </el-button>
      </div>

      <!-- 分屏视图 -->
      <div v-if="viewMode === 'split'" class="split-view">
        <!-- 左侧：表格 -->
        <div class="split-left">
          <RelationTable
            :data="tableData"
            :loading="loading"
            @edit="handleEdit"
            @delete="handleDelete"
            @row-reorder="handleRowReorder"
          />
        </div>

        <!-- 右侧：实时SQL预览 -->
        <div class="split-right">
          <SqlPreview
            :relations="tableData"
            :test-data="previewResult"
            @test-execute="handleTestExecute"
          />
        </div>
      </div>

      <!-- 表格视图 -->
      <RelationTable
        v-else-if="viewMode === 'table'"
        :data="tableData"
        :loading="loading"
        @edit="handleEdit"
        @delete="handleDelete"
        @row-reorder="handleRowReorder"
      />

      <!-- 可视化视图 -->
      <div v-else-if="viewMode === 'visual'" class="visual-view">
        <RelationGraph
          :data="tableData"
          @node-click="handleNodeClick"
          @edge-click="handleEdgeClick"
        />
      </div>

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

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      @close="handleDialogClose"
    >
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="130px">
        <el-form-item label="事实表编码" prop="factTableCode">
          <el-input v-model="formData.factTableCode" placeholder="如：fact_balance" />
        </el-form-item>
        <el-form-item label="维度表编码" prop="dimTableCode">
          <el-input v-model="formData.dimTableCode" placeholder="如：dim_customer" />
        </el-form-item>
        <el-form-item label="JOIN类型" prop="joinType">
          <el-select v-model="formData.joinType" placeholder="请选择JOIN类型">
            <el-option label="LEFT JOIN" value="left" />
            <el-option label="INNER JOIN" value="inner" />
            <el-option label="CROSS JOIN" value="cross" />
          </el-select>
        </el-form-item>
        <el-form-item label="JOIN条件" prop="joinCondition">
          <el-input v-model="formData.joinCondition" type="textarea" :rows="3" placeholder="如：F.customer_no = D.customer_no" />
        </el-form-item>
        <el-form-item label="顺序" prop="joinOrder">
          <el-input-number v-model="formData.joinOrder" :min="1" :max="100" placeholder="请输入顺序" />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Download, Collection, CircleCheck, Plus, Refresh
} from '@element-plus/icons-vue'
import {
  listDimensionRelations, createDimensionRelation,
  updateDimensionRelation, deleteDimensionRelation
} from '@/api/dimensionRelation.js'
import { generateSpineSqlWithPreview } from '@/api/dimension-spine.js'
import Sortable from 'sortablejs'

// 数据
const tableData = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const viewMode = ref('table')
const validating = ref(false)
const previewResult = ref(null)

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('新增关联关系')
const submitting = ref(false)
const formRef = ref(null)

// 表单数据
const formData = ref({
  factTableCode: '',
  dimTableCode: '',
  joinType: 'left',
  joinCondition: '',
  joinOrder: 1
})

// 表单验证规则
const formRules = {
  factTableCode: [
    { required: true, message: '请输入事实表编码', trigger: 'blur' }
  ],
  dimTableCode: [
    { required: true, message: '请输入维度表编码', trigger: 'blur' }
  ],
  joinType: [
    { required: true, message: '请选择JOIN类型', trigger: 'change' }
  ],
  joinCondition: [
    { required: true, message: '请输入JOIN条件', trigger: 'blur' }
  ]
}

// 获取JOIN类型标签类型
const getJoinTypeTag = (type) => {
  const map = {
    left: '',
    inner: 'success',
    cross: 'warning'
  }
  return map[type] || ''
}

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const res = await listDimensionRelations({
      current: currentPage.value,
      size: pageSize.value
    })
    tableData.value = (res.records || []).sort((a, b) => a.joinOrder - b.joinOrder)
    total.value = res.total || 0
  } catch (error) {
    ElMessage.error('加载数据失败：' + (error.message || '未知错误'))
  } finally {
    loading.value = false
  }
}

// 新增
const handleAdd = () => {
  dialogTitle.value = '新增关联关系'
  formData.value = {
    factTableCode: '',
    dimTableCode: '',
    joinType: 'left',
    joinCondition: '',
    joinOrder: tableData.value.length + 1
  }
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row) => {
  dialogTitle.value = '编辑关联关系'
  formData.value = { ...row }
  dialogVisible.value = true
}

// 删除
const handleDelete = async (row) => {
  try {
    await deleteDimensionRelation(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    ElMessage.error('删除失败：' + (error.message || '未知错误'))
  }
}

// 提交表单
const handleSubmit = async () => {
  await formRef.value.validate()
  submitting.value = true
  try {
    if (formData.value.id) {
      await updateDimensionRelation(formData.value.id, formData.value)
      ElMessage.success('修改成功')
    } else {
      await createDimensionRelation(formData.value)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (error) {
    ElMessage.error('操作失败：' + (error.message || '未知错误'))
  } finally {
    submitting.value = false
  }
}

// 关闭对话框
const handleDialogClose = () => {
  formRef.value?.resetFields()
}

// 行拖拽排序
const handleRowReorder = (newOrder) => {
  tableData.value = newOrder.map((item, index) => ({
    ...item,
    joinOrder: index + 1
  }))
}

// 导入/导出配置
const handleImportExport = () => {
  ElMessageBox.confirm('选择操作', '提示', {
    distinguishCancelAndClose: true,
    confirmButtonText: '导出配置',
    cancelButtonText: '导入配置',
    type: 'info'
  }).then(() => {
    // 导出配置
    const config = JSON.stringify(tableData.value, null, 2)
    const blob = new Blob([config], { type: 'application/json' })
    const url = URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `dimension-relations-${Date.now()}.json`
    link.click()
    URL.revokeObjectURL(url)
    ElMessage.success('配置导出成功')
  }).catch((action) => {
    if (action === 'cancel') {
      // 导入配置
      const input = document.createElement('input')
      input.type = 'file'
      input.accept = '.json'
      input.onchange = async (e) => {
        const file = e.target.files[0]
        const reader = new FileReader()
        reader.onload = async (event) => {
          try {
            const config = JSON.parse(event.target.result)
            // 批量保存配置
            for (const item of config) {
              if (item.id) {
                await updateDimensionRelation(item.id, item)
              } else {
                await createDimensionRelation(item)
              }
            }
            ElMessage.success('配置导入成功')
            loadData()
          } catch (error) {
            ElMessage.error('配置导入失败：' + error.message)
          }
        }
        reader.readAsText(file)
      }
      input.click()
    }
  })
}

// 配置模板
const handleTemplate = () => {
  ElMessageBox.prompt('选择要应用的模板', '配置模板', {
    confirmButtonText: '应用',
    cancelButtonText: '取消',
    inputPlaceholder: '请选择模板',
    inputType: 'select',
    inputOptions: [
      { value: 'time-customer', label: '时间 × 客户' },
      { value: 'time-product', label: '时间 × 产品' },
      { value: 'time-region', label: '时间 × 地区' },
      { value: 'customer-product', label: '客户 × 产品' }
    ]
  }).then(({ value }) => {
    const templates = {
      'time-customer': [
        { factTableCode: 'fact_balance', dimTableCode: 'dim_date', joinType: 'left', joinCondition: 'F.data_date = D.data_date', joinOrder: 1 },
        { factTableCode: 'fact_balance', dimTableCode: 'dim_customer', joinType: 'left', joinCondition: 'F.customer_no = D.customer_no', joinOrder: 2 }
      ],
      'time-product': [
        { factTableCode: 'fact_sales', dimTableCode: 'dim_date', joinType: 'left', joinCondition: 'F.data_date = D.data_date', joinOrder: 1 },
        { factTableCode: 'fact_sales', dimTableCode: 'dim_product', joinType: 'left', joinCondition: 'F.product_code = D.product_code', joinOrder: 2 }
      ],
      'time-region': [
        { factTableCode: 'fact_balance', dimTableCode: 'dim_date', joinType: 'left', joinCondition: 'F.data_date = D.data_date', joinOrder: 1 },
        { factTableCode: 'fact_balance', dimTableCode: 'dim_region', joinType: 'left', joinCondition: 'F.region_code = D.region_code', joinOrder: 2 }
      ],
      'customer-product': [
        { factTableCode: 'fact_sales', dimTableCode: 'dim_customer', joinType: 'left', joinCondition: 'F.customer_no = D.customer_no', joinOrder: 1 },
        { factTableCode: 'fact_sales', dimTableCode: 'dim_product', joinType: 'left', joinCondition: 'F.product_code = D.product_code', joinOrder: 2 }
      ]
    }

    const template = templates[value]
    if (template) {
      ElMessageBox.confirm('应用模板将清空现有配置，确定继续吗？', '警告', {
        type: 'warning'
      }).then(async () => {
        try {
          // 删除现有配置
          for (const item of tableData.value) {
            await deleteDimensionRelation(item.id)
          }
          // 应用新模板
          for (const item of template) {
            await createDimensionRelation(item)
          }
          ElMessage.success('模板应用成功')
          loadData()
        } catch (error) {
          ElMessage.error('模板应用失败：' + error.message)
        }
      })
    }
  })
}

// 配置验证
const handleValidate = async () => {
  validating.value = true
  const errors = []

  try {
    // 1. 检查时间维度是否存在
    const hasDateDim = tableData.value.some(r => r.dimTableCode === 'dim_date')
    if (!hasDateDim) {
      errors.push('缺少时间维度（dim_date）')
    }

    // 2. 检查JOIN条件完整性
    tableData.value.forEach((r, index) => {
      if (!r.joinCondition || r.joinCondition.trim() === '') {
        errors.push(`第 ${index + 1} 行：JOIN条件为空`)
      }
      if (!r.joinCondition.includes('=') && r.joinType !== 'cross') {
        errors.push(`第 ${index + 1} 行：JOIN条件缺少等号`)
      }
    })

    // 3. 检查顺序连续性
    const orders = tableData.value.map(r => r.joinOrder).sort((a, b) => a - b)
    for (let i = 0; i < orders.length; i++) {
      if (orders[i] !== i + 1) {
        errors.push('JOIN顺序不连续，请重新排序')
        break
      }
    }

    // 4. 检测孤立表
    const allTables = new Set([
      ...tableData.value.map(r => r.factTableCode),
      ...tableData.value.map(r => r.dimTableCode)
    ])
    const connectedTables = new Set()
    tableData.value.forEach(r => {
      connectedTables.add(r.factTableCode)
      connectedTables.add(r.dimTableCode)
    })
    const isolated = [...allTables].filter(t => !connectedTables.has(t))
    if (isolated.length > 0) {
      errors.push(`发现孤立表：${isolated.join(', ')}`)
    }

    if (errors.length > 0) {
      ElMessageBox.alert(errors.join('<br>'), '配置验证失败', {
        dangerouslyUseHTMLString: true,
        type: 'error'
      })
    } else {
      ElMessage.success('配置验证通过')
    }
  } catch (error) {
    ElMessage.error('验证过程出错：' + error.message)
  } finally {
    validating.value = false
  }
}

// 测试执行SQL
const handleTestExecute = async () => {
  try {
    const dimensionCodes = tableData.value
      .filter(r => r.dimTableCode.startsWith('dim_'))
      .map(r => r.dimTableCode + '.' + (r.dimTableCode === 'dim_date' ? 'data_date' : 'code'))

    const result = await generateSpineSqlWithPreview({
      dimensionCodes,
      filters: {},
      previewRows: 10
    })

    previewResult.value = result
    ElMessage.success('SQL执行成功')
  } catch (error) {
    ElMessage.error('SQL执行失败：' + error.message)
    previewResult.value = { error: error.message }
  }
}

// 刷新可视化视图
const refreshVisual = () => {
  loadData()
}

// 节点点击事件（可视化视图）
const handleNodeClick = (node) => {
  console.log('Node clicked:', node)
}

// 边点击事件（可视化视图）
const handleEdgeClick = (edge) => {
  console.log('Edge clicked:', edge)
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

onMounted(() => {
  loadData()
})

// ============ 子组件：RelationTable ============
const RelationTable = {
  name: 'RelationTable',
  props: ['data', 'loading'],
  emits: ['edit', 'delete', 'row-reorder'],
  template: `
    <el-table
      :data="data"
      v-loading="loading"
      border
      row-key="id"
      :row-class-name="tableRowClassName"
    >
      <el-table-column type="index" width="50" label="序号" />
      <el-table-column prop="factTableCode" label="事实表编码" width="150" />
      <el-table-column prop="dimTableCode" label="维度表编码" width="150" />
      <el-table-column prop="joinType" label="JOIN类型" width="120">
        <template #default="{ row }">
          <el-tag :type="getJoinTypeTag(row.joinType)">{{ row.joinType?.toUpperCase() }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="joinCondition" label="JOIN条件" min-width="250" />
      <el-table-column prop="joinOrder" label="顺序" width="80" align="center" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <div class="operation-buttons">
            <el-button link type="primary" @click="$emit('edit', row)">编辑</el-button>
            <el-popconfirm
              title="确定删除该关联关系吗？"
              @confirm="$emit('delete', row)"
            >
              <template #reference>
                <el-button link type="danger">删除</el-button>
              </template>
            </el-popconfirm>
          </div>
        </template>
      </el-table-column>
    </el-table>
  `,
  methods: {
    getJoinTypeTag(type) {
      const map = { left: '', inner: 'success', cross: 'warning' }
      return map[type] || ''
    },
    tableRowClassName({ rowIndex }) {
      return `drag-row row-${rowIndex}`
    }
  },
  mounted() {
    // 添加拖拽功能
    this.$nextTick(() => {
      const table = this.$el.querySelector('.el-table__body-wrapper tbody')
      if (table) {
        Sortable.create(table, {
          handle: '.drag-row',
          animation: 150,
          onEnd: (evt) => {
            const { oldIndex, newIndex } = evt
            if (oldIndex !== newIndex) {
              const newData = [...this.data]
              const [removed] = newData.splice(oldIndex, 1)
              newData.splice(newIndex, 0, removed)
              this.$emit('row-reorder', newData)
            }
          }
        })
      }
    })
  }
}

// ============ 子组件：SqlPreview ============
const SqlPreview = {
  name: 'SqlPreview',
  props: ['relations', 'testData'],
  emits: ['test-execute'],
  template: `
    <div class="sql-preview">
      <div class="preview-header">
        <span>实时SQL预览</span>
        <el-button size="small" @click="$emit('test-execute')" :loading="testData?.loading">
          <el-icon><VideoPlay /></el-icon>
          测试执行
        </el-button>
      </div>
      <div class="sql-content">
        <pre class="sql-code">{{ generatedSql }}</pre>
      </div>
      <div v-if="testData?.data" class="test-result">
        <h4>执行结果（前{{ testData.data.length }}条）</h4>
        <el-table :data="testData.data" border max-height="200" size="small">
          <el-table-column
            v-for="col in testData.columns"
            :key="col"
            :prop="col"
            :label="col"
          />
        </el-table>
      </div>
      <div v-if="testData?.error" class="error-message">
        <el-alert type="error" :title="testData.error" :closable="false" />
      </div>
    </div>
  `,
  computed: {
    generatedSql() {
      if (!this.relations || this.relations.length === 0) {
        return '-- 暂无关联配置'
      }
      const sorted = [...this.relations].sort((a, b) => a.joinOrder - b.joinOrder)
      let sql = '-- 维度脊柱SQL预览\nSELECT DISTINCT\n'
      const dims = sorted.map(r => `  ${r.dimTableCode}.*`).join(',\n')
      sql += dims + '\nFROM\n'
      sorted.forEach((r, i) => {
        if (i === 0) {
          sql += `  ${r.factTableCode} F\n`
        }
        sql += `  ${r.joinType.toUpperCase()} JOIN ${r.dimTableCode} D${i} ON ${r.joinCondition}\n`
      })
      return sql
    }
  }
}

// ============ 子组件：RelationGraph ============
const RelationGraph = {
  name: 'RelationGraph',
  props: ['data'],
  emits: ['node-click', 'edge-click'],
  template: `
    <div class="relation-graph" ref="graphContainer">
      <div class="graph-placeholder">
        <el-icon size="64"><Connection /></el-icon>
        <p>可视化关系图需要安装 @antv/g6</p>
        <p>npm install @antv/g6</p>
        <el-button @click="installG6" type="primary">安装说明</el-button>
      </div>
    </div>
  `,
  methods: {
    installG6() {
      ElMessageBox.alert(
        '运行以下命令安装：\nnpm install @antv/g6\n\n然后在组件中导入使用',
        '安装 @antv/g6',
        { type: 'info' }
      )
    }
  }
}
</script>

<style scoped>
.relation-list {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.view-switch {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  padding: 10px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

/* 分屏视图 */
.split-view {
  display: flex;
  gap: 15px;
  min-height: 500px;
}

.split-left,
.split-right {
  flex: 1;
  overflow: hidden;
}

/* 拖拽行样式 */
:deep(.drag-row) {
  cursor: move;
}

:deep(.drag-row:hover) {
  background-color: #f5f7fa;
}

/* 可视化视图 */
.visual-view {
  min-height: 500px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  padding: 20px;
}

.relation-graph {
  width: 100%;
  height: 100%;
  min-height: 450px;
}

.graph-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #909399;
}

.graph-placeholder p {
  margin: 10px 0;
}

/* SQL预览 */
.sql-preview {
  display: flex;
  flex-direction: column;
  height: 100%;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  overflow: hidden;
}

.preview-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 15px;
  background-color: #f5f7fa;
  border-bottom: 1px solid #dcdfe6;
  font-weight: 500;
}

.sql-content {
  flex: 1;
  overflow: auto;
  padding: 15px;
  background-color: #fafafa;
}

.sql-code {
  margin: 0;
  font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', monospace;
  font-size: 13px;
  line-height: 1.6;
  color: #303133;
  white-space: pre-wrap;
  word-wrap: break-word;
}

.test-result {
  padding: 15px;
  border-top: 1px solid #dcdfe6;
}

.test-result h4 {
  margin: 0 0 10px 0;
  font-size: 14px;
  color: #606266;
}

.error-message {
  padding: 15px;
  border-top: 1px solid #dcdfe6;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
-->
