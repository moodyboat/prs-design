<template>
  <div class="financial-analysis">
    <!-- 页面头部 -->
    <el-card shadow="hover" class="header-card">
      <div class="card-header">
        <div class="title-section">
          <h2>财务风险分析</h2>
          <p class="subtitle">使用组件库构建的动态财务分析页面</p>
        </div>
        <div class="action-section">
          <el-button @click="openComponentLibrary">
            <el-icon><Grid /></el-icon>
            组件库
          </el-button>
          <el-button @click="saveAsTemplate">
            <el-icon><Collection /></el-icon>
            保存为模板
          </el-button>
          <el-button type="primary" @click="refreshData">
            <el-icon><Refresh /></el-icon>
            刷新数据
          </el-button>
        </div>
      </div>
    </el-card>

    <!-- 筛选条件 -->
    <el-card shadow="hover" class="filter-card">
      <el-form :inline="true" :model="filterForm">
        <el-form-item label="选择企业">
          <el-select v-model="filterForm.companyId" placeholder="请选择企业" style="width: 250px">
            <el-option
              v-for="company in companies"
              :key="company.id"
              :label="company.name"
              :value="company.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="时间区间">
          <el-date-picker
            v-model="filterForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 300px"
          />
        </el-form-item>
        <el-form-item label="对比周期">
          <el-select v-model="filterForm.comparePeriod" placeholder="请选择" style="width: 150px">
            <el-option label="同比" value="yoy" />
            <el-option label="环比" value="mom" />
            <el-option label="不对比" value="none" />
          </el-select>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 从组件库添加的组件布局 - 2x3网格 -->
    <el-row :gutter="20" class="component-grid">
      <!-- 组件1：财务趋势分析 -->
      <el-col :xs="24" :sm="24" :md="12" :lg="12">
        <el-card shadow="hover" class="chart-container-card">
          <template #header>
            <div class="chart-card-header">
              <span>财务趋势分析</span>
              <div class="header-actions">
                <el-button link size="small" @click="refreshComponent(1)">
                  <el-icon><Refresh /></el-icon>
                </el-button>
                <el-dropdown @command="(cmd) => handleComponentAction(cmd, 1)">
                  <el-button link size="small">
                    <el-icon><MoreFilled /></el-icon>
                  </el-button>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item command="config">配置</el-dropdown-item>
                      <el-dropdown-item command="replace">替换</el-dropdown-item>
                      <el-dropdown-item command="remove">移除</el-dropdown-item>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
              </div>
            </div>
          </template>
          <div :ref="el => setChartRef(el, 1)" style="height: 350px"></div>
        </el-card>
      </el-col>

      <!-- 组件2：收入构成分析 -->
      <el-col :xs="24" :sm="24" :md="12" :lg="12">
        <el-card shadow="hover" class="chart-container-card">
          <template #header>
            <div class="chart-card-header">
              <span>收入构成分析</span>
              <div class="header-actions">
                <el-button link size="small" @click="refreshComponent(2)">
                  <el-icon><Refresh /></el-icon>
                </el-button>
                <el-dropdown @command="(cmd) => handleComponentAction(cmd, 2)">
                  <el-button link size="small">
                    <el-icon><MoreFilled /></el-icon>
                  </el-button>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item command="config">配置</el-dropdown-item>
                      <el-dropdown-item command="replace">替换</el-dropdown-item>
                      <el-dropdown-item command="remove">移除</el-dropdown-item>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
              </div>
            </div>
          </template>
          <div :ref="el => setChartRef(el, 2)" style="height: 350px"></div>
        </el-card>
      </el-col>

      <!-- 组件3：风险等级仪表盘 -->
      <el-col :xs="24" :sm="24" :md="12" :lg="12">
        <el-card shadow="hover" class="chart-container-card">
          <template #header>
            <div class="chart-card-header">
              <span>风险等级仪表盘</span>
              <div class="header-actions">
                <el-button link size="small" @click="refreshComponent(3)">
                  <el-icon><Refresh /></el-icon>
                </el-button>
                <el-dropdown @command="(cmd) => handleComponentAction(cmd, 3)">
                  <el-button link size="small">
                    <el-icon><MoreFilled /></el-icon>
                  </el-button>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item command="config">配置</el-dropdown-item>
                      <el-dropdown-item command="replace">替换</el-dropdown-item>
                      <el-dropdown-item command="remove">移除</el-dropdown-item>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
              </div>
            </div>
          </template>
          <div :ref="el => setChartRef(el, 3)" style="height: 350px"></div>
        </el-card>
      </el-col>

      <!-- 组件4：资金流量对比 -->
      <el-col :xs="24" :sm="24" :md="12" :lg="12">
        <el-card shadow="hover" class="chart-container-card">
          <template #header>
            <div class="chart-card-header">
              <span>资金流量对比</span>
              <div class="header-actions">
                <el-button link size="small" @click="refreshComponent(4)">
                  <el-icon><Refresh /></el-icon>
                </el-button>
                <el-dropdown @command="(cmd) => handleComponentAction(cmd, 4)">
                  <el-button link size="small">
                    <el-icon><MoreFilled /></el-icon>
                  </el-button>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item command="config">配置</el-dropdown-item>
                      <el-dropdown-item command="replace">替换</el-dropdown-item>
                      <el-dropdown-item command="remove">移除</el-dropdown-item>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
              </div>
            </div>
          </template>
          <div :ref="el => setChartRef(el, 4)" style="height: 350px"></div>
        </el-card>
      </el-col>

      <!-- 组件5：关联交易雷达 -->
      <el-col :xs="24" :sm="24" :md="12" :lg="12">
        <el-card shadow="hover" class="chart-container-card">
          <template #header>
            <div class="chart-card-header">
              <span>关联交易雷达</span>
              <div class="header-actions">
                <el-button link size="small" @click="refreshComponent(5)">
                  <el-icon><Refresh /></el-icon>
                </el-button>
                <el-dropdown @command="(cmd) => handleComponentAction(cmd, 5)">
                  <el-button link size="small">
                    <el-icon><MoreFilled /></el-icon>
                  </el-button>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item command="config">配置</el-dropdown-item>
                      <el-dropdown-item command="replace">替换</el-dropdown-item>
                      <el-dropdown-item command="remove">移除</el-dropdown-item>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
              </div>
            </div>
          </template>
          <div :ref="el => setChartRef(el, 5)" style="height: 350px"></div>
        </el-card>
      </el-col>

      <!-- 组件6：合规评分趋势 -->
      <el-col :xs="24" :sm="24" :md="12" :lg="12">
        <el-card shadow="hover" class="chart-container-card">
          <template #header>
            <div class="chart-card-header">
              <span>合规评分趋势</span>
              <div class="header-actions">
                <el-button link size="small" @click="refreshComponent(6)">
                  <el-icon><Refresh /></el-icon>
                </el-button>
                <el-dropdown @command="(cmd) => handleComponentAction(cmd, 6)">
                  <el-button link size="small">
                    <el-icon><MoreFilled /></el-icon>
                  </el-button>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item command="config">配置</el-dropdown-item>
                      <el-dropdown-item command="replace">替换</el-dropdown-item>
                      <el-dropdown-item command="remove">移除</el-dropdown-item>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
              </div>
            </div>
          </template>
          <div :ref="el => setChartRef(el, 6)" style="height: 350px"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 组件库对话框 -->
    <el-dialog
      v-model="componentLibraryVisible"
      title="从组件库选择"
      width="1200px"
      :close-on-click-modal="false"
    >
      <div class="component-library">
        <el-alert
          title="选择要添加的组件"
          type="info"
          :closable="false"
          style="margin-bottom: 20px"
        >
          从组件库中选择组件添加到当前页面
        </el-alert>

        <el-row :gutter="20">
          <el-col v-for="component in availableComponents" :key="component.id" :span="6">
            <el-card
              shadow="hover"
              :class="['component-item', { 'is-selected': isComponentSelected(component.id) }]"
              @click="toggleComponentSelection(component)"
            >
              <div class="component-preview">
                <el-icon :size="32" :color="component.color">
                  <component :is="getChartIcon(component.type)" />
                </el-icon>
              </div>
              <div class="component-info">
                <h4>{{ component.name }}</h4>
                <p class="component-type">{{ getChartTypeName(component.type) }}</p>
              </div>
              <el-checkbox
                v-model="selectedComponents"
                :label="component.id"
                class="component-checkbox"
              >
                选择
              </el-checkbox>
            </el-card>
          </el-col>
        </el-row>
      </div>
      <template #footer>
        <el-button @click="componentLibraryVisible = false">取消</el-button>
        <el-button type="primary" @click="addSelectedComponents">
          添加选中的组件 ({{ selectedComponents.length }})
        </el-button>
      </template>
    </el-dialog>

    <!-- 组件配置对话框 -->
    <el-dialog
      v-model="configDialogVisible"
      title="组件配置"
      width="600px"
    >
      <el-form v-if="currentConfigComponent" label-width="120px">
        <el-form-item label="组件名称">
          <el-input v-model="currentConfigComponent.name" disabled />
        </el-form-item>
        <el-form-item label="数据参数">
          <el-input
            v-model="componentDataParams"
            type="textarea"
            :rows="8"
            placeholder="请输入JSON格式的数据参数"
          />
        </el-form-item>
        <el-form-item label="刷新间隔">
          <el-input-number v-model="currentConfigComponent.refreshInterval" :min="0" :max="3600" />
          <span style="margin-left: 8px">秒</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="configDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="applyComponentConfig">应用配置</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts'
