<template>
  <div class="system-monitor">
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

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :xs="24" :lg="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>CPU使用率</span>
              <el-tag type="success">{{ monitorData.cpu }}%</el-tag>
            </div>
          </template>
          <div ref="cpuChartRef" style="height: 300px"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>内存使用率</span>
              <el-tag type="warning">{{ monitorData.memory }}%</el-tag>
            </div>
          </template>
          <div ref="memoryChartRef" style="height: 300px"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :xs="24">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>服务状态</span>
              <el-button type="primary" size="small" @click="handleRefresh">
                <el-icon><Refresh /></el-icon>
                刷新
              </el-button>
            </div>
          </template>

          <el-table :data="services" stripe>
            <el-table-column prop="name" label="服务名称" width="200" />
            <el-table-column prop="instance" label="实例" width="150" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === 'running' ? 'success' : 'danger'">
                  {{ row.status === 'running' ? '运行中' : '已停止' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="uptime" label="运行时间" width="150" />
            <el-table-column prop="cpu" label="CPU使用率" width="120" />
            <el-table-column prop="memory" label="内存使用" width="120" />
            <el-table-column prop="restarts" label="重启次数" width="100" />
            <el-table-column label="操作" fixed="right" width="200">
              <template #default="{ row }">
                <el-button
                  link
                  type="primary"
                  size="small"
                  @click="handleRestart(row)"
                  :disabled="row.status !== 'running'"
                >
                  重启
                </el-button>
                <el-button link type="primary" size="small" @click="handleViewLogs(row)">
                  日志
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { Monitor, TrendCharts, Warning, Refresh } from '@element-plus/icons-vue'

const statistics = ref([
  { label: '运行时间', value: '15天', icon: 'TrendCharts', color: '#67c23a' },
  { label: 'CPU使用率', value: '45%', icon: 'Monitor', color: '#409eff' },
  { label: '内存使用率', value: '68%', icon: 'TrendCharts', color: '#e6a23c' },
  { label: '异常告警', value: '0', icon: 'Warning', color: '#f56c6c' }
])

const monitorData = ref({
  cpu: 45,
  memory: 68
})

const services = ref([
  {
    id: 1,
    name: 'API网关',
    instance: 'gateway-01',
    status: 'running',
    uptime: '15天 3小时',
    cpu: '12%',
    memory: '512MB',
    restarts: 0
  },
  {
    id: 2,
    name: '认证服务',
    instance: 'auth-01',
    status: 'running',
    uptime: '15天 3小时',
    cpu: '8%',
    memory: '256MB',
    restarts: 0
  },
  {
    id: 3,
    name: '数据分析服务',
    instance: 'analysis-01',
    status: 'running',
    uptime: '10天 5小时',
    cpu: '35%',
    memory: '2.1GB',
    restarts: 1
  },
  {
    id: 4,
    name: '预警服务',
    instance: 'alert-01',
    status: 'running',
    uptime: '15天 3小时',
    cpu: '15%',
    memory: '768MB',
    restarts: 0
  }
])

const cpuChartRef = ref(null)
const memoryChartRef = ref(null)

const handleRefresh = () => {
  ElMessage.success('刷新成功')
}

const handleRestart = (row) => {
  ElMessage.success(`正在重启服务: ${row.name}`)
}

const handleViewLogs = (row) => {
  ElMessage.info(`查看 ${row.name} 的日志`)
}

const initCpuChart = () => {
  if (!cpuChartRef.value) return

  const chart = echarts.init(cpuChartRef.value)
  const option = {
    tooltip: {
      trigger: 'axis'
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
      data: Array.from({ length: 24 }, (_, i) => `${i}:00`)
    },
    yAxis: {
      type: 'value',
      name: 'CPU(%)',
      max: 100
    },
    series: [
      {
        name: 'CPU使用率',
        type: 'line',
        smooth: true,
        data: Array.from({ length: 24 }, () => Math.floor(Math.random() * 40 + 30)),
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(64, 158, 255, 0.5)' },
            { offset: 1, color: 'rgba(64, 158, 255, 0.1)' }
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

const initMemoryChart = () => {
  if (!memoryChartRef.value) return

  const chart = echarts.init(memoryChartRef.value)
  const option = {
    tooltip: {
      trigger: 'axis'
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
      data: Array.from({ length: 24 }, (_, i) => `${i}:00`)
    },
    yAxis: {
      type: 'value',
      name: '内存(%)',
      max: 100
    },
    series: [
      {
        name: '内存使用率',
        type: 'line',
        smooth: true,
        data: Array.from({ length: 24 }, () => Math.floor(Math.random() * 30 + 50)),
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(230, 162, 60, 0.5)' },
            { offset: 1, color: 'rgba(230, 162, 60, 0.1)' }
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

onMounted(() => {
  initCpuChart()
  initMemoryChart()
})
</script>

<style scoped lang="scss">
.system-monitor {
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
