<template>
  <div class="page-container">
    <div class="chart-components">
      <!-- 顶部操作栏 -->
      <el-card shadow="hover" class="header-card">
        <div class="card-header">
          <div class="title-section">
            <h2>组件化图表库</h2>
            <p class="subtitle">配置、管理和复用图表组件，支持绑定指标超市的指标</p>
          </div>
          <div class="action-section">
            <el-button @click="handleImport">
              <el-icon><Upload /></el-icon>
              导入组件
            </el-button>
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon>
              新增组件
            </el-button>
          </div>
        </div>
      </el-card>

      <!-- 分类筛选 -->
      <el-card shadow="hover" class="filter-card">
        <div class="filter-bar">
          <el-input
            v-model="searchText"
            placeholder="搜索组件名称"
            style="width: 250px"
            clearable
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-select v-model="filterCategory" placeholder="全部分类" style="width: 150px" clearable>
            <el-option label="财务分析" value="财务分析" />
            <el-option label="风险监控" value="风险监控" />
            <el-option label="运营分析" value="运营分析" />
            <el-option label="监管合规" value="监管合规" />
          </el-select>
          <el-select v-model="filterType" placeholder="全部类型" style="width: 150px" clearable>
            <el-option label="柱状图" value="bar" />
            <el-option label="折线图" value="line" />
            <el-option label="饼图" value="pie" />
            <el-option label="雷达图" value="radar" />
            <el-option label="仪表盘" value="gauge" />
            <el-option label="漏斗图" value="funnel" />
            <el-option label="热力图" value="heatmap" />
            <el-option label="散点图" value="scatter" />
            <el-option label="桑基图" value="sankey" />
            <el-option label="关系图" value="graph" />
          </el-select>
          <div class="stats">
            <el-tag type="info">共 {{ filteredComponents.length }} 个组件</el-tag>
          </div>
        </div>
      </el-card>

      <!-- 组件列表 -->
      <el-row :gutter="20">
        <el-col v-for="component in filteredComponents" :key="component.id" :xs="24" :sm="12" :md="8" :lg="6">
          <el-card shadow="hover" class="chart-card" :body-style="{ padding: '0px' }">
            <div class="chart-preview" :ref="el => setChartRef(el, component.id)">
              <div v-if="!component.chartLoaded" class="preview-placeholder">
                <el-icon :size="48" :color="component.color">
                  <component :is="getChartIcon(component.type)" />
                </el-icon>
              </div>
            </div>
            <div class="chart-info">
              <div class="chart-header">
                <h4>{{ component.name }}</h4>
                <el-dropdown @command="cmd => handleMoreAction(cmd, component)">
                  <el-icon class="more-icon"><MoreFilled /></el-icon>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item command="edit">编辑</el-dropdown-item>
                      <el-dropdown-item command="copy">复制</el-dropdown-item>
                      <el-dropdown-item command="export">导出</el-dropdown-item>
                      <el-dropdown-item command="delete" divided>删除</el-dropdown-item>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
              </div>
              <div class="chart-meta">
                <el-tag size="small" type="success">{{ component.category }}</el-tag>
                <el-tag size="small" type="info">{{ getChartTypeName(component.type) }}</el-tag>
              </div>
              <p class="chart-description">{{ component.description }}</p>
              <div class="chart-indicators" v-if="component.indicators && component.indicators.length">
                <el-icon><DataLine /></el-icon>
                <span>{{ component.indicators.join(', ') }}</span>
              </div>
              <div class="chart-actions">
                <el-button size="small" type="primary" @click="handleUse(component)">使用组件</el-button>
                <el-button size="small" @click="handlePreview(component)">预览</el-button>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 空状态 -->
      <el-empty v-if="filteredComponents.length === 0" description="暂无图表组件" />

      <!-- 新增/编辑组件对话框 -->
      <el-dialog
        v-model="dialogVisible"
        :title="dialogTitle"
        width="1000px"
        :close-on-click-modal="false"
        @open="handleDialogOpen"
      >
        <el-form :model="form" :rules="formRules" ref="formRef" label-width="120px">
          <el-tabs v-model="activeTab">
            <!-- 基本信息 -->
            <el-tab-pane label="基本信息" name="basic">
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="组件名称" prop="name">
                    <el-input v-model="form.name" placeholder="请输入组件名称" />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="组件分类" prop="category">
                    <el-select v-model="form.category" placeholder="请选择分类" style="width: 100%">
                      <el-option label="财务分析" value="财务分析" />
                      <el-option label="风险监控" value="风险监控" />
                      <el-option label="运营分析" value="运营分析" />
                      <el-option label="监管合规" value="监管合规" />
                    </el-select>
                  </el-form-item>
                </el-col>
              </el-row>
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="图表类型" prop="type">
                    <el-select v-model="form.type" placeholder="请选择图表类型" style="width: 100%">
                      <el-option label="柱状图" value="bar">
                        <div class="option-with-icon">
                          <el-icon><Histogram /></el-icon>
                          <span>柱状图</span>
                        </div>
                      </el-option>
                      <el-option label="折线图" value="line">
                        <div class="option-with-icon">
                          <el-icon><TrendCharts /></el-icon>
                          <span>折线图</span>
                        </div>
                      </el-option>
                      <el-option label="饼图" value="pie">
                        <div class="option-with-icon">
                          <el-icon><PieChart /></el-icon>
                          <span>饼图</span>
                        </div>
                      </el-option>
                      <el-option label="雷达图" value="radar">
                        <div class="option-with-icon">
                          <el-icon><Compass /></el-icon>
                          <span>雷达图</span>
                        </div>
                      </el-option>
                      <el-option label="仪表盘" value="gauge">
                        <div class="option-with-icon">
                          <el-icon><Odometer /></el-icon>
                          <span>仪表盘</span>
                        </div>
                      </el-option>
                      <el-option label="漏斗图" value="funnel">
                        <div class="option-with-icon">
                          <el-icon><Filter /></el-icon>
                          <span>漏斗图</span>
                        </div>
                      </el-option>
                      <el-option label="热力图" value="heatmap">
                        <div class="option-with-icon">
                          <el-icon><Grid /></el-icon>
                          <span>热力图</span>
                        </div>
                      </el-option>
                      <el-option label="散点图" value="scatter">
                        <div class="option-with-icon">
                          <el-icon><Grid /></el-icon>
                          <span>散点图</span>
                        </div>
                      </el-option>
                      <el-option label="桑基图" value="sankey">
                        <div class="option-with-icon">
                          <el-icon><Connection /></el-icon>
                          <span>桑基图</span>
                        </div>
                      </el-option>
                      <el-option label="关系图" value="graph">
                        <div class="option-with-icon">
                          <el-icon><Share /></el-icon>
                          <span>关系图</span>
                        </div>
                      </el-option>
                    </el-select>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="主题颜色">
                    <el-color-picker v-model="form.color" show-alpha />
                  </el-form-item>
                </el-col>
              </el-row>
              <el-form-item label="组件描述" prop="description">
                <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入组件描述" />
              </el-form-item>
            </el-tab-pane>

            <!-- 数据配置 -->
            <el-tab-pane label="数据配置" name="data">
              <el-form-item label="绑定指标">
                <el-select
                  v-model="form.indicators"
                  multiple
                  placeholder="请选择要绑定的指标"
                  style="width: 100%"
                >
                  <el-option
                    v-for="indicator in availableIndicators"
                    :key="indicator.code"
                    :label="`${indicator.name} (${indicator.code})`"
                    :value="indicator.code"
                  >
                    <div class="indicator-option">
                      <span>{{ indicator.name }}</span>
                      <el-tag size="small" type="info">{{ indicator.code }}</el-tag>
                    </div>
                  </el-option>
                </el-select>
                <div class="help-text">从指标超市中选择要绑定的指标，支持多选</div>
              </el-form-item>

              <el-form-item label="数据维度">
                <el-select
                  v-model="form.dimensions"
                  multiple
                  placeholder="请选择数据维度"
                  style="width: 100%"
                >
                  <el-option label="时间（月）" value="month" />
                  <el-option label="时间（季度）" value="quarter" />
                  <el-option label="企业" value="company" />
                  <el-option label="行业" value="industry" />
                  <el-option label="地区" value="region" />
                  <el-option label="产品" value="product" />
                </el-select>
              </el-form-item>

              <el-divider content-position="left">模拟数据配置</el-divider>

              <el-form-item label="X轴数据">
                <el-input v-model="form.xAxisData" placeholder="如: 1月,2月,3月,4月,5月,6月" />
              </el-form-item>

              <el-form-item label="系列数据">
                <el-button size="small" @click="addSeriesData">
                  <el-icon><Plus /></el-icon>
                  添加系列
                </el-button>
                <div v-for="(series, index) in form.seriesData" :key="index" class="series-item">
                  <el-row :gutter="10">
                    <el-col :span="6">
                      <el-input v-model="series.name" placeholder="系列名称" size="small" />
                    </el-col>
                    <el-col :span="16">
                      <el-input v-model="series.data" placeholder="数据，逗号分隔" size="small" />
                    </el-col>
                    <el-col :span="2">
                      <el-button link type="danger" size="small" @click="removeSeriesData(index)">
                        <el-icon><Delete /></el-icon>
                      </el-button>
                    </el-col>
                  </el-row>
                </div>
              </el-form-item>
            </el-tab-pane>

            <!-- 样式配置 -->
            <el-tab-pane label="样式配置" name="style">
              <el-form-item label="图表标题">
                <el-input v-model="form.title" placeholder="请输入图表标题" />
              </el-form-item>

              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="图例位置">
                    <el-select v-model="form.legendPosition" placeholder="请选择">
                      <el-option label="顶部" value="top" />
                      <el-option label="底部" value="bottom" />
                      <el-option label="左侧" value="left" />
                      <el-option label="右侧" value="right" />
                    </el-select>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="显示图例">
                    <el-switch v-model="form.showLegend" />
                  </el-form-item>
                </el-col>
              </el-row>

              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="显示提示框">
                    <el-switch v-model="form.showTooltip" />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="提示框触发">
                    <el-select v-model="form.tooltipTrigger" :disabled="!form.showTooltip">
                      <el-option label="数据项" value="item" />
                      <el-option label="坐标轴" value="axis" />
                    </el-select>
                  </el-form-item>
                </el-col>
              </el-row>

              <el-form-item label="颜色主题">
                <el-radio-group v-model="form.colorTheme">
                  <el-radio label="default">默认</el-radio>
                  <el-radio label="colorful">多彩</el-radio>
                  <el-radio label="business">商务</el-radio>
                  <el-radio label="warm">暖色</el-radio>
                  <el-radio label="cool">冷色</el-radio>
                </el-radio-group>
              </el-form-item>

              <el-form-item label="平滑曲线">
                <el-switch v-model="form.smooth" />
              </el-form-item>
            </el-tab-pane>

            <!-- 交互配置 -->
            <el-tab-pane label="交互配置" name="interaction">
              <el-form-item label="启用点击事件">
                <el-switch v-model="form.enableClick" />
              </el-form-item>
              <el-form-item label="启用数据钻取">
                <el-switch v-model="form.enableDrillDown" />
              </el-form-item>
              <el-form-item label="启用缩放">
                <el-switch v-model="form.enableZoom" />
              </el-form-item>
              <el-form-item label="刷新间隔(秒)">
                <el-input-number v-model="form.refreshInterval" :min="0" :max="3600" />
                <div class="help-text">设置为0表示不自动刷新</div>
              </el-form-item>
            </el-tab-pane>
          </el-tabs>
        </el-form>

        <template #footer>
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button @click="handlePreviewConfig">预览效果</el-button>
          <el-button type="primary" @click="handleSubmit">保存</el-button>
        </template>
      </el-dialog>

      <!-- 预览对话框 -->
      <el-dialog
        v-model="previewDialogVisible"
        title="组件预览"
        width="900px"
        @open="initPreviewChart"
        @closed="disposePreviewChart"
      >
        <div class="preview-container">
          <div ref="previewChartRef" style="height: 500px"></div>
        </div>
      </el-dialog>

      <!-- 使用组件对话框 -->
      <el-dialog
        v-model="useDialogVisible"
        title="使用组件"
        width="600px"
      >
        <div v-if="selectedComponent">
          <el-alert
            :title="`已选择组件：${selectedComponent.name}`"
            type="success"
            :closable="false"
            style="margin-bottom: 20px"
          />
          <el-form label-width="120px">
            <el-form-item label="目标页面">
              <el-select v-model="targetPage" placeholder="请选择要添加到的页面">
                <el-option label="财务分析" value="financial" />
                <el-option label="风险监控" value="risk" />
                <el-option label="运营分析" value="operation" />
                <el-option label="监管合规" value="compliance" />
              </el-select>
            </el-form-item>
            <el-form-item label="数据参数">
              <el-input
                v-model="dataParams"
                type="textarea"
                :rows="4"
                placeholder="请输入数据参数（JSON格式）"
              />
            </el-form-item>
          </el-form>
        </div>
        <template #footer>
          <el-button @click="useDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleConfirmUse">确定添加</el-button>
        </template>
      </el-dialog>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, reactive, nextTick, onMounted, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts'
