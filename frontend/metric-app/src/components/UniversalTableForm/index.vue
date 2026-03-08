<template>
  <div class="universal-table-form">
    <el-form
      ref="formRef"
      :model="formData"
      :rules="formRules"
      label-width="120px"
    >
      <!-- 表编码 -->
      <el-form-item label="表编码" prop="tableCode">
        <el-input
          v-model="formData.tableCode"
          placeholder="请输入表编码，如：dim_customer"
          :disabled="isEdit"
        />
        <span class="form-tip">系统内部编码，一旦确定不建议修改</span>
      </el-form-item>

      <!-- 表名称（从数据源选择） -->
      <el-form-item label="表名称" prop="tableName">
        <el-select
          v-model="formData.tableName"
          placeholder="请先选择数据源，然后选择表"
          filterable
          :loading="tableLoading"
          :disabled="!formData.sourceId"
          @change="handleTableChange"
        >
          <el-option
            v-for="table in tableList"
            :key="table.tableName"
            :label="`${table.tableName} - ${table.remarks || '无说明'}`"
            :value="table.tableName"
          />
        </el-select>
        <span class="form-tip">从所选数据源的数据库中选择表</span>
      </el-form-item>

      <!-- 表中文名（自动从元数据获取，可编辑） -->
      <el-form-item label="表中文名" prop="tableComment">
        <el-input
          v-model="formData.tableComment"
          placeholder="选择表后自动获取，可手动修改"
          clearable
        />
        <span class="form-tip">从数据库表备注自动获取，可手动编辑</span>
      </el-form-item>

      <!-- 数据源选择 -->
      <el-form-item label="数据源" prop="sourceId">
        <el-select
          v-model="formData.sourceId"
          placeholder="请选择数据源"
          filterable
          @change="handleDataSourceChange"
        >
          <el-option
            v-for="ds in dataSourceList"
            :key="ds.id"
            :label="`${ds.sourceName} (${ds.sourceType})`"
            :value="ds.id"
          />
        </el-select>
        <el-button
          type="primary"
          link
          @click="handleTestConnection"
          :disabled="!formData.sourceId"
          :loading="testing"
        >
          测试连接
        </el-button>
      </el-form-item>

      <!-- 事实表特有字段：状态 -->
      <el-form-item v-if="tableType === 'fact'" label="状态" prop="isActive">
        <el-radio-group v-model="formData.isActive">
          <el-radio :label="1">启用</el-radio>
          <el-radio :label="0">停用</el-radio>
        </el-radio-group>
      </el-form-item>

      <!-- 表单操作按钮 -->
      <el-form-item>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">
          保存
        </el-button>
        <el-button @click="handleCancel">取消</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { ref, reactive, computed, watch, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { listDataSources, testConnection } from '@/api/datasource'
import { SELECTOR_SIZE } from '@/constants/pagination'

const props = defineProps({
  // 表类型: 'dimension' | 'fact'
  tableType: {
    type: String,
    required: true,
    validator: (value) => ['dimension', 'fact'].includes(value)
  },
  // 表单数据（用于编辑）
  modelValue: {
    type: Object,
    default: () => ({})
  },
  // 是否为编辑模式
  isEdit: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['update:modelValue', 'save', 'cancel'])

// 响应式数据
const formData = reactive({
  tableCode: '',
  tableName: '',
  sourceId: null,
  // 事实表字段
  tableComment: '',
  isActive: 1
})

// 表单引用
const formRef = ref()
const submitting = ref(false)
const testing = ref(false)
const tableLoading = ref(false)

// 数据源列表和表列表
const dataSourceList = ref([])
const tableList = ref([])

// 表单验证规则
const formRules = computed(() => {
  const baseRules = {
    tableCode: [
      { required: true, message: '请输入表编码', trigger: 'blur' },
      { pattern: /^[a-z][a-z0-9_]*$/, message: '表编码只能包含小写字母、数字和下划线，且必须以小写字母开头', trigger: 'blur' }
    ],
    tableName: [
      { required: true, message: '请选择表名称', trigger: 'change' }
    ],
    sourceId: [
      { required: true, message: '请选择数据源', trigger: 'change' }
    ]
  }

  return baseRules
})

// 加载数据源列表
const loadDataSources = async () => {
  try {
    const res = await listDataSources({ current: 1, size: SELECTOR_SIZE })
    dataSourceList.value = res.records || []
    console.log('[UniversalTableForm] 数据源列表加载成功:', dataSourceList.value.length, '个')
  } catch (error) {
    console.error('[UniversalTableForm] 加载数据源列表失败:', error)
    ElMessage.error('加载数据源列表失败')
  }
}

// 数据源变化时加载表清单
const handleDataSourceChange = async () => {
  // 新增模式下清空表名，编辑模式下保留
  if (!props.isEdit) {
    formData.tableName = ''
    formData.tableComment = ''
  }
  tableList.value = []

  if (!formData.sourceId) {
    return
  }

  try {
    tableLoading.value = true
    const response = await fetch(`/api/v1/datasource/${formData.sourceId}/tables`)
    const result = await response.json()

    if (result && Array.isArray(result)) {
      tableList.value = result
      console.log('[UniversalTableForm] 表清单加载成功:', tableList.value.length, '个表')
    }
  } catch (error) {
    console.error('[UniversalTableForm] 加载表清单失败:', error)
    ElMessage.error('加载表清单失败，请检查数据源配置')
  } finally {
    tableLoading.value = false
  }
}

// 表变化时自动填充表中文名
const handleTableChange = () => {
  if (formData.tableName && tableList.value.length > 0) {
    const selectedTable = tableList.value.find(t => t.tableName === formData.tableName)
    if (selectedTable && selectedTable.remarks) {
      formData.tableComment = selectedTable.remarks
      console.log('[UniversalTableForm] 自动填充表中文名:', selectedTable.remarks)
    }
  }
}

// 测试连接
const handleTestConnection = async () => {
  try {
    if (!formData.sourceId) {
      ElMessage.warning('请先选择数据源')
      return
    }

    testing.value = true
    const result = await testConnection(formData.sourceId)

    if (result === true || result === 'true') {
      ElMessage.success('连接测试成功！')
    } else {
      ElMessage.error('连接测试失败')
    }
  } catch (error) {
    console.error('[UniversalTableForm] 测试连接失败:', error)
    ElMessage.error('连接测试失败')
  } finally {
    testing.value = false
  }
}

// 提交表单
const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    submitting.value = true

    // 触发保存事件，由父组件处理实际的API调用
    // 排除id字段，避免后端反序列化错误
    const { id, ...saveData } = formData
    emit('save', saveData)
  } catch (error) {
    if (error !== false) {
      console.error('[UniversalTableForm] 表单验证失败:', error)
    }
  } finally {
    submitting.value = false
  }
}

// 取消
const handleCancel = () => {
  emit('cancel')
}

// 监听外部数据变化
watch(() => props.modelValue, (newVal) => {
  if (newVal && Object.keys(newVal).length > 0) {
    // 编辑模式：加载数据
    Object.assign(formData, newVal)
    if (newVal.sourceId) {
      handleDataSourceChange()
    }
  } else {
    // 新增模式：重置表单
    Object.assign(formData, {
      tableCode: '',
      tableName: '',
      sourceId: null,
      tableComment: '',
      isActive: 1
    })
    tableList.value = []
  }
}, { immediate: true })

// 组件挂载时加载数据源
onMounted(() => {
  console.log('[UniversalTableForm] 组件已挂载，表类型:', props.tableType)
  loadDataSources()
})
</script>

<style scoped>
.universal-table-form {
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