import {
  Grid, Collection, Refresh, MoreFilled,
  Histogram, TrendCharts, PieChart, Compass, Odometer,
  Filter, Connection
} from '@element-plus/icons-vue'

// 图表引用
const chartInstances = reactive(new Map())
const setChartRef = (el, id) => {
  if (el) {
    chartInstances.set(id, el)
  } else {
    chartInstances.delete(id)
  }
}

// 筛选表单
const filterForm = reactive({
  companyId: 1,
  dateRange: [],
  comparePeriod: 'yoy'
})

// 企业列表
const companies = ref([
  { id: 1, name: '某集团A子公司' },
  { id: 2, name: '某集团B子公司' },
  { id: 3, name: '某集团C分公司' }
])

// 组件库对话框
const componentLibraryVisible = ref(false)
const configDialogVisible = ref(false)
const selectedComponents = ref([])
const currentConfigComponent = ref(null)
const componentDataParams = ref('')

// 可用组件列表（模拟从组件库获取）
const availableComponents = ref([
  {
    id: 1,
    name: '财务趋势分析',
    type: 'line',
    color: '#409EFF',
    config: {
      title: '财务趋势分析',
      xAxis: ['1月', '2月', '3月', '4月', '5月', '6月'],
      series: [
        { name: '月日均余额', data: [120, 132, 101, 134, 90, 130] },
        { name: '月末余额', data: [220, 182, 191, 234, 290, 330] }
      ]
    }
  },
  {
    id: 2,
    name: '收入构成分析',
    type: 'pie',
    color: '#67C23A',
    config: {
      title: '收入构成',
      series: [
        { name: '利息收入', value: 45 },
        { name: '中间业务收入', value: 25 },
        { name: '投资收益', value: 20 },
        { name: '其他收入', value: 10 }
      ]
    }
  },
  {
    id: 3,
    name: '风险等级仪表盘',
    type: 'gauge',
    color: '#F56C6C',
    config: {
      title: '风险等级',
      value: 75,
      max: 100
    }
  },
  {
    id: 4,
    name: '资金流量对比',
    type: 'bar',
    color: '#E6A23C',
    config: {
      title: '资金流量对比',
      xAxis: ['1月', '2月', '3月', '4月', '5月', '6月'],
      series: [
        { name: '流入', data: [320, 332, 301, 334, 390, 330] },
        { name: '流出', data: [220, 182, 291, 234, 290, 330] }
      ]
    }
  },
  {
    id: 5,
    name: '关联交易雷达',
    type: 'radar',
    color: '#909399',
    config: {
      title: '关联交易评估',
      indicator: ['交易规模', '交易频次', '关联度', '合规性', '风险敞口'],
      series: [
        { name: '当前企业', data: [80, 70, 90, 85, 75] },
        { name: '行业平均', data: [60, 60, 70, 80, 60] }
      ]
    }
  },
  {
    id: 6,
    name: '合规评分趋势',
    type: 'line',
    color: '#F56C6C',
    config: {
      title: '合规评分趋势',
      xAxis: ['1月', '2月', '3月', '4月', '5月', '6月'],
      series: [
        { name: '合规评分', data: [85, 88, 86, 90, 92, 95] }
      ]
    }
  }
])

