<template>
  <div class="compliance-risk">
    <el-card shadow="hover" class="header-card">
      <div class="card-header">
        <div class="title-section">
          <h2>法律与合规风险分析</h2>
          <p class="subtitle">监测合规指标和监管处罚情况</p>
        </div>
        <div class="action-section">
          <el-button @click="exportData"><el-icon><Download /></el-icon>导出数据</el-button>
          <el-button type="primary" @click="refreshData"><el-icon><Refresh /></el-icon>刷新数据</el-button>
        </div>
      </div>
    </el-card>

    <el-row :gutter="20" class="metrics-row">
      <el-col :xs="24" :sm="12" :md="6" v-for="metric in keyMetrics" :key="metric.id">
        <el-card class="metric-card">
          <div class="metric-value">{{ metric.value }}</div>
          <div class="metric-name">{{ metric.name }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <el-col :xs="24" :md="12">
        <el-card>
          <template #header><span>合规指标监测</span></template>
          <div ref="complianceIndicatorRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="12">
        <el-card>
          <template #header><span>违规事件统计</span></template>
          <div ref="violationRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <el-col :xs="24" :md="12">
        <el-card>
          <template #header><span>监管处罚情况</span></template>
          <div ref="penaltyRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="12">
        <el-card>
          <template #header><span>制度执行情况</span></template>
          <div ref="executionRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-card>
      <template #header><span>监管处罚明细</span></template>
      <el-table :data="penaltyData" stripe>
        <el-table-column prop="penaltyDate" label="处罚日期" width="120" />
        <el-table-column prop="department" label="被处罚部门" />
        <el-table-column prop="violationType" label="违规类型" />
        <el-table-column prop="penaltyAmount" label="处罚金额(万元)" sortable />
        <el-table-column prop="penaltyBody" label="处罚主体" />
        <el-table-column prop="status" label="整改状态">
          <template #default="{ row }">
            <el-tag :type="row.status === '已完成' ? 'success' : 'warning'">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增：违法违规风险监测 -->
    <el-card class="risk-event-card">
      <template #header>
        <div class="card-header">
          <span>违法违规风险监测</span>
          <el-tag :type="complianceViolations.filter(v => v.status !== '已完成').length > 0 ? 'danger' : 'success'">
            {{ complianceViolations.filter(v => v.status !== '已完成').length }} 项待处置
          </el-tag>
        </div>
      </template>
      <el-table :data="complianceViolations" stripe>
        <el-table-column prop="violationType" label="违规类型" width="180" />
        <el-table-column prop="description" label="违规描述" show-overflow-tooltip />
        <el-table-column prop="department" label="涉及部门" width="120" />
        <el-table-column prop="severity" label="严重程度" width="100">
          <template #default="{ row }">
            <el-tag :type="getSeverityTagType(row.severity)" size="small">
              {{ row.severity }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="penalty" label="处罚措施" width="120" />
        <el-table-column prop="occurDate" label="发生日期" width="110" />
        <el-table-column prop="status" label="处置状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === '已完成' ? 'success' : 'warning'" size="small">
              {{ row.status }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增：合同纠纷风险监测 -->
    <el-card class="risk-event-card">
      <template #header>
        <div class="card-header">
          <span>合同纠纷风险监测</span>
          <el-tag :type="contractDisputes.filter(d => d.status === '审理中' || d.status === '待处理').length > 0 ? 'warning' : 'success'">
            {{ contractDisputes.filter(d => d.status === '审理中' || d.status === '待处理').length }} 项未结案
          </el-tag>
        </div>
      </template>
      <el-table :data="contractDisputes" stripe>
        <el-table-column prop="contractNo" label="合同编号" width="150" />
        <el-table-column prop="contractType" label="合同类型" width="120" />
        <el-table-column prop="counterparty" label="合同对方" width="150" />
        <el-table-column prop="disputeReason" label="纠纷原因" show-overflow-tooltip />
        <el-table-column prop="estimatedLoss" label="预计损失(万元)" width="130" align="right">
          <template #default="{ row }">
            <span :class="{ 'loss-amount': row.estimatedLoss > 0 }">{{ row.estimatedLoss }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="filedDate" label="立案日期" width="110" />
        <el-table-column prop="status" label="案件状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)" size="small">
              {{ row.status }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { Download, Refresh } from '@element-plus/icons-vue'

const keyMetrics = ref([
  { id: 1, name: '合规评分', value: '92分' },
  { id: 2, name: '违规事件数', value: '5起' },
  { id: 3, name: '监管处罚金额', value: '128万' },
  { id: 4, name: '制度完善度', value: '95%' }
])

const penaltyData = ref([
  { penaltyDate: '2024-01-10', department: '信贷部', violationType: '贷款三查不到位', penaltyAmount: 50, penaltyBody: '银保监局', status: '已完成' },
  { penaltyDate: '2024-01-15', department: '运营部', violationType: '反洗钱执行不力', penaltyAmount: 30, penaltyBody: '人民银行', status: '整改中' },
  { penaltyDate: '2024-01-18', department: '理财部', violationType: '信息披露不充分', penaltyAmount: 48, penaltyBody: '证监会', status: '整改中' }
])

// 新增：违法违规风险监测数据
const complianceViolations = ref([
  {
    violationType: '违反监管规定',
    description: 'XX业务未按规定履行审批程序，违反监管要求',
    department: '信贷部',
    severity: '高',
    penalty: '警告',
    occurDate: '2024-01-18',
    status: '处置中'
  },
  {
    violationType: '内控缺陷',
    description: '内部控制流程存在缺陷，导致操作风险事件',
    department: '运营部',
    severity: '中',
    penalty: '责令改正',
    occurDate: '2024-01-12',
    status: '已完成'
  },
  {
    violationType: '数据报送不实',
    description: '向监管机构报送的数据存在不实情况',
    department: '合规部',
    severity: '重大',
    penalty: '罚款50万元',
    occurDate: '2024-01-08',
    status: '处置中'
  }
])

// 新增：合同纠纷风险监测数据
const contractDisputes = ref([
  {
    contractNo: 'HT2023001',
    contractType: '借款合同',
    counterparty: 'XX公司',
    disputeReason: '借款人未按期偿还本金和利息',
    estimatedLoss: 500,
    filedDate: '2024-01-15',
    status: '审理中'
  },
  {
    contractNo: 'HT2023005',
    contractType: '担保合同',
    counterparty: 'YY集团',
    disputeReason: '担保责任认定存在争议',
    estimatedLoss: 0,
    filedDate: '2024-01-10',
    status: '待处理'
  },
  {
    contractNo: 'HT2022012',
    contractType: '服务合同',
    counterparty: 'ZZ科技',
    disputeReason: '服务质量标准不明确产生纠纷',
    estimatedLoss: 50,
    filedDate: '2023-12-20',
    status: '已结案'
  }
])

// 辅助函数
const getSeverityTagType = (severity) => {
  const types = {
    '重大': 'danger',
    '高': 'danger',
    '中': 'warning',
    '低': 'info'
  }
  return types[severity] || 'info'
}

const getStatusTagType = (status) => {
  const types = {
    '已完成': 'success',
    '已结案': 'success',
    '处置中': 'warning',
    '审理中': 'warning',
    '待处理': 'danger',
    '整改中': 'warning'
  }
  return types[status] || 'info'
}

const complianceIndicatorRef = ref()
const violationRef = ref()
const penaltyRef = ref()
const executionRef = ref()

let complianceIndicatorChart = null
let violationChart = null
let penaltyChart = null
let executionChart = null

const initComplianceIndicatorChart = () => {
  complianceIndicatorChart = echarts.init(complianceIndicatorRef.value)
  complianceIndicatorChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月', '6月'] },
    yAxis: { type: 'value', name: '分数' },
    series: [{
      name: '合规评分',
      type: 'line',
      smooth: true,
      data: [85, 88, 86, 90, 92, 92]
    }]
  })
}

const initViolationChart = () => {
  violationChart = echarts.init(violationRef.value)
  violationChart.setOption({
    tooltip: { trigger: 'item' },
    legend: { top: 'top' },
    series: [{
      type: 'pie',
      radius: '60%',
      data: [
        { value: 35, name: '信贷违规' },
        { value: 25, name: '反洗钱违规' },
        { value: 20, name: '信息披露违规' },
        { value: 20, name: '其他违规' }
      ]
    }]
  })
}

const initPenaltyChart = () => {
  penaltyChart = echarts.init(penaltyRef.value)
  penaltyChart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: ['2021', '2022', '2023', '2024'] },
    yAxis: { type: 'value', name: '万元' },
    series: [{
      name: '处罚金额',
      type: 'bar',
      data: [280, 320, 195, 128],
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#83bff6' },
          { offset: 1, color: '#188df0' }
        ])
      }
    }]
  })
}

