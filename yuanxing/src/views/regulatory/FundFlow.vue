<template>
  <div class="fund-flow">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>资金流向分析</span>
          <el-space>
            <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" />
            <el-select v-model="selectedCompany" placeholder="选择企业" style="width: 200px">
              <el-option label="全部企业" value="" />
              <el-option label="A子公司" value="1" />
              <el-option label="B子公司" value="2" />
            </el-select>
          </el-space>
        </div>
      </template>

      <el-row :gutter="20">
        <el-col :span="6" v-for="stat in fundStats" :key="stat.title">
          <div class="fund-stat-card">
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

    <el-row :gutter="20" class="mt-20">
      <el-col :span="16">
        <el-card shadow="hover">
          <template #header>
            <span>资金流向图</span>
          </template>
          <div ref="flowChartRef" style="height: 450px"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header>
            <span>资金类型分布</span>
          </template>
          <div ref="typeChartRef" style="height: 250px"></div>
        </el-card>
        <el-card shadow="hover" class="mt-20">
          <template #header>
            <span>异常支付排行</span>
          </template>
          <el-table :data="abnormalPayments" stripe size="small">
            <el-table-column prop="company" label="企业" width="100" />
            <el-table-column prop="amount" label="金额(万元)" width="100" />
            <el-table-column prop="reason" label="异常原因" show-overflow-tooltip />
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="hover" class="mt-20">
      <template #header>
        <div class="card-header">
          <span>大额支付明细</span>
          <el-button type="primary" @click="handleExport">导出数据</el-button>
        </div>
      </template>

      <el-table :data="payments" stripe>
        <el-table-column prop="date" label="支付日期" width="120" />
        <el-table-column prop="payer" label="付款方" width="180" />
        <el-table-column prop="payee" label="收款方" width="180" />
        <el-table-column prop="type" label="支付类型" width="120">
          <template #default="{ row }">
            <el-tag>{{ row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="amount" label="金额(万元)" width="130">
          <template #default="{ row }">
            <span style="color: #f56c6c; font-weight: 600">{{ row.amount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === '正常' ? 'success' : 'danger'">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="150">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleTrace(row)">资金追踪</el-button>
            <el-button link type="primary" size="small" @click="handleDetail(row)">详情</el-button>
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

const dateRange = ref([])
const selectedCompany = ref('')
const flowChartRef = ref()
const typeChartRef = ref()

let flowChart = null
let typeChart = null

const fundStats = [
  { title: '总流入', value: '12.6亿', icon: 'Top', color: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)' },
  { title: '总流出', value: '11.2亿', icon: 'Bottom', color: 'linear-gradient(135deg, #fa709a 0%, #fee140 100%)' },
  { title: '净流量', value: '+1.4亿', icon: 'Minus', color: 'linear-gradient(135deg, #30cfd0 0%, #330867 100%)' },
  { title: '异常支付', value: '23笔', icon: 'Warning', color: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)' }
]

const abnormalPayments = [
  { company: 'A子公司', amount: '500', reason: '超出授权额度' },
  { company: 'B子公司', amount: '350', reason: '交易时间异常' },
  { company: 'C分公司', amount: '280', reason: '收款方可疑' },
  { company: 'A-1部门', amount: '150', reason: '频繁交易' }
]

const payments = [
  { date: '2024-01-15', payer: 'A子公司', payee: '外部供应商X', type: '货款支付', amount: '500', status: '异常' },
  { date: '2024-01-15', payer: '集团总部', payee: 'B子公司', type: '资金调拨', amount: '200', status: '正常' },
  { date: '2024-01-14', payer: 'C分公司', payee: '外部服务商Y', type: '服务费', amount: '180', status: '正常' },
  { date: '2024-01-14', payer: 'B子公司', payee: 'A子公司', type: '内部结算', amount: '350', status: '异常' },
  { date: '2024-01-13', payer: 'A子公司', payee: '外部供应商Z', type: '货款支付', amount: '280', status: '异常' },
  { date: '2024-01-13', payer: '集团总部', payee: 'C分公司', type: '资金调拨', amount: '150', status: '正常' }
]

const handleTrace = (row) => {
  ElMessage.success(`正在追踪资金流向: ${row.payer} -> ${row.payee}`)
}

const handleDetail = (row) => {
  ElMessage.info(`查看支付详情: ${row.payer} 支付 ${row.amount}万元`)
}

const handleExport = () => {
  ElMessage.success('正在导出资金流向数据')
}

const initFlowChart = () => {
  flowChart = echarts.init(flowChartRef.value)
  const option = {
    tooltip: { trigger: 'item', triggerOn: 'mousemove' },
    series: [
      {
        type: 'sankey',
        layout: 'none',
        emphasis: { focus: 'adjacency' },
        data: [
          { name: '集团总部' },
          { name: 'A子公司' },
          { name: 'B子公司' },
          { name: 'C分公司' },
          { name: '外部账户X' },
          { name: '外部账户Y' },
          { name: '外部账户Z' }
        ],
        links: [
          { source: '集团总部', target: 'A子公司', value: 5000 },
          { source: '集团总部', target: 'B子公司', value: 3000 },
          { source: '集团总部', target: 'C分公司', value: 2000 },
          { source: 'A子公司', target: '外部账户X', value: 500 },
          { source: 'A子公司', target: '外部账户Y', value: 800 },
          { source: 'B子公司', target: '外部账户Z', value: 350 },
          { source: 'B子公司', target: '外部账户X', value: 600 },
          { source: 'C分公司', target: '外部账户Y', value: 400 }
        ],
        lineStyle: { color: 'source', curveness: 0.5 },
        itemStyle: { color: '#1f77b4' },
        label: { fontSize: 12 }
      }
    ]
  }
  flowChart.setOption(option)
}

const initTypeChart = () => {
  typeChart = echarts.init(typeChartRef.value)
  const option = {
    tooltip: { trigger: 'item' },
    series: [
      {
        name: '支付类型',
        type: 'pie',
        radius: ['30%', '70%'],
        data: [
          { value: 4500, name: '货款支付', itemStyle: { color: '#409EFF' } },
          { value: 3200, name: '资金调拨', itemStyle: { color: '#67C23A' } },
          { value: 1800, name: '服务费', itemStyle: { color: '#E6A23C' } },
          { value: 900, name: '其他', itemStyle: { color: '#909399' } }
        ],
        label: { formatter: '{b}: {c}万元' }
      }
    ]
  }
  typeChart.setOption(option)
}

const handleResize = () => {
  flowChart?.resize()
  typeChart?.resize()
}

onMounted(() => {
  setTimeout(() => {
    initFlowChart()
    initTypeChart()
  }, 100)
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  flowChart?.dispose()
  typeChart?.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped lang="scss">
.fund-flow {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .fund-stat-card {
    display: flex;
    align-items: center;
    gap: 12px;
    background: #f5f7fa;
    border-radius: 8px;
    padding: 16px;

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
        font-size: 20px;
        font-weight: 600;
        color: #333;
      }

      .stat-title {
        font-size: 13px;
        color: #999;
      }
    }
  }
}
</style>
