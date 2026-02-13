<template>
  <div class="policy-query">
    <el-card shadow="hover" class="header-card">
      <div class="card-header">
        <div class="title-section">
          <h2>政策法规查询</h2>
          <p class="subtitle">查询监管政策、公司制度和金融利率政策</p>
        </div>
      </div>
    </el-card>

    <el-card shadow="hover" class="search-card">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="全部" name="all">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索政策法规关键词"
            size="large"
            clearable
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
            <template #append>
              <el-button type="primary" @click="handleSearch">搜索</el-button>
            </template>
          </el-input>
        </el-tab-pane>
        <el-tab-pane label="监管政策" name="regulation">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索监管政策"
            size="large"
            clearable
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
            <template #append>
              <el-button type="primary" @click="handleSearch">搜索</el-button>
            </template>
          </el-input>
        </el-tab-pane>
        <el-tab-pane label="公司制度" name="company">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索公司制度"
            size="large"
            clearable
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
            <template #append>
              <el-button type="primary" @click="handleSearch">搜索</el-button>
            </template>
          </el-input>
        </el-tab-pane>
        <el-tab-pane label="财经信息" name="finance">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索财经信息"
            size="large"
            clearable
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
            <template #append>
              <el-button type="primary" @click="handleSearch">搜索</el-button>
            </template>
          </el-input>
        </el-tab-pane>
        <el-tab-pane label="金融利率" name="rate">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索利率政策"
            size="large"
            clearable
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
            <template #append>
              <el-button type="primary" @click="handleSearch">搜索</el-button>
            </template>
          </el-input>
        </el-tab-pane>
      </el-tabs>

      <el-divider />

      <el-row :gutter="20" class="filter-row">
        <el-col :span="6">
          <el-select v-model="filterForm.year" placeholder="发布年份" clearable style="width: 100%">
            <el-option label="2024年" value="2024" />
            <el-option label="2023年" value="2023" />
            <el-option label="2022年" value="2022" />
            <el-option label="2021年" value="2021" />
          </el-select>
        </el-col>
        <el-col :span="6">
          <el-select v-model="filterForm.department" placeholder="发布部门" clearable style="width: 100%">
            <el-option label="人民银行" value="pbc" />
            <el-option label="银保监会" value="cbirc" />
            <el-option label="证监会" value="csrc" />
            <el-option label="财政部" value="mof" />
          </el-select>
        </el-col>
        <el-col :span="6">
          <el-select v-model="filterForm.category" placeholder="法规分类" clearable style="width: 100%">
            <el-option label="综合类" value="comprehensive" />
            <el-option label="资本管理" value="capital" />
            <el-option label="风险管理" value="risk" />
            <el-option label="合规管理" value="compliance" />
          </el-select>
        </el-col>
        <el-col :span="6">
          <el-button type="primary" @click="handleFilter" style="width: 100%">应用筛选</el-button>
        </el-col>
      </el-row>
    </el-card>

    <!-- 金融利率历史数据图表 -->
    <el-card shadow="hover" class="rate-chart-card" style="margin-top: 20px;">
      <template #header>
        <div class="card-header">
          <span>金融利率历史数据</span>
          <el-radio-group v-model="ratePeriod" size="small">
            <el-radio-button label="1y">近1年</el-radio-button>
            <el-radio-button label="3y">近3年</el-radio-button>
            <el-radio-button label="5y">近5年</el-radio-button>
          </el-radio-group>
        </div>
      </template>

      <el-tabs v-model="activeRateTab">
        <el-tab-pane label="LPR" name="lpr">
          <div ref="lprChartRef" class="chart-container"></div>
        </el-tab-pane>
        <el-tab-pane label="国债收益率" name="bond">
          <div ref="bondChartRef" class="chart-container"></div>
        </el-tab-pane>
        <el-tab-pane label="同业存单利率" name="cd">
          <div ref="cdChartRef" class="chart-container"></div>
        </el-tab-pane>
        <el-tab-pane label="央行政策利率" name="policy">
          <div ref="policyChartRef" class="chart-container"></div>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <el-row :gutter="20" class="quick-access-row">
      <el-col :xs="24" :sm="12" :md="6" v-for="category in categories" :key="category.id">
        <el-card class="category-card" shadow="hover" @click="goToCategory(category.path)">
          <div class="category-icon" :style="{ background: category.color }">
            <el-icon :size="32" color="#fff">
              <component :is="category.icon" />
            </el-icon>
          </div>
          <div class="category-info">
            <h4>{{ category.name }}</h4>
            <p>{{ category.count }}条法规</p>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="result-card">
      <template #header>
        <div class="card-header">
          <span>查询结果（共{{ searchResults.length }}条）</span>
          <el-radio-group v-model="viewMode" size="small">
            <el-radio-button label="list">列表视图</el-radio-button>
            <el-radio-button label="card">卡片视图</el-radio-button>
          </el-radio-group>
        </div>
      </template>

      <div v-if="viewMode === 'list'" class="list-view">
        <el-table :data="searchResults" stripe>
          <el-table-column prop="title" label="法规标题" show-overflow-tooltip />
          <el-table-column prop="department" label="发布部门" width="150" />
          <el-table-column prop="publishDate" label="发布日期" width="120" />
          <el-table-column prop="category" label="分类" width="120">
            <template #default="{ row }">
              <el-tag size="small">{{ row.category }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="effectiveDate" label="生效日期" width="120" />
          <el-table-column label="操作" width="180">
            <template #default="{ row }">
              <el-button link type="primary" size="small" @click="viewDetail(row)">查看详情</el-button>
              <el-button link size="small" @click="downloadFile(row)">下载</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <div v-else class="card-view">
        <el-row :gutter="20">
          <el-col :xs="24" :sm="12" :md="8" v-for="item in searchResults" :key="item.id">
            <el-card class="policy-card" shadow="hover">
              <div class="policy-header">
                <el-tag :type="getCategoryTagType(item.categoryType)" size="small">
                  {{ item.category }}
                </el-tag>
                <span class="policy-date">{{ item.publishDate }}</span>
              </div>
              <h4 class="policy-title">{{ item.title }}</h4>
              <p class="policy-dept">发布部门：{{ item.department }}</p>
              <p class="policy-effective">生效日期：{{ item.effectiveDate }}</p>
              <div class="policy-actions">
                <el-button type="primary" size="small" @click="viewDetail(item)">查看详情</el-button>
                <el-button size="small" @click="downloadFile(item)">下载</el-button>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>

      <el-pagination
        v-model:current-page="pagination.currentPage"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Document, FolderOpened, Coin, TrendCharts } from '@element-plus/icons-vue'
