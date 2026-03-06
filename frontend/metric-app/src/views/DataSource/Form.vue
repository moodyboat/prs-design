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

      <el-form-item label="密码" prop="passwordEncrypted">
        <el-input
          v-model="form.passwordEncrypted"
          type="password"
          placeholder="请输入密码"
          show-password
        />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" @click="handleSave">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, computed, watch } from 'vue'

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
const form = reactive({
  id: null,
  sourceName: '',
  sourceType: 'MySQL',
  host: '',
  port: 3306,
  databaseName: '',
  username: '',
  passwordEncrypted: ''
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
      passwordEncrypted: ''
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
  passwordEncrypted: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleClose = () => {
  dialogVisible.value = false
  emit('update:modelValue', false)
}

const handleSave = () => {
  formRef.value.validate((valid) => {
    if (valid) {
      emit('save', { ...form })
      handleClose()
    }
  })
}
</script>
