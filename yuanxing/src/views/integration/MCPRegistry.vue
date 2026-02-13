<template>
  <div class="mcp-registry">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>MCP注册管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            注册服务
          </el-button>
        </div>
      </template>

      <el-table :data="services" stripe>
        <el-table-column prop="name" label="服务名称" width="200" />
        <el-table-column prop="type" label="服务类型" width="150">
          <template #default="{ row }">
            <el-tag>{{ row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="endpoint" label="服务端点" width="300" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'online' ? 'success' : 'danger'">
              {{ row.status === 'online' ? '在线' : '离线' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="lastCheck" label="最后检查" width="180" />
        <el-table-column label="操作" fixed="right" width="250">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleCheck(row)">检查</el-button>
            <el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form :model="form" label-width="120px">
        <el-form-item label="服务名称">
          <el-input v-model="form.name" placeholder="请输入服务名称" />
        </el-form-item>
        <el-form-item label="服务类型">
          <el-select v-model="form.type" placeholder="请选择服务类型">
            <el-option label="数据分析" value="数据分析" />
            <el-option label="AI模型" value="AI模型" />
            <el-option label="数据源" value="数据源" />
          </el-select>
        </el-form-item>
        <el-form-item label="服务端点">
          <el-input v-model="form.endpoint" placeholder="请输入服务端点URL" />
        </el-form-item>
        <el-form-item label="API Key">
          <el-input v-model="form.apiKey" type="password" placeholder="请输入API Key" />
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

const services = ref([
  {
    id: 1,
    name: '数据分析服务',
    type: '数据分析',
    endpoint: 'https://api.example.com/analysis',
    status: 'online',
    lastCheck: '2024-01-15 10:30:00',
    apiKey: ''
  },
  {
    id: 2,
    name: 'AI预测模型',
    type: 'AI模型',
    endpoint: 'https://ai.example.com/predict',
    status: 'online',
    lastCheck: '2024-01-15 10:25:00',
    apiKey: ''
  }
])

const dialogVisible = ref(false)
const dialogTitle = ref('注册服务')
const form = ref({
  name: '',
  type: '',
  endpoint: '',
  apiKey: ''
})

const handleAdd = () => {
  dialogTitle.value = '注册服务'
  form.value = { name: '', type: '', endpoint: '', apiKey: '' }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑服务'
  form.value = { ...row }
  dialogVisible.value = true
}

const handleCheck = (row) => {
  ElMessage.success(`正在检查服务: ${row.name}`)
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除服务"${row.name}"吗?`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = services.value.findIndex((item) => item.id === row.id)
    services.value.splice(index, 1)
    ElMessage.success('删除成功')
  })
}

const handleSubmit = () => {
  services.value.push({
    id: Date.now(),
    ...form.value,
    status: 'online',
    lastCheck: new Date().toLocaleString('zh-CN')
  })
  ElMessage.success('注册成功')
  dialogVisible.value = false
}
</script>

<style scoped lang="scss">
.mcp-registry {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
