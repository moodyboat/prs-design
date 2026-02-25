<template>
  <div class="relation-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>维度关联关系管理</span>
          <el-button type="primary" @click="handleAdd">新增关联</el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column prop="factTableCode" label="事实表编码" width="180" />
        <el-table-column prop="dimTableCode" label="维度表编码" width="180" />
        <el-table-column prop="joinType" label="JOIN类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getJoinTypeTag(row.joinType)">{{ row.joinType?.toUpperCase() }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="joinCondition" label="JOIN条件" />
        <el-table-column prop="joinOrder" label="顺序" width="80" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-popconfirm
              title="确定删除该关联关系吗？"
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
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { listDimensionRelations, createDimensionRelation, updateDimensionRelation, deleteDimensionRelation } from '@/api/dimensionRelation.js'

// 数据
const tableData = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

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
.relation-list {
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
