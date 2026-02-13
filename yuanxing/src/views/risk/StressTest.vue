<template>
  <div class="stress-test">
    <!-- 顶部操作栏 -->
    <el-card shadow="hover" class="header-card">
      <div class="card-header">
        <div class="title-section">
          <h2>流动性压力测试</h2>
          <p class="subtitle">多场景流动性风险压力测试与分析</p>
        </div>
        <div class="action-section">
          <el-button @click="loadScenarios">
            <el-icon><Refresh /></el-icon>
            加载场景
          </el-button>
          <el-button type="primary" @click="runTest">
            <el-icon><VideoPlay /></el-icon>
            运行测试
          </el-button>
          <el-button type="success" @click="exportReport">
            <el-icon><Document /></el-icon>
            导出报告
          </el-button>
        </div>
      </div>
    </el-card>

    <!-- 场景配置 -->
    <el-card shadow="hover" class="config-card">
      <template #header>
        <div class="section-header">
          <span>测试场景配置</span>
          <el-button type="primary" size="small" @click="addScenario">
            <el-icon><Plus /></el-icon>
            新增场景
          </el-button>
        </div>
      </template>

      <el-table :data="scenarios" stripe border>
        <el-table-column prop="name" label="场景名称" width="200" />
        <el-table-column prop="type" label="场景类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getScenarioTypeColor(row.type)">{{ row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="场景描述" show-overflow-tooltip />
        <el-table-column prop="probability" label="发生概率" width="100">
          <template #default="{ row }">
            {{ row.probability }}
          </template>
        </el-table-column>
        <el-table-column prop="severity" label="影响程度" width="100">
          <template #default="{ row }">
            <el-rate v-model="row.severity" disabled show-score text-color="#ff9900" />
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-switch v-model="row.enabled" @change="toggleScenario(row)" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="configScenario(row)">
              配置
            </el-button>
            <el-button link type="primary" size="small" @click="runSingleTest(row)">
              运行
            </el-button>
            <el-button link type="danger" size="small" @click="deleteScenario(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 测试结果 -->
    <el-card shadow="hover" class="result-card" v-if="testResults.length > 0">
      <template #header>
        <div class="section-header">
          <span>测试结果分析</span>
          <el-radio-group v-model="resultView" size="small">
            <el-radio-button label="summary">汇总视图</el-radio-button>
            <el-radio-button label="detail">详细视图</el-radio-button>
          </el-radio-group>
        </div>
      </template>

      <!-- 汇总视图 -->
      <div v-if="resultView === 'summary'" class="summary-view">
        <!-- 关键指标对比 -->
        <el-row :gutter="20" class="metrics-row">
          <el-col :xs="12" :sm="8" :md="6" v-for="metric in summaryMetrics" :key="metric.id">
            <el-card class="metric-card" :class="`metric-${metric.status}`">
              <div class="metric-content">
                <div class="metric-title">{{ metric.name }}</div>
                <div class="metric-value baseline">基准：{{ metric.baseline }}</div>
                <div class="metric-value stressed">压力：{{ metric.stressed }}</div>
                <div class="metric-diff" :class="metric.diffClass">
                  <el-icon><component :is="metric.diffIcon" /></el-icon>
                  {{ metric.diff }}
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>

        <!-- 图表展示 -->
        <el-row :gutter="20" class="charts-row">
          <el-col :span="12">
            <el-card>
              <template #header><span>现金流缺口对比</span></template>
              <div ref="cashFlowGapRef" class="chart-container"></div>
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card>
              <template #header><span>流动性覆盖率对比</span></template>
              <div ref="liquidityCoverageRef" class="chart-container"></div>
            </el-card>
          </el-col>
        </el-row>

        <el-row :gutter="20" class="charts-row">
          <el-col :span="24">
            <el-card>
              <template #header><span>多场景流动性覆盖率趋势对比</span></template>
              <div ref="multiScenarioRef" class="chart-container"></div>
            </el-card>
          </el-col>
        </el-row>
      </div>

      <!-- 详细视图 -->
      <div v-else class="detail-view">
        <el-table :data="testResults" stripe border>
          <el-table-column prop="scenarioName" label="场景名称" width="180" fixed />
          <el-table-column prop="liquidityRatio" label="流动性比例(%)" width="140">
            <template #default="{ row }">
              <span :class="getDiffClass(row.liquidityRatioDiff)">
                {{ row.liquidityRatioBaseline }} → {{ row.liquidityRatio }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="liquidityCoverage" label="流动性覆盖率(%)" width="140">
            <template #default="{ row }">
              <span :class="getDiffClass(row.liquidityCoverageDiff)">
                {{ row.liquidityCoverageBaseline }} → {{ row.liquidityCoverage }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="cashFlowGap" label="现金流缺口(亿元)" width="150">
            <template #default="{ row }">
              <span :class="getDiffClass(row.cashFlowGapDiff, true)">
                {{ row.cashFlowGapBaseline }} → {{ row.cashFlowGap }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="netCapitalOutflow" label="净资本流出(亿元)" width="150" />
          <el-table-column prop="fundingGap" label="融资缺口(亿元)" width="150" />
          <el-table-column prop="result" label="测试结果" width="100">
            <template #default="{ row }">
              <el-tag :type="getResultType(row.result)">{{ row.result }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="recommendation" label="建议措施" show-overflow-tooltip />
          <el-table-column label="操作" width="100" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" size="small" @click="viewResultDetail(row)">
                详情
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>

    <!-- 场景配置对话框 -->
    <el-dialog v-model="configDialogVisible" :title="configDialogTitle" width="600px">
      <el-form :model="scenarioForm" label-width="140px">
        <el-form-item label="场景名称">
          <el-input v-model="scenarioForm.name" placeholder="请输入场景名称" />
        </el-form-item>
        <el-form-item label="场景类型">
          <el-select v-model="scenarioForm.type" placeholder="请选择场景类型">
            <el-option label="轻度冲击" value="light" />
            <el-option label="中度冲击" value="moderate" />
            <el-option label="重度冲击" value="severe" />
            <el-option label="极端冲击" value="extreme" />
          </el-select>
        </el-form-item>
        <el-form-item label="发生概率">
          <el-slider v-model="scenarioForm.probabilityValue" :marks="{ 0: '0%', 20: '20%', 50: '50%', 100: '100%' }" :format-tooltip="val => val + '%'"></el-slider>
        </el-form-item>
        <el-form-item label="场景描述">
          <el-input v-model="scenarioForm.description" type="textarea" :rows="3" placeholder="请描述场景内容" />
        </el-form-item>
        <el-divider content-position="left">冲击参数配置</el-divider>
        <el-form-item label="存款流失率">
          <el-input-number v-model="scenarioForm.depositOutflow" :min="0" :max="100" placeholder="%" />
          <span class="unit">%</span>
        </el-form-item>
        <el-form-item label="资产缩水">
          <el-input-number v-model="scenarioForm.assetShrinkage" :min="0" :max="100" placeholder="%" />
          <span class="unit">%</span>
        </el-form-item>
        <el-form-item label="融资成本上升">
          <el-input-number v-model="scenarioForm.fundingCostRise" :min="0" :max="20" placeholder="基点" />
          <span class="unit">BP</span>
        </el-form-item>
        <el-form-item label="同业融资受限">
          <el-switch v-model="scenarioForm.interbankRestriction" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="configDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveScenarioConfig">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, VideoPlay, Document, Plus, Search, ArrowUp, ArrowDown } from '@element-plus/icons-vue'
import * as echarts from 'echarts'

const resultView = ref('summary')
const configDialogVisible = ref(false)
const configDialogTitle = ref('')

// 场景数据
const scenarios = ref([
  {
    id: 1,
    name: '轻度存款流失',
    type: 'light',
    description: '存款流失率10%，资产缩水5%',
    probability: 20,
    probabilityValue: 20,
    severity: 2,
    enabled: true,
    depositOutflow: 10,
    assetShrinkage: 5,
    fundingCostRise: 0,
    interbankRestriction: false
  },
  {
    id: 2,
    name: '中度存款流失',
    type: 'moderate',
    description: '存款流失率20%，资产缩水10%',
    probability: 10,
    probabilityValue: 10,
    severity: 3,
    enabled: true,
    depositOutflow: 20,
    assetShrinkage: 10,
    fundingCostRise: 0,
    interbankRestriction: false
  },
  {
    id: 3,
    name: '重度存款流失',
    type: 'severe',
    description: '存款流失率35%，资产缩水20%，融资成本上升50BP',
    probability: 2,
    probabilityValue: 2,
    severity: 4,
    enabled: true,
    depositOutflow: 35,
    assetShrinkage: 20,
    fundingCostRise: 50,
    interbankRestriction: true
  },
  {
    id: 4,
    name: '极端流动性危机',
    type: 'extreme',
    description: '存款流失率50%，资产缩水30%，同业融资冻结',
    probability: 0.5,
    probabilityValue: 0.5,
    severity: 5,
    enabled: false,
    depositOutflow: 50,
    assetShrinkage: 30,
    fundingCostRise: 100,
    interbankRestriction: true
  }
])

// 测试结果
const testResults = ref([])

// 汇总指标
const summaryMetrics = ref([
  {
    id: 1,
    name: '流动性比例',
    baseline: '62.8%',
    stressed: '52.3%',
    diff: '-10.5%',
    diffClass: 'negative',
    diffIcon: 'ArrowDown',
    status: 'warning'
  },
  {
    id: 2,
    name: '流动性覆盖率',
    baseline: '135.6%',
    stressed: '108.5%',
    diff: '-27.1%',
    diffClass: 'negative',
    diffIcon: 'ArrowDown',
    status: 'danger'
  },
  {
    id: 3,
    name: '现金流缺口',
    baseline: '150.5',
    stressed: '-80.2',
    diff: '-230.7',
    diffClass: 'negative',
    diffIcon: 'ArrowDown',
    status: 'danger'
  },
  {
    id: 4,
    name: '净资本流出',
    baseline: '0',
    stressed: '-85.5',
    diff: '-85.5',
    diffClass: 'negative',
    diffIcon: 'ArrowDown',
    status: 'danger'
  }
])

// 场景表单
const scenarioForm = reactive({
  name: '',
  type: 'light',
  probabilityValue: 20,
  description: '',
  depositOutflow: 10,
  assetShrinkage: 5,
  fundingCostRise: 0,
  interbankRestriction: false
})

// 图表引用
const cashFlowGapRef = ref()
const liquidityCoverageRef = ref()
const multiScenarioRef = ref()

let cashFlowGapChart = null
let liquidityCoverageChart = null
let multiScenarioChart = null

// 获取场景类型颜色
const getScenarioTypeColor = (type) => {
  const colors = {
    light: 'success',
    moderate: 'warning',
    severe: 'danger',
    extreme: 'danger'
  }
  return colors[type] || 'info'
}

// 获取差异样式
const getDiffClass = (diff, isBad = true) => {
  const num = parseFloat(diff)
  if (num < 0) return 'diff-negative'
  if (num > 0) return 'diff-positive'
  return ''
}

// 获取结果类型
const getResultType = (result) => {
  const map = { '通过': 'success', '警告': 'warning', '失败': 'danger' }
  return map[result] || 'info'
}

// 加载场景
const loadScenarios = () => {
  ElMessage.success('场景加载完成')
}

// 运行测试
const runTest = () => {
  ElMessage.info('正在运行压力测试...')

  setTimeout(() => {
    // 模拟测试结果
    testResults.value = scenarios.value
      .filter(s => s.enabled)
      .map(s => ({
        scenarioName: s.name,
        liquidityRatioBaseline: '62.8',
        liquidityRatio: (62.8 - s.depositOutflow * 0.5).toFixed(1),
        liquidityRatioDiff: `-${s.depositOutflow * 0.5}`,
        liquidityCoverageBaseline: '135.6',
        liquidityCoverage: (135.6 - s.depositOutflow * 1.2).toFixed(1),
        liquidityCoverageDiff: `-${s.depositOutflow * 1.2}`,
        cashFlowGapBaseline: '150.5',
        cashFlowGap: (150.5 - s.depositOutflow * 3 - s.assetShrinkage * 2).toFixed(1),
        cashFlowGapDiff: `-${(s.depositOutflow * 3 + s.assetShrinkage * 2)}`,
        netCapitalOutflow: `-${s.depositOutflow * 1.5 + s.assetShrinkage * 0.8}`,
        fundingGap: s.depositOutflow > 30 ? `${(s.depositOutflow - 30) * 5}` : '0',
        result: s.depositOutflow < 15 ? '通过' : s.depositOutflow < 30 ? '警告' : '失败',
        recommendation: s.depositOutflow > 30 ? '启动应急预案，增加融资渠道' : '保持当前流动性水平',
        liquidityRatioDiff: `-${s.depositOutflow * 0.5}`,
        liquidityCoverageDiff: `-${s.depositOutflow * 1.2}`,
        cashFlowGapDiff: `-${(s.depositOutflow * 3 + s.assetShrinkage * 2)}`
      }))

    ElMessage.success('压力测试完成')
    resultView.value = 'detail'

    nextTick(() => {
      initCharts()
    })
  }, 1000)
}

// 单场景测试
const runSingleTest = (row) => {
  ElMessage.info(`运行"${row.name}"压力测试`)
  // 实现单场景测试逻辑
}

// 配置场景
const configScenario = (row) => {
  Object.assign(scenarioForm, row)
  configDialogTitle.value = '配置测试场景'
  configDialogVisible.value = true
}

// 保存场景配置
const saveScenarioConfig = () => {
  ElMessage.success('场景配置已保存')
  configDialogVisible.value = false
}

// 删除场景
const deleteScenario = (row) => {
  ElMessageBox.confirm(`确定要删除场景"${row.name}"吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = scenarios.value.findIndex(s => s.id === row.id)
    scenarios.value.splice(index, 1)
    ElMessage.success('场景已删除')
  })
}

// 切换场景状态
const toggleScenario = (row) => {
  ElMessage.success(`场景"${row.name}"已${row.enabled ? '启用' : '禁用'}`)
}

// 新增场景
const addScenario = () => {
  Object.assign(scenarioForm, {
    name: '',
    type: 'light',
    probabilityValue: 20,
    description: '',
    depositOutflow: 10,
    assetShrinkage: 5,
    fundingCostRise: 0,
    interbankRestriction: false
  })
  configDialogTitle.value = '新增测试场景'
  configDialogVisible.value = true
}

// 查看结果详情
const viewResultDetail = (row) => {
  ElMessage.info(`查看"${row.scenarioName}"的详细结果`)
}

// 导出报告
const exportReport = () => {
  ElMessage.success('压力测试报告已导出')
}

// 初始化图表
const initCharts = () => {
  initCashFlowGapChart()
  initLiquidityCoverageChart()
  initMultiScenarioChart()
}

// 现金流缺口对比图
const initCashFlowGapChart = () => {
  if (!cashFlowGapRef.value) return

  cashFlowGapChart = echarts.init(cashFlowGapRef.value)

  const option = {
    tooltip: { trigger: 'axis' },
    legend: { top: 'top' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: ['基准', '轻度', '中度', '重度', '极端']
    },
    yAxis: {
      type: 'value',
      name: '亿元'
    },
    series: [{
      name: '现金流缺口',
      type: 'bar',
      data: [150.5, 120.3, 89.8, -10.5, -80.2],
      itemStyle: {
        color: (params) => {
          const colors = ['#67c23a', '#e6a23c', '#f56c6c', '#ff4d4f', '#cc0000']
          return colors[params.dataIndex]
        }
      }
    }]
  }

  cashFlowGapChart.setOption(option)
}

// 流动性覆盖率对比
const initLiquidityCoverageChart = () => {
  if (!liquidityCoverageRef.value) return

  liquidityCoverageChart = echarts.init(liquidityCoverageRef.value)

  const option = {
    tooltip: { trigger: 'axis' },
    legend: { top: 'top' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: ['基准', '轻度', '中度', '重度', '极端']
    },
    yAxis: {
      type: 'value',
      name: '%'
    },
    series: [
      {
        name: '流动性覆盖率',
        type: 'bar',
        data: [135.6, 122.0, 108.5, 95.0, 81.5],
        itemStyle: { color: '#409eff' }
      },
      {
        name: '监管红线',
        type: 'line',
        lineStyle: { type: 'dashed', color: '#f56c6c' },
        data: [100, 100, 100, 100, 100]
      }
    ]
  }

  liquidityCoverageChart.setOption(option)
}

// 多场景对比
const initMultiScenarioChart = () => {
  if (!multiScenarioRef.value) return

  multiScenarioChart = echarts.init(multiScenarioRef.value)

  const option = {
    tooltip: { trigger: 'axis' },
    legend: { top: 'top' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: ['基准', '轻度', '中度', '重度', '极端']
    },
    yAxis: {
      type: 'value',
      name: '%'
    },
    series: [
      {
        name: '流动性比例',
        type: 'line',
        smooth: true,
        data: [62.8, 56.5, 50.2, 41.0, 31.4],
        itemStyle: { color: '#409eff' }
      },
      {
        name: '流动性覆盖率',
        type: 'line',
        smooth: true,
        data: [135.6, 122.0, 108.5, 95.0, 81.5],
        itemStyle: { color: '#67c23a' }
      }
    ]
  }

  multiScenarioChart.setOption(option)
}

onMounted(() => {
  nextTick(() => {
    initCharts()
  })
})

onUnmounted(() => {
  cashFlowGapChart?.dispose()
  liquidityCoverageChart?.dispose()
  multiScenarioChart?.dispose()
})
</script>

<style scoped lang="scss">
@use '@/assets/styles/design-system' as *;

.stress-test {
  .header-card {
    margin-bottom: 20px;

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .title-section {
        h2 {
          margin: 0 0 8px 0;
          font-size: 20px;
          font-weight: 600;
          color: #303133;
        }

        .subtitle {
          margin: 0;
          font-size: 13px;
          color: #909399;
        }
      }

      .action-section {
        display: flex;
        gap: 12px;
      }
    }
  }

  .config-card,
  .result-card {
    margin-bottom: 20px;
  }

  .section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .summary-view {
    .metrics-row {
      margin-bottom: 20px;

      .metric-card {
        padding: $space-4;
        text-align: center;
        border-radius: $border-radius-large;
        box-shadow: $box-shadow-extra-light;
        transition: $transition-base;

        &:hover {
          transform: translateY(-2px);
          box-shadow: $box-shadow-base;
        }

        &.metric-warning {
          border-left: 4px solid $color-warning;
        }

        &.metric-danger {
          border-left: 4px solid $color-danger;
        }

        .metric-content {
          .metric-title {
            font-size: $font-size-base;
            color: $text-color-regular;
            margin-bottom: $space-3;
          }

          .metric-value {
            font-size: $font-size-small;
            color: $text-color-secondary;
            margin-bottom: $space-2;

            &.baseline {
              color: $color-success;
            }

            &.stressed {
              color: $color-danger;
            }
          }

          .metric-diff {
            display: flex;
            align-items: center;
            justify-content: center;
            gap: $space-1;
            font-size: $font-size-base;
            margin-top: $space-2;

            &.positive {
              color: $color-success;
            }

            &.negative {
              color: $color-danger;
            }
          }
        }
      }
    }

    .charts-row {
      margin-bottom: 20px;

      .chart-container {
        height: 300px;
      }
    }
  }

  .detail-view {
    .diff-negative {
      color: #f56c6c;
    }

    .diff-positive {
      color: #67c23a;
    }
  }
}
</style>
