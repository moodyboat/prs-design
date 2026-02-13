<template>
  <div class="market-risk-stress-test">
    <!-- 顶部操作栏 -->
    <el-card shadow="hover" class="header-card">
      <div class="card-header">
        <div class="title-section">
          <h2>市场风险压力测试</h2>
          <p class="subtitle">利率、汇率及市场波动风险压力测试</p>
        </div>
        <div class="action-section">
          <el-button @click="loadMarketData">
            <el-icon><Refresh /></el-icon>
            加载数据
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

    <!-- 参数配置 -->
    <el-row :gutter="20">
      <el-col :span="24">
        <el-card shadow="hover">
          <template #header>
            <span>测试参数配置</span>
          </template>

          <!-- 利率冲击场景 -->
          <div class="test-section">
            <h4>利率冲击场景</h4>
            <el-form :model="interestForm" label-width="140px">
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="基准利率">
                    <el-input-number v-model="interestForm.baselineRate" :precision="2" :step="0.01" :min="0" :max="20" />
                    <span class="unit">%</span>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="冲击类型">
                    <el-radio-group v-model="interestForm.shockType">
                      <el-radio-button label="parallel">平行冲击</el-radio-button>
                      <el-radio-button label="steep">陡坡冲击</el-radio-button>
                      <el-radio-button label="inverted">倒转冲击</el-radio-button>
                    </el-radio-group>
                  </el-form-item>
                </el-col>
              </el-row>
              <el-row :gutter="20">
                <el-col :span="8">
                  <el-form-item label="轻度冲击">
                    <el-input-number v-model="interestForm.lightShock" :precision="2" :step="0.01" :min="-5" :max="5" />
                    <span class="unit">%</span>
                  </el-form-item>
                </el-col>
                <el-col :span="8">
                  <el-form-item label="中度冲击">
                    <el-input-number v-model="interestForm.moderateShock" :precision="2" :step="0.01" :min="-10" :max="10" />
                    <span class="unit">%</span>
                  </el-form-item>
                </el-col>
                <el-col :span="8">
                  <el-form-item label="重度冲击">
                    <el-input-number v-model="interestForm.severeShock" :precision="2" :step="0.01" :min="-20" :max="20" />
                    <span class="unit">%</span>
                  </el-form-item>
                </el-col>
              </el-row>
            </el-form>
          </div>

          <el-divider></el-divider>

          <!-- 汇率冲击场景 -->
          <div class="test-section">
            <h4>汇率冲击场景</h4>
            <el-form :model="exchangeForm" label-width="140px">
              <el-row :gumber="20">
                <el-col :span="12">
                  <el-form-item label="基准汇率">
                    <el-input v-model="exchangeForm.baselineRate" placeholder="如：7.20" />
                    <span class="unit">USD/CNY</span>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="波动类型">
                    <el-select v-model="exchangeForm.volatilityType" placeholder="请选择">
                      <el-option label="正常波动" value="normal" />
                      <el-option label="剧烈波动" value="high" />
                      <el-option label="极端波动" value="extreme" />
                    </el-select>
                  </el-form-item>
                </el-col>
              </el-row>
              <el-row :gutter="20">
                <el-col :span="8">
                  <el-form-item label="轻度贬值">
                    <el-input-number v-model="exchangeForm.lightDevaluation" :precision="4" :step="0.0001" :min="-0.1" :max="0.1" />
                    <span class="unit">Δ</span>
                  </el-form-item>
                </el-col>
                <el-col :span="8">
                  <el-form-item label="中度贬值">
                    <el-input-number v-model="exchangeForm.moderateDevaluation" :precision="4" :step="0.0001" :min="-0.2" :max="0.2" />
                    <span class="unit">Δ</span>
                  </el-form-item>
                </el-col>
                <el-col :span="8">
                  <el-form-item label="重度贬值">
                    <el-input-number v-model="exchangeForm.severeDevaluation" :precision="4" :step="0.0001" :min="-0.5" :max="0.5" />
                    <span class="unit">Δ</span>
                  </el-form-item>
                </el-col>
              </el-row>
            </el-form>
          </div>

          <el-divider></el-divider>

          <!-- 操作按钮 -->
          <div class="action-buttons">
            <el-button type="primary" @click="runTest">
              <el-icon><VideoPlay /></el-icon>
              运行测试
            </el-button>
            <el-button @click="resetParams">
              <el-icon><RefreshLeft /></el-icon>
              重置参数
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 测试结果 -->
    <el-row :gutter="20" v-if="testRun">
      <el-col :span="16">
        <el-card shadow="hover">
          <template #header>
            <div class="section-header">
              <span>净利息收入影响分析</span>
              <el-radio-group v-model="resultView" size="small">
                <el-radio-button label="chart">图表视图</el-radio-button>
                <el-radio-button label="table">数据视图</el-radio-button>
              </el-radio-group>
            </div>
          </template>

          <!-- 图表视图 -->
          <div v-if="resultView === 'chart'">
            <div ref="netInterestChartRef" class="chart-container"></div>
          </div>

          <!-- 数据视图 -->
          <div v-else class="table-view">
            <el-table :data="testResults" stripe border>
              <el-table-column prop="scenario" label="情景" width="120" />
              <el-table-column prop="baselineNII" label="基准净利息收入" width="150">
                <template #default="{ row }">
                  {{ row.baselineNII }}亿元
                </template>
              </el-table-column>
              <el-table-column prop="stressedNII" label="压力净利息收入" width="150">
                <template #default="{ row }">
                  <span :class="getNIIValueClass(row.stressedNII)">
                    {{ row.stressedNII }}亿元
                  </span>
                </template>
              </el-table-column>
              <el-table-column prop="change" label="变动" width="120">
                <template #default="{ row }">
                  <span :class="getChangeClass(row.change)">
                    {{ row.change }}
                  </span>
                </template>
              </el-table-column>
              <el-table-column prop="changeRate" label="变动率" width="100" />
              <el-table-column label="操作" width="100">
                <template #default="{ row }">
                  <el-button link type="primary" size="small" @click="viewDetail(row)">
                    详情
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-card>
      </el-col>

      <el-col :span="8">
        <!-- 敏感性分析 -->
        <el-card shadow="hover">
          <template #header><span>利率敏感性分析</span></template>
          <div class="sensitivity-summary">
            <div class="sensitivity-item">
              <div class="label">久期</div>
              <div class="value">2.5年</div>
            </div>
            <div class="sensitivity-item">
              <div class="label">修正久期</div>
              <div class="value">2.3年</div>
            </div>
            <div class="sensitivity-item">
              <div class="label">凸性</div>
              <div class="value negative">-125.3</div>
            </div>
            <div class="sensitivity-item">
              <div class="label">基点价值01</div>
              <div class="value">0.0253</div>
            </div>
          </div>

          <el-divider></el-divider>

          <div ref="sensitivityChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 详细结果 -->
    <el-row :gutter="20" class="detail-results" v-if="testRun">
      <el-col :span="24">
        <el-card shadow="hover">
          <template #header>
            <span>详细测试结果</span>
          </template>

          <el-tabs v-model="activeTab">
            <!-- 利率冲击结果 -->
            <el-tab-pane label="利率冲击" name="interest">
              <el-table :data="interestResults" stripe border>
                <el-table-column prop="shockType" label="冲击类型" width="120" />
                <el-table-column prop="shockAmount" label="冲击幅度" width="100" />
                <el-table-column prop="shockRate" label="冲击后利率" width="120" />
                <el-table-column prop="niiChange" label="NII变动" width="120">
                  <template #default="{ row }">
                    <span :class="getChangeClass(row.niiChange)">
                      {{ row.niiChange }}
                    </span>
                  </template>
                </el-table-column>
                <el-table-column prop="niiChangeRate" label="NII变动率" width="120" />
                <el-table-column prop="duration" label="对久期影响" width="120" />
                <el-table-column prop="riskLevel" label="风险等级" width="100">
                  <template #default="{ row }">
                    <el-tag :type="getRiskLevelType(row.riskLevel)">
                      {{ row.riskLevel }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="应对建议" show-overflow-tooltip />
              </el-table>
            </el-tab-pane>

            <!-- 汇率冲击结果 -->
            <el-tab-pane label="汇率冲击" name="exchange">
              <el-table :data="exchangeResults" stripe border>
                <el-table-column prop="devaluationType" label="贬值类型" width="120" />
                <el-table-column prop="devaluationAmount" label="贬值幅度" width="100" />
                <el-table-column prop="exchangeRate" label="汇率" width="120" />
                <el-table-column prop="forexGainLoss" label="汇兑损益(亿元)" width="140">
                  <template #default="{ row }">
                    <span :class="getForexClass(row.forexGainLoss)">
                      {{ row.forexGainLoss }}
                    </span>
                  </template>
                </el-table-column>
                <el-table-column prop="gainLossRate" label="损益率" width="100" />
                <el-table-column prop="riskLevel" label="风险等级" width="100">
                  <template #default="{ row }">
                    <el-tag :type="getRiskLevelType(row.riskLevel)">
                      {{ row.riskLevel }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="应对建议" show-overflow-tooltip />
              </el-table>
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </el-col>
    </el-row>

    <!-- 压力测试报告 -->
    <el-card shadow="hover" class="report-card" v-if="testRun">
      <template #header>
        <div class="section-header">
          <span>压力测试报告</span>
          <el-button type="primary" size="small" @click="generateReport">
            <el-icon><Document /></el-icon>
            生成报告
          </el-button>
        </div>
      </template>

      <div class="report-content">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="测试时间">{{ reportInfo.testTime }}</el-descriptions-item>
          <el-descriptions-item label="测试场景">{{ reportInfo.scenarios }}</el-descriptions-item>
          <el-descriptions-item label="基准利率">{{ reportInfo.baselineRate }}%</el-descriptions-item>
          <el-descriptions-item label="基准汇率">{{ reportInfo.baselineExchange }}</el-descriptions-item>
          <el-descriptions-item label="测试结论">{{ reportInfo.conclusion }}</el-descriptions-item>
        </el-descriptions>

        <el-divider></el-divider>

        <h4>主要发现</h4>
        <ul class="findings-list">
          <li v-for="(finding, index) in reportInfo.findings" :key="index">{{ finding }}</li>
        </ul>

        <el-divider></el-divider>

        <h4>建议措施</h4>
        <ul class="recommendations-list">
          <li v-for="(rec, index) in reportInfo.recommendations" :key="index">{{ rec }}</li>
        </ul>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, nextTick, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh, VideoPlay, Document, RefreshLeft } from '@element-plus/icons-vue'
import * as echarts from 'echarts'

const resultView = ref('chart')
const testRun = ref(false)
const activeTab = ref('interest')

// 利率冲击表单
const interestForm = reactive({
  baselineRate: 4.35,
  shockType: 'parallel',
  lightShock: -0.50,
  moderateShock: -1.50,
  severeShock: -3.00
})

// 汇率冲击表单
const exchangeForm = reactive({
  baselineRate: 7.20,
  volatilityType: 'normal',
  lightDevaluation: -0.0100,
  moderateDevaluation: -0.0200,
  severeDevaluation: -0.0500
})

// 测试结果
const testResults = ref([])
const interestResults = ref([])
const exchangeResults = ref([])

// 报告信息
const reportInfo = ref({
  testTime: '',
  scenarios: '',
  baselineRate: '',
  baselineExchange: '',
  conclusion: '',
  findings: [],
  recommendations: []
})

// 图表引用
const netInterestChartRef = ref()
const sensitivityChartRef = ref()
let netInterestChart = null
let sensitivityChart = null

// 获取数值样式
const getNIIValueClass = (value) => {
  const num = parseFloat(value)
  return num >= 0 ? 'value-positive' : 'value-negative'
}

// 获取变动样式
const getChangeClass = (change) => {
  if (change.includes('+')) return 'change-positive'
  if (change.includes('-')) return 'change-negative'
  return ''
}

// 获取汇兑损益样式
const getForexClass = (value) => {
  if (value.includes('-')) return 'value-negative'
  if (value.includes('+')) return 'value-positive'
  return ''
}

// 获取风险等级类型
const getRiskLevelType = (level) => {
  return level === '低' ? 'success' : level === '中' ? 'warning' : 'danger'
}

// 加载市场数据
const loadMarketData = () => {
  ElMessage.success('市场数据加载完成')
}

// 运行测试
const runTest = () => {
  ElMessage.info('正在运行市场风险压力测试...')

  setTimeout(() => {
    // 模拟利率冲击结果
    interestResults.value = [
      {
        shockType: '平行冲击-轻度',
        shockAmount: '-0.50%',
        shockRate: '3.85%',
        niiChange: '-12.5',
        niiChangeRate: '-8.3%',
        duration: '-0.15年',
        riskLevel: '低'
      },
      {
        shockType: '平行冲击-中度',
        shockAmount: '-1.50%',
        shockRate: '2.85%',
        niiChange: '-35.2',
        niiChangeRate: '-23.5%',
        duration: '-0.42年',
        riskLevel: '中'
      },
      {
        shockType: '平行冲击-重度',
        shockAmount: '-3.00%',
        shockRate: '1.35%',
        niiChange: '-68.5',
        niiChangeRate: '-45.7%',
        duration: '-0.85年',
        riskLevel: '高'
      }
    ]

    // 模拟汇率冲击结果
    exchangeResults.value = [
      {
        devaluationType: '轻度贬值',
        devaluationAmount: '-0.01',
        exchangeRate: '7.21',
        forexGainLoss: '-8.5',
        gainLossRate: '-1.2%',
        riskLevel: '低'
      },
      {
        devaluationType: '中度贬值',
        devaluationAmount: '-0.02',
        exchangeRate: '7.22',
        forexGainLoss: '-17.2',
        gainLossRate: '-2.4%',
        riskLevel: '中'
      },
      {
        devaluationType: '重度贬值',
        devaluationAmount: '-0.05',
        exchangeRate: '7.25',
        forexGainLoss: '-45.5',
        gainLossRate: '-6.3%',
        riskLevel: '高'
      }
    ]

    testRun.value = true
    ElMessage.success('压力测试完成')

    nextTick(() => {
      initCharts()
    })
  }, 1000)
}

// 初始化图表
const initCharts = () => {
  initNetInterestChart()
  initSensitivityChart()
}

// 净利息收入影响图表
const initNetInterestChart = () => {
  if (!netInterestChartRef.value) return

  netInterestChart = echarts.init(netInterestChartRef.value)

  const option = {
    tooltip: { trigger: 'axis' },
    legend: { top: 'top' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: ['基准', '轻度', '中度', '重度']
    },
    yAxis: {
      type: 'value',
      name: '亿元'
    },
    series: [
      {
        name: '净利息收入',
        type: 'bar',
        data: [180.5, 168.0, 145.3, 112.0],
        itemStyle: { color: '#409eff' }
      },
      {
        name: '利息收入',
        type: 'line',
        data: [320.5, 315.2, 305.8, 288.5],
        itemStyle: { color: '#67c23a' }
      },
      {
        name: '利息支出',
        type: 'line',
        data: [140.0, 147.2, 160.5, 176.5],
        itemStyle: { color: '#f56c6c' }
      }
    ]
  }

  netInterestChart.setOption(option)
}

// 利率敏感性分析图表
const initSensitivityChart = () => {
  if (!sensitivityChartRef.value) return

  sensitivityChart = echarts.init(sensitivityChartRef.value)

  const option = {
    tooltip: { trigger: 'axis' },
    legend: { top: 'top' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: ['-3%', '-2%', '-1%', '0%', '+1%', '+2%', '+3%']
    },
    yAxis: {
      type: 'value',
      name: '变动金额(亿元)'
    },
    series: [{
      name: '净利息收入变动',
      type: 'line',
      smooth: true,
      data: [-68.5, -45.2, -22.8, 0, 22.8, 45.2, 68.5],
      itemStyle: { color: '#409eff' },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
          { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }
        ])
      }
    }]
  }

  sensitivityChart.setOption(option)
}

