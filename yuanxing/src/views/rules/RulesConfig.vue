<template>
  <div class="rules-config">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>规则配置</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新建规则
          </el-button>
        </div>
      </template>

      <el-table :data="rules" stripe>
        <el-table-column prop="name" label="规则名称" width="200" />
        <el-table-column prop="type" label="规则类型" width="120">
          <template #default="{ row }">
            <el-tag>{{ row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="priority" label="优先级" width="100">
          <template #default="{ row }">
            <el-tag :type="getPriorityType(row.priority)">{{ row.priority }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              active-value="启用"
              inactive-value="停用"
              @change="handleStatusChange(row)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="triggerCount" label="触发次数" width="120" />
        <el-table-column label="操作" fixed="right" width="200">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleView(row)">查看</el-button>
            <el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 规则编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="800px">
      <el-form :model="form" label-width="120px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="规则名称">
              <el-input v-model="form.name" placeholder="请输入规则名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="规则类型">
              <el-select v-model="form.type" placeholder="请选择规则类型">
                <el-option label="阈值规则" value="阈值规则" />
                <el-option label="趋势规则" value="趋势规则" />
                <el-option label="关系规则" value="关系规则" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="优先级">
              <el-select v-model="form.priority" placeholder="请选择优先级">
                <el-option label="高" value="高" />
                <el-option label="中" value="中" />
                <el-option label="低" value="低" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态">
              <el-radio-group v-model="form.status">
                <el-radio label="启用">启用</el-radio>
                <el-radio label="停用">停用</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="监控指标">
          <el-select
            v-model="form.indicatorIds"
            multiple
            filterable
            remote
            reserve-keyword
            placeholder="请从指标中心选择监控指标"
            :remote-method="searchIndicators"
            :loading="indicatorLoading"
            @focus="handleIndicatorFocus"
          >
            <el-option
              v-for="indicator in availableIndicators"
              :key="indicator.id"
              :label="`${indicator.name}（${indicator.code}）`"
              :value="indicator.id"
            >
              <div class="indicator-option">
                <span class="indicator-name">{{ indicator.name }}</span>
                <el-tag size="small" :type="indicator.type === 'basic' ? 'success' : 'warning'">
                  {{ indicator.type === 'basic' ? '基础' : '衍生' }}
                </el-tag>
                <span class="indicator-code">{{ indicator.code }}</span>
              </div>
            </el-option>
          </el-select>
          <div class="form-tip">
            <el-icon><InfoFilled /></el-icon>
            从指标管理中心选择，支持搜索指标名称或编码
          </div>
        </el-form-item>

        <el-form-item label="规则描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入规则描述" />
        </el-form-item>

        <el-form-item label="规则配置">
          <el-tabs v-model="activeTab">
            <el-tab-pane label="阈值设置" name="threshold">
              <el-form-item label="上限值">
                <el-input-number v-model="form.maxValue" :min="0" />
              </el-form-item>
              <el-form-item label="下限值">
                <el-input-number v-model="form.minValue" :min="0" />
              </el-form-item>
            </el-tab-pane>
            <el-tab-pane label="趋势设置" name="trend">
              <el-form-item label="对比周期">
                <el-select v-model="form.period">
                  <el-option label="同比" value="yoy" />
                  <el-option label="环比" value="mom" />
                </el-select>
              </el-form-item>
              <el-form-item label="变化率(%)">
                <el-input-number v-model="form.changeRate" :min="-100" :max="100" />
              </el-form-item>
            </el-tab-pane>
          </el-tabs>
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
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { InfoFilled } from '@element-plus/icons-vue'
import { mockRules } from '@/utils/mockData'
import MetricService from '@/services/metricService'
// 导入预警规则配置
import {
  regulatoryIndicatorRules,
  liquidityRiskRules,
  operationalRiskRules,
  financialAlertRules
} from '@/config/alertRules'

// 将预警规则转换为表格数据格式
const convertAlertRulesToTableData = () => {
  const rules = []
  let id = 1

  // 1. 监管指标规则
  Object.values(regulatoryIndicatorRules).forEach(rule => {
    rules.push({
      id: id++,
      name: rule.name,
      code: rule.code,
      type: '阈值规则',
      category: '监管指标',
      priority: getPriorityFromThresholds(rule.thresholds),
      status: '启用',
      triggerCount: Math.floor(Math.random() * 500),
      description: rule.description,
      thresholds: rule.thresholds,
      frequency: rule.frequency,
      formula: rule.formula
    })
  })

  // 2. 流动性风险规则
  Object.values(liquidityRiskRules).forEach(rule => {
    rules.push({
      id: id++,
      name: rule.name,
      code: rule.code,
      type: '阈值规则',
      category: '流动性风险',
      priority: getPriorityFromThresholds(rule.thresholds),
      status: '启用',
      triggerCount: Math.floor(Math.random() * 300),
      description: rule.description,
      thresholds: rule.thresholds,
      frequency: rule.frequency,
      formula: rule.formula
    })
  })

  // 3. 操作风险规则
  Object.values(operationalRiskRules).forEach(rule => {
    rules.push({
      id: id++,
      name: rule.name,
      code: rule.code,
      type: rule.thresholds ? '阈值规则' : '条件规则',
      category: '操作风险',
      priority: '中',
      status: '启用',
      triggerCount: Math.floor(Math.random() * 200),
      description: rule.description,
      rules: rule.rules,
      frequency: rule.frequency
    })
  })

  // 4. 财务预警规则
  Object.values(financialAlertRules).forEach(rule => {
    rules.push({
      id: id++,
      name: rule.name,
      code: rule.code,
      type: '条件规则',
      category: '财务预警',
      priority: '高',
      status: '启用',
      triggerCount: Math.floor(Math.random() * 400),
      description: rule.description,
      conditions: rule.conditions
    })
  })

  return rules
}

// 根据阈值判断优先级
const getPriorityFromThresholds = (thresholds) => {
  if (!thresholds) return '中'
  const range = (thresholds.critical || thresholds.normal || 0) * 100
  if (range > 1000) return '高'
  if (range > 100) return '中'
  return '低'
}

// 加载预警规则
const alertRules = ref([])

// 合并规则数据：预警规则 + mock规则
const rules = computed(() => {
  return [...alertRules.value, ...mockRules]
})
const dialogVisible = ref(false)
const dialogTitle = ref('新建规则')
const activeTab = ref('threshold')
const indicatorLoading = ref(false)
const availableIndicators = ref([])

const form = ref({
  name: '',
  type: '',
  priority: '',
  status: '启用',
  indicatorIds: [],  // 改为存储指标ID
  indicators: [],  // 保留用于兼容旧数据
  description: '',
  maxValue: null,
  minValue: null,
  period: '',
  changeRate: null
})

// 从指标中心搜索指标
const searchIndicators = async (query) => {
  if (!query) {
    // 加载默认指标列表
    loadIndicators()
    return
  }

  indicatorLoading.value = true
  try {
    const response = await MetricService.getList({ keyword: query })
    if (response.code === 200) {
      availableIndicators.value = response.data
    }
  } catch (error) {
    ElMessage.error('加载指标失败')
  } finally {
    indicatorLoading.value = false
  }
}

// 加载指标列表
const loadIndicators = async () => {
  indicatorLoading.value = true
  try {
    const response = await MetricService.getList()
    if (response.code === 200) {
      availableIndicators.value = response.data
    }
  } catch (error) {
    ElMessage.error('加载指标失败')
  } finally {
    indicatorLoading.value = false
  }
}

// 聚焦时加载指标
const handleIndicatorFocus = () => {
  if (availableIndicators.value.length === 0) {
    loadIndicators()
  }
}

const getPriorityType = (priority) => {
  const map = { 高: 'danger', 中: 'warning', 低: 'info' }
  return map[priority] || 'info'
}

const handleAdd = () => {
  dialogTitle.value = '新建规则'
  form.value = {
    name: '',
    type: '',
    priority: '',
    status: '启用',
    indicators: [],
    description: '',
    maxValue: null,
    minValue: null,
    period: '',
    changeRate: null
  }
  dialogVisible.value = true
}

const handleView = (row) => {
  ElMessage.info(`查看规则: ${row.name}`)
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑规则'
  form.value = { ...row }
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除规则"${row.name}"吗?`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = rules.value.findIndex((item) => item.id === row.id)
    rules.value.splice(index, 1)
    ElMessage.success('删除成功')
  })
}

const handleStatusChange = (row) => {
  ElMessage.success(`规则"${row.name}"已${row.status}`)
}

const handleSubmit = () => {
  if (dialogTitle.value === '新建规则') {
    rules.value.push({
      id: Date.now(),
      ...form.value,
      triggerCount: 0
    })
    ElMessage.success('创建成功')
  } else {
    const index = rules.value.findIndex((item) => item.id === form.value.id)
    rules.value[index] = { ...rules.value[index], ...form.value }
    ElMessage.success('更新成功')
  }
  dialogVisible.value = false
}

// 初始化加载预警规则
onMounted(() => {
  alertRules.value = convertAlertRulesToTableData()
  console.log(`已加载 ${alertRules.value.length} 条预警规则`)
})
</script>

<style scoped lang="scss">
.rules-config {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .indicator-option {
    display: flex;
    align-items: center;
    gap: 8px;
    width: 100%;

    .indicator-name {
      flex: 1;
      font-weight: 500;
    }

    .indicator-code {
      font-size: 12px;
      color: #909399;
      margin-left: auto;
    }
  }

  .form-tip {
    display: flex;
    align-items: center;
    gap: 6px;
    margin-top: 8px;
    padding: 8px 12px;
    background: #f0f9ff;
    border-left: 3px solid #409eff;
    border-radius: 4px;
    font-size: 13px;
    color: #606266;
  }
}
</style>
