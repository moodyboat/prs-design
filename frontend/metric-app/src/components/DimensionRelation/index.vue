<template>
  <div class="dimension-relation-embedded">
    <!-- 工具栏 -->
    <div class="toolbar">
      <div class="toolbar-left">
        <el-button-group>
          <el-button :type="viewMode === 'table' ? 'primary' : ''" @click="viewMode = 'table'">
            <el-icon><List /></el-icon>
            表格视图
          </el-button>
          <el-button :type="viewMode === 'visual' ? 'primary' : ''" @click="viewMode = 'visual'">
            <el-icon><Connection /></el-icon>
            可视化视图
          </el-button>
        </el-button-group>
      </div>
      <div class="toolbar-right">
        <el-button @click="handleValidate" :loading="validating">
          <el-icon><CircleCheck /></el-icon>
          验证配置
        </el-button>
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          新增关系
        </el-button>
      </div>
    </div>

    <!-- 表格视图 -->
    <div v-if="viewMode === 'table'" class="table-view">
      <el-table
        :data="tableData"
        v-loading="loading"
        border
        row-key="id"
        style="width: 100%"
      >
        <el-table-column type="index" width="60" label="序号" align="center" />
        <el-table-column prop="factTableCode" label="事实表" min-width="150" show-overflow-tooltip />
        <el-table-column prop="dimTableCode" label="维度表" min-width="150" show-overflow-tooltip />
        <el-table-column prop="joinType" label="JOIN类型" width="120" align="center">
          <template #default="{ row }">
            <el-tag :type="getJoinTypeTag(row.joinType)">
              {{ row.joinType?.toUpperCase() }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="joinCondition" label="JOIN条件" min-width="300" show-overflow-tooltip />
        <el-table-column prop="joinOrder" label="顺序" width="80" align="center" />
        <el-table-column label="操作" width="180" fixed="right" align="center">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-popconfirm
              title="确定删除该关联关系吗？"
              @confirm="handleDelete(row)"
            >
              <template #reference>
                <el-button link type="danger">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 可视化视图 -->
    <div v-else-if="viewMode === 'visual'" class="visual-view">
      <el-empty description="可视化视图需要安装 @antv/g6 组件">
        <el-button type="primary">安装说明</el-button>
      </el-empty>
    </div>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      @close="handleDialogClose"
    >
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="120px">
        <el-form-item label="事实表编码" prop="factTableCode">
          <el-select
            v-model="formData.factTableCode"
            placeholder="请选择事实表"
            filterable
            style="width: 100%"
          >
            <el-option
              v-for="table in factTables"
              :key="table.tableCode"
              :label="`${table.tableCode} (${table.tableComment || table.tableName})`"
              :value="table.tableCode"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="维度表编码" prop="dimTableCode">
          <el-select
            v-model="formData.dimTableCode"
            placeholder="请选择维度表"
            filterable
            style="width: 100%"
          >
            <el-option
              v-for="table in dimTables"
              :key="table.tableCode"
              :label="`${table.tableCode} (${table.tableComment || table.tableName})`"
              :value="table.tableCode"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="JOIN类型" prop="joinType">
          <el-select v-model="formData.joinType" placeholder="请选择JOIN类型" style="width: 100%">
            <el-option label="LEFT JOIN" value="left" />
            <el-option label="INNER JOIN" value="inner" />
            <el-option label="CROSS JOIN" value="cross" />
          </el-select>
        </el-form-item>
        <el-form-item label="JOIN条件" prop="joinCondition">
          <el-input
            v-model="formData.joinCondition"
            type="textarea"
            :rows="3"
            placeholder="如：F.customer_no = D.customer_no"
          />
        </el-form-item>
        <el-form-item label="顺序" prop="joinOrder">
          <el-input-number
            v-model="formData.joinOrder"
            :min="1"
            :max="100"
            placeholder="请输入顺序"
            style="width: 100%"
          />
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
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { List, Connection, CircleCheck, Plus } from '@element-plus/icons-vue'
import {
  listDimensionRelations,
  createDimensionRelation,
  updateDimensionRelation,
  deleteDimensionRelation
} from '@/api/dimensionRelation.js'
import { listFactTables } from '@/api/factTable.js'
import { listDimTables } from '@/api/dimension.js'

// 数据
const tableData = ref([])
const loading = ref(false)
const viewMode = ref('table')
const validating = ref(false)

// 事实表和维度表选项
const factTables = ref([])
const dimTables = ref([])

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
    { required: true, message: '请选择事实表', trigger: 'change' }
  ],
  dimTableCode: [
    { required: true, message: '请选择维度表', trigger: 'change' }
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

// 加载维度关系数据
const loadRelations = async () => {
  loading.value = true
  try {
    const res = await listDimensionRelations({
      current: 1,
      size: 100
    })
    tableData.value = (res.records || []).sort((a, b) => a.joinOrder - b.joinOrder)
  } catch (error) {
    ElMessage.error('加载数据失败：' + (error.message || '未知错误'))
  } finally {
    loading.value = false
  }
}

// 加载事实表和维度表选项
const loadTableOptions = async () => {
  try {
    const [factRes, dimRes] = await Promise.all([
      listFactTables({ current: 1, size: 1000 }),
      listDimTables({ current: 1, size: 1000 })
    ])
    factTables.value = factRes.records || []
    dimTables.value = dimRes.records || []
  } catch (error) {
    console.error('加载表选项失败:', error)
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
    loadRelations()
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
    loadRelations()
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

// 验证配置
const handleValidate = () => {
  const errors = []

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

  if (errors.length > 0) {
    ElMessage.error({
      message: errors.join('；'),
      duration: 5000
    })
  } else {
    ElMessage.success('配置验证通过')
  }
}

onMounted(() => {
  loadRelations()
  loadTableOptions()
})
</script>

<style scoped>
.dimension-relation-embedded {
  padding: 20px 0;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.toolbar-left,
.toolbar-right {
  display: flex;
  gap: 10px;
}

.table-view,
.visual-view {
  min-height: 400px;
}

.visual-view {
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  padding: 40px;
}
</style>
