<template>
  <div class="dim-table-form">
    <UniversalTableForm
      table-type="dimension"
      :model-value="formData"
      :is-edit="isEdit"
      @save="handleSave"
      @cancel="handleCancel"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useRoute } from 'vue-router'
import { getDimTable, createDimTable, updateDimTable } from '@/api/dimension.js'
import UniversalTableForm from '@/components/UniversalTableForm/index.vue'

const route = useRoute()

const isEdit = ref(!!route.params.id)

const formData = ref({
  tableCode: '',
  tableName: '',
  sourceId: null,
  tableType: 'custom',
  tableComment: ''
})

const loadDetail = async () => {
  if (!route.params.id) return

  try {
    const res = await getDimTable(route.params.id)
    formData.value = { ...res }
  } catch (error) {
    ElMessage.error('加载详情失败：' + (error.message || '未知错误'))
  }
}

const handleSave = async (data) => {
  try {
    if (isEdit.value) {
      // 编辑模式：将id合并到data对象中
      await updateDimTable({ id: route.params.id, ...data })
      ElMessage.success('修改成功')
    } else {
      await createDimTable(data)
      ElMessage.success('创建成功')
    }
    // 返回列表页
    window.history.back()
  } catch (error) {
    ElMessage.error('操作失败：' + (error.message || '未知错误'))
  }
}

const handleCancel = () => {
  window.history.back()
}

onMounted(() => {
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
