<template>
  <div class="page-container">
    <div class="data-quality">
      <el-row :gutter="20">
        <el-col :xs="24" :sm="12" :md="6" v-for="(stat, index) in statistics" :key="index">
          <el-card shadow="hover">
            <el-statistic :title="stat.title" :value="stat.value" :suffix="stat.suffix">
              <template #prefix>
                <el-icon :color="stat.color">
                  <component :is="stat.icon" />
                </el-icon>
              </template>
            </el-statistic>
          </el-card>
        </el-col>
      </el-row>

      <el-card shadow="hover" class="mt-20">
        <template #header>
          <div class="card-header">
            <span>数据质量检查结果</span>
            <el-button type="primary" @click="handleCheck">
              <el-icon><Refresh /></el-icon>
              执行检查
            </el-button>
          </div>
        </template>

        <div class="table-container">
          <el-table :data="qualityResults" stripe>
            <el-table-column prop="table" label="数据表" width="200" />
            <el-table-column prop="issue" label="问题描述" />
            <el-table-column prop="level" label="级别" width="100">
              <template #default="{ row }">
                <el-tag :type="getQualityLevelType(row.level)">{{ row.level }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="records" label="影响记录数" width="120" />
            <el-table-column prop="time" label="检查时间" width="180" />
            <el-table-column label="操作" fixed="right" width="150">
              <template #default="{ row }">
                <el-button link type="primary" size="small" @click="handleFix(row)">修复</el-button>
                <el-button link type="primary" size="small" @click="handleIgnore(row)">忽略</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-card>

      <el-row :gutter="20" class="mt-20">
        <el-col :xs="24" :sm="24" :md="12">
          <el-card shadow="hover">
            <template #header>质量趋势</template>
            <div ref="qualityTrendRef" class="chart-container"></div>
          </el-card>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12">
          <el-card shadow="hover">
            <template #header>问题分布</template>
            <div ref="issueDistRef" class="chart-container"></div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { CircleCheck, SuccessFilled, Warning, Clock } from '@element-plus/icons-vue'

const qualityTrendRef = ref()
const issueDistRef = ref()
let qualityTrendChart = null
let issueDistChart = null

const statistics = [
  { title: '数据完整率', value: 98.5, suffix: '%', color: '#67C23A', icon: 'CircleCheck' },
  { title: '数据准确率', value: 96.8, suffix: '%', color: '#409EFF', icon: 'SuccessFilled' },
  { title: '数据一致性', value: 94.2, suffix: '%', color: '#E6A23C', icon: 'Warning' },
  { title: '及时性', value: 99.1, suffix: '%', color: '#F56C6C', icon: 'Clock' }
]

const qualityResults = ref([
  { id: 1, table: '财务表', issue: '部分记录缺失', level: '高', records: 23, time: '2024-01-15 10:23:45' },
  { id: 2, table: '客户表', issue: '电话号码格式不正确', level: '中', records: 156, time: '2024-01-15 09:12:33' },
  { id: 3, table: '订单表', issue: '金额字段存在负值', level: '高', records: 5, time: '2024-01-15 08:45:21' },
  { id: 4, table: '员工表', issue: '身份证号重复', level: '中', records: 12, time: '2024-01-14 16:30:15' },
  { id: 5, table: '产品表', issue: '分类编码不一致', level: '低', records: 89, time: '2024-01-14 14:20:10' }
])

const getQualityLevelType = (level) => {
  const map = { 高: 'danger', 中: 'warning', 低: 'info' }
  return map[level] || 'info'
}

const handleCheck = () => {
  ElMessage.success('数据质量检查已启动')
}

const handleFix = (row) => {
  ElMessage.success(`正在修复问题: ${row.issue}`)
}

const handleIgnore = (row) => {
  ElMessage.info(`已忽略问题: ${row.issue}`)
}

const initQualityTrendChart = () => {
  qualityTrendChart = echarts.init(qualityTrendRef.value)
  const option = {
    tooltip: { trigger: 'axis' },
    legend: { data: ['完整率', '准确率', '一致性'] },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: ['1月', '2月', '3月', '4月', '5月', '6月']
    },
    yAxis: { type: 'value', max: 100, axisLabel: { formatter: '{value}%' } },
    series: [
      { name: '完整率', type: 'line', smooth: true, data: [95, 96, 97, 97.5, 98, 98.5] },
      { name: '准确率', type: 'line', smooth: true, data: [92, 93, 94, 95, 96, 96.8] },
      { name: '一致性', type: 'line', smooth: true, data: [88, 90, 91, 92, 93, 94.2] }
    ]
  }
  qualityTrendChart.setOption(option)
}

const initIssueDistChart = () => {
  issueDistChart = echarts.init(issueDistRef.value)
  const option = {
    tooltip: { trigger: 'item' },
    series: [
      {
        name: '问题级别',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: { show: true, formatter: '{b}: {c} ({d}%)' },
        data: [
          { value: 28, name: '高级问题' },
          { value: 168, name: '中级问题' },
          { value: 89, name: '低级问题' }
        ]
      }
    ]
  }
  issueDistChart.setOption(option)
}

const handleResize = () => {
  qualityTrendChart?.resize()
  issueDistChart?.resize()
}

onMounted(() => {
  setTimeout(() => {
    initQualityTrendChart()
    initIssueDistChart()
  }, 100)
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  qualityTrendChart?.dispose()
  issueDistChart?.dispose()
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

.data-quality {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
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

  .chart-container {
    width: 100%;
    height: 300px;
  }
}

@media (max-width: 768px) {
  .data-quality {
    .chart-container {
      height: 250px;
    }
  }
}
</style>
