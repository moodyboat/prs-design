<template>
  <el-dialog
    v-model="visible"
    :title="title"
    :width="width"
    :fullscreen="fullscreen"
    destroy-on-close
    @closed="handleClosed"
  >
    <!-- 穿透导航面包屑 -->
    <div class="drill-breadcrumb" v-if="breadcrumbs.length > 0">
      <el-breadcrumb separator=">">
        <el-breadcrumb-item
          v-for="(item, index) in breadcrumbs"
          :key="index"
          :to="item.path"
          @click.prevent="handleBreadcrumbClick(index)"
        >
          {{ item.name }}
        </el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <!-- 穿透内容 -->
    <div class="drill-content" v-loading="loading">
      <!-- 指标穿透 -->
      <div v-if="type === 'indicator'" class="indicator-drill">
        <el-tabs v-model="activeTab">
          <!-- 基本信息 -->
          <el-tab-pane label="基本信息" name="basic">
            <el-descriptions :column="2" border>
              <el-descriptions-item label="指标名称">
                {{ data.name }}
              </el-descriptions-item>
              <el-descriptions-item label="指标编码">
                {{ data.code }}
              </el-descriptions-item>
              <el-descriptions-item label="当前值">
                <span class="value-highlight">{{ data.value }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="监测频率">
                {{ data.frequency }}
              </el-descriptions-item>
              <el-descriptions-item label="同比">
                <span :class="data.yoyClass">{{ data.yoy }}</span>
                <span v-if="data.yoyExplanation" class="explanation">（{{ data.yoyExplanation }}）</span>
              </el-descriptions-item>
              <el-descriptions-item label="环比">
                <span :class="data.qoqClass">{{ data.qoq }}</span>
                <span v-if="data.qoqExplanation" class="explanation">（{{ data.qoqExplanation }}）</span>
              </el-descriptions-item>
              <el-descriptions-item label="计算公式" :span="2">
                {{ data.formula }}
              </el-descriptions-item>
            </el-descriptions>

            <!-- 下钻分析 -->
            <div v-if="data.type === 'formula' && data.components" class="drill-section">
              <div class="section-title">🔍 组成指标</div>
              <el-table
                :data="data.components"
                stripe
                border
                max-height="400"
              >
                <el-table-column prop="name" label="指标名称" width="200" />
                <el-table-column prop="code" label="指标编码" width="150" />
                <el-table-column label="类型" width="120">
                  <template #default="{ row }">
                    <el-tag :type="row.type === 'aggregate' ? 'warning' : 'info'" size="small">
                      {{ row.type === 'aggregate' ? '聚合型' : row.type === 'formula' ? '公式型' : '基础型' }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="value" label="数值" width="150">
                  <template #default="{ row }">
                    <span class="value-highlight">{{ row.value }}</span>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="150">
                  <template #default="{ row }">
                    <el-button
                      v-if="row.canDrill"
                      link
                      type="primary"
                      size="small"
                      @click="drillToComponent(row)"
                    >
                      🔍 查看详情
                    </el-button>
                    <span v-else style="color: #999;">不可下钻</span>
                  </template>
                </el-table-column>
              </el-table>
            </div>

            <div v-else-if="data.type === 'aggregate' && data.detailTable" class="drill-section">
              <div class="section-title">🔍 业务明细</div>
              <el-table
                :data="getBusinessDetails(data.detailTable)"
                stripe
                border
                max-height="400"
              >
                <el-table-column prop="id" label="编号" width="100" />
                <el-table-column prop="date" label="日期" width="120" />
                <el-table-column prop="name" label="名称" width="150" />
                <el-table-column prop="amount" label="金额（万元）" width="140">
                  <template #default="{ row }">
                    <span :style="{ color: row.amount >= 0 ? '#67c23a' : '#f56c6c', fontWeight: 600 }">
                      {{ formatValue(row.amount) }}
                    </span>
                  </template>
                </el-table-column>
                <el-table-column prop="ratio" label="占比" width="100" />
              </el-table>
            </div>
          </el-tab-pane>

          <!-- 历史趋势 -->
          <el-tab-pane label="📈 历史趋势" name="trend">
            <div class="trend-controls">
              <el-radio-group v-model="trendPeriod" size="small">
                <el-radio-button label="month">月度</el-radio-button>
                <el-radio-button label="quarter">季度</el-radio-button>
                <el-radio-button label="year">年度</el-radio-button>
              </el-radio-group>
              <el-date-picker
                v-model="trendDateRange"
                type="daterange"
                size="small"
                placeholder="选择日期范围"
                @change="loadTrendData"
              />
            </div>
            <div ref="trendChartRef" class="trend-chart"></div>
          </el-tab-pane>

          <!-- 对标分析 -->
          <el-tab-pane label="对标分析" name="benchmark">
            <div class="benchmark-content">
              <el-row :gutter="20">
                <el-col :span="8">
                  <el-card class="benchmark-card">
                    <div class="benchmark-title">与监管标准对比</div>
                    <div class="benchmark-comparison">
                      <div class="comparison-item">
                        <span class="label">监管阈值：</span>
                        <span class="value threshold">{{ data.regulatoryThreshold }}</span>
                      </div>
                      <div class="comparison-item">
                        <span class="label">当前值：</span>
                        <span class="value current">{{ data.value }}</span>
                      </div>
                      <div class="comparison-item">
                        <span class="label">差异：</span>
                        <span class="value" :class="data.complianceClass">{{ data.complianceDiff }}</span>
                      </div>
                    </div>
                  </el-card>
                </el-col>
                <el-col :span="8">
                  <el-card class="benchmark-card">
                    <div class="benchmark-title">与行业均值对比</div>
                    <div class="benchmark-comparison">
                      <div class="comparison-item">
                        <span class="label">行业均值：</span>
                        <span class="value">{{ data.industryAverage }}</span>
                      </div>
                      <div class="comparison-item">
                        <span class="label">本公司值：</span>
                        <span class="value">{{ data.value }}</span>
                      </div>
                      <div class="comparison-item">
                        <span class="label">差异：</span>
                        <span class="value" :class="data.benchmarkDiffClass">{{ data.benchmarkDiff }}</span>
                      </div>
                    </div>
                  </el-card>
                </el-col>
                <el-col :span="8">
                  <el-card class="benchmark-card">
                    <div class="benchmark-title">行业排名</div>
                    <div class="ranking-info">
                      <div class="rank-value">{{ data.rank }}</div>
                      <div class="rank-description">在{{ data.totalCompanies }}家财务公司中</div>
                      <el-progress
                        :percentage="data.rankPercent"
                        :color="data.rankPercent < 30 ? '#67c23a' : data.rankPercent < 70 ? '#e6a23c' : '#f56c6c'"
                      />
                    </div>
                  </el-card>
                </el-col>
              </el-row>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>

      <!-- 客户穿透 -->
      <div v-else-if="type === 'customer'" class="customer-drill">
        <el-tabs v-model="activeTab">
          <!-- 客户基本信息 -->
          <el-tab-pane label="基本信息" name="basic">
            <el-descriptions :column="2" border>
              <el-descriptions-item label="成员单位名称">
                {{ data.name }}
              </el-descriptions-item>
              <el-descriptions-item label="统一社会信用代码">
                {{ data.creditCode }}
              </el-descriptions-item>
              <el-descriptions-item label="所属集团">
                {{ data.group }}
              </el-descriptions-item>
              <el-descriptions-item label="风险等级">
                <el-tag :type="getRiskTagType(data.riskLevel)">{{ data.riskLevel }}</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="信用等级">
                <el-tag :type="getCreditTagType(data.creditLevel)">{{ data.creditLevel }}</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="授信额度">
                {{ data.creditLimit }}
              </el-descriptions-item>
              <el-descriptions-item label="用信余额">
                {{ data.creditUsed }}
              </el-descriptions-item>
              <el-descriptions-item label="用信比例">
                {{ data.creditRatio }}
              </el-descriptions-item>
            </el-descriptions>
          </el-tab-pane>

          <!-- 业务统计 -->
          <el-tab-pane label="业务统计" name="statistics">
            <el-row :gutter="20" class="stats-row">
              <el-col :span="6" v-for="stat in data.statistics" :key="stat.name">
                <el-card class="stat-card">
                  <div class="stat-value">{{ stat.value }}</div>
                  <div class="stat-name">{{ stat.name }}</div>
                  <div class="stat-trend" :class="stat.trendClass">
                    <el-icon><component :is="stat.trendIcon" /></el-icon>
                    <span>{{ stat.trend }}</span>
                  </div>
                </el-card>
              </el-col>
            </el-row>

            <el-divider></el-divider>

            <h4>业务明细</h4>
            <el-table :data="data.businessDetails" stripe border>
              <el-table-column prop="type" label="业务类型" width="150" />
              <el-table-column prop="balance" label="余额（万元）" width="150" />
              <el-table-column prop="proportion" label="占比" width="100" />
              <el-table-column prop="trend" label="趋势" width="100">
                <template #default="{ row }">
                  <el-tag :type="row.trend === '上升' ? 'danger' : 'success'" size="small">
                    {{ row.trend }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="100">
                <template #default="{ row }">
                  <el-button link type="primary" size="small" @click="viewBusinessDetail(row)">
                    查看明细
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>

          <!-- 风险信息 -->
          <el-tab-pane label="风险信息" name="risk">
            <el-timeline>
              <el-timeline-item
                v-for="risk in data.risks"
                :key="risk.id"
                :timestamp="risk.date"
                :type="risk.level === '高' ? 'danger' : risk.level === '中' ? 'warning' : 'info'"
              >
                <h4>{{ risk.title }}</h4>
                <p>{{ risk.description }}</p>
                <div class="risk-actions">
                  <el-button link type="primary" size="small">查看详情</el-button>
                  <el-button link type="primary" size="small">下载报告</el-button>
                </div>
              </el-timeline-item>
            </el-timeline>
          </el-tab-pane>
        </el-tabs>
      </div>

      <!-- 数据明细表格 -->
      <div v-else-if="type === 'dataDetail'" class="data-detail-drill">
        <div class="detail-header">
          <h3>{{ data.title }}</h3>
          <div class="detail-summary">
            <el-statistic title="总金额" :value="data.totalAmount" suffix="亿元" />
            <el-statistic title="记录数" :value="data.totalCount" suffix="条" />
            <el-statistic title="更新时间" :value="data.updateTime" />
          </div>
        </div>

        <el-divider></el-divider>

        <!-- 搜索栏 -->
        <div class="search-bar">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索成员单位"
            style="width: 250px"
            clearable
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-select v-model="searchFilter" placeholder="全部类型" style="width: 150px">
            <el-option label="全部" value="" />
            <el-option label="集团成员" value="group" />
            <el-option label="外部单位" value="external" />
          </el-select>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="resetSearch">重置</el-button>
          <el-button link type="primary" @click="exportDetail">
            <el-icon><Download /></el-icon>
            导出
          </el-button>
        </div>

        <!-- 数据表格 -->
        <el-table
          :data="paginatedData"
          stripe
          border
          :max-height="500"
          @sort-change="handleSort"
        >
          <el-table-column prop="name" label="名称" width="200" sortable />
          <el-table-column prop="type" label="类型" width="120">
            <template #default="{ row }">
              <el-tag size="small">{{ row.type }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="amount" label="金额（亿元）" width="150" sortable />
          <el-table-column prop="proportion" label="占比" width="100" sortable />
          <el-table-column prop="date" label="日期" width="120" sortable />
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" size="small" @click="viewRowDetail(row)">
                查看详情
              </el-button>
              <el-button link type="primary" size="small" @click="drillDown(row)">
                继续穿透
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <!-- 分页 -->
        <div class="pagination-container">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50, 100]"
            :total="total"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="handleSizeChange"
            @current-change="handlePageChange"
          />
        </div>
      </div>
    </div>

    <!-- 底部操作栏 -->
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="handleExport" v-if="showExport">
          <el-icon><Download /></el-icon>
          导出数据
        </el-button>
        <el-button @click="handleRefresh" v-if="showRefresh">
          <el-icon><Refresh /></el-icon>
          刷新数据
        </el-button>
        <el-button @click="visible = false">关闭</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, computed, watch, nextTick, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Download, Refresh, ArrowUp, ArrowDown } from '@element-plus/icons-vue'
import * as echarts from 'echarts'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  type: {
    type: String,
    default: 'indicator' // indicator, customer, dataDetail
  },
  title: {
    type: String,
    default: '详情'
  },
  data: {
    type: Object,
    default: () => ({})
  },
  width: {
    type: String,
    default: '80%'
  },
  fullscreen: {
    type: Boolean,
    default: false
  },
  showExport: {
    type: Boolean,
    default: true
  },
  showRefresh: {
    type: Boolean,
    default: true
  }
})

