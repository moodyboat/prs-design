<template>
  <div class="regulatory-overview">
    <el-row :gutter="20">
      <el-col :span="24">
        <el-card shadow="hover">
          <template #header>
            <span>监管总览</span>
          </template>
          <el-row :gutter="20">
            <el-col :span="6" v-for="stat in stats" :key="stat.title">
              <div class="overview-stat">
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
            </el-col>
          </el-row>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="mt-20">
      <el-col :span="16">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>风险热力图</span>
              <el-radio-group v-model="heatmapType" size="small">
                <el-radio-button label="financial">财务风险</el-radio-button>
                <el-radio-button label="operating">经营风险</el-radio-button>
                <el-radio-button label="compliance">合规风险</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="heatmapRef" style="height: 400px"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header>
            <span>风险等级分布</span>
          </template>
          <div ref="riskLevelRef" style="height: 400px"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="mt-20">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <span>重点监管企业</span>
          </template>
          <el-table :data="keyEnterprises" stripe size="small">
            <el-table-column prop="name" label="企业名称" width="180" />
            <el-table-column prop="riskLevel" label="风险等级" width="100">
              <template #default="{ row }">
                <el-tag :type="getRiskType(row.riskLevel)">{{ row.riskLevel }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="score" label="风险评分" width="100" />
            <el-table-column label="操作">
              <template #default="{ row }">
                <el-button link type="primary" size="small" @click="handleView(row)">
                  查看详情
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <span>监管动态</span>
          </template>
          <el-timeline>
            <el-timeline-item
              v-for="item in activities"
              :key="item.id"
              :timestamp="item.time"
              placement="top"
            >
              <el-card>
                <p>{{ item.content }}</p>
                <el-tag size="small" :type="getActivityType(item.type)">{{ item.type }}</el-tag>
              </el-card>
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="hover" class="mt-20">
      <template #header>
        <span>专题分析</span>
      </template>
      <el-row :gutter="20">
        <el-col :span="6" v-for="topic in topics" :key="topic.id">
          <div class="topic-card" @click="handleTopicClick(topic)">
            <div class="topic-icon" :style="{ background: topic.color }">
              <el-icon :size="32" color="#fff">
                <component :is="topic.icon" />
              </el-icon>
            </div>
            <div class="topic-info">
              <h4>{{ topic.title }}</h4>
              <p>{{ topic.description }}</p>
              <div class="topic-stats">
                <span>{{ topic.alerts }} 条预警</span>
                <span>{{ topic.enterprises }} 家企业</span>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { useRouter } from 'vue-router'

const router = useRouter()
const heatmapType = ref('financial')
const heatmapRef = ref()
const riskLevelRef = ref()

let heatmapChart = null
let riskLevelChart = null

const stats = [
  { title: '监管企业', value: '234', icon: 'OfficeBuilding', color: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' },
  { title: '高风险企业', value: '12', icon: 'Warning', color: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)' },
  { title: '预警信号', value: '1,081', icon: 'Bell', color: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)' },
  { title: '已处置', value: '856', icon: 'CircleCheck', color: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)' }
]

const keyEnterprises = [
  { name: '某集团A子公司', riskLevel: '高风险', score: 85 },
  { name: '某集团B分公司', riskLevel: '中风险', score: 72 },
  { name: '某集团C子公司', riskLevel: '高风险', score: 88 },
  { name: '某集团D部门', riskLevel: '低风险', score: 35 },
  { name: '某集团E公司', riskLevel: '中风险', score: 65 }
]

const activities = [
  { id: 1, content: '完成A子公司财务风险排查', time: '2024-01-15 10:30', type: '检查' },
  { id: 2, content: '发现B公司关联交易异常', time: '2024-01-15 09:15', type: '预警' },
  { id: 3, content: '发布月度监管报告', time: '2024-01-14 16:00', type: '报告' },
  { id: 4, content: '更新风险评级规则', time: '2024-01-14 14:20', type: '配置' }
]

const topics = [
  {
    id: 1,
    title: '财务风险分析',
    description: '全面分析企业财务状况和风险指标',
    icon: 'TrendCharts',
    color: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
    alerts: 312,
    enterprises: 45,
    route: '/regulatory/financial'
  },
  {
    id: 2,
    title: '关联交易分析',
    description: '监控关联方交易和资金往来',
    icon: 'Connection',
    color: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)',
    alerts: 234,
    enterprises: 38,
    route: '/regulatory/related'
  },
  {
    id: 3,
    title: '资金流向分析',
    description: '追踪资金流向和异常支付',
    icon: 'Money',
    color: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)',
    alerts: 456,
    enterprises: 52,
    route: '/regulatory/fund'
  },
  {
    id: 4,
    title: '智能报告',
    description: '自动生成监管分析报告',
    icon: 'Document',
    color: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)',
    alerts: 0,
    enterprises: 0,
    route: '/regulatory/report'
  }
]