import {
  Plus, Search, Upload, DataLine, MoreFilled, Delete,
  Histogram, TrendCharts, PieChart, Compass, Odometer,
  Filter, Grid, Connection, Share
} from '@element-plus/icons-vue'

// 图表引用映射
const chartRefs = reactive(new Map())
const setChartRef = (el, id) => {
  if (el) {
    chartRefs.set(id, el)
  } else {
    chartRefs.delete(id)
  }
}

// 状态变量
const searchText = ref('')
const filterCategory = ref('')
const filterType = ref('')
const dialogVisible = ref(false)
const dialogTitle = ref('新增图表组件')
const previewDialogVisible = ref(false)
const useDialogVisible = ref(false)
const activeTab = ref('basic')
const selectedComponent = ref(null)
const targetPage = ref('')
const dataParams = ref('')
const previewChartRef = ref()
let previewChart = null

// 可用指标列表（从指标超市获取）
const availableIndicators = ref([
  { code: 'BAL_AVG', name: '月日均余额' },
  { code: 'BAL_END', name: '月末余额' },
  { code: 'INC_MONTH', name: '收入当月发生额' },
  { code: 'RISK_LEVEL', name: '风险等级' },
  { code: 'OPERATION_RATE', name: '运营效率' },
  { code: 'COMPLIANCE_SCORE', name: '合规评分' }
])