const emit = defineEmits(['update:modelValue', 'drillDown', 'refresh', 'export'])

const visible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const loading = ref(false)
const activeTab = ref('basic')
const breadcrumbs = ref([])
const data = ref({})
const trendChartRef = ref()
let trendChart = null

// 搜索相关
const searchKeyword = ref('')
const searchFilter = ref('')
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)

// 趋势控制
const trendPeriod = ref('month')
const trendDateRange = ref([])

// 分页数据
const paginatedData = computed(() => {
  // 模拟分页数据
  return data.value.detailList || []
})

// 风险等级标签类型
const getRiskTagType = (level) => {
  const map = { '低': 'success', '中': 'warning', '高': 'danger' }
  return map[level] || 'info'
}

// 信用等级标签类型
const getCreditTagType = (level) => {
  if (level.startsWith('AAA')) return 'success'
  if (level.startsWith('AA')) return 'primary'
  if (level.startsWith('A')) return 'warning'
  return 'info'
}

// 加载趋势数据
const loadTrendData = () => {
  // 模拟加载趋势数据
  ElMessage.info('加载趋势数据...')
}

// 面包屑点击
const handleBreadcrumbClick = (index) => {
  if (index === breadcrumbs.value.length - 1) return

  // 返回到上一级
  breadcrumbs.value = breadcrumbs.value.slice(0, index + 1)
  // 重新加载数据
}