const getRiskType = (level) => {
  const map = { 高风险: 'danger', 中风险: 'warning', 低风险: 'success' }
  return map[level] || 'info'
}

const getActivityType = (type) => {
  const map = { 检查: 'primary', 预警: 'danger', 报告: 'success', 配置: 'info' }
  return map[type] || 'info'
}

const handleView = (row) => {
  ElMessage.info(`查看${row.name}详情`)
}

const handleTopicClick = (topic) => {
  router.push(topic.route)
}

const initHeatmapChart = () => {
  heatmapChart = echarts.init(heatmapRef.value)
  const data = []
  for (let i = 0; i < 10; i++) {
    for (let j = 0; j < 8; j++) {
      data.push([i, j, Math.floor(Math.random() * 100)])
    }
  }
  const option = {
    tooltip: { position: 'top' },
    grid: { height: '70%', top: '10%' },
    xAxis: { type: 'category', data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'] },
    yAxis: { type: 'category', data: ['0-2时', '2-4时', '4-6时', '6-8时', '8-10时', '10-12时'] },
    visualMap: {
      min: 0,
      max: 100,
      calculable: true,
      orient: 'horizontal',
      left: 'center',
      bottom: '5%',
      inRange: { color: ['#d4f4dd', '#67c23a', '#e6a23c', '#f56c6c'] }
    },
    series: [
      {
        name: '风险强度',
        type: 'heatmap',
        data: data,
        label: { show: false },
        emphasis: { itemStyle: { shadowBlur: 10, shadowColor: 'rgba(0, 0, 0, 0.5)' } }
      }
    ]
  }
  heatmapChart.setOption(option)
}

const initRiskLevelChart = () => {
  riskLevelChart = echarts.init(riskLevelRef.value)
  const option = {
    tooltip: { trigger: 'item' },
    series: [
      {
        name: '风险等级',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
        label: { show: true, formatter: '{b}: {c} ({d}%)' },
        data: [
          { value: 12, name: '高风险', itemStyle: { color: '#f56c6c' } },
          { value: 45, name: '中风险', itemStyle: { color: '#e6a23c' } },
          { value: 177, name: '低风险', itemStyle: { color: '#67c23a' } }
        ]
      }
    ]
  }
  riskLevelChart.setOption(option)
}

const handleResize = () => {
  heatmapChart?.resize()
  riskLevelChart?.resize()
}

onMounted(() => {
  setTimeout(() => {
    initHeatmapChart()
    initRiskLevelChart()
  }, 100)
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  heatmapChart?.dispose()
  riskLevelChart?.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped lang="scss">
.regulatory-overview {
  .overview-stat {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 16px;
    background: #f5f7fa;
    border-radius: 8px;

    .stat-icon {
      width: 50px;
      height: 50px;
      border-radius: 10px;
      display: flex;
      align-items: center;
      justify-content: center;
    }

    .stat-info {
      .stat-value {
        font-size: 24px;
        font-weight: 600;
        color: #333;
      }

      .stat-title {
        font-size: 13px;
        color: #999;
      }
    }
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .topic-card {
    background: #f5f7fa;
    border-radius: 12px;
    padding: 20px;
    cursor: pointer;
    transition: all 0.3s;

    &:hover {
      transform: translateY(-5px);
      box-shadow: 0 5px 20px rgba(0, 0, 0, 0.1);
    }

    .topic-icon {
      width: 60px;
      height: 60px;
      border-radius: 12px;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-bottom: 12px;
    }

    .topic-info {
      h4 {
        font-size: 16px;
        font-weight: 600;
        margin: 0 0 8px;
        color: #333;
      }

      p {
        font-size: 13px;
        color: #666;
        margin: 0 0 12px;
        line-height: 1.5;
      }

      .topic-stats {
        display: flex;
        gap: 12px;
        font-size: 12px;
        color: #999;
      }
    }
  }
}
</style>
