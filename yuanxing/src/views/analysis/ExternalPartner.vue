<template>
  <div class="external-partner">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>外部客商分析</span>
          <div>
            <el-select
              v-model="partnerType"
              placeholder="客商类型"
              style="width: 150px; margin-right: 10px"
              clearable
            >
              <el-option label="供应商" value="supplier" />
              <el-option label="客户" value="customer" />
              <el-option label="服务商" value="service" />
            </el-select>
            <el-input
              v-model="searchKey"
              placeholder="搜索客商"
              style="width: 200px; margin-right: 10px"
              clearable
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
            <el-button type="primary" @click="handleExport">
              <el-icon><Download /></el-icon>
              导出
            </el-button>
          </div>
        </div>
      </template>

      <el-table :data="filteredPartners" stripe>
        <el-table-column prop="name" label="客商名称" width="250" />
        <el-table-column prop="type" label="客商类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getTypeColor(row.type)">{{ row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="contact" label="联系人" width="120" />
        <el-table-column prop="phone" label="联系电话" width="150" />
        <el-table-column prop="totalAmount" label="交易总额(万元)" width="150">
          <template #default="{ row }">
            <span style="font-weight: bold; color: #409eff">{{ row.totalAmount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="transactionCount" label="交易次数" width="120" />
        <el-table-column prop="lastTransaction" label="最近交易" width="180" />
        <el-table-column prop="creditLevel" label="信用等级" width="100">
          <template #default="{ row }">
            <el-tag :type="getCreditColor(row.creditLevel)">{{ row.creditLevel }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="250">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleViewDetail(row)">
              详情
            </el-button>
            <el-button link type="primary" size="small" @click="handleViewTransactions(row)">
              交易记录
            </el-button>
            <el-button link type="primary" size="small" @click="handleAnalyze(row)">
              分析
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
        />
      </div>
    </el-card>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :xs="24" :lg="12">
        <el-card shadow="hover">
          <template #header>
            <span>客商交易额排行</span>
          </template>
          <div ref="rankingChartRef" style="height: 350px"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="12">
        <el-card shadow="hover">
          <template #header>
            <span>客商类型分布</span>
          </template>
          <div ref="typeChartRef" style="height: 350px"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" :title="currentPartner.name" width="800px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="客商名称">{{ currentPartner.name }}</el-descriptions-item>
        <el-descriptions-item label="客商类型">
          <el-tag>{{ currentPartner.type }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="联系人">{{ currentPartner.contact }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ currentPartner.phone }}</el-descriptions-item>
        <el-descriptions-item label="交易总额">{{ currentPartner.totalAmount }}万元</el-descriptions-item>
        <el-descriptions-item label="交易次数">{{ currentPartner.transactionCount }}次</el-descriptions-item>
        <el-descriptions-item label="信用等级">
          <el-tag :type="getCreditColor(currentPartner.creditLevel)">
            {{ currentPartner.creditLevel }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="最近交易">{{ currentPartner.lastTransaction }}</el-descriptions-item>
        <el-descriptions-item label="地址" :span="2">
          {{ currentPartner.address }}
        </el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">
          {{ currentPartner.remark || '无' }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { Search, Download } from '@element-plus/icons-vue'

const searchKey = ref('')
const partnerType = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(256)
const detailVisible = ref(false)
const currentPartner = ref({})
const rankingChartRef = ref(null)
const typeChartRef = ref(null)

const partners = ref([
  {
    id: 1,
    name: '上海XX贸易有限公司',
    type: '供应商',
    contact: '张经理',
    phone: '021-12345678',
    totalAmount: '5,680',
    transactionCount: 128,
    lastTransaction: '2024-01-15',
    creditLevel: 'AAA',
    address: '上海市浦东新区XX路XX号',
    remark: '长期合作供应商'
  },
  {
    id: 2,
    name: '北京YY科技股份公司',
    type: '客户',
    contact: '李总',
    phone: '010-87654321',
    totalAmount: '4,520',
    transactionCount: 89,
    lastTransaction: '2024-01-14',
    creditLevel: 'AA',
    address: '北京市海淀区XX路XX号',
    remark: '重点客户'
  },
  {
    id: 3,
    name: '深圳ZZ供应链公司',
    type: '供应商',
    contact: '王经理',
    phone: '0755-98765432',
    totalAmount: '3,890',
    transactionCount: 156,
    lastTransaction: '2024-01-13',
    creditLevel: 'AAA',
    address: '深圳市南山区XX路XX号',
    remark: ''
  },
  {
    id: 4,
    name: '广州AA咨询服务公司',
    type: '服务商',
    contact: '赵主管',
    phone: '020-11223344',
    totalAmount: '1,250',
    transactionCount: 45,
    lastTransaction: '2024-01-12',
    creditLevel: 'A',
    address: '广州市天河区XX路XX号',
    remark: '咨询服务'
  }
])

const filteredPartners = computed(() => {
  let result = partners.value

  if (partnerType.value) {
    const typeMap = {
      supplier: '供应商',
      customer: '客户',
      service: '服务商'
    }
    result = result.filter((item) => item.type === typeMap[partnerType.value])
  }

  if (searchKey.value) {
    result = result.filter((item) =>
      item.name.toLowerCase().includes(searchKey.value.toLowerCase())
    )
  }

  return result
})

const getTypeColor = (type) => {
  const colorMap = {
    '供应商': 'primary',
    '客户': 'success',
    '服务商': 'warning'
  }
  return colorMap[type] || 'info'
}

const getCreditColor = (level) => {
  const colorMap = {
    'AAA': 'success',
    'AA': 'primary',
    'A': 'warning',
    'B': 'danger'
  }
  return colorMap[level] || 'info'
}

const handleExport = () => {
  ElMessage.success('正在导出数据...')
}

const handleViewDetail = (row) => {
  currentPartner.value = row
  detailVisible.value = true
}

const handleViewTransactions = (row) => {
  ElMessage.info(`查看 ${row.name} 的交易记录`)
}

const handleAnalyze = (row) => {
  ElMessage.info(`开始分析: ${row.name}`)
}

const initRankingChart = () => {
  if (!rankingChartRef.value) return

  const chart = echarts.init(rankingChartRef.value)
  const option = {
    title: {
      text: '客商交易额TOP10'
    },
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'value',
      name: '交易额(万元)'
    },
    yAxis: {
      type: 'category',
      data: ['客商10', '客商9', '客商8', '客商7', '客商6', '客商5', '客商4', '客商3', '客商2', '客商1']
    },
    series: [
      {
        name: '交易额',
        type: 'bar',
        data: [890, 1200, 1560, 2100, 2580, 3200, 3890, 4520, 5200, 5680],
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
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

const initTypeChart = () => {
  if (!typeChartRef.value) return

  const chart = echarts.init(typeChartRef.value)
  const option = {
    title: {
      text: '客商类型分布'
    },
    tooltip: {
      trigger: 'item',
      formatter: '{a} <br/>{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      left: 'left'
    },
    series: [
      {
        name: '客商类型',
        type: 'pie',
        radius: '60%',
        data: [
          { value: 128, name: '供应商', itemStyle: { color: '#409eff' } },
          { value: 89, name: '客户', itemStyle: { color: '#67c23a' } },
          { value: 39, name: '服务商', itemStyle: { color: '#e6a23c' } }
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
  chart.setOption(option)

  window.addEventListener('resize', () => {
    chart.resize()
  })
}

onMounted(() => {
  initRankingChart()
  initTypeChart()
})
</script>

<style scoped lang="scss">
.external-partner {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .pagination {
    margin-top: 20px;
    display: flex;
    justify-content: flex-end;
  }
}
</style>
