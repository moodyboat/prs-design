<template>
  <div class="rules-market">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>规则集市</span>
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
        </div>
      </template>

      <el-row :gutter="20">
        <el-col :span="8" v-for="rule in filteredRules" :key="rule.id">
          <el-card shadow="hover" class="rule-card">
            <template #header>
              <div class="rule-header">
                <span class="rule-name">{{ rule.name }}</span>
                <el-tag size="small">{{ rule.category }}</el-tag>
              </div>
            </template>
            <div class="rule-content">
              <p class="rule-description">{{ rule.description }}</p>
              <div class="rule-meta">
                <el-tag size="small" type="info">{{ rule.type }}</el-tag>
                <el-rate v-model="rule.rating" disabled size="small" />
              </div>
              <div class="rule-actions">
                <el-button type="primary" size="small" @click="handleApply(rule)">
                  <el-icon><Plus /></el-icon>
                  应用规则
                </el-button>
                <el-button size="small" @click="handlePreview(rule)">预览</el-button>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        style="margin-top: 20px; justify-content: center"
      />
    </el-card>

    <!-- 规则预览对话框 -->
    <el-dialog v-model="previewVisible" title="规则预览" width="700px">
      <div v-if="currentRule">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="规则名称">{{ currentRule.name }}</el-descriptions-item>
          <el-descriptions-item label="分类">{{ currentRule.category }}</el-descriptions-item>
          <el-descriptions-item label="类型">{{ currentRule.type }}</el-descriptions-item>
          <el-descriptions-item label="描述">{{ currentRule.description }}</el-descriptions-item>
          <el-descriptions-item label="适用场景">
            {{ currentRule.scenario }}
          </el-descriptions-item>
          <el-descriptions-item label="参数配置">
            <el-table :data="currentRule.parameters" size="small">
              <el-table-column prop="name" label="参数名" width="150" />
              <el-table-column prop="type" label="类型" width="100" />
              <el-table-column prop="default" label="默认值" />
            </el-table>
          </el-descriptions-item>
        </el-descriptions>
      </div>
      <template #footer>
        <el-button @click="previewVisible = false">关闭</el-button>
        <el-button type="primary" @click="handleApply(currentRule)">应用规则</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
// 导入预警规则配置
import {
  regulatoryIndicatorRules,
  liquidityRiskRules,
  operationalRiskRules,
  financialAlertRules
} from '@/config/alertRules'

// 将预警规则转换为集市数据格式
const convertAlertRulesToMarketData = () => {
  const rules = []
  let id = 1

  // 1. 监管指标规则
  Object.values(regulatoryIndicatorRules).forEach(rule => {
    rules.push({
      id: id++,
      name: rule.name,
      category: '监管指标',
      type: '阈值规则',
      description: rule.description,
      scenario: `监控${rule.name}，${rule.formula}`,
      rating: 5,
      parameters: rule.thresholds ? Object.keys(rule.thresholds).map(key => ({
        name: key,
        type: '数值',
        default: rule.thresholds[key]
      })) : []
    })
  })

  // 2. 流动性风险规则
  Object.values(liquidityRiskRules).forEach(rule => {
    rules.push({
      id: id++,
      name: rule.name,
      category: '流动性风险',
      type: '阈值规则',
      description: rule.description,
      scenario: rule.formula,
      rating: 4,
      parameters: rule.thresholds ? Object.keys(rule.thresholds).map(key => ({
        name: key,
        type: '数值',
        default: rule.thresholds[key]
      })) : []
    })
  })

  // 3. 操作风险规则
  Object.values(operationalRiskRules).forEach(rule => {
    rules.push({
      id: id++,
      name: rule.name,
      category: '操作风险',
      type: rule.thresholds ? '阈值规则' : '条件规则',
      description: rule.description,
      scenario: '操作风险监控',
      rating: 4,
      parameters: rule.thresholds ? Object.keys(rule.thresholds).map(key => ({
        name: key,
        type: '数值',
        default: rule.thresholds[key]
      })) : []
    })
  })

  // 4. 财务预警规则
  Object.values(financialAlertRules).forEach(rule => {
    rules.push({
      id: id++,
      name: rule.name,
      category: '财务预警',
      type: '条件规则',
      description: rule.description,
      scenario: '财务风险监控',
      rating: rule.alertLevel === 'critical' ? 5 : 4,
      parameters: rule.conditions ? Object.keys(rule.conditions).map(key => ({
        name: key,
        type: '条件',
        default: rule.conditions[key]
      })) : []
    })
  })

  return rules
}

