<template>
  <div class="topic-config">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>专题配置管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            创建专题
          </el-button>
        </div>
      </template>

      <el-table :data="topics" stripe>
        <el-table-column prop="name" label="专题名称" width="200" />
        <el-table-column prop="code" label="专题代码" width="150" />
        <el-table-column prop="description" label="专题描述" show-overflow-tooltip />
        <el-table-column prop="indicators" label="关联指标数" width="120">
          <template #default="{ row }">
            <el-tag type="primary">{{ row.indicators }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="rules" label="关联规则数" width="120">
          <template #default="{ row }">
            <el-tag type="success">{{ row.rules }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'active' ? 'success' : 'info'">
              {{ row.status === 'active' ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="updateTime" label="更新时间" width="180" />
        <el-table-column label="操作" fixed="right" width="300">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleConfig(row)">
              配置
            </el-button>
            <el-button link type="primary" size="small" @click="handleEdit(row)">
              编辑
            </el-button>
            <el-button link type="primary" size="small" @click="handleCopy(row)">
              复制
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
      <el-form :model="form" label-width="120px">
        <el-form-item label="专题名称">
          <el-input v-model="form.name" placeholder="请输入专题名称" />
        </el-form-item>
        <el-form-item label="专题代码">
          <el-input v-model="form.code" placeholder="请输入专题代码" />
        </el-form-item>
        <el-form-item label="专题描述">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="请输入专题描述"
          />
        </el-form-item>
        <el-form-item label="关联指标">
          <el-select v-model="form.selectedIndicators" multiple placeholder="请选择关联指标">
            <el-option label="资产负债率" value="资产负债率" />
            <el-option label="流动比率" value="流动比率" />
            <el-option label="净利润率" value="净利润率" />
            <el-option label="应收账款周转率" value="应收账款周转率" />
            <el-option label="存货周转率" value="存货周转率" />
          </el-select>
        </el-form-item>
        <el-form-item label="关联规则">
          <el-select v-model="form.selectedRules" multiple placeholder="请选择关联规则">
            <el-option label="财务异常检测" value="财务异常检测" />
            <el-option label="关联交易监控" value="关联交易监控" />
            <el-option label="资金流向分析" value="资金流向分析" />
            <el-option label="债务风险评估" value="债务风险评估" />
          </el-select>
        </el-form-item>
        <el-form-item label="数据权限">
          <el-checkbox-group v-model="form.dataPermissions">
            <el-checkbox label="财务数据">财务数据</el-checkbox>
            <el-checkbox label="交易数据">交易数据</el-checkbox>
            <el-checkbox label="资金数据">资金数据</el-checkbox>
            <el-checkbox label="税务数据">税务数据</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        <el-form-item label="展示方式">
          <el-radio-group v-model="form.displayType">
            <el-radio label="chart">图表展示</el-radio>
            <el-radio label="table">表格展示</el-radio>
            <el-radio label="both">图表+表格</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 配置对话框 -->
    <el-dialog v-model="configVisible" title="专题配置" width="900px">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="基本信息" name="basic">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="专题名称">{{ currentTopic.name }}</el-descriptions-item>
            <el-descriptions-item label="专题代码">{{ currentTopic.code }}</el-descriptions-item>
            <el-descriptions-item label="描述" :span="2">
              {{ currentTopic.description }}
            </el-descriptions-item>
            <el-descriptions-item label="关联指标">
              {{ currentTopic.indicators }}个
            </el-descriptions-item>
            <el-descriptions-item label="关联规则">{{ currentTopic.rules }}个</el-descriptions-item>
          </el-descriptions>
        </el-tab-pane>

        <el-tab-pane label="指标配置" name="indicators">
          <el-table :data="mockIndicators" stripe>
            <el-table-column prop="name" label="指标名称" />
            <el-table-column prop="code" label="指标代码" />
            <el-table-column prop="dataSource" label="数据来源" />
            <el-table-column label="操作" width="100">
              <template #default>
                <el-button link type="danger" size="small">移除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="规则配置" name="rules">
          <el-table :data="mockRules" stripe>
            <el-table-column prop="name" label="规则名称" />
            <el-table-column prop="type" label="规则类型" />
            <el-table-column prop="threshold" label="阈值" />
            <el-table-column label="操作" width="100">
              <template #default>
                <el-button link type="danger" size="small">移除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="展示配置" name="display">
          <el-form label-width="120px">
            <el-form-item label="展示方式">
              <el-radio-group v-model="currentTopic.displayType">
                <el-radio label="chart">图表展示</el-radio>
                <el-radio label="table">表格展示</el-radio>
                <el-radio label="both">图表+表格</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="图表类型">
              <el-checkbox-group v-model="currentTopic.chartTypes">
                <el-checkbox label="line">折线图</el-checkbox>
                <el-checkbox label="bar">柱状图</el-checkbox>
                <el-checkbox label="pie">饼图</el-checkbox>
                <el-checkbox label="radar">雷达图</el-checkbox>
              </el-checkbox-group>
            </el-form-item>
            <el-form-item label="刷新频率">
              <el-select v-model="currentTopic.refreshInterval" placeholder="请选择">
                <el-option label="实时" value="realtime" />
                <el-option label="每小时" value="hourly" />
                <el-option label="每天" value="daily" />
                <el-option label="手动" value="manual" />
              </el-select>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>

      <template #footer>
        <el-button @click="configVisible = false">关闭</el-button>
        <el-button type="primary" @click="handleSaveConfig">保存配置</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const topics = ref([
  {
    id: 1,
    name: '虚假贸易专题',
    code: 'TP_FALSE_TRADE',
    description: '监测和识别虚假贸易行为的专题分析',
    indicators: 12,
    rules: 8,
    status: 'active',
    updateTime: '2024-01-15 10:30:00',
    displayType: 'both',
    chartTypes: ['line', 'bar'],
    refreshInterval: 'daily'
  },
  {
    id: 2,
    name: '资金管理专题',
    code: 'TP_CAPITAL_MGMT',
    description: '企业资金流动和使用情况的分析专题',
    indicators: 15,
    rules: 10,
    status: 'active',
    updateTime: '2024-01-14 15:20:00',
    displayType: 'chart',
    chartTypes: ['line', 'pie'],
    refreshInterval: 'realtime'
  },
  {
    id: 3,
    name: '债务风险专题',
    code: 'TP_DEBT_RISK',
    description: '企业债务风险评估和预警专题',
    indicators: 18,
    rules: 12,
    status: 'active',
    updateTime: '2024-01-13 09:45:00',
    displayType: 'both',
    chartTypes: ['bar', 'radar'],
    refreshInterval: 'daily'
  },
  {
    id: 4,
    name: '财务问题专题',
    code: 'TP_FIN_ISSUES',
    description: '企业财务异常问题检测专题',
    indicators: 10,
    rules: 6,
    status: 'active',
    updateTime: '2024-01-12 14:10:00',
    displayType: 'table',
    chartTypes: ['bar'],
    refreshInterval: 'hourly'
  }
])

const mockIndicators = ref([
  { name: '交易金额', code: 'TRADE_AMOUNT', dataSource: 'ERP系统' },
  { name: '资金回流率', code: 'FUND_RETURN_RATE', dataSource: '资金系统' },
  { name: '关联交易占比', code: 'RELATED_TRADE_RATIO', dataSource: '交易系统' }
])

const mockRules = ref([
  { name: '大额交易监控', type: '交易规则', threshold: '1000万' },
  { name: '资金回流检测', type: '资金规则', threshold: '80%' },
  { name: '关联交易识别', type: '交易规则', threshold: '50%' }
])

const dialogVisible = ref(false)
const configVisible = ref(false)
const dialogTitle = ref('创建专题')
const activeTab = ref('basic')
const currentTopic = ref({})

const form = ref({
  name: '',
  code: '',
  description: '',
  selectedIndicators: [],
  selectedRules: [],
  dataPermissions: [],
  displayType: 'both'
})

const handleAdd = () => {
  dialogTitle.value = '创建专题'
  form.value = {
    name: '',
    code: '',
    description: '',
    selectedIndicators: [],
    selectedRules: [],
    dataPermissions: [],
    displayType: 'both'
  }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑专题'
  form.value = { ...row }
  dialogVisible.value = true
}

const handleCopy = (row) => {
  dialogTitle.value = '复制专题'
  form.value = {
    ...row,
    name: `${row.name} - 副本`,
    code: `${row.code}_COPY`
  }
  dialogVisible.value = true
}

const handleConfig = (row) => {
  currentTopic.value = row
  configVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除专题"${row.name}"吗?`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = topics.value.findIndex((item) => item.id === row.id)
    topics.value.splice(index, 1)
    ElMessage.success('删除成功')
  })
}

const handleSubmit = () => {
  if (dialogTitle.value === '创建专题' || dialogTitle.value === '复制专题') {
    topics.value.push({
      id: Date.now(),
      ...form.value,
      indicators: form.value.selectedIndicators.length,
      rules: form.value.selectedRules.length,
      status: 'active',
      updateTime: new Date().toLocaleString('zh-CN')
    })
    ElMessage.success('创建成功')
  } else {
    const index = topics.value.findIndex((item) => item.id === form.value.id)
    topics.value[index] = {
      ...topics.value[index],
      ...form.value,
      indicators: form.value.selectedIndicators.length,
      rules: form.value.selectedRules.length,
      updateTime: new Date().toLocaleString('zh-CN')
    }
    ElMessage.success('更新成功')
  }
  dialogVisible.value = false
}

const handleSaveConfig = () => {
  ElMessage.success('配置保存成功')
  configVisible.value = false
}
</script>

<style scoped lang="scss">
.topic-config {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