const initExecutionChart = () => {
  executionChart = echarts.init(executionRef.value)
  executionChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: ['信贷制度', '反洗钱制度', '风控制度', '内控制度', '信息披露制度'] },
    yAxis: { type: 'value', name: '执行率(%)' },
    series: [{
      name: '执行率',
      type: 'bar',
      data: [95, 92, 98, 94, 90]
    }]
  })
}

const refreshData = () => {
  ElMessage.success('数据刷新成功')
}

const exportData = () => {
  ElMessage.success('数据导出成功')
}

const handleResize = () => {
  complianceIndicatorChart?.resize()
  violationChart?.resize()
  penaltyChart?.resize()
  executionChart?.resize()
}

onMounted(() => {
  nextTick(() => {
    initComplianceIndicatorChart()
    initViolationChart()
    initPenaltyChart()
    initExecutionChart()
  })
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  complianceIndicatorChart?.dispose()
  violationChart?.dispose()
  penaltyChart?.dispose()
  executionChart?.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped lang="scss">
.compliance-risk {
  .header-card { margin-bottom: 20px; }
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    .title-section h2 { margin: 0 0 8px 0; font-size: 20px; font-weight: 600; color: #333; }
    .subtitle { margin: 0; font-size: 13px; color: #999; }
    .action-section { display: flex; gap: 12px; }
  }
  .metrics-row, .chart-row { margin-bottom: 20px; }
  .metric-card { margin-bottom: 20px; text-align: center; }
  .metric-value { font-size: 28px; font-weight: 600; color: #409eff; margin-bottom: 8px; }
  .metric-name { font-size: 14px; color: #666; }
  .chart-container { width: 100%; height: 350px; }

  // 新增：风险事件监测样式
  .risk-event-card {
    margin-bottom: 20px;
  }

  .loss-amount {
    color: #f56c6c;
    font-weight: 600;
  }
}
@media (max-width: 768px) {
  .compliance-risk .chart-container { height: 250px; }
}
</style>