// 当前页面使用的组件
const pageComponents = ref([
  { id: 1, componentId: 1, refreshInterval: 0 },
  { id: 2, componentId: 2, refreshInterval: 0 },
  { id: 3, componentId: 3, refreshInterval: 0 },
  { id: 4, componentId: 4, refreshInterval: 0 },
  { id: 5, componentId: 5, refreshInterval: 0 },
  { id: 6, componentId: 6, refreshInterval: 0 }
])

// 获取图表类型名称
const getChartTypeName = (type) => {
  const typeMap = {
    bar: '柱状图',
    line: '折线图',
    pie: '饼图',
    radar: '雷达图',
    gauge: '仪表盘',
    funnel: '漏斗图',
    heatmap: '热力图'
  }
  return typeMap[type] || type
}

// 获取图表图标
const getChartIcon = (type) => {
  const iconMap = {
    bar: Histogram,
    line: TrendCharts,
    pie: PieChart,
    radar: Compass,
    gauge: Odometer,
    funnel: Filter,
    heatmap: Connection
  }
  return iconMap[type] || TrendCharts
}

// 生成图表配置
const generateChartOption = (component) => {
  const config = component.config
  let option = {}

  switch (component.type) {
    case 'bar':
    case 'line':
      option = {
        tooltip: {
          trigger: 'axis',
          axisPointer: { type: 'shadow' }
        },
        legend: { top: 'top' },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          data: config.xAxis
        },
        yAxis: {
          type: 'value'
        },
        series: config.series?.map(s => ({
          name: s.name,
          type: component.type,
          data: s.data,
          smooth: true
        })) || []
      }
      break

    case 'pie':
      option = {
        tooltip: { trigger: 'item' },
        legend: { top: 'top' },
        series: [{
          type: 'pie',
          radius: '50%',
          data: config.series,
          emphasis: {
            itemStyle: {
              shadowBlur: 10,
              shadowOffsetX: 0,
              shadowColor: 'rgba(0, 0, 0, 0.5)'
            }
          }
        }]
      }
      break

    case 'gauge':
      option = {
        series: [{
          type: 'gauge',
          startAngle: 180,
          endAngle: 0,
          min: 0,
          max: config.max || 100,
          splitNumber: 10,
          axisLine: {
            lineStyle: {
              width: 20,
              color: [[0.3, '#67e0e3'], [0.7, '#37a2da'], [1, '#fd666d']]
            }
          },
          pointer: { itemStyle: { color: 'auto' } },
          axisTick: { distance: -20, length: 5 },
          splitLine: { distance: -20, length: 20 },
          axisLabel: { distance: -40, color: '#999', fontSize: 12 },
          detail: {
            valueAnimation: true,
            formatter: '{value}分',
            color: 'auto',
            fontSize: 20
          },
          data: [{ value: config.value, name: config.title }]
        }]
      }
      break

    case 'radar':
      option = {
        tooltip: {},
        legend: { top: 'top' },
        radar: {
          indicator: config.indicator?.map(name => ({ name, max: 100 })) || []
        },
        series: [{
          type: 'radar',
          data: config.series?.map(s => ({
            value: s.data,
            name: s.name
          })) || []
        }]
      }
      break
  }

  return option
}

