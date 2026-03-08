<template>
  <el-dialog
    :model-value="visible"
    :title="formData ? '编辑事实表' : '新增事实表'"
    width="800px"
    @close="handleClose"
  >
    <UniversalTableForm
      table-type="fact"
      :model-value="form"
      :is-edit="!!formData"
      @save="handleSave"
      @cancel="handleCancel"
    />
  </el-dialog>
</template>

<script setup>
import { ref, reactive, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { createFactTable, updateFactTable } from '@/api/factTable'
import UniversalTableForm from '@/components/UniversalTableForm/index.vue'

const props = defineProps({
  visible: Boolean,
  formData: Object
})

const emit = defineEmits(['close', 'refresh'])

const form = reactive({
  id: null,
  tableCode: '',
  tableName: '',
  tableComment: '',
  sourceId: null,
  isActive: 1
})

// 监听formData变化
watch(
  () => props.formData,
  (val) => {
    console.log('[FactTableForm] formData changed:', val)
    try {
      if (val && Object.keys(val).length > 0) {
        // 编辑模式
        form.id = val.id
        form.tableCode = val.tableCode || ''
        form.tableName = val.tableName || ''
        form.tableComment = val.tableComment || ''
        form.sourceId = val.sourceId || null
        form.isActive = val.isActive ?? 1
      } else {
        // 新增模式
        form.id = null
        form.tableCode = ''
        form.tableName = ''
        form.tableComment = ''
        form.sourceId = null
        form.isActive = 1
      }
    } catch (error) {
      console.error('[FactTableForm] Watch error:', error)
    }
  },
  { immediate: true }
)

const handleSave = async (data) => {
  try {
    const api = props.formData ? updateFactTable : createFactTable
    const res = await api(data)

    if (res === true || res === 'true') {
      ElMessage.success(props.formData ? '修改成功' : '新增成功')
      emit('close')
      emit('refresh')
    } else {
      ElMessage.error('操作失败')
    }
  } catch (error) {
    console.error('提交失败:', error)
    ElMessage.error('提交失败')
  }
}

const handleCancel = () => {
  emit('close')
}

const handleClose = () => {
  emit('close')
}
</script>

<style lang="scss" scoped>
</style>
