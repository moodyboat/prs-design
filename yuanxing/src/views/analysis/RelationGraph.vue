<template>
  <div class="relation-graph">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>关系图谱</span>
          <el-space>
            <el-select v-model="graphType" placeholder="图谱类型" style="width: 150px">
              <el-option label="股权关系" value="equity" />
              <el-option label="关联交易" value="transaction" />
              <el-option label="资金往来" value="fund" />
              <el-option label="人员关系" value="person" />
            </el-select>
            <el-select v-model="selectedCompany" placeholder="选择中心企业" style="width: 200px">
              <el-option label="集团总部" value="1" />
              <el-option label="A子公司" value="2" />
              <el-option label="B子公司" value="3" />
            </el-select>
            <el-button type="primary" @click="handleAnalyze">分析</el-button>
          </el-space>
        </div>
      </template>

      <div class="graph-container">
        <div ref="graphRef" class="graph-content"></div>
      </div>
    </el-card>

    <el-row :gutter="20" class="mt-20">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <span>关系统计</span>
          </template>
          <el-row :gutter="12">
            <el-col :span="8" v-for="stat in relationStats" :key="stat.label">
              <div class="stat-item">
                <div class="stat-value">{{ stat.value }}</div>
                <div class="stat-label">{{ stat.label }}</div>
              </div>
            </el-col>
          </el-row>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <span>关键路径</span>
          </template>
          <el-timeline>
            <el-timeline-item
              v-for="path in keyPaths"
              :key="path.id"
              :timestamp="path.distance"
              placement="top"
            >
              <el-card>
                <p>{{ path.description }}</p>
                <el-tag size="small" :type="path.type === '直接' ? 'success' : 'warning'">
                  {{ path.type }}
                </el-tag>
              </el-card>
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="hover" class="mt-20">
      <template #header>
        <span>关系详情</span>
      </template>
      <el-table :data="relations" stripe>
        <el-table-column prop="source" label="起始方" width="180" />
        <el-table-column prop="target" label="目标方" width="180" />
        <el-table-column prop="relation" label="关系类型" width="120">
          <template #default="{ row }">
            <el-tag>{{ row.relation }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="weight" label="关联强度" width="120">
          <template #default="{ row }">
            <el-progress :percentage="row.weight" :color="getProgressColor(row.weight)" />
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'

const graphType = ref('equity')
const selectedCompany = ref('1')
const graphRef = ref()
let graphChart = null

const relationStats = [
  { label: '节点数量', value: '12' },
  { label: '关系数量', value: '23' },
  { label: '平均距离', value: '2.3' }
]

const keyPaths = [
  { id: 1, distance: '直接关系', description: '集团总部 -> A子公司', type: '直接' },
  { id: 2, distance: '2层关系', description: '集团总部 -> B子公司 -> B-1部门', type: '间接' },
  { id: 3, distance: '2层关系', description: '集团总部 -> A子公司 -> A-1部门', type: '间接' }
]

const relations = [
  { source: '集团总部', target: 'A子公司', relation: '控股', weight: 100, description: '100%持股' },
  { source: '集团总部', target: 'B子公司', relation: '控股', weight: 100, description: '100%持股' },
  { source: '集团总部', target: 'C分公司', relation: '直属', weight: 100, description: '直属分公司' },
  { source: 'A子公司', target: 'A-1部门', relation: '下属', weight: 90, description: '一级部门' },
  { source: 'A子公司', target: 'A-2部门', relation: '下属', weight: 90, description: '一级部门' },
  { source: 'B子公司', target: 'B-1部门', relation: '下属', weight: 90, description: '一级部门' },
  { source: 'A子公司', target: 'B子公司', relation: '关联交易', weight: 60, description: '业务往来' }
]

const getProgressColor = (weight) => {
  if (weight >= 80) return '#67c23a'
  if (weight >= 60) return '#e6a23c'
  return '#f56c6c'
}

const handleAnalyze = () => {
  ElMessage.success('正在分析关系网络')
  initGraph()
}

const initGraph = () => {
  if (!graphRef.value) return

  if (graphChart) {
    graphChart.dispose()
  }

  graphChart = echarts.init(graphRef.value)

  const nodes = [
    { name: '集团总部', symbolSize: 80, itemStyle: { color: '#409EFF' } },
    { name: 'A子公司', symbolSize: 60, itemStyle: { color: '#67C23A' } },
    { name: 'B子公司', symbolSize: 60, itemStyle: { color: '#67C23A' } },
    { name: 'C分公司', symbolSize: 60, itemStyle: { color: '#E6A23C' } },
    { name: 'A-1部门', symbolSize: 40, itemStyle: { color: '#909399' } },
    { name: 'A-2部门', symbolSize: 40, itemStyle: { color: '#909399' } },
    { name: 'B-1部门', symbolSize: 40, itemStyle: { color: '#909399' } }
  ]

  const links = [
    { source: '集团总部', target: 'A子公司', value: 10 },
    { source: '集团总部', target: 'B子公司', value: 10 },
    { source: '集团总部', target: 'C分公司', value: 10 },
    { source: 'A子公司', target: 'A-1部门', value: 5 },
    { source: 'A子公司', target: 'A-2部门', value: 5 },
    { source: 'B子公司', target: 'B-1部门', value: 5 },
    { source: 'A子公司', target: 'B子公司', value: 3 }
  ]

  const option = {
    tooltip: {},
    legend: { data: ['关系类型'], top: 10 },
    series: [
      {
        type: 'graph',
        layout: 'force',
        symbolSize: 50,
        roam: true,
        label: { show: true, fontSize: 12 },
        edgeSymbol: ['circle', 'arrow'],
        edgeSymbolSize: [4, 10],
        edgeLabel: { fontSize: 12 },
        data: nodes,
        links: links,
        force: {
          repulsion: 500,
          edgeLength: [100, 200],
          gravity: 0.1
        },
        lineStyle: {
          color: 'source',
          curveness: 0.3,
          width: 2
        }
      }
    ]
  }

  graphChart.setOption(option)
}

const handleResize = () => {
  graphChart?.resize()
}

onMounted(() => {
  setTimeout(() => {
    initGraph()
  }, 100)
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  graphChart?.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped lang="scss">
.relation-graph {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .graph-container {
    background: #fafafa;
    border-radius: 4px;
    padding: 16px;

    .graph-content {
      height: 500px;
    }
  }

  .stat-item {
    text-align: center;
    padding: 16px;
    background: #f5f7fa;
    border-radius: 8px;

    .stat-value {
      font-size: 24px;
      font-weight: 600;
      color: #409EFF;
      margin-bottom: 8px;
    }

    .stat-label {
      font-size: 13px;
      color: #666;
    }
  }
}
</style>
