<template>
  <div class="report-query">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>报表查询</span>
          <el-button type="primary" @click="handleCreateReport">
            <el-icon><Plus /></el-icon>
            创建报表
          </el-button>
        </div>
      </template>

      <!-- 搜索区域 -->
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="报表名称">
          <el-input v-model="searchForm.name" placeholder="请输入报表名称" clearable />
        </el-form-item>
        <el-form-item label="报表类型">
          <el-select v-model="searchForm.type" placeholder="请选择" clearable>
            <el-option label="财务报表" value="财务报表" />
            <el-option label="业务报表" value="业务报表" />
            <el-option label="统计报表" value="统计报表" />
            <el-option label="分析报表" value="分析报表" />
            <el-option label="BI报表" value="BI报表" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 报表列表 -->
      <el-table :data="reports" stripe>
        <el-table-column prop="name" label="报表名称" width="200" />
        <el-table-column prop="type" label="报表类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getTypeColor(row.type)">{{ row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="报表描述" show-overflow-tooltip />
        <el-table-column prop="creator" label="创建人" width="120" />
        <el-table-column prop="updateTime" label="更新时间" width="180" />
        <el-table-column prop="schedule" label="定时任务" width="100">
          <template #default="{ row }">
            <el-tag :type="row.schedule ? 'success' : 'info'">
              {{ row.schedule ? '已配置' : '未配置' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="300">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleView(row)">
              查看
            </el-button>
            <el-button v-if="!row.isExternal" link type="primary" size="small" @click="handleRun(row)">
              运行
            </el-button>
            <el-button v-if="!row.isExternal" link type="primary" size="small" @click="handleEdit(row)">
              编辑
            </el-button>
            <el-button v-if="!row.isExternal" link type="success" size="small" @click="handleExport(row)">
              导出
            </el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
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

    <!-- 查看报表对话框 -->
    <el-dialog v-model="viewVisible" :title="currentReport.name" width="90%" fullscreen>
      <el-tabs v-model="activeTab">
        <!-- 内部报表的数据预览Tab -->
        <el-tab-pane label="数据预览" name="data" v-if="!currentReport.isExternal">
          <el-table :data="mockReportData" stripe border>
            <el-table-column prop="company" label="企业名称" width="200" />
            <el-table-column prop="revenue" label="营业收入(万元)" width="150" />
            <el-table-column prop="profit" label="净利润(万元)" width="150" />
            <el-table-column prop="assets" label="总资产(万元)" width="150" />
            <el-table-column prop="liabilities" label="总负债(万元)" width="150" />
            <el-table-column prop="ratio" label="资产负债率(%)" width="150" />
            <el-table-column prop="roe" label="净资产收益率(%)" width="150" />
            <el-table-column prop="period" label="报表期间" width="120" />
          </el-table>
        </el-tab-pane>

        <!-- 外部BI报表的iframe嵌入Tab -->
        <el-tab-pane label="BI报表" name="bi" v-if="currentReport.isExternal">
          <div class="bi-report-container">
            <div class="bi-toolbar">
              <el-alert
                type="info"
                :closable="false"
                show-icon
              >
                <template #title>
                  <span>如果下方报表显示"拒绝访问"，请点击右侧按钮在新窗口打开</span>
                </template>
              </el-alert>
              <el-button type="primary" @click="openInNewWindow">
                <el-icon><TopRight /></el-icon>
                新窗口打开
              </el-button>
            </div>

            <div class="iframe-wrapper" v-loading="iframeLoading">
              <iframe
                ref="biIframe"
                :src="currentReport.url"
                frameborder="0"
                allow="fullscreen; clipboard-write; encrypted-media; picture-in-picture"
                allowfullscreen
                sandbox="allow-same-origin allow-scripts allow-popups allow-forms allow-modals"
                @error="handleIframeError"
                @load="handleIframeLoad"
              ></iframe>
            </div>

            <div class="bi-fallback" v-if="showFallback">
              <el-result
                icon="error"
                title="报表加载失败"
                sub-title="BI服务器可能禁止了iframe嵌入，请使用上方按钮在新窗口打开报表"
              >
                <template #extra>
                  <el-button type="primary" @click="openInNewWindow">
                    在新窗口打开报表
                  </el-button>
                </template>
              </el-result>
            </div>
          </div>
        </el-tab-pane>

        <!-- 图表展示Tab（仅内部报表） -->
        <el-tab-pane label="图表展示" name="chart" v-if="!currentReport.isExternal">
          <div ref="chartRef" style="height: 500px"></div>
        </el-tab-pane>

        <!-- SQL预览Tab（仅内部报表） -->
        <el-tab-pane label="SQL预览" name="sql" v-if="!currentReport.isExternal">
          <el-input
            v-model="mockSQL"
            type="textarea"
            :rows="20"
            readonly
            style="font-family: monospace"
          />
        </el-tab-pane>
      </el-tabs>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { TopRight } from '@element-plus/icons-vue'
import * as echarts from 'echarts'

const searchForm = ref({
  name: '',
  type: ''
})

const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(28)

const reports = ref([
  {
    id: 1,
    name: '集团财务汇总表',
    type: '财务报表',
    description: '集团及各子公司主要财务指标汇总',
    creator: '张三',
    updateTime: '2024-01-15 10:30:00',
    schedule: true
  },
  {
    id: 2,
    name: '关联交易明细表',
    type: '业务报表',
    description: '集团内部关联交易明细统计',
    creator: '李四',
    updateTime: '2024-01-14 15:20:00',
    schedule: true
  },
  {
    id: 3,
    name: '资金流向统计表',
    type: '分析报表',
    description: '集团资金流入流出统计分析',
    creator: '王五',
    updateTime: '2024-01-13 09:45:00',
    schedule: false
  },
  {
    id: 4,
    name: '债务风险分析表',
    type: '分析报表',
    description: '各成员企业债务风险评估',
    creator: '赵六',
    updateTime: '2024-01-12 14:10:00',
    schedule: true
  },
  {
    id: 999,
    name: 'BI风险分析仪表板',
    type: 'BI报表',
    description: '来自BI工具的风险分析仪表板，支持多维度交互分析',
    source: 'BI工具',
    url: 'https://bi.gientechai.com/shareChart/#/shareChart/1fbfe5d2c333496495750bf2a1fc7fac?type=NONE',
    creator: 'BI系统',
    updateTime: '2024-12-20 10:00:00',
    schedule: false,
    isExternal: true
  }
])

const viewVisible = ref(false)
const activeTab = ref('data')
const currentReport = ref({})
const chartRef = ref(null)
const biIframe = ref(null)
const iframeLoading = ref(true)
const showFallback = ref(false)

const mockReportData = ref([
  {
    company: 'XX集团有限公司',
    revenue: '125,600',
    profit: '8,920',
    assets: '256,800',
    liabilities: '178,500',
    ratio: '69.5',
    roe: '12.5',
    period: '2024Q1'
  },
  {
    company: 'YY科技子公司',
    revenue: '45,200',
    profit: '3,560',
    assets: '78,900',
    liabilities: '45,600',
    ratio: '57.8',
    roe: '15.2',
    period: '2024Q1'
  },
  {
    company: 'ZZ实业分公司',
    revenue: '32,800',
    profit: '2,140',
    assets: '56,700',
    liabilities: '38,900',
    ratio: '68.6',
    roe: '11.8',
    period: '2024Q1'
  }
])

const mockSQL = ref(`SELECT
  company_name AS 企业名称,
  revenue AS 营业收入,
  profit AS 净利润,
  total_assets AS 总资产,
  total_liabilities AS 总负债,
  debt_ratio AS 资产负债率,
  roe AS 净资产收益率,
  report_period AS 报表期间
FROM fin_summary_report
WHERE report_period = '2024Q1'
ORDER BY revenue DESC`)

const getTypeColor = (type) => {
  const colorMap = {
    '财务报表': 'primary',
    '业务报表': 'success',
    '统计报表': 'warning',
    '分析报表': 'danger',
    'BI报表': 'purple'
  }
  return colorMap[type] || 'info'
}

const handleSearch = () => {
  ElMessage.success('查询成功')
}

const handleReset = () => {
  searchForm.value = {
    name: '',
    type: ''
  }
}

const handleCreateReport = () => {
  ElMessage.info('跳转到报表设计器')
}

const handleView = (row) => {
  currentReport.value = row
  showFallback.value = false
  iframeLoading.value = true

  if (row.isExternal) {
    // 外部BI报表，使用iframe嵌入
    activeTab.value = 'bi'

    // 设置超时检测，如果iframe无法加载则显示fallback
    nextTick(() => {
      setTimeout(() => {
        if (iframeLoading.value) {
          console.warn('BI报表加载超时，可能被服务器拒绝')
          showFallback.value = true
          iframeLoading.value = false
          ElMessage.warning({
            message: 'BI报表加载超时，服务器可能禁止了iframe嵌入。请使用"新窗口打开"按钮查看报表。',
            duration: 5000
          })
        }
      }, 5000) // 5秒超时
    })
  } else {
    // 内部报表，显示数据预览
    activeTab.value = 'data'
  }

  viewVisible.value = true

  if (!row.isExternal) {
    setTimeout(() => {
      initChart()
    }, 100)
  }
}

const handleIframeLoad = () => {
  iframeLoading.value = false
  console.log('BI报表加载成功')
}

const handleIframeError = () => {
  iframeLoading.value = false
  showFallback.value = true
  ElMessage.error({
    message: 'BI报表加载失败，服务器禁止了iframe嵌入。请使用"新窗口打开"按钮查看报表。',
    duration: 5000
  })
}

const openInNewWindow = () => {
  if (currentReport.value && currentReport.value.url) {
    window.open(currentReport.value.url, '_blank')
    ElMessage.success('已在新窗口打开BI报表')
  }
}

const handleRun = (row) => {
  ElMessage.success(`正在运行报表: ${row.name}`)
}

const handleEdit = (row) => {
  ElMessage.info(`编辑报表: ${row.name}`)
}

const handleExport = (row) => {
  ElMessage.success(`正在导出报表: ${row.name}`)
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除报表"${row.name}"吗?`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = reports.value.findIndex((item) => item.id === row.id)
    reports.value.splice(index, 1)
    ElMessage.success('删除成功')
  })
}

const initChart = () => {
  if (!chartRef.value) return

  const chart = echarts.init(chartRef.value)
  const option = {
    title: {
      text: '财务指标对比'
    },
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['营业收入', '净利润', '总资产']
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: ['XX集团', 'YY科技', 'ZZ实业']
    },
    yAxis: {
      type: 'value',
      name: '金额(万元)'
    },
    series: [
      {
        name: '营业收入',
        type: 'bar',
        data: [125600, 45200, 32800],
        itemStyle: { color: '#409eff' }
      },
      {
        name: '净利润',
        type: 'bar',
        data: [8920, 3560, 2140],
        itemStyle: { color: '#67c23a' }
      },
      {
        name: '总资产',
        type: 'bar',
        data: [256800, 78900, 56700],
        itemStyle: { color: '#e6a23c' }
      }
    ]
  }
  chart.setOption(option)

  window.addEventListener('resize', () => {
    chart.resize()
  })
}

onMounted(() => {
  // 初始化
})
</script>

<style scoped lang="scss">
.report-query {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .search-form {
    margin-bottom: 20px;
  }

  .pagination {
    margin-top: 20px;
    display: flex;
    justify-content: flex-end;
  }

  .bi-report-container {
    width: 100%;
    height: calc(100vh - 300px);
    background: #f5f7fa;
    display: flex;
    flex-direction: column;

    .bi-toolbar {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 12px 16px;
      background: #fff;
      border-radius: 4px;
      margin-bottom: 16px;
      gap: 12px;

      .el-alert {
        flex: 1;
      }
    }

    .iframe-wrapper {
      flex: 1;
      position: relative;
      background: #fff;
      border-radius: 4px;
      overflow: hidden;

      iframe {
        width: 100%;
        height: 100%;
        border: none;
        display: block;
      }
    }

    .bi-fallback {
      padding: 40px 20px;

      .el-result {
        padding: 20px;
      }
    }
  }
}
</style>
