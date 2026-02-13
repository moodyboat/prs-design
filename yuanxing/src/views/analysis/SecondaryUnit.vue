<template>
  <div class="secondary-unit">
    <el-row :gutter="20">
      <el-col :xs="24" :sm="12" :md="6" v-for="stat in statistics" :key="stat.label">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" :style="{ background: stat.color }">
              <el-icon :size="30" color="#fff">
                <component :is="stat.icon" />
              </el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stat.value }}</div>
              <div class="stat-label">{{ stat.label }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="hover" style="margin-top: 20px">
      <template #header>
        <div class="card-header">
          <span>二级单位列表</span>
          <el-select
            v-model="selectedUnit"
            placeholder="请选择二级单位"
            style="width: 250px"
            @change="handleUnitChange"
          >
            <el-option
              v-for="unit in units"
              :key="unit.id"
              :label="unit.name"
              :value="unit.id"
            />
          </el-select>
        </div>
      </template>

      <el-table :data="currentUnitData" stripe>
        <el-table-column prop="indicator" label="指标名称" width="200" />
        <el-table-column prop="value" label="数值" width="150">
          <template #default="{ row }">
            <span :style="{ color: row.trend === 'up' ? '#67c23a' : '#f56c6c', fontWeight: 'bold' }">
              {{ row.value }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="trend" label="趋势" width="100">
          <template #default="{ row }">
            <el-tag :type="row.trend === 'up' ? 'success' : 'danger'">
              {{ row.trend === 'up' ? '上升' : '下降' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="yoy" label="同比" width="120">
          <template #default="{ row }">
            <span :style="{ color: row.yoy >= 0 ? '#67c23a' : '#f56c6c' }">
              {{ row.yoy >= 0 ? '+' : '' }}{{ row.yoy }}%
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="qoq" label="环比" width="120">
          <template #default="{ row }">
            <span :style="{ color: row.qoq >= 0 ? '#67c23a' : '#f56c6c' }">
              {{ row.qoq >= 0 ? '+' : '' }}{{ row.qoq }}%
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="ranking" label="排名" width="100" />
        <el-table-column label="操作" fixed="right" width="150">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleViewDetail(row)">
              详情
            </el-button>
            <el-button link type="primary" size="small" @click="handleCompare(row)">
              对比
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :xs="24" :lg="12">
        <el-card shadow="hover">
          <template #header>
            <span>二级单位对比分析</span>
          </template>
          <div ref="compareChartRef" style="height: 300px"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="12">
        <el-card shadow="hover">
          <template #header>
            <span>指标趋势</span>
          </template>
          <div ref="trendChartRef" style="height: 300px"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { TrendCharts, DataAnalysis, Money, Document } from '@element-plus/icons-vue'

const selectedUnit = ref(1)

const statistics = ref([
  { label: '二级单位数', value: '8家', icon: 'Document', color: '#409eff' },
  { label: '总收入', value: '156.8亿', icon: 'Money', color: '#67c23a' },
  { label: '平均利润率', value: '12.5%', icon: 'TrendCharts', color: '#e6a23c' },
  { label: '风险预警', value: '3条', icon: 'DataAnalysis', color: '#f56c6c' }
])

const units = ref([
  { id: 1, name: '华东区域公司' },
  { id: 2, name: '华南区域公司' },
  { id: 3, name: '华北区域公司' },
  { id: 4, name: '西南区域公司' }
])

const currentUnitData = ref([
  { indicator: '营业收入', value: '25.6亿', trend: 'up', yoy: 12.5, qoq: 3.2, ranking: 1 },
  { indicator: '净利润', value: '3.2亿', trend: 'up', yoy: 8.7, qoq: 2.1, ranking: 2 },
  { indicator: '资产负债率', value: '65.8%', trend: 'down', yoy: -2.3, qoq: -0.5, ranking: 3 },
  { indicator: '净资产收益率', value: '15.2%', trend: 'up', yoy: 1.8, qoq: 0.3, ranking: 1 },
  { indicator: '现金流', value: '2.8亿', trend: 'up', yoy: 15.6, qoq: 4.5, ranking: 2 }
])

const compareChartRef = ref(null)
const trendChartRef = ref(null)

const handleUnitChange = () => {
  ElMessage.success('已切换单位数据')
}

const handleViewDetail = (row) => {
  ElMessage.info(`查看指标详情: ${row.indicator}`)
}

const handleCompare = (row) => {
  ElMessage.info(`对比分析: ${row.indicator}`)
}

const initCompareChart = () => {
  if (!compareChartRef.value) return

  const chart = echarts.init(compareChartRef.value)
  const option = {
    title: {
      text: '二级单位营业收入对比'
    },
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['营业收入']
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: ['华东', '华南', '华北', '西南']
    },
    yAxis: {
      type: 'value',
      name: '金额(亿元)'
    },
    series: [
      {
        name: '营业收入',
        type: 'bar',
        data: [25.6, 22.3, 18.9, 15.6],
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#83bff6' },
            { offset: 0.5, color: '#188df0' },
            { offset: 1, color: '#188df0' }
          ])
        }
      }
    ]
  }
  chart.setOption(option)

  window.addEventListener('resize', () => {
    chart.resize()
  })
}

const initTrendChart = () => {
  if (!trendChartRef.value) return

  const chart = echarts.init(trendChartRef.value)
  const option = {
    title: {
      text: '近6个月收入趋势'
    },
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['华东区域', '华南区域']
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: ['8月', '9月', '10月', '11月', '12月', '1月']
    },
    yAxis: {
      type: 'value',
      name: '金额(亿元)'
    },
    series: [
      {
        name: '华东区域',
        type: 'line',
        data: [20.5, 21.8, 23.2, 24.5, 25.1, 25.6],
        smooth: true
      },
      {
        name: '华南区域',
        type: 'line',
        data: [18.9, 19.5, 20.8, 21.2, 21.8, 22.3],
        smooth: true
      }
    ]
  }
  chart.setOption(option)

  window.addEventListener('resize', () => {
    chart.resize()
  })
}

onMounted(() => {
  initCompareChart()
  initTrendChart()
})
</script>

<style scoped lang="scss">
.secondary-unit {
  .stat-card {
    margin-bottom: 20px;

    .stat-content {
      display: flex;
      align-items: center;

      .stat-icon {
        width: 60px;
        height: 60px;
        border-radius: 8px;
        display: flex;
        align-items: center;
        justify-content: center;
        margin-right: 16px;
      }

      .stat-info {
        flex: 1;

        .stat-value {
          font-size: 24px;
          font-weight: bold;
          color: #333;
          margin-bottom: 4px;
        }

        .stat-label {
          font-size: 14px;
          color: #909399;
        }
      }
    }
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