import * as echarts from 'echarts'

const activeTab = ref('all')
const searchKeyword = ref('')
const viewMode = ref('list')
const activeRateTab = ref('lpr')
const ratePeriod = ref('1y')

const filterForm = reactive({
  year: '',
  department: '',
  category: ''
})

const pagination = reactive({
  currentPage: 1,
  pageSize: 20,
  total: 0
})

const categories = ref([
  { id: 1, name: '监管政策', count: 156, icon: 'Document', color: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)', path: '/regulation' },
  { id: 2, name: '公司制度', count: 89, icon: 'FolderOpened', color: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)', path: '/company' },
  { id: 3, name: '财经信息', count: 234, icon: 'TrendCharts', color: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)', path: '/finance' },
  { id: 4, name: '金融利率', count: 45, icon: 'Coin', color: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)', path: '/rate' }
])

const searchResults = ref([
  {
    id: 1,
    title: '商业银行资本管理办法（2024年修订）',
    department: '国家金融监督管理总局',
    publishDate: '2024-01-01',
    category: '资本管理',
    categoryType: 'capital',
    effectiveDate: '2024-03-01'
  },
  {
    id: 2,
    title: '商业银行流动性风险管理办法',
    department: '人民银行',
    publishDate: '2023-12-15',
    category: '风险管理',
    categoryType: 'risk',
    effectiveDate: '2024-01-01'
  },
  {
    id: 3,
    title: '银行业金融机构合规管理办法',
    department: '国家金融监督管理总局',
    publishDate: '2023-11-20',
    category: '合规管理',
    categoryType: 'compliance',
    effectiveDate: '2024-01-01'
  },
  {
    id: 4,
    title: '关于调整金融机构贷款利率政策的通知',
    department: '人民银行',
    publishDate: '2024-01-10',
    category: '利率政策',
    categoryType: 'rate',
    effectiveDate: '2024-01-20'
  },
  {
    id: 5,
    title: '集团公司风险管理制度（2024版）',
    department: '集团风险管理部',
    publishDate: '2024-01-05',
    category: '公司制度',
    categoryType: 'company',
    effectiveDate: '2024-02-01'
  }
])

