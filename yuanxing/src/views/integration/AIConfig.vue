<template>
  <div class="ai-config">
    <el-card shadow="hover">
      <template #header>
        <span>大模型配置</span>
      </template>

      <el-tabs v-model="activeTab">
        <el-tab-pane label="模型配置" name="model">
          <el-form :model="modelConfig" label-width="140px" style="max-width: 800px">
            <el-form-item label="AI模型提供商">
              <el-select v-model="modelConfig.provider">
                <el-option label="OpenAI" value="openai" />
                <el-option label="Azure OpenAI" value="azure" />
                <el-option label="文心一言" value="wenxin" />
                <el-option label="通义千问" value="tongyi" />
                <el-option label="本地部署" value="local" />
              </el-select>
            </el-form-item>

            <el-form-item label="API密钥">
              <el-input v-model="modelConfig.apiKey" type="password" show-password placeholder="请输入API密钥" />
            </el-form-item>

            <el-form-item label="API地址">
              <el-input v-model="modelConfig.apiUrl" placeholder="请输入API地址" />
            </el-form-item>

            <el-form-item label="模型名称">
              <el-select v-model="modelConfig.model">
                <el-option label="GPT-4" value="gpt-4" />
                <el-option label="GPT-3.5 Turbo" value="gpt-3.5-turbo" />
                <el-option label="Claude 3" value="claude-3" />
                <el-option label="文心大模型" value="ernie-bot" />
              </el-select>
            </el-form-item>

            <el-form-item label="温度参数">
              <el-slider v-model="modelConfig.temperature" :min="0" :max="2" :step="0.1" show-input />
              <span class="form-tip">控制生成文本的随机性，值越高越随机</span>
            </el-form-item>

            <el-form-item label="最大Token数">
              <el-input-number v-model="modelConfig.maxTokens" :min="100" :max="4000" />
            </el-form-item>

            <el-form-item label="超时时间(秒)">
              <el-input-number v-model="modelConfig.timeout" :min="10" :max="300" />
            </el-form-item>

            <el-form-item>
              <el-button type="primary" @click="handleTestConnection">测试连接</el-button>
              <el-button @click="handleSaveConfig">保存配置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="提示词管理" name="prompt">
          <div class="prompt-list">
            <div class="prompt-header">
              <span>提示词模板</span>
              <el-button type="primary" @click="handleAddPrompt">
                <el-icon><Plus /></el-icon>
                新建提示词
              </el-button>
            </div>

            <el-table :data="prompts" stripe>
              <el-table-column prop="name" label="名称" width="200" />
              <el-table-column prop="category" label="分类" width="120">
                <template #default="{ row }">
                  <el-tag>{{ row.category }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="content" label="内容" show-overflow-tooltip />
              <el-table-column prop="updateTime" label="更新时间" width="180" />
              <el-table-column label="操作" fixed="right" width="150">
                <template #default="{ row }">
                  <el-button link type="primary" size="small" @click="handleEditPrompt(row)">
                    编辑
                  </el-button>
                  <el-button link type="danger" size="small" @click="handleDeletePrompt(row)">
                    删除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>

        <el-tab-pane label="使用统计" name="stats">
          <el-row :gutter="20">
            <el-col :span="6" v-for="stat in stats" :key="stat.label">
              <div class="stat-card">
                <div class="stat-value">{{ stat.value }}</div>
                <div class="stat-label">{{ stat.label }}</div>
              </div>
            </el-col>
          </el-row>

          <el-card shadow="never" class="mt-20">
            <template #header>Token使用趋势</template>
            <div ref="tokenChartRef" style="height: 300px"></div>
          </el-card>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 提示词编辑对话框 -->
    <el-dialog v-model="promptVisible" title="编辑提示词" width="700px">
      <el-form :model="promptForm" label-width="100px">
        <el-form-item label="名称">
          <el-input v-model="promptForm.name" placeholder="请输入提示词名称" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="promptForm.category" placeholder="请选择分类">
            <el-option label="数据分析" value="数据分析" />
            <el-option label="报告生成" value="报告生成" />
            <el-option label="风险识别" value="风险识别" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="提示词内容">
          <el-input
            v-model="promptForm.content"
            type="textarea"
            :rows="8"
            placeholder="请输入提示词内容，可以使用{{变量}}的方式定义变量"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="promptVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSavePrompt">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'

const activeTab = ref('model')
const promptVisible = ref(false)
const tokenChartRef = ref()
let tokenChart = null

const modelConfig = ref({
  provider: 'openai',
  apiKey: '',
  apiUrl: 'https://api.openai.com/v1',
  model: 'gpt-3.5-turbo',
  temperature: 0.7,
  maxTokens: 2000,
  timeout: 60
})

const prompts = ref([
  {
    id: 1,
    name: '财务分析报告生成',
    category: '报告生成',
    content: '请根据以下财务数据生成分析报告：{{data}}，重点关注：{{focus}}',
    updateTime: '2024-01-15 10:30:00'
  },
  {
    id: 2,
    name: '风险识别提示词',
    category: '风险识别',
    content: '分析以下企业的风险因素：{{companyInfo}}，行业：{{industry}}',
    updateTime: '2024-01-14 16:20:00'
  },
  {
    id: 3,
    name: '数据异常检测',
    category: '数据分析',
    content: '检测以下数据中的异常值：{{data}}，标准：{{standard}}',
    updateTime: '2024-01-13 09:15:00'
  }
])

const stats = [
  { label: '今日调用次数', value: '1,234' },
  { label: '今日Token使用', value: '234,567' },
  { label: '成功率', value: '99.2%' },
  { label: '平均响应时间', value: '1.2s' }
]

const promptForm = ref({
  name: '',
  category: '',
  content: ''
})

const handleTestConnection = () => {
  ElMessage.success('正在测试连接...')
  setTimeout(() => {
    ElMessage.success('连接测试成功')
  }, 1000)
}

const handleSaveConfig = () => {
  ElMessage.success('配置已保存')
}

const handleAddPrompt = () => {
  promptForm.value = {
    name: '',
    category: '',
    content: ''
  }
  promptVisible.value = true
}

const handleEditPrompt = (row) => {
  promptForm.value = { ...row }
  promptVisible.value = true
}

const handleSavePrompt = () => {
  if (promptForm.value.id) {
    const index = prompts.value.findIndex((p) => p.id === promptForm.value.id)
    prompts.value[index] = { ...promptForm.value, updateTime: new Date().toLocaleString() }
  } else {
    prompts.value.push({
      id: Date.now(),
      ...promptForm.value,
      updateTime: new Date().toLocaleString()
    })
  }
  promptVisible.value = false
  ElMessage.success('提示词已保存')
}

const handleDeletePrompt = (row) => {
  const index = prompts.value.findIndex((p) => p.id === row.id)
  prompts.value.splice(index, 1)
  ElMessage.success('提示词已删除')
}

const initTokenChart = () => {
  tokenChart = echarts.init(tokenChartRef.value)
  const option = {
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
    },
    yAxis: { type: 'value' },
    series: [
      {
        name: 'Token使用量',
        type: 'bar',
        data: [32000, 45000, 38000, 52000, 48000, 25000, 18000],
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#83bff6' },
            { offset: 0.5, color: '#188df0' },
            { offset: 1, color: '#188df0' }
          ])
        }
      }
    ]
  }
  tokenChart.setOption(option)
}

const handleResize = () => {
  tokenChart?.resize()
}

onMounted(() => {
  if (tokenChartRef.value) {
    setTimeout(() => {
      initTokenChart()
    }, 100)
  }
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  tokenChart?.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped lang="scss">
.ai-config {
  .form-tip {
    font-size: 12px;
    color: #999;
    margin-left: 10px;
  }

  .prompt-list {
    .prompt-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 16px;
    }
  }

  .stat-card {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border-radius: 8px;
    padding: 20px;
    text-align: center;
    color: #fff;

    .stat-value {
      font-size: 28px;
      font-weight: 600;
      margin-bottom: 8px;
    }

    .stat-label {
      font-size: 14px;
      opacity: 0.9;
    }
  }
}
</style>
