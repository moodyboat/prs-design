<template>
  <div class="permissions">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>权限管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            添加权限
          </el-button>
        </div>
      </template>

      <el-table :data="permissions" stripe row-key="id" :tree-props="{ children: 'children' }">
        <el-table-column prop="name" label="权限名称" width="250" />
        <el-table-column prop="code" label="权限代码" width="200" />
        <el-table-column prop="type" label="权限类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getTypeColor(row.type)" size="small">{{ row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="resource" label="资源路径" width="200" />
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column label="操作" fixed="right" width="200">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form :model="form" label-width="120px">
        <el-form-item label="权限名称">
          <el-input v-model="form.name" placeholder="请输入权限名称" />
        </el-form-item>
        <el-form-item label="权限代码">
          <el-input v-model="form.code" placeholder="请输入权限代码,如: data:view" />
        </el-form-item>
        <el-form-item label="权限类型">
          <el-radio-group v-model="form.type">
            <el-radio label="menu">菜单</el-radio>
            <el-radio label="button">按钮</el-radio>
            <el-radio label="api">接口</el-radio>
            <el-radio label="data">数据</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="资源路径">
          <el-input v-model="form.resource" placeholder="请输入资源路径" />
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

const permissions = ref([
  {
    id: 1,
    name: '数据管理',
    code: 'data',
    type: 'menu',
    resource: '/data',
    description: '数据管理模块',
    children: [
      { id: 11, name: '查看数据源', code: 'data:sources:view', type: 'button', resource: '/data/sources', description: '查看数据源列表' },
      { id: 12, name: '添加数据源', code: 'data:sources:add', type: 'button', resource: '/data/sources/add', description: '添加数据源' }
    ]
  },
  {
    id: 2,
    name: '规则管理',
    code: 'rules',
    type: 'menu',
    resource: '/rules',
    description: '规则管理模块',
    children: [
      { id: 21, name: '查看规则', code: 'rules:view', type: 'button', resource: '/rules', description: '查看规则列表' }
    ]
  }
])

const dialogVisible = ref(false)
const dialogTitle = ref('添加权限')
const form = ref({
  name: '',
  code: '',
  type: 'menu',
  resource: '',
  description: ''
})

const getTypeColor = (type) => {
  const colorMap = { menu: 'primary', button: 'success', api: 'warning', data: 'danger' }
  return colorMap[type] || 'info'
}

const handleAdd = () => {
  dialogTitle.value = '添加权限'
  form.value = { name: '', code: '', type: 'menu', resource: '', description: '' }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑权限'
  form.value = { ...row }
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除权限"${row.name}"吗?`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('删除成功')
  })
}

const handleSubmit = () => {
  ElMessage.success('保存成功')
  dialogVisible.value = false
}
</script>

<style scoped lang="scss">
.permissions {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
