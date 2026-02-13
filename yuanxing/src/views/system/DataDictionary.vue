<template>
  <div class="data-dictionary">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>数据字典</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            添加字典
          </el-button>
        </div>
      </template>

      <el-table :data="dictionaries" stripe>
        <el-table-column prop="name" label="字典名称" width="200" />
        <el-table-column prop="code" label="字典代码" width="150" />
        <el-table-column prop="itemCount" label="字典项数" width="120" />
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column prop="updateTime" label="更新时间" width="180" />
        <el-table-column label="操作" fixed="right" width="200">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleViewItems(row)">
              查看项
            </el-button>
            <el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 字典项对话框 -->
    <el-dialog v-model="itemsVisible" :title="`${currentDict.name} - 字典项`" width="800px">
      <div style="margin-bottom: 15px">
        <el-button type="primary" size="small" @click="handleAddItem">
          <el-icon><Plus /></el-icon>
          添加字典项
        </el-button>
      </div>
      <el-table :data="dictItems" stripe>
        <el-table-column prop="label" label="显示名称" width="200" />
        <el-table-column prop="value" label="字典值" width="150" />
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleEditItem(row)">编辑</el-button>
            <el-button link type="danger" size="small" @click="handleDeleteItem(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 添加/编辑字典对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form :model="form" label-width="120px">
        <el-form-item label="字典名称">
          <el-input v-model="form.name" placeholder="请输入字典名称" />
        </el-form-item>
        <el-form-item label="字典代码">
          <el-input v-model="form.code" placeholder="请输入字典代码" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="2" placeholder="请输入描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const dictionaries = ref([
  {
    id: 1,
    name: '风险等级',
    code: 'RISK_LEVEL',
    itemCount: 3,
    description: '预警风险等级',
    updateTime: '2024-01-15 10:30:00'
  },
  {
    id: 2,
    name: '预警状态',
    code: 'ALERT_STATUS',
    itemCount: 4,
    description: '预警处理状态',
    updateTime: '2024-01-14 15:20:00'
  },
  {
    id: 3,
    name: '企业类型',
    code: 'COMPANY_TYPE',
    itemCount: 5,
    description: '企业类型分类',
    updateTime: '2024-01-13 09:45:00'
  }
])

const dictItems = ref([
  { id: 1, label: '高风险', value: 'high', sort: 1 },
  { id: 2, label: '中风险', value: 'medium', sort: 2 },
  { id: 3, label: '低风险', value: 'low', sort: 3 }
])

const dialogVisible = ref(false)
const itemsVisible = ref(false)
const dialogTitle = ref('添加字典')
const currentDict = ref({})
const form = ref({
  name: '',
  code: '',
  description: ''
})

const handleAdd = () => {
  dialogTitle.value = '添加字典'
  form.value = { name: '', code: '', description: '' }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑字典'
  form.value = { ...row }
  dialogVisible.value = true
}

const handleViewItems = (row) => {
  currentDict.value = row
  itemsVisible.value = true
}

const handleAddItem = () => {
  ElMessage.info('添加字典项')
}

const handleEditItem = (row) => {
  ElMessage.info('编辑字典项')
}

const handleDeleteItem = (row) => {
  ElMessage.success('删除成功')
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除字典"${row.name}"吗?`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = dictionaries.value.findIndex((item) => item.id === row.id)
    dictionaries.value.splice(index, 1)
    ElMessage.success('删除成功')
  })
}

const handleSubmit = () => {
  dictionaries.value.push({
    id: Date.now(),
    ...form.value,
    itemCount: 0,
    updateTime: new Date().toLocaleString('zh-CN')
  })
  ElMessage.success('保存成功')
  dialogVisible.value = false
}
</script>

<style scoped lang="scss">
.data-dictionary {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
