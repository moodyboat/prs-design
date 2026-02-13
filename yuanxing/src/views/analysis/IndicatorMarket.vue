<template>
  <div class="indicator-market-page">
    <div class="page-header">
      <h2>指标超市 - 拖拽式宽表生成</h2>
      <div class="header-actions">
        <el-button @click="templateDialogVisible = true">
          <el-icon><FolderOpened /></el-icon>
          加载模板
        </el-button>
        <el-button @click="saveAsTemplate">
          <el-icon><DocumentAdd /></el-icon>
          保存为模板
        </el-button>
        <el-button type="primary" @click="generateSQL">
          <el-icon><DocumentCopy /></el-icon>
          生成SQL
        </el-button>
      </div>
    </div>

    <!-- 使用说明 -->
    <el-alert
      title="使用说明"
      type="info"
      :closable="false"
      style="margin-bottom: 20px"
    >
      <template #default>
        <div class="usage-tips">
          <p>1. 从左侧"指标超市"中拖拽需要的指标到中间"宽表配置区"</p>
          <p>2. 系统自动计算所有指标的共有维度</p>
          <p>3. 每个指标可以独立配置时间区间和别名</p>
          <p>4. 点击"生成SQL"按钮自动生成可执行的查询语句</p>
        </div>
      </template>
    </el-alert>

    <!-- 主工作区：三栏布局 -->
    <el-row :gutter="20" class="workspace">
      <!-- 左侧：指标超市 -->
      <el-col :span="6">
        <el-card shadow="hover" class="full-height">
          <template #header>
            <div class="card-header">
              <span>指标超市</span>
              <el-input
                v-model="searchText"
                placeholder="搜索指标"
                size="small"
                style="width: 150px"
                clearable
              >
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
            </div>
          </template>

          <!-- 指标分类标签 -->
          <el-tabs v-model="activeTab" type="border-card" size="small">
            <el-tab-pane label="基础指标" name="basic">
              <div class="indicator-list">
                <div
                  v-for="indicator in filteredBasicIndicators"
                  :key="indicator.id"
                  class="indicator-item"
                  draggable="true"
                  @dragstart="handleDragStart($event, indicator)"
                  @click="showIndicatorDrillDialog(indicator)"
                >
                  <div class="indicator-header">
                    <el-icon :size="20" color="#409EFF">
                      <DataLine />
                    </el-icon>
                    <el-tag size="small" type="success">{{ indicator.category }}</el-tag>
                  </div>
                  <div class="indicator-info">
                    <div class="name">{{ indicator.name }}</div>
                    <div class="code">{{ indicator.code }}</div>
                  </div>
                  <div class="indicator-meta">
                    <el-tag size="small" type="info" v-if="indicator.type === 'basic'">{{ indicator.sourceTable }}</el-tag>
                    <span class="formula">{{ indicator.formula }}</span>
                    <div class="drill-hint" :class="{ 'can-drill': indicator.canDrill }">
                      {{ indicator.canDrill ? '🔍 点击查看下钻分析' : '基础指标' }}
                    </div>
                  </div>
                </div>
              </div>
            </el-tab-pane>

            <el-tab-pane label="衍生指标" name="derived">
              <div class="indicator-list">
                <div
                  v-for="indicator in filteredDerivedIndicators"
                  :key="indicator.id"
                  class="indicator-item"
                  draggable="true"
                  @dragstart="handleDragStart($event, indicator)"
                  @click="showIndicatorDrillDialog(indicator)"
                >
                  <div class="indicator-header">
                    <el-icon :size="20" color="#E6A23C">
                      <Operation />
                    </el-icon>
                    <el-tag size="small" type="warning">衍生</el-tag>
                  </div>
                  <div class="indicator-info">
                    <div class="name">{{ indicator.name }}</div>
                    <div class="code">{{ indicator.code }}</div>
                  </div>
                  <div class="indicator-meta">
                    <span class="formula">{{ indicator.formula }}</span>
                    <div class="drill-hint" :class="{ 'can-drill': indicator.canDrill }">
                      {{ indicator.canDrill ? '🔍 点击查看下钻分析' : '基础指标' }}
                    </div>
                  </div>
                </div>
              </div>
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </el-col>

      <!-- 中间：宽表配置区 -->
      <el-col :span="12">
        <el-card shadow="hover" class="full-height">
          <template #header>
            <div class="card-header">
              <span>宽表配置区</span>
              <el-button-group size="small">
                <el-button @click="clearAll">清空</el-button>
                <el-button @click="refreshPreview" type="primary">
                  <el-icon><Refresh /></el-icon>
                  刷新预览
                </el-button>
              </el-button-group>
            </div>
          </template>

          <!-- 公共维度展示 -->
          <div class="section">
            <div class="section-title">
              <span>公共维度（自动计算）</span>
              <el-tag type="info" size="small">最大共有维度</el-tag>
            </div>
            <div class="dimension-display">
              <el-tag
                v-for="dim in commonDimensions"
                :key="dim.code"
                size="large"
                style="margin: 4px"
              >
                <el-icon style="margin-right: 4px"><Grid /></el-icon>
                {{ dim.name }}
                <span class="dim-source">({{ dim.table }}.{{ dim.field }})</span>
              </el-tag>
              <el-empty
                v-if="commonDimensions.length === 0"
                description="请先添加指标"
                :image-size="60"
              />
            </div>
            <el-alert
              v-if="commonDimensions.length > 0"
              type="success"
              :closable="false"
              show-icon
              style="margin-top: 10px"
            >
              已自动计算 <strong>{{ commonDimensions.length }}</strong> 个共有维度，
              预计生成约 <strong>{{ dimensionCombos }}</strong> 条维度组合记录
            </el-alert>
          </div>

          <!-- 拖拽区域 -->
          <div class="section drop-zone">
            <div class="section-title">
              <span>已选指标（拖拽添加）</span>
              <el-tag type="primary" size="small">{{ selectedIndicators.length }} 个</el-tag>
            </div>
            <div
              class="drop-area"
              @dragover.prevent
              @drop="handleDrop"
              :class="{ 'is-empty': selectedIndicators.length === 0 }"
            >
              <div v-if="selectedIndicators.length === 0" class="empty-hint">
                <el-icon :size="48" color="#C0C4CC">
                  <Plus />
                </el-icon>
                <p>从左侧拖拽指标到此处</p>
                <p class="hint-text">支持拖拽基础指标和衍生指标</p>
              </div>
              <div v-else class="selected-indicators">
                <div
                  v-for="(indicator, index) in selectedIndicators"
                  :key="indicator.uniqueId"
                  class="selected-indicator-item"
                >
                  <div class="item-header">
                    <el-icon :size="18" :color="indicator.type === 'basic' ? '#409EFF' : '#E6A23C'">
                      <DataLine v-if="indicator.type === 'basic'" />
                      <Operation v-else />
                    </el-icon>
                    <span class="name">{{ indicator.name }}</span>
                    <el-tag size="small" :type="indicator.type === 'basic' ? 'success' : 'warning'">
                      {{ indicator.type === 'basic' ? '基础' : '衍生' }}
                    </el-tag>
                    <el-button
                      link
                      type="danger"
                      size="small"
                      @click="removeIndicator(index)"
                    >
                      <el-icon><Close /></el-icon>
                    </el-button>
                  </div>
                  <div class="item-body">
                    <div class="row">
                      <span class="label">来源表:</span>
                      <el-tag size="small">{{ indicator.sourceTable }}</el-tag>
                      <span class="label" style="margin-left: 12px">公式:</span>
                      <code class="formula-text">{{ indicator.formula }}</code>
                    </div>
                    <div class="row">
                      <span class="label">时间区间:</span>
                      <el-date-picker
                        v-model="indicator.timeRange"
                        type="daterange"
                        size="small"
                        range-separator="至"
                        start-placeholder="开始日期"
                        end-placeholder="结束日期"
                        style="width: 220px"
                        @change="handleTimeRangeChange"
                      />
                    </div>
                    <div class="row">
                      <span class="label">别名:</span>
                      <el-input
                        v-model="indicator.alias"
                        placeholder="可选，用于区分同一指标多次引用"
                        size="small"
                        style="width: 200px"
                      />
                      <span class="help-text">（同一指标可多次添加，用别名区分）</span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- 预览区 -->
          <div class="section" v-if="selectedIndicators.length > 0">
            <div class="section-title">
              <span>数据预览（前10条）</span>
              <el-button-group size="small">
                <el-button @click="refreshPreview" :loading="previewLoading">
                  <el-icon><Refresh /></el-icon>
                  刷新
                </el-button>
              </el-button-group>
            </div>
            <div class="preview-table">
              <el-table
                :data="previewData"
                stripe
                size="small"
                max-height="300"
                v-loading="previewLoading"
              >
                <el-table-column
                  v-for="dim in commonDimensions"
                  :key="dim.code"
                  :prop="dim.code"
                  :label="dim.name"
                  width="120"
                  fixed
                />
                <el-table-column
                  v-for="(indicator, index) in selectedIndicators"
                  :key="indicator.uniqueId"
                  :prop="indicator.alias || indicator.code"
                  :label="indicator.alias || indicator.name"
                  min-width="150"
                >
                  <template #default="{ row }">
                    <span :class="{ 'highlight': row[indicator.alias || indicator.code] !== null }">
                      {{ formatValue(row[indicator.alias || indicator.code]) }}
                    </span>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 右侧：指标详情 -->
      <el-col :span="6">
        <el-card shadow="hover" class="full-height">
          <template #header>
            <span>指标详情</span>
          </template>

          <div v-if="currentIndicator" class="indicator-detail">
            <el-descriptions :column="1" border size="small">
              <el-descriptions-item label="指标名称">
                {{ currentIndicator.name }}
              </el-descriptions-item>
              <el-descriptions-item label="指标编码">
                <el-tag type="info">{{ currentIndicator.code }}</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="指标类型">
                <el-tag :type="currentIndicator.type === 'basic' ? 'success' : 'warning'">
                  {{ currentIndicator.type === 'basic' ? '基础指标' : '衍生指标' }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="指标分类">
                <el-tag type="info">{{ currentIndicator.category }}</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="数据来源">
                {{ currentIndicator.sourceTable }}
              </el-descriptions-item>
              <el-descriptions-item label="计算公式">
                <code class="formula-code">{{ currentIndicator.formula }}</code>
              </el-descriptions-item>
              <el-descriptions-item label="支持维度" v-if="currentIndicator.dimensions">
                <el-tag
                  v-for="dim in currentIndicator.dimensions"
                  :key="dim"
                  size="small"
                  style="margin: 2px"
                >
                  {{ getDimensionName(dim) }}
                </el-tag>
              </el-descriptions-item>
            </el-descriptions>

            <el-divider>操作</el-divider>
            <el-button
              type="primary"
              style="width: 100%"
              @click="addToSelected(currentIndicator)"
              :disabled="isIndicatorSelected(currentIndicator)"
            >
              <el-icon><Plus /></el-icon>
              {{ isIndicatorSelected(currentIndicator) ? '已添加' : '添加到宽表' }}
            </el-button>
          </div>

          <el-empty v-else description="请选择或拖拽指标" />
        </el-card>
      </el-col>
    </el-row>

    <!-- SQL预览对话框 -->
    <el-dialog
      v-model="sqlDialogVisible"
      title="生成的SQL"
      width="80%"
      :close-on-click-modal="false"
    >
      <div class="sql-dialog">
        <el-alert
          title="说明"
          type="info"
          :closable="false"
          style="margin-bottom: 16px"
        >
          此SQL基于您选择的公共维度和指标自动生成，可直接在数据库中执行。
          维度主表通过CROSS JOIN生成，确保覆盖所有维度组合。
        </el-alert>
        <el-input
          v-model="generatedSQL"
          type="textarea"
          :rows="15"
          readonly
          style="font-family: 'Monaco', 'Consolas', monospace; font-size: 13px; line-height: 1.6"
        />
        <div class="sql-actions">
          <el-button @click="copySQL">
            <el-icon><DocumentCopy /></el-icon>
            复制SQL
          </el-button>
          <el-button type="primary" @click="executeSQL">
            <el-icon><VideoPlay /></el-icon>
            执行查询
          </el-button>
          <el-button @click="exportSQL">
            <el-icon><Download /></el-icon>
            导出文件
          </el-button>
        </div>
      </div>
    </el-dialog>

    <!-- 模板管理对话框 -->
    <el-dialog
      v-model="templateDialogVisible"
      title="加载模板"
      width="700px"
    >
      <el-empty description="模板管理功能开发中" />
      <template #footer>
        <el-button @click="templateDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 指标下钻对话框 -->
    <el-dialog
      v-model="drillDialogVisible"
      :title="currentDrillIndicator?.name || '指标下钻详情'"
      width="90%"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <div v-if="currentDrillIndicator" class="drill-dialog-content">
        <!-- Tab页签 -->
        <el-tabs v-model="drillActiveTab" type="border-card">
          <!-- 指标详情Tab -->
          <el-tab-pane label="📊 指标详情" name="detail">
            <!-- 公式区域 -->
            <div v-if="currentDrillIndicator.canDrill" class="formula-box">
              <div class="formula-label">📐 {{ currentDrillIndicator.type === 'formula' ? '计算公式' : '聚合说明' }}</div>
              <div class="formula-content">{{ currentDrillIndicator.formula }}</div>
            </div>

            <!-- 下钻区域 -->
            <div v-if="currentDrillIndicator.canDrill" class="drill-section">
              <div class="section-title">🔍 下钻分析</div>

              <!-- 聚合型指标：展示业务明细表 -->
              <div v-if="currentDrillIndicator.type === 'aggregate' && currentDrillIndicator.detailTable">
                <el-table
                  :data="getBusinessDetails(currentDrillIndicator.detailTable)"
                  stripe
                  border
                  max-height="400"
                >
                  <el-table-column prop="id" label="编号" width="100" />
                  <el-table-column prop="date" label="日期" width="120" />
                  <el-table-column v-if="getBusinessDetails(currentDrillIndicator.detailTable)[0]?.department" prop="department" label="部门" width="100" />
                  <el-table-column v-if="getBusinessDetails(currentDrillIndicator.detailTable)[0]?.product" prop="product" label="产品" width="100" />
                  <el-table-column v-if="getBusinessDetails(currentDrillIndicator.detailTable)[0]?.category" prop="category" label="项目" width="150" />
                  <el-table-column prop="amount" label="金额（万元）" width="140" :sortable="true">
                    <template #default="{ row }">
                      <span :style="{ color: row.amount >= 0 ? '#67c23a' : '#f56c6c', fontWeight: 600 }">
                        {{ formatValue(row.amount) }}
                      </span>
                    </template>
                  </el-table-column>
                  <el-table-column v-if="getBusinessDetails(currentDrillIndicator.detailTable)[0]?.salesman" prop="salesman" label="销售人员" width="100" />
                  <el-table-column v-if="getBusinessDetails(currentDrillIndicator.detailTable)[0]?.ratio" prop="ratio" label="占比" width="100" />
                </el-table>
              </div>

              <!-- 公式型指标：展示子指标 -->
              <div v-else-if="currentDrillIndicator.type === 'formula' && currentDrillIndicator.components">
                <el-table
                  :data="getChildIndicators(currentDrillIndicator)"
                  stripe
                  border
                  max-height="400"
                >
                  <el-table-column prop="name" label="指标/时点" width="200" />
                  <el-table-column label="类型" width="120">
                    <template #default="{ row }">
                      <el-tag :type="getMetricTypeTag(row.type)" size="small">
                        {{ getMetricTypeName(row.type) }}
                      </el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column prop="dataDate" label="数据日期" width="120" />
                  <el-table-column prop="value" label="数值" width="150">
                    <template #default="{ row }">
                      {{ formatValue(row.value) }}
                    </template>
                  </el-table-column>
                  <el-table-column label="操作" width="150">
                    <template #default="{ row }">
                      <el-button
                        v-if="row.canDrill && row.type !== 'basic'"
                        link
                        type="primary"
                        size="small"
                        @click="drillToChild(row)"
                      >
                        🔍 查看详情
                      </el-button>
                      <span v-else style="color: #999;">不可下钻</span>
                    </template>
                  </el-table-column>
                </el-table>
              </div>

              <div v-else class="no-drill-hint">
                <el-empty description="⚠️ 该指标暂无下钻层级" />
              </div>
            </div>

            <div v-else class="no-drill-hint">
              <el-empty description="⚠️ 这是基础型指标，无法继续下钻" />
            </div>
          </el-tab-pane>

          <!-- 趋势分析Tab -->
          <el-tab-pane label="📈 趋势分析" name="trend">
            <div class="chart-container">
              <div ref="trendChartRef" style="width: 100%; height: 100%;"></div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, nextTick, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts'

// 从指标管理页面配置的指标数据
// 实际项目中这些数据应该从API获取
const allConfiguredIndicators = ref([
  // 基础型指标
  {
    id: 1,
    name: '月日均余额',
    code: 'BAL_AVG',
    category: '财务',
    type: 'basic',
    canDrill: false,
    sourceTable: 'dtl1',
    formula: 'sum(balance1)/count(distinct data_date)',
    dimensions: ['dim01_custno', 'dim02_ccy'],
    unit: '万元',
    description: '基础指标：月度日均余额'
  },
  {
    id: 2,
    name: '月末余额',
    code: 'BAL_END',
    category: '财务',
    type: 'basic',
    canDrill: false,
    sourceTable: 'dtl1',
    formula: 'sum(balance1)',
    dimensions: ['dim01_custno', 'dim02_ccy'],
    unit: '万元',
    description: '基础指标：月末余额'
  },
  {
    id: 3,
    name: '收入当月发生额',
    code: 'INC_MONTH',
    category: '财务',
    type: 'aggregate',
    canDrill: true,
    detailTable: 'revenue_details',
    sourceTable: 'dtl2',
    formula: 'sum(accrual3)',
    dimensions: ['dim01_custno', 'dim02_ccy'],
    unit: '万元',
    description: '聚合型指标：由业务明细汇总得出'
  },
  {
    id: 4,
    name: '平均收益率(发生额)',
    code: 'YIELD_ACCRUAL',
    category: '财务',
    type: 'basic',
    canDrill: false,
    sourceTable: 'dtl2',
    formula: 'sum(accrual3)/(sum(balance3)/31)',
    dimensions: ['dim01_custno', 'dim02_ccy'],
    unit: '%',
    description: '基础指标：基于发生额的收益率'
  },
  {
    id: 5,
    name: '平均收益率(加权)',
    code: 'YIELD_WEIGHTED',
    category: '财务',
    type: 'basic',
    canDrill: false,
    sourceTable: 'dtl2',
    formula: 'sum(rate3*balance3)/sum(balance3)',
    dimensions: ['dim01_custno', 'dim02_ccy'],
    unit: '%',
    description: '基础指标：加权平均收益率'
  },
  // 公式型指标
  {
    id: 101,
    name: '余额环比',
    code: 'BAL_MOM',
    category: '财务',
    type: 'formula',
    canDrill: true,
    formula: 'BAL_END(当月)/BAL_END(上月)',
    dimensions: ['dim01_custno', 'dim02_ccy'],
    unit: '%',
    components: [
      { metricId: 2, offset: 0, label: '当月余额' },
      { metricId: 2, offset: -1, label: '上月余额' }
    ]
  },
  {
    id: 102,
    name: '收入利润率',
    code: 'PROFIT_MARGIN',
    category: '财务',
    type: 'formula',
    canDrill: true,
    formula: '净利润 / 营业收入 * 100%',
    dimensions: ['dim01_custno', 'dim02_ccy'],
    unit: '%',
    components: [
      { metricId: 103, offset: 0, label: '净利润' },
      { metricId: 3, offset: 0, label: '营业收入' }
    ]
  },
  {
    id: 103,
    name: '净利润',
    code: 'NET_PROFIT',
    category: '财务',
    type: 'aggregate',
    canDrill: true,
    detailTable: 'profit_details',
    formula: '营业收入 - 成本费用',
    dimensions: ['dim01_custno', 'dim02_ccy'],
    unit: '万元'
  },
  // ===== 更多衍生指标，用于演示下钻功能 =====
  {
    id: 104,
    name: '利息收入',
    code: 'INTEREST_INCOME',
    category: '财务',
    type: 'aggregate',
    canDrill: true,
    detailTable: 'interest_details',
    formula: 'sum(利息收入)',
    dimensions: ['dim01_custno', 'dim02_ccy'],
    unit: '万元',
    description: '聚合型指标：利息收入明细，可下钻查看各产品利息'
  },
  {
    id: 105,
    name: '手续费收入',
    code: 'FEE_INCOME',
    category: '财务',
    type: 'aggregate',
    canDrill: true,
    detailTable: 'fee_details',
    formula: 'sum(手续费收入)',
    dimensions: ['dim01_custno', 'dim02_ccy'],
    unit: '万元',
    description: '聚合型指标：手续费收入明细，可下钻查看各项手续费'
  },
  {
    id: 106,
    name: '净息差',
    code: 'NET_INTEREST_MARGIN',
    category: '财务',
    type: 'formula',
    canDrill: true,
    formula: '(利息收入 - 利息支出) / 平均生息资产 × 100%',
    dimensions: ['dim01_custno', 'dim02_ccy'],
    unit: '%',
    components: [
      { metricId: 104, offset: 0, label: '利息收入' },
      { metricId: 107, offset: 0, label: '利息支出' }
    ],
    description: '公式型指标：净利息收益率，可下钻到利息收支'
  },
  {
    id: 107,
    name: '利息支出',
    code: 'INTEREST_EXPENSE',
    category: '财务',
    type: 'aggregate',
    canDrill: true,
    detailTable: 'interest_expense_details',
    formula: 'sum(利息支出)',
    dimensions: ['dim01_custno', 'dim02_ccy'],
    unit: '万元',
    description: '聚合型指标：利息支出明细，可下钻查看明细'
  },
  {
    id: 108,
    name: '成本收入比',
    code: 'COST_INCOME_RATIO',
    category: '财务',
    type: 'formula',
    canDrill: true,
    formula: '总成本 / 营业收入 × 100%',
    dimensions: ['dim01_custno', 'dim02_ccy'],
    unit: '%',
    components: [
      { metricId: 109, offset: 0, label: '总成本' },
      { metricId: 3, offset: 0, label: '营业收入' }
    ],
    description: '公式型指标：成本占收入比重，可下钻查看成本结构'
  },
  {
    id: 109,
    name: '总成本',
    code: 'TOTAL_COST',
    category: '财务',
    type: 'aggregate',
    canDrill: true,
    detailTable: 'cost_details',
    formula: 'sum(业务成本)',
    dimensions: ['dim01_custno', 'dim02_ccy'],
    unit: '万元',
    description: '聚合型指标：业务成本汇总，可下钻查看成本明细'
  },
  {
    id: 110,
    name: '资产收益率(ROA)',
    code: 'ROA',
    category: '财务',
    type: 'formula',
    canDrill: true,
    formula: '净利润 / 平均资产总额 × 100%',
    dimensions: ['dim01_custno', 'dim02_ccy'],
    unit: '%',
    components: [
      { metricId: 103, offset: 0, label: '净利润' },
      { metricId: 111, offset: 0, label: '平均资产' }
    ],
    description: '公式型指标：资产回报率，可下钻到利润和资产'
  },
  {
    id: 111,
    name: '平均资产',
    code: 'AVG_ASSET',
    category: '财务',
    type: 'formula',
    canDrill: true,
    formula: '(资产总额(期初) + 资产总额(期末)) / 2',
    dimensions: ['dim01_custno', 'dim02_ccy'],
    unit: '万元',
    components: [
      { metricId: 112, offset: -1, label: '期初资产' },
      { metricId: 112, offset: 0, label: '期末资产' }
    ],
    description: '公式型指标：平均资产总额，可下钻到资产明细'
  },
  {
    id: 112,
    name: '资产总额',
    code: 'TOTAL_ASSET',
    category: '财务',
    type: 'basic',
    canDrill: false,
    sourceTable: 'dtl_balance',
    formula: 'sum(资产总额)',
    dimensions: ['dim01_custno', 'dim02_ccy'],
    unit: '万元',
    description: '基础指标：资产在不同时点的数值'
  },
  {
    id: 113,
    name: '权益收益率(ROE)',
    code: 'ROE',
    category: '财务',
    type: 'formula',
    canDrill: true,
    formula: '净利润 / 平均净资产 × 100%',
    dimensions: ['dim01_custno', 'dim02_ccy'],
    unit: '%',
    components: [
      { metricId: 103, offset: 0, label: '净利润' },
      { metricId: 114, offset: 0, label: '平均净资产' }
    ],
    description: '公式型指标：净资产回报率，可下钻到利润和净资产'
  },
  {
    id: 114,
    name: '平均净资产',
    code: 'AVG_EQUITY',
    category: '财务',
    type: 'formula',
    canDrill: true,
    formula: '(净资产(期初) + 净资产(期末)) / 2',
    dimensions: ['dim01_custno', 'dim02_ccy'],
    unit: '万元',
    components: [
      { metricId: 115, offset: -1, label: '期初净资产' },
      { metricId: 115, offset: 0, label: '期末净资产' }
    ],
    description: '公式型指标：平均净资产总额，可下钻到净资产明细'
  },
  {
    id: 115,
    name: '净资产',
    code: 'NET_EQUITY',
    category: '财务',
    type: 'basic',
    canDrill: false,
    sourceTable: 'dtl_equity',
    formula: 'sum(净资产)',
    dimensions: ['dim01_custno', 'dim02_ccy'],
    unit: '万元',
    description: '基础指标：净资产在不同时点的数值'
  },
  {
    id: 116,
    name: '收入增长率',
    code: 'REVENUE_GROWTH',
    category: '财务',
    type: 'formula',
    canDrill: true,
    formula: '(本期收入 - 上期收入) / 上期收入 × 100%',
    dimensions: ['dim01_custno', 'dim02_ccy'],
    unit: '%',
    components: [
      { metricId: 3, offset: 0, label: '本期收入' },
      { metricId: 3, offset: -1, label: '上期收入' }
    ],
    description: '公式型指标：收入同比增长率，可下钻查看收入明细'
  },
  {
    id: 117,
    name: '利润增长率',
    code: 'PROFIT_GROWTH',
    category: '财务',
    type: 'formula',
    canDrill: true,
    formula: '(本期利润 - 上期利润) / 上期利润 × 100%',
    dimensions: ['dim01_custno', 'dim02_ccy'],
    unit: '%',
    components: [
      { metricId: 103, offset: 0, label: '本期利润' },
      { metricId: 103, offset: -1, label: '上期利润' }
    ],
    description: '公式型指标：利润同比增长率，可下钻查看利润明细'
  },
  {
    id: 118,
    name: '加权平均利率',
    code: 'WEIGHTED_RATE',
    category: '财务',
    type: 'formula',
    canDrill: true,
    formula: 'sum(利率×余额) / sum(余额)',
    dimensions: ['dim01_custno', 'dim02_ccy'],
    unit: '%',
    components: [
      { metricId: 5, offset: 0, label: '平均收益率(加权)' }
    ],
    description: '公式型指标：基于余额的加权平均利率，可下钻查看明细'
  },
  {
    id: 119,
    name: '不良贷款率',
    code: 'NPL_RATE',
    category: '风险',
    type: 'formula',
    canDrill: true,
    formula: '不良贷款余额 / 各项贷款余额 × 100%',
    dimensions: ['dim01_custno', 'dim02_ccy'],
    unit: '%',
    components: [
      { metricId: 120, offset: 0, label: '不良贷款余额' },
      { metricId: 121, offset: 0, label: '各项贷款余额' }
    ],
    description: '公式型指标：不良贷款占比，可下钻查看不良明细'
  },
  {
    id: 120,
    name: '不良贷款余额',
    code: 'NPL_BALANCE',
    category: '风险',
    type: 'aggregate',
    canDrill: true,
    detailTable: 'npl_details',
    formula: 'sum(不良贷款)',
    dimensions: ['dim01_custno', 'dim02_ccy'],
    unit: '万元',
    description: '聚合型指标：不良贷款明细，可下钻查看不良客户'
  },
  {
    id: 121,
    name: '各项贷款余额',
    code: 'TOTAL_LOANS',
    category: '风险',
    type: 'aggregate',
    canDrill: true,
    detailTable: 'loan_details',
    formula: 'sum(各项贷款)',
    dimensions: ['dim01_custno', 'dim02_ccy'],
    unit: '万元',
    description: '聚合型指标：各项贷款余额，可下钻查看贷款明细'
  },
  {
    id: 122,
    name: '拨备覆盖率',
    code: 'PROVISION_COVERAGE',
    category: '风险',
    type: 'formula',
    canDrill: true,
    formula: '贷款损失准备 / 不良贷款 × 100%',
    dimensions: ['dim01_custno', 'dim02_ccy'],
    unit: '%',
    components: [
      { metricId: 123, offset: 0, label: '贷款损失准备' },
      { metricId: 120, offset: 0, label: '不良贷款余额' }
    ],
    description: '公式型指标：拨备覆盖情况，可下钻查看准备金和不良'
  },
  {
    id: 123,
    name: '贷款损失准备',
    code: 'LOAN_PROVISION',
    category: '风险',
    type: 'aggregate',
    canDrill: true,
    detailTable: 'provision_details',
    formula: 'sum(贷款损失准备)',
    dimensions: ['dim01_custno', 'dim02_ccy'],
    unit: '万元',
    description: '聚合型指标：贷款损失准备明细，可下钻查看准备明细'
  },
  {
    id: 124,
    name: '流动覆盖率',
    code: 'LIQUIDITY_COVERAGE',
    category: '流动性',
    type: 'formula',
    canDrill: true,
    formula: '流动资产 / 流动负债 × 100%',
    dimensions: ['dim01_custno', 'dim02_ccy'],
    unit: '%',
    components: [
      { metricId: 125, offset: 0, label: '流动资产' },
      { metricId: 126, offset: 0, label: '流动负债' }
    ],
    description: '公式型指标：流动性覆盖情况，可下钻查看资产负债'
  },
  {
    id: 125,
    name: '流动资产',
    code: 'LIQUID_ASSET',
    category: '流动性',
    type: 'aggregate',
    canDrill: true,
    detailTable: 'liquid_asset_details',
    formula: 'sum(流动资产)',
    dimensions: ['dim01_custno', 'dim02_ccy'],
    unit: '万元',
    description: '聚合型指标：流动资产明细，可下钻查看资产明细'
  },
  {
    id: 126,
    name: '流动负债',
    code: 'LIQUID_LIABILITY',
    category: '流动性',
    type: 'aggregate',
    canDrill: true,
    detailTable: 'liquid_liability_details',
    formula: 'sum(流动负债)',
    dimensions: ['dim01_custno', 'dim02_ccy'],
    unit: '万元',
    description: '聚合型指标：流动负债明细，可下钻查看负债明细'
  },
  {
    id: 127,
    name: '资本充足率',
    code: 'CAR',
    category: '监管',
    type: 'formula',
    canDrill: true,
    formula: '资本净额 / 加权风险资产 × 100%',
    dimensions: ['dim01_custno', 'dim02_ccy'],
    unit: '%',
    components: [
      { metricId: 128, offset: 0, label: '资本净额' },
      { metricId: 129, offset: 0, label: '加权风险资产' }
    ],
    description: '公式型指标：资本充足情况，可下钻查看资本和资产'
  },
  {
    id: 128,
    name: '资本净额',
    code: 'CAPITAL_NET',
    category: '监管',
    type: 'aggregate',
    canDrill: true,
    detailTable: 'capital_details',
    formula: 'sum(资本净额)',
    dimensions: ['dim01_custno', 'dim02_ccy'],
    unit: '万元',
    description: '聚合型指标：资本净额明细，可下钻查看资本明细'
  },
  {
    id: 129,
    name: '加权风险资产',
    code: 'RISK_WEIGHTED_ASSET',
    category: '监管',
    type: 'aggregate',
    canDrill: true,
    detailTable: 'risk_asset_details',
    formula: 'sum(加权风险资产)',
    dimensions: ['dim01_custno', 'dim02_ccy'],
    unit: '万元',
    description: '聚合型指标：风险资产明细，可下钻查看资产明细'
  }
])

// 指标历史数据（模拟）
const metricHistoryData = {
  'BAL_AVG': [
    { date: '2024-03', value: 115000 },
    { date: '2024-04', value: 118000 },
    { date: '2024-05', value: 122000 },
    { date: '2024-06', value: 125000 },
    { date: '2024-07', value: 128000 },
    { date: '2024-08', value: 130000 },
    { date: '2024-09', value: 125000 }
  ],
  'BAL_END': [
    { date: '2024-03', value: 118000 },
    { date: '2024-04', value: 122000 },
    { date: '2024-05', value: 125000 },
    { date: '2024-06', value: 128000 },
    { date: '2024-07', value: 131000 },
    { date: '2024-08', value: 135000 },
    { date: '2024-09', value: 130000 }
  ],
  'INC_MONTH': [
    { date: '2024-03', value: 450000 },
    { date: '2024-04', value: 460000 },
    { date: '2024-05', value: 470000 },
    { date: '2024-06', value: 480000 },
    { date: '2024-07', value: 490000 },
    { date: '2024-08', value: 500000 },
    { date: '2024-09', value: 530000 }
  ],
  'NET_PROFIT': [
    { date: '2024-03', value: 80000 },
    { date: '2024-04', value: 85000 },
    { date: '2024-05', value: 90000 },
    { date: '2024-06', value: 95000 },
    { date: '2024-07', value: 100000 },
    { date: '2024-08', value: 105000 },
    { date: '2024-09', value: 120000 }
  ],
  // 新增衍生指标历史数据
  'INTEREST_INCOME': [
    { date: '2024-03', value: 280000 },
    { date: '2024-04', value: 285000 },
    { date: '2024-05', value: 290000 },
    { date: '2024-06', value: 295000 },
    { date: '2024-07', value: 300000 },
    { date: '2024-08', value: 305000 },
    { date: '2024-09', value: 310000 }
  ],
  'FEE_INCOME': [
    { date: '2024-03', value: 45000 },
    { date: '2024-04', value: 47000 },
    { date: '2024-05', value: 49000 },
    { date: '2024-06', value: 51000 },
    { date: '2024-07', value: 53000 },
    { date: '2024-08', value: 55000 },
    { date: '2024-09', value: 58000 }
  ],
  'NET_INTEREST_MARGIN': [
    { date: '2024-03', value: 2.15 },
    { date: '2024-04', value: 2.18 },
    { date: '2024-05', value: 2.20 },
    { date: '2024-06', value: 2.22 },
    { date: '2024-07', value: 2.25 },
    { date: '2024-08', value: 2.28 },
    { date: '2024-09', value: 2.30 }
  ],
  'INTEREST_EXPENSE': [
    { date: '2024-03', value: 120000 },
    { date: '2024-04', value: 122000 },
    { date: '2024-05', value: 124000 },
    { date: '2024-06', value: 126000 },
    { date: '2024-07', value: 128000 },
    { date: '2024-08', value: 130000 },
    { date: '2024-09', value: 132000 }
  ],
  'TOTAL_COST': [
    { date: '2024-03', value: 320000 },
    { date: '2024-04', value: 325000 },
    { date: '2024-05', value: 330000 },
    { date: '2024-06', value: 335000 },
    { date: '2024-07', value: 340000 },
    { date: '2024-08', value: 345000 },
    { date: '2024-09', value: 350000 }
  ],
  'COST_INCOME_RATIO': [
    { date: '2024-03', value: 71.11 },
    { date: '2024-04', value: 70.65 },
    { date: '2024-05', value: 70.21 },
    { date: '2024-06', value: 69.79 },
    { date: '2024-07', value: 69.39 },
    { date: '2024-08', value: 69.00 },
    { date: '2024-09', value: 66.04 }
  ],
  'ROA': [
    { date: '2024-03', value: 0.85 },
    { date: '2024-04', value: 0.89 },
    { date: '2024-05', value: 0.93 },
    { date: '2024-06', value: 0.97 },
    { date: '2024-07', value: 1.01 },
    { date: '2024-08', value: 1.05 },
    { date: '2024-09', value: 1.18 }
  ],
  'AVG_ASSET': [
    { date: '2024-03', value: 9400000 },
    { date: '2024-04', value: 9500000 },
    { date: '2024-05', value: 9600000 },
    { date: '2024-06', value: 9700000 },
    { date: '2024-07', value: 9800000 },
    { date: '2024-08', value: 9900000 },
    { date: '2024-09', value: 10100000 }
  ],
  'TOTAL_ASSET': [
    { date: '2024-03', value: 9350000 },
    { date: '2024-04', value: 9450000 },
    { date: '2024-05', value: 9550000 },
    { date: '2024-06', value: 9650000 },
    { date: '2024-07', value: 9750000 },
    { date: '2024-08', value: 9850000 },
    { date: '2024-09', value: 10000000 }
  ],
  'ROE': [
    { date: '2024-03', value: 8.5 },
    { date: '2024-04', value: 8.9 },
    { date: '2024-05', value: 9.3 },
    { date: '2024-06', value: 9.7 },
    { date: '2024-07', value: 10.1 },
    { date: '2024-08', value: 10.5 },
    { date: '2024-09', value: 11.8 }
  ],
  'AVG_EQUITY': [
    { date: '2024-03', value: 940000 },
    { date: '2024-04', value: 955000 },
    { date: '2024-05', value: 970000 },
    { date: '2024-06', value: 985000 },
    { date: '2024-07', value: 1000000 },
    { date: '2024-08', value: 1015000 },
    { date: '2024-09', value: 1030000 }
  ],
  'NET_EQUITY': [
    { date: '2024-03', value: 935000 },
    { date: '2024-04', value: 950000 },
    { date: '2024-05', value: 965000 },
    { date: '2024-06', value: 980000 },
    { date: '2024-07', value: 995000 },
    { date: '2024-08', value: 1010000 },
    { date: '2024-09', value: 1025000 }
  ],
  'REVENUE_GROWTH': [
    { date: '2024-03', value: 8.5 },
    { date: '2024-04', value: 9.2 },
    { date: '2024-05', value: 8.8 },
    { date: '2024-06', value: 9.5 },
    { date: '2024-07', value: 10.2 },
    { date: '2024-08', value: 9.8 },
    { date: '2024-09', value: 12.5 }
  ],
  'PROFIT_GROWTH': [
    { date: '2024-03', value: 10.2 },
    { date: '2024-04', value: 11.5 },
    { date: '2024-05', value: 9.8 },
    { date: '2024-06', value: 12.3 },
    { date: '2024-07', value: 13.5 },
    { date: '2024-08', value: 11.8 },
    { date: '2024-09', value: 18.5 }
  ],
  'WEIGHTED_RATE': [
    { date: '2024-03', value: 4.25 },
    { date: '2024-04', value: 4.28 },
    { date: '2024-05', value: 4.30 },
    { date: '2024-06', value: 4.32 },
    { date: '2024-07', value: 4.35 },
    { date: '2024-08', value: 4.38 },
    { date: '2024-09', value: 4.40 }
  ],
  'NPL_RATE': [
    { date: '2024-03', value: 1.45 },
    { date: '2024-04', value: 1.42 },
    { date: '2024-05', value: 1.40 },
    { date: '2024-06', value: 1.38 },
    { date: '2024-07', value: 1.35 },
    { date: '2024-08', value: 1.32 },
    { date: '2024-09', value: 1.28 }
  ],
  'NPL_BALANCE': [
    { date: '2024-03', value: 125000 },
    { date: '2024-04', value: 123000 },
    { date: '2024-05', value: 121000 },
    { date: '2024-06', value: 119000 },
    { date: '2024-07', value: 117000 },
    { date: '2024-08', value: 115000 },
    { date: '2024-09', value: 113000 }
  ],
  'TOTAL_LOANS': [
    { date: '2024-03', value: 8620000 },
    { date: '2024-04', value: 8660000 },
    { date: '2024-05', value: 8640000 },
    { date: '2024-06', value: 8620000 },
    { date: '2024-07', value: 8660000 },
    { date: '2024-08', value: 8710000 },
    { date: '2024-09', value: 8830000 }
  ],
  'PROVISION_COVERAGE': [
    { date: '2024-03', value: 185.5 },
    { date: '2024-04', value: 188.2 },
    { date: '2024-05', value: 190.8 },
    { date: '2024-06', value: 193.5 },
    { date: '2024-07', value: 196.2 },
    { date: '2024-08', value: 198.8 },
    { date: '2024-09', value: 202.5 }
  ],
  'LOAN_PROVISION': [
    { date: '2024-03', value: 232000 },
    { date: '2024-04', value: 231500 },
    { date: '2024-05', value: 231000 },
    { date: '2024-06', value: 230500 },
    { date: '2024-07', value: 230000 },
    { date: '2024-08', value: 229000 },
    { date: '2024-09', value: 229000 }
  ],
  'LIQUIDITY_COVERAGE': [
    { date: '2024-03', value: 125.5 },
    { date: '2024-04', value: 126.2 },
    { date: '2024-05', value: 127.0 },
    { date: '2024-06', value: 127.8 },
    { date: '2024-07', value: 128.5 },
    { date: '2024-08', value: 129.2 },
    { date: '2024-09', value: 130.0 }
  ],
  'LIQUID_ASSET': [
    { date: '2024-03', value: 1850000 },
    { date: '2024-04', value: 1880000 },
    { date: '2024-05', value: 1900000 },
    { date: '2024-06', value: 1920000 },
    { date: '2024-07', value: 1940000 },
    { date: '2024-08', value: 1960000 },
    { date: '2024-09', value: 1980000 }
  ],
  'CURRENT_LIAB': [
    { date: '2024-03', value: 1474000 },
    { date: '2024-04', value: 1490000 },
    { date: '2024-05', value: 1496000 },
    { date: '2024-06', value: 1503000 },
    { date: '2024-07', value: 1510000 },
    { date: '2024-08', value: 1517000 },
    { date: '2024-09', value: 1523000 }
  ],
  'CAPITAL_ADEQUACY': [
    { date: '2024-03', value: 13.8 },
    { date: '2024-04', value: 13.9 },
    { date: '2024-05', value: 14.1 },
    { date: '2024-06', value: 14.2 },
    { date: '2024-07', value: 14.3 },
    { date: '2024-08', value: 14.4 },
    { date: '2024-09', value: 14.5 }
  ],
  'NET_CAPITAL': [
    { date: '2024-03', value: 1180000 },
    { date: '2024-04', value: 1190000 },
    { date: '2024-05', value: 1200000 },
    { date: '2024-06', value: 1210000 },
    { date: '2024-07', value: 1220000 },
    { date: '2024-08', value: 1230000 },
    { date: '2024-09', value: 1240000 }
  ],
  'RISK_WEIGHTED_ASSET': [
    { date: '2024-03', value: 8550000 },
    { date: '2024-04', value: 8560000 },
    { date: '2024-05', value: 8510000 },
    { date: '2024-06', value: 8520000 },
    { date: '2024-07', value: 8530000 },
    { date: '2024-08', value: 8540000 },
    { date: '2024-09', value: 8550000 }
  ]
}

// 业务明细数据（模拟）
const businessDetails = {
  'revenue_details': [
    { id: 'R001', date: '2024-09-01', department: '华东区', product: '产品A', amount: 85000, salesman: '张三' },
    { id: 'R002', date: '2024-09-05', department: '华北区', product: '产品B', amount: 92000, salesman: '李四' },
    { id: 'R003', date: '2024-09-10', department: '华南区', product: '产品A', amount: 78000, salesman: '王五' },
    { id: 'R004', date: '2024-09-15', department: '华东区', product: '产品C', amount: 105000, salesman: '赵六' },
    { id: 'R005', date: '2024-09-20', department: '西南区', product: '产品B', amount: 68000, salesman: '孙七' },
    { id: 'R006', date: '2024-09-22', department: '华北区', product: '产品A', amount: 72000, salesman: '周八' }
  ],
  'profit_details': [
    { id: 'P001', date: '2024-09-01', category: '主营业务收入', amount: 450000, ratio: '93.33%' },
    { id: 'P002', date: '2024-09-01', category: '其他业务收入', amount: 30000, ratio: '6.67%' },
    { id: 'P003', date: '2024-09-02', category: '销售成本', amount: -280000, ratio: '-62.22%' },
    { id: 'P004', date: '2024-09-03', category: '销售费用', amount: -45000, ratio: '-10.00%' },
    { id: 'P005', date: '2024-09-04', category: '管理费用', amount: -30000, ratio: '-6.67%' },
    { id: 'P006', date: '2024-09-05', category: '财务费用', amount: -15000, ratio: '-3.33%' },
    { id: 'P007', date: '2024-09-06', category: '投资收益', amount: 5000, ratio: '1.11%' }
  ]
}

// 公共维度配置（应该从API获取）
const dimensions = ref([
  { code: 'dim01_custno', name: '客户号', table: 'dim_cust', field: 'custno' },
  { code: 'dim02_ccy', name: '币种', table: 'dim_ccy', field: 'ccy' },
  { code: 'dim03_custplate', name: '客户板块', table: 'dim_cust', field: 'custplate' },
  { code: 'dim04_org', name: '机构', table: 'dim_org', field: 'org_id' },
  { code: 'dim05_product', name: '产品', table: 'dim_product', field: 'product_id' }
])

// 状态管理
const searchText = ref('')
const activeTab = ref('basic')
const sqlDialogVisible = ref(false)
const templateDialogVisible = ref(false)
const previewLoading = ref(false)
const currentIndicator = ref(null)
const selectedIndicators = ref([])
const generatedSQL = ref('')

// 下钻相关状态
const drillDialogVisible = ref(false)
const drillActiveTab = ref('detail')
const currentDrillIndicator = ref(null)
const trendChartRef = ref()
let trendChart = null

// 计算属性
const basicIndicators = computed(() => {
  return allConfiguredIndicators.value.filter(ind => ind.type === 'basic')
})

const derivedIndicators = computed(() => {
  // 衍生指标包括：formula（公式型）、aggregate（聚合型）、derived（衍生型）
  return allConfiguredIndicators.value.filter(ind =>
    ind.type === 'derived' || ind.type === 'formula' || ind.type === 'aggregate'
  )
})

const filteredBasicIndicators = computed(() => {
  if (!searchText.value) return basicIndicators.value
  return basicIndicators.value.filter(ind =>
    ind.name.includes(searchText.value) || ind.code.includes(searchText.value)
  )
})

const filteredDerivedIndicators = computed(() => {
  if (!searchText.value) return derivedIndicators.value
  return derivedIndicators.value.filter(ind =>
    ind.name.includes(searchText.value) || ind.code.includes(searchText.value)
  )
})

// 计算所有已选指标的共有维度
const commonDimensions = computed(() => {
  if (selectedIndicators.value.length === 0) return []

  // 获取所有指标的维度集合
  const dimSets = selectedIndicators.value.map(ind => new Set(ind.dimensions || []))

  // 计算交集
  const commonDims = dimSets[0]
  for (let i = 1; i < dimSets.length; i++) {
    for (const dim of commonDims) {
      if (!dimSets[i].has(dim)) {
        commonDims.delete(dim)
      }
    }
  }

  // 返回维度详细信息
  return dimensions.value.filter(dim => commonDims.has(dim.code))
})

const dimensionCombos = computed(() => {
  // 简化估算，实际应该基于维度表的数据量计算
  if (commonDimensions.value.length === 0) return 0
  return commonDimensions.value.length * 100
})

// 预览数据（模拟）
const previewData = ref([
  { dim01_custno: 'C001', dim02_ccy: 'CNY', BAL_AVG_1: 125000.50, BAL_END_1: 130000.00 },
  { dim01_custno: 'C001', dim02_ccy: 'USD', BAL_AVG_1: 45000.00, BAL_END_1: 47000.00 },
  { dim01_custno: 'C002', dim02_ccy: 'CNY', BAL_AVG_1: 89000.00, BAL_END_1: 92000.00 },
  { dim01_custno: 'C002', dim02_ccy: 'EUR', BAL_AVG_1: 32000.00, BAL_END_1: 35000.00 }
])

// 方法
const handleDragStart = (event, indicator) => {
  event.dataTransfer.effectAllowed = 'copy'
  event.dataTransfer.setData('indicator', JSON.stringify(indicator))
}

const handleDrop = (event) => {
  const indicatorData = event.dataTransfer.getData('indicator')
  if (indicatorData) {
    const indicator = JSON.parse(indicatorData)
    addToSelected(indicator)
  }
}

const showIndicatorDetail = (indicator) => {
  currentIndicator.value = indicator
}

const isIndicatorSelected = (indicator) => {
  return selectedIndicators.value.some(ind => ind.id === indicator.id)
}

const addToSelected = (indicator) => {
  if (isIndicatorSelected(indicator)) {
    ElMessage.warning('该指标已添加，如需多次使用请设置不同别名')
    return
  }

  const uniqueId = `${indicator.code}_${Date.now()}`
  selectedIndicators.value.push({
    ...indicator,
    uniqueId,
    alias: `${indicator.code}_${selectedIndicators.value.length + 1}`,
    timeRange: []
  })

  ElMessage.success(`已添加: ${indicator.name}`)
}

const removeIndicator = (index) => {
  selectedIndicators.value.splice(index, 1)
  ElMessage.success('已移除指标')
}

const clearAll = () => {
  ElMessageBox.confirm('确定要清空所有已选指标吗？', '提示', {
    type: 'warning'
  }).then(() => {
    selectedIndicators.value = []
    ElMessage.success('已清空')
  })
}

const getDimensionName = (code) => {
  const dim = dimensions.value.find(d => d.code === code)
  return dim ? dim.name : code
}

const formatValue = (value) => {
  if (value === null || value === undefined) return '-'
  if (typeof value === 'number') {
    return value.toLocaleString('zh-CN', { maximumFractionDigits: 2 })
  }
  return value
}

const refreshPreview = () => {
  previewLoading.value = true
  setTimeout(() => {
    previewLoading.value = false
    ElMessage.success('数据已刷新')
  }, 1000)
}

const handleTimeRangeChange = () => {
  // 时间区间变化时更新预览数据
}

const generateFullSQL = () => {
  if (selectedIndicators.value.length === 0) {
    return ''
  }

  // 1. 生成维度主表（CROSS JOIN）
  const dimTables = [...new Set(commonDimensions.value.map(d => d.table))]

  const mainSelectFields = commonDimensions.value.map(d => {
    return `main.${d.field}`
  }).join(',\n\t')

  const mainSQL = `SELECT\n\t${commonDimensions.value.map(d => `${d.table}.${d.field}`).join(',\n\t')}\n\nFROM (\n\t${dimTables.map(table => `SELECT ${table}.* FROM ${table}`).join('\n\tCROSS JOIN\n\t')}\n) main`

  // 2. 生成每个指标的LEFT JOIN
  const joins = selectedIndicators.value.map((ind, idx) => {
    const indicatorNum = idx + 1
    const dimFields = (ind.dimensions || [])
      .filter(d => commonDimensions.value.some(cd => cd.code === d))
      .map(d => {
        const dim = dimensions.value.find(dim => dim.code === d)
        return dim.field
      })

    const joinConditions = dimFields.map(f => `main.${f} = indicator${indicatorNum}.${f}`).join('\n\tAND ')

    return `LEFT JOIN (\n\tSELECT\n\t\t${dimFields.join(',\n\t\t')},\n\t\t${ind.formula} AS ${ind.alias}\n\tFROM ${ind.sourceTable}\n\tWHERE data_date BETWEEN '2023-01-01' AND '2023-01-31'\n\tGROUP BY ${dimFields.join(', ')}\n) indicator${indicatorNum}\n\tON ${joinConditions}`
  }).join('\n\n')

  // 3. 最终SELECT
  const selectFields = [
    ...commonDimensions.value.map(d => `main.${d.field}`),
    ...selectedIndicators.value.map((ind, idx) => `indicator${idx + 1}.${ind.alias}`)
  ]

  return `SELECT\n\t${selectFields.join(',\n\t')}\n${mainSQL}\n${joins}`
}

const generateSQL = () => {
  if (selectedIndicators.value.length === 0) {
    ElMessage.warning('请先添加指标')
    return
  }
  generatedSQL.value = generateFullSQL()
  sqlDialogVisible.value = true
}

const copySQL = () => {
  navigator.clipboard.writeText(generatedSQL.value)
  ElMessage.success('SQL已复制到剪贴板')
}

const executeSQL = () => {
  ElMessage.success('正在执行SQL查询...')
  sqlDialogVisible.value = false
  // TODO: 实现SQL执行功能
}

const exportSQL = () => {
  const blob = new Blob([generatedSQL.value], { type: 'text/plain' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = `宽表查询_${new Date().getTime()}.sql`
  a.click()
  URL.revokeObjectURL(url)
  ElMessage.success('SQL文件已导出')
}

const saveAsTemplate = () => {
  if (selectedIndicators.value.length === 0) {
    ElMessage.warning('请先添加指标')
    return
  }
  ElMessage.info('模板保存功能开发中')
}

// ============ 下钻功能方法 ============

// 打开指标下钻对话框
const showIndicatorDrillDialog = (indicator) => {
  currentDrillIndicator.value = indicator
  drillDialogVisible.value = true
  drillActiveTab.value = 'detail'

  // 如果有历史数据，延迟初始化图表
  if (metricHistoryData[indicator.code]) {
    nextTick(() => {
      setTimeout(() => {
        initTrendChart(indicator)
      }, 300)
    })
  }
}

// 获取子指标列表
const getChildIndicators = (indicator) => {
  if (!indicator.components || indicator.components.length === 0) {
    return []
  }

  return indicator.components.map(comp => {
    const childMetric = allConfiguredIndicators.value.find(m => m.id === comp.metricId)
    if (!childMetric) {
      return null
    }

    // 计算实际数据日期
    const dataDate = getDataDateByOffset('2024-09', comp.offset)

    return {
      ...childMetric,
      dataDate,
      value: getMetricValueByOffset(childMetric.code, comp.offset, '2024-09')
    }
  }).filter(item => item !== null)
}

// 根据偏移量计算实际日期
const getDataDateByOffset = (baseDate, offset) => {
  const [year, month] = baseDate.split('-').map(Number)
  const date = new Date(year, month - 1 + offset, 1)
  const newYear = date.getFullYear()
  const newMonth = String(date.getMonth() + 1).padStart(2, '0')
  return `${newYear}-${newMonth}`
}

// 获取指标在指定偏移量的数值
const getMetricValueByOffset = (metricCode, offset, baseDate = '2024-09') => {
  const actualDate = getDataDateByOffset(baseDate, offset)
  const historyData = metricHistoryData[metricCode]
  if (!historyData) return 0

  const monthData = historyData.find(d => d.date === actualDate)
  return monthData ? monthData.value : 0
}

// 获取业务明细数据
const getBusinessDetails = (detailTableName) => {
  return businessDetails[detailTableName] || []
}

// 获取指标类型标签颜色
const getMetricTypeTag = (type) => {
  const typeMap = {
    formula: 'danger',
    aggregate: 'warning',
    basic: 'success'
  }
  return typeMap[type] || 'info'
}

// 获取指标类型名称
const getMetricTypeName = (type) => {
  const typeMap = {
    formula: '公式型',
    aggregate: '聚合型',
    basic: '基础型'
  }
  return typeMap[type] || type
}

// 继续下钻到子指标
const drillToChild = (childIndicator) => {
  showIndicatorDrillDialog(childIndicator)
}

// 初始化趋势图表
const initTrendChart = (indicator) => {
  if (!trendChartRef.value) return

  if (trendChart) {
    trendChart.dispose()
  }

  trendChart = echarts.init(trendChartRef.value)

  const historyData = metricHistoryData[indicator.code] || []

  const option = {
    tooltip: {
      trigger: 'axis',
      formatter: (params) => {
        const param = params[0]
        return `${param.name}<br/>数值: ${formatValue(param.value)}`
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: historyData.map(d => d.date),
      axisLabel: {
        rotate: 45
      }
    },
    yAxis: {
      type: 'value'
    },
    series: [{
      name: '数值',
      type: 'line',
      data: historyData.map(d => d.value),
      smooth: true,
      lineStyle: {
        width: 3,
        color: '#409eff'
      },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(64, 158, 255, 0.5)' },
          { offset: 1, color: 'rgba(64, 158, 255, 0.1)' }
        ])
      },
      itemStyle: {
        color: '#409eff'
      }
    }]
  }

  trendChart.setOption(option)
}

// 组件卸载时清理图表
onUnmounted(() => {
  if (trendChart) {
    trendChart.dispose()
  }
})
</script>

<style scoped lang="scss">
.indicator-market-page {
  padding: 20px;

  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    padding: 16px 20px;
    background: #fff;
    border-radius: 8px;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);

    h2 {
      margin: 0;
      font-size: 20px;
      font-weight: 600;
      color: #333;
    }

    .header-actions {
      display: flex;
      gap: 12px;
    }
  }

  .usage-tips {
    p {
      margin: 4px 0;
      font-size: 14px;
    }
  }

  .workspace {
    .full-height {
      height: calc(100vh - 380px);

      :deep(.el-card__body) {
        height: calc(100% - 60px);
        overflow-y: auto;
      }
    }

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
  }

  .indicator-list {
    max-height: calc(100vh - 450px);
    overflow-y: auto;

    .indicator-item {
      background: #f9f9f9;
      border: 1px solid #e4e7ed;
      border-radius: 6px;
      padding: 12px;
      margin-bottom: 10px;
      cursor: grab;
      transition: all 0.3s;

      &:hover {
        border-color: #409eff;
        box-shadow: 0 2px 8px rgba(64, 158, 255, 0.2);
        transform: translateX(4px);
      }

      .indicator-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 8px;
      }

      .indicator-info {
        .name {
          font-size: 14px;
          font-weight: 600;
          color: #333;
          margin-bottom: 4px;
        }

        .code {
          font-size: 12px;
          color: #909399;
        }
      }

      .indicator-meta {
        margin-top: 8px;

        .formula {
          display: block;
          font-size: 11px;
          color: #666;
          font-family: monospace;
          margin-top: 4px;
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;
        }
      }
    }
  }

  .section {
    margin-bottom: 20px;

    .section-title {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 12px;
      font-size: 14px;
      font-weight: 600;
      color: #333;
    }
  }

  .dimension-display {
    min-height: 60px;
    display: flex;
    flex-wrap: wrap;
    padding: 12px;
    background: #f5f7fa;
    border-radius: 6px;
    align-items: center;

    .dim-source {
      font-size: 11px;
      color: #909399;
      margin-left: 4px;
    }
  }

  .drop-zone {
    .drop-area {
      min-height: 200px;
      border: 2px dashed #dcdfe6;
      border-radius: 8px;
      padding: 16px;
      transition: all 0.3s;

      &.is-empty {
        display: flex;
        align-items: center;
        justify-content: center;
        background: #fafafa;

        .empty-hint {
          text-align: center;
          color: #909399;

          p {
            margin: 8px 0 0;
            font-size: 14px;

            &.hint-text {
              font-size: 12px;
              color: #C0C4CC;
            }
          }
        }
      }

      &:not(.is-empty) {
        background: #fff;
      }
    }
  }

  .selected-indicators {
    .selected-indicator-item {
      background: #f5f7fa;
      border: 1px solid #e4e7ed;
      border-radius: 6px;
      padding: 12px;
      margin-bottom: 10px;

      .item-header {
        display: flex;
        align-items: center;
        gap: 8px;
        margin-bottom: 12px;
        padding-bottom: 8px;
        border-bottom: 1px solid #e4e7ed;

        .name {
          flex: 1;
          font-weight: 600;
          font-size: 14px;
        }
      }

      .item-body {
        .row {
          display: flex;
          align-items: center;
          gap: 8px;
          margin-bottom: 8px;

          &:last-child {
            margin-bottom: 0;
          }

          .label {
            min-width: 70px;
            font-size: 13px;
            color: #606266;
          }

          .formula-text {
            font-size: 12px;
            color: #606266;
            background: #f5f7fa;
            padding: 2px 6px;
            border-radius: 4px;
          }

          .help-text {
            font-size: 12px;
            color: #909399;
          }
        }
      }
    }
  }

  .indicator-detail {
    .formula-code {
      background: #f5f7fa;
      padding: 4px 8px;
      border-radius: 4px;
      font-size: 12px;
    }
  }

  .preview-table {
    .highlight {
      color: #409eff;
      font-weight: 500;
    }
  }

  .sql-dialog {
    .sql-actions {
      margin-top: 16px;
      display: flex;
      gap: 12px;
    }
  }

  // 下钻对话框样式
  .drill-dialog-content {
    min-height: 500px;

    .formula-box {
      background: linear-gradient(135deg, #f5f7fa 0%, #e8ecf3 100%);
      padding: 20px 25px;
      border-radius: 10px;
      margin-bottom: 30px;
      border-left: 5px solid #409eff;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);

      .formula-label {
        font-size: 14px;
        color: #666;
        margin-bottom: 8px;
        font-weight: 500;
      }

      .formula-content {
        font-size: 18px;
        color: #333;
        font-weight: 600;
        font-family: 'Courier New', monospace;
      }
    }

    .drill-section {
      margin-bottom: 20px;

      .section-title {
        font-size: 18px;
        font-weight: 600;
        color: #333;
        margin-bottom: 15px;
        padding-bottom: 10px;
        border-bottom: 2px solid #409eff;
      }
    }

    .no-drill-hint {
      text-align: center;
      padding: 60px 20px;
      color: #999;
      font-size: 16px;
    }

    .chart-container {
      width: 100%;
      height: 400px;
      background: #f8f9fa;
      border-radius: 12px;
      padding: 20px;
    }
  }

  // 指标卡片下钻提示样式
  .indicator-item {
    .drill-hint {
      margin-top: 8px;
      font-size: 11px;
      color: #999;
      text-align: center;

      &.can-drill {
        color: #409eff;
        font-weight: 500;
      }
    }
  }
}
</style>