// 渲染所有图表
const renderAllCharts = () => {
  pageComponents.value.forEach(pageComponent => {
    const component = availableComponents.value.find(c => c.id === pageComponent.componentId)
    if (!component) return

    const chartRef = chartInstances.get(pageComponent.id)
    if (chartRef) {
      const chart = echarts.getInstanceByDom(chartRef)
      if (chart) {
        chart.dispose()
      }
      const newChart = echarts.init(chartRef)
      const option = generateChartOption(component)
      newChart.setOption(option)
    }
  })
}

// 刷新所有数据
const refreshData = () => {
  ElMessage.success('数据刷新成功')
  renderAllCharts()
}

// 刷新单个组件
const refreshComponent = (id) => {
  const pageComponent = pageComponents.value.find(pc => pc.id === id)
  if (!pageComponent) return

  const component = availableComponents.value.find(c => c.id === pageComponent.componentId)
  if (!component) return

  const chartRef = chartInstances.get(id)
  if (chartRef) {
    const chart = echarts.getInstanceByDom(chartRef)
    if (chart) {
      // 模拟数据更新
      const newData = { ...component }
      if (newData.config.series) {
        newData.config.series = newData.config.series.map(s => ({
          ...s,
          data: s.data.map(() => Math.floor(Math.random() * 200) + 50)
        }))
      } else if (newData.config.value !== undefined) {
        newData.config.value = Math.floor(Math.random() * 40) + 60
      }

      const option = generateChartOption(newData)
      chart.setOption(option)
      ElMessage.success(`组件"${component.name}"数据已刷新`)
    }
  }
}

// 打开组件库
const openComponentLibrary = () => {
  // 默认选中已使用的组件
  selectedComponents.value = pageComponents.value.map(pc => pc.componentId)
  componentLibraryVisible.value = true
}

// 判断组件是否被选中
const isComponentSelected = (componentId) => {
  return selectedComponents.value.includes(componentId)
}

// 切换组件选择
const toggleComponentSelection = (component) => {
  const index = selectedComponents.value.indexOf(component.id)
  if (index > -1) {
    selectedComponents.value.splice(index, 1)
  } else {
    selectedComponents.value.push(component.id)
  }
}