pagination.total = searchResults.value.length

const getCategoryTagType = (type) => {
  const map = {
    capital: 'danger',
    risk: 'warning',
    compliance: 'success',
    rate: 'primary',
    company: 'info'
  }
  return map[type] || 'info'
}

const handleSearch = () => {
  ElMessage.success('搜索成功')
}

const handleFilter = () => {
  ElMessage.success('筛选已应用')
}

const goToCategory = (path) => {
  ElMessage.info(`跳转到${path}`)
}

const viewDetail = (item) => {
  ElMessage.info(`查看法规详情：${item.title}`)
}

const downloadFile = (item) => {
  ElMessage.success(`开始下载：${item.title}`)
}

// 图表引用
const lprChartRef = ref()
const bondChartRef = ref()
const cdChartRef = ref()
const policyChartRef = ref()

let lprChart = null
let bondChart = null
let cdChart = null
let policyChart = null

// 初始化LPR图表
const initLprChart = () => {
  if (!lprChartRef.value) return
  lprChart = echarts.init(lprChartRef.value)
  const option = {
    tooltip: { trigger: 'axis' },
    legend: { top: 'top' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: ['2019', '2020', '2021', '2022', '2023', '2024']
    },
    yAxis: { type: 'value', name: '%' },
    series: [
      {
        name: '1年期LPR',
        type: 'line',
        smooth: true,
        data: [4.31, 4.15, 3.85, 3.70, 3.45, 3.45],
        itemStyle: { color: '#5470c6' }
      },
      {
        name: '5年期以上LPR',
        type: 'line',
        smooth: true,
        data: [4.85, 4.65, 4.35, 4.30, 3.95, 3.95],
        itemStyle: { color: '#91cc75' }
      }
    ]
  }
  lprChart.setOption(option)
}

// 初始化国债收益率图表
const initBondChart = () => {
  if (!bondChartRef.value) return
  bondChart = echarts.init(bondChartRef.value)
  const option = {
    tooltip: { trigger: 'axis' },
    legend: { top: 'top' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: ['2019', '2020', '2021', '2022', '2023', '2024']
    },
    yAxis: { type: 'value', name: '%' },
    series: [
      {
        name: '1年期国债收益率',
        type: 'line',
        smooth: true,
        data: [2.64, 2.56, 2.35, 2.12, 2.10, 2.05],
        itemStyle: { color: '#5470c6' }
      },
      {
        name: '10年期国债收益率',
        type: 'line',
        smooth: true,
        data: [3.24, 3.12, 2.89, 2.78, 2.72, 2.65],
        itemStyle: { color: '#fac858' }
      }
    ]
  }
  bondChart.setOption(option)
}