// 表单引用
const formRef = ref()

// 表单数据
const form = reactive({
  name: '',
  category: '',
  type: 'bar',
  color: '#409EFF',
  description: '',
  indicators: [],
  dimensions: [],
  xAxisData: '1月,2月,3月,4月,5月,6月',
  seriesData: [{ name: '系列1', data: '120,132,101,134,90,130' }],
  title: '',
  legendPosition: 'top',
  showLegend: true,
  showTooltip: true,
  tooltipTrigger: 'axis',
  colorTheme: 'default',
  smooth: false,
  enableClick: false,
  enableDrillDown: false,
  enableZoom: false,
  refreshInterval: 0
})

// 表单验证规则
const formRules = {
  name: [{ required: true, message: '请输入组件名称', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  type: [{ required: true, message: '请选择图表类型', trigger: 'change' }],
  description: [{ required: true, message: '请输入组件描述', trigger: 'blur' }]
}

// 图表组件列表
const chartComponents = ref([
  // ========== 财务分析组件 ==========
  {
    id: 1,
    name: '财务趋势分析',
    type: 'line',
    category: '财务分析',
    color: '#409EFF',
    description: '展示企业财务指标随时间的变化趋势',
    indicators: ['BAL_AVG', 'BAL_END'],
    config: {
      title: '财务趋势分析',
      xAxis: ['1月', '2月', '3月', '4月', '5月', '6月'],
      series: [
        { name: '月日均余额', data: [120, 132, 101, 134, 90, 130] },
        { name: '月末余额', data: [220, 182, 191, 234, 290, 330] }
      ]
    },
    chartLoaded: false
  },
  {
    id: 2,
    name: '收入构成分析',
    type: 'pie',
    category: '财务分析',
    color: '#67C23A',
    description: '分析企业各项收入来源的占比情况',
    indicators: ['INC_MONTH'],
    config: {
      title: '收入构成',
      series: [
        { name: '利息收入', value: 45 },
        { name: '中间业务收入', value: 25 },
        { name: '投资收益', value: 20 },
        { name: '其他收入', value: 10 }
      ]
    },
    chartLoaded: false
  },
  {
    id: 4,
    name: '资金流量对比',
    type: 'bar',
    category: '财务分析',
    color: '#E6A23C',
    description: '对比不同时期或企业的资金流入流出',
    indicators: ['BAL_AVG'],
    config: {
      title: '资金流量对比',
      xAxis: ['1月', '2月', '3月', '4月', '5月', '6月'],
      series: [
        { name: '流入', data: [320, 332, 301, 334, 390, 330] },
        { name: '流出', data: [220, 182, 291, 234, 290, 330] }
      ]
    },
    chartLoaded: false
  },

  // ========== 风险监控组件 ==========
  {
    id: 101,
    name: '八大风险监控仪表盘',
    type: 'gauge',
    category: '风险监控',
    color: '#F56C6C',
    description: '展示各类风险的综合评分，支持点击下钻',
    indicators: ['RISK_LEVEL'],
    config: {
      title: '风险评分',
      value: 75,
      max: 100
    },
    chartLoaded: false
  },
  {
    id: 102,
    name: '风险等级分布趋势',
    type: 'line',
    category: '风险监控',
    color: '#909399',
    description: '展示高/中/低风险等级的时间趋势',
    indicators: ['RISK_LEVEL'],
    config: {
      title: '风险等级分布趋势',
      xAxis: ['1月', '2月', '3月', '4月', '5月', '6月'],
      series: [
        { name: '高风险', data: [5, 8, 6, 7, 5, 4] },
        { name: '中风险', data: [15, 18, 20, 17, 19, 16] },
        { name: '低风险', data: [25, 28, 30, 32, 35, 38] }
      ]
    },
    chartLoaded: false
  },
  {
    id: 103,
    name: '风险处置效率分析',
    type: 'bar',
    category: '风险监控',
    color: '#409EFF',
    description: '展示各类风险的平均处置时间',
    indicators: ['OPERATION_RATE'],
    config: {
      title: '风险处置效率分析',
      xAxis: ['信用风险', '市场风险', '操作风险', '流动性风险', '合规风险'],
      series: [
        { name: '平均处置时间(小时)', data: [48, 24, 36, 12, 72] }
      ]
    },
    chartLoaded: false
  },
  {
    id: 104,
    name: '风险抵补能力雷达',
    type: 'radar',
    category: '风险监控',
    color: '#67C23A',
    description: '多维度展示风险抵补能力与监管标准对比',
    indicators: ['RISK_LEVEL'],
    config: {
      title: '风险抵补能力综合评估',
      indicator: ['资本充足率', '拨备覆盖率', '杠杆率', '流动性覆盖率', '核心一级资本充足率'],
      series: [
        { name: '当前值', data: [14.5, 186.5, 6.8, 135.6, 12.3] },
        { name: '监管标准', data: [10.5, 150, 10, 100, 7.5] }
      ]
    },
    chartLoaded: false
  },
  {
    id: 105,
    name: '客户信用评级分布',
    type: 'pie',
    category: '风险监控',
    color: '#E6A23C',
    description: '展示客户信用评级分布情况',
    indicators: ['RISK_LEVEL'],
    config: {
      title: '客户信用评级分布',
      series: [
        { name: 'AAA级', value: 35 },
        { name: 'AA级', value: 28 },
        { name: 'A级', value: 22 },
        { name: 'BBB级', value: 10 },
        { name: '其他', value: 5 }
      ]
    },
    chartLoaded: false
  },
  {
    id: 106,
    name: '资本充足率趋势',
    type: 'line',
    category: '风险监控',
    color: '#5470c6',
    description: '双轴展示资本充足率和拨备覆盖率趋势',
    indicators: ['BAL_AVG'],
    config: {
      title: '资本充足率趋势分析',
      xAxis: ['2024-07', '2024-08', '2024-09', '2024-10', '2024-11', '2024-12'],
      series: [
        { name: '资本充足率', data: [14.2, 14.3, 14.1, 14.5, 14.4, 14.5] },
        { name: '监管红线', data: [10.5, 10.5, 10.5, 10.5, 10.5, 10.5] },
        { name: '拨备覆盖率', data: [180.5, 182.3, 179.8, 185.2, 183.1, 186.5] }
      ]
    },
    chartLoaded: false
  },
  {
    id: 107,
    name: '业务占比分析',
    type: 'pie',
    category: '风险监控',
    color: '#91cc75',
    description: '展示各项业务的占比情况',
    indicators: ['INC_MONTH'],
    config: {
      title: '公司主要业务占比',
      series: [
        { name: '存贷业务', value: 45 },
        { name: '投资业务', value: 25 },
        { name: '中间业务', value: 15 },
        { name: '同业业务', value: 10 },
        { name: '其他业务', value: 5 }
      ]
    },
    chartLoaded: false
  },
  {
    id: 108,
    name: '预算执行对比',
    type: 'bar',
    category: '风险监控',
    color: '#fac858',
    description: '对比预算数与实际数，展示完成率',
    indicators: ['BAL_AVG'],
    config: {
      title: '年度主要经营指标预算执行',
      xAxis: ['营业收入', '净利润', '资产总额', '负债总额', '所有者权益'],
      series: [
        { name: '预算数', data: [5000, 800, 10000, 6000, 4000] },
        { name: '实际数', data: [4800, 750, 9800, 5900, 3900] },
        { name: '完成率', data: [96, 93.75, 98, 98.33, 97.5] }
      ]
    },
    chartLoaded: false
  },
  {
    id: 109,
    name: '关联交易风险雷达',
    type: 'radar',
    category: '风险监控',
    color: '#909399',
    description: '多维度展示关联交易风险评估',
    indicators: ['RISK_LEVEL'],
    config: {
      title: '关联交易风险评估',
      indicator: ['交易规模', '交易频次', '关联度', '合规性', '风险敞口'],
      series: [
        { name: '当前企业', data: [80, 70, 90, 85, 75] },
        { name: '行业平均', data: [60, 60, 70, 80, 60] }
      ]
    },
    chartLoaded: false
  },

  // ========== 运营分析组件 ==========
  {
    id: 6,
    name: '运营效率热力图',
    type: 'heatmap',
    category: '运营分析',
    color: '#409EFF',
    description: '展示不同部门和时间的运营效率',
    indicators: ['OPERATION_RATE'],
    config: {
      title: '运营效率热力图',
      xAxis: ['1月', '2月', '3月', '4月', '5月', '6月'],
      yAxis: ['销售部', '市场部', '研发部', '财务部', '人力资源'],
      data: [[0, 0, 85], [0, 1, 78], [0, 2, 92], [0, 3, 88], [0, 4, 75]]
    },
    chartLoaded: false
  },
  {
    id: 7,
    name: '客户转化漏斗',
    type: 'funnel',
    category: '运营分析',
    color: '#67C23A',
    description: '展示客户转化各阶段的流失情况',
    indicators: ['OPERATION_RATE'],
    config: {
      title: '客户转化漏斗',
      series: [
        { name: '访问', value: 1000 },
        { name: '咨询', value: 600 },
        { name: '意向', value: 400 },
        { name: '成交', value: 200 }
      ]
    },
    chartLoaded: false
  },

  // ========== 监管合规组件 ==========
  {
    id: 8,
    name: '合规评分趋势',
    type: 'line',
    category: '监管合规',
    color: '#F56C6C',
    description: '追踪企业合规评分的变化',
    indicators: ['COMPLIANCE_SCORE'],
    config: {
      title: '合规评分趋势',
      xAxis: ['1月', '2月', '3月', '4月', '5月', '6月'],
      series: [
        { name: '合规评分', data: [85, 88, 86, 90, 92, 95] }
      ]
    },
    chartLoaded: false
  },
  {
    id: 3,
    name: '风险等级仪表盘',
    type: 'gauge',
    category: '风险监控',
    color: '#F56C6C',
    description: '实时显示企业综合风险等级',
    indicators: ['RISK_LEVEL'],
    config: {
      title: '风险等级',
      value: 75,
      max: 100
    },
    chartLoaded: false
  }
])

// 过滤后的组件
const filteredComponents = computed(() => {
  return chartComponents.value.filter(item => {
    const matchSearch = !searchText.value || item.name.includes(searchText.value)
    const matchCategory = !filterCategory.value || item.category === filterCategory.value
    const matchType = !filterType.value || item.type === filterType.value
    return matchSearch && matchCategory && matchType
  })
})

// 获取图表类型名称
const getChartTypeName = (type) => {
  const typeMap = {
    bar: '柱状图',
    line: '折线图',
    pie: '饼图',
    radar: '雷达图',
    gauge: '仪表盘',
    funnel: '漏斗图',
    heatmap: '热力图',
    scatter: '散点图',
    sankey: '桑基图',
    graph: '关系图'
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
    heatmap: Grid,
    scatter: Grid,
    sankey: Connection,
    graph: Share
  }
  return iconMap[type] || TrendCharts
}

// 获取颜色主题
const getColorTheme = (theme) => {
  const themes = {
    default: ['#5470c6', '#91cc75', '#fac858', '#ee6666', '#73c0de', '#3ba272', '#fc8452', '#9a60b4'],
    colorful: ['#ff6b6b', '#4ecdc4', '#45b7d1', '#96ceb4', '#ffeaa7', '#dfe6e9', '#fd79a8', '#a29bfe'],
    business: ['#2c3e50', '#3498db', '#1abc9c', '#9b59b6', '#34495e', '#16a085', '#8e44ad', '#27ae60'],
    warm: ['#e74c3c', '#e67e22', '#f39c12', '#d35400', '#c0392b', '#ff6b6b', '#ee5a6f', '#f8b500'],
    cool: ['#3498db', '#2980b9', '#1abc9c', '#16a085', '#9b59b6', '#8e44ad', '#34495e', '#2c3e50']
  }
  return themes[theme] || themes.default
}

// 生成图表配置
const generateChartOption = (component) => {
  const config = component.config
  const colors = getColorTheme('default')

  let option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' }
    },
    legend: {
      top: 'top',
      data: config.series?.map(s => s.name) || []
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    color: colors
  }

  switch (component.type) {
    case 'bar':
    case 'line':
      option = {
        ...option,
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

    case 'funnel':
      option = {
        tooltip: { trigger: 'item' },
        series: [{
          type: 'funnel',
          left: '10%',
          top: 60,
          bottom: 60,
          width: '80%',
          min: 0,
          max: 100,
          minSize: '0%',
          maxSize: '100%',
          sort: 'descending',
          gap: 2,
          data: config.series
        }]
      }
      break

    case 'heatmap':
      option = {
        tooltip: { position: 'top' },
        grid: { height: '50%', top: '10%' },
        xAxis: { type: 'category', data: config.xAxis },
        yAxis: { type: 'category', data: config.yAxis },
        visualMap: {
          min: 0,
          max: 100,
          calculable: true,
          orient: 'horizontal',
          left: 'center',
          bottom: '0%'
        },
        series: [{
          type: 'heatmap',
          data: config.data,
          label: { show: true },
          emphasis: { itemStyle: { shadowBlur: 10, shadowColor: 'rgba(0, 0, 0, 0.5)' } }
        }]
      }
      break
  }

  return option
}

// 渲染组件预览图表
const renderComponentCharts = () => {
  nextTick(() => {
    chartComponents.value.forEach(component => {
      const chartRef = chartRefs.get(component.id)
      if (chartRef) {
        const chart = echarts.init(chartRef)
        const option = generateChartOption(component)
        chart.setOption(option)
        component.chartLoaded = true
      }
    })
  })
}

// 对话框打开事件
const handleDialogOpen = () => {
  activeTab.value = 'basic'
}

// 新增组件
const handleAdd = () => {
  dialogTitle.value = '新增图表组件'
  Object.assign(form, {
    name: '',
    category: '',
    type: 'bar',
    color: '#409EFF',
    description: '',
    indicators: [],
    dimensions: [],
    xAxisData: '1月,2月,3月,4月,5月,6月',
    seriesData: [{ name: '系列1', data: '120,132,101,134,90,130' }],
    title: '',
    legendPosition: 'top',
    showLegend: true,
    showTooltip: true,
    tooltipTrigger: 'axis',
    colorTheme: 'default',
    smooth: false,
    enableClick: false,
    enableDrillDown: false,
    enableZoom: false,
    refreshInterval: 0
  })
  dialogVisible.value = true
}

// 添加系列数据
const addSeriesData = () => {
  form.seriesData.push({ name: `系列${form.seriesData.length + 1}`, data: '' })
}

// 删除系列数据
const removeSeriesData = (index) => {
  form.seriesData.splice(index, 1)
}

// 预览配置
const handlePreviewConfig = () => {
  const mockComponent = {
    id: Date.now(),
    name: form.name,
    type: form.type,
    config: {
      title: form.title || form.name,
      xAxis: form.xAxisData.split(','),
      series: form.seriesData.map(s => ({
        name: s.name,
        data: s.data.split(',').map(Number)
      }))
    }
  }
  selectedComponent.value = mockComponent
  previewDialogVisible.value = true
}

// 初始化预览图表
const initPreviewChart = () => {
  nextTick(() => {
    if (previewChartRef.value && selectedComponent.value) {
      previewChart = echarts.init(previewChartRef.value)
      const option = generateChartOption(selectedComponent.value)
      previewChart.setOption(option)
    }
  })
}

// 销毁预览图表
const disposePreviewChart = () => {
  if (previewChart) {
    previewChart.dispose()
    previewChart = null
  }
}

// 提交表单
const handleSubmit = () => {
  formRef.value.validate((valid) => {
    if (valid) {
      const xAxisData = form.xAxisData.split(',').map(s => s.trim())
      const seriesData = form.seriesData.map(s => ({
        name: s.name,
        data: s.data.split(',').map(d => parseFloat(d.trim()) || 0)
      }))

      const newComponent = {
        id: Date.now(),
        name: form.name,
        type: form.type,
        category: form.category,
        color: form.color,
        description: form.description,
        indicators: form.indicators,
        config: {
          title: form.title || form.name,
          xAxis: xAxisData,
          series: seriesData
        },
        chartLoaded: false
      }

      chartComponents.value.push(newComponent)
      ElMessage.success('组件添加成功')
      dialogVisible.value = false

      // 渲染新添加的组件
      nextTick(() => {
        renderComponentCharts()
      })
    }
  })
}

// 使用组件
const handleUse = (component) => {
  selectedComponent.value = component
  targetPage.value = ''
  dataParams.value = JSON.stringify(component.config, null, 2)
  useDialogVisible.value = true
}

// 确认使用组件
const handleConfirmUse = () => {
  if (!targetPage.value) {
    ElMessage.warning('请选择目标页面')
    return
  }
  ElMessage.success(`已将组件"${selectedComponent.value.name}"添加到${targetPage.value}页面`)
  useDialogVisible.value = false
}

// 预览组件
const handlePreview = (component) => {
  selectedComponent.value = component
  previewDialogVisible.value = true
}

// 更多操作
const handleMoreAction = (command, component) => {
  switch (command) {
    case 'edit':
      ElMessage.info('编辑功能开发中')
      break
    case 'copy':
      const newComponent = {
        ...component,
        id: Date.now(),
        name: `${component.name} (副本)`,
        chartLoaded: false
      }
      chartComponents.value.push(newComponent)
      ElMessage.success('组件复制成功')
      nextTick(() => {
        renderComponentCharts()
      })
      break
    case 'export':
      exportComponent(component)
      break
    case 'delete':
      ElMessageBox.confirm(`确定要删除组件"${component.name}"吗?`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        const index = chartComponents.value.findIndex(item => item.id === component.id)
        chartComponents.value.splice(index, 1)
        ElMessage.success('删除成功')
      })
      break
  }
}

// 导出组件
const exportComponent = (component) => {
  const dataStr = JSON.stringify(component, null, 2)
  const blob = new Blob([dataStr], { type: 'application/json' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = `${component.name}.json`
  link.click()
  URL.revokeObjectURL(url)
  ElMessage.success('组件导出成功')
}

// 导入组件
const handleImport = () => {
  const input = document.createElement('input')
  input.type = 'file'
  input.accept = '.json'
  input.onchange = (e) => {
    const file = e.target.files[0]
    const reader = new FileReader()
    reader.onload = (event) => {
      try {
        const component = JSON.parse(event.target.result)
        component.id = Date.now()
        component.chartLoaded = false
        chartComponents.value.push(component)
        ElMessage.success('组件导入成功')
        nextTick(() => {
          renderComponentCharts()
        })
      } catch (error) {
        ElMessage.error('导入失败，文件格式不正确')
      }
    }
    reader.readAsText(file)
  }
  input.click()
}

// 生命周期
onMounted(() => {
  renderComponentCharts()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
})

const handleResize = () => {
  chartRefs.forEach((ref) => {
    const chart = echarts.getInstanceByDom(ref)
    if (chart) {
      chart.resize()
    }
  })
}
</script>

<style scoped lang="scss">
.page-container {
  width: 100%;
  max-width: 100%;
  padding: 20px;
  box-sizing: border-box;
}

.chart-components {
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

    .filter-bar {
      display: flex;
      gap: 12px;
      align-items: center;
      flex-wrap: wrap;

      .stats {
        margin-left: auto;
      }
    }
  }

  .chart-card {
    margin-bottom: 20px;
    transition: all 0.3s;

    &:hover {
      transform: translateY(-5px);
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
    }

    .chart-preview {
      height: 200px;
      padding: 10px;
      border-bottom: 1px solid #ebeef5;

      .preview-placeholder {
        height: 100%;
        display: flex;
        align-items: center;
        justify-content: center;
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      }
    }

    .chart-info {
      padding: 16px;

      .chart-header {
        display: flex;
        justify-content: space-between;
        align-items: flex-start;
        margin-bottom: 8px;

        h4 {
          margin: 0;
          font-size: 16px;
          color: #333;
          flex: 1;
        }

        .more-icon {
          cursor: pointer;
          color: #999;
          font-size: 20px;

          &:hover {
            color: #409EFF;
          }
        }
      }

      .chart-meta {
        display: flex;
        gap: 8px;
        margin-bottom: 12px;
      }

      .chart-description {
        font-size: 13px;
        color: #666;
        margin: 0 0 12px 0;
        line-height: 1.5;
        min-height: 40px;
      }

      .chart-indicators {
        display: flex;
        align-items: center;
        gap: 6px;
        margin-bottom: 12px;
        padding: 8px;
        background: #f5f7fa;
        border-radius: 4px;
        font-size: 12px;
        color: #666;

        span {
          flex: 1;
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
        }
      }

      .chart-actions {
        display: flex;
        gap: 8px;
      }
    }
  }

  .option-with-icon {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .indicator-option {
    display: flex;
    justify-content: space-between;
    align-items: center;
    width: 100%;
  }

  .help-text {
    font-size: 12px;
    color: #909399;
    margin-top: 4px;
  }

  .series-item {
    margin-top: 8px;
  }

  .preview-container {
    padding: 20px;
    background: #f5f7fa;
    border-radius: 8px;
  }
}
</style>
