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
        <el-select v-model="form.fieldUsage" placeholder="请选择字段用途" @change="handleFieldUsageChange">
          <el-option
            v-for="usage in configStore.fieldUsages"
            :key="usage.usageCode"
            :label="usage.usageName"
            :value="usage.usageCode"
          />
        </el-select>
        <div v-if="isDimensionField" class="field-tip">
          <span>ℹ️ 维度字段需要关联到维度表</span>
        </div>
        <div v-if="isMetricField" class="field-tip">
          <span>ℹ️ 度量字段需要指定聚合函数</span>
        </div>
      </el-form-item>

      <!-- 维度字段配置 -->
      <template v-if="isDimensionField">
        <el-divider content-position="left">
          🔗 维度关联配置
        </el-divider>

        <el-form-item label="关联维度表" prop="dimensionTableCode">
          <el-select
            v-model="form.dimensionTableCode"
            placeholder="请选择关联的维度表"
            filterable
            @change="handleDimensionTableChange"
          >
            <el-option
              v-for="dim in dimensionTables"
              :key="dim.tableCode"
              :label="`${dim.tableComment || dim.tableName} (${dim.tableCode})`"
              :value="dim.tableCode"
            >
              <span>{{ dim.tableComment || dim.tableName }}</span>
              <span style="color: var(--el-text-color-secondary); margin-left: 10px">
                {{ dim.tableCode }}
              </span>
            </el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="关联维度字段" prop="dimensionFieldCode">
          <el-select
            v-model="form.dimensionFieldCode"
            placeholder="请先选择维度表"
            filterable
            :disabled="!form.dimensionTableCode"
            :loading="loadingDimensionFields"
          >
            <el-option
              v-for="field in dimensionFields"
              :key="field.fieldCode"
              :label="`${field.fieldComment || field.fieldName} (${field.fieldCode})`"
              :value="field.fieldCode"
            >
              <span>{{ field.fieldComment || field.fieldName }}</span>
              <span style="color: var(--el-text-color-secondary); margin-left: 10px">
                {{ field.fieldCode }}
              </span>
            </el-option>
          </el-select>
          <div v-if="dimensionFields.length === 0 && form.dimensionTableCode" class="field-tip warning">
            <span>⚠️ 该维度表暂无配置字段，请先在维度管理中配置字段</span>
          </div>
        </el-form-item>
      </template>

      <!-- 度量字段配置 -->
      <template v-if="isMetricField">
        <el-divider content-position="left">
          📊 聚合配置
        </el-divider>

        <el-form-item label="聚合函数" prop="aggregationType">
          <el-select v-model="form.aggregationType" placeholder="请选择聚合函数">
            <el-option label="求和 (SUM)" value="SUM" />
            <el-option label="计数 (COUNT)" value="COUNT" />
            <el-option label="平均 (AVG)" value="AVG" />
            <el-option label="最大值 (MAX)" value="MAX" />
            <el-option label="最小值 (MIN)" value="MIN" />
          </el-select>
        </el-form-item>
      </template>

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
console.log('[FactFieldForm] Script setup 开始执行')