// 重置参数
const resetParams = () => {
  interestForm.baselineRate = 4.35
  interestForm.shockType = 'parallel'
  interestForm.lightShock = -0.50
  interestForm.moderateShock = -1.50
  interestForm.severeShock = -3.00

  exchangeForm.baselineRate = 7.20
  exchangeForm.volatilityType = 'normal'
  exchangeForm.lightDevaluation = -0.0100
  exchangeForm.moderateDevaluation = -0.0200
  exchangeForm.severeDevaluation = -0.0500

  ElMessage.success('参数已重置')
}

// 查看详情
const viewDetail = (row) => {
  ElMessage.info(`查看详情：${JSON.stringify(row)}`)
}

// 导出报告
const exportReport = () => {
  ElMessage.success('压力测试报告已导出')
}

// 生成报告
const generateReport = () => {
  reportInfo.value = {
    testTime: new Date().toLocaleString('zh-CN'),
    scenarios: '利率冲击: 平行-轻度/中度/重度; 汇率冲击: 轻度/中度/重度',
    baselineRate: '4.35%',
    baselineExchange: '7.20',
    conclusion: '在重度冲击下，净利息收入下降45.7%，需加强利率风险管理',
    findings: [
      '利率敏感性较高，久期2.5年',
      '负凸性存在，利率上升对净利息收入负面影响显著',
      '中度贬值影响可控',
      '重度冲击需启动应急预案'
    ],
    recommendations: [
      '调整资产负债结构，缩短久期',
      '增加利率互换对冲',
      '建立利率风险限额',
      '加强汇率风险管理'
    ]
  }

  ElMessage.success('压力测试报告已生成')
}

