<template>
  <div class="liquidity-risk">
    <el-card shadow="hover" class="header-card">
      <div class="card-header">
        <div class="title-section">
          <h2>流动性风险管理</h2>
          <p class="subtitle">现金流量测算、流动性风险监测、压力测试一体化管理</p>
        </div>
        <div class="action-section">
          <el-button @click="exportData"><el-icon><Download /></el-icon>导出数据</el-button>
          <el-button type="primary" @click="refreshData"><el-icon><Refresh /></el-icon>刷新数据</el-button>
        </div>
      </div>
    </el-card>

    <el-card class="tabs-card">
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <!-- Tab 1: 监测驾驶舱 -->
        <el-tab-pane label="监测驾驶舱" name="dashboard">
          <div class="tab-content">
            <!-- 关键指标卡片 -->
            <div class="metrics-scroll-container">
              <div class="metrics-wrapper">
                <el-card class="metric-card" :class="getMetricClass(metric)" v-for="metric in regulatoryMetrics" :key="metric.id">
                  <div class="metric-header">
                    <span class="metric-name">{{ metric.name }}</span>
                    <el-icon :class="getTrendClass(metric.trend)">
                      <CaretTop v-if="metric.trend === 'up'" />
                      <CaretBottom v-if="metric.trend === 'down'" />
                      <Minus v-if="metric.trend === 'stable'" />
                    </el-icon>
                  </div>
                  <div class="metric-value" :style="{ color: getMetricColor(metric.status) }">{{ metric.value }}</div>
                  <div class="metric-threshold">监管要求：{{ metric.threshold }}</div>
                </el-card>
              </div>
            </div>

            <!-- 图表区域 -->
            <el-row :gutter="20" class="chart-row">
              <el-col :xs="24" :md="12">
                <el-card>
                  <template #header>
                    <div class="chart-header">
                      <span>头寸实时监测</span>
                      <el-radio-group v-model="positionTimeRange" size="small">
                        <el-radio-button label="week">周</el-radio-button>
                        <el-radio-button label="month">月</el-radio-button>
                      </el-radio-group>
                    </div>
                  </template>
                  <div ref="positionMonitorRef" class="chart-container"></div>
                </el-card>
              </el-col>
              <el-col :xs="24" :md="12">
                <el-card>
                  <template #header>
                    <div class="chart-header">
                      <span>资产负债结构分析</span>
                      <el-radio-group v-model="assetStructureType" size="small">
                        <el-radio-button label="amount">金额</el-radio-button>
                        <el-radio-button label="ratio">占比</el-radio-button>
                      </el-radio-group>
                    </div>
                  </template>
                  <div ref="assetStructureRef" class="chart-container"></div>
                </el-card>
              </el-col>
            </el-row>

            <el-row :gutter="20" class="chart-row">
              <el-col :xs="24" :md="12">
                <el-card>
                  <template #header><span>资金流入流出预测（未来7天）</span></template>
                  <div ref="cashFlowForecastRef" class="chart-container"></div>
                </el-card>
              </el-col>
              <el-col :xs="24" :md="12">
                <el-card>
                  <template #header><span>流动性覆盖率(LCR)趋势</span></template>
                  <div ref="lcrTrendRef" class="chart-container"></div>
                </el-card>
              </el-col>
            </el-row>

            <!-- 新增：资金备付分析 -->
            <el-card class="fund-reserve-card">
              <template #header>
                <div class="card-header">
                  <span>资金备付分析</span>
                  <el-tag :type="fundReserve.dailyReserveRatio >= 10 ? 'success' : 'danger'">
                    日均备付率: {{ fundReserve.dailyReserveRatio }}%
                  </el-tag>
                </div>
              </template>
              <el-row :gutter="20">
                <el-col :xs="24" :sm="12" :md="8">
                  <div class="reserve-item">
                    <div class="reserve-label">日均一级备付金额</div>
                    <div class="reserve-value">{{ fundReserve.dailyLevel1Reserve }}亿元</div>
                    <div class="reserve-target">目标: ≥400亿元</div>
                  </div>
                </el-col>
                <el-col :xs="24" :sm="12" :md="8">
                  <div class="reserve-item">
                    <div class="reserve-label">日均二级备付金额</div>
                    <div class="reserve-value">{{ fundReserve.dailyLevel2Reserve }}亿元</div>
                    <div class="reserve-target">目标: ≥600亿元</div>
                  </div>
                </el-col>
                <el-col :xs="24" :sm="12" :md="8">
                  <div class="reserve-item">
                    <div class="reserve-label">近7日备付率趋势</div>
                    <div class="reserve-chart">
                      <div ref="reserveTrendRef" class="mini-chart"></div>
                    </div>
                  </div>
                </el-col>
              </el-row>
            </el-card>

            <!-- 新增：流动性限额监测 -->
            <el-card>
              <template #header>
                <div class="card-header">
                  <span>流动性限额监测</span>
                  <el-tag type="warning">{{ liquidityLimits.filter(l => l.exceeded).length }} 项超限</el-tag>
                </div>
              </template>
              <el-table :data="liquidityLimits" stripe>
                <el-table-column prop="limitName" label="限额指标" width="200" />
                <el-table-column prop="limitValue" label="监管限额" width="120" align="right" />
                <el-table-column prop="actualValue" label="实际值" width="120" align="right" />
                <el-table-column prop="utilization" label="使用率(%)" width="120" align="right">
                  <template #default="{ row }">
                    <el-progress :percentage="row.utilization" :status="row.exceeded ? 'exception' : 'success'" :stroke-width="10" />
                  </template>
                </el-table-column>
                <el-table-column prop="status" label="状态" width="100">
                  <template #default="{ row }">
                    <el-tag :type="row.exceeded ? 'danger' : 'success'" size="small">
                      {{ row.status }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="lastUpdate" label="最后更新" width="110" />
              </el-table>
            </el-card>

            <!-- 新增：特定情景或事件监测 -->
            <el-card class="scenario-card">
              <template #header>
                <div class="card-header">
                  <span>特定情景或事件监测</span>
                  <el-button link type="primary" @click="viewAllScenarios">查看历史</el-button>
                </div>
              </template>
              <el-table :data="liquidityScenarios" stripe>
                <el-table-column prop="scenarioType" label="情景类型" width="180" />
                <el-table-column prop="status" label="当前状态" width="100">
                  <template #default="{ row }">
                    <el-tag :type="getScenarioTagType(row.status)" size="small">
                      {{ row.status }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="severity" label="严重程度" width="100">
                  <template #default="{ row }">
                    <el-tag :type="getSeverityTagType(row.severity)" size="small">
                      {{ row.severity }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="lastOccurrence" label="最近发生" width="120" />
                <el-table-column prop="description" label="情景描述" show-overflow-tooltip />
                <el-table-column prop="actionRequired" label="处置要求" width="150" />
              </el-table>
            </el-card>
          </div>
        </el-tab-pane>

        <!-- Tab 2: 头寸管理 -->
        <el-tab-pane label="头寸管理" name="position">
          <div class="tab-content">
            <!-- 筛选器 -->
            <el-card class="filter-card">
              <el-form :inline="true" :model="positionFilter">
                <el-form-item label="预报类型">
                  <el-select v-model="positionFilter.type" placeholder="全部" clearable>
                    <el-option label="到期数据" value="auto" />
                    <el-option label="手工预报" value="manual" />
                  </el-select>
                </el-form-item>
                <el-form-item label="币种">
                  <el-select v-model="positionFilter.currency" placeholder="全部" clearable>
                    <el-option label="CNY" value="CNY" />
                    <el-option label="USD" value="USD" />
                    <el-option label="EUR" value="EUR" />
                  </el-select>
                </el-form-item>
                <el-form-item label="状态">
                  <el-select v-model="positionFilter.status" placeholder="全部" clearable>
                    <el-option label="待核销" value="pending" />
                    <el-option label="已核销" value="verified" />
                    <el-option label="已对账" value="reconciled" />
                  </el-select>
                </el-form-item>
                <el-form-item label="日期范围">
                  <el-date-picker v-model="positionFilter.dateRange" type="daterange" placeholder="选择日期" />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="handlePositionSearch">查询</el-button>
                  <el-button @click="resetPositionFilter">重置</el-button>
                </el-form-item>
              </el-form>
            </el-card>

            <!-- 头寸预报列表 -->
            <el-card>
              <template #header>
                <div class="card-header-flex">
                  <span>头寸预报列表</span>
                  <div>
                    <el-button type="primary" size="small" @click="handleAddPosition">新增预报</el-button>
                    <el-button type="success" size="small" @click="handleBatchVerify">批量核销</el-button>
                  </div>
                </div>
              </template>
              <el-table :data="positionData" stripe border style="width: 100%">
                <el-table-column type="selection" width="55" />
                <el-table-column prop="id" label="预报编号" width="100" />
                <el-table-column prop="type" label="预报类型" width="100">
                  <template #default="{ row }">
                    <el-tag :type="row.type === 'auto' ? 'info' : 'warning'">
                      {{ row.type === 'auto' ? '到期数据' : '手工预报' }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="currency" label="币种" width="80" />
                <el-table-column prop="direction" label="方向" width="80">
                  <template #default="{ row }">
                    <el-tag :type="row.direction === 'in' ? 'success' : 'danger'">
                      {{ row.direction === 'in' ? '流入' : '流出' }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="amount" label="预报金额（万元）" width="150" />
                <el-table-column prop="actualAmount" label="实际金额（万元）" width="150">
                  <template #default="{ row }">
                    {{ row.actualAmount || '-' }}
                  </template>
                </el-table-column>
                <el-table-column prop="maturityDate" label="到期日期" width="120" />
                <el-table-column prop="status" label="状态" width="100">
                  <template #default="{ row }">
                    <el-tag :type="getStatusType(row.status)">
                      {{ getStatusText(row.status) }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="deviation" label="偏离度" width="100">
                  <template #default="{ row }">
                    <span :class="getDeviationClass(row.deviation)">{{ row.deviation || '-' }}</span>
                  </template>
                </el-table-column>
                <el-table-column label="操作" fixed="right" width="200">
                  <template #default="{ row }">
                    <el-button link type="primary" size="small" @click="handleVerify(row)" v-if="row.status === 'pending'">核销</el-button>
                    <el-button link type="info" size="small" @click="handleViewDetail(row)">详情</el-button>
                  </template>
                </el-table-column>
              </el-table>
              <el-pagination
                v-model:current-page="positionPagination.current"
                v-model:page-size="positionPagination.pageSize"
                :total="positionPagination.total"
                :page-sizes="[10, 20, 50, 100]"
                layout="total, sizes, prev, pager, next, jumper"
                @size-change="handlePositionSizeChange"
                @current-change="handlePositionCurrentChange"
                style="margin-top: 20px; justify-content: flex-end"
              />
            </el-card>

            <!-- 头寸考核报表 -->
            <el-card style="margin-top: 20px">
              <template #header><span>头寸预报准确度考核</span></template>
              <el-row :gutter="20">
                <el-col :xs="24" :sm="8">
                  <div class="kpi-card">
                    <div class="kpi-value">{{ positionKPI.accuracy }}%</div>
                    <div class="kpi-label">预报准确率</div>
                    <div class="kpi-trend">环比 +2.3%</div>
                  </div>
                </el-col>
                <el-col :xs="24" :sm="8">
                  <div class="kpi-card">
                    <div class="kpi-value">{{ positionKPI.avgDeviation }}%</div>
                    <div class="kpi-label">平均偏离度</div>
                    <div class="kpi-trend">环比 -1.2%</div>
                  </div>
                </el-col>
                <el-col :xs="24" :sm="8">
                  <div class="kpi-card">
                    <div class="kpi-value">{{ positionKPI.timelyRate }}%</div>
                    <div class="kpi-label">及时核销率</div>
                    <div class="kpi-trend">环比 +5.6%</div>
                  </div>
                </el-col>
              </el-row>
            </el-card>
          </div>
        </el-tab-pane>

        <!-- Tab 3: 缺口管理 -->
        <el-tab-pane label="缺口管理" name="gap">
          <div class="tab-content">
            <el-row :gutter="20" class="chart-row">
              <el-col :xs="24" :md="12">
                <el-card>
                  <template #header>
                    <div class="chart-header">
                      <span>G21流动性缺口趋势</span>
                      <el-radio-group v-model="gapTimeRange" size="small">
                        <el-radio-button label="90">90天</el-radio-button>
                        <el-radio-button label="180">180天</el-radio-button>
                      </el-radio-group>
                    </div>
                  </template>
                  <div ref="gapTrendRef" class="chart-container"></div>
                </el-card>
              </el-col>
              <el-col :xs="24" :md="12">
                <el-card>
                  <template #header><span>各条线流动性缺口对比</span></template>
                  <div ref="gapByLineRef" class="chart-container"></div>
                </el-card>
              </el-col>
            </el-row>

            <!-- G21流动性缺口表 -->
            <el-card>
              <template #header>
                <div class="card-header-flex">
                  <span>G21流动性缺口表</span>
                  <el-button type="primary" size="small" @click="handleExportGap">导出报表</el-button>
                </div>
              </template>
              <el-table :data="gapTableData" border stripe style="width: 100%">
                <el-table-column prop="period" label="期限" fixed="left" width="120" />
                <el-table-column prop="assets" label="资产（亿元）" width="150" />
                <el-table-column prop="liabilities" label="负债（亿元）" width="150" />
                <el-table-column prop="gap" label="缺口（亿元）" width="150">
                  <template #default="{ row }">
                    <span :style="{ color: row.gap >= 0 ? '#67c23a' : '#f56c6c' }">
                      {{ row.gap }}
                    </span>
                  </template>
                </el-table-column>
                <el-table-column prop="gapRate" label="缺口率%" width="120" />
                <el-table-column prop="cumulativeGap" label="累计缺口（亿元）" width="150" />
                <el-table-column prop="warning" label="预警状态" width="100">
                  <template #default="{ row }">
                    <el-tag :type="row.warning ? 'danger' : 'success'">
                      {{ row.warning ? '超限' : '正常' }}
                    </el-tag>
                  </template>
                </el-table-column>
              </el-table>
            </el-card>

            <!-- 缺口预警设置 -->
            <el-card style="margin-top: 20px">
              <template #header>
                <div class="card-header-flex">
                  <span>流动性缺口预警设置</span>
                  <el-button type="primary" size="small" @click="handleSaveThreshold">保存设置</el-button>
                </div>
              </template>
              <el-form :model="gapThreshold" label-width="200px">
                <el-row :gutter="20">
                  <el-col :xs="24" :md="12">
                    <el-form-item label="90天流动性缺口率预警值">
                      <el-input v-model="gapThreshold.gapRate90" placeholder="%">
                        <template #append>%</template>
                      </el-input>
                    </el-form-item>
                  </el-col>
                  <el-col :xs="24" :md="12">
                    <el-form-item label="流动性比例预警值">
                      <el-input v-model="gapThreshold.liquidityRatio" placeholder="%">
                        <template #append>%</template>
                      </el-input>
                    </el-form-item>
                  </el-col>
                </el-row>
                <el-row :gutter="20">
                  <el-col :xs="24" :md="12">
                    <el-form-item label="优质流动性资产占比预警值">
                      <el-input v-model="gapThreshold.hqlaRatio" placeholder="%">
                        <template #append>%</template>
                      </el-input>
                    </el-form-item>
                  </el-col>
                  <el-col :xs="24" :md="12">
                    <el-form-item label="同业融入比例预警值">
                      <el-input v-model="gapThreshold.interbankRatio" placeholder="%">
                        <template #append>%</template>
                      </el-input>
                    </el-form-item>
                  </el-col>
                </el-row>
              </el-form>
            </el-card>
          </div>
        </el-tab-pane>

        <!-- Tab 4: 压力测试 -->
        <el-tab-pane label="压力测试" name="stress">
          <div class="tab-content">
            <!-- 情景选择器 -->
            <el-card class="scenario-selector">
              <template #header><span>压力情景选择</span></template>
              <el-radio-group v-model="selectedScenario" @change="handleScenarioChange" size="large">
                <el-radio-button label="light">轻度压力情景</el-radio-button>
                <el-radio-button label="moderate">中度压力情景</el-radio-button>
                <el-radio-button label="severe">重度压力情景</el-radio-button>
                <el-radio-button label="custom">自定义情景</el-radio-button>
              </el-radio-group>

              <!-- 自定义情景配置 -->
              <el-card v-if="selectedScenario === 'custom'" style="margin-top: 20px">
                <template #header><span>自定义情景参数配置</span></template>
                <el-form :model="customScenario" label-width="250px">
                  <el-row :gutter="20">
                    <el-col :xs="24" :md="12">
                      <el-form-item label="存款流失率">
                        <el-slider v-model="customScenario.depositOutflow" :marks="{ 0: '0%', 50: '50%', 100: '100%' }" />
                      </el-form-item>
                    </el-col>
                    <el-col :xs="24" :md="12">
                      <el-form-item label="同业融资压缩比例">
                        <el-slider v-model="customScenario.interbankCompress" :marks="{ 0: '0%', 50: '50%', 100: '100%' }" />
                      </el-form-item>
                    </el-col>
                  </el-row>
                  <el-row :gutter="20">
                    <el-col :xs="24" :md="12">
                      <el-form-item label="资产变现折扣率">
                        <el-slider v-model="customScenario.assetDiscount" :marks="{ 0: '0%', 50: '50%', 100: '100%' }" />
                      </el-form-item>
                    </el-col>
                    <el-col :xs="24" :md="12">
                      <el-form-item label="新增融资难度系数">
                        <el-slider v-model="customScenario.fundingDifficulty" :marks="{ 0: '0', 5: '5', 10: '10' }" />
                      </el-form-item>
                    </el-col>
                  </el-row>
                  <el-form-item>
                    <el-button type="primary" @click="handleRunCustomTest">运行测试</el-button>
                  </el-form-item>
                </el-form>
              </el-card>
            </el-card>

            <!-- 压力测试结果 -->
            <el-row :gutter="20" class="chart-row">
              <el-col :xs="24" :md="12">
                <el-card>
                  <template #header><span>压力下流动性缺口对比</span></template>
                  <div ref="stressGapCompareRef" class="chart-container"></div>
                </el-card>
              </el-col>
              <el-col :xs="24" :md="12">
                <el-card>
                  <template #header><span>压力下关键指标变化</span></template>
                  <div ref="stressMetricsRef" class="chart-container"></div>
                </el-card>
              </el-col>
            </el-row>

            <!-- 压力测试详情表 -->
            <el-card>
              <template #header>
                <div class="card-header-flex">
                  <span>压力测试结果详情</span>
                  <el-button type="primary" size="small" @click="handleExportStress">导出报告</el-button>
                </div>
              </template>
              <el-table :data="stressTestData" border stripe>
                <el-table-column prop="indicator" label="指标名称" width="200" fixed="left" />
                <el-table-column prop="normalValue" label="正常情景" width="120" />
                <el-table-column prop="stressValue" label="压力情景" width="120">
                  <template #default="{ row }">
                    <span :style="{ color: row.changeType === 'negative' ? '#f56c6c' : '#67c23a' }">
                      {{ row.stressValue }}
                    </span>
                  </template>
                </el-table-column>
                <el-table-column prop="changeValue" label="变化值" width="120" />
                <el-table-column prop="changeRate" label="变化率" width="120" />
                <el-table-column prop="result" label="测试结果" width="100">
                  <template #default="{ row }">
                    <el-tag :type="row.result === 'pass' ? 'success' : 'danger'">
                      {{ row.result === 'pass' ? '通过' : '未通过' }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="threshold" label="监管标准" width="120" />
                <el-table-column prop="analysis" label="分析" />
              </el-table>
            </el-card>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { Download, Refresh, CaretTop, CaretBottom, Minus } from '@element-plus/icons-vue'

// ========== 响应式数据 ==========

const activeTab = ref('dashboard')
const positionTimeRange = ref('week')
const assetStructureType = ref('amount')
const gapTimeRange = ref('90')
const selectedScenario = ref('light')

// ========== Mock数据：监管指标 ==========
const regulatoryMetrics = ref([
  { id: 1, name: '流动性比例', value: '48.5%', threshold: '≥25%', status: 'normal', trend: 'up' },
  { id: 2, name: '存贷比', value: '72.3%', threshold: '≤75%', status: 'normal', trend: 'stable' },
  { id: 3, name: '流动性缺口率(90天)', value: '8.2%', threshold: '≥-10%', status: 'normal', trend: 'up' },
  { id: 4, name: '流动性匹配率', value: '95.6%', threshold: '≥100%', status: 'warning', trend: 'down' },
  { id: 5, name: '超额备付率', value: '2.8%', threshold: '≥2%', status: 'normal', trend: 'stable' },
  { id: 6, name: '优质流动性资产占比', value: '15.2%', threshold: '- ', status: 'normal', trend: 'up' },
  { id: 7, name: '核心负债比例', value: '62.5%', threshold: '≥60%', status: 'normal', trend: 'up' },
  { id: 8, name: '同业融入比例', value: '18.3%', threshold: '≤33.3%', status: 'normal', trend: 'down' },
  { id: 9, name: '负债平均期限', value: '5.8年', threshold: '- ', status: 'normal', trend: 'stable' },
  { id: 10, name: '最大百家同业融入', value: '25.6%', threshold: '- ', status: 'normal', trend: 'down' },
  { id: 11, name: '最大十户存款比例', value: '32.8%', threshold: '- ', status: 'warning', trend: 'up' }
])

// ========== Mock数据：头寸预报 ==========
const positionFilter = ref({
  type: '',
  currency: '',
  status: '',
  dateRange: []
})

const positionData = ref([
  { id: 'P20240101', type: 'auto', currency: 'CNY', direction: 'in', amount: '5000', actualAmount: '4980', maturityDate: '2024-01-15', status: 'reconciled', deviation: '0.4%' },
  { id: 'P20240102', type: 'manual', currency: 'CNY', direction: 'out', amount: '3200', actualAmount: '3200', maturityDate: '2024-01-16', status: 'verified', deviation: '0%' },
  { id: 'P20240103', type: 'auto', currency: 'USD', direction: 'in', amount: '800', actualAmount: null, maturityDate: '2024-01-17', status: 'pending', deviation: null },
  { id: 'P20240104', type: 'manual', currency: 'EUR', direction: 'out', amount: '450', actualAmount: null, maturityDate: '2024-01-18', status: 'pending', deviation: null },
  { id: 'P20240105', type: 'auto', currency: 'CNY', direction: 'in', amount: '6200', actualAmount: '6150', maturityDate: '2024-01-19', status: 'reconciled', deviation: '0.8%' },
  { id: 'P20240106', type: 'manual', currency: 'CNY', direction: 'out', amount: '2800', actualAmount: '2850', maturityDate: '2024-01-20', status: 'verified', deviation: '1.8%' }
])

const positionPagination = ref({
  current: 1,
  pageSize: 10,
  total: 156
})

const positionKPI = ref({
  accuracy: 95.6,
  avgDeviation: 1.2,
  timelyRate: 98.3
})

// ========== Mock数据：流动性缺口 ==========
const gapTableData = ref([
  { period: '1-7天', assets: '1250', liabilities: '1180', gap: '70', gapRate: '5.9', cumulativeGap: '70', warning: false },
  { period: '8-30天', assets: '2180', liabilities: '2150', gap: '30', gapRate: '1.4', cumulativeGap: '100', warning: false },
  { period: '31-90天', assets: '3560', liabilities: '3420', gap: '140', gapRate: '4.1', cumulativeGap: '240', warning: false },
  { period: '91-180天', assets: '4280', liabilities: '4150', gap: '130', gapRate: '3.1', cumulativeGap: '370', warning: false },
  { period: '181-365天', assets: '5820', liabilities: '5650', gap: '170', gapRate: '3.0', cumulativeGap: '540', warning: false },
  { period: '1年以上', assets: '12500', liabilities: '12100', gap: '400', gapRate: '3.3', cumulativeGap: '940', warning: false }
])

const gapThreshold = ref({
  gapRate90: '-10',
  liquidityRatio: '25',
  hqlaRatio: '10',
  interbankRatio: '33.3'
})

// ========== Mock数据：压力测试 ==========
const customScenario = ref({
  depositOutflow: 30,
  interbankCompress: 40,
  assetDiscount: 20,
  fundingDifficulty: 3
})

const stressTestData = ref([
  { indicator: '流动性比例', normalValue: '48.5%', stressValue: '38.2%', changeValue: '-10.3%', changeRate: '-21.2%', result: 'pass', threshold: '≥25%', analysis: '仍高于监管标准' },
  { indicator: '流动性覆盖率(LCR)', normalValue: '135.6%', stressValue: '108.5%', changeValue: '-27.1%', changeRate: '-20.0%', result: 'pass', threshold: '≥100%', analysis: '接近监管红线，需关注' },
  { indicator: '净稳定资金比例', normalValue: '128.3%', stressValue: '115.2%', changeValue: '-13.1%', changeRate: '-10.2%', result: 'pass', threshold: '≥100%', analysis: '符合监管要求' },
  { indicator: '流动性缺口(90天)', normalValue: '240亿', stressValue: '85亿', changeValue: '-155亿', changeRate: '-64.6%', result: 'pass', threshold: '≥-10%', analysis: '缺口率变为-5.2%，接近限额' },
  { indicator: '优质流动性资产', normalValue: '1580亿', stressValue: '1250亿', changeValue: '-330亿', changeRate: '-20.9%', result: 'pass', threshold: '- ', analysis: '资产变现压力较大' }
])

// ========== 新增：P0核心功能数据 ==========

// 资金备付分析
const fundReserve = ref({
  dailyReserveRatio: 12.5,
  dailyLevel1Reserve: 480,
  dailyLevel2Reserve: 720,
  trendData: [12.1, 12.2, 12.3, 12.4, 12.5, 12.5, 12.5], // 近7日备付率
  target: 10
})

// 流动性限额监测
const liquidityLimits = ref([
  {
    limitName: '流动性比例',
    limitValue: '≥25%',
    actualValue: '62.8%',
    utilization: 39.8,
    status: '正常',
    exceeded: false,
    lastUpdate: '2024-01-20'
  },
  {
    limitName: '流动性覆盖率(LCR)',
    limitValue: '≥100%',
    actualValue: '135.6%',
    utilization: 74.0,
    status: '正常',
    exceeded: false,
    lastUpdate: '2024-01-20'
  },
  {
    limitName: '净稳定资金比例(NSFR)',
    limitValue: '≥100%',
    actualValue: '128.3%',
    utilization: 78.0,
    status: '正常',
    exceeded: false,
    lastUpdate: '2024-01-20'
  },
  {
    limitName: '流动性缺口率(90天)',
    limitValue: '≥-10%',
    actualValue: '-5.2%',
    utilization: 52.0,
    status: '正常',
    exceeded: false,
    lastUpdate: '2024-01-20'
  },
  {
    limitName: '同业融入比例',
    limitValue: '≤33.3%',
    actualValue: '35.8%',
    utilization: 107.5,
    status: '超限',
    exceeded: true,
    lastUpdate: '2024-01-19'
  }
])

// 特定情景或事件监测
const liquidityScenarios = ref([
  {
    scenarioType: '市场融资困难',
    status: '正常',
    severity: '高',
    lastOccurrence: null,
    description: '金融市场出现系统性融资困难，同业融资成本大幅上升',
    actionRequired: '启动应急预案'
  },
  {
    scenarioType: '多次接近内部预警线',
    status: '预警',
    severity: '中',
    lastOccurrence: '2024-01-15',
    description: '流动性比例连续多日接近内部预警线30%',
    actionRequired: '加强资金头寸管理'
  },
  {
    scenarioType: '资产质量恶化',
    status: '正常',
    severity: '高',
    lastOccurrence: null,
    description: '由于信用风险事件导致资产质量下降，影响流动性',
    actionRequired: '启动应急变现'
  },
  {
    scenarioType: '触发应急计划',
    status: '正常',
    severity: '重大',
    lastOccurrence: null,
    description: '流动性指标跌破监管最低要求，触发应急计划',
    actionRequired: '立即启动应急计划'
  }
])

// ========== 图表引用 ==========
const positionMonitorRef = ref()
const assetStructureRef = ref()
const cashFlowForecastRef = ref()
const lcrTrendRef = ref()
const gapTrendRef = ref()
const gapByLineRef = ref()
const stressGapCompareRef = ref()
const stressMetricsRef = ref()
const reserveTrendRef = ref()

let positionMonitorChart = null
let assetStructureChart = null
let cashFlowForecastChart = null
let lcrTrendChart = null
let gapTrendChart = null
let gapByLineChart = null
let stressGapCompareChart = null
let stressMetricsChart = null
let reserveTrendChart = null

// ========== 工具函数 ==========
const getMetricClass = (metric) => {
  return `metric-card-${metric.status}`
}

const getMetricColor = (status) => {
  const colors = {
    normal: '#67c23a',
    warning: '#e6a23c',
    danger: '#f56c6c'
  }
  return colors[status] || colors.normal
}

const getTrendClass = (trend) => {
  const classes = {
    up: 'trend-up',
    down: 'trend-down',
    stable: 'trend-stable'
  }
  return classes[trend] || classes.stable
}

const getStatusType = (status) => {
  const types = {
    pending: 'warning',
    verified: 'success',
    reconciled: 'info'
  }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = {
    pending: '待核销',
    verified: '已核销',
    reconciled: '已对账'
  }
  return texts[status] || status
}

const getDeviationClass = (deviation) => {
  if (!deviation) return ''
  const num = parseFloat(deviation)
  if (num > 2) return 'deviation-high'
  if (num > 1) return 'deviation-medium'
  return 'deviation-low'
}

// 新增：情景监测辅助函数
const getScenarioTagType = (status) => {
  const types = {
    '正常': 'success',
    '预警': 'warning',
    '超限': 'danger'
  }
  return types[status] || 'info'
}

const getSeverityTagType = (severity) => {
  const types = {
    '重大': 'danger',
    '高': 'danger',
    '中': 'warning',
    '低': 'info'
  }
  return types[severity] || 'info'
}

const viewAllScenarios = () => {
  ElMessage.info('查看历史情景记录')
}

// ========== 图表初始化函数 ==========

const initPositionMonitorChart = () => {
  if (!positionMonitorRef.value) return
  positionMonitorChart = echarts.init(positionMonitorRef.value)
  const option = {
    tooltip: { trigger: 'axis' },
    legend: { top: 'top' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
    },
    yAxis: { type: 'value', name: '亿元' },
    series: [
      { name: '资金流入', type: 'bar', data: [85, 92, 88, 95, 78, 45, 32], itemStyle: { color: '#67c23a' } },
      { name: '资金流出', type: 'bar', data: [82, 88, 85, 90, 75, 42, 30], itemStyle: { color: '#f56c6c' } },
      { name: '备付金余额', type: 'line', data: [3, 4, 3, 5, 3, 3, 2], itemStyle: { color: '#409eff' } }
    ]
  }
  positionMonitorChart.setOption(option)
}

const initAssetStructureChart = () => {
  if (!assetStructureRef.value) return
  assetStructureChart = echarts.init(assetStructureRef.value)
  const option = {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    legend: { top: 'top' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'value', name: '亿元' },
    yAxis: { type: 'category', data: ['贷款', '证券投资', '同业资产', '存放央行', '存款', '同业负债', '发行债券'] },
    series: [
      { name: '资产', type: 'bar', stack: 'total', data: [12500, 3800, 2500, 1200, 0, 0, 0], itemStyle: { color: '#5470c6' } },
      { name: '负债', type: 'bar', stack: 'total', data: [0, 0, 0, 0, 15800, 2800, 1200], itemStyle: { color: '#91cc75' } }
    ]
  }
  assetStructureChart.setOption(option)
}

const initCashFlowForecastChart = () => {
  if (!cashFlowForecastRef.value) return
  cashFlowForecastChart = echarts.init(cashFlowForecastRef.value)
  const option = {
    tooltip: { trigger: 'axis' },
    legend: { top: 'top' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: ['T+1', 'T+2', 'T+3', 'T+4', 'T+5', 'T+6', 'T+7'] },
    yAxis: { type: 'value', name: '亿元' },
    series: [
      { name: '预计流入', type: 'bar', data: [95, 88, 92, 85, 90, 78, 72], itemStyle: { color: '#67c23a' } },
      { name: '预计流出', type: 'bar', data: [90, 85, 88, 82, 85, 75, 68], itemStyle: { color: '#f56c6c' } },
      { name: '净头寸', type: 'line', data: [5, 3, 4, 3, 5, 3, 4], itemStyle: { color: '#409eff' } }
    ]
  }
  cashFlowForecastChart.setOption(option)
}

const initLcrTrendChart = () => {
  if (!lcrTrendRef.value) return
  lcrTrendChart = echarts.init(lcrTrendRef.value)
  const option = {
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月', '6月'] },
    yAxis: { type: 'value', name: '%' },
    series: [{
      name: 'LCR',
      type: 'line',
      smooth: true,
      data: [128, 130, 132, 135, 134, 135.6],
      itemStyle: { color: '#5470c6' },
      markLine: {
        data: [{ yAxis: 100, name: '监管红线', lineStyle: { type: 'dashed', color: '#f56c6c' } }]
      }
    }]
  }
  lcrTrendChart.setOption(option)
}

const initGapTrendChart = () => {
  if (!gapTrendRef.value) return
  gapTrendChart = echarts.init(gapTrendRef.value)
  const option = {
    tooltip: { trigger: 'axis' },
    legend: { top: 'top' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月', '6月'] },
    yAxis: { type: 'value', name: '亿元' },
    series: [
      { name: '资产', type: 'bar', data: [28500, 28800, 29200, 29500, 29300, 29600], itemStyle: { color: '#5470c6' } },
      { name: '负债', type: 'bar', data: [27500, 27800, 28100, 28400, 28200, 28500], itemStyle: { color: '#91cc75' } },
      { name: '流动性缺口', type: 'line', data: [1000, 1000, 1100, 1100, 1100, 1100], itemStyle: { color: '#fac858' } }
    ]
  }
  gapTrendChart.setOption(option)
}

const initGapByLineChart = () => {
  if (!gapByLineRef.value) return
  gapByLineChart = echarts.init(gapByLineRef.value)
  const option = {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    legend: { top: 'top' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: ['公司业务', '个人业务', '同业业务', '金融市场', '资产管理'] },
    yAxis: { type: 'value', name: '亿元' },
    series: [
      { name: '流入', type: 'bar', data: [12500, 8500, 3200, 2800, 1500], itemStyle: { color: '#67c23a' } },
      { name: '流出', type: 'bar', data: [11800, 8200, 3000, 2650, 1450], itemStyle: { color: '#f56c6c' } },
      { name: '缺口', type: 'line', data: [700, 300, 200, 150, 50], itemStyle: { color: '#409eff' } }
    ]
  }
  gapByLineChart.setOption(option)
}

const initStressGapCompareChart = () => {
  if (!stressGapCompareRef.value) return
  stressGapCompareChart = echarts.init(stressGapCompareRef.value)
  const option = {
    tooltip: { trigger: 'axis' },
    legend: { top: 'top' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: ['1-7天', '8-30天', '31-90天', '91-180天', '181-365天'] },
    yAxis: { type: 'value', name: '亿元' },
    series: [
      { name: '正常情景', type: 'line', data: [70, 30, 140, 130, 170], itemStyle: { color: '#67c23a' } },
      { name: '轻度压力', type: 'line', data: [50, 20, 100, 90, 120], itemStyle: { color: '#e6a23c' } },
      { name: '中度压力', type: 'line', data: [30, 10, 60, 50, 80], itemStyle: { color: '#f56c6c' } },
      { name: '重度压力', type: 'line', data: [10, -10, 20, 10, 40], itemStyle: { color: '#909399' } }
    ]
  }
  stressGapCompareChart.setOption(option)
}

const initStressMetricsChart = () => {
  if (!stressMetricsRef.value) return
  stressMetricsChart = echarts.init(stressMetricsRef.value)
  const option = {
    tooltip: { trigger: 'axis' },
    legend: { top: 'top' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: ['流动性比例', 'LCR', 'NSFR', '优质流动性资产'] },
    yAxis: { type: 'value', name: '%' },
    series: [
      { name: '正常情景', type: 'bar', data: [48.5, 135.6, 128.3, 15.2], itemStyle: { color: '#67c23a' } },
      { name: '轻度压力', type: 'bar', data: [43.2, 125.5, 122.1, 13.8], itemStyle: { color: '#e6a23c' } },
      { name: '中度压力', type: 'bar', data: [38.5, 115.2, 115.6, 12.1], itemStyle: { color: '#f56c6c' } }
    ]
  }
  stressMetricsChart.setOption(option)
}

// ========== 事件处理函数 ==========

const handleTabChange = (tabName) => {
  nextTick(() => {
    if (tabName === 'dashboard') {
      initDashboardCharts()
    } else if (tabName === 'gap') {
      initGapCharts()
    } else if (tabName === 'stress') {
      initStressCharts()
    }
  })
}

const initDashboardCharts = () => {
  initPositionMonitorChart()
  initAssetStructureChart()
  initCashFlowForecastChart()
  initLcrTrendChart()
  initReserveTrendChart()
}

const initGapCharts = () => {
  initGapTrendChart()
  initGapByLineChart()
}

const initStressCharts = () => {
  initStressGapCompareChart()
  initStressMetricsChart()
}

// 新增：初始化资金备付趋势图
const initReserveTrendChart = () => {
  if (!reserveTrendRef.value) return
  reserveTrendChart = echarts.init(reserveTrendRef.value)
  reserveTrendChart.setOption({
    grid: { top: 10, right: 10, bottom: 20, left: 40 },
    xAxis: {
      type: 'category',
      data: ['D-6', 'D-5', 'D-4', 'D-3', 'D-2', 'D-1', '今日'],
      axisLabel: { fontSize: 10 }
    },
    yAxis: {
      type: 'value',
      axisLabel: { formatter: '{value}%' }
    },
    series: [{
      type: 'line',
      data: fundReserve.value.trendData,
      smooth: true,
      itemStyle: { color: '#67c23a' },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(103, 194, 58, 0.3)' },
          { offset: 1, color: 'rgba(103, 194, 58, 0.05)' }
        ])
      },
      lineStyle: { width: 2 },
      markLine: {
        data: [{ yAxis: fundReserve.value.target, name: '目标线' }],
        lineStyle: { color: '#f56c6c', type: 'dashed' }
      }
    }]
  })
}

const refreshData = () => {
  // TODO: 调用API刷新数据
  ElMessage.success('数据刷新成功')
}

const exportData = () => {
  // TODO: 调用API导出数据
  ElMessage.success('数据导出成功')
}

const handlePositionSearch = () => {
  // TODO: 根据筛选条件查询头寸数据
  ElMessage.info('查询功能开发中')
}

const resetPositionFilter = () => {
  positionFilter.value = {
    type: '',
    currency: '',
    status: '',
    dateRange: []
  }
}

const handleAddPosition = () => {
  // TODO: 打开新增头寸预报对话框
  ElMessage.info('新增预报功能开发中')
}

const handleBatchVerify = () => {
  // TODO: 批量核销头寸
  ElMessage.info('批量核销功能开发中')
}

const handleVerify = (row) => {
  // TODO: 核销单条头寸记录
  ElMessage.info(`核销记录 ${row.id}`)
}

const handleViewDetail = (row) => {
  // TODO: 查看头寸详情
  ElMessage.info(`查看详情 ${row.id}`)
}

const handlePositionSizeChange = (size) => {
  positionPagination.value.pageSize = size
  // TODO: 重新加载数据
}

const handlePositionCurrentChange = (page) => {
  positionPagination.value.current = page
  // TODO: 重新加载数据
}

const handleExportGap = () => {
  // TODO: 导出缺口报表
  ElMessage.success('缺口报表导出成功')
}

const handleSaveThreshold = () => {
  // TODO: 保存预警阈值设置
  ElMessage.success('预警阈值保存成功')
}

const handleScenarioChange = (scenario) => {
  // TODO: 根据选择的情景重新计算压力测试结果
  ElMessage.info(`切换到${scenario}情景`)
  nextTick(() => {
    initStressCharts()
  })
}

const handleRunCustomTest = () => {
  // TODO: 运行自定义压力测试
  ElMessage.success('自定义压力测试运行完成')
  nextTick(() => {
    initStressCharts()
  })
}

const handleExportStress = () => {
  // TODO: 导出压力测试报告
  ElMessage.success('压力测试报告导出成功')
}

const handleResize = () => {
  positionMonitorChart?.resize()
  assetStructureChart?.resize()
  cashFlowForecastChart?.resize()
  lcrTrendChart?.resize()
  gapTrendChart?.resize()
  gapByLineChart?.resize()
  stressGapCompareChart?.resize()
  stressMetricsChart?.resize()
  reserveTrendChart?.resize()
}

// ========== 生命周期钩手 ==========

onMounted(() => {
  nextTick(() => {
    initDashboardCharts()
  })
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  positionMonitorChart?.dispose()
  assetStructureChart?.dispose()
  cashFlowForecastChart?.dispose()
  lcrTrendChart?.dispose()
  gapTrendChart?.dispose()
  gapByLineChart?.dispose()
  stressGapCompareChart?.dispose()
  stressMetricsChart?.dispose()
  reserveTrendChart?.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped lang="scss">
.liquidity-risk {
  .header-card {
    margin-bottom: 20px;
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    .title-section h2 {
      margin: 0 0 8px 0;
      font-size: 20px;
      font-weight: 600;
      color: #333;
    }

    .subtitle {
      margin: 0;
      font-size: 13px;
      color: #999;
    }

    .action-section {
      display: flex;
      gap: 12px;
    }
  }

  .card-header-flex {
    display: flex;
    justify-content: space-between;
    align-items: center;
    width: 100%;
  }

  .tabs-card {
    .chart-container {
      width: 100%;
      height: 350px;
    }
  }

  .tab-content {
    padding-top: 20px;
  }

  .chart-row {
    margin-bottom: 20px;
  }

  .chart-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  // ========== 监测驾驶舱样式 ==========
  .metrics-scroll-container {
    margin-bottom: 20px;
    overflow-x: auto;
    overflow-y: visible;
    -webkit-overflow-scrolling: touch;

    &::-webkit-scrollbar {
      height: 8px;
    }

    &::-webkit-scrollbar-thumb {
      background-color: #c1c1c1;
      border-radius: 4px;

      &:hover {
        background-color: #a8a8a8;
      }
    }
  }

  .metrics-wrapper {
    display: flex;
    gap: 15px;
    padding-bottom: 10px;
    min-width: max-content;
  }

  .metric-card {
    min-width: 180px;
    width: 180px;
    text-align: center;
    cursor: pointer;
    transition: all 0.3s;

    &:hover {
      transform: translateY(-4px);
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
    }

    .metric-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 12px;
      padding: 0 8px;

      .metric-name {
        font-size: 14px;
        font-weight: 500;
        color: #666;
      }

      .el-icon {
        font-size: 18px;
      }

      .trend-up {
        color: #67c23a;
      }

      .trend-down {
        color: #f56c6c;
      }

      .trend-stable {
        color: #909399;
      }
    }

    .metric-value {
      font-size: 28px;
      font-weight: 600;
      margin-bottom: 8px;
    }

    .metric-threshold {
      font-size: 12px;
      color: #999;
    }

    &.metric-card-normal {
      border-left: 4px solid #67c23a;
    }

    &.metric-card-warning {
      border-left: 4px solid #e6a23c;
    }

    &.metric-card-danger {
      border-left: 4px solid #f56c6c;
    }
  }

  // ========== 头寸管理样式 ==========
  .filter-card {
    margin-bottom: 20px;
  }

  .el-table {
    font-size: 13px;

    .el-table__cell {
      padding: 8px 0;
    }
  }

  .deviation-low {
    color: #67c23a;
  }

  .deviation-medium {
    color: #e6a23c;
  }

  .deviation-high {
    color: #f56c6c;
  }

  .kpi-card {
    text-align: center;
    padding: 20px;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border-radius: 8px;
    color: white;

    .kpi-value {
      font-size: 36px;
      font-weight: 600;
      margin-bottom: 8px;
    }

    .kpi-label {
      font-size: 14px;
      opacity: 0.9;
      margin-bottom: 4px;
    }

    .kpi-trend {
      font-size: 12px;
      opacity: 0.8;
    }
  }

  // ========== 缺口管理样式 ==========
  .el-form {
    .el-form-item {
      margin-bottom: 18px;
    }
  }

  // ========== 压力测试样式 ==========
  .scenario-selector {
    margin-bottom: 20px;

    .el-radio-group {
      display: flex;
      flex-wrap: wrap;
      gap: 10px;
    }
  }

  .el-slider {
    .el-slider__marks-text {
      font-size: 12px;
      color: #999;
    }
  }

  // ========== 新增：P0核心功能样式 ==========
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .fund-reserve-card {
    margin-bottom: 20px;

    .reserve-item {
      padding: 16px;
      border: 1px solid #ebeef5;
      border-radius: 8px;
      background: #fafafa;

      .reserve-label {
        font-size: 13px;
        color: #666;
        margin-bottom: 8px;
      }

      .reserve-value {
        font-size: 24px;
        font-weight: 600;
        color: #409eff;
        margin-bottom: 4px;
      }

      .reserve-target {
        font-size: 12px;
        color: #909399;
      }

      .reserve-chart {
        .mini-chart {
          height: 80px;
          width: 100%;
        }
      }
    }
  }

  .scenario-card {
    margin-bottom: 20px;
  }

  .el-table {
    .el-progress {
      width: 100%;
    }
  }
}

// ========== 响应式设计 ==========
@media (max-width: 768px) {
  .liquidity-risk {
    .card-header {
      flex-direction: column;
      align-items: flex-start;
      gap: 15px;

      .action-section {
        width: 100%;

        .el-button {
          flex: 1;
        }
      }
    }

    .metrics-wrapper {
      gap: 10px;
    }

    .metric-card {
      min-width: 140px;
      width: 140px;

      .metric-value {
        font-size: 24px;
      }
    }

    .chart-container {
      height: 280px !important;
    }

    .kpi-card {
      margin-bottom: 15px;
    }

    .el-table .el-table__cell {
      padding: 6px 0;
    }

    .scenario-selector .el-radio-group {
      flex-direction: column;

      .el-radio-button {
        width: 100%;
        margin-bottom: 8px;
      }
    }
  }
}

@media (max-width: 480px) {
  .liquidity-risk {
    .metric-card {
      min-width: 120px;
      width: 120px;

      .metric-header {
        padding: 0 4px;
      }

      .metric-name {
        font-size: 12px;
      }

      .metric-value {
        font-size: 20px;
      }

      .metric-threshold {
        font-size: 11px;
      }
    }

    .chart-container {
      height: 220px !important;
    }
  }
}
</style>