// 穿透到下一级
const drillDown = (rowData, type) => {
  emit('drillDown', { rowData, type })
}

// 查看业务详情
const viewBusinessDetail = (row) => {
  ElMessage.info(`查看${row.type}业务详情`)
}

// 获取业务明细数据（模拟）
const businessDetailsData = {
  'capital_details': [
    { id: 'C001', date: '2024-09-30', name: '实收资本', amount: 5000000, ratio: '41.7%' },
    { id: 'C002', date: '2024-09-30', name: '资本公积', amount: 3000000, ratio: '25.0%' },
    { id: 'C003', date: '2024-09-30', name: '盈余公积', amount: 2000000, ratio: '16.7%' },
    { id: 'C004', date: '2024-09-30', name: '一般风险准备', amount: 1000000, ratio: '8.3%' },
    { id: 'C005', date: '2024-09-30', name: '未分配利润', amount: 1000000, ratio: '8.3%' }
  ],
  'risk_asset_details': [
    { id: 'R001', date: '2024-09-30', name: '信用风险资产', amount: 65000000, ratio: '78.5%' },
    { id: 'R002', date: '2024-09-30', name: '市场风险资产', amount: 8000000, ratio: '9.7%' },
    { id: 'R003', date: '2024-09-30', name: '操作风险资产', amount: 9760000, ratio: '11.8%' }
  ],
  'npl_details': [
    { id: 'N001', date: '2024-09-30', name: '次级贷款', amount: 350000, ratio: '58.9%' },
    { id: 'N002', date: '2024-09-30', name: '可疑贷款', amount: 180000, ratio: '30.3%' },
    { id: 'N003', date: '2024-09-30', name: '损失贷款', amount: 64000, ratio: '10.8%' }
  ]
}

