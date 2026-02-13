<template>
  <div class="metric-list-container">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <h2 class="page-title">指标管理</h2>
      </div>
      <div class="header-right">
        <el-button type="primary" @click="goToEdit()">
          <el-icon><Plus /></el-icon>
          新建指标
        </el-button>
      </div>
    </div>

    <!-- 主内容区域 -->
    <div class="content-layout">
      <!-- 左侧分类树 -->
      <div class="category-tree-panel">
        <div class="panel-header">
          <h3>指标分类</h3>
          <el-dropdown trigger="click" @command="handleCategoryCommand">
            <el-icon class="add-icon"><Plus /></el-icon>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="add-root">添加根分类</el-dropdown-item>
                <el-dropdown-item command="add-child" :disabled="!selectedCategory || selectedCategory.id === 'favorites'">添加子分类</el-dropdown-item>
                <el-dropdown-item command="edit" :disabled="!selectedCategory || selectedCategory.id === 'all' || selectedCategory.id === 'favorites'">编辑分类</el-dropdown-item>
                <el-dropdown-item command="delete" :disabled="!selectedCategory || selectedCategory.id === 'all' || selectedCategory.id === 'favorites'" divided>删除分类</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>

        <el-tree
          ref="categoryTreeRef"
          :data="categoryTree"
          :props="treeProps"
          :highlight-current="true"
          :expand-on-click-node="false"
          node-key="id"
          default-expand-all
          draggable
          :allow-drop="allowDrop"
          @node-click="handleNodeClick"
          @node-drop="handleNodeDrop"
          class="category-tree"
        >
          <template #default="{ node, data }">
            <div class="tree-node">
              <span class="node-label">
                <el-icon v-if="data.isFavorite" class="favorite-node-icon"><StarFilled /></el-icon>
                {{ node.label }}
              </span>
              <span class="node-count">({{ data.count || 0 }})</span>
            </div>
          </template>
        </el-tree>

        <!-- 维度管理入口 -->
        <div class="dimension-management-entry">
          <el-divider style="margin: 12px 0" />
          <el-button @click="goToDimensionManagement" style="width: 100%">
            <el-icon><Grid /></el-icon>
            <span>公共维度管理</span>
          </el-button>
        </div>
      </div>

      <!-- 右侧指标列表 -->
      <div class="metrics-panel">
        <!-- 筛选区域 -->
        <div class="filter-section">
          <div class="filter-left">
            <!-- 指标类型筛选 -->
            <el-select v-model="filters.type" placeholder="指标类型" clearable style="width: 140px">
              <el-option label="全部" value="" />
              <el-option label="基础型" value="basic" />
              <el-option label="聚合型" value="aggregated" />
              <el-option label="公式型" value="formula" />
            </el-select>

            <!-- 状态筛选 -->
            <el-select v-model="filters.status" placeholder="状态" clearable style="width: 120px">
              <el-option label="已发布" value="published" />
              <el-option label="草稿" value="draft" />
              <el-option label="已下线" value="offline" />
            </el-select>

            <!-- 搜索 -->
            <el-input
              v-model="filters.keyword"
              placeholder="搜索指标名称或编码"
              prefix-icon="Search"
              clearable
              style="width: 280px"
            />
          </div>

          <div class="filter-right">
            <el-button-group>
              <el-button :type="viewMode === 'card' ? 'primary' : ''" @click="viewMode = 'card'">
                <el-icon><Grid /></el-icon>
              </el-button>
              <el-button :type="viewMode === 'list' ? 'primary' : ''" @click="viewMode = 'list'">
                <el-icon><List /></el-icon>
              </el-button>
            </el-button-group>
          </div>
        </div>

        <!-- 当前分类标题 -->
        <div class="current-category">
          <h3>{{ currentCategoryName }}</h3>
          <span class="category-path">{{ currentCategoryPath }}</span>
        </div>

        <!-- 指标卡片视图 -->
        <div v-if="viewMode === 'card'" class="metric-cards">
          <div class="metric-card" v-for="metric in pagedMetrics" :key="metric.id" @click="showMetricDetail(metric)">
            <div class="card-header" @click.stop>
              <div class="metric-type" :class="`type-${metric.type}`">
                {{ getTypeName(metric.type) }}
              </div>
              <div class="card-actions">
                <el-icon
                  :class="['favorite-btn', { 'is-favorited': isMetricFavorited(metric.id) }]"
                  @click="toggleMetricFavorite(metric)"
                  title="收藏"
                >
                  <StarFilled v-if="isMetricFavorited(metric.id)" />
                  <Star v-else />
                </el-icon>
                <el-dropdown @command="(cmd) => handleCardAction(cmd, metric)">
                  <el-icon class="more-btn"><MoreFilled /></el-icon>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item command="edit">编辑</el-dropdown-item>
                      <el-dropdown-item command="copy">复制</el-dropdown-item>
                      <el-dropdown-item v-if="metric.status === 'draft' || metric.status === 'offline'" command="publish">发布</el-dropdown-item>
                      <el-dropdown-item v-if="metric.status === 'published'" command="offline">下线</el-dropdown-item>
                      <el-dropdown-item divided command="delete">删除</el-dropdown-item>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
              </div>
            </div>

            <div class="card-body">
              <h3 class="metric-name">{{ metric.name }}</h3>
              <p class="metric-code">{{ metric.code }}</p>
              <p class="metric-desc">{{ metric.description }}</p>
              <div class="category-tag">
                <el-icon><Folder /></el-icon>
                <span>{{ metric.categoryPath }}</span>
              </div>

              <div class="metric-meta">
                <div class="meta-item">
                  <el-icon><User /></el-icon>
                  <span>{{ metric.owner }}</span>
                </div>
                <div class="meta-item">
                  <el-icon><Calendar /></el-icon>
                  <span>{{ metric.updateTime }}</span>
                </div>
              </div>
            </div>

            <div class="card-footer">
              <el-tag :type="getStatusTagType(metric.status)" size="small">
                {{ getStatusLabel(metric.status) }}
              </el-tag>
              <div class="metric-stats">
                <span><el-icon><View /></el-icon> {{ metric.views }}</span>
                <span><el-icon><Star /></el-icon> {{ metric.favorites }}</span>
              </div>
            </div>
          </div>
        </div>

        <!-- 分页组件（卡片视图） -->
        <div v-if="viewMode === 'card'" class="pagination-wrapper">
          <el-pagination
            v-model:current-page="pagination.currentPage"
            v-model:page-size="pagination.pageSize"
            :page-sizes="[12, 24, 48, 96]"
            :total="filteredMetrics.length"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="handleSizeChange"
            @current-change="handlePageChange"
          />
        </div>

        <!-- 指标列表视图 -->
        <el-table v-else :data="pagedMetrics" style="width: 100%">
          <el-table-column prop="name" label="指标名称" width="200" />
          <el-table-column prop="code" label="指标编码" width="180" />
          <el-table-column label="分类" width="200">
            <template #default="{ row }">
              <span class="category-cell">
                <el-icon><Folder /></el-icon>
                {{ row.categoryPath }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="类型" width="120">
            <template #default="{ row }">
              <el-tag :type="getTypeColor(row.type)" size="small">{{ getTypeName(row.type) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="description" label="描述" show-overflow-tooltip />
          <el-table-column prop="owner" label="责任人" width="120" />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getStatusTagType(row.status)" size="small">
                {{ getStatusLabel(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="updateTime" label="更新时间" width="180" />
          <el-table-column label="操作" width="280" fixed="right">
            <template #default="{ row }">
              <el-button v-if="row.status !== 'published'" text type="primary" size="small" @click="goToEdit(row.id)">编辑</el-button>
              <el-button v-else text type="info" size="small" @click="handleEditPublished(row)">编辑</el-button>
              <el-button text type="primary" size="small" @click="copyMetric(row)">复制</el-button>
              <el-button v-if="row.status === 'published'" text type="warning" size="small" @click="offlineMetric(row)">下线</el-button>
              <el-button v-else text type="success" size="small" @click="publishMetric(row)">发布</el-button>
              <el-button text type="danger" size="small" @click="deleteMetric(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <!-- 分页组件（列表视图） -->
        <div v-if="viewMode === 'list'" class="pagination-wrapper">
          <el-pagination
            v-model:current-page="pagination.currentPage"
            v-model:page-size="pagination.pageSize"
            :page-sizes="[10, 20, 50, 100]"
            :total="filteredMetrics.length"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="handleSizeChange"
            @current-change="handlePageChange"
          />
        </div>
      </div>
    </div>

    <!-- 分类管理对话框 -->
    <el-dialog v-model="showCategoryDialog" :title="categoryDialogTitle" width="500px">
      <el-form :model="categoryForm" label-width="100px">
        <el-form-item label="分类名称" required>
          <el-input v-model="categoryForm.name" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="categoryForm.sort" :min="0" placeholder="排序号" style="width: 100%" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="categoryForm.description" type="textarea" :rows="3" placeholder="请输入描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCategoryDialog = false">取消</el-button>
        <el-button type="primary" @click="saveCategory">确定</el-button>
      </template>
    </el-dialog>

    <!-- 指标详情对话框 -->
    <el-dialog v-model="showMetricDetailDialog" :title="currentMetric?.name" width="1200px" class="metric-detail-dialog">
      <el-tabs v-model="detailActiveTab" type="border-card">
        <!-- 基本信息 -->
        <el-tab-pane label="基本信息" name="basic">
          <div class="detail-basic">
            <!-- 基础属性 -->
            <div class="info-section">
              <h4 class="section-title">基础属性</h4>
              <el-descriptions :column="2" border>
                <el-descriptions-item label="指标名称">{{ currentMetric?.name }}</el-descriptions-item>
                <el-descriptions-item label="指标编码">{{ currentMetric?.code }}</el-descriptions-item>
                <el-descriptions-item label="指标类型">
                  <el-tag :type="getTypeColor(currentMetric?.type)">{{ getTypeName(currentMetric?.type) }}</el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="数据类型">DECIMAL(18,2)</el-descriptions-item>
                <el-descriptions-item label="单位">元</el-descriptions-item>
                <el-descriptions-item label="币种">CNY</el-descriptions-item>
                <el-descriptions-item label="描述" :span="2">{{ currentMetric?.description }}</el-descriptions-item>
              </el-descriptions>
            </div>

            <!-- 管理属性 -->
            <div class="info-section">
              <h4 class="section-title">管理属性</h4>
              <el-descriptions :column="2" border>
                <el-descriptions-item label="责任人">{{ currentMetric?.owner }}</el-descriptions-item>
                <el-descriptions-item label="状态">
                  <el-tag :type="getStatusTagType(currentMetric?.status)">
                    {{ getStatusLabel(currentMetric?.status) }}
                  </el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="创建时间">2024-01-01 10:00:00</el-descriptions-item>
                <el-descriptions-item label="更新时间">{{ currentMetric?.updateTime }}</el-descriptions-item>
                <el-descriptions-item label="所属部门">数据中台</el-descriptions-item>
                <el-descriptions-item label="数据分级">
                  <el-tag type="warning">L2</el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="浏览次数">{{ currentMetric?.views }}</el-descriptions-item>
                <el-descriptions-item label="收藏次数">{{ currentMetric?.favorites }}</el-descriptions-item>
                <el-descriptions-item label="标签" :span="2">
                  <el-tag v-for="tag in ['销售', '核心指标', '实时']" :key="tag" size="small" style="margin-right: 8px;">{{ tag }}</el-tag>
                </el-descriptions-item>
              </el-descriptions>
            </div>

            <!-- 计算配置 -->
            <div class="info-section">
              <h4 class="section-title">计算配置</h4>
              <el-descriptions :column="2" border>
                <el-descriptions-item label="来源表" :span="2">dw_sales_order_fact（销售订单事实表）</el-descriptions-item>
                <el-descriptions-item label="来源字段">order_amount</el-descriptions-item>
                <el-descriptions-item label="聚合方式">SUM</el-descriptions-item>
                <el-descriptions-item label="计算粒度">天</el-descriptions-item>
                <el-descriptions-item label="数据延迟">T+1</el-descriptions-item>
                <el-descriptions-item label="时间维度">order_date</el-descriptions-item>
                <el-descriptions-item label="关联维度" :span="2">region（地区）、channel（渠道）、category（商品类目）</el-descriptions-item>
                <el-descriptions-item label="过滤条件" :span="2">
                  <div class="filter-conditions">
                    <!-- 第一层：满足以下所有条件 -->
                    <div class="filter-group">
                      <div class="filter-group-header">
                        <el-tag type="primary" size="small">AND</el-tag>
                        <span class="filter-group-label">满足以下所有条件</span>
                      </div>
                      <div class="filter-group-body">
                        <div class="filter-item">
                          <span class="filter-field">order_status</span>
                          <span class="filter-operator">=</span>
                          <span class="filter-value">'completed'</span>
                        </div>
                        <div class="filter-item">
                          <span class="filter-field">is_deleted</span>
                          <span class="filter-operator">=</span>
                          <span class="filter-value">0</span>
                        </div>
                        <!-- 第二层：满足以下任意条件（嵌套） -->
                        <div class="filter-group nested">
                          <div class="filter-group-header">
                            <el-tag type="warning" size="small">OR</el-tag>
                            <span class="filter-group-label">满足以下任意条件</span>
                          </div>
                          <div class="filter-group-body">
                            <div class="filter-item">
                              <span class="filter-field">payment_method</span>
                              <span class="filter-operator">IN</span>
                              <span class="filter-value">('alipay', 'wechat')</span>
                            </div>
                            <div class="filter-item">
                              <span class="filter-field">payment_status</span>
                              <span class="filter-operator">=</span>
                              <span class="filter-value">'paid'</span>
                            </div>
                          </div>
                        </div>
                        <div class="filter-item">
                          <span class="filter-field">order_amount</span>
                          <span class="filter-operator">&gt;=</span>
                          <span class="filter-value">0</span>
                        </div>
                      </div>
                    </div>
                  </div>
                </el-descriptions-item>
                <el-descriptions-item label="计算公式" :span="2">
                  <code class="formula-code">SUM(order_amount) WHERE (order_status = 'completed' AND is_deleted = 0 AND (payment_method IN ('alipay', 'wechat') OR payment_status = 'paid') AND order_amount >= 0)</code>
                </el-descriptions-item>
              </el-descriptions>
            </div>
          </div>
        </el-tab-pane>

        <!-- 数据预览 -->
        <el-tab-pane label="数据预览" name="preview">
          <div class="detail-preview">
            <div class="chart-type-selector" style="display: flex; justify-content: flex-end; margin-bottom: 16px;">
              <el-select v-model="previewChartType" size="default" style="width: 200px">
                <el-option label="表格" value="table" />
                <el-option label="柱状图" value="bar" />
                <el-option label="折线图" value="line" />
                <el-option label="饼图" value="pie" />
              </el-select>
            </div>

            <!-- 表格预览 -->
            <div v-if="previewChartType === 'table'" class="preview-table">
              <el-table :data="mockPreviewData" border stripe height="400">
                <el-table-column prop="date" label="日期" width="120" />
                <el-table-column prop="region" label="地区" width="100" />
                <el-table-column prop="dimension1" label="维度1" width="120" />
                <el-table-column prop="dimension2" label="维度2" width="120" />
                <el-table-column prop="value" label="指标值" width="150" fixed="right" />
              </el-table>
            </div>

            <!-- 图表预览 -->
            <div v-else class="preview-chart">
              <div ref="chartRef" class="chart-container"></div>
            </div>
          </div>
        </el-tab-pane>

        <!-- 血缘分析 -->
        <el-tab-pane label="血缘分析" name="lineage">
          <div class="detail-lineage">
            <el-alert
              title="血缘关系说明"
              type="info"
              :closable="false"
              style="margin-bottom: 16px"
            >
              从上游数据源到下游应用的全链路血缘关系
            </el-alert>

            <!-- 血缘图 -->
            <div class="lineage-graph">
              <div class="lineage-node" v-for="node in lineageData" :key="node.id" :class="`node-${node.type}`">
                <div class="node-header">
                  <el-icon v-if="node.type === 'source'"><Connection /></el-icon>
                  <el-icon v-else-if="node.type === 'table'"><Grid /></el-icon>
                  <el-icon v-else-if="node.type === 'field'"><Key /></el-icon>
                  <el-icon v-else><Management /></el-icon>
                  <span>{{ node.label }}</span>
                </div>
                <div class="node-content">
                  <div class="node-name">{{ node.name }}</div>
                  <div class="node-detail">{{ node.detail }}</div>
                </div>
              </div>
              <div class="lineage-connections">
                <div v-for="(conn, index) in lineageConnections" :key="index" class="connection-arrow">
                  ↓
                </div>
              </div>
            </div>

            <!-- 详细信息表格 -->
            <div class="lineage-detail-table">
              <h4>血缘详细信息</h4>
              <el-table :data="lineageDetailData" border>
                <el-table-column prop="level" label="层级" width="100" />
                <el-table-column prop="type" label="类型" width="120">
                  <template #default="{ row }">
                    <el-tag :type="getLineageTypeColor(row.type)" size="small">{{ row.type }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="name" label="名称" />
                <el-table-column prop="code" label="编码" width="200" />
                <el-table-column prop="description" label="说明" />
              </el-table>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
      <template #footer>
        <div style="flex: 1"></div>
        <el-button @click="showMetricDetailDialog = false">关闭</el-button>
        <el-button type="primary" @click="goToEdit(currentMetric?.id)">
          <el-icon><Edit /></el-icon> 编辑此指标
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted, onUnmounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts'
import {
  Plus, Search, Grid, List, MoreFilled, Folder, User, Calendar, View, Star,
  Edit, TrendCharts, Connection, Key, Management
} from '@element-plus/icons-vue'

const router = useRouter()
const viewMode = ref('card')
const showCategoryDialog = ref(false)
const categoryDialogTitle = ref('')
const selectedCategory = ref(null)

// 收藏功能
const favoriteMetrics = ref([1, 2]) // 模拟已收藏的指标ID列表

// 初始化收藏节点数量
onMounted(() => {
  updateFavoriteCount()
})

// 详情对话框
const showMetricDetailDialog = ref(false)
const currentMetric = ref(null)
const detailActiveTab = ref('basic')
const previewChartType = ref('table')
const chartRef = ref(null)
let chartInstance = null

// 模拟预览数据
const mockPreviewData = ref([
  { date: '2024-01-01', region: '华东', value: 125000.00, dimension1: '上海', dimension2: '线上渠道' },
  { date: '2024-01-02', region: '华东', value: 138500.00, dimension1: '上海', dimension2: '线上渠道' },
  { date: '2024-01-03', region: '华东', value: 142000.00, dimension1: '杭州', dimension2: '线下门店' },
  { date: '2024-01-04', region: '华北', value: 98600.00, dimension1: '北京', dimension2: '线上渠道' },
  { date: '2024-01-05', region: '华北', value: 105500.00, dimension1: '北京', dimension2: '线下门店' },
  { date: '2024-01-06', region: '华南', value: 178000.00, dimension1: '深圳', dimension2: '线上渠道' },
  { date: '2024-01-07', region: '华南', value: 156800.00, dimension1: '广州', dimension2: '线下门店' },
  { date: '2024-01-08', region: '华东', value: 145000.00, dimension1: '南京', dimension2: '线上渠道' }
])

// 血缘数据
const lineageData = ref([
  { id: 1, type: 'source', label: '数据源', name: 'MySQL-业务库', detail: '数据库实例' },
  { id: 2, type: 'table', label: '数据表', name: 'dw_sales_order_fact', detail: '销售订单事实表' },
  { id: 3, type: 'field', label: '字段', name: 'order_amount', detail: '订单金额字段' },
  { id: 4, type: 'metric', label: '指标', name: '总销售额', detail: '聚合型指标' }
])

// 血缘详细信息
const lineageDetailData = ref([
  { level: '1', type: '数据源', name: 'MySQL-业务库', code: 'db_business_001', description: '业务系统主数据库' },
  { level: '2', type: '数据表', name: 'dw_sales_order_fact', code: 'tbl_dw_sales_fact', description: '销售订单事实表，每日增量更新' },
  { level: '3', type: '字段', name: 'order_amount', code: 'fld_order_amt', description: '订单金额，单位：元' },
  { level: '4', type: '指标', name: '销售额', code: 'sales_amount', description: '统计周期内的订单总金额' }
])

// 血缘连接关系
const lineageConnections = ref([
  { from: 1, to: 2 },
  { from: 2, to: 3 },
  { from: 3, to: 4 }
])

// 分页
const pagination = ref({
  currentPage: 1,
  pageSize: 12
})

const categoryTreeRef = ref(null)

// 筛选条件
const filters = ref({
  type: '',
  status: '',
  keyword: ''
})

// 树形组件配置
const treeProps = {
  children: 'children',
  label: 'name',
  disabled: 'disabled'
}

// 当前选中的分类
const currentCategoryId = ref('all')
const currentCategoryName = computed(() => {
  const node = findNodeById(categoryTree.value, currentCategoryId.value)
  return node ? node.name : '全部指标'
})

const currentCategoryPath = computed(() => {
  if (currentCategoryId.value === 'all') return ''
  const path = getNodePath(categoryTree.value, currentCategoryId.value)
  return path.map(n => n.name).join(' > ')
})

// 指标分类树（多级结构）
const categoryTree = ref([
  {
    id: 'all',
    name: '全部指标',
    count: 6,
    disabled: true,
    children: [
      {
        id: 'favorites',
        name: '我的收藏',
        count: 0,
        sort: 0,
        isFavorite: true
      },
      {
        id: 'sales',
        name: '销售分析',
        count: 3,
        sort: 1,
        children: [
          {
            id: 'sales-amount',
            name: '销售额相关',
            count: 2,
            sort: 1,
            children: [
              { id: 'sales-amount-total', name: '总销售额', count: 1, sort: 1 },
              { id: 'sales-amount-online', name: '线上销售额', count: 1, sort: 2 }
            ]
          },
          {
            id: 'sales-order',
            name: '订单相关',
            count: 1,
            sort: 2
          }
        ]
      },
      {
        id: 'user',
        name: '用户分析',
        count: 2,
        sort: 2,
        children: [
          { id: 'user-growth', name: '用户增长', count: 1, sort: 1 },
          { id: 'user-active', name: '用户活跃', count: 1, sort: 2 }
        ]
      },
      {
        id: 'finance',
        name: '财务分析',
        count: 1,
        sort: 3
      }
    ]
  }
])

// 模拟指标数据
const metrics = ref([
  {
    id: 1,
    name: '订单状态',
    code: 'order_status',
    type: 'basic',
    categoryPath: '销售分析 > 订单相关',
    categoryId: 'sales-order',
    description: '订单当前状态字段直接展示',
    owner: '张三',
    status: 'published',
    views: 1234,
    favorites: 56,
    updateTime: '2024-01-08 14:30'
  },
  {
    id: 2,
    name: '总销售额',
    code: 'total_sales',
    type: 'aggregated',
    categoryPath: '销售分析 > 销售额相关',
    categoryId: 'sales-amount',
    description: 'SUM(订单金额) 按日期分组',
    owner: '李四',
    status: 'published',
    views: 892,
    favorites: 34,
    updateTime: '2024-01-07 10:15'
  },
  {
    id: 3,
    name: '客单价',
    code: 'avg_order_value',
    type: 'formula',
    categoryPath: '销售分析 > 销售额相关',
    categoryId: 'sales-amount',
    description: '销售额 / 订单数',
    owner: '王五',
    status: 'published',
    views: 567,
    favorites: 23,
    updateTime: '2024-01-06 16:45'
  },
  {
    id: 4,
    name: '用户等级',
    code: 'user_level',
    type: 'basic',
    categoryPath: '用户分析 > 用户增长',
    categoryId: 'user-growth',
    description: '用户等级字段直接展示',
    owner: '赵六',
    status: 'draft',
    views: 0,
    favorites: 0,
    updateTime: '2024-01-05 09:20'
  },
  {
    id: 5,
    name: '新增用户数',
    code: 'new_users',
    type: 'aggregated',
    categoryPath: '用户分析 > 用户活跃',
    categoryId: 'user-active',
    description: 'COUNT(用户ID) 按日期分组',
    owner: '钱七',
    status: 'published',
    views: 445,
    favorites: 18,
    updateTime: '2024-01-04 11:30'
  },
  {
    id: 6,
    name: '复购率',
    code: 'repurchase_rate',
    type: 'formula',
    categoryPath: '财务分析',
    categoryId: 'finance',
    description: '复购用户数 / 总用户数',
    owner: '孙八',
    status: 'published',
    views: 678,
    favorites: 29,
    updateTime: '2024-01-03 15:00'
  }
])

// 分类表单
const categoryForm = ref({
  name: '',
  sort: 0,
  description: ''
})

// 筛选后的指标列表
const filteredMetrics = computed(() => {
  return metrics.value.filter(m => {
    // 收藏视角：只显示收藏的指标
    if (currentCategoryId.value === 'favorites') {
      if (!favoriteMetrics.value.includes(m.id)) {
        return false
      }
    } else if (currentCategoryId.value !== 'all') {
      // 分类过滤
      if (!isInCategory(m.categoryId, currentCategoryId.value)) {
        return false
      }
    }

    // 搜索过滤
    if (filters.value.keyword && !m.name.includes(filters.value.keyword) && !m.code.includes(filters.value.keyword)) {
      return false
    }
    // 类型过滤
    if (filters.value.type && m.type !== filters.value.type) {
      return false
    }
    // 状态过滤
    if (filters.value.status && m.status !== filters.value.status) {
      return false
    }
    return true
  })
})

// 分页后的指标列表
const pagedMetrics = computed(() => {
  const start = (pagination.value.currentPage - 1) * pagination.value.pageSize
  const end = start + pagination.value.pageSize
  return filteredMetrics.value.slice(start, end)
})

// 检查指标是否属于某个分类（含子分类）
function isInCategory(metricCategoryId, parentCategoryId) {
  const category = findNodeById(categoryTree.value, metricCategoryId)
  if (!category) return false

  // 检查是否是目标分类或其子分类
  const targetCategory = findNodeById(categoryTree.value, parentCategoryId)
  if (!targetCategory) return false

  return isDescendant(category, targetCategory)
}

// 检查是否是后代节点
function isDescendant(node, ancestor) {
  if (node.id === ancestor.id) return true
  if (!node.parent) return false
  return isDescendant(node.parent, ancestor)
}

// 根据ID查找节点
function findNodeById(tree, id) {
  for (const node of tree) {
    if (node.id === id) {
      return node
    }
    if (node.children) {
      for (const child of node.children) {
        child.parent = node
        const found = findNodeById([child], id)
        if (found) return found
      }
    }
  }
  return null
}

// 获取节点路径
function getNodePath(tree, id) {
  const node = findNodeById(tree, id)
  if (!node) return []

  const path = [node]
  let current = node
  while (current.parent) {
    path.unshift(current.parent)
    current = current.parent
  }
  return path.filter(n => n.id !== 'all')
}

// 树节点点击
const handleNodeClick = (data) => {
  selectedCategory.value = data
  currentCategoryId.value = data.id
  // 切换分类时重置页码
  pagination.value.currentPage = 1
}

// 分页大小变化
const handleSizeChange = (size) => {
  pagination.value.pageSize = size
  pagination.value.currentPage = 1
}

// 页码变化
const handlePageChange = (page) => {
  pagination.value.currentPage = page
}

// 分类操作
const handleCategoryCommand = (command) => {
  switch (command) {
    case 'add-root':
      categoryDialogTitle.value = '添加根分类'
      categoryForm.value = { name: '', sort: 0, description: '' }
      showCategoryDialog.value = true
      break
    case 'add-child':
      categoryDialogTitle.value = '添加子分类'
      categoryForm.value = { name: '', sort: 0, description: '' }
      showCategoryDialog.value = true
      break
    case 'edit':
      categoryDialogTitle.value = '编辑分类'
      categoryForm.value = {
        name: selectedCategory.value.name,
        sort: selectedCategory.value.sort || 0,
        description: selectedCategory.value.description || ''
      }
      showCategoryDialog.value = true
      break
    case 'delete':
      // 删除分类逻辑
      console.log('删除分类:', selectedCategory.value.id)
      break
  }
}

// 拖拽允许规则
const allowDrop = (draggingNode, dropNode, type) => {
  // 禁止拖拽到全部、收藏节点
  if (dropNode.data.id === 'all' || dropNode.data.id === 'favorites') return false
  // 禁止拖拽收藏节点
  if (draggingNode.data.id === 'favorites') return false
  if (dropNode.data.id === draggingNode.data.id) return false
  return true
}

// 拖拽完成
const handleNodeDrop = (draggingNode, dropNode, dropType, event) => {
  console.log('节点拖拽:', draggingNode, dropNode, dropType)
}

// 保存分类
const saveCategory = () => {
  console.log('保存分类:', categoryForm.value)
  showCategoryDialog.value = false
}

// 获取类型名称
const getTypeName = (type) => {
  const map = {
    basic: '基础型',
    aggregated: '聚合型',
    formula: '公式型'
  }
  return map[type] || type
}

// 获取类型颜色
const getTypeColor = (type) => {
  const map = {
    basic: 'success',
    aggregated: 'warning',
    formula: 'danger'
  }
  return map[type] || ''
}

// 获取状态标签类型
const getStatusTagType = (status) => {
  const map = {
    published: 'success',
    draft: 'info',
    offline: 'warning'
  }
  return map[status] || 'info'
}

// 获取状态标签文本
const getStatusLabel = (status) => {
  const map = {
    published: '已发布',
    draft: '草稿',
    offline: '已下线'
  }
  return map[status] || '草稿'
}

// 跳转到编辑页面
const goToEdit = (id = null) => {
  if (id) {
    router.push(`/metric-center/metric/edit/${id}`)
  } else {
    router.push('/metric-center/metric/edit')
  }
}

// 跳转到维度管理页面
const goToDimensionManagement = () => {
  router.push('/metric-center/dimension')
}

// 复制指标
const copyMetric = (metric) => {
  router.push({ path: '/metric-center/metric/edit', query: { copyFrom: metric.id } })
}

// 删除指标
const deleteMetric = (metric) => {
  console.log('删除指标:', metric)
}

// 发布指标
const publishMetric = (metric) => {
  ElMessageBox.confirm(
    `确定要发布指标「${metric.name}」吗？发布后指标将变为只读状态。`,
    '发布确认',
    {
      confirmButtonText: '确定发布',
      cancelButtonText: '取消',
      type: 'success'
    }
  ).then(() => {
    metric.status = 'published'
    ElMessage.success('指标已发布')
  }).catch(() => {
    // 用户取消
  })
}

// 下线指标
const offlineMetric = (metric) => {
  ElMessageBox.confirm(
    `确定要下线指标「${metric.name}」吗？下线后指标可以重新编辑。`,
    '下线确认',
    {
      confirmButtonText: '确定下线',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    metric.status = 'offline'
    ElMessage.success('指标已下线，现在可以编辑了')
  }).catch(() => {
    // 用户取消
  })
}

// 处理已发布指标的编辑点击
const handleEditPublished = (metric) => {
  ElMessage.warning('已发布的指标需要先下线才能编辑')
}

// 卡片操作
const handleCardAction = (command, metric) => {
  switch (command) {
    case 'edit':
      // 只有草稿和下线状态可以编辑
      if (metric.status === 'published') {
        ElMessage.warning('已发布的指标需要先下线才能编辑')
      } else {
        goToEdit(metric.id)
      }
      break
    case 'copy':
      copyMetric(metric)
      break
    case 'publish':
      publishMetric(metric)
      break
    case 'offline':
      offlineMetric(metric)
      break
    case 'delete':
      deleteMetric(metric)
      break
  }
}

// 监听筛选条件变化，重置页码
watch(filters, () => {
  pagination.value.currentPage = 1
}, { deep: true })

// 显示指标详情
const showMetricDetail = (metric) => {
  currentMetric.value = metric
  detailActiveTab.value = 'basic'
  previewChartType.value = 'table'
  showMetricDetailDialog.value = true
  nextTick(() => {
    // 切换到数据预览标签页时初始化图表
    watch(detailActiveTab, (newTab) => {
      if (newTab === 'preview' && previewChartType.value !== 'table') {
        nextTick(() => initChart())
      }
    })
  })
}

// 获取血缘类型颜色
const getLineageTypeColor = (type) => {
  const colorMap = {
    '数据源': 'danger',
    '数据表': 'warning',
    '字段': 'primary',
    '指标': 'success'
  }
  return colorMap[type] || ''
}

// 判断指标是否已收藏
const isMetricFavorited = (metricId) => {
  return favoriteMetrics.value.includes(metricId)
}

// 切换收藏状态
const toggleMetricFavorite = (metric) => {
  const index = favoriteMetrics.value.indexOf(metric.id)
  if (index > -1) {
    favoriteMetrics.value.splice(index, 1)
    metric.favorites = Math.max(0, metric.favorites - 1)
  } else {
    favoriteMetrics.value.push(metric.id)
    metric.favorites = (metric.favorites || 0) + 1
  }
  // 更新收藏节点的数量
  updateFavoriteCount()
}

// 更新收藏节点数量
const updateFavoriteCount = () => {
  const favoriteNode = findNodeById(categoryTree.value, 'favorites')
  if (favoriteNode) {
    favoriteNode.count = favoriteMetrics.value.length
  }
}

// 获取图表配置
const getChartOption = () => {
  const dates = mockPreviewData.value.map(d => d.date)
  const values = mockPreviewData.value.map(d => d.value)

  if (previewChartType.value === 'bar') {
    // 柱状图
    return {
      title: {
        text: currentMetric.value?.name || '指标数据',
        left: 'center',
        top: 10,
        textStyle: { fontSize: 16, fontWeight: 600, color: '#1e293b' }
      },
      tooltip: {
        trigger: 'axis',
        axisPointer: { type: 'shadow' }
      },
      grid: { left: 60, right: 30, top: 60, bottom: 30 },
      xAxis: {
        type: 'category',
        data: dates,
        axisLabel: { rotate: 30 }
      },
      yAxis: {
        type: 'value',
        name: '指标值'
      },
      series: [{
        data: values,
        type: 'bar',
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#3b82f6' },
            { offset: 1, color: '#60a5fa' }
          ])
        },
        barWidth: '50%'
      }]
    }
  } else if (previewChartType.value === 'line') {
    // 折线图
    return {
      title: {
        text: currentMetric.value?.name || '指标数据',
        left: 'center',
        top: 10,
        textStyle: { fontSize: 16, fontWeight: 600, color: '#1e293b' }
      },
      tooltip: {
        trigger: 'axis'
      },
      grid: { left: 60, right: 30, top: 60, bottom: 30 },
      xAxis: {
        type: 'category',
        data: dates,
        boundaryGap: false
      },
      yAxis: {
        type: 'value',
        name: '指标值'
      },
      series: [{
        data: values,
        type: 'line',
        smooth: true,
        lineStyle: { color: '#3b82f6', width: 2 },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(59, 130, 246, 0.3)' },
            { offset: 1, color: 'rgba(59, 130, 246, 0.05)' }
          ])
        },
        itemStyle: { color: '#3b82f6' }
      }]
    }
  } else if (previewChartType.value === 'pie') {
    // 饼图 - 按地区汇总
    const regionData = mockPreviewData.value.reduce((acc, curr) => {
      const existing = acc.find(item => item.name === curr.region)
      if (existing) {
        existing.value += curr.value
      } else {
        acc.push({ name: curr.region, value: curr.value })
      }
      return acc
    }, [])

    return {
      title: {
        text: `${currentMetric.value?.name || '指标数据'} - 地区分布`,
        left: 'center',
        top: 10,
        textStyle: { fontSize: 16, fontWeight: 600, color: '#1e293b' }
      },
      tooltip: {
        trigger: 'item',
        formatter: '{b}: {c} ({d}%)'
      },
      legend: {
        orient: 'vertical',
        right: 20,
        top: 'center'
      },
      series: [{
        type: 'pie',
        radius: ['40%', '70%'],
        center: ['40%', '55%'],
        data: regionData,
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        },
        label: {
          formatter: '{b}\n{d}%'
        }
      }]
    }
  }
  return {}
}

