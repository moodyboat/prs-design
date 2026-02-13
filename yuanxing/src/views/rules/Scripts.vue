<template>
  <div class="scripts">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>脚本与调度管理</span>
          <el-button type="primary" @click="handleAddScript">
            <el-icon><Plus /></el-icon>
            新建脚本
          </el-button>
        </div>
      </template>

      <!-- Tab标签页 -->
      <el-tabs v-model="activeTab" class="tabs">
        <!-- 脚本管理Tab -->
        <el-tab-pane label="脚本管理" name="scripts">
          <!-- 工具栏 -->
          <div class="toolbar">
            <el-select v-model="scriptFilter.language" placeholder="语言" clearable style="width: 120px">
              <el-option label="Python" value="Python" />
              <el-option label="SQL" value="SQL" />
              <el-option label="JavaScript" value="JavaScript" />
            </el-select>
            <el-input v-model="scriptFilter.keyword" placeholder="搜索脚本" clearable style="width: 200px">
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
          </div>

          <!-- 脚本列表 -->
          <el-table :data="filteredScripts" stripe>
            <el-table-column prop="name" label="脚本名称" width="200" />
            <el-table-column prop="language" label="语言" width="100">
              <template #default="{ row }">
                <el-tag :type="getLanguageColor(row.language)">{{ row.language }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="description" label="描述" min-width="250" show-overflow-tooltip />
            <el-table-column prop="lastRun" label="最后运行时间" width="180" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === '成功' ? 'success' : 'danger'">{{ row.status }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" fixed="right" width="250">
              <template #default="{ row }">
                <el-button link type="primary" size="small" @click="handleEditScript(row)">
                  编辑
                </el-button>
                <el-button link type="success" size="small" @click="handleRunScript(row)">
                  运行
                </el-button>
                <el-button link type="primary" size="small" @click="handleCreateSchedule(row)">
                  创建调度
                </el-button>
                <el-button link type="danger" size="small" @click="handleDeleteScript(row)">
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <!-- 调度管理Tab -->
        <el-tab-pane name="schedules">
          <template #label>
            <span class="tab-label">
              调度管理
              <el-badge v-if="runningScheduleCount > 0" :value="runningScheduleCount" class="tab-badge" />
            </span>
          </template>

          <!-- 工具栏 -->
          <div class="toolbar">
            <el-select v-model="scheduleFilter.type" placeholder="任务类型" clearable style="width: 140px">
              <el-option label="规则执行" value="规则执行" />
              <el-option label="数据推送" value="数据推送" />
              <el-option label="报告生成" value="报告生成" />
              <el-option label="预警扫描" value="预警扫描" />
            </el-select>
            <el-select v-model="scheduleFilter.scheduleStatus" placeholder="状态" clearable style="width: 120px">
              <el-option label="运行中" value="running" />
              <el-option label="已停用" value="stopped" />
            </el-select>
          </div>

          <!-- 调度列表 -->
          <el-table :data="filteredSchedules" stripe>
            <el-table-column prop="name" label="任务名称" width="200" />
            <el-table-column prop="type" label="任务类型" width="120">
              <template #default="{ row }">
                <el-tag :type="getTypeColor(row.type)">{{ row.type }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="scriptName" label="关联脚本" width="180" show-overflow-tooltip />
            <el-table-column prop="schedule" label="调度策略" width="150" />
            <el-table-column prop="lastRun" label="最后执行" width="180" />
            <el-table-column prop="nextRun" label="下次执行" width="180" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === 'running' ? 'success' : 'info'">
                  {{ row.status === 'running' ? '运行中' : '已停用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" fixed="right" width="280">
              <template #default="{ row }">
                <el-button link type="success" size="small" @click="handleExecuteSchedule(row)">
                  立即执行
                </el-button>
                <el-button link type="primary" size="small" @click="handleViewScheduleLog(row)">
                  执行日志
                </el-button>
                <el-button link type="primary" size="small" @click="handleEditSchedule(row)">
                  编辑
                </el-button>
                <el-button
                  link
                  :type="row.status === 'running' ? 'warning' : 'success'"
                  size="small"
                  @click="handleToggleSchedule(row)"
                >
                  {{ row.status === 'running' ? '停用' : '启用' }}
                </el-button>
                <el-button link type="danger" size="small" @click="handleDeleteSchedule(row)">
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 脚本编辑对话框 -->
    <el-dialog v-model="scriptDialogVisible" :title="scriptDialogTitle" width="900px">
      <el-form :model="scriptForm" label-width="120px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="脚本名称" required>
              <el-input v-model="scriptForm.name" placeholder="请输入脚本名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="语言" required>
              <el-select v-model="scriptForm.language" placeholder="请选择语言">
                <el-option label="Python" value="Python" />
                <el-option label="SQL" value="SQL" />
                <el-option label="JavaScript" value="JavaScript" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="脚本描述">
          <el-input v-model="scriptForm.description" placeholder="请输入脚本描述" />
        </el-form-item>
        <el-form-item label="脚本内容" required>
          <el-input
            v-model="scriptForm.content"
            type="textarea"
            :rows="15"
            placeholder="请输入脚本内容"
            style="font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', monospace; font-size: 13px;"
          />
        </el-form-item>
        <el-form-item label="参数说明">
          <el-input
            v-model="scriptForm.parameters"
            type="textarea"
            :rows="2"
            placeholder="例如：start_date(开始日期), end_date(结束日期)"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="scriptDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitScript">保存</el-button>
      </template>
    </el-dialog>

    <!-- 调度配置对话框 -->
    <el-dialog v-model="scheduleDialogVisible" :title="scheduleDialogTitle" width="700px">
      <el-form :model="scheduleForm" label-width="120px">
        <el-form-item label="任务名称" required>
          <el-input v-model="scheduleForm.name" placeholder="请输入任务名称" />
        </el-form-item>
        <el-form-item label="任务类型" required>
          <el-select v-model="scheduleForm.type" placeholder="请选择任务类型">
            <el-option label="规则执行" value="规则执行" />
            <el-option label="数据推送" value="数据推送" />
            <el-option label="报告生成" value="报告生成" />
            <el-option label="预警扫描" value="预警扫描" />
          </el-select>
        </el-form-item>
        <el-form-item label="关联脚本" required>
          <el-select v-model="scheduleForm.scriptId" placeholder="请选择脚本">
            <el-option
              v-for="script in scripts"
              :key="script.id"
              :label="`${script.name} (${script.language})`"
              :value="script.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="调度策略" required>
          <el-radio-group v-model="scheduleForm.scheduleType">
            <el-radio label="cron">Cron表达式</el-radio>
            <el-radio label="interval">间隔执行</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="scheduleForm.scheduleType === 'cron'" label="Cron表达式" required>
          <el-input v-model="scheduleForm.cron" placeholder="例如：0 0 2 * * ? (每天凌晨2点)" />
          <div class="cron-helper">
            <el-button size="small" @click="setCronPreset('daily')">每天</el-button>
            <el-button size="small" @click="setCronPreset('weekly')">每周</el-button>
            <el-button size="small" @click="setCronPreset('hourly')">每小时</el-button>
          </div>
          <el-alert type="info" :closable="false" style="margin-top: 10px">
            <template #title>
              Cron格式：秒 分 时 日 月 周<br>
              示例：0 0 2 * * ? = 每天凌晨2点；0 0 8 ? * MON = 每周一上午8点
            </template>
          </el-alert>
        </el-form-item>
        <el-form-item v-else label="执行间隔" required>
          <el-input-number v-model="scheduleForm.interval" :min="1" :max="720" />
          <el-select v-model="scheduleForm.intervalUnit" style="margin-left: 10px; width: 100px">
            <el-option label="分钟" value="minute" />
            <el-option label="小时" value="hour" />
            <el-option label="天" value="day" />
          </el-select>
        </el-form-item>
        <el-form-item label="推送目标">
          <el-checkbox-group v-model="scheduleForm.targets">
            <el-checkbox label="邮件">邮件</el-checkbox>
            <el-checkbox label="短信">短信</el-checkbox>
            <el-checkbox label="系统通知">系统通知</el-checkbox>
            <el-checkbox label="微信">微信</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        <el-form-item label="接收人">
          <el-select
            v-model="scheduleForm.receivers"
            multiple
            filterable
            allow-create
            placeholder="请选择或输入接收人"
          >
            <el-option label="张三" value="张三" />
            <el-option label="李四" value="李四" />
            <el-option label="财务部" value="财务部" />
            <el-option label="风控部" value="风控部" />
          </el-select>
        </el-form-item>
        <el-form-item label="任务描述">
          <el-input v-model="scheduleForm.description" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="scheduleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitSchedule">保存</el-button>
      </template>
    </el-dialog>

    <!-- 执行日志对话框 -->
    <el-dialog v-model="logVisible" title="执行日志" width="800px">
      <el-timeline>
        <el-timeline-item
          v-for="(log, index) in executionLogs"
          :key="index"
          :timestamp="log.timestamp"
          placement="top"
          :type="log.status === '成功' ? 'success' : 'danger'"
        >
          <el-card>
            <p><strong>执行时间：</strong>{{ log.timestamp }}</p>
            <p><strong>执行结果：</strong>{{ log.status }}</p>
            <p><strong>输出信息：</strong>{{ log.message }}</p>
            <p v-if="log.duration"><strong>执行耗时：</strong>{{ log.duration }}</p>
          </el-card>
        </el-timeline-item>
      </el-timeline>
      <el-empty v-if="executionLogs.length === 0" description="暂无执行日志" />
      <template #footer>
        <el-button @click="logVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'

// Tab页
const activeTab = ref('scripts')

// 脚本数据
const scripts = ref([
  {
    id: 1,
    name: '资产负债率计算',
    language: 'Python',
    description: '计算企业资产负债率，超过70%触发预警',
    lastRun: '2024-01-15 10:30:00',
    status: '成功',
    parameters: 'total_assets(总资产), total_liabilities(总负债)',
    content: 'def calculate_debt_ratio(total_assets, total_liabilities):\n    if total_assets == 0:\n        return 0\n    return (total_liabilities / total_assets) * 100\n\n# 主程序\nratio = calculate_debt_ratio(1000000, 785000)\nprint(f"资产负债率: {ratio}%")'
  },
  {
    id: 2,
    name: '异常交易检测',
    language: 'SQL',
    description: '检测异常交易行为，金额超过平均值3倍',
    lastRun: '2024-01-15 09:15:00',
    status: '成功',
    parameters: 'threshold(阈值倍数)',
    content: 'SELECT \n    t.transaction_id,\n    t.amount,\n    t.counterparty,\n    t.transaction_time\nFROM transactions t\nWHERE t.amount > (\n    SELECT AVG(amount) * 3 FROM transactions\n)\nORDER BY t.amount DESC;'
  },
  {
    id: 3,
    name: '数据清洗脚本',
    language: 'Python',
    description: '清洗和标准化数据，处理缺失值和异常值',
    lastRun: '2024-01-14 16:45:00',
    status: '失败',
    parameters: 'data_source(数据源), threshold(阈值)',
    content: 'import pandas as pd\nimport numpy as np\n\ndef clean_data(df, threshold=3):\n    # 删除缺失值\n    df = df.dropna()\n    \n    # 处理异常值\n    for col in df.select_dtypes(include=[np.number]).columns:\n        mean = df[col].mean()\n        std = df[col].std()\n        df = df[abs(df[col] - mean) <= threshold * std]\n    \n    return df\n\n# 使用示例\n# df = pd.read_csv("data.csv")\n# cleaned_df = clean_data(df)'
  },
  {
    id: 4,
    name: '关联关系分析',
    language: 'JavaScript',
    description: '分析企业关联关系，构建关系图谱',
    lastRun: '2024-01-13 14:20:00',
    status: '成功',
    parameters: 'entity_id(主体ID), depth(关联深度)',
    content: 'function analyzeRelations(entityId, depth = 2) {\n  const relations = [];\n  \n  // 查询直接关联\n  const directRelations = queryDirectRelations(entityId);\n  relations.push(...directRelations);\n  \n  // 递归查询间接关联\n  if (depth > 1) {\n    for (const relation of directRelations) {\n      const indirect = analyzeRelations(relation.targetId, depth - 1);\n      relations.push(...indirect);\n    }\n  }\n  \n  return relations;\n}'
  }
])

// 调度数据
const schedules = ref([
  {
    id: 1,
    name: '每日财务异常扫描',
    type: '预警扫描',
    scriptId: 1,
    scriptName: '资产负债率计算',
    schedule: '每天 02:00',
    scheduleType: 'cron',
    cron: '0 0 2 * * ?',
    lastRun: '2024-01-15 02:00:00',
    nextRun: '2024-01-16 02:00:00',
    status: 'running',
    targets: ['邮件', '系统通知'],
    receivers: ['张三', '李四'],
    description: '每天凌晨2点扫描财务异常'
  },
  {
    id: 2,
    name: '关联交易周报',
    type: '报告生成',
    scriptId: 2,
    scriptName: '异常交易检测',
    schedule: '每周一 08:00',
    scheduleType: 'cron',
    cron: '0 0 8 ? * MON',
    lastRun: '2024-01-08 08:00:00',
    nextRun: '2024-01-15 08:00:00',
    status: 'running',
    targets: ['邮件'],
    receivers: ['财务部', '风控部'],
    description: '每周一生成关联交易周报'
  },
  {
    id: 3,
    name: '资金流向实时监控',
    type: '规则执行',
    scriptId: 2,
    scriptName: '异常交易检测',
    schedule: '每小时',
    scheduleType: 'interval',
    interval: 1,
    intervalUnit: 'hour',
    lastRun: '2024-01-15 10:00:00',
    nextRun: '2024-01-15 11:00:00',
    status: 'running',
    targets: ['系统通知'],
    receivers: ['风控部'],
    description: '每小时监控资金流向'
  },
  {
    id: 4,
    name: '数据质量检查',
    type: '预警扫描',
    scriptId: 3,
    scriptName: '数据清洗脚本',
    schedule: '每6小时',
    scheduleType: 'interval',
    interval: 6,
    intervalUnit: 'hour',
    lastRun: '2024-01-15 08:00:00',
    nextRun: '2024-01-15 14:00:00',
    status: 'stopped',
    targets: ['系统通知'],
    receivers: ['数据管理员'],
    description: '检查数据质量'
  }
])

// 筛选条件
const scriptFilter = ref({
  language: '',
  keyword: ''
})

const scheduleFilter = ref({
  type: '',
  scheduleStatus: ''
})

// 对话框状态
const scriptDialogVisible = ref(false)
const scheduleDialogVisible = ref(false)
const logVisible = ref(false)
const scriptDialogTitle = ref('新建脚本')
const scheduleDialogTitle = ref('添加调度任务')

// 脚本表单
const scriptForm = ref({
  name: '',
  language: 'Python',
  description: '',
  content: '',
  parameters: ''
})

// 调度表单
const scheduleForm = ref({
  name: '',
  type: '',
  scriptId: '',
  scheduleType: 'cron',
  cron: '',
  interval: 1,
  intervalUnit: 'hour',
  targets: [],
  receivers: [],
  description: ''
})

// 执行日志
const executionLogs = ref([])

// 计算属性
const filteredScripts = computed(() => {
  let result = scripts.value

  if (scriptFilter.value.language) {
    result = result.filter(item => item.language === scriptFilter.value.language)
  }

  if (scriptFilter.value.keyword) {
    const keyword = scriptFilter.value.keyword.toLowerCase()
    result = result.filter(item =>
      item.name.toLowerCase().includes(keyword) ||
      item.description.toLowerCase().includes(keyword)
    )
  }

  return result
})

const filteredSchedules = computed(() => {
  let result = schedules.value

  if (scheduleFilter.value.type) {
    result = result.filter(item => item.type === scheduleFilter.value.type)
  }

  if (scheduleFilter.value.scheduleStatus) {
    result = result.filter(item => item.status === scheduleFilter.value.scheduleStatus)
  }

  return result
})

const runningScheduleCount = computed(() => {
  return schedules.value.filter(s => s.status === 'running').length
})

// 辅助函数
const getLanguageColor = (language) => {
  const map = {
    'Python': 'success',
    'SQL': 'warning',
    'JavaScript': 'primary'
  }
  return map[language] || 'info'
}

const getTypeColor = (type) => {
  const map = {
    '规则执行': 'primary',
    '数据推送': 'success',
    '报告生成': 'warning',
    '预警扫描': 'danger'
  }
  return map[type] || 'info'
}

// 脚本操作
const handleAddScript = () => {
  scriptDialogTitle.value = '新建脚本'
  scriptForm.value = {
    name: '',
    language: 'Python',
    description: '',
    content: '',
    parameters: ''
  }
  scriptDialogVisible.value = true
}

const handleEditScript = (row) => {
  scriptDialogTitle.value = '编辑脚本'
  scriptForm.value = { ...row }
  scriptDialogVisible.value = true
}

const handleRunScript = (row) => {
  ElMessage.success(`正在运行脚本: ${row.name}`)
  // 模拟运行
  setTimeout(() => {
    ElMessage.success(`脚本"${row.name}"运行完成`)
  }, 2000)
}

const handleCreateSchedule = (row) => {
  activeTab.value = 'schedules'
  scheduleDialogTitle.value = '添加调度任务'
  scheduleForm.value = {
    name: `调度-${row.name}`,
    type: '规则执行',
    scriptId: row.id,
    scheduleType: 'cron',
    cron: '0 0 2 * * ?',
    interval: 1,
    intervalUnit: 'hour',
    targets: [],
    receivers: [],
    description: `自动调度执行脚本: ${row.name}`
  }
  scheduleDialogVisible.value = true
}

const handleDeleteScript = (row) => {
  ElMessageBox.confirm(`确定要删除脚本"${row.name}"吗?`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = scripts.value.findIndex((item) => item.id === row.id)
    scripts.value.splice(index, 1)
    ElMessage.success('删除成功')
  })
}

const handleSubmitScript = () => {
  if (!scriptForm.value.name || !scriptForm.value.content) {
    ElMessage.warning('请填写脚本名称和内容')
    return
  }

  if (scriptDialogTitle.value === '新建脚本') {
    scripts.value.push({
      id: Date.now(),
      ...scriptForm.value,
      lastRun: '-',
      status: '未运行'
    })
    ElMessage.success('脚本创建成功')
  } else {
    const index = scripts.value.findIndex(item => item.id === scriptForm.value.id)
    scripts.value[index] = { ...scriptForm.value }
    ElMessage.success('脚本更新成功')
  }

  scriptDialogVisible.value = false
}

// 调度操作
const handleAddSchedule = () => {
  scheduleDialogTitle.value = '添加调度任务'
  scheduleForm.value = {
    name: '',
    type: '规则执行',
    scriptId: '',
    scheduleType: 'cron',
    cron: '0 0 2 * * ?',
    interval: 1,
    intervalUnit: 'hour',
    targets: [],
    receivers: [],
    description: ''
  }
  scheduleDialogVisible.value = true
}

const handleEditSchedule = (row) => {
  scheduleDialogTitle.value = '编辑调度任务'
  scheduleForm.value = { ...row, receivers: row.receivers?.split(', ') || [] }
  scheduleDialogVisible.value = true
}

const handleExecuteSchedule = (row) => {
  ElMessage.success(`正在立即执行调度任务: ${row.name}`)
}

const handleViewScheduleLog = (row) => {
  // 模拟执行日志
  executionLogs.value = [
    {
      timestamp: '2024-01-15 02:00:00',
      status: '成功',
      message: '脚本执行成功，处理1000条数据',
      duration: '2.5秒'
    },
    {
      timestamp: '2024-01-14 02:00:00',
      status: '成功',
      message: '脚本执行成功，处理950条数据',
      duration: '2.3秒'
    },
    {
      timestamp: '2024-01-13 02:00:00',
      status: '失败',
      message: '脚本执行失败：数据库连接超时',
      duration: '30秒'
    }
  ]
  logVisible.value = true
}

const handleToggleSchedule = (row) => {
  const action = row.status === 'running' ? '停用' : '启用'
  ElMessageBox.confirm(`确定要${action}调度任务"${row.name}"吗?`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    row.status = row.status === 'running' ? 'stopped' : 'running'
    ElMessage.success(`调度任务已${action}`)
  })
}

const handleDeleteSchedule = (row) => {
  ElMessageBox.confirm(`确定要删除调度任务"${row.name}"吗?`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = schedules.value.findIndex((item) => item.id === row.id)
    schedules.value.splice(index, 1)
    ElMessage.success('删除成功')
  })
}

const handleSubmitSchedule = () => {
  if (!scheduleForm.value.name || !scheduleForm.value.scriptId) {
    ElMessage.warning('请填写任务名称并选择脚本')
    return
  }

  // 查找脚本名称
  const script = scripts.value.find(s => s.id === scheduleForm.value.scriptId)

  if (scheduleDialogTitle.value === '添加调度任务') {
    schedules.value.push({
      id: Date.now(),
      ...scheduleForm.value,
      scriptName: script?.name || '',
      receivers: scheduleForm.value.receivers.join(', '),
      lastRun: '-',
      nextRun: '待定',
      status: 'running'
    })
    ElMessage.success('调度任务创建成功')
  } else {
    const index = schedules.value.findIndex(item => item.id === scheduleForm.value.id)
    schedules.value[index] = {
      ...schedules.value[index],
      ...scheduleForm.value,
      scriptName: script?.name || schedules.value[index].scriptName,
      receivers: scheduleForm.value.receivers.join(', ')
    }
    ElMessage.success('调度任务更新成功')
  }

  scheduleDialogVisible.value = false
}

const setCronPreset = (type) => {
  const presets = {
    'daily': '0 0 2 * * ?',
    'weekly': '0 0 8 ? * MON',
    'hourly': '0 0 * * * ?'
  }
  scheduleForm.value.cron = presets[type]
  ElMessage.success(`已设置${type === 'daily' ? '每天' : type === 'weekly' ? '每周' : '每小时'}调度`)
}
</script>

<style scoped lang="scss">
.scripts {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .tabs {
    ::v-deep(.el-tabs__content) {
      padding-top: 20px;
    }

    .tab-label {
      display: flex;
      align-items: center;
      gap: 5px;

      .tab-badge {
        margin-left: 5px;
      }
    }
  }

  .toolbar {
    margin-bottom: 20px;
    padding: 15px;
    background: #f5f7fa;
    border-radius: 4px;
    display: flex;
    gap: 10px;
    flex-wrap: wrap;

    .el-select,
    .el-input {
      margin-bottom: 0;
    }
  }

  .cron-helper {
    margin-top: 10px;
    display: flex;
    gap: 10px;
  }
}
</style>