// 添加选中的组件
const addSelectedComponents = () => {
  if (selectedComponents.value.length === 0) {
    ElMessage.warning('请至少选择一个组件')
    return
  }

  // 重新构建页面组件列表
  pageComponents.value = selectedComponents.value.map((componentId, index) => ({
    id: index + 1,
    componentId,
    refreshInterval: 0
  }))

  ElMessage.success(`已添加${selectedComponents.value.length}个组件`)
  componentLibraryVisible.value = false

  // 重新渲染
  nextTick(() => {
    renderAllCharts()
  })
}

// 处理组件操作
const handleComponentAction = (command, id) => {
  const pageComponent = pageComponents.value.find(pc => pc.id === id)
  if (!pageComponent) return

  switch (command) {
    case 'config':
      currentConfigComponent.value = pageComponent
      const component = availableComponents.value.find(c => c.id === pageComponent.componentId)
      componentDataParams.value = JSON.stringify(component.config, null, 2)
      configDialogVisible.value = true
      break
    case 'replace':
      openComponentLibrary()
      break
    case 'remove':
      ElMessageBox.confirm('确定要移除该组件吗？', '提示', {
        type: 'warning'
      }).then(() => {
        const index = pageComponents.value.findIndex(pc => pc.id === id)
        pageComponents.value.splice(index, 1)
        ElMessage.success('组件已移除')
      })
      break
  }
}

// 应用组件配置
const applyComponentConfig = () => {
  try {
    const params = JSON.parse(componentDataParams.value)
    const component = availableComponents.value.find(c => c.id === currentConfigComponent.value.componentId)
    if (component) {
      component.config = params
      ElMessage.success('配置已应用')
      configDialogVisible.value = false
      nextTick(() => {
        renderAllCharts()
      })
    }
  } catch (error) {
    ElMessage.error('参数格式不正确，请输入有效的JSON')
  }
}

// 保存为模板
const saveAsTemplate = () => {
  const template = {
    name: '财务风险分析模板',
    components: pageComponents.value.map(pc => ({
      id: pc.id,
      componentId: pc.componentId,
      refreshInterval: pc.refreshInterval
    })),
    filter: filterForm,
    createdAt: new Date().toISOString()
  }

  // 导出为JSON文件
  const dataStr = JSON.stringify(template, null, 2)
  const blob = new Blob([dataStr], { type: 'application/json' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = '财务分析模板.json'
  link.click()
  URL.revokeObjectURL(url)

  ElMessage.success('模板已导出')
}

// 响应式处理
const handleResize = () => {
  chartInstances.forEach((ref) => {
    const chart = echarts.getInstanceByDom(ref)
    if (chart) {
      chart.resize()
    }
  })
}

// 生命周期
onMounted(() => {
  // 初始化日期范围
  const end = new Date()
  const start = new Date()
  start.setMonth(start.getMonth() - 6)
  filterForm.dateRange = [start, end]

  // 渲染图表
  nextTick(() => {
    renderAllCharts()
  })

  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  // 清理图表实例
  chartInstances.forEach((ref) => {
    const chart = echarts.getInstanceByDom(ref)
    if (chart) {
      chart.dispose()
    }
  })
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped lang="scss">
.financial-analysis {
  .header-card {
    margin-bottom: 20px;

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .title-section {
        h2 {
          margin: 0 0 8px 0;
          font-size: 20px;
          font-weight: 600;
          color: #333;
        }

        .subtitle {
          margin: 0;
          font-size: 13px;
          color: #999;
        }
      }

      .action-section {
        display: flex;
        gap: 12px;
      }
    }
  }

  .filter-card {
    margin-bottom: 20px;
  }

  .component-grid {
    .chart-container-card {
      margin-bottom: 20px;
      transition: all 0.3s;

      &:hover {
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
      }

      .chart-card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;

        .header-actions {
          display: flex;
          gap: 8px;
        }
      }
    }
  }

  .component-library {
    .component-item {
      cursor: pointer;
      transition: all 0.3s;
      position: relative;
      margin-bottom: 16px;

      &:hover {
        transform: translateY(-5px);
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
      }

      &.is-selected {
        border: 2px solid #409EFF;
      }

      .component-preview {
        height: 120px;
        display: flex;
        align-items: center;
        justify-content: center;
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        border-radius: 4px 4px 0 0;
      }

      .component-info {
        padding: 12px;

        h4 {
          margin: 0 0 4px 0;
          font-size: 14px;
          color: #333;
        }

        .component-type {
          margin: 0;
          font-size: 12px;
          color: #999;
        }
      }

      .component-checkbox {
        position: absolute;
        top: 8px;
        right: 8px;
      }
    }
  }
}
</style>