// 初始化图表
const initChart = () => {
  if (!chartRef.value || previewChartType.value === 'table') return

  if (chartInstance) {
    chartInstance.dispose()
  }

  chartInstance = echarts.init(chartRef.value)
  chartInstance.setOption(getChartOption())
}

// 更新图表
const updateChart = () => {
  if (!chartInstance || !chartRef.value || previewChartType.value === 'table') return
  chartInstance.setOption(getChartOption())
}

// 销毁图表
const disposeChart = () => {
  if (chartInstance) {
    chartInstance.dispose()
    chartInstance = null
  }
}

// 监听图表类型变化
watch(previewChartType, () => {
  nextTick(() => {
    if (previewChartType.value !== 'table') {
      initChart()
    } else {
      disposeChart()
    }
  })
})

// 监听详情对话框打开/关闭
watch(showMetricDetailDialog, (newVal) => {
  if (!newVal) {
    disposeChart()
  }
})

// 组件卸载时销毁图表
onUnmounted(() => {
  disposeChart()
})

</script>

<style scoped>
.metric-list-container {
  height: calc(100vh - 140px);
  display: flex;
  flex-direction: column;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #1e293b;
  margin: 0 0 8px 0;
}

/* 主布局 */
.content-layout {
  display: grid;
  grid-template-columns: 280px 1fr;
  gap: 20px;
  flex: 1;
  overflow: hidden;
}

