<template>
  <div class="dim-table-form">
    <el-form :model="formData" :rules="formRules" ref="formRef" label-width="120px">
      <el-form-item label="表编码" prop="tableCode">
        <el-input v-model="formData.tableCode" placeholder="请输入表编码，如：dim_customer" :disabled="isEdit" />
        <span class="form-tip">系统内部编码，一旦确定不建议修改</span>
      </el-form-item>

      <el-form-item label="表名称" prop="tableName">
        <el-input v-model="formData.tableName" placeholder="请输入实际表名，如：dim_customer" />
        <span class="form-tip">数据库中的实际表名</span>
      </el-form-item>

      <el-form-item label="数据源" prop="sourceId">
        <el-select v-model="formData.sourceId" placeholder="请选择数据源" filterable>
          <el-option
            v-for="ds in dataSourceList"
            :key="ds.id"
            :label="`${ds.sourceName} (${ds.sourceType})`"
            :value="ds.id"
          />
        </el-select>
        <span class="form-tip">选择维度表所属的数据源</span>
      </el-form-item>

      <el-form-item label="表类型" prop="tableType">
        <el-select v-model="formData.tableType" placeholder="请选择表类型" :disabled="isEdit && formData.tableType === 'default'">
          <el-option label="自定义表" value="custom" />
          <el-option label="默认表" value="default" :disabled="true" />
        </el-select>
        <span class="form-tip">默认表不允许修改和删除</span>
      </el-form-item>

      <el-form-item label="备注" prop="tableComment">
        <el-input v-model="formData.tableComment" type="textarea" :rows="3" placeholder="请输入备注说明" />
      </el-form-item>

      <el-form-item>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">保存</el-button>
        <el-button @click="handleCancel">取消</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useRoute } from 'vue-router'
import { getDimTable, createDimTable, updateDimTable } from '@/api/dimension.js'
import { listDataSources } from '@/api/datasource.js'
import { SELECTOR_SIZE } from '@/constants/pagination'

const route = useRoute()
const formRef = ref(null)

const isEdit = ref(!!route.params.id)
const submitting = ref(false)
const dataSourceList = ref([])

const formData = ref({
  tableCode: '',
  tableName: '',
  sourceId: null,
  tableType: 'custom',
  tableComment: ''
})

const formRules = {
  tableCode: [
    { required: true, message: '请输入表编码', trigger: 'blur' },
    { pattern: /^[a-z][a-z0-9_]*$/, message: '表编码只能包含小写字母、数字和下划线，且必须以小写字母开头', trigger: 'blur' }
  ],
  tableName: [
    { required: true, message: '请输入表名称', trigger: 'blur' }
  ],
  sourceId: [
    { required: true, message: '请选择数据源', trigger: 'change' }
  ],
  tableType: [
    { required: true, message: '请选择表类型', trigger: 'change' }
  ]
}

const loadDataSources = async () => {
  try {
    const res = await listDataSources({ current: 1, size: SELECTOR_SIZE })
    dataSourceList.value = res.records || []
  } catch (error) {
    console.error('加载数据源列表失败:', error)
  }
}

const loadDetail = async () => {
  if (!route.params.id) return

  try {
    const res = await getDimTable(route.params.id)
    formData.value = { ...res }
  } catch (error) {
    ElMessage.error('加载详情失败：' + (error.message || '未知错误'))
  }
}

const handleSubmit = async () => {
  await formRef.value.validate()
  submitting.value = true
  try {
    if (isEdit.value) {
      await updateDimTable(route.params.id, formData.value)
      ElMessage.success('修改成功')
    } else {
      await createDimTable(formData.value)
      ElMessage.success('创建成功')
    }
    // 返回列表页
    window.history.back()
  } catch (error) {
    ElMessage.error('操作失败：' + (error.message || '未知错误'))
  } finally {
    submitting.value = false
  }
}

const handleCancel = () => {
  window.history.back()
}

onMounted(() => {
  loadDataSources()
  loadDetail()
})
</script>

<style scoped>
.dim-table-form {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
}

.form-tip {
  display: block;
  margin-top: 4px;
  font-size: 12px;
  color: #909399;
}
</style>
