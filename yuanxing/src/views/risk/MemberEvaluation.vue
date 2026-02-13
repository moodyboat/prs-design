<template>
  <div class="member-evaluation">
    <el-card shadow="hover" class="header-card">
      <div class="card-header">
        <div class="title-section">
          <h2>成员单位360度评价及预警</h2>
          <p class="subtitle">全面评估成员单位风险状况和经营水平</p>
        </div>
        <div class="action-section">
          <el-button @click="exportReport">
            <el-icon><Download /></el-icon>
            导出报告
          </el-button>
          <el-button type="primary" @click="refreshData">
            <el-icon><Refresh /></el-icon>
            刷新数据
          </el-button>
        </div>
      </div>
    </el-card>

    <el-card shadow="hover" class="filter-card">
      <el-form :inline="true" :model="filterForm">
        <el-form-item label="评价周期">
          <el-date-picker
            v-model="filterForm.period"
            type="month"
            placeholder="选择月份"
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="单位类型">
          <el-select v-model="filterForm.unitType" placeholder="全部类型" style="width: 150px">
            <el-option label="子公司" value="subsidiary" />
            <el-option label="分公司" value="branch" />
            <el-option label="事业部" value="division" />
          </el-select>
        </el-form-item>
        <el-form-item label="风险等级">
          <el-select v-model="filterForm.riskLevel" placeholder="全部等级" style="width: 150px">
            <el-option label="低风险" value="low" />
            <el-option label="中风险" value="medium" />
            <el-option label="高风险" value="high" />
          </el-select>
        </el-form-item>
      </el-form>
    </el-card>

    <el-row :gutter="20" class="stats-row">
      <el-col :xs="24" :sm="12" :md="6" v-for="stat in stats" :key="stat.id">
        <el-card class="stat-card">
          <div class="stat-value">{{ stat.value }}</div>
          <div class="stat-label">{{ stat.label }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="evaluation-list-card">
      <template #header>
        <div class="card-header">
          <span>成员单位评价列表</span>
          <el-radio-group v-model="viewMode" size="small">
            <el-radio-button label="card">卡片视图</el-radio-button>
            <el-radio-button label="table">表格视图</el-radio-button>
          </el-radio-group>
        </div>
      </template>

      <div v-if="viewMode === 'card'" class="card-view">
        <el-row :gutter="20">
          <el-col :xs="24" :sm="12" :md="8" :lg="6" v-for="unit in evaluationUnits" :key="unit.id">
            <el-card class="unit-card" :class="`unit-${unit.riskLevel}`" shadow="hover">
              <div class="unit-header">
                <div class="unit-name">{{ unit.name }}</div>
                <el-tag :type="getRiskTagType(unit.riskLevel)" size="small">
                  {{ unit.riskLabel }}
                </el-tag>
              </div>
              <div class="unit-score">
                <div class="score-circle" :style="{ borderColor: getScoreColor(unit.score) }">
                  <span class="score-value">{{ unit.score }}</span>
                </div>
              </div>
              <div class="unit-dimensions">
                <div class="dimension-item" v-for="dim in unit.dimensions" :key="dim.name">
                  <div class="dim-header">
                    <span class="dim-name">{{ dim.name }}</span>
                    <span class="dim-score" :style="{ color: getScoreColor(dim.score) }">
                      {{ dim.score }}分
                    </span>
                  </div>
                  <el-progress :percentage="dim.score" :color="getScoreColor(dim.score)" :show-text="false" />
                </div>
              </div>
              <div class="unit-actions">
                <el-button type="primary" size="small" @click="viewDetail(unit)">查看详情</el-button>
                <el-button size="small" @click="compare(unit)">对比分析</el-button>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>

      <el-table v-else :data="evaluationUnits" stripe>
        <el-table-column prop="name" label="单位名称" />
        <el-table-column prop="score" label="综合评分" sortable width="120">
          <template #default="{ row }">
            <span :style="{ color: getScoreColor(row.score), fontWeight: '600' }">
              {{ row.score }}分
            </span>
          </template>
        </el-table-column>
        <el-table-column label="维度评分">
          <el-table-column prop="capitalScore" label="资本充足" width="100" sortable />
          <el-table-column prop="creditScore" label="信用风险" width="100" sortable />
          <el-table-column prop="operatingScore" label="经营状况" width="100" sortable />
          <el-table-column prop="complianceScore" label="合规管理" width="100" sortable />
        </el-table-column>
        <el-table-column prop="riskLevel" label="风险等级" width="100">
          <template #default="{ row }">
            <el-tag :type="getRiskTagType(row.riskLevel)">{{ row.riskLabel }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="trend" label="趋势" width="80">
          <template #default="{ row }">
            <el-icon :style="{ color: row.trend === 'up' ? '#67c23a' : '#f56c6c' }">
              <component :is="row.trend === 'up' ? 'ArrowUp' : 'ArrowDown'" />
            </el-icon>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="viewDetail(row)">查看详情</el-button>
            <el-button link size="small" @click="compare(row)">对比分析</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-card class="trend-card">
      <template #header><span>历史趋势对比</span></template>
      <div ref="trendChartRef" class="chart-container"></div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { Download, Refresh, ArrowUp, ArrowDown } from '@element-plus/icons-vue'

const filterForm = reactive({
  period: new Date(),
  unitType: '',
  riskLevel: ''
})

const viewMode = ref('card')
const trendChartRef = ref()
let trendChart = null

const stats = ref([
  { id: 1, label: '成员单位总数', value: '28' },
  { id: 2, label: '低风险单位', value: '18' },
  { id: 3, label: '中风险单位', value: '8' },
  { id: 4, label: '高风险单位', value: '2' }
])

const evaluationUnits = ref([
  {
    id: 1,
    name: 'A子公司',
    score: 88,
    capitalScore: 90,
    creditScore: 85,
    operatingScore: 88,
    complianceScore: 87,
    riskLevel: 'low',
    riskLabel: '低风险',
    trend: 'up',
    dimensions: [
      { name: '资本充足', score: 90 },
      { name: '信用风险', score: 85 },
      { name: '经营状况', score: 88 },
      { name: '合规管理', score: 87 }
    ]
  },
  {
    id: 2,
    name: 'B子公司',
    score: 72,
    capitalScore: 75,
    creditScore: 70,
    operatingScore: 72,
    complianceScore: 70,
    riskLevel: 'medium',
    riskLabel: '中风险',
    trend: 'down',
    dimensions: [
      { name: '资本充足', score: 75 },
      { name: '信用风险', score: 70 },
      { name: '经营状况', score: 72 },
      { name: '合规管理', score: 70 }
    ]
  },
  {
    id: 3,
    name: 'C分公司',
    score: 65,
    capitalScore: 68,
    creditScore: 62,
    operatingScore: 65,
    complianceScore: 65,
    riskLevel: 'medium',
    riskLabel: '中风险',
    trend: 'down',
    dimensions: [
      { name: '资本充足', score: 68 },
      { name: '信用风险', score: 62 },
      { name: '经营状况', score: 65 },
      { name: '合规管理', score: 65 }
    ]
  },
  {
    id: 4,
    name: 'D子公司',
    score: 92,
    capitalScore: 95,
    creditScore: 90,
    operatingScore: 92,
    complianceScore: 90,
    riskLevel: 'low',
    riskLabel: '低风险',
    trend: 'up',
    dimensions: [
      { name: '资本充足', score: 95 },
      { name: '信用风险', score: 90 },
      { name: '经营状况', score: 92 },
      { name: '合规管理', score: 90 }
    ]
  }
])

const getRiskTagType = (level) => {
  const map = { low: 'success', medium: 'warning', high: 'danger' }
  return map[level] || 'info'
}

const getScoreColor = (score) => {
  if (score >= 80) return '#67c23a'
  if (score >= 60) return '#e6a23c'
  return '#f56c6c'
}

const initTrendChart = () => {
  trendChart = echarts.init(trendChartRef.value)
  trendChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { top: 'top' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月', '6月'] },
    yAxis: { type: 'value', name: '平均分' },
    series: [
      {
        name: 'A子公司',
        type: 'line',
        smooth: true,
        data: [85, 86, 87, 86, 87, 88]
      },
      {
        name: 'B子公司',
        type: 'line',
        smooth: true,
        data: [75, 74, 73, 72, 73, 72]
      },
      {
        name: '集团平均',
        type: 'line',
        smooth: true,
        data: [80, 81, 80, 79, 80, 79],
        lineStyle: { type: 'dashed' }
      }
    ]
  })
}

const refreshData = () => {
  ElMessage.success('数据刷新成功')
}

const exportReport = () => {
  ElMessage.success('报告导出成功')
}

const viewDetail = (unit) => {
  ElMessage.info(`查看${unit.name}的详情`)
}

const compare = (unit) => {
  ElMessage.info(`对比分析${unit.name}`)
}

const handleResize = () => {
  trendChart?.resize()
}

onMounted(() => {
  nextTick(() => {
    initTrendChart()
  })
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  trendChart?.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped lang="scss">
.member-evaluation {
  .header-card {
    margin-bottom: 20px;
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      .title-section h2 { margin: 0 0 8px 0; font-size: 20px; font-weight: 600; color: #333; }
      .subtitle { margin: 0; font-size: 13px; color: #999; }
      .action-section { display: flex; gap: 12px; }
    }
  }

  .filter-card { margin-bottom: 20px; }

  .stats-row { margin-bottom: 20px; }
  .stat-card {
    margin-bottom: 20px;
    text-align: center;
    .stat-value { font-size: 28px; font-weight: 600; color: #409eff; margin-bottom: 8px; }
    .stat-label { font-size: 14px; color: #666; }
  }

  .evaluation-list-card { margin-bottom: 20px; }
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .card-view {
    .unit-card {
      margin-bottom: 20px;
      transition: all 0.3s;
      &:hover { transform: translateY(-5px); }
      &.unit-high { border-left: 4px solid #f56c6c; }
      &.unit-medium { border-left: 4px solid #e6a23c; }
      &.unit-low { border-left: 4px solid #67c23a; }

      .unit-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 16px;
        .unit-name { font-size: 16px; font-weight: 600; color: #333; }
      }

      .unit-score {
        text-align: center;
        margin-bottom: 16px;
        .score-circle {
          width: 80px;
          height: 80px;
          border-radius: 50%;
          border: 4px solid #67c23a;
          display: flex;
          align-items: center;
          justify-content: center;
          margin: 0 auto;
          .score-value { font-size: 28px; font-weight: 600; color: #333; }
        }
      }

      .unit-dimensions { margin-bottom: 16px; }
      .dimension-item { margin-bottom: 12px; }
      .dim-header {
        display: flex;
        justify-content: space-between;
        margin-bottom: 4px;
        .dim-name { font-size: 13px; color: #666; }
        .dim-score { font-size: 13px; font-weight: 600; }
      }

      .unit-actions { display: flex; gap: 8px; }
    }
  }

  .trend-card { margin-bottom: 20px; }
  .chart-container { width: 100%; height: 400px; }
}

@media (max-width: 768px) {
  .member-evaluation .chart-container { height: 250px; }
}
</style>