/* 左侧分类树 */
.category-tree-panel {
  background: #fff;
  border-radius: 8px;
  padding: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  display: flex;
  flex-direction: column;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.panel-header h3 {
  font-size: 15px;
  font-weight: 600;
  color: #1e293b;
  margin: 0;
}

.add-icon {
  font-size: 18px;
  color: #64748b;
  cursor: pointer;
  padding: 4px;
  border-radius: 4px;
  transition: all 0.3s;
}

.add-icon:hover {
  background: #f1f5f9;
  color: #3b82f6;
}

.category-tree {
  flex: 1;
  overflow-y: auto;
}

.tree-node {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
}

.node-label {
  font-size: 14px;
  color: #334155;
}

.node-count {
  font-size: 12px;
  color: #94a3b8;
}

.favorite-node-icon {
  color: #fbbf24;
  margin-right: 4px;
  font-size: 14px;
}

.dimension-management-entry {
  margin-top: auto;
  padding-top: 8px;
}

/* 右侧指标列表 */
.metrics-panel {
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.filter-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #fff;
  padding: 16px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  margin-bottom: 16px;
}

.filter-left {
  display: flex;
  gap: 12px;
}

.current-category {
  display: flex;
  align-items: baseline;
  gap: 12px;
  margin-bottom: 16px;
}

.current-category h3 {
  font-size: 18px;
  font-weight: 600;
  color: #1e293b;
  margin: 0;
}

.category-path {
  font-size: 13px;
  color: #94a3b8;
}

/* 指标卡片 */
.metric-cards {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 16px;
  overflow-y: auto;
  padding-bottom: 16px;
}

.metric-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  cursor: pointer;
  transition: all 0.3s;
}

