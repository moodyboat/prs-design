<template>
  <div class="data-manager">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <div class="title-section">
            <h2>数据管理中心</h2>
            <p class="subtitle">统一管理系统数据、规则和配置</p>
          </div>
        </div>
      </template>

      <el-tabs v-model="activeTab">
        <!-- 指标数据管理 -->
        <el-tab-pane label="指标数据" name="indicators">
          <el-card class="tab-card">
            <template #header>
              <div class="section-header">
                <span>关键监管指标</span>
                <el-button type="primary" size="small" @click="exportIndicators">
                  <el-icon><Download /></el-icon>
                  导出数据
                </el-button>
              </div>
            </template>

            <el-table :data="indicatorData" stripe border>
              <el-table-column prop="name" label="指标名称" width="200" />
              <el-table-column prop="code" label="指标编码" width="150" />
              <el-table-column prop="value" label="当前值" width="120">
                <template #default="{ row }">
                  <span class="value-text">{{ row.value }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="yoy" label="同比" width="100">
                <template #default="{ row }">
                  <span :class="row.yoyClass">{{ row.yoy }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="qoq" label="环比" width="100">
                <template #default="{ row }">
                  <span :class="row.qoqClass">{{ row.qoq }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="100">
                <template #default="{ row }">
                  <el-tag :type="getStatusType(row.status)">{{ row.status }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="200" fixed="right">
                <template #default="{ row }">
                  <el-button link type="primary" size="small" @click="viewIndicatorDetail(row)">
                    查看详情
                  </el-button>
                  <el-button link type="primary" size="small" @click="viewIndicatorTrend(row)">
                    历史趋势
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </el-tab-pane>

        <!-- 监管规则管理 -->
        <el-tab-pane label="监管规则" name="rules">
          <el-card class="tab-card">
            <template #header>
              <div class="section-header">
                <span>监管合规规则</span>
                <el-button type="primary" size="small" @click="addRule">
                  <el-icon><Plus /></el-icon>
                  新增规则
                </el-button>
              </div>
            </template>

            <el-table :data="regulatoryRules" stripe border>
              <el-table-column prop="name" label="规则名称" width="200" />
              <el-table-column prop="type" label="规则类型" width="120">
                <template #default="{ row }">
                  <el-tag :type="getRuleTypeColor(row.type)">{{ row.type }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="threshold" label="监管阈值" width="120" />
              <el-table-column prop="currentValue" label="当前值" width="120" />
              <el-table-column prop="status" label="达标状态" width="100">
                <template #default="{ row }">
                  <el-tag :type="row.isCompliant ? 'success' : 'danger'">
                    {{ row.isCompliant ? '达标' : '未达标' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="description" label="规则说明" show-overflow-tooltip />
              <el-table-column label="操作" width="150" fixed="right">
                <template #default="{ row }">
                  <el-button link type="primary" size="small" @click="editRule(row)">编辑</el-button>
                  <el-button link type="danger" size="small" @click="deleteRule(row)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </el-tab-pane>

        <!-- 行业数据管理 -->
        <el-tab-pane label="行业对标" name="benchmark">
          <el-card class="tab-card">
            <template #header>
              <div class="section-header">
                <span>财务公司行业对标数据</span>
                <el-button type="primary" size="small" @click="importBenchmark">
                  <el-icon><Upload /></el-icon>
                  导入数据
                </el-button>
              </div>
            </template>

            <el-table :data="benchmarkData" stripe border>
              <el-table-column prop="indicatorName" label="指标名称" width="200" />
              <el-table-column prop="industryAverage" label="行业均值" width="120" />
              <el-table-column prop="industryExcellent" label="行业优秀值" width="120" />
              <el-table-column prop="industryPoor" label="行业较差值" width="120" />
              <el-table-column prop="companyValue" label="本公司值" width="120" />
              <el-table-column prop="rank" label="行业排名" width="100" />
              <el-table-column prop="updateDate" label="更新时间" width="150" />
              <el-table-column label="操作" width="100" fixed="right">
                <template #default="{ row }">
                  <el-button link type="primary" size="small" @click="editBenchmark(row)">编辑</el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </el-tab-pane>

        <!-- 预警配置 -->
        <el-tab-pane label="预警配置" name="alerts">
          <el-card class="tab-card">
            <template #header>
              <span>预警规则配置</span>
            </template>

            <el-table :data="alertRules" stripe border>
              <el-table-column prop="name" label="预警名称" width="200" />
              <el-table-column prop="level" label="预警级别" width="100">
                <template #default="{ row }">
                  <el-tag :type="getAlertLevelType(row.level)">{{ row.level }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="condition" label="触发条件" show-overflow-tooltip />
              <el-table-column prop="enabled" label="状态" width="80">
                <template #default="{ row }">
                  <el-switch v-model="row.enabled" @change="toggleAlert(row)" />
                </template>
              </el-table-column>
              <el-table-column label="操作" width="150" fixed="right">
                <template #default="{ row }">
                  <el-button link type="primary" size="small" @click="editAlert(row)">编辑</el-button>
                  <el-button link type="danger" size="small" @click="testAlert(row)">测试</el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 指标详情对话框 -->
    <el-dialog v-model="detailDialogVisible" :title="`指标详情 - ${selectedIndicator?.name}`" width="900px">
      <el-descriptions :column="2" border v-if="selectedIndicator">
        <el-descriptions-item label="指标名称">{{ selectedIndicator?.name }}</el-descriptions-item>
        <el-descriptions-item label="指标编码">{{ selectedIndicator?.code }}</el-descriptions-item>
        <el-descriptions-item label="当前值">{{ selectedIndicator?.value }}</el-descriptions-item>
        <el-descriptions-item label="监测频率">{{ selectedIndicator?.frequency }}</el-descriptions-item>
        <el-descriptions-item label="同比">
          <span :class="selectedIndicator?.yoyClass">{{ selectedIndicator?.yoy }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="环比">
          <span :class="selectedIndicator?.qoqClass">{{ selectedIndicator?.qoq }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="计算公式" :span="2">{{ selectedIndicator?.formula }}</el-descriptions-item>
        <el-descriptions-item label="分子" :span="2">{{ selectedIndicator?.numerator }}</el-descriptions-item>
        <el-descriptions-item label="分母" :span="2">{{ selectedIndicator?.denominator }}</el-descriptions-item>
      </el-descriptions>

      <el-divider>历史数据</el-divider>

      <div ref="trendChartRef" style="height: 300px"></div>

      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="exportIndicatorData">导出数据</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { Download, Plus, Upload } from '@element-plus/icons-vue'
import * as echarts from 'echarts'

const activeTab = ref('indicators')
const detailDialogVisible = ref(false)
const selectedIndicator = ref(null)
const trendChartRef = ref()
let trendChart = null

// 指标数据（16个关键监管指标）
const indicatorData = ref([
  {
    id: 1,
    name: '资本充足率',
    code: 'CAR',
    value: '14.5%',
    yoy: '+0.3%',
    yoyClass: 'trend-up',
    qoq: '+0.1%',
    qoqClass: 'trend-up',
    status: '正常',
    frequency: '日频',
    formula: '资本净额 / 加权风险资产',
    numerator: '资本净额：1200亿元',
    denominator: '加权风险资产：8276亿元',
    trendData: [13.8, 13.9, 14.1, 14.2, 14.3, 14.4, 14.5]
  },
  {
    id: 2,
    name: '流动性比例',
    code: 'LR',
    value: '62.8%',
    yoy: '+5.2%',
    yoyClass: 'trend-up',
    qoq: '+1.8%',
    qoqClass: 'trend-up',
    status: '正常',
    frequency: '日频',
    formula: '流动性资产 / 流动性负债',
    numerator: '流动性资产：1800亿元',
    denominator: '流动性负债：2866亿元',
    trendData: [55.2, 56.8, 58.1, 59.4, 60.8, 61.9, 62.8]
  },
  {
    id: 3,
    name: '贷款比例',
    code: 'LAR',
    value: '45.6%',
    yoy: '-2.1%',
    yoyClass: 'trend-down',
    qoq: '-0.5%',
    qoqClass: 'trend-down',
    status: '正常',
    frequency: '日频',
    formula: '各项贷款余额 / 资产总额',
    numerator: '各项贷款：3600亿元',
    denominator: '资产总额：7895亿元',
    trendData: [48.5, 48.1, 47.5, 46.8, 46.2, 45.8, 45.6]
  },
  {
    id: 4,
    name: '集团外负债总额/资本净额',
    code: 'ODR',
    value: '85.2%',
    yoy: '+3.5%',
    yoyClass: 'trend-up',
    qoq: '+1.2%',
    qoqClass: 'trend-up',
    status: '正常',
    frequency: '日频',
    formula: '集团外负债总额 / 资本净额',
    numerator: '集团外负债：1022亿元',
    denominator: '资本净额：1200亿元',
    trendData: [78.5, 79.8, 81.2, 82.5, 83.8, 84.5, 85.2]
  },
  {
    id: 5,
    name: '不良资产率',
    code: 'NAR',
    value: '1.82%',
    yoy: '-0.12%',
    yoyClass: 'trend-down',
    qoq: '-0.05%',
    qoqClass: 'trend-down',
    status: '正常',
    frequency: '月频',
    formula: '不良资产 / 资产总额',
    numerator: '不良资产：144亿元',
    denominator: '资产总额：7895亿元',
    trendData: [2.1, 2.0, 1.95, 1.9, 1.88, 1.85, 1.82]
  },
  {
    id: 6,
    name: '不良贷款率',
    code: 'NPL',
    value: '1.65%',
    yoy: '-0.15%',
    yoyClass: 'trend-down',
    qoq: '-0.03%',
    qoqClass: 'trend-down',
    status: '正常',
    frequency: '月频',
    formula: '不良贷款 / 各项贷款余额',
    numerator: '不良贷款：59.4亿元',
    denominator: '各项贷款：3600亿元',
    trendData: [1.9, 1.85, 1.78, 1.72, 1.68, 1.66, 1.65]
  },
  {
    id: 7,
    name: '拨备覆盖率',
    code: 'PCR',
    value: '185.3%',
    yoy: '+2.1%',
    yoyClass: 'trend-up',
    qoq: '+0.8%',
    qoqClass: 'trend-up',
    status: '正常',
    frequency: '月频',
    formula: '贷款损失准备 / 不良贷款',
    numerator: '贷款损失准备：110亿元',
    denominator: '不良贷款：59.4亿元',
    trendData: [175.2, 177.5, 179.8, 181.2, 183.5, 184.8, 185.3]
  },
  {
    id: 8,
    name: '贷款拨备率',
    code: 'LPR',
    value: '3.06%',
    yoy: '+0.15%',
    yoyClass: 'trend-up',
    qoq: '+0.05%',
    qoqClass: 'trend-up',
    status: '正常',
    frequency: '月频',
    formula: '贷款损失准备 / 各项贷款余额',
    numerator: '贷款损失准备：110亿元',
    denominator: '各项贷款：3600亿元',
    trendData: [2.85, 2.9, 2.95, 3.0, 3.02, 3.04, 3.06]
  },
  {
    id: 9,
    name: '自有固定资产比例',
    code: 'FAR',
    value: '2.8%',
    yoy: '-0.3%',
    yoyClass: 'trend-down',
    qoq: '-0.1%',
    qoqClass: 'trend-down',
    status: '正常',
    frequency: '日频',
    formula: '自有固定资产 / 资本净额',
    numerator: '自有固定资产：33.6亿元',
    denominator: '资本净额：1200亿元',
    trendData: [3.2, 3.15, 3.05, 2.95, 2.88, 2.82, 2.8]
  },
  {
    id: 10,
    name: '投资比例',
    code: 'IR',
    value: '65.2%',
    yoy: '+1.5%',
    yoyClass: 'trend-up',
    qoq: '+0.5%',
    qoqClass: 'trend-up',
    status: '正常',
    frequency: '日频',
    formula: '投资总额 / 资本净额',
    numerator: '投资总额：782.4亿元',
    denominator: '资本净额：1200亿元',
    trendData: [62.8, 63.5, 64.1, 64.8, 65.0, 65.1, 65.2]
  },
  {
    id: 11,
    name: '票据承兑余额/资产总额',
    code: 'BAAR',
    value: '8.5%',
    yoy: '+0.8%',
    yoyClass: 'trend-up',
    qoq: '+0.2%',
    qoqClass: 'trend-up',
    status: '正常',
    frequency: '日频',
    formula: '票据承兑余额 / 资产总额',
    numerator: '票据承兑余额：671亿元',
    denominator: '资产总额：7895亿元',
    trendData: [7.2, 7.5, 7.8, 8.0, 8.2, 8.4, 8.5]
  },
  {
    id: 12,
    name: '票据承兑余额/存放同业',
    code: 'BADR',
    value: '35.8%',
    yoy: '+1.2%',
    yoyClass: 'trend-up',
    qoq: '+0.4%',
    qoqClass: 'trend-up',
    status: '正常',
    frequency: '日频',
    formula: '票据承兑余额 / 存放同业',
    numerator: '票据承兑余额：671亿元',
    denominator: '存放同业：1874亿元',
    trendData: [33.5, 34.2, 34.8, 35.0, 35.4, 35.6, 35.8]
  },
  {
    id: 13,
    name: '（票据承兑+转贴现）/资本净额',
    code: 'BDAR',
    value: '75.5%',
    yoy: '+2.5%',
    yoyClass: 'trend-up',
    qoq: '+0.8%',
    qoqClass: 'trend-up',
    status: '正常',
    frequency: '日频',
    formula: '（票据承兑+转贴现）余额 / 资本净额',
    numerator: '（票据承兑+转贴现）余额：906亿元',
    denominator: '资本净额：1200亿元',
    trendData: [70.5, 71.8, 73.2, 74.0, 74.8, 75.2, 75.5]
  },
  {
    id: 14,
    name: '承兑汇票保证金余额/存款总额',
    code: 'DGDR',
    value: '12.5%',
    yoy: '+0.6%',
    yoyClass: 'trend-up',
    qoq: '+0.2%',
    qoqClass: 'trend-up',
    status: '正常',
    frequency: '日频',
    formula: '承兑汇票保证金余额 / 存款总额',
    numerator: '承兑汇票保证金余额：450亿元',
    denominator: '存款总额：3600亿元',
    trendData: [11.5, 11.8, 12.0, 12.1, 12.3, 12.4, 12.5]
  },
  {
    id: 15,
    name: '流动性覆盖率',
    code: 'LCR',
    value: '135.6%',
    yoy: '+5.2%',
    yoyClass: 'trend-up',
    qoq: '+1.5%',
    qoqClass: 'trend-up',
    status: '正常',
    frequency: '日频',
    formula: '优质流动性资产 / 未来30天现金净流出',
    numerator: '优质流动性资产：3859亿元',
    denominator: '未来30天现金净流出：2846亿元',
    trendData: [125.5, 128.8, 129.5, 131.2, 132.8, 134.2, 135.6]
  },
  {
    id: 16,
    name: '核心一级资本充足率',
    code: 'CET1AR',
    value: '12.3%',
    yoy: '+0.5%',
    yoyClass: 'trend-up',
    qoq: '+0.1%',
    qoqClass: 'trend-up',
    status: '正常',
    frequency: '日频',
    formula: '核心一级资本 / 加权风险资产',
    numerator: '核心一级资本：1018亿元',
    denominator: '加权风险资产：8276亿元',
    trendData: [11.5, 11.7, 11.8, 11.9, 12.1, 12.2, 12.3]
  }
])

// 监管规则
const regulatoryRules = ref([
  {
    id: 1,
    name: '资本充足率≥10.5%',
    type: '资本管理',
    threshold: '≥10.5%',
    currentValue: '14.5%',
    isCompliant: true,
    description: '按照《商业银行资本管理办法》'
  },
  {
    id: 2,
    name: '流动性比例≥25%',
    type: '流动性',
    threshold: '≥25%',
    currentValue: '62.8%',
    isCompliant: true,
    description: '按照《商业银行流动性风险管理指引》'
  },
  {
    id: 3,
    name: '不良资产率≤4%',
    type: '资产质量',
    threshold: '≤4%',
    currentValue: '1.82%',
    isCompliant: true,
    description: '按照《商业银行风险监管核心指标》'
  },
  {
    id: 4,
    name: '投资比例≤70%',
    type: '投资管理',
    threshold: '≤70%',
    currentValue: '65.2%',
    isCompliant: true,
    description: '按照《企业集团财务公司管理办法》'
  },
  {
    id: 5,
    name: '单一股东贷款≤50%',
    type: '信贷管理',
    threshold: '≤50%',
    currentValue: '42.3%',
    isCompliant: true,
    description: '按照《企业集团财务公司管理办法》'
  }
])

// 行业对标数据
const benchmarkData = ref([
  {
    id: 1,
    indicatorName: '资本充足率',
    industryAverage: '13.2%',
    industryExcellent: '15.5%',
    industryPoor: '11.8%',
    companyValue: '14.5%',
    rank: '3/45',
    updateDate: '2024-12-01'
  },
  {
    id: 2,
    indicatorName: '不良贷款率',
    industryAverage: '1.95%',
    industryExcellent: '1.2%',
    industryPoor: '2.8%',
    companyValue: '1.65%',
    rank: '8/45',
    updateDate: '2024-12-01'
  },
  {
    id: 3,
    indicatorName: '拨备覆盖率',
    industryAverage: '175.5%',
    industryExcellent: '195.0%',
    industryPoor: '160.0%',
    companyValue: '185.3%',
    rank: '5/45',
    updateDate: '2024-12-01'
  }
])

// 预警规则
const alertRules = ref([
  {
    id: 1,
    name: '资本充足率预警',
    level: '高',
    condition: '资本充足率 < 11%',
    enabled: true
  },
  {
    id: 2,
    name: '不良贷款率预警',
    level: '中',
    condition: '不良贷款率 > 2%',
    enabled: true
  },
  {
    id: 3,
    name: '流动性比例预警',
    level: '高',
    condition: '流动性比例 < 30%',
    enabled: true
  },
  {
    id: 4,
    name: '单一股东贷款超限预警',
    level: '高',
    condition: '对单一股东贷款 > 50%',
    enabled: true
  }
])

// 获取状态类型
const getStatusType = (status) => {
  return status === '正常' ? 'success' : status === '预警' ? 'warning' : 'danger'
}

// 获取规则类型颜色
const getRuleTypeColor = (type) => {
  const colors = {
    '资本管理': 'primary',
    '流动性': 'warning',
    '资产质量': 'danger',
    '投资管理': 'success',
    '信贷管理': 'info'
  }
  return colors[type] || 'info'
}

// 获取预警级别类型
const getAlertLevelType = (level) => {
  return level === '高' ? 'danger' : level === '中' ? 'warning' : 'info'
}

// 查看指标详情
const viewIndicatorDetail = (row) => {
  selectedIndicator.value = row
  detailDialogVisible.value = true

  nextTick(() => {
    if (trendChartRef.value) {
      if (trendChart) {
        trendChart.dispose()
      }
      trendChart = echarts.init(trendChartRef.value)

      const option = {
        tooltip: { trigger: 'axis' },
        legend: { top: 'top' },
        grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
        xAxis: {
          type: 'category',
          data: ['2024-06', '2024-07', '2024-08', '2024-09', '2024-10', '2024-11', '2024-12']
        },
        yAxis: {
          type: 'value',
          name: row.name.includes('率') ? '%' : '亿元'
        },
        series: [{
          name: row.name,
          type: 'line',
          smooth: true,
          data: row.trendData,
          itemStyle: { color: '#409eff' },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
              { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }
            ])
          }
        }]
      }

      trendChart.setOption(option)
    }
  })
}

// 查看指标趋势
const viewIndicatorTrend = (row) => {
  viewIndicatorDetail(row)
}

// 导出指标数据
const exportIndicators = () => {
  ElMessage.success('指标数据导出功能开发中')
}

// 新增规则
const addRule = () => {
  ElMessage.info('新增规则功能开发中')
}

// 编辑规则
const editRule = (row) => {
  ElMessage.info('编辑规则功能开发中')
}

// 删除规则
const deleteRule = (row) => {
  ElMessage.info('删除规则功能开发中')
}

// 导入对标数据
const importBenchmark = () => {
  ElMessage.info('导入对标数据功能开发中')
}

// 编辑对标数据
const editBenchmark = (row) => {
  ElMessage.info('编辑对标数据功能开发中')
}

// 编辑预警
const editAlert = (row) => {
  ElMessage.info('编辑预警功能开发中')
}

// 测试预警
const testAlert = (row) => {
  ElMessage.warning(`测试预警：${row.name}被触发`)
}

// 切换预警
const toggleAlert = (row) => {
  ElMessage.success(`预警"${row.name}"已${row.enabled ? '启用' : '禁用'}`)
}

// 导出单个指标数据
const exportIndicatorData = () => {
  ElMessage.success('数据导出成功')
}

onUnmounted(() => {
  if (trendChart) {
    trendChart.dispose()
  }
})
</script>

<style scoped lang="scss">
.data-manager {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    .title-section {
      h2 {
        margin: 0 0 8px 0;
        font-size: 20px;
        font-weight: 600;
        color: #303133;
      }

      .subtitle {
        margin: 0;
        font-size: 13px;
        color: #909399;
      }
    }
  }

  .section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .tab-card {
    margin-bottom: 20px;

    .value-text {
      font-weight: 600;
      color: #303133;
    }

    .trend-up {
      color: #67c23a;
    }

    .trend-down {
      color: #f56c6c;
    }
  }
}
</style>