// 初始化同业存单利率图表
const initCDChart = () => {
  if (!cdChartRef.value) return
  cdChart = echarts.init(cdChartRef.value)
  const option = {
    tooltip: { trigger: 'axis' },
    legend: { top: 'top' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: ['2019', '2020', '2021', '2022', '2023', '2024']
    },
    yAxis: { type: 'value', name: '%' },
    series: [
      {
        name: '1年期同业存单利率',
        type: 'line',
        smooth: true,
        data: [3.25, 3.15, 2.85, 2.55, 2.45, 2.35],
        itemStyle: { color: '#ee6666' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(238, 102, 102, 0.3)' },
            { offset: 1, color: 'rgba(238, 102, 102, 0.05)' }
          ])
        }
      }
    ]
  }
  cdChart.setOption(option)
}

// 初始化央行政策利率图表
const initPolicyChart = () => {
  if (!policyChartRef.value) return
  policyChart = echarts.init(policyChartRef.value)
  const option = {
    tooltip: { trigger: 'axis' },
    legend: { top: 'top' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: ['2019', '2020', '2021', '2022', '2023', '2024']
    },
    yAxis: { type: 'value', name: '%' },
    series: [
      {
        name: '7天逆回购利率',
        type: 'line',
        step: 'end',
        data: [2.55, 2.40, 2.20, 2.10, 1.90, 1.80],
        itemStyle: { color: '#73c0de' }
      },
      {
        name: 'MLF利率',
        type: 'line',
        step: 'end',
        data: [3.30, 3.15, 2.95, 2.85, 2.65, 2.50],
        itemStyle: { color: '#3ba272' }
      }
    ]
  }
  policyChart.setOption(option)
}

// 响应式处理
const handleResize = () => {
  lprChart?.resize()
  bondChart?.resize()
  cdChart?.resize()
  policyChart?.resize()
}

onMounted(() => {
  nextTick(() => {
    initLprChart()
    initBondChart()
    initCDChart()
    initPolicyChart()
  })
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  lprChart?.dispose()
  bondChart?.dispose()
  cdChart?.dispose()
  policyChart?.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped lang="scss">
.policy-query {
  .header-card {
    margin-bottom: 20px;
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      .title-section h2 { margin: 0 0 8px 0; font-size: 20px; font-weight: 600; color: #333; }
      .subtitle { margin: 0; font-size: 13px; color: #999; }
    }
  }

  .search-card { margin-bottom: 20px; }
  .rate-chart-card { margin-bottom: 20px; }
  .rate-chart-card .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .filter-row {
    margin-top: 20px;
  }

  .quick-access-row {
    margin-bottom: 20px;
  }

  .category-card {
    cursor: pointer;
    transition: all 0.3s;
    margin-bottom: 20px;
    display: flex;
    align-items: center;
    gap: 16px;

    &:hover {
      transform: translateY(-5px);
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
    }

    .category-icon {
      width: 60px;
      height: 60px;
      border-radius: 12px;
      display: flex;
      align-items: center;
      justify-content: center;
      flex-shrink: 0;
    }

    .category-info {
      h4 {
        margin: 0 0 8px 0;
        font-size: 16px;
        color: #333;
      }

      p {
        margin: 0;
        font-size: 13px;
        color: #999;
      }
    }
  }

  .result-card {
    margin-bottom: 20px;
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
  }

  .card-view {
    .policy-card {
      margin-bottom: 20px;
      transition: all 0.3s;

      &:hover {
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
      }

      .policy-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 12px;

        .policy-date {
          font-size: 12px;
          color: #999;
        }
      }

      .policy-title {
        margin: 0 0 12px 0;
        font-size: 14px;
        color: #333;
        line-height: 1.5;
        min-height: 42px;
        display: -webkit-box;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical;
        overflow: hidden;
      }

      .policy-dept,
      .policy-effective {
        margin: 0 0 8px 0;
        font-size: 12px;
        color: #666;
      }

      .policy-actions {
        display: flex;
        gap: 8px;
        margin-top: 12px;
      }
    }
  }

  .chart-container {
    width: 100%;
    height: 400px;
  }
}

@media (max-width: 768px) {
  .policy-query {
    .category-card {
      .category-icon {
        width: 50px;
        height: 50px;
      }
    }
  }
}
</style>