// 示例规则（原有）
const exampleRules = ref([
  {
    id: 1,
    name: '财务比率预警规则',
    category: '财务风险',
    type: '阈值规则',
    description: '监控流动比率、速动比率、资产负债率等关键财务指标',
    scenario: '适用于所有企业的财务风险监控',
    rating: 5,
    parameters: [
      { name: '流动比率下限', type: '数值', default: '1.5' },
      { name: '速动比率下限', type: '数值', default: '1.0' },
      { name: '资产负债率上限', type: '百分比', default: '70%' }
    ]
  },
  {
    id: 2,
    name: '现金流异常检测',
    category: '资金风险',
    type: '趋势规则',
    description: '检测经营性现金流、投资性现金流的异常波动',
    scenario: '适用于现金流波动较大的企业',
    rating: 4,
    parameters: [
      { name: '波动阈值', type: '百分比', default: '30%' },
      { name: '对比周期', type: '选项', default: '同比' }
    ]
  },
  {
    id: 3,
    name: '关联交易监控规则',
    category: '关联交易',
    type: '关系规则',
    description: '识别和监控关联方之间的交易行为',
    scenario: '适用于集团型企业',
    rating: 5,
    parameters: [
      { name: '交易金额阈值', type: '数值', default: '100万元' },
      { name: '关联方层级', type: '数值', default: '3' }
    ]
  },
  {
    id: 4,
    name: '大额支付预警',
    category: '资金风险',
    type: '阈值规则',
    description: '监控超过设定阈值的大额资金支付',
    scenario: '适用于所有企业的资金支付监控',
    rating: 4,
    parameters: [
      { name: '单笔支付限额', type: '数值', default: '50万元' },
      { name: '日累计限额', type: '数值', default: '200万元' }
    ]
  },
  {
    id: 5,
    name: '应收账款逾期预警',
    category: '经营风险',
    type: '阈值规则',
    description: '监控应收账款逾期情况和坏账风险',
    scenario: '适用于应收账款较多的企业',
    rating: 4,
    parameters: [
      { name: '逾期天数阈值', type: '数值', default: '90天' },
      { name: '逾期金额占比', type: '百分比', default: '10%' }
    ]
  },
  {
    id: 6,
    name: '库存周转异常监控',
    category: '经营风险',
    type: '趋势规则',
    description: '监控库存周转率异常变化',
    scenario: '适用于制造业和零售业',
    rating: 3,
    parameters: [
      { name: '周转率下限', type: '数值', default: '4' },
      { name: '变化幅度', type: '百分比', default: '20%' }
    ]
  }
])

// 预警规则
const alertRules = ref([])

// 合并所有规则
const marketRules = computed(() => {
  return [...alertRules.value, ...exampleRules.value]
})

const searchText = ref('')
const currentPage = ref(1)
const pageSize = ref(9)
const previewVisible = ref(false)
const currentRule = ref(null)

const filteredRules = computed(() => {
  if (!searchText.value) return marketRules.value
  return marketRules.value.filter(
    (rule) =>
      rule.name.includes(searchText.value) ||
      rule.category.includes(searchText.value) ||
      rule.description.includes(searchText.value)
  )
})

const total = computed(() => filteredRules.value.length)

const handlePreview = (rule) => {
  currentRule.value = rule
  previewVisible.value = true
}

const handleApply = (rule) => {
  ElMessage.success(`已应用规则: ${rule.name}`)
  previewVisible.value = false
}

// 初始化加载预警规则
onMounted(() => {
  alertRules.value = convertAlertRulesToMarketData()
  console.log(`已加载 ${alertRules.value.length} 条预警规则到规则集市`)
})
</script>

<style scoped lang="scss">
.rules-market {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .rule-card {
    margin-bottom: 20px;

    .rule-header {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .rule-name {
        font-weight: 600;
        font-size: 16px;
      }
    }

    .rule-content {
      .rule-description {
        color: #666;
        font-size: 14px;
        line-height: 1.6;
        margin-bottom: 15px;
        min-height: 60px;
      }

      .rule-meta {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 15px;
      }

      .rule-actions {
        display: flex;
        gap: 10px;
      }
    }
  }
}
</style>
