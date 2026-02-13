<template>
  <div class="page-container">
    <div class="dashboard">
      <!-- 统计概览卡片 -->
      <el-row :gutter="20">
        <el-col :xs="24" :sm="12" :md="6" v-for="stat in statistics" :key="stat.title">
          <el-card class="stat-card" shadow="hover">
            <div class="stat-content">
              <div class="stat-icon" :style="{ background: stat.color }">
                <el-icon :size="24" color="#fff">
                  <component :is="stat.icon" />
                </el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ stat.value }}</div>
                <div class="stat-title">{{ stat.title }}</div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="20" class="mt-20">
        <el-col :xs="24" :sm="24" :md="16">
          <el-card title="趋势分析" shadow="hover">
            <template #header>
              <div class="card-header">
                <span>趋势分析</span>
                <el-radio-group v-model="trendPeriod" size="small">
                  <el-radio-button label="week">周</el-radio-button>
                  <el-radio-button label="month">月</el-radio-button>
                  <el-radio-button label="year">年</el-radio-button>
                </el-radio-group>
              </div>
            </template>
            <div ref="trendChartRef" class="chart-container"></div>
          </el-card>
        </el-col>
        <el-col :xs="24" :sm="24" :md="8">
          <el-card title="预警分布" shadow="hover">
            <template #header>
              <span>预警分布</span>
            </template>
            <div ref="alertChartRef" class="chart-container"></div>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="20" class="mt-20">
        <el-col :xs="24" :sm="24" :md="12">
          <el-card title="最新预警" shadow="hover">
            <template #header>
              <div class="card-header">
                <span>最新预警</span>
                <el-button link type="primary" @click="$router.push('/alerts/management')">
                  查看全部
                </el-button>
              </div>
            </template>
            <div class="table-container">
              <el-table :data="recentAlerts" size="small">
                <el-table-column prop="title" label="预警内容" show-overflow-tooltip />
                <el-table-column prop="level" label="级别" width="80">
                  <template #default="{ row }">
                    <el-tag :type="getLevelType(row.level)" size="small">{{ row.level }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="time" label="时间" width="160" />
              </el-table>
            </div>
          </el-card>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12">
          <el-card title="待办事项" shadow="hover">
            <template #header>
              <div class="card-header">
                <span>待办事项</span>
                <el-button link type="primary" @click="$router.push('/messages/tasks')">
                  查看全部
                </el-button>
              </div>
            </template>
            <div class="table-container">
              <el-table :data="recentTasks" size="small">
                <el-table-column prop="title" label="任务" show-overflow-tooltip />
                <el-table-column prop="priority" label="优先级" width="80">
                  <template #default="{ row }">
                    <el-tag :type="getPriorityType(row.priority)" size="small">{{
                      row.priority
                    }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="deadline" label="截止时间" width="100" />
              </el-table>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="20" class="mt-20">
        <el-col :xs="24">
          <el-card title="组织结构概览" shadow="hover">
            <div ref="orgChartRef" class="chart-container"></div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import { mockAlerts, mockTasks } from '@/utils/mockData'

const trendChartRef = ref()
const alertChartRef = ref()
const orgChartRef = ref()
const trendPeriod = ref('month')

let trendChart = null
let alertChart = null
let orgChart = null

const statistics = [
  { title: '数据源', value: '12', icon: 'Database', color: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' },
  { title: '指标数', value: '256', icon: 'DataAnalysis', color: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)' },
  { title: '规则数', value: '48', icon: 'Memo', color: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)' },
  { title: '今日预警', value: '23', icon: 'Warning', color: 'linear-gradient(135deg, #fa709a 0%, #fee140 100%)' }
]

const recentAlerts = mockAlerts.slice(0, 5)
const recentTasks = mockTasks.slice(0, 5)

const getLevelType = (level) => {
  const map = { 严重: 'danger', 警告: 'warning', 提示: 'info' }
  return map[level] || 'info'
}

const getPriorityType = (priority) => {
  const map = { 高: 'danger', 中: 'warning', 低: 'info' }
  return map[priority] || 'info'
}

const initTrendChart = () => {
  trendChart = echarts.init(trendChartRef.value)
  const option = {
    tooltip: { trigger: 'axis' },
    legend: { data: ['营业收入', '净利润', '资产负债率'] },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: ['1月', '2月', '3月', '4月', '5月', '6月', '7月']
    },
    yAxis: { type: 'value' },
    series: [
      {
        name: '营业收入',
        type: 'line',
        smooth: true,
        data: [1200, 1320, 1010, 1340, 900, 2300, 2100]
      },
      {
        name: '净利润',
        type: 'line',
        smooth: true,
        data: [220, 182, 191, 234, 290, 330, 310]
      },
      {
        name: '资产负债率',
        type: 'line',
        smooth: true,
        data: [150, 232, 201, 154, 190, 330, 410]
      }
    ]
  }
  trendChart.setOption(option)
}

const initAlertChart = () => {
  alertChart = echarts.init(alertChartRef.value)
  const option = {
    tooltip: { trigger: 'item' },
    legend: { orient: 'vertical', left: 'left' },
    series: [
      {
        name: '预警级别',
        type: 'pie',
        radius: '60%',
        data: [
          { value: 312, name: '严重' },
          { value: 234, name: '警告' },
          { value: 535, name: '提示' }
        ],
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        }
      }
    ]
  }
  alertChart.setOption(option)
}

const initOrgChart = () => {
  orgChart = echarts.init(orgChartRef.value)
  const option = {
    tooltip: {},
    series: [
      {
        type: 'tree',
        data: [
          {
            name: '集团总部',
            children: [
              {
                name: 'A子公司',
                children: [
                  { name: 'A-1部门' },
                  { name: 'A-2部门' }
                ]
              },
              {
                name: 'B子公司',
                children: [
                  { name: 'B-1部门' }
                ]
              },
              { name: 'C分公司' }
            ]
          }
        ],
        top: '10%',
        left: '10%',
        bottom: '10%',
        right: '20%',
        symbolSize: 12,
        label: { position: 'left', verticalAlign: 'middle', align: 'right', fontSize: 14 },
        leaves: { label: { position: 'right', verticalAlign: 'middle', align: 'left' } },
        expandAndCollapse: true,
        animationDuration: 550,
        animationDurationUpdate: 750
      }
    ]
  }
  orgChart.setOption(option)
}

const handleResize = () => {
  trendChart?.resize()
  alertChart?.resize()
  orgChart?.resize()
}

onMounted(() => {
  setTimeout(() => {
    initTrendChart()
    initAlertChart()
    initOrgChart()
  }, 100)
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  trendChart?.dispose()
  alertChart?.dispose()
  orgChart?.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped lang="scss">
.page-container {
  width: 100%;
  max-width: 100%;
  padding: 20px;
  box-sizing: border-box;
}

.dashboard {
  .stat-card {
    .stat-content {
      display: flex;
      align-items: center;
      gap: 16px;

      .stat-icon {
        width: 60px;
        height: 60px;
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
      }

      .stat-info {
        flex: 1;

        .stat-value {
          font-size: 28px;
          font-weight: 600;
          color: #333;
          margin-bottom: 4px;
        }

        .stat-title {
          font-size: 14px;
          color: #999;
        }
      }
    }
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .chart-container {
    width: 100%;
    height: 350px;
  }

  .table-container {
    width: 100%;
    overflow-x: auto;

    .el-table {
      width: 100%;

      th,
      td {
        word-break: break-word;
      }
    }
  }
}

@media (max-width: 768px) {
  .dashboard {
    .chart-container {
      height: 250px;
    }
  }
}

@media (max-width: 576px) {
  .dashboard {
    .stat-card {
      .stat-content {
        .stat-icon {
          width: 50px;
          height: 50px;
        }
      }

      .stat-info {
        .stat-value {
          font-size: 24px;
        }
      }
    }
  }
}
</style>