import { ref, reactive, watch, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { createFactField, updateFactField, listDimensionTables, listDimensionFields } from '@/api/factTable'
import { useConfigStore } from '@/stores/config'

console.log('[FactFieldForm] 导入完成')

const configStore = useConfigStore()

console.log('[FactFieldForm] configStore 初始化:', {
  hasDataTypes: !!configStore.dataTypes,
  dataTypesLength: configStore.dataTypes?.length || 0,
  hasFieldUsages: !!configStore.fieldUsages,
  fieldUsagesLength: configStore.fieldUsages?.length || 0
})

const props = defineProps({
  visible: Boolean,
  tableCode: String,
  formData: Object
})

const emit = defineEmits(['close', 'refresh'])

console.log('[FactFieldForm] props 定义完成:', { visible: props.visible, tableCode: props.tableCode })

const formRef = ref()
const submitting = ref(false)
const dimensionTables = ref([])
const dimensionFields = ref([])
const loadingDimensionFields = ref(false)

console.log('[FactFieldForm] 响应式变量定义完成')

const form = reactive({
  id: null,
  tableCode: '',
  fieldCode: '',
  columnName: '',
  fieldAlias: '',
  dataType: 'VARCHAR',
  fieldLength: null,
  fieldUsage: '',
  dimensionTableCode: '',
  dimensionFieldCode: '',
  aggregationType: '',
  fieldComment: '',
  isEnable: 1
})

console.log('[FactFieldForm] form reactive 对象创建完成')

// 计算属性：判断是否为维度字段（必须在try外部定义，template才能访问）
const isDimensionField = computed(() => {
  return form.fieldUsage === 'DIMENSION' || form.fieldUsage === 'BOTH'
})

// 计算属性：判断是否为度量字段（必须在try外部定义，template才能访问）
const isMetricField = computed(() => {
  return form.fieldUsage === 'MEASURE' || form.fieldUsage === 'BOTH'
})

console.log('[FactFieldForm] computed 属性定义完成')

try {

  const rules = {
    fieldCode: [
      { required: true, message: '请输入字段编码', trigger: 'blur' }
    ],
    columnName: [
      { required: true, message: '请输入列名', trigger: 'blur' }
    ],
    dataType: [
      { required: true, message: '请选择数据类型', trigger: 'change' }
    ],
    fieldUsage: [
      { required: true, message: '请选择字段用途', trigger: 'change' }
    ],
    dimensionTableCode: [
      {
        validator: (rule, value, callback) => {
          if (isDimensionField.value && !value) {
            callback(new Error('维度字段必须选择关联的维度表'))
          } else {
            callback()
          }
        },
        trigger: 'change'
      }
    ],
    dimensionFieldCode: [
      {
        validator: (rule, value, callback) => {
          if (isDimensionField.value && !value) {
            callback(new Error('维度字段必须选择关联的维度字段'))
          } else {
            callback()
          }
        },
        trigger: 'change'
      }
    ],
    aggregationType: [
      {
        validator: (rule, value, callback) => {
          if (isMetricField.value && !value) {
            callback(new Error('度量字段必须选择聚合函数'))
          } else {
            callback()
          }
        },
        trigger: 'change'
      }
    ]
  }

  console.log('[FactFieldForm] rules 定义完成')

  // 加载维度表列表
  const loadDimensionTables = async () => {
    try {
      console.log('[FactFieldForm] 开始加载维度表列表')
      const res = await listDimensionTables()
      console.log('[FactFieldForm] 维度表列表响应:', res)
      if (res.records) {
        dimensionTables.value = res.records.filter(dim => dim.isActive === 1)
        console.log('[FactFieldForm] 维度表过滤后:', dimensionTables.value.length)
      }
    } catch (error) {
      console.error('[FactFieldForm] 加载维度表失败:', error)
    }
  }

  // 维度表变化时加载字段
  const handleDimensionTableChange = async (tableCode) => {
    console.log('[FactFieldForm] 维度表变化:', tableCode)
    form.dimensionFieldCode = ''

    if (!tableCode) {
      dimensionFields.value = []
      return
    }

    loadingDimensionFields.value = true
    try {
      const res = await listDimensionFields(tableCode)
      if (res.records) {
        dimensionFields.value = res.records.filter(field => field.isEnable === 1)
      }
    } catch (error) {
      console.error('[FactFieldForm] 加载维度字段失败:', error)
      ElMessage.error('加载维度字段失败')
    } finally {
      loadingDimensionFields.value = false
    }
  }

  // 字段用途变化时处理
  const handleFieldUsageChange = (usage) => {
    console.log('[FactFieldForm] 字段用途变化:', usage)
    if (!isDimensionField.value) {
      form.dimensionTableCode = ''
      form.dimensionFieldCode = ''
    }

    if (!isMetricField.value) {
      form.aggregationType = ''
    }
  }

  // 监听formData变化
  watch(
    () => props.formData,
    (val) => {
      console.log('[FactFieldForm] formData 变化:', val)
      if (val) {
        Object.assign(form, val)
        if (val.dimensionTableCode && isDimensionField.value) {
          handleDimensionTableChange(val.dimensionTableCode)
        }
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
      console.log('[FactFieldForm] tableCode 变化:', val)
      if (val && !props.formData) {
        form.tableCode = val
      }
    }
  )

  const resetForm = () => {
    console.log('[FactFieldForm] resetForm 调用')
    form.id = null
    form.fieldCode = ''
    form.columnName = ''
    form.fieldAlias = ''
    form.dataType = 'VARCHAR'
    form.fieldLength = null
    form.fieldUsage = ''
    form.dimensionTableCode = ''
    form.dimensionFieldCode = ''
    form.aggregationType = ''
    form.fieldComment = ''
    form.isEnable = 1
    dimensionFields.value = []
    formRef.value?.resetFields()
  }

  const handleClose = () => {
    console.log('[FactFieldForm] handleClose 调用')
    emit('close')
  }

  const handleSubmit = async () => {
    console.log('[FactFieldForm] handleSubmit 开始')
    try {
      await formRef.value.validate()

      submitting.value = true

      const submitData = { ...form }

      if (submitData.fieldUsage === 'DIMENSION') {
        submitData.fieldUsageType = 'DIMENSION'
      } else if (submitData.fieldUsage === 'MEASURE') {
        submitData.fieldUsageType = 'METRIC'
      } else if (submitData.fieldUsage === 'BOTH') {
        submitData.fieldUsageType = 'BOTH'
      }

      console.log('[FactFieldForm] 提交数据:', submitData)

      const api = props.formData ? updateFactField : createFactField
      const res = await api(submitData)

      if (res.success || res === true) {
        ElMessage.success(props.formData ? '修改成功' : '新增成功')
        emit('close')
        emit('refresh')
      } else {
        ElMessage.error(res.message || '操作失败')
      }
    } catch (error) {
      if (error !== false) {
        console.error('[FactFieldForm] 提交失败:', error)
        ElMessage.error('提交失败')
      }
    } finally {
      submitting.value = false
    }
  }

  // 监听visible变化 - 对话框打开时重新加载维度表列表
  watch(() => props.visible, (newVal) => {
    console.log('[FactFieldForm] visible 变化:', newVal)
    if (newVal) {
      // 对话框打开时，重新加载维度表列表
      console.log('[FactFieldForm] 对话框打开，重新加载维度表')
      loadDimensionTables()
    }
  })

  // 组件挂载时加载维度表列表
  onMounted(() => {
    console.log('[FactFieldForm] 组件已挂载')
    loadDimensionTables()
  })

  console.log('[FactFieldForm] Script setup 执行完成')

} catch (error) {
  console.error('[FactFieldForm] Script setup 发生错误:', error)
  console.error('[FactFieldForm] 错误堆栈:', error.stack)
}

console.log('[FactFieldForm] Script setup 标签结束')
</script>

<style lang="scss" scoped>
.field-tip {
  display: flex;
  align-items: center;
  gap: 5px;
  margin-top: 5px;
  font-size: 12px;
  color: var(--el-color-info);
  line-height: 1.5;

  &.warning {
    color: var(--el-color-warning);
  }

  .el-icon {
    flex-shrink: 0;
  }
}

:deep(.el-divider__text) {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}
</style>
