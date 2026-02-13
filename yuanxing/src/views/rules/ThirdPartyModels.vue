<template>
  <div class="third-party-models">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>第三方模型结果接入</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            添加接入配置
          </el-button>
        </div>
      </template>

      <el-table :data="models" stripe>
        <el-table-column prop="name" label="模型名称" width="200" />
        <el-table-column prop="provider" label="服务商" width="150" />
        <el-table-column prop="modelType" label="模型类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getModelTypeColor(row.modelType)">{{ row.modelType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="apiEndpoint" label="API地址" width="250" show-overflow-tooltip />
        <el-table-column prop="lastSync" label="最后同步" width="180" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'active' ? 'success' : 'info'">
              {{ row.status === 'active' ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="280">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleTest(row)">
              测试连接
            </el-button>
            <el-button link type="primary" size="small" @click="handleSync(row)">
              同步数据
            </el-button>
            <el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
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
        <el-form-item label="模型名称">
          <el-input v-model="form.name" placeholder="请输入模型名称" />
        </el-form-item>
        <el-form-item label="服务商">
          <el-select v-model="form.provider" placeholder="请选择服务商">
            <el-option label="阿里云" value="阿里云" />
            <el-option label="腾讯云" value="腾讯云" />
            <el-option label="华为云" value="华为云" />
            <el-option label="百度智能云" value="百度智能云" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="模型类型">
          <el-select v-model="form.modelType" placeholder="请选择模型类型">
            <el-option label="风险评估" value="风险评估" />
            <el-option label="信用评分" value="信用评分" />
            <el-option label="异常检测" value="异常检测" />
            <el-option label="预测分析" value="预测分析" />
          </el-select>
        </el-form-item>
        <el-form-item label="API地址">
          <el-input v-model="form.apiEndpoint" placeholder="请输入API地址" />
        </el-form-item>
        <el-form-item label="认证方式">
          <el-radio-group v-model="form.authType">
            <el-radio label="apiKey">API Key</el-radio>
            <el-radio label="oauth">OAuth</el-radio>
            <el-radio label="basic">Basic Auth</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="form.authType === 'apiKey'" label="API Key">
          <el-input v-model="form.apiKey" type="password" placeholder="请输入API Key" />
        </el-form-item>
        <el-form-item label="同步频率">
          <el-select v-model="form.syncFrequency" placeholder="请选择同步频率">
            <el-option label="实时" value="realtime" />
            <el-option label="每小时" value="hourly" />
            <el-option label="每天" value="daily" />
            <el-option label="每周" value="weekly" />
          </el-select>
        </el-form-item>
        <el-form-item label="数据映射配置">
          <el-input
            v-model="form.mapping"
            type="textarea"
            :rows="4"
            placeholder='请输入JSON格式的数据映射配置，例如: {"field1": "target_field1"}'
          />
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

const models = ref([
  {
    id: 1,
    name: '企业信用评分模型',
    provider: '阿里云',
    modelType: '信用评分',
    apiEndpoint: 'https://api.aliyun.com/credit-score/v1',
    lastSync: '2024-01-15 10:00:00',
    status: 'active',
    authType: 'apiKey'
  },
  {
    id: 2,
    name: '财务风险预测模型',
    provider: '腾讯云',
    modelType: '风险评估',
    apiEndpoint: 'https://api.tencent.com/risk-assess/v2',
    lastSync: '2024-01-15 09:00:00',
    status: 'active',
    authType: 'oauth'
  },
  {
    id: 3,
    name: '异常交易检测模型',
    provider: '百度智能云',
    modelType: '异常检测',
    apiEndpoint: 'https://api.baidu.com/anomaly/v1',
    lastSync: '2024-01-14 18:00:00',
    status: 'active',
    authType: 'apiKey'
  }
])

const dialogVisible = ref(false)
const dialogTitle = ref('添加接入配置')
const form = ref({
  name: '',
  provider: '',
  modelType: '',
  apiEndpoint: '',
  authType: 'apiKey',
  apiKey: '',
  syncFrequency: 'daily',
  mapping: ''
})

const getModelTypeColor = (type) => {
  const colorMap = {
    '风险评估': 'danger',
    '信用评分': 'primary',
    '异常检测': 'warning',
    '预测分析': 'success'
  }
  return colorMap[type] || 'info'
}

const handleAdd = () => {
  dialogTitle.value = '添加接入配置'
  form.value = {
    name: '',
    provider: '',
    modelType: '',
    apiEndpoint: '',
    authType: 'apiKey',
    apiKey: '',
    syncFrequency: 'daily',
    mapping: ''
  }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑接入配置'
  form.value = { ...row }
  dialogVisible.value = true
}

const handleTest = (row) => {
  ElMessage.success(`${row.name} 连接测试成功`)
}

const handleSync = (row) => {
  ElMessage.success(`正在同步 ${row.name} 的数据...`)
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除模型接入配置"${row.name}"吗?`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = models.value.findIndex((item) => item.id === row.id)
    models.value.splice(index, 1)
    ElMessage.success('删除成功')
  })
}

const handleSubmit = () => {
  if (dialogTitle.value === '添加接入配置') {
    models.value.push({
      id: Date.now(),
      ...form.value,
      lastSync: '-',
      status: 'active'
    })
    ElMessage.success('添加成功')
  } else {
    const index = models.value.findIndex((item) => item.id === form.value.id)
    models.value[index] = { ...models.value[index], ...form.value }
    ElMessage.success('更新成功')
  }
  dialogVisible.value = false
}
</script>

<style scoped lang="scss">
.third-party-models {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
