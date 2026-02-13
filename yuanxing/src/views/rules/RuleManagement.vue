<template>
  <div class="rule-management">
    <el-card shadow="hover">
      <el-row :gutter="20">
        <!-- 左侧：规则目录树 -->
        <el-col :span="6">
          <div class="rule-tree-panel">
            <div class="panel-header">
              <span>规则目录</span>
              <el-button type="primary" size="small" @click="handleAddRule">
                <el-icon><Plus /></el-icon>
                新建规则
              </el-button>
            </div>

            <el-tree
              ref="ruleTreeRef"
              :data="ruleTreeData"
              :props="treeProps"
              :highlight-current="true"
              node-key="id"
              default-expand-all
              @node-click="handleNodeClick"
              class="rule-tree"
            >
              <template #default="{ node, data }">
                <div class="tree-node">
                  <el-icon v-if="data.type === 'category'"><Folder /></el-icon>
                  <el-icon v-else-if="data.type === 'subtype'"><FolderOpened /></el-icon>
                  <el-icon v-else><Document /></el-icon>
                  <span class="node-label">{{ node.label }}</span>
                  <el-badge v-if="data.count" :value="data.count" class="node-badge" />
                </div>
              </template>
            </el-tree>
          </div>
        </el-col>

        <!-- 右侧：规则列表 -->
        <el-col :span="18">
          <div class="rule-list-panel">
            <div class="panel-header">
              <div class="header-left">
                <span class="current-path">{{ currentPath }}</span>
                <el-tag v-if="selectedCategory" type="info" size="small">
                  {{ selectedCategory.ruleCount || 0 }} 条规则
                </el-tag>
              </div>
              <div class="header-right">
                <el-input
                  v-model="searchText"
                  placeholder="搜索规则"
                  style="width: 250px"
                  clearable
                >
                  <template #prefix>
                    <el-icon><Search /></el-icon>
                  </template>
                </el-input>
                <el-button-group>
                  <el-button :type="viewMode === 'list' ? 'primary' : ''" @click="viewMode = 'list'">
                    <el-icon><List /></el-icon>
                    列表
                  </el-button>
                  <el-button :type="viewMode === 'card' ? 'primary' : ''" @click="viewMode = 'card'">
                    <el-icon><Grid /></el-icon>
                    卡片
                  </el-button>
                </el-button-group>
              </div>
            </div>

            <!-- 列表视图 -->
            <div v-if="viewMode === 'list'" class="list-view">
              <el-table :data="filteredRules" stripe>
                <el-table-column prop="code" label="规则代码" width="120" />
                <el-table-column prop="name" label="规则名称" width="200" />
                <el-table-column prop="type" label="规则类型" width="120">
                  <template #default="{ row }">
                    <el-tag size="small">{{ row.type }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="category" label="分类" width="120" />
                <el-table-column prop="priority" label="优先级" width="100">
                  <template #default="{ row }">
                    <el-tag :type="getPriorityType(row.priority)" size="small">
                      {{ row.priority }}
                    </el-tag>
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
                <el-table-column label="操作" fixed="right" width="220">
                  <template #default="{ row }">
                    <el-button link type="primary" size="small" @click="handleView(row)">查看</el-button>
                    <el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
                    <el-button link type="success" size="small" @click="handleCopy(row)">复制</el-button>
                    <el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>

            <!-- 卡片视图 -->
            <div v-else class="card-view">
              <el-row :gutter="20">
                <el-col :span="8" v-for="rule in filteredRules" :key="rule.id">
                  <el-card shadow="hover" class="rule-card">
                    <template #header>
                      <div class="rule-card-header">
                        <div>
                          <div class="rule-name">{{ rule.name }}</div>
                          <div class="rule-code">{{ rule.code }}</div>
                        </div>
                        <el-tag :type="getPriorityType(rule.priority)" size="small">
                          {{ rule.priority }}
                        </el-tag>
                      </div>
                    </template>
                    <div class="rule-card-content">
                      <p class="rule-description">{{ rule.description }}</p>
                      <div class="rule-meta">
                        <el-tag size="small" type="info">{{ rule.type }}</el-tag>
                        <el-tag size="small">{{ rule.category }}</el-tag>
                        <span class="trigger-count">触发 {{ rule.triggerCount }} 次</span>
                      </div>
                      <div class="rule-actions">
                        <el-button type="primary" size="small" @click="handleView(row)">查看详情</el-button>
                        <el-button size="small" @click="handleEdit(rule)">编辑</el-button>
                        <el-switch
                          v-model="rule.status"
                          active-value="启用"
                          inactive-value="停用"
                          @change="handleStatusChange(rule)"
                        />
                      </div>
                    </div>
                  </el-card>
                </el-col>
              </el-row>
            </div>

            <el-pagination
              v-model:current-page="currentPage"
              v-model:page-size="pageSize"
              :total="filteredRules.length"
              layout="total, prev, pager, next"
              style="margin-top: 20px; justify-content: center"
            />
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 规则查看对话框 -->
    <el-dialog v-model="viewDialogVisible" title="规则详情" width="900px">
      <div v-if="currentRule">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="规则代码">{{ currentRule.code }}</el-descriptions-item>
          <el-descriptions-item label="规则名称">{{ currentRule.name }}</el-descriptions-item>
          <el-descriptions-item label="规则类型">{{ currentRule.type }}</el-descriptions-item>
          <el-descriptions-item label="分类">{{ currentRule.category }}</el-descriptions-item>
          <el-descriptions-item label="优先级">
            <el-tag :type="getPriorityType(currentRule.priority)">{{ currentRule.priority }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="currentRule.status === '启用' ? 'success' : 'info'">
              {{ currentRule.status }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="监测频率" :span="2">
            {{ currentRule.frequency || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="计算公式" :span="2">
            {{ currentRule.formula || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="规则描述" :span="2">
            {{ currentRule.description }}
          </el-descriptions-item>
        </el-descriptions>

        <!-- 阈值配置 -->
        <div v-if="currentRule.thresholds" class="threshold-section">
          <h4>阈值配置</h4>
          <el-table :data="formatThresholds(currentRule.thresholds)" size="small">
            <el-table-column prop="level" label="级别" width="120">
              <template #default="{ row }">
                <el-tag :type="getThresholdType(row.level)">{{ row.level }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="value" label="阈值" />
            <el-table-column prop="description" label="说明" />
          </el-table>
        </div>

        <!-- 条件配置 -->
        <div v-if="currentRule.conditions" class="conditions-section">
          <h4>条件配置</h4>
          <el-table :data="formatConditions(currentRule.conditions)" size="small">
            <el-table-column prop="key" label="条件字段" width="200" />
            <el-table-column prop="value" label="条件值" />
          </el-table>
        </div>
      </div>
      <template #footer>
        <el-button @click="viewDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="handleEdit(currentRule)">编辑规则</el-button>
      </template>
    </el-dialog>

    <!-- 规则编辑对话框 -->
    <el-dialog v-model="editDialogVisible" :title="editDialogTitle" width="800px">
      <el-form :model="form" label-width="120px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="规则代码">
              <el-input v-model="form.code" placeholder="如：R001" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="规则名称">
              <el-input v-model="form.name" placeholder="请输入规则名称" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="规则类型">
              <el-select v-model="form.type" placeholder="请选择">
                <el-option label="阈值规则" value="阈值规则" />
                <el-option label="趋势规则" value="趋势规则" />
                <el-option label="关系规则" value="关系规则" />
                <el-option label="条件规则" value="条件规则" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="所属分类">
              <el-cascader
                v-model="form.categoryPath"
                :options="categoryOptions"
                :props="{ expandTrigger: 'hover' }"
                clearable
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="优先级">
              <el-select v-model="form.priority" placeholder="请选择">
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

        <el-form-item label="监测频率">
          <el-select v-model="form.frequency" placeholder="请选择">
            <el-option label="实时" value="realtime" />
            <el-option label="日报" value="daily" />
            <el-option label="周报" value="weekly" />
            <el-option label="月报" value="monthly" />
            <el-option label="季报" value="quarterly" />
          </el-select>
        </el-form-item>

        <el-form-item label="计算公式">
          <el-input v-model="form.formula" placeholder="请输入计算公式" />
        </el-form-item>

        <el-form-item label="规则描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入规则描述" />
        </el-form-item>

        <!-- 阈值设置 -->
        <el-form-item label="阈值配置" v-if="form.type === '阈值规则'">
          <el-row :gutter="10">
            <el-col :span="6">
              <el-input v-model="form.critical" placeholder="严重阈值" />
              <div class="threshold-label">严重</div>
            </el-col>
            <el-col :span="6">
              <el-input v-model="form.alert" placeholder="报警阈值" />
              <div class="threshold-label">报警</div>
            </el-col>
            <el-col :span="6">
              <el-input v-model="form.warning" placeholder="预警阈值" />
              <div class="threshold-label">预警</div>
            </el-col>
            <el-col :span="6">
              <el-input v-model="form.normal" placeholder="正常阈值" />
              <div class="threshold-label">正常</div>
            </el-col>
          </el-row>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  regulatoryIndicatorRules,
  regulatoryRatingRules,
  liquidityRiskRules,
  operationalRiskRules,
  financialAlertRules,
  creditRatingDowngradeRules,
  overdueRiskRules
} from '@/config/alertRules'
import { mockRules } from '@/utils/mockData'

// 视图模式
const viewMode = ref('list')
const searchText = ref('')
const currentPage = ref(1)
const pageSize = ref(12)

// 树形数据
const ruleTreeRef = ref()
const currentPath = ref('全部规则')
const selectedCategory = ref(null)

// 对话框
const viewDialogVisible = ref(false)
const editDialogVisible = ref(false)
const editDialogTitle = ref('新建规则')
const currentRule = ref(null)

// 表单数据
const form = ref({
  code: '',
  name: '',
  type: '',
  category: '',
  categoryPath: [],
  priority: '',
  status: '启用',
  frequency: '',
  formula: '',
  description: '',
  critical: null,
  alert: null,
  warning: null,
  normal: null
})

// 分类选项（用于级联选择器）
const categoryOptions = [
  {
    value: 'comprehensive',
    label: '全面风险管理',
    children: [
      {
        value: 'regulatory',
        label: '监管指标',
        children: [
          { value: 'capital', label: '资本充足' },
          { value: 'liquidity', label: '流动性' },
          { value: 'asset_quality', label: '资产质量' }
        ]
      },
      {
        value: 'credit',
        label: '信用风险',
        children: [
          { value: 'migration', label: '迁徙率' },
          { value: 'concentration', label: '集中度' }
        ]
      },
      {
        value: 'market',
        label: '市场风险',
        children: [
          { value: 'var', label: 'VaR' },
          { value: 'sensitivity', label: '敏感度' }
        ]
      },
      {
        value: 'liquidity',
        label: '流动性风险',
        children: [
          { value: 'lcr', label: 'LCR' },
          { value: 'nsfr', label: 'NSFR' }
        ]
      },
      {
        value: 'operational',
        label: '操作风险',
        children: [
          { value: 'large_transaction', label: '大额交易' },
          { value: 'account', label: '账户监测' }
        ]
      },
      {
        value: 'financial',
        label: '财务预警'
      }
    ]
  },
  {
    value: 'regulatory',
    label: '穿透式监管',
    children: [
      { value: 'related_party', label: '关联交易' },
      { value: 'fund_flow', label: '资金流向' },
      { value: 'false_trade', label: '虚假贸易' },
      { value: 'equity', label: '股权穿透' },
      { value: 'contract', label: '合同履约' }
    ]
  },
  {
    value: 'custom',
    label: '自定义规则'
  }
]

// 构建规则树数据
const buildRuleTreeData = () => {
  const tree = [
    {
      id: 'all',
      label: '全部规则',
      type: 'root',
      ruleCount: 0,
      children: []
    }
  ]

  // 统计规则数量
  let totalCount = 0

  // 1. 全面风险管理
  const comprehensiveNode = {
    id: 'comprehensive',
    label: '全面风险管理',
    type: 'category',
    count: 0,
    children: []
  }

  // 监管指标
  const regulatoryNode = {
    id: 'comprehensive-regulatory',
    label: '监管指标',
    type: 'subtype',
    count: Object.keys(regulatoryIndicatorRules).length + Object.keys(regulatoryRatingRules).length,
    categoryId: 'regulatory'
  }
  comprehensiveNode.children.push(regulatoryNode)
  totalCount += regulatoryNode.count

  // 信用风险
  const creditNode = {
    id: 'comprehensive-credit',
    label: '信用风险',
    type: 'subtype',
    count: Object.keys(creditRatingDowngradeRules).length,
    categoryId: 'credit'
  }
  comprehensiveNode.children.push(creditNode)
  totalCount += creditNode.count

  // 市场风险
  const marketNode = {
    id: 'comprehensive-market',
    label: '市场风险',
    type: 'subtype',
    count: 0,
    categoryId: 'market'
  }
  comprehensiveNode.children.push(marketNode)

  // 流动性风险
  const liquidityNode = {
    id: 'comprehensive-liquidity',
    label: '流动性风险',
    type: 'subtype',
    count: Object.keys(liquidityRiskRules).length,
    categoryId: 'liquidity'
  }
  comprehensiveNode.children.push(liquidityNode)
  totalCount += liquidityNode.count

  // 操作风险
  const operationalNode = {
    id: 'comprehensive-operational',
    label: '操作风险',
    type: 'subtype',
    count: Object.keys(operationalRiskRules).length,
    categoryId: 'operational'
  }
  comprehensiveNode.children.push(operationalNode)
  totalCount += operationalNode.count

  // 财务预警
  const financialNode = {
    id: 'comprehensive-financial',
    label: '财务预警',
    type: 'subtype',
    count: Object.keys(financialAlertRules).length,
    categoryId: 'financial'
  }
  comprehensiveNode.children.push(financialNode)
  totalCount += financialNode.count

  comprehensiveNode.count = totalCount
  tree[0].children.push(comprehensiveNode)

  // 2. 穿透式监管
  const penetratingRegulatoryNode = {
    id: 'regulatory',
    label: '穿透式监管',
    type: 'category',
    count: 0,
    children: [
      { id: 'regulatory-related_party', label: '关联交易', type: 'subtype', count: 0, categoryId: 'related_party' },
      { id: 'regulatory-fund_flow', label: '资金流向', type: 'subtype', count: 0, categoryId: 'fund_flow' },
      { id: 'regulatory-false_trade', label: '虚假贸易', type: 'subtype', count: 0, categoryId: 'false_trade' },
      { id: 'regulatory-equity', label: '股权穿透', type: 'subtype', count: 0, categoryId: 'equity' },
      { id: 'regulatory-contract', label: '合同履约', type: 'subtype', count: 0, categoryId: 'contract' }
    ]
  }
  tree[0].children.push(penetratingRegulatoryNode)

  // 3. 自定义规则
  const customNode = {
    id: 'custom',
    label: '自定义规则',
    type: 'category',
    count: mockRules.length,
    children: [],
    categoryId: 'custom'
  }
  tree[0].children.push(customNode)

  tree[0].ruleCount = totalCount + mockRules.length

  return tree
}

const ruleTreeData = ref(buildRuleTreeData())

// 树组件配置
const treeProps = {
  children: 'children',
  label: 'label'
}

// 转换预警规则为统一格式
const convertAlertRulesToTableData = () => {
  const rules = []
  let id = 1

  // 监管指标
  Object.values(regulatoryIndicatorRules).forEach(rule => {
    rules.push({
      id: id++,
      code: rule.code,
      name: rule.name,
      type: '阈值规则',
      category: '监管指标',
      categoryId: 'regulatory',
      priority: getPriorityFromThresholds(rule.thresholds),
      status: '启用',
      triggerCount: Math.floor(Math.random() * 500),
      description: rule.description,
      thresholds: rule.thresholds,
      frequency: rule.frequency,
      formula: rule.formula
    })
  })

  // 监管评级
  Object.values(regulatoryRatingRules).forEach(rule => {
    rules.push({
      id: id++,
      code: rule.code,
      name: rule.name,
      type: '评分规则',
      category: '监管指标',
      categoryId: 'regulatory',
      priority: '高',
      status: '启用',
      triggerCount: Math.floor(Math.random() * 300),
      description: rule.description,
      thresholds: rule.thresholds,
      frequency: rule.frequency
    })
  })

  // 流动性风险
  Object.values(liquidityRiskRules).forEach(rule => {
    rules.push({
      id: id++,
      code: rule.code,
      name: rule.name,
      type: '阈值规则',
      category: '流动性风险',
      categoryId: 'liquidity',
      priority: getPriorityFromThresholds(rule.thresholds),
      status: '启用',
      triggerCount: Math.floor(Math.random() * 300),
      description: rule.description,
      thresholds: rule.thresholds,
      frequency: rule.frequency,
      formula: rule.formula
    })
  })

  // 操作风险
  Object.values(operationalRiskRules).forEach(rule => {
    rules.push({
      id: id++,
      code: rule.code,
      name: rule.name,
      type: rule.thresholds ? '阈值规则' : '条件规则',
      category: '操作风险',
      categoryId: 'operational',
      priority: '中',
      status: '启用',
      triggerCount: Math.floor(Math.random() * 200),
      description: rule.description,
      rules: rule.rules,
      frequency: rule.frequency
    })
  })

  // 财务预警
  Object.values(financialAlertRules).forEach(rule => {
    rules.push({
      id: id++,
      code: rule.code,
      name: rule.name,
      type: '条件规则',
      category: '财务预警',
      categoryId: 'financial',
      priority: '高',
      status: '启用',
      triggerCount: Math.floor(Math.random() * 400),
      description: rule.description,
      conditions: rule.conditions
    })
  })

  // 信用评级下迁
  Object.values(creditRatingDowngradeRules).forEach(rule => {
    rules.push({
      id: id++,
      code: rule.code,
      name: rule.name,
      type: '条件规则',
      category: '信用风险',
      categoryId: 'credit',
      priority: '高',
      status: '启用',
      triggerCount: Math.floor(Math.random() * 200),
      description: rule.description,
      conditions: rule.conditions
    })
  })

  // Mock规则作为自定义规则
  mockRules.forEach(rule => {
    rules.push({
      ...rule,
      category: '自定义',
      categoryId: 'custom'
    })
  })

  return rules
}

const allRules = ref([])

// 根据阈值判断优先级
const getPriorityFromThresholds = (thresholds) => {
  if (!thresholds) return '中'
  return '高'
}

// 过滤后的规则列表
const filteredRules = computed(() => {
  let rules = allRules.value

  // 按分类筛选
  if (selectedCategory.value && selectedCategory.value.categoryId) {
    rules = rules.filter(r => r.categoryId === selectedCategory.value.categoryId)
  }

  // 按搜索文本筛选
  if (searchText.value) {
    const text = searchText.value.toLowerCase()
    rules = rules.filter(r =>
      r.name?.toLowerCase().includes(text) ||
      r.code?.toLowerCase().includes(text) ||
      r.description?.toLowerCase().includes(text)
    )
  }

  // 分页
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return rules.slice(start, end)
})

// 树节点点击
const handleNodeClick = (data) => {
  selectedCategory.value = data
  if (data.type === 'root') {
    currentPath.value = '全部规则'
    selectedCategory.value = null
  } else {
    currentPath.value = data.label
  }
  currentPage.value = 1
}

// 获取优先级标签类型
const getPriorityType = (priority) => {
  const map = { 高: 'danger', 中: 'warning', 低: 'info' }
  return map[priority] || 'info'
}

// 获取阈值标签类型
const getThresholdType = (level) => {
  const map = {
    critical: 'danger',
    alert: 'danger',
    warning: 'warning',
    normal: 'success'
  }
  return map[level] || 'info'
}

// 格式化阈值数据
const formatThresholds = (thresholds) => {
  const levelNames = {
    critical: '严重',
    alert: '报警',
    warning: '预警',
    normal: '正常'
  }
  return Object.entries(thresholds).map(([key, value]) => ({
    level: levelNames[key] || key,
    value: value,
    description: `当前值${key === 'normal' ? '≥' : '≤'} ${value}`
  }))
}

// 格式化条件数据
const formatConditions = (conditions) => {
  return Object.entries(conditions).map(([key, value]) => ({
    key: key,
    value: JSON.stringify(value)
  }))
}

// 操作处理
const handleAddRule = () => {
  editDialogTitle.value = '新建规则'
  form.value = {
    code: '',
    name: '',
    type: '',
    category: '',
    categoryPath: [],
    priority: '',
    status: '启用',
    frequency: '',
    formula: '',
    description: '',
    critical: null,
    alert: null,
    warning: null,
    normal: null
  }
  editDialogVisible.value = true
}

const handleView = (row) => {
  currentRule.value = row
  viewDialogVisible.value = true
}

const handleEdit = (row) => {
  editDialogTitle.value = '编辑规则'
  form.value = { ...row }
  editDialogVisible.value = true
}

const handleCopy = (row) => {
  editDialogTitle.value = '复制规则'
  form.value = {
    ...row,
    id: undefined,
    code: `${row.code}-COPY`,
    name: `${row.name} (副本)`
  }
  editDialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除规则"${row.name}"吗?`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = allRules.value.findIndex((item) => item.id === row.id)
    allRules.value.splice(index, 1)
    ElMessage.success('删除成功')
  })
}

const handleStatusChange = (row) => {
  ElMessage.success(`规则"${row.name}"已${row.status}`)
}

const handleSubmit = () => {
  if (editDialogTitle.value === '新建规则') {
    allRules.value.unshift({
      id: Date.now(),
      ...form.value,
      triggerCount: 0
    })
    ElMessage.success('创建成功')
  } else {
    const index = allRules.value.findIndex((item) => item.id === form.value.id)
    allRules.value[index] = { ...allRules.value[index], ...form.value }
    ElMessage.success('更新成功')
  }
  editDialogVisible.value = false
}

// 初始化
onMounted(() => {
  allRules.value = convertAlertRulesToTableData()
  console.log(`已加载 ${allRules.value.length} 条规则`)
})
</script>

<style scoped lang="scss">
.rule-management {
  .rule-tree-panel {
    border-right: 1px solid #ebeef5;
    padding-right: 20px;

    .panel-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 20px;
      font-size: 16px;
      font-weight: 600;
    }

    .rule-tree {
      :deep(.el-tree-node__content) {
        height: 36px;
        border-radius: 4px;

        &:hover {
          background-color: #f5f7fa;
        }
      }

      .tree-node {
        display: flex;
        align-items: center;
        gap: 6px;
        flex: 1;

        .node-label {
          flex: 1;
        }

        .node-badge {
          margin-left: auto;
        }
      }
    }
  }

  .rule-list-panel {
    .panel-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 20px;

      .header-left {
        display: flex;
        align-items: center;
        gap: 12px;

        .current-path {
          font-size: 16px;
          font-weight: 600;
        }
      }

      .header-right {
        display: flex;
        gap: 12px;
      }
    }

    .card-view {
      .rule-card {
        margin-bottom: 20px;

        .rule-card-header {
          display: flex;
          justify-content: space-between;
          align-items: flex-start;

          .rule-name {
            font-weight: 600;
            font-size: 15px;
            margin-bottom: 4px;
          }

          .rule-code {
            font-size: 12px;
            color: #909399;
          }
        }

        .rule-card-content {
          .rule-description {
            color: #666;
            font-size: 14px;
            line-height: 1.6;
            margin-bottom: 15px;
            min-height: 60px;
          }

          .rule-meta {
            display: flex;
            gap: 8px;
            align-items: center;
            margin-bottom: 15px;

            .trigger-count {
              margin-left: auto;
              font-size: 13px;
              color: #909399;
            }
          }

          .rule-actions {
            display: flex;
            gap: 10px;
            align-items: center;
          }
        }
      }
    }

    .threshold-section,
    .conditions-section {
      margin-top: 20px;

      h4 {
        margin-bottom: 12px;
        font-size: 15px;
        font-weight: 600;
      }
    }

    .threshold-label {
      font-size: 12px;
      color: #909399;
      text-align: center;
      margin-top: 4px;
    }
  }
}
</style>
