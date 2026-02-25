<template>
  <el-dialog
    :model-value="visible"
    :title="formData ? '编辑事实表' : '新增事实表'"
    width="600px"
    @close="handleClose"
  >
    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="120px"
    >
      <el-form-item label="表编码" prop="tableCode">
        <el-input
          v-model="form.tableCode"
          placeholder="请输入表编码"
          :disabled="!!formData"
        />
      </el-form-item>

      <el-form-item label="表名称" prop="tableName">
        <el-input v-model="form.tableName" placeholder="请输入表名称" />
      </el-form-item>

      <el-form-item label="表说明" prop="tableComment">
        <el-input
          v-model="form.tableComment"
          type="textarea"
          :rows="3"
          placeholder="请输入表说明"
        />
      </el-form-item>

      <el-form-item label="数据源ID" prop="sourceId">
        <el-input-number v-model="form.sourceId" :min="1" placeholder="请输入数据源ID" />
      </el-form-item>

      <el-form-item label="状态" prop="isActive">
        <el-radio-group v-model="form.isActive">
          <el-radio :label="1">启用</el-radio>
          <el-radio :label="0">停用</el-radio>
        </el-radio-group>
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" @click="handleSubmit" :loading="submitting">
        确定
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { createFactTable, updateFactTable } from '@/api/factTable'

const props = defineProps({
  visible: Boolean,
  formData: Object
})

const emit = defineEmits(['close', 'refresh'])

const formRef = ref()
const submitting = ref(false)

const form = reactive({
  id: null,
  tableCode: '',
  tableName: '',
  tableComment: '',
  sourceId: null,
  isActive: 1
})

const rules = {
  tableCode: [
    { required: true, message: '请输入表编码', trigger: 'blur' }
  ],
  tableName: [
    { required: true, message: '请输入表名称', trigger: 'blur' }
  ],
  sourceId: [
    { required: true, message: '请输入数据源ID', trigger: 'blur' }
  ]
}

// 监听formData变化
watch(
  () => props.formData,
  (val) => {
    if (val) {
      Object.assign(form, val)
    } else {
      resetForm()
    }
  },
  { immediate: true }
)

const resetForm = () => {
  form.id = null
  form.tableCode = ''
  form.tableName = ''
  form.tableComment = ''
  form.sourceId = null
  form.isActive = 1
  formRef.value?.resetFields()
}

const handleClose = () => {
  emit('close')
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()

    submitting.value = true
    const api = formData ? updateFactTable : createFactTable
    const res = await api(form)

    if (res.success) {
      ElMessage.success(formData ? '修改成功' : '新增成功')
      emit('close')
      emit('refresh')
    } else {
      ElMessage.error(res.message || '操作失败')
    }
  } catch (error) {
    if (error !== false) {
      console.error('提交失败:', error)
      ElMessage.error('提交失败')
    }
  } finally {
    submitting.value = false
  }
}
</script>

<style lang="scss" scoped>
</style>
