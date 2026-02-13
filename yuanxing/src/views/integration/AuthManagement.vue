<template>
  <div class="auth-management">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>统一认证登录管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            添加认证源
          </el-button>
        </div>
      </template>

      <el-table :data="authSources" stripe>
        <el-table-column prop="name" label="认证源名称" width="200" />
        <el-table-column prop="type" label="认证类型" width="150">
          <template #default="{ row }">
            <el-tag :type="getTypeColor(row.type)">{{ row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="endpoint" label="认证端点" width="300" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'active' ? 'success' : 'info'">
              {{ row.status === 'active' ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="lastSync" label="最后同步" width="180" />
        <el-table-column label="操作" fixed="right" width="280">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleTest(row)">
              测试连接
            </el-button>
            <el-button link type="primary" size="small" @click="handleSync(row)">
              同步
            </el-button>
            <el-button link type="primary" size="small" @click="handleEdit(row)">
              编辑
            </el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 添加/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="700px">
      <el-form :model="form" label-width="140px">
        <el-form-item label="认证源名称">
          <el-input v-model="form.name" placeholder="请输入认证源名称" />
        </el-form-item>
        <el-form-item label="认证类型">
          <el-select v-model="form.type" placeholder="请选择认证类型">
            <el-option label="LDAP" value="LDAP" />
            <el-option label="OAuth 2.0" value="OAuth 2.0" />
            <el-option label="SAML" value="SAML" />
            <el-option label="CAS" value="CAS" />
          </el-select>
        </el-form-item>
        <el-form-item label="认证端点">
          <el-input v-model="form.endpoint" placeholder="请输入认证端点URL" />
        </el-form-item>
        <el-form-item v-if="form.type === 'LDAP'" label="Base DN">
          <el-input v-model="form.baseDn" placeholder="请输入Base DN" />
        </el-form-item>
        <el-form-item v-if="form.type === 'OAuth 2.0'" label="Client ID">
          <el-input v-model="form.clientId" placeholder="请输入Client ID" />
        </el-form-item>
        <el-form-item v-if="form.type === 'OAuth 2.0'" label="Client Secret">
          <el-input v-model="form.clientSecret" type="password" placeholder="请输入Client Secret" />
        </el-form-item>
        <el-form-item v-if="form.type === 'SAML'" label="IdP Entity ID">
          <el-input v-model="form.entityId" placeholder="请输入IdP Entity ID" />
        </el-form-item>
        <el-form-item label="用户同步">
          <el-switch v-model="form.autoSync" />
          <span style="margin-left: 10px; color: #909399; font-size: 12px">
            自动同步用户信息
          </span>
        </el-form-item>
        <el-form-item label="同步频率">
          <el-select v-model="form.syncInterval" placeholder="请选择同步频率">
            <el-option label="每小时" value="hourly" />
            <el-option label="每天" value="daily" />
            <el-option label="每周" value="weekly" />
          </el-select>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入描述" />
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

const authSources = ref([
  {
    id: 1,
    name: '企业LDAP',
    type: 'LDAP',
    endpoint: 'ldap://corp.example.com:389',
    status: 'active',
    lastSync: '2024-01-15 10:00:00',
    autoSync: true,
    syncInterval: 'daily'
  },
  {
    id: 2,
    name: '钉钉OAuth',
    type: 'OAuth 2.0',
    endpoint: 'https://oapi.dingtalk.com',
    status: 'active',
    lastSync: '2024-01-15 09:30:00',
    autoSync: true,
    syncInterval: 'hourly'
  },
  {
    id: 3,
    name: '企业微信SAML',
    type: 'SAML',
    endpoint: 'https://work.weixin.qq.com',
    status: 'active',
    lastSync: '2024-01-14 18:00:00',
    autoSync: false,
    syncInterval: 'daily'
  }
])

const dialogVisible = ref(false)
const dialogTitle = ref('添加认证源')
const form = ref({
  name: '',
  type: '',
  endpoint: '',
  baseDn: '',
  clientId: '',
  clientSecret: '',
  entityId: '',
  autoSync: true,
  syncInterval: 'daily',
  description: ''
})

const getTypeColor = (type) => {
  const colorMap = {
    'LDAP': 'primary',
    'OAuth 2.0': 'success',
    'SAML': 'warning',
    'CAS': 'danger'
  }
  return colorMap[type] || 'info'
}

const handleAdd = () => {
  dialogTitle.value = '添加认证源'
  form.value = {
    name: '',
    type: '',
    endpoint: '',
    baseDn: '',
    clientId: '',
    clientSecret: '',
    entityId: '',
    autoSync: true,
    syncInterval: 'daily',
    description: ''
  }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑认证源'
  form.value = { ...row }
  dialogVisible.value = true
}

const handleTest = (row) => {
  ElMessage.success(`${row.name} 连接测试成功`)
}

const handleSync = (row) => {
  ElMessage.success(`正在同步 ${row.name}...`)
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除认证源"${row.name}"吗?`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = authSources.value.findIndex((item) => item.id === row.id)
    authSources.value.splice(index, 1)
    ElMessage.success('删除成功')
  })
}

const handleSubmit = () => {
  if (dialogTitle.value === '添加认证源') {
    authSources.value.push({
      id: Date.now(),
      ...form.value,
      status: 'active',
      lastSync: '-'
    })
    ElMessage.success('添加成功')
  } else {
    const index = authSources.value.findIndex((item) => item.id === form.value.id)
    authSources.value[index] = { ...authSources.value[index], ...form.value }
    ElMessage.success('更新成功')
  }
  dialogVisible.value = false
}
</script>

<style scoped lang="scss">
.auth-management {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
