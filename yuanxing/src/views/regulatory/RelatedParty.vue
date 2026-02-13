<template>
  <div class="related-party">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>关联交易分析</span>
          <el-select v-model="selectedCompany" placeholder="选择企业" style="width: 250px">
            <el-option label="某集团A子公司" value="1" />
            <el-option label="某集团B子公司" value="2" />
          </el-select>
        </div>
      </template>

      <el-row :gutter="20">
        <el-col :span="8">
          <div class="stat-box">
            <div class="stat-value">1,234</div>
            <div class="stat-label">关联交易数量</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="stat-box">
            <div class="stat-value">5.6亿</div>
            <div class="stat-label">交易总额(元)</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="stat-box">
            <div class="stat-value" style="color: #f56c6c">23</div>
            <div class="stat-label">异常交易</div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <el-row :gutter="20" class="mt-20">
      <el-col :span="16">
        <el-card shadow="hover">
          <template #header>
            <span>关联交易网络</span>
          </template>
          <div ref="networkRef" style="height: 450px"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header>
            <span>交易类型分布</span>
          </template>
          <div ref="typeDistRef" style="height: 220px"></div>
        </el-card>
        <el-card shadow="hover" class="mt-20">
          <template #header>
            <span>风险等级</span>
          </template>
          <div ref="riskDistRef" style="height: 200px"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="hover" class="mt-20">
      <template #header>
        <div class="card-header">
          <span>关联交易明细</span>
          <div>
            <el-select v-model="filterRisk" placeholder="风险等级" style="width: 120px; margin-right: 10px">
              <el-option label="全部" value="" />
              <el-option label="高" value="高" />
              <el-option label="中" value="中" />
              <el-option label="低" value="低" />
            </el-select>
            <el-button type="primary" @click="handleExport">导出</el-button>
          </div>
        </div>
      </template>

      <el-table :data="transactions" stripe>
        <el-table-column prop="date" label="交易日期" width="120" />
        <el-table-column prop="buyer" label="买方" width="180" show-overflow-tooltip />
        <el-table-column prop="seller" label="卖方" width="180" show-overflow-tooltip />
        <el-table-column prop="type" label="交易类型" width="120">
          <template #default="{ row }">
            <el-tag>{{ row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="amount" label="交易金额(万元)" width="130" />
        <el-table-column prop="risk" label="风险等级" width="100">
          <template #default="{ row }">
            <el-tag :type="getRiskType(row.risk)">{{ row.risk }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="150">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleDetail(row)">详情</el-button>
            <el-button link type="primary" size="small" @click="handleTrace(row)">追踪</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'

const selectedCompany = ref('1')
const filterRisk = ref('')
const networkRef = ref()
const typeDistRef = ref()
const riskDistRef = ref()

let networkChart = null
let typeDistChart = null
let riskDistChart = null

const transactions = [
  { date: '2024-01-15', buyer: 'A子公司', seller: 'B子公司', type: '产品销售', amount: 1200, risk: '低' },
  { date: '2024-01-14', buyer: 'C分公司', seller: 'A子公司', type: '服务采购', amount: 560, risk: '低' },
  { date: '2024-01-13', buyer: 'A-1部门', seller: 'B-1部门', type: '资产转让', amount: 3500, risk: '高' },
  { date: '2024-01-12', buyer: 'B子公司', seller: 'C分公司', type: '资金拆借', amount: 800, risk: '中' },
  { date: '2024-01-11', buyer: '集团总部', seller: 'A子公司', type: '费用分摊', amount: 200, risk: '低' },
  { date: '2024-01-10', buyer: 'D公司', seller: 'B子公司', type: '产品销售', amount: 1800, risk: '中' }
]

const getRiskType = (risk) => {
  const map = { 高: 'danger', 中: 'warning', 低: 'success' }
  return map[risk] || 'info'
}

const handleDetail = (row) => {
  ElMessage.info(`查看交易详情: ${row.buyer} -> ${row.seller}`)
}

const handleTrace = (row) => {
  ElMessage.success(`正在追踪交易链路: ${row.buyer} -> ${row.seller}`)
}

const handleExport = () => {
  ElMessage.success('正在导出关联交易数据')
}

const initNetworkChart = () => {
  networkChart = echarts.init(networkRef.value)
  const option = {
    tooltip: {},
    series: [
      {
        type: 'graph',
        layout: 'force',
        symbolSize: 50,
        roam: true,
        label: { show: true, fontSize: 12 },
        edgeSymbol: ['circle', 'arrow'],
        edgeSymbolSize: [4, 10],
        data: [
          { name: '集团总部', itemStyle: { color: '#409EFF' }, symbolSize: 70 },
          { name: 'A子公司', itemStyle: { color: '#67C23A' } },
          { name: 'B子公司', itemStyle: { color: '#67C23A' } },
          { name: 'C分公司', itemStyle: { color: '#E6A23C' } },
          { name: 'A-1部门', itemStyle: { color: '#909399' }, symbolSize: 35 },
          { name: 'A-2部门', itemStyle: { color: '#909399' }, symbolSize: 35 },
          { name: 'B-1部门', itemStyle: { color: '#909399' }, symbolSize: 35 }
        ],
        links: [
          { source: '集团总部', target: 'A子公司' },
          { source: '集团总部', target: 'B子公司' },
          { source: '集团总部', target: 'C分公司' },
          { source: 'A子公司', target: 'A-1部门' },
          { source: 'A子公司', target: 'A-2部门' },
          { source: 'B子公司', target: 'B-1部门' },
          { source: 'A子公司', target: 'B子公司' },
          { source: 'B子公司', target: 'C分公司' }
        ],
        force: { repulsion: 500, edgeLength: 150 }
      }
    ]
  }
  networkChart.setOption(option)
}

const initTypeDistChart = () => {
  typeDistChart = echarts.init(typeDistRef.value)
  const option = {
    tooltip: { trigger: 'item' },
    series: [
      {
        name: '交易类型',
        type: 'pie',
        radius: '60%',
        data: [
          { value: 450, name: '产品销售' },
          { value: 320, name: '服务采购' },
          { value: 234, name: '资金拆借' },
          { value: 150, name: '资产转让' },
          { value: 80, name: '费用分摊' }
        ]
      }
    ]
  }
  typeDistChart.setOption(option)
}

const initRiskDistChart = () => {
  riskDistChart = echarts.init(riskDistRef.value)
  const option = {
    tooltip: { trigger: 'item' },
    series: [
      {
        name: '风险等级',
        type: 'pie',
        radius: ['30%', '70%'],
        data: [
          { value: 23, name: '高风险', itemStyle: { color: '#f56c6c' } },
          { value: 156, name: '中风险', itemStyle: { color: '#e6a23c' } },
          { value: 1055, name: '低风险', itemStyle: { color: '#67c23a' } }
        ],
        label: { show: true, formatter: '{b}: {c}' }
      }
    ]
  }
  riskDistChart.setOption(option)
}

const handleResize = () => {
  networkChart?.resize()
  typeDistChart?.resize()
  riskDistChart?.resize()
}

onMounted(() => {
  setTimeout(() => {
    initNetworkChart()
    initTypeDistChart()
    initRiskDistChart()
  }, 100)
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  networkChart?.dispose()
  typeDistChart?.dispose()
  riskDistChart?.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped lang="scss">
.related-party {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .stat-box {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border-radius: 8px;
    padding: 20px;
    text-align: center;
    color: #fff;

    .stat-value {
      font-size: 28px;
      font-weight: 600;
      margin-bottom: 8px;
    }

    .stat-label {
      font-size: 14px;
      opacity: 0.9;
    }
  }
}
</style>
