<template>
  <div class="dim-table-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>维度表管理</span>
          <el-button type="primary" @click="handleAdd">新增维度表</el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column prop="tableCode" label="表编码" width="150" />
        <el-table-column prop="tableName" label="表名称" width="200" />
        <el-table-column prop="tableType" label="表类型" width="120">
          <template #default="{ row }">
            <el-tag v-if="row.tableType === 'default'" type="info">默认</el-tag>
            <el-tag v-else type="success">自定义</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="tableComment" label="备注" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="primary" @click="handleManageFields(row)">管理字段</el-button>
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
        <el-form-item label="表编码" prop="tableCode">
          <el-input v-model="formData.tableCode" placeholder="请输入表编码，如：dim_customer" />
        </el-form-item>
        <el-form-item label="表名称" prop="tableName">
          <el-input v-model="formData.tableName" placeholder="请输入实际表名，如：dim_customer" />
        </el-form-item>
        <el-form-item label="表类型" prop="tableType">
          <el-select v-model="formData.tableType" placeholder="请选择表类型">
            <el-option label="自定义表" value="custom" />
            <el-option label="默认表" value="default" :disabled="true" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注" prop="tableComment">
          <el-input v-model="formData.tableComment" type="textarea" :rows="3" placeholder="请输入备注" />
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
import { useRouter } from 'vue-router'
import { listDimTables, createDimTable, updateDimTable, deleteDimTable } from '@/api/dimension.js'

const router = useRouter()

// 数据
const tableData = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('新增维度表')
const submitting = ref(false)
const formRef = ref(null)

// 表单数据
const formData = ref({
  tableCode: '',
  tableName: '',
  tableType: 'custom',
  tableComment: ''
})

// 表单验证规则
const formRules = {
  tableCode: [
    { required: true, message: '请输入表编码', trigger: 'blur' },
    { pattern: /^[a-z][a-z0-9_]*$/, message: '表编码只能包含小写字母、数字和下划线，且必须以小写字母开头', trigger: 'blur' }
  ],
  tableName: [
    { required: true, message: '请输入表名称', trigger: 'blur' }
  ],
  tableType: [
    { required: true, message: '请选择表类型', trigger: 'change' }
  ]
}

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const res = await listDimTables({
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

// 新增
const handleAdd = () => {
  dialogTitle.value = '新增维度表'
  formData.value = {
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

// 提交表单
const handleSubmit = async () => {
  await formRef.value.validate()
  submitting.value = true
  try {
    if (formData.value.id) {
      await updateDimTable(formData.value)
      ElMessage.success('修改成功')
    } else {
      await createDimTable(formData.value)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (error) {
    // 错误已在拦截器中处理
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

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.dim-table-list {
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