onMounted(() => {
  nextTick(() => {
    initCharts()
  })
})

onUnmounted(() => {
  netInterestChart?.dispose()
  sensitivityChart?.dispose()
})
</script>

<style scoped lang="scss">
@use '@/assets/styles/design-system' as *;

.market-risk-stress-test {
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

  .test-section {
    margin-bottom: 30px;

    h4 {
      margin: 0 0 16px 0;
      font-size: 16px;
      font-weight: 600;
      color: #303133;
    }

    .el-form {
      .unit {
        margin-left: 8px;
        color: #909399;
      }
    }

    .action-buttons {
      display: flex;
      gap: 12px;
      margin-top: 20px;
    }
  }

  .sensitivity-summary {
    .sensitivity-item {
      display: flex;
      justify-content: space-between;
      padding: $space-3 0;
      border-bottom: 1px solid $border-color-lighter;

      &:last-child {
        border-bottom: none;
      }

      .label {
        color: $text-color-regular;
      }

      .value {
        font-weight: 600;
        color: $text-color-primary;

        &.negative {
          color: $color-danger;
        }
      }
    }
  }

  .chart-container {
    height: 300px;
  }

  .detail-results {
    .value-positive {
      color: $color-success;
      font-weight: 600;
    }

    .value-negative {
      color: $color-danger;
      font-weight: 600;
    }

    .change-positive {
      color: $color-success;
    }

    .change-negative {
      color: $color-danger;
    }
  }

  .report-content {
    .findings-list,
    .recommendations-list {
      padding-left: 20px;
      margin: 0;

      li {
        margin-bottom: 8px;
        color: $text-color-regular;

        &:last-child {
          margin-bottom: 0;
        }
      }
    }

    h4 {
      margin: 20px 0 12px 0;
      font-size: 16px;
      font-weight: 600;
      color: #303133;
    }
  }
}
</style>
