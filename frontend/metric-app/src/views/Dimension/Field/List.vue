<template>
  <div class="dim-field-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>维度字段管理 - {{ route.query.tableName || route.query.tableCode }}</span>
          <div>
            <el-button @click="handleBack">返回</el-button>
            <el-button type="primary" @click="handleAdd">新增字段</el-button>
            <el-button
              type="success"
              @click="handleBatchSetDimension"
              :disabled="!hasSelectedRows"
            >
              批量设为维度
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
            {{ dim.fieldComment || dim.fieldCode }}
          </el-tag>
          <div style="margin-top: 8px; font-size: 12px; color: #666">
            ✓ 这些维度来自同一张表，生成维度脊柱时只会CROSS JOIN一次，不会重复取表
          </div>
        </div>
      </el-alert>

      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column type="selection" width="55" />
        <el-table-column label="序号" width="70" align="center">
          <template #default="{ $index }">
            {{ $index + 1 }}
          </template>
        </el-table-column>
        <el-table-column prop="fieldCode" label="字段编码" width="150" />
        <el-table-column prop="columnName" label="列名" width="150" />
        <el-table-column prop="fieldComment" label="列中文名" min-width="150" show-overflow-tooltip />
        <el-table-column prop="fieldType" label="字段类型" width="100" />
        <el-table-column label="是否为维度" width="100" align="center">
          <template #default="{ row }">
            <el-switch
              v-model="row.isDimension"
              :active-value="1"
              :inactive-value="0"
              @change="handleToggleDimension(row)"
            />
          </template>
        </el-table-column>
        <el-table-column label="主键" width="80">
          <template #default="{ row }">
            <el-tag v-if="row.isPrimaryKey === 1" type="success">是</el-tag>
            <el-tag v-else type="info">否</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <div class="operation-buttons">
              <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
              <el-popconfirm
                title="确定删除该字段吗？"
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
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      @close="handleDialogClose"
    >
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="120px">
        <el-form-item label="字段编码" prop="fieldCode">
          <el-input v-model="formData.fieldCode" placeholder="如：customer_no" />
        </el-form-item>
        <el-form-item label="列名" prop="columnName">
          <el-input v-model="formData.columnName" placeholder="如：customer_no" />
        </el-form-item>
        <el-form-item label="字段别名" prop="fieldAlias">
          <el-input v-model="formData.fieldAlias" placeholder="如：客户编号" />
        </el-form-item>
        <el-form-item label="字段类型" prop="fieldType">
          <el-select v-model="formData.fieldType" placeholder="请选择字段类型">
            <el-option label="VARCHAR" value="VARCHAR" />
            <el-option label="INT" value="INT" />
            <el-option label="BIGINT" value="BIGINT" />
            <el-option label="DECIMAL" value="DECIMAL" />
            <el-option label="DATE" value="DATE" />
            <el-option label="DATETIME" value="DATETIME" />
            <el-option label="TEXT" value="TEXT" />
          </el-select>
        </el-form-item>
        <el-form-item label="是否主键">
          <el-switch v-model="formData.isPrimaryKey" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="是否为维度">
          <el-switch v-model="formData.isDimension" :active-value="1" :inactive-value="0" />
          <div style="font-size: 12px; color: #999; margin-top: 5px">
            标记为维度后，该字段可用于构建基础指标和生成维度脊柱
          </div>
        </el-form-item>
        <el-form-item label="表中文名" prop="fieldComment">
          <el-input v-model="formData.fieldComment" type="textarea" :rows="3" placeholder="请输入表中文名" />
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
import { ElMessage } from 'element-plus'
import { useRoute, useRouter } from 'vue-router'
import { listDimFields, createDimField, updateDimField, deleteDimField } from '@/api/dimField.js'

const route = useRoute()
const router = useRouter()

// 数据
const tableData = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('新增字段')
const submitting = ref(false)
const formRef = ref(null)

// 表单数据
const formData = ref({
  tableCode: route.query.tableCode || '',
  fieldCode: '',
  columnName: '',
  fieldAlias: '',
  fieldType: 'VARCHAR',
  isPrimaryKey: 0,
  isDimension: 0,
  fieldComment: ''
})

// 表单验证规则
const formRules = {
  fieldCode: [
    { required: true, message: '请输入字段编码', trigger: 'blur' },
    { pattern: /^[a-z][a-z0-9_]*$/, message: '字段编码只能包含小写字母、数字和下划线', trigger: 'blur' }
  ],
  columnName: [
    { required: true, message: '请输入列名', trigger: 'blur' }
  ],
  fieldType: [
    { required: true, message: '请选择字段类型', trigger: 'change' }
  ]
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
    tableData.value = res.records || []
    total.value = res.total || 0
  } catch (error) {
    ElMessage.error('加载数据失败：' + (error.message || '未知错误'))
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
  dialogTitle.value = '新增字段'
  formData.value = {
    tableCode: route.query.tableCode || '',
    fieldCode: '',
    columnName: '',
    fieldAlias: '',
    fieldType: 'VARCHAR',
    isPrimaryKey: 0,
    isDimension: 0,
    fieldComment: ''
  }
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row) => {
  dialogTitle.value = '编辑字段'
  formData.value = { ...row }
  dialogVisible.value = true
}

// 删除
const handleDelete = async (row) => {
  try {
    await deleteDimField(row.id)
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
      await updateDimField(formData.value.id, formData.value)
      ElMessage.success('修改成功')
    } else {
      await createDimField(formData.value)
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

// 计算属性：是否有选中的行
const hasSelectedRows = computed(() => {
  // TODO: 实现行选择逻辑
  return false
})

// 切换维度状态
const handleToggleDimension = async (row) => {
  try {
    await updateDimField(row.id, {
      ...row,
      isDimension: row.isDimension
    })
    ElMessage.success(row.isDimension === 1 ? '已标记为维度' : '已取消维度标记')
    loadData() // 重新加载数据以更新关联维度提示
  } catch (error) {
    ElMessage.error('操作失败：' + (error.message || '未知错误'))
    // 回滚状态
    row.isDimension = row.isDimension === 1 ? 0 : 1
  }
}

// 批量设为维度
const handleBatchSetDimension = async () => {
  // TODO: 实现批量设置逻辑
  ElMessage.info('批量设置功能开发中...')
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
</style>