.metric-card:hover {
  box-shadow: 0 8px 16px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.metric-type {
  font-size: 12px;
  padding: 4px 12px;
  border-radius: 12px;
  font-weight: 500;
}

.type-basic {
  background: #dcfce7;
  color: #166534;
}

.type-aggregated {
  background: #fef3c7;
  color: #92400e;
}

.type-formula {
  background: #fee2e2;
  color: #991b1b;
}

.more-btn {
  color: #94a3b8;
  cursor: pointer;
  margin-left: 8px;
}

.more-btn:hover {
  color: #64748b;
}

.card-actions {
  display: flex;
  align-items: center;
  gap: 4px;
}

.favorite-btn {
  font-size: 18px;
  color: #cbd5e1;
  cursor: pointer;
  transition: all 0.2s;
}

.favorite-btn:hover {
  color: #fbbf24;
}

.favorite-btn.is-favorited {
  color: #fbbf24;
}

.card-body {
  margin-bottom: 12px;
}

.metric-name {
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
  margin: 0 0 4px 0;
}

.metric-code {
  font-size: 13px;
  color: #64748b;
  margin: 0 0 8px 0;
  font-family: 'Courier New', monospace;
}

.metric-desc {
  font-size: 13px;
  color: #64748b;
  margin: 0 0 12px 0;
  line-height: 1.5;
}

.category-tag {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #64748b;
  margin-bottom: 12px;
}

.metric-meta {
  display: flex;
  gap: 16px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #94a3b8;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 12px;
  border-top: 1px solid #f1f5f9;
}

.metric-stats {
  display: flex;
  gap: 12px;
  font-size: 13px;
  color: #64748b;
}

.metric-stats span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.category-cell {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #64748b;
}

/* 分页组件 */
.pagination-wrapper {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px;
  background: #fff;
  border-radius: 8px;
  margin-top: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

/* 详情对话框样式 */
.detail-basic {
  padding: 8px 0;
}

.info-section {
  margin-bottom: 24px;
}

.info-section:last-child {
  margin-bottom: 0;
}

.section-title {
  font-size: 15px;
  font-weight: 600;
  color: #1e293b;
  margin: 0 0 12px 0;
  padding-left: 8px;
  border-left: 3px solid #3b82f6;
}

.formula-code {
  display: inline-block;
  padding: 6px 12px;
  background: #f1f5f9;
  border-radius: 4px;
  font-family: 'Courier New', monospace;
  font-size: 13px;
  color: #334155;
  line-height: 1.5;
}

/* 多层级过滤条件样式 */
.filter-conditions {
  background: #f8fafc;
  border-radius: 8px;
  padding: 12px;
}

.filter-group {
  background: #fff;
  border: 1px solid #e2e8f0;
  border-radius: 6px;
  overflow: hidden;
}

.filter-group.nested {
  margin: 8px 0;
  background: #fefce8;
  border-color: #fde047;
}

.filter-group-header {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  background: #f1f5f9;
  border-bottom: 1px solid #e2e8f0;
}

.filter-group.nested > .filter-group-header {
  background: #fefce8;
  border-bottom-color: #fde047;
}

.filter-group-label {
  font-size: 13px;
  font-weight: 500;
  color: #475569;
}

.filter-group-body {
  padding: 8px;
}

.filter-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 8px;
  font-family: 'Courier New', monospace;
  font-size: 13px;
  background: #f8fafc;
  border-radius: 4px;
  margin-bottom: 6px;
}

.filter-item:last-child {
  margin-bottom: 0;
}

.filter-field {
  color: #3b82f6;
  font-weight: 600;
}

.filter-operator {
  color: #f59e0b;
  font-weight: 600;
}

.filter-value {
  color: #059669;
  font-weight: 600;
}

.detail-preview {
  padding: 16px 0;
}

.chart-type-selector {
  margin-bottom: 16px;
  display: flex;
  justify-content: center;
}

.preview-table {
  border-radius: 8px;
  overflow: hidden;
}

.preview-chart {
  display: flex;
  justify-content: center;
}

.chart-container {
  width: 100%;
  height: 400px;
}

.detail-lineage {
  padding: 16px 0;
}

.lineage-graph {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
  padding: 24px;
  margin-bottom: 24px;
  background: #f8fafc;
  border-radius: 12px;
}

.lineage-node {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 16px 24px;
  border-radius: 12px;
  min-width: 200px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  transition: all 0.3s;
}

.lineage-node:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.12);
}

.lineage-node .node-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: #64748b;
  margin-bottom: 8px;
  font-weight: 500;
}

.lineage-node .node-content {
  text-align: center;
}

.lineage-node .node-name {
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 4px;
}

.lineage-node .node-detail {
  font-size: 12px;
  color: #94a3b8;
}

.lineage-connections {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.connection-arrow {
  font-size: 24px;
  color: #cbd5e1;
  line-height: 1;
}

.node-source {
  background: linear-gradient(135deg, #fee2e2 0%, #fecaca 100%);
  border-left: 4px solid #ef4444;
}

.node-table {
  background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
  border-left: 4px solid #f59e0b;
}

.node-field {
  background: linear-gradient(135deg, #dbeafe 0%, #bfdbfe 100%);
  border-left: 4px solid #3b82f6;
}

.node-metric {
  background: linear-gradient(135deg, #dcfce7 0%, #bbf7d0 100%);
  border-left: 4px solid #22c55e;
}

.lineage-detail-table {
  margin-top: 24px;
}

.lineage-detail-table h4 {
  font-size: 14px;
  font-weight: 600;
  color: #1e293b;
  margin: 0 0 12px 0;
}
</style>
