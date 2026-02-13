<template>
  <div class="external-alerts">
    <!-- 顶部统计卡片 -->
    <el-row :gutter="20" class="statistics-row">
      <el-col :xs="12" :sm="6" :md="4" v-for="stat in statistics" :key="stat.key">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" :style="{ backgroundColor: stat.color }">
              <el-icon :size="24">
                <component :is="stat.icon" />
              </el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stat.value }}</div>
              <div class="stat-label">{{ stat.label }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 主内容区 -->
    <el-card shadow="hover" class="main-card">
      <template #header>
        <div class="card-header">
          <span>外部预警信息</span>
          <div class="header-actions">
            <el-button @click="handleRefresh" :icon="Refresh">刷新</el-button>
            <el-button type="primary" @click="handleFetchExternal" :loading="fetching">
              <el-icon><Download /></el-icon>
              采集外部数据
            </el-button>
            <el-button @click="handleExport" :icon="Download">导出</el-button>
          </div>
        </div>
      </template>

      <!-- 筛选工具栏 -->
      <div class="filter-toolbar">
        <div class="filter-left">
          <el-select v-model="filters.sourceType" placeholder="信息来源" clearable style="width: 140px" @change="handleFilter">
            <el-option label="全部来源" value="" />
            <el-option label="工商信息" value="business" />
            <el-option label="税务信息" value="tax" />
            <el-option label="司法信息" value="judicial" />
            <el-option label="舆情信息" value="public" />
            <el-option label="金融监管" value="financial" />
          </el-select>

          <el-select v-model="filters.alertType" placeholder="预警类型" clearable style="width: 140px" @change="handleFilter">
            <el-option label="全部类型" value="" />
            <el-option v-for="type in alertTypes" :key="type.value" :label="type.label" :value="type.value" />
          </el-select>

          <el-select v-model="filters.level" placeholder="风险等级" clearable style="width: 120px" @change="handleFilter">
            <el-option label="全部等级" value="" />
            <el-option label="严重" value="critical" />
            <el-option label="重要" value="major" />
            <el-option label="一般" value="minor" />
          </el-select>

          <el-select v-model="filters.status" placeholder="处理状态" clearable style="width: 120px" @change="handleFilter">
            <el-option label="全部状态" value="" />
            <el-option label="待核实" value="pending" />
            <el-option label="核实中" value="verifying" />
            <el-option label="已确认" value="confirmed" />
            <el-option label="已忽略" value="ignored" />
            <el-option label="已处置" value="resolved" />
          </el-select>

          <el-input
            v-model="filters.keyword"
            placeholder="搜索企业名称/内容"
            clearable
            style="width: 220px"
            @input="handleFilter"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>

          <el-date-picker
            v-model="filters.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 240px"
            @change="handleFilter"
          />
        </div>
        <div class="filter-right">
          <el-button type="primary" @click="handleBatchVerify" :disabled="selectedRows.length === 0">
            批量核实 ({{ selectedRows.length }})
          </el-button>
        </div>
      </div>

      <!-- 数据表格 -->
      <el-table
        :data="filteredAlerts"
        stripe
        v-loading="loading"
        @selection-change="handleSelectionChange"
        class="alerts-table"
      >
        <el-table-column type="selection" width="55" />

        <el-table-column prop="alertId" label="预警编号" width="150" fixed="left">
          <template #default="{ row }">
            <el-link type="primary" @click="handleViewDetail(row)">{{ row.alertId }}</el-link>
          </template>
        </el-table-column>

        <el-table-column prop="sourceType" label="信息来源" width="120">
          <template #default="{ row }">
            <el-tag :type="getSourceTagType(row.sourceType)">{{ getSourceTypeName(row.sourceType) }}</el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="alertType" label="预警类型" width="140">
          <template #default="{ row }">
            <el-tag effect="plain" :type="getAlertTypeColor(row.alertType)">{{ row.alertType }}</el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="enterpriseName" label="关联企业" width="180" show-overflow-tooltip />

        <el-table-column prop="title" label="预警内容" min-width="250" show-overflow-tooltip>
          <template #default="{ row }">
            <div class="alert-title">
              <span class="title-text">{{ row.title }}</span>
              <el-tag v-if="row.isNew" type="danger" size="small" effect="dark">NEW</el-tag>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="level" label="风险等级" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getLevelTagType(row.level)" effect="dark">
              {{ getLevelName(row.level) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="publishDate" label="发布/披露日期" width="140" />

        <el-table-column prop="fetchDate" label="采集时间" width="160" />

        <el-table-column prop="status" label="处理状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)">{{ getStatusName(row.status) }}</el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="verifiedBy" label="核实人" width="100" />

        <el-table-column label="操作" fixed="right" width="200">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleViewDetail(row)">
              详情
            </el-button>
            <el-button
              v-if="row.status === 'pending'"
              link
              type="success"
              size="small"
              @click="handleVerify(row)"
            >
              核实
            </el-button>
            <el-button
              v-if="row.status === 'pending' || row.status === 'verifying'"
              link
              type="primary"
              size="small"
              @click="handleResolve(row)"
            >
              处置
            </el-button>
            <el-button
              v-if="row.status === 'pending'"
              link
              type="info"
              size="small"
              @click="handleIgnore(row)"
            >
              忽略
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.currentPage"
          v-model:page-size="pagination.pageSize"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      :title="`外部预警详情 - ${currentAlert.alertId}`"
      width="900px"
      destroy-on-close
    >
      <div v-if="currentAlert.alertId" class="alert-detail">
        <!-- 基本信息 -->
        <el-descriptions title="基本信息" :column="2" border>
          <el-descriptions-item label="预警编号">{{ currentAlert.alertId }}</el-descriptions-item>
          <el-descriptions-item label="信息来源">
            <el-tag :type="getSourceTagType(currentAlert.sourceType)">
              {{ getSourceTypeName(currentAlert.sourceType) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="预警类型">{{ currentAlert.alertType }}</el-descriptions-item>
          <el-descriptions-item label="风险等级">
            <el-tag :type="getLevelTagType(currentAlert.level)" effect="dark">
              {{ getLevelName(currentAlert.level) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="关联企业">{{ currentAlert.enterpriseName }}</el-descriptions-item>
          <el-descriptions-item label="统一社会信用代码">{{ currentAlert.creditCode }}</el-descriptions-item>
          <el-descriptions-item label="发布/披露日期">{{ currentAlert.publishDate }}</el-descriptions-item>
          <el-descriptions-item label="采集时间">{{ currentAlert.fetchDate }}</el-descriptions-item>
          <el-descriptions-item label="处理状态">
            <el-tag :type="getStatusTagType(currentAlert.status)">
              {{ getStatusName(currentAlert.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="核实人">{{ currentAlert.verifiedBy || '-' }}</el-descriptions-item>
        </el-descriptions>

        <!-- 预警详情 -->
        <el-divider content-position="left">预警详情</el-divider>
        <div class="detail-content">
          <h4>{{ currentAlert.title }}</h4>
          <p class="content-text">{{ currentAlert.content }}</p>

          <el-descriptions :column="2" border class="detail-meta">
            <el-descriptions-item label="发布机构">{{ currentAlert.publishOrg || '-' }}</el-descriptions-item>
            <el-descriptions-item label="文号">{{ currentAlert.docNumber || '-' }}</el-descriptions-item>
            <el-descriptions-item label="涉案金额" v-if="currentAlert.amount">
              <span class="amount-text">¥{{ formatAmount(currentAlert.amount) }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="有效期至" v-if="currentAlert.validUntil">
              {{ currentAlert.validUntil }}
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <!-- 原始信息 -->
        <el-divider content-position="left">原始信息</el-divider>
        <div class="original-info">
          <el-descriptions :column="1" border>
            <el-descriptions-item label="数据来源URL">
              <el-link :href="currentAlert.sourceUrl" target="_blank" type="primary">
                {{ currentAlert.sourceUrl || '-' }}
              </el-link>
            </el-descriptions-item>
            <el-descriptions-item label="附件">
              <el-button
                v-if="currentAlert.attachments && currentAlert.attachments.length > 0"
                type="primary"
                link
                @click="handleDownloadAttachment(currentAlert.attachments[0])"
              >
                {{ currentAlert.attachments[0].name }}
              </el-button>
              <span v-else>-</span>
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <!-- 处理记录 -->
        <el-divider content-position="left">处理记录</el-divider>
        <el-timeline>
          <el-timeline-item
            v-for="record in currentAlert.handleRecords"
            :key="record.id"
            :timestamp="record.time"
            placement="top"
          >
            <el-card>
              <h4>{{ record.action }}</h4>
              <p>{{ record.content }}</p>
              <p class="record-user">操作人: {{ record.operator }}</p>
            </el-card>
          </el-timeline-item>
        </el-timeline>
      </div>

      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
        <el-button
          v-if="currentAlert.status === 'pending'"
          type="success"
          @click="handleVerifyFromDetail"
        >
          立即核实
        </el-button>
      </template>
    </el-dialog>

    <!-- 核实对话框 -->
    <el-dialog
      v-model="verifyDialogVisible"
      title="核实外部预警"
      width="600px"
      destroy-on-close
    >
      <el-form :model="verifyForm" :rules="verifyRules" ref="verifyFormRef" label-width="100px">
        <el-form-item label="核实结果" prop="result">
          <el-radio-group v-model="verifyForm.result">
            <el-radio label="confirmed">确认属实</el-radio>
            <el-radio label="false_alarm">误报</el-radio>
            <el-radio label="need_more_info">需要更多信息</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="核实情况" prop="comment">
          <el-input
            v-model="verifyForm.comment"
            type="textarea"
            :rows="4"
            placeholder="请输入核实情况说明"
          />
        </el-form-item>

        <el-form-item label="后续措施" prop="action" v-if="verifyForm.result === 'confirmed'">
          <el-checkbox-group v-model="verifyForm.action">
            <el-checkbox label="contact">联系企业</el-checkbox>
            <el-checkbox label="investigate">现场调查</el-checkbox>
            <el-checkbox label="report">上报监管</el-checkbox>
            <el-checkbox label="monitor">加强监控</el-checkbox>
          </el-checkbox-group>
        </el-form-item>

        <el-form-item label="风险等级调整" prop="levelAdjust">
          <el-select v-model="verifyForm.levelAdjust" placeholder="如需调整请选择">
            <el-option label="维持原等级" value="" />
            <el-option label="提升至严重" value="critical" />
            <el-option label="降低为重要" value="major" />
            <el-option label="降低为一般" value="minor" />
          </el-select>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="verifyDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleConfirmVerify">确认</el-button>
      </template>
    </el-dialog>

    <!-- 处置对话框 -->
    <el-dialog
      v-model="resolveDialogVisible"
      title="处置外部预警"
      width="700px"
      destroy-on-close
    >
      <el-form :model="resolveForm" :rules="resolveRules" ref="resolveFormRef" label-width="100px">
        <el-form-item label="处置措施" prop="measures">
          <el-checkbox-group v-model="resolveForm.measures">
            <el-checkbox label="warning">预警提示</el-checkbox>
            <el-checkbox label="supervise">监管约谈</el-checkbox>
            <el-checkbox label="rectification">责令整改</el-checkbox>
            <el-checkbox label="penalty">行政处罚</el-checkbox>
            <el-checkbox label="restriction">限制业务</el-checkbox>
            <el-checkbox label="other">其他措施</el-checkbox>
          </el-checkbox-group>
        </el-form-item>

        <el-form-item label="处置说明" prop="description">
          <el-input
            v-model="resolveForm.description"
            type="textarea"
            :rows="4"
            placeholder="请详细描述处置措施和结果"
          />
        </el-form-item>

        <el-form-item label="附件上传" prop="attachments">
          <el-upload
            action="#"
            :auto-upload="false"
            :file-list="resolveForm.attachments"
            @change="handleUploadChange"
          >
            <el-button type="primary" :icon="Upload">点击上传</el-button>
            <template #tip>
              <div class="el-upload__tip">支持上传相关证明文件</div>
            </template>
          </el-upload>
        </el-form-item>

        <el-form-item label="处置期限" prop="deadline">
          <el-date-picker
            v-model="resolveForm.deadline"
            type="date"
            placeholder="选择完成期限"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="resolveDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleConfirmResolve">确认处置</el-button>
      </template>
    </el-dialog>

    <!-- 采集配置对话框 -->
    <el-dialog
      v-model="fetchConfigDialogVisible"
      title="采集外部数据"
      width="600px"
      destroy-on-close
    >
      <el-form :model="fetchConfigForm" label-width="120px">
        <el-form-item label="采集来源">
          <el-checkbox-group v-model="fetchConfigForm.sources">
            <el-checkbox label="business">工商信息</el-checkbox>
            <el-checkbox label="tax">税务信息</el-checkbox>
            <el-checkbox label="judicial">司法信息</el-checkbox>
            <el-checkbox label="public">舆情信息</el-checkbox>
            <el-checkbox label="financial">金融监管</el-checkbox>
          </el-checkbox-group>
        </el-form-item>

        <el-form-item label="采集范围">
          <el-radio-group v-model="fetchConfigForm.range">
            <el-radio label="all">全部企业</el-radio>
            <el-radio label="members">成员单位</el-radio>
            <el-radio label="watchlist">重点关注企业</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="时间范围">
          <el-date-picker
            v-model="fetchConfigForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="采集频率">
          <el-radio-group v-model="fetchConfigForm.frequency">
            <el-radio label="once">单次采集</el-radio>
            <el-radio label="daily">每日采集</el-radio>
            <el-radio label="weekly">每周采集</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="fetchConfigDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleConfirmFetch" :loading="fetching">开始采集</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Refresh, Download, Search, Upload,
  Warning, Document, Bell, InfoFilled,
  CircleCheck, CircleClose, Clock
} from '@element-plus/icons-vue'

// 统计数据
const statistics = ref([
  { key: 'total', label: '总计', value: 0, color: '#409eff', icon: 'InfoFilled' },
  { key: 'business', label: '工商信息', value: 0, color: '#67c23a', icon: 'Document' },
  { key: 'tax', label: '税务信息', value: 0, color: '#e6a23c', icon: 'Warning' },
  { key: 'judicial', label: '司法信息', value: 0, color: '#f56c6c', icon: 'CircleClose' },
  { key: 'public', label: '舆情信息', value: 0, color: '#909399', icon: 'Bell' },
  { key: 'financial', label: '金融监管', value: 0, color: '#ff6b6b', icon: 'CircleCheck' }
])

// 筛选条件
const filters = reactive({
  sourceType: '',
  alertType: '',
  level: '',
  status: '',
  keyword: '',
  dateRange: []
})

// 预警类型选项
const alertTypes = ref([
  { label: '工商变更', value: 'business_change' },
  { label: '异常经营', value: 'abnormal_operation' },
  { label: '行政处罚', value: 'administrative_penalty' },
  { label: '欠税公告', value: 'tax_arrears' },
  { label: '税务违法', value: 'tax_violation' },
  { label: '评级变化', value: 'rating_change' },
  { label: '被执行人', value: 'debtor' },
  { label: '法律诉讼', value: 'lawsuit' },
  { label: '法院公告', value: 'court_notice' },
  { label: '负面新闻', value: 'negative_news' },
  { label: '监管处罚', value: 'regulatory_penalty' },
  { label: '风险提示', value: 'risk_warning' }
])

// 数据列表
const alerts = ref([])
const loading = ref(false)
const selectedRows = ref([])

// 分页
const pagination = reactive({
  currentPage: 1,
  pageSize: 20,
  total: 0
})

// 对话框
const detailDialogVisible = ref(false)
const verifyDialogVisible = ref(false)
const resolveDialogVisible = ref(false)
const fetchConfigDialogVisible = ref(false)

// 当前选中的预警
const currentAlert = ref({})

// 核实表单
const verifyFormRef = ref()
const verifyForm = reactive({
  result: '',
  comment: '',
  action: [],
  levelAdjust: ''
})

const verifyRules = {
  result: [{ required: true, message: '请选择核实结果', trigger: 'change' }],
  comment: [{ required: true, message: '请输入核实情况', trigger: 'blur' }]
}

// 处置表单
const resolveFormRef = ref()
const resolveForm = reactive({
  measures: [],
  description: '',
  attachments: [],
  deadline: ''
})

const resolveRules = {
  measures: [{ required: true, message: '请选择处置措施', trigger: 'change' }],
  description: [{ required: true, message: '请输入处置说明', trigger: 'blur' }]
}

// 采集配置
const fetching = ref(false)
const fetchConfigForm = reactive({
  sources: ['business', 'tax', 'judicial'],
  range: 'members',
  dateRange: [],
  frequency: 'once'
})

// 计算属性
const filteredAlerts = computed(() => {
  let result = alerts.value

  if (filters.sourceType) {
    result = result.filter(item => item.sourceType === filters.sourceType)
  }
  if (filters.alertType) {
    result = result.filter(item => item.alertType === filters.alertType)
  }
  if (filters.level) {
    result = result.filter(item => item.level === filters.level)
  }
  if (filters.status) {
    result = result.filter(item => item.status === filters.status)
  }
  if (filters.keyword) {
    const keyword = filters.keyword.toLowerCase()
    result = result.filter(item =>
      item.enterpriseName?.toLowerCase().includes(keyword) ||
      item.title?.toLowerCase().includes(keyword)
    )
  }
  if (filters.dateRange && filters.dateRange.length === 2) {
    const [start, end] = filters.dateRange
    result = result.filter(item => {
      const fetchDate = new Date(item.fetchDate)
      return fetchDate >= start && fetchDate <= end
    })
  }

  return result
})

// 初始化数据
onMounted(() => {
  loadMockData()
})

// 加载模拟数据
const loadMockData = () => {
  alerts.value = [
    {
      alertId: 'EXT202501010001',
      sourceType: 'business',
      alertType: 'administrative_penalty',
      enterpriseName: '某集团有限公司A',
      creditCode: '91110000123456789X',
      title: '受到市场监督管理局行政处罚',
      content: '因违反《公司法》相关规定，被市场监督管理局处以罚款5万元。',
      level: 'major',
      publishDate: '2024-12-25',
      fetchDate: '2025-01-01 10:30:00',
      status: 'pending',
      isNew: true,
      publishOrg: '北京市市场监督管理局',
      docNumber: '京市监处罚〔2024〕1234号',
      amount: 50000,
      sourceUrl: 'https://example.com/penalty/1234',
      attachments: []
    },
    {
      alertId: 'EXT202501010002',
      sourceType: 'judicial',
      alertType: 'debtor',
      enterpriseName: '某科技有限公司B',
      creditCode: '91110000987654321Y',
      title: '被列入被执行人名单',
      content: '因未履行生效法律文书确定的义务，被法院列为被执行人，执行标的100万元。',
      level: 'critical',
      publishDate: '2024-12-28',
      fetchDate: '2025-01-01 10:35:00',
      status: 'verifying',
      isNew: true,
      publishOrg: '北京市朝阳区人民法院',
      docNumber: '（2024）京0105执1234号',
      amount: 1000000,
      sourceUrl: 'https://example.com/execution/1234',
      verifiedBy: '张三',
      handleRecords: [
        {
          id: 1,
          action: '开始核实',
          content: '已联系企业法务部门核实情况',
          time: '2025-01-01 14:00:00',
          operator: '张三'
        }
      ]
    },
    {
      alertId: 'EXT202501010003',
      sourceType: 'tax',
      alertType: 'tax_arrears',
      enterpriseName: '某贸易公司C',
      creditCode: '91110000567856789Z',
      title: '欠税公告',
      content: '截至2024年12月，累计欠缴增值税15万元，企业所得税8万元。',
      level: 'major',
      publishDate: '2024-12-30',
      fetchDate: '2025-01-01 10:40:00',
      status: 'pending',
      isNew: false,
      publishOrg: '国家税务总局北京市税务局',
      amount: 230000,
      sourceUrl: 'https://example.com/tax/1234'
    },
    {
      alertId: 'EXT202501010004',
      sourceType: 'public',
      alertType: 'negative_news',
      enterpriseName: '某投资有限公司D',
      creditCode: '91110000345634567A',
      title: '负面舆情报道',
      content: '多家媒体报道公司涉嫌非法集资，已被相关部门立案调查。',
      level: 'critical',
      publishDate: '2024-12-29',
      fetchDate: '2025-01-01 10:45:00',
      status: 'confirmed',
      isNew: false,
      publishOrg: '财经时报',
      sourceUrl: 'https://example.com/news/12345',
      verifiedBy: '李四',
      handleRecords: [
        {
          id: 1,
          action: '确认属实',
          content: '经核实，媒体报道属实，已启动应急预案',
          time: '2025-01-01 09:00:00',
          operator: '李四'
        },
        {
          id: 2,
          action: '处置措施',
          content: '已约谈企业负责人，暂停相关业务',
          time: '2025-01-01 15:00:00',
          operator: '王五'
        }
      ]
    },
    {
      alertId: 'EXT202501010005',
      sourceType: 'financial',
      alertType: 'regulatory_penalty',
      enterpriseName: '某银行分行E',
      creditCode: '91110000789078901B',
      title: '监管处罚',
      content: '因违反审慎经营规则，被银保监局处以罚款50万元。',
      level: 'major',
      publishDate: '2024-12-20',
      fetchDate: '2025-01-01 10:50:00',
      status: 'resolved',
      isNew: false,
      publishOrg: '中国银行保险监督管理委员会北京监管局',
      docNumber: '京银保监罚决字〔2024〕56号',
      amount: 500000,
      sourceUrl: 'https://example.com/penalty/5678',
      verifiedBy: '赵六',
      handleRecords: [
        {
          id: 1,
          action: '核实确认',
          content: '处罚事实清楚，已确认',
          time: '2024-12-21 10:00:00',
          operator: '赵六'
        },
        {
          id: 2,
          action: '整改完成',
          content: '已完成整改，提交整改报告',
          time: '2024-12-28 16:00:00',
          operator: '钱七'
        }
      ]
    }
  ]

  // 更新统计数据
  updateStatistics()
}

// 更新统计数据
const updateStatistics = () => {
  statistics.value[0].value = alerts.value.length
  statistics.value[1].value = alerts.value.filter(a => a.sourceType === 'business').length
  statistics.value[2].value = alerts.value.filter(a => a.sourceType === 'tax').length
  statistics.value[3].value = alerts.value.filter(a => a.sourceType === 'judicial').length
  statistics.value[4].value = alerts.value.filter(a => a.sourceType === 'public').length
  statistics.value[5].value = alerts.value.filter(a => a.sourceType === 'financial').length

  pagination.total = alerts.value.length
}

// 辅助函数
const getSourceTypeName = (type) => {
  const map = {
    business: '工商信息',
    tax: '税务信息',
    judicial: '司法信息',
    public: '舆情信息',
    financial: '金融监管'
  }
  return map[type] || type
}

const getSourceTagType = (type) => {
  const map = {
    business: 'success',
    tax: 'warning',
    judicial: 'danger',
    public: 'info',
    financial: 'danger'
  }
  return map[type] || ''
}

const getAlertTypeColor = (type) => {
  const map = {
    business_change: '',
    abnormal_operation: 'warning',
    administrative_penalty: 'danger',
    tax_arrears: 'warning',
    tax_violation: 'danger',
    rating_change: 'warning',
    debtor: 'danger',
    lawsuit: 'danger',
    court_notice: 'warning',
    negative_news: 'danger',
    regulatory_penalty: 'danger',
    risk_warning: 'warning'
  }
  return map[type] || ''
}

const getLevelName = (level) => {
  const map = {
    critical: '严重',
    major: '重要',
    minor: '一般'
  }
  return map[level] || level
}

const getLevelTagType = (level) => {
  const map = {
    critical: 'danger',
    major: 'warning',
    minor: 'info'
  }
  return map[level] || ''
}

const getStatusName = (status) => {
  const map = {
    pending: '待核实',
    verifying: '核实中',
    confirmed: '已确认',
    ignored: '已忽略',
    resolved: '已处置'
  }
  return map[status] || status
}

const getStatusTagType = (status) => {
  const map = {
    pending: 'warning',
    verifying: 'primary',
    confirmed: 'success',
    ignored: 'info',
    resolved: 'success'
  }
  return map[status] || ''
}

const formatAmount = (amount) => {
  if (!amount) return '0'
  return amount.toLocaleString('zh-CN')
}

// 事件处理
const handleRefresh = () => {
  loading.value = true
  setTimeout(() => {
    loadMockData()
    ElMessage.success('数据已刷新')
    loading.value = false
  }, 1000)
}

const handleFilter = () => {
  pagination.currentPage = 1
}

const handleSelectionChange = (selection) => {
  selectedRows.value = selection
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
}

const handleCurrentChange = (page) => {
  pagination.currentPage = page
}

const handleViewDetail = (row) => {
  currentAlert.value = { ...row }
  detailDialogVisible.value = true
}

const handleVerify = (row) => {
  currentAlert.value = { ...row }
  verifyForm.result = ''
  verifyForm.comment = ''
  verifyForm.action = []
  verifyForm.levelAdjust = ''
  verifyDialogVisible.value = true
}

const handleVerifyFromDetail = () => {
  detailDialogVisible.value = false
  verifyForm.result = ''
  verifyForm.comment = ''
  verifyForm.action = []
  verifyForm.levelAdjust = ''
  verifyDialogVisible.value = true
}

const handleConfirmVerify = () => {
  verifyFormRef.value.validate((valid) => {
    if (valid) {
      const index = alerts.value.findIndex(a => a.alertId === currentAlert.value.alertId)
      if (index > -1) {
        alerts.value[index].status = verifyForm.result === 'confirmed' ? 'confirmed' : 'verifying'
        alerts.value[index].verifiedBy = '当前用户'

        const record = {
          id: Date.now(),
          action: verifyForm.result === 'confirmed' ? '确认属实' : '核实中',
          content: verifyForm.comment,
          time: new Date().toLocaleString('zh-CN'),
          operator: '当前用户'
        }

        if (!alerts.value[index].handleRecords) {
          alerts.value[index].handleRecords = []
        }
        alerts.value[index].handleRecords.unshift(record)

        updateStatistics()
      }

      ElMessage.success('核实提交成功')
      verifyDialogVisible.value = false
    }
  })
}

const handleResolve = (row) => {
  currentAlert.value = { ...row }
  resolveForm.measures = []
  resolveForm.description = ''
  resolveForm.attachments = []
  resolveForm.deadline = ''
  resolveDialogVisible.value = true
}

const handleConfirmResolve = () => {
  resolveFormRef.value.validate((valid) => {
    if (valid) {
      const index = alerts.value.findIndex(a => a.alertId === currentAlert.value.alertId)
      if (index > -1) {
        alerts.value[index].status = 'resolved'

        const record = {
          id: Date.now(),
          action: '处置完成',
          content: resolveForm.description,
          time: new Date().toLocaleString('zh-CN'),
          operator: '当前用户'
        }

        if (!alerts.value[index].handleRecords) {
          alerts.value[index].handleRecords = []
        }
        alerts.value[index].handleRecords.unshift(record)

        updateStatistics()
      }

      ElMessage.success('处置提交成功')
      resolveDialogVisible.value = false
    }
  })
}

const handleIgnore = (row) => {
  ElMessageBox.confirm('确认忽略该预警吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = alerts.value.findIndex(a => a.alertId === row.alertId)
    if (index > -1) {
      alerts.value[index].status = 'ignored'
      updateStatistics()
    }
    ElMessage.success('已忽略该预警')
  }).catch(() => {})
}

const handleBatchVerify = () => {
  ElMessageBox.confirm(`确认批量核实${selectedRows.value.length}条预警吗？`, '批量核实', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    selectedRows.value.forEach(row => {
      const index = alerts.value.findIndex(a => a.alertId === row.alertId)
      if (index > -1 && alerts.value[index].status === 'pending') {
        alerts.value[index].status = 'verifying'
        alerts.value[index].verifiedBy = '当前用户'
      }
    })
    selectedRows.value = []
    updateStatistics()
    ElMessage.success('批量核实成功')
  }).catch(() => {})
}

const handleFetchExternal = () => {
  fetchConfigForm.sources = ['business', 'tax', 'judicial']
  fetchConfigForm.range = 'members'
  fetchConfigForm.dateRange = []
  fetchConfigForm.frequency = 'once'
  fetchConfigDialogVisible.value = true
}

const handleConfirmFetch = () => {
  fetching.value = true

  setTimeout(() => {
    // 模拟采集新数据
    const newAlert = {
      alertId: `EXT${Date.now()}`,
      sourceType: 'business',
      alertType: 'business_change',
      enterpriseName: '某新采公司',
      creditCode: '91110000' + Date.now(),
      title: '法定代表人变更',
      content: '企业法定代表人已变更为新法人',
      level: 'minor',
      publishDate: new Date().toISOString().split('T')[0],
      fetchDate: new Date().toLocaleString('zh-CN'),
      status: 'pending',
      isNew: true,
      publishOrg: '北京市市场监督管理局',
      sourceUrl: 'https://example.com/new'
    }

    alerts.value.unshift(newAlert)
    updateStatistics()

    fetching.value = false
    fetchConfigDialogVisible.value = false
    ElMessage.success(`成功采集${Math.floor(Math.random() * 5) + 1}条新预警`)
  }, 2000)
}

const handleExport = () => {
  ElMessage.success('导出功能开发中')
}

const handleDownloadAttachment = (file) => {
  ElMessage.info(`下载附件：${file.name}`)
}

const handleUploadChange = (file, fileList) => {
  resolveForm.attachments = fileList
}
</script>

<style scoped lang="scss">
.external-alerts {
  padding: 20px;

  .statistics-row {
    margin-bottom: 20px;

    .stat-card {
      .stat-content {
        display: flex;
        align-items: center;
        gap: 15px;

        .stat-icon {
          width: 56px;
          height: 56px;
          border-radius: 12px;
          display: flex;
          align-items: center;
          justify-content: center;
          color: #fff;
        }

        .stat-info {
          flex: 1;

          .stat-value {
            font-size: 24px;
            font-weight: 600;
            color: #303133;
            line-height: 1.2;
          }

          .stat-label {
            font-size: 14px;
            color: #909399;
            margin-top: 4px;
          }
        }
      }
    }
  }

  .main-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .filter-toolbar {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 20px;
      flex-wrap: wrap;
      gap: 15px;

      .filter-left {
        display: flex;
        gap: 10px;
        flex-wrap: wrap;
      }
    }

    .alerts-table {
      .alert-title {
        display: flex;
        align-items: center;
        gap: 8px;

        .title-text {
          flex: 1;
        }
      }

      .amount-text {
        font-weight: 600;
        color: #f56c6c;
      }
    }

    .pagination {
      margin-top: 20px;
      display: flex;
      justify-content: flex-end;
    }
  }

  .alert-detail {
    .detail-content {
      h4 {
        font-size: 16px;
        font-weight: 600;
        margin-bottom: 12px;
        color: #303133;
      }

      .content-text {
        font-size: 14px;
        line-height: 1.8;
        color: #606266;
        margin-bottom: 16px;
      }

      .detail-meta {
        margin-top: 16px;
      }
    }

    .original-info {
      margin-bottom: 20px;
    }

    .record-user {
      font-size: 12px;
      color: #909399;
      margin-top: 8px;
    }
  }

  .el-upload__tip {
    font-size: 12px;
    color: #909399;
    margin-top: 5px;
  }
}
</style>
