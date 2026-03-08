<template>
  <el-dialog
    v-model="dialogVisible"
    :title="isEdit ? '编辑数据源' : '新增数据源'"
    width="600px"
    @close="handleClose"
  >
    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="120px"
    >
      <el-form-item label="数据源名称" prop="sourceName">
        <el-input v-model="form.sourceName" placeholder="请输入数据源名称" />
      </el-form-item>

      <el-form-item label="数据源类型" prop="sourceType">
        <el-select v-model="form.sourceType" placeholder="请选择数据源类型">
          <el-option label="MySQL" value="MySQL" />
          <el-option label="PostgreSQL" value="PostgreSQL" />
          <el-option label="Oracle" value="Oracle" />
          <el-option label="SQLServer" value="SQLServer" />
        </el-select>
      </el-form-item>

      <el-form-item label="主机地址" prop="host">
        <el-input v-model="form.host" placeholder="请输入主机地址" />
      </el-form-item>

      <el-form-item label="端口" prop="port">
        <el-input-number v-model="form.port" :min="1" :max="65535" />
      </el-form-item>

      <el-form-item label="数据库名" prop="databaseName">
        <el-input v-model="form.databaseName" placeholder="请输入数据库名" />
      </el-form-item>

      <el-form-item label="用户名" prop="username">
        <el-input v-model="form.username" placeholder="请输入用户名" />
      </el-form-item>

      <el-form-item label="密码" prop="password">
        <el-input
          :key="passwordInputKey"
          v-model="form.password"
          type="password"
          placeholder="请输入密码"
          show-password
        />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button @click="handleTestConnection" :loading="testing" :disabled="!canTest">
        测试连接
      </el-button>
      <el-button type="primary" @click="handleSave" :loading="saving">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { testConnectionByConfig } from '@/api/datasource'

const props = defineProps({
  modelValue: Boolean,
  data: Object
})

const emit = defineEmits(['update:modelValue', 'save'])

// 使用computed确保dialogVisible与props.modelValue同步
const dialogVisible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const formRef = ref()
const isEdit = ref(false)
const testing = ref(false)
const saving = ref(false)
const passwordInputKey = ref(0) // 用于强制重置密码框显示状态

const form = reactive({
  id: null,
  sourceName: '',
  sourceType: 'MySQL',
  host: '',
  port: 3306,
  databaseName: '',
  username: '',
  password: ''
})

// 计算是否可以测试连接（必须填写所有必填字段）
const canTest = computed(() => {
  return form.sourceName &&
         form.sourceType &&
         form.host &&
         form.port &&
         form.databaseName &&
         form.username &&
         form.password
})

// 监听data变化，更新表单
watch(() => props.data, (newData) => {
  if (newData) {
    Object.assign(form, newData)
    isEdit.value = !!newData.id
  } else {
    // 重置表单
    Object.assign(form, {
      id: null,
      sourceName: '',
      sourceType: 'MySQL',
      host: '',
      port: 3306,
      databaseName: '',
      username: '',
      password: ''
    })
    isEdit.value = false
  }
}, { immediate: true })

const rules = {
  sourceName: [{ required: true, message: '请输入数据源名称', trigger: 'blur' }],
  sourceType: [{ required: true, message: '请选择数据源类型', trigger: 'change' }],
  host: [{ required: true, message: '请输入主机地址', trigger: 'blur' }],
  port: [{ required: true, message: '请输入端口', trigger: 'blur' }],
  databaseName: [{ required: true, message: '请输入数据库名', trigger: 'blur' }],
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleClose = () => {
  // 强制重置密码框显示状态
  passwordInputKey.value++
  dialogVisible.value = false
  emit('update:modelValue', false)
}

const handleTestConnection = async () => {
  try {
    // 先验证表单
    await formRef.value.validate()

    testing.value = true

    // 构造临时数据源配置用于测试
    const tempConfig = {
      sourceName: form.sourceName + ' (测试)',
      sourceType: form.sourceType,
      host: form.host,
      port: form.port,
      databaseName: form.databaseName,
      username: form.username,
      password: form.password  // 使用password字段（明文）
    }

    // 调用后端API测试连接（使用配置对象而不是ID）
    const result = await testConnectionByConfig(tempConfig)

    if (result === true || result === 'true') {
      ElMessage.success('连接测试成功！')
    } else {
      ElMessage.error('连接测试失败')
    }
  } catch (error) {
    if (error !== false) {
      console.error('测试连接失败:', error)
      // 显示详细的错误信息
      const errorMsg = error.response?.data?.message || error.message || '连接测试失败'
      ElMessage.error(errorMsg)
    }
  } finally {
    testing.value = false
  }
}

const handleSave = () => {
  formRef.value.validate((valid) => {
    if (valid) {
      saving.value = true
      emit('save', { ...form })
      handleClose()
      saving.value = false
    }
  })
}
</script>