const getBusinessDetails = (detailTable) => {
  return businessDetailsData[detailTable] || []
}

// 格式化数值
const formatValue = (value) => {
  if (typeof value === 'number') {
    return value.toLocaleString()
  }
  return value
}

// 下钻到组成指标
const drillToComponent = (component) => {
  ElMessage.success(`正在查看 ${component.name} 的详情...`)
  // TODO: 这里可以实现更深层的下钻逻辑
}

// 查看行详情
const viewRowDetail = (row) => {
  ElMessage.info(`查看${row.name}的详细信息`)
}

// 搜索
const handleSearch = () => {
  loading.value = true
  setTimeout(() => {
    loading.value = false
    ElMessage.success('搜索完成')
  }, 500)
}

// 重置搜索
const resetSearch = () => {
  searchKeyword.value = ''
  searchFilter.value = ''
  currentPage.value = 1
}

// 导出明细
const exportDetail = () => {
  ElMessage.success('数据导出成功')
}

// 分页处理
const handleSizeChange = (val) => {
  pageSize.value = val
}

const handlePageChange = (val) => {
  currentPage.value = val
}

// 排序处理
const handleSort = (column) => {
  console.log('排序:', column.prop)
}

// 处理关闭
const handleClosed = () => {
  breadcrumbs.value = []
  activeTab.value = 'basic'
}

// 刷新
const handleRefresh = () => {
  loading.value = true
  setTimeout(() => {
    loading.value = false
    ElMessage.success('数据已刷新')
    emit('refresh')
  }, 500)
}

// 导出
const handleExport = () => {
  emit('export')
}

// 监听数据变化
watch(() => props.modelValue, (newVal) => {
  if (newVal && props.data) {
    // 从 props 更新 data
    data.value = props.data
    nextTick(() => {
      initTrendChart()
    })
  }
})

// 监听 props.data 变化
watch(() => props.data, (newData) => {
  if (newData) {
    data.value = newData
  }
}, { immediate: true })

