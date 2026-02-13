<template>
  <div class="data-interface">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>数据接口管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            添加接口
          </el-button>
        </div>
      </template>

      <el-table :data="interfaces" stripe>
        <el-table-column prop="name" label="接口名称" width="200" />
        <el-table-column prop="method" label="请求方式" width="100">
          <template #default="{ row }">
            <el-tag :type="getMethodColor(row.method)">{{ row.method }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="path" label="接口路径" width="300" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'active' ? 'success' : 'info'">
              {{ row.status === 'active' ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="callCount" label="调用次数" width="100" />
        <el-table-column label="操作" fixed="right" width="250">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleTest(row)">测试</el-button>
            <el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="700px">
      <el-form :model="form" label-width="120px">
        <el-form-item label="接口名称">
          <el-input v-model="form.name" placeholder="请输入接口名称" />
        </el-form-item>
        <el-form-item label="请求方式">
          <el-select v-model="form.method" placeholder="请选择请求方式">
            <el-option label="GET" value="GET" />
            <el-option label="POST" value="POST" />
            <el-option label="PUT" value="PUT" />
            <el-option label="DELETE" value="DELETE" />
          </el-select>
        </el-form-item>
        <el-form-item label="接口路径">
          <el-input v-model="form.path" placeholder="请输入接口路径" />
        </el-form-item>
        <el-form-item label="请求参数">
          <el-input v-model="form.params" type="textarea" :rows="3" placeholder='JSON格式,如: {"param1": "value1"}' />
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

const interfaces = ref([
  {
    id: 1,
    name: '获取财务数据',
    method: 'GET',
    path: '/api/financial/data',
    status: 'active',
    callCount: 1523,
    params: '{}',
    description: '获取企业财务数据'
  },
  {
    id: 2,
    name: '提交预警处理',
    method: 'POST',
    path: '/api/alert/handle',
    status: 'active',
    callCount: 456,
    params: '{"alertId": "", "result": ""}',
    description: '提交预警处理结果'
  }
])

const dialogVisible = ref(false)
const dialogTitle = ref('添加接口')
const form = ref({
  name: '',
  method: 'GET',
  path: '',
  params: '',
  description: ''
})

const getMethodColor = (method) => {
  const colorMap = { GET: 'primary', POST: 'success', PUT: 'warning', DELETE: 'danger' }
  return colorMap[method] || 'info'
}

const handleAdd = () => {
  dialogTitle.value = '添加接口'
  form.value = { name: '', method: 'GET', path: '', params: '', description: '' }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑接口'
  form.value = { ...row }
  dialogVisible.value = true
}

const handleTest = (row) => {
  ElMessage.success(`正在测试接口: ${row.name}`)
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除接口"${row.name}"吗?`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = interfaces.value.findIndex((item) => item.id === row.id)
    interfaces.value.splice(index, 1)
    ElMessage.success('删除成功')
  })
}

const handleSubmit = () => {
  interfaces.value.push({
    id: Date.now(),
    ...form.value,
    status: 'active',
    callCount: 0
  })
  ElMessage.success('添加成功')
  dialogVisible.value = false
}
</script>

<style scoped lang="scss">
.data-interface {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
