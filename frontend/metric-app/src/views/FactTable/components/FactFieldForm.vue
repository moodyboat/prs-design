<template>
  <el-dialog
    :model-value="visible"
    :title="formData ? '编辑字段' : '新增字段'"
    width="600px"
    @close="handleClose"
  >
    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="120px"
    >
      <el-form-item label="字段编码" prop="fieldCode">
        <el-input
          v-model="form.fieldCode"
          placeholder="请输入字段编码"
          :disabled="!!formData"
        />
      </el-form-item>

      <el-form-item label="列名" prop="columnName">
        <el-input v-model="form.columnName" placeholder="请输入数据库列名" />
      </el-form-item>

      <el-form-item label="字段别名" prop="fieldAlias">
        <el-input v-model="form.fieldAlias" placeholder="请输入字段别名" />
      </el-form-item>

      <el-form-item label="数据类型" prop="dataType">
        <el-select v-model="form.dataType" placeholder="请选择数据类型" filterable>
          <el-option
            v-for="type in configStore.dataTypes"
            :key="type.typeCode"
            :label="`${type.typeName} (${type.typeCode})`"
            :value="type.typeCode"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="字段长度" prop="fieldLength">
        <el-input-number v-model="form.fieldLength" :min="0" placeholder="请输入字段长度" />
      </el-form-item>

      <el-form-item label="字段用途" prop="fieldUsage">
        <el-select v-model="form.fieldUsage" placeholder="请选择字段用途">
          <el-option
            v-for="usage in configStore.fieldUsages"
            :key="usage.usageCode"
            :label="usage.usageName"
            :value="usage.usageCode"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="说明" prop="fieldComment">
        <el-input
          v-model="form.fieldComment"
          type="textarea"
          :rows="3"
          placeholder="请输入字段说明"
        />
      </el-form-item>

      <el-form-item label="状态" prop="isEnable">
        <el-radio-group v-model="form.isEnable">
          <el-radio :label="1">启用</el-radio>
          <el-radio :label="0">禁用</el-radio>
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
import { createFactField, updateFactField } from '@/api/factTable'
import { useConfigStore } from '@/stores/config'

const configStore = useConfigStore()

const props = defineProps({
  visible: Boolean,
  tableCode: String,
  formData: Object
})

const emit = defineEmits(['close', 'refresh'])

const formRef = ref()
const submitting = ref(false)

const form = reactive({
  id: null,
  tableCode: '',
  fieldCode: '',
  columnName: '',
  fieldAlias: '',
  dataType: 'VARCHAR',
  fieldLength: null,
  fieldUsage: '',
  fieldComment: '',
  isEnable: 1
})

const rules = {
  fieldCode: [
    { required: true, message: '请输入字段编码', trigger: 'blur' }
  ],
  columnName: [
    { required: true, message: '请输入列名', trigger: 'blur' }
  ],
  dataType: [
    { required: true, message: '请选择数据类型', trigger: 'change' }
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

// 监听tableCode变化
watch(
  () => props.tableCode,
  (val) => {
    if (val && !formData) {
      form.tableCode = val
    }
  }
)

const resetForm = () => {
  form.id = null
  form.fieldCode = ''
  form.columnName = ''
  form.fieldAlias = ''
  form.dataType = 'VARCHAR'
  form.fieldLength = null
  form.fieldUsage = ''
  form.fieldComment = ''
  form.isEnable = 1
  formRef.value?.resetFields()
}

const handleClose = () => {
  emit('close')
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()

    submitting.value = true
    const api = formData ? updateFactField : createFactField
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