// 初始化趋势图表
const initTrendChart = () => {
  if (!trendChartRef.value || !data.value.trendData) return

  if (trendChart) {
    trendChart.dispose()
  }

  trendChart = echarts.init(trendChartRef.value)

  const option = {
    tooltip: { trigger: 'axis' },
    legend: { top: 'top' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: ['2024-07', '2024-08', '2024-09', '2024-10', '2024-11', '2024-12', '2025-01']
    },
    yAxis: {
      type: 'value',
      name: '%'
    },
    series: [{
      name: data.value.name || '指标值',
      type: 'line',
      smooth: true,
      data: data.value.trendData,
      itemStyle: { color: '#409eff' },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
          { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }
        ])
      }
    }]
  }

  trendChart.setOption(option)
}

// 暴露方法给父组件
const open = (drillData) => {
  data.value = drillData
  visible.value = true

  if (drillData.breadcrumb) {
    breadcrumbs.value = drillData.breadcrumb
  }

  nextTick(() => {
    initTrendChart()
  })
}

defineExpose({
  open
})

onUnmounted(() => {
  if (trendChart) {
    trendChart.dispose()
  }
})
</script>

<style scoped lang="scss">
.drill-breadcrumb {
  margin-bottom: 20px;
  padding: 10px;
  background: #f5f7fa;
  border-radius: 4px;

  .el-breadcrumb {
    font-size: 14px;
  }
}

.drill-content {
  min-height: 400px;

  .value-highlight {
    font-size: 24px;
    font-weight: 600;
    color: #409eff;
  }

  .trend-up {
    color: #67c23a;
  }

  .trend-down {
    color: #f56c6c;
  }

  .numerator-denominator {
    display: flex;
    flex-direction: column;
    gap: 8px;

    .label {
      font-weight: 600;
      color: #606266;
    }

    .value {
      color: #303133;
    }
  }

  .explanation {
    margin-left: 8px;
    font-size: 12px;
    color: #909399;
  }

  // 趋势控制栏
  .trend-controls {
    display: flex;
    gap: 12px;
    margin-bottom: 20px;
    padding: 16px;
    background: #f5f7fa;
    border-radius: 4px;
  }

  .trend-chart {
    width: 100%;
    height: 400px;
  }

  // 对标分析
  .benchmark-content {
    .benchmark-card {
      .benchmark-title {
        text-align: center;
        font-weight: 600;
        margin-bottom: 20px;
        color: #303133;
      }

      .benchmark-comparison {
        .comparison-item {
          display: flex;
          justify-content: space-between;
          padding: 12px 0;
          border-bottom: 1px solid #ebeef5;

          &:last-child {
            border-bottom: none;
          }

          .label {
            color: #606266;
          }

          .value {
            font-weight: 600;
            color: #303133;

            &.threshold {
              color: #67c23a;
            }

            &.current {
              color: #409eff;
            }

            &.good {
              color: #67c23a;
            }

            &.bad {
              color: #f56c6c;
            }
          }
        }
      }
    }

    .ranking-info {
      text-align: center;

      .rank-value {
        font-size: 48px;
        font-weight: 700;
        color: #409eff;
        line-height: 1;
      }

      .rank-description {
        margin-top: 8px;
        color: #909399;
        font-size: 13px;
      }

      .el-progress {
        margin-top: 16px;
      }
    }
  }

  // 客户穿透
  .customer-drill {
    .stats-row {
      margin-bottom: 20px;

      .stat-card {
        text-align: center;
        padding: 16px;

        .stat-value {
          font-size: 28px;
          font-weight: 600;
          color: #409eff;
          margin-bottom: 8px;
        }

        .stat-name {
          font-size: 14px;
          color: #606266;
          margin-bottom: 8px;
        }

        .stat-trend {
          display: flex;
          align-items: center;
          justify-content: center;
          gap: 4px;
          font-size: 12px;

          &.trend-up {
            color: #67c23a;
          }

          &.trend-down {
            color: #f56c6c;
          }
        }
      }
    }

    .el-timeline {
      padding-left: 0;
    }
  }

  // 数据明细穿透
  .data-detail-drill {
    .detail-header {
      h3 {
        margin: 0 0 20px 0;
        font-size: 18px;
        font-weight: 600;
        color: #303133;
      }

      .detail-summary {
        display: flex;
        gap: 40px;
        margin-bottom: 20px;
      }
    }

    .search-bar {
      display: flex;
      gap: 12px;
      margin-bottom: 20px;
      padding: 16px;
      background: #f5f7fa;
      border-radius: 4px;
    }

    .pagination-container {
      display: flex;
      justify-content: center;
      margin-top: 20px;
    }
  }

  // 下钻分析
  .drill-section {
    margin-top: 24px;

    .section-title {
      font-size: 15px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 16px;
      padding-bottom: 10px;
      border-bottom: 2px solid #409eff;
    }

    .no-drill-hint {
      padding: 40px 0;
      text-align: center;
    }
  }
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}
</style>
