<template>
  <div class="member-directory-management">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>成员单位名录备案管理</h2>
      <p class="subtitle">按财务公司管理办法定义、生成、报备成员单位名录</p>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="12" :sm="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #ecf5ff; color: #409eff;">
              <el-icon :size="24"><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.totalMembers }}</div>
              <div class="stat-label">成员单位总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #f0f9ff; color: #67c23a;">
              <el-icon :size="24"><CircleCheck /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.filedMembers }}</div>
              <div class="stat-label">已备案单位</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #fef0f0; color: #f56c6c;">
              <el-icon :size="24"><Warning /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.unfiledMembers }}</div>
              <div class="stat-label">未备案单位</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #fff7e6; color: #e6a23c;">
              <el-icon :size="24"><Clock /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.pendingChanges }}</div>
              <div class="stat-label">待处理变更</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 操作栏 -->
    <el-card class="operation-card" shadow="never">
      <el-row :gutter="20" align="middle">
        <el-col :span="18">
          <el-space>
            <el-button type="primary" :icon="Plus" @click="handleGenerateDirectory">
              生成名录
            </el-button>
            <el-button :icon="Upload" @click="handleFileReport">
              报备名录
            </el-button>
            <el-button :icon="Download" @click="handleExportDirectory">
              导出名录
            </el-button>
            <el-divider direction="vertical" />
            <el-button :icon="Refresh" @click="loadDirectoryData">
              刷新
            </el-button>
          </el-space>
        </el-col>
        <el-col :span="6">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索单位名称"
            :prefix-icon="Search"
            clearable
            @input="handleSearch"
          />
        </el-col>
      </el-row>
    </el-card>

    <!-- 主内容区 -->
    <el-row :gutter="20" class="main-content">
      <!-- 左侧：分组筛选 -->
      <el-col :xs="24" :md="6">
        <el-card class="filter-card" shadow="never">
          <template #header>
            <span>筛选条件</span>
          </template>

          <!-- 报备状态 -->
          <div class="filter-section">
            <h4>报备状态</h4>
            <el-radio-group v-model="filterStatus" size="small" @change="handleFilterChange">
              <el-radio-button label="">全部</el-radio-button>
              <el-radio-button label="filed">已备案</el-radio-button>
              <el-radio-button label="unfiled">未备案</el-radio-button>
              <el-radio-button label="pending">待审核</el-radio-button>
            </el-radio-group>
          </div>

          <el-divider />

          <!-- 成员类型 -->
          <div class="filter-section">
            <h4>成员类型</h4>
            <el-checkbox-group v-model="filterTypes" @change="handleFilterChange">
              <el-space direction="vertical" :size="8">
                <el-checkbox label="subsidiary">子公司</el-checkbox>
                <el-checkbox label="branch">分公司</el-checkbox>
                <el-checkbox label="division">事业部</el-checkbox>
                <el-checkbox label="other">其他</el-checkbox>
              </el-space>
            </el-checkbox-group>
          </div>

          <el-divider />

          <!-- 集团持股比例 -->
          <div class="filter-section">
            <h4>集团持股比例</h4>
            <el-space direction="vertical" :size="8">
              <el-checkbox
                v-model="shareholdingFilters"
                label="full"
                @change="handleFilterChange"
              >
                全资控股 (100%)
              </el-checkbox>
              <el-checkbox
                v-model="shareholdingFilters"
                label="majority"
                @change="handleFilterChange"
              >
                绝对控股 (≥50%)
              </el-checkbox>
              <el-checkbox
                v-model="shareholdingFilters"
                label="significant"
                @change="handleFilterChange"
              >
                相对控股 (最大股东)
              </el-checkbox>
            </el-space>
          </div>

          <el-divider />

          <!-- 预警状态 -->
          <div class="filter-section">
            <h4>预警状态</h4>
            <el-checkbox-group v-model="warningFilters" @change="handleFilterChange">
              <el-space direction="vertical" :size="8">
                <el-checkbox label="shareholderChanged">股东变更预警</el-checkbox>
                <el-checkbox label="definitionChanged">不符合定义预警</el-checkbox>
                <el-checkbox label="licenseExpiring">证照即将过期</el-checkbox>
                <el-checkbox label="infoMismatch">信息不一致</el-checkbox>
              </el-space>
            </el-checkbox-group>
          </div>
        </el-card>
      </el-col>

      <!-- 右侧：成员单位列表 -->
      <el-col :xs="24" :md="18">
        <el-card class="list-card" shadow="never">
          <!-- 批量操作 -->
          <div class="batch-actions" v-if="selectedMembers.length > 0">
            <span>已选择 {{ selectedMembers.length }} 项</span>
            <el-space>
              <el-button size="small" @click="handleBatchFile">
                批量报备
              </el-button>
              <el-button size="small" @click="handleBatchExport">
                批量导出
              </el-button>
              <el-button size="small" type="warning" @click="handleBatchCheck">
                合规性检查
              </el-button>
            </el-space>
          </div>

          <!-- 成员单位表格 -->
          <el-table
            :data="filteredMembers"
            stripe
            style="width: 100%"
            @selection-change="handleSelectionChange"
          >
            <el-table-column type="selection" width="55" />
            <el-table-column prop="name" label="单位名称" width="200" fixed>
              <template #default="{ row }">
                <div class="member-name">
                  <el-icon v-if="row.warning" class="warning-icon"><Warning /></el-icon>
                  {{ row.name }}
                </div>
              </template>
            </el-table-column>
            <el-table-column label="统一社会信用代码" width="180">
              <template #default="{ row }">
                <span class="code-text">{{ row.creditCode }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="type" label="成员类型" width="100" align="center">
              <template #default="{ row }">
                <el-tag :type="getTypeColor(row.type)" size="small">
                  {{ getTypeName(row.type) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="shareholdingRatio" label="集团持股" width="100" align="center">
              <template #default="{ row }">
                <span :class="getShareholdingClass(row.shareholdingRatio)">
                  {{ row.shareholdingRatio }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="符合定义" width="100" align="center">
              <template #default="{ row }">
                <el-tag :type="row.meetsDefinition ? 'success' : 'danger'" size="small">
                  {{ row.meetsDefinition ? '是' : '否' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="filedStatus" label="报备状态" width="100" align="center">
              <template #default="{ row }">
                <el-tag :type="getFiledStatusColor(row.filedStatus)" size="small">
                  {{ getFiledStatusText(row.filedStatus) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="预警信息" width="200">
              <template #default="{ row }">
                <div class="warnings">
                  <el-tag
                    v-for="warning in row.warnings"
                    :key="warning.type"
                    size="small"
                    :type="getWarningTypeColor(warning.severity)"
                    closable
                    @close="handleDismissWarning(row, warning)"
                    style="margin: 2px"
                  >
                    {{ warning.text }}
                  </el-tag>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="filedDate" label="报备日期" width="110" align="center" />
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="{ row }">
                <el-button type="text" size="small" @click="handleViewDetail(row)">
                  查看
                </el-button>
                <el-button type="text" size="small" @click="handleFileSingle(row)">
                  报备
                </el-button>
                <el-dropdown @command="(cmd) => handleRowCommand(cmd, row)">
                  <el-button type="text" size="small">
                    更多<el-icon class="el-icon--right"><ArrowDown /></el-icon>
                  </el-button>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item command="edit">
                        <el-icon><Edit /></el-icon> 编辑信息
                      </el-dropdown-item>
                      <el-dropdown-item command="check">
                        <el-icon><CircleCheck /></el-icon> 合规检查
                      </el-dropdown-item>
                      <el-dropdown-item command="export">
                        <el-icon><Download /></el-icon> 导出
                      </el-dropdown-item>
                      <el-dropdown-item command="history">
                        <el-icon><Clock /></el-icon> 变更历史
                      </el-dropdown-item>
                      <el-dropdown-item divided command="remove">
                        <el-icon><Delete /></el-icon> 移出名录
                      </el-dropdown-item>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
              </template>
            </el-table-column>
          </el-table>

          <!-- 分页 -->
          <div class="pagination-container">
            <el-pagination
              v-model:current-page="pagination.currentPage"
              v-model:page-size="pagination.pageSize"
              :page-sizes="[10, 20, 50, 100]"
              :total="pagination.total"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
            />
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 生成名录对话框 -->
    <el-dialog v-model="showGenerateDialog" title="生成成员单位名录" width="600px">
      <el-form :model="generateForm" :rules="generateRules" ref="generateFormRef" label-width="140px">
        <el-form-item label="名录类型" prop="type">
          <el-radio-group v-model="generateForm.type">
            <el-radio label="annual">年度名录</el-radio>
            <el-radio label="supplement">补充名录</el-radio>
            <el-radio label="adjustment">调整名录</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="报告年度" prop="year">
          <el-date-picker
            v-model="generateForm.year"
            type="year"
            placeholder="选择年度"
            format="YYYY"
            value-format="YYYY"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="报告期次" prop="period">
          <el-select v-model="generateForm.period" placeholder="选择期次" style="width: 100%">
            <el-option label="第一季度" value="Q1" />
            <el-option label="第二季度" value="Q2" />
            <el-option label="第三季度" value="Q3" />
            <el-option label="第四季度" value="Q4" />
            <el-option label="年度" value="annual" />
          </el-select>
        </el-form-item>
        <el-form-item label="适用规则" prop="rule">
          <el-select v-model="generateForm.rule" placeholder="选择适用规则" style="width: 100%">
            <el-option label="《企业集团财务公司管理办法》" value="finance_company" />
            <el-option label="《关于财务公司监管评级有关事项的通知》" value="rating_notice" />
            <el-option label="自定义规则" value="custom" />
          </el-select>
        </el-form-item>
        <el-form-item label="自动筛选" prop="autoFilter">
          <el-checkbox-group v-model="generateForm.autoFilters">
            <el-checkbox label="集团持股≥50%">绝对控股</el-checkbox>
            <el-checkbox label="有金融业务">存在金融业务</el-checkbox>
            <el-checkbox label="信息完整">信息完整</el-checkbox>
            <el-checkbox label="经营正常">经营正常</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        <el-form-item label="包含说明">
          <el-checkbox v-model="generateForm.includeDescription">生成名录说明文件</el-checkbox>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showGenerateDialog = false">取消</el-button>
        <el-button type="primary" @click="handleConfirmGenerate">
          生成名录
        </el-button>
      </template>
    </el-dialog>

    <!-- 报备对话框 -->
    <el-dialog v-model="showFileDialog" title="报备成员单位名录" width="700px">
      <el-form :model="fileForm" :rules="fileRules" ref="fileFormRef" label-width="140px">
        <el-form-item label="报备机构" prop="organization">
          <el-input v-model="fileForm.organization" placeholder="输入报备机构名称" />
        </el-form-item>
        <el-form-item label="报备类型" prop="type">
          <el-radio-group v-model="fileForm.type">
            <el-radio label="initial">初次报备</el-radio>
            <el-radio label="update">更新报备</el-radio>
            <el-radio label="change">变更报备</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="报备期间" prop="period">
          <el-date-picker
            v-model="fileForm.period"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="报备说明" prop="description">
          <el-input
            v-model="fileForm.description"
            type="textarea"
            :rows="4"
            placeholder="请输入报备说明"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="附件上传">
          <el-upload
            ref="uploadRef"
            :action="uploadUrl"
            :on-preview="handlePreview"
            :on-remove="handleRemove"
            :on-success="handleUploadSuccess"
            :before-remove="beforeRemove"
            :limit="5"
            :on-exceed="handleExceed"
            :file-list="fileList"
          >
            <el-button type="primary" :icon="Upload">点击上传</el-button>
            <template #tip>
              <div class="el-upload__tip">
                支持上传报备文件、营业执照、组织结构图等，单个文件不超过10MB
              </div>
            </template>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showFileDialog = false">取消</el-button>
        <el-button type="primary" @click="handleConfirmFile">
          提交报备
        </el-button>
      </template>
    </el-dialog>

    <!-- 合规检查对话框 -->
    <el-dialog v-model="showCheckDialog" title="合规性检查结果" width="900px">
      <el-alert
        :title="`检查完成：共 ${checkResults.length} 项检查`"
        :type="checkResults.filter(r => !r.passed).length > 0 ? 'warning' : 'success'"
        :closable="false"
        style="margin-bottom: 20px"
      >
        <template #default>
          <div>通过：{{ checkResults.filter(r => r.passed).length }} 项</div>
          <div>未通过：{{ checkResults.filter(r => !r.passed).length }} 项</div>
        </template>
      </el-alert>

      <el-table :data="checkResults" stripe max-height="400">
        <el-table-column prop="category" label="检查类别" width="120" />
        <el-table-column prop="item" label="检查项" width="200" />
        <el-table-column label="检查结果" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.passed ? 'success' : 'danger'" size="small">
              {{ row.passed ? '通过' : '不通过' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="说明" min-width="200" />
        <el-table-column label="操作" width="120" align="center">
          <template #default="{ row }">
            <el-button
              v-if="!row.passed"
              type="text"
              size="small"
              @click="handleViewCheckDetail(row)"
            >
              查看详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <template #footer>
        <el-button @click="showCheckDialog = false">关闭</el-button>
        <el-button type="primary" @click="handleExportCheckResults">
          导出检查报告
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Plus, Upload, Download, Refresh, Search, User, CircleCheck, Warning, Clock,
  ArrowDown, Edit, Delete, CircleCheckFilled, UploadFilled
} from '@element-plus/icons-vue'

// ==================== 数据定义 ====================

// 统计数据
const statistics = ref({
  totalMembers: 156,
  filedMembers: 142,
  unfiledMembers: 14,
  pendingChanges: 3
})

// 搜索关键词
const searchKeyword = ref('')

// 筛选条件
const filterStatus = ref('')
const filterTypes = ref(['subsidiary', 'branch', 'division', 'other'])
const shareholdingFilters = ref(['full', 'majority', 'significant'])
const warningFilters = ref(['shareholderChanged', 'definitionChanged', 'licenseExpiring', 'infoMismatch'])

// 模拟成员单位数据
const mockMembers = ref([
  {
    id: 1,
    name: '某集团有限公司A',
    creditCode: '91110000123456789X',
    type: 'subsidiary',
    shareholdingRatio: '100%',
    meetsDefinition: true,
    filedStatus: 'filed',
    warnings: [],
    filedDate: '2024-01-15',
    warning: false
  },
  {
    id: 2,
    name: '某股份有限公司B',
    creditCode: '91110000987654321A',
    type: 'subsidiary',
    shareholdingRatio: '75%',
    meetsDefinition: true,
    filedStatus: 'filed',
    warnings: [
      { type: 'licenseExpiring', text: '营业执照即将过期', severity: 'warning' }
    ],
    filedDate: '2024-01-15',
    warning: true
  },
  {
    id: 3,
    name: '某分公司C',
    creditCode: '91110000A12345678B',
    type: 'branch',
    shareholdingRatio: '100%',
    meetsDefinition: true,
    filedStatus: 'filed',
    warnings: [],
    filedDate: '2024-01-15',
    warning: false
  },
  {
    id: 4,
    name: '某事业部D',
    creditCode: '91110000B87654321C',
    type: 'division',
    shareholdingRatio: '51%',
    meetsDefinition: true,
    filedStatus: 'pending',
    warnings: [
      { type: 'shareholderChanged', text: '股东变更预警', severity: 'error' }
    ],
    filedDate: '2024-01-20',
    warning: true
  },
  {
    id: 5,
    name: '某企业E',
    creditCode: '91110000C76543210D',
    type: 'other',
    shareholdingRatio: '30%',
    meetsDefinition: false,
    filedStatus: 'unfiled',
    warnings: [
      { type: 'definitionChanged', text: '不符合成员单位定义', severity: 'error' },
      { type: 'infoMismatch', text: '信息不一致', severity: 'warning' }
    ],
    filedDate: '',
    warning: true
  }
])

// 筛选后的成员列表
const filteredMembers = ref([...mockMembers.value])

// 选中的成员
const selectedMembers = ref([])

// 分页
const pagination = ref({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

// ==================== 对话框状态 ====================

const showGenerateDialog = ref(false)
const showFileDialog = ref(false)
const showCheckDialog = ref(false)

// 生成名录表单
const generateForm = ref({
  type: 'annual',
  year: new Date().getFullYear().toString(),
  period: 'Q1',
  rule: 'finance_company',
  autoFilters: ['full', 'business', 'complete', 'normal'],
  includeDescription: true
})

const generateRules = {
  type: [{ required: true, message: '请选择名录类型', trigger: 'change' }],
  year: [{ required: true, message: '请选择报告年度', trigger: 'change' }],
  period: [{ required: true, message: '请选择报告期次', trigger: 'change' }],
  rule: [{ required: true, message: '请选择适用规则', trigger: 'change' }]
}

// 报备表单
const fileForm = ref({
  organization: '中国银行保险监督管理委员会',
  type: 'initial',
  period: [],
  description: ''
})

const fileRules = {
  organization: [{ required: true, message: '请输入报备机构', trigger: 'blur' }],
  type: [{ required: true, message: '请选择报备类型', trigger: 'change' }],
  period: [{ required: true, message: '请选择报备期间', trigger: 'change' }],
  description: [{ required: true, message: '请输入报备说明', trigger: 'blur' }]
}

// 上传相关
const uploadUrl = '/api/upload'
const fileList = ref([])

// 合规检查结果
const checkResults = ref([
  { category: '成员资格', item: '集团持股比例', passed: true, description: '持股比例符合要求' },
  { category: '成员资格', item: '金融业务存在', passed: true, description: '存在金融业务' },
  { category: '信息完整性', item: '统一信用代码', passed: true, description: '信用代码有效' },
  { category: '信息完整性', item: '工商信息', passed: true, description: '工商信息完整' },
  { category: '合规性', item: '证照有效期', passed: false, description: '营业执照将于30天后过期' },
  { category: '合规性', item: '信息一致性', passed: false, description: '与工商信息不一致' }
])

// ==================== 方法 ====================

// 加载名录数据
const loadDirectoryData = () => {
  console.log('加载名录数据')
  // 这里从API加载数据
}

// 搜索
const handleSearch = () => {
  console.log('搜索:', searchKeyword.value)
  if (searchKeyword.value) {
    filteredMembers.value = mockMembers.value.filter(member =>
      member.name.includes(searchKeyword.value) ||
      member.creditCode.includes(searchKeyword.value)
    )
  } else {
    filteredMembers.value = [...mockMembers.value]
  }
  pagination.value.total = filteredMembers.value.length
}

// 筛选变更
const handleFilterChange = () => {
  console.log('筛选条件变更')
  // 这里根据筛选条件过滤数据
  applyFilters()
}

// 应用筛选条件
const applyFilters = () => {
  let result = [...mockMembers.value]

  // 报备状态筛选
  if (filterStatus.value) {
    result = result.filter(member => member.filedStatus === filterStatus.value)
  }

  // 类型筛选
  if (filterTypes.value.length > 0) {
    result = result.filter(member => filterTypes.value.includes(member.type))
  }

  // 预警筛选
  if (warningFilters.value.length > 0) {
    result = result.filter(member => {
      if (warningFilters.value.includes('shareholderChanged')) {
        return member.warnings.some(w => w.type === 'shareholderChanged')
      }
      if (warningFilters.value.includes('definitionChanged')) {
        return member.warnings.some(w => w.type === 'definitionChanged')
      }
      if (warningFilters.value.includes('licenseExpiring')) {
        return member.warnings.some(w => w.type === 'licenseExpiring')
      }
      if (warningFilters.value.includes('infoMismatch')) {
        return member.warnings.some(w => w.type === 'infoMismatch')
      }
      return true
    })
  }

  filteredMembers.value = result
  pagination.value.total = result.length
}

// 选择变更
const handleSelectionChange = (selection) => {
  selectedMembers.value = selection
}

// 分页变更
const handleSizeChange = (size) => {
  pagination.value.pageSize = size
}

const handleCurrentChange = (page) => {
  pagination.value.currentPage = page
}

// 生成名录
const handleGenerateDirectory = () => {
  generateForm.value = {
    type: 'annual',
    year: new Date().getFullYear().toString(),
    period: 'Q1',
    rule: 'finance_company',
    autoFilters: ['full', 'business', 'complete', 'normal'],
    includeDescription: true
  }
  showGenerateDialog.value = true
}

// 确认生成
const handleConfirmGenerate = () => {
  console.log('生成名录:', generateForm.value)
  ElMessage.success('名录生成成功！')
  showGenerateDialog.value = false
  // 刷新数据
  loadDirectoryData()
}

// 报备名录
const handleFileReport = () => {
  fileForm.value = {
    organization: '中国银行保险监督管理委员会',
    type: 'initial',
    period: [],
    description: ''
  }
  fileList.value = []
  showFileDialog.value = true
}

// 确认报备
const handleConfirmFile = () => {
  console.log('提交报备:', fileForm.value)
  ElMessage.success('报备申请已提交！')
  showFileDialog.value = false
}

// 导出名录
const handleExportDirectory = () => {
  console.log('导出名录')
  ElMessage.success('已导出成员单位名录')
}

// 查看详情
const handleViewDetail = (member) => {
  console.log('查看详情:', member)
}

// 单个报备
const handleFileSingle = (member) => {
  console.log('单个报备:', member)
  ElMessage.info(`正在为"${member.name}"办理报备手续`)
}

// 行操作命令
const handleRowCommand = (command, row) => {
  switch (command) {
    case 'edit':
      console.log('编辑:', row)
      ElMessage.info('编辑成员单位信息')
      break
    case 'check':
      handleComplianceCheck([row])
      break
    case 'export':
      console.log('导出:', row)
      ElMessage.success(`已导出"${row.name}"的信息`)
      break
    case 'history':
      console.log('变更历史:', row)
      break
    case 'remove':
      handleRemoveMember(row)
      break
  }
}

// 移除成员
const handleRemoveMember = (member) => {
  ElMessageBox.confirm(
    `确定要将"${member.name}"从名录中移除吗？`,
    '确认移除',
    {
      type: 'warning',
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    }
  ).then(() => {
    console.log('移除成员:', member)
    ElMessage.success('已从名录中移除')
  })
}

// 批量操作
const handleBatchFile = () => {
  console.log('批量报备:', selectedMembers.value)
  ElMessage.success(`已为 ${selectedMembers.value.length} 个成员单位办理报备`)
}

const handleBatchExport = () => {
  console.log('批量导出:', selectedMembers.value)
  ElMessage.success(`已导出 ${selectedMembers.value.length} 个成员单位信息`)
}

const handleBatchCheck = () => {
  handleComplianceCheck(selectedMembers.value)
}

// 合规检查
const handleComplianceCheck = (members) => {
  console.log('合规检查:', members)
  // 生成检查结果
  checkResults.value = [
    { category: '成员资格', item: '集团持股比例', passed: true, description: '持股比例符合要求' },
    { category: '成员资格', item: '金融业务存在', passed: true, description: '存在金融业务' },
    { category: '信息完整性', item: '统一信用代码', passed: true, description: '信用代码有效' },
    { category: '信息完整性', item: '工商信息', passed: true, description: '工商信息完整' },
    { category: '合规性', item: '证照有效期', passed: false, description: '营业执照将于30天后过期' },
    { category: '合规性', item: '信息一致性', passed: false, description: '与工商信息不一致' }
  ]
  showCheckDialog.value = true
}

// 查看检查详情
const handleViewCheckDetail = (result) => {
  console.log('查看检查详情:', result)
}

// 导出检查报告
const handleExportCheckResults = () => {
  console.log('导出检查报告:', checkResults.value)
  ElMessage.success('已导出合规检查报告')
  showCheckDialog.value = false
}

// 忽略预警
const handleDismissWarning = (member, warning) => {
  const index = member.warnings.findIndex(w => w.type === warning.type)
  if (index > -1) {
    member.warnings.splice(index, 1)
    // 检查是否还有预警
    member.warning = member.warnings.length > 0
  }
  ElMessage.success('已忽略该预警')
}

// 上传相关方法
const handlePreview = (file) => {
  console.log('预览文件:', file)
}

const handleRemove = (file, fileList) => {
  console.log('移除文件:', file)
}

const handleUploadSuccess = (response, file, fileList) => {
  console.log('上传成功:', response, file)
  ElMessage.success('文件上传成功')
}

const beforeRemove = (file) => {
  return ElMessageBox.confirm(`确定移除 ${file.name} 吗？`)
}

const handleExceed = () => {
  ElMessage.warning('最多只能上传5个文件')
}

// ==================== 辅助方法 ====================

// 获取类型颜色
const getTypeColor = (type) => {
  const colorMap = {
    'subsidiary': 'success',
    'branch': 'primary',
    'division': 'warning',
    'other': 'info'
  }
  return colorMap[type] || 'info'
}

// 获取类型名称
const getTypeName = (type) => {
  const nameMap = {
    'subsidiary': '子公司',
    'branch': '分公司',
    'division': '事业部',
    'other': '其他'
  }
  return nameMap[type] || '未知'
}

// 获取持股比例样式
const getShareholdingClass = (ratio) => {
  const num = parseFloat(ratio)
  if (num === 100) return 'shareholding-full'
  if (num >= 50) return 'shareholding-majority'
  return 'shareholding-normal'
}

// 获取报备状态颜色
const getFiledStatusColor = (status) => {
  const colorMap = {
    'filed': 'success',
    'pending': 'warning',
    'unfiled': 'danger'
  }
  return colorMap[status] || 'info'
}

// 获取报备状态文本
const getFiledStatusText = (status) => {
  const textMap = {
    'filed': '已备案',
    'pending': '待审核',
    'unfiled': '未备案'
  }
  return textMap[status] || '未知'
}

// 获取预警类型颜色
const getWarningTypeColor = (severity) => {
  const colorMap = {
    'error': 'danger',
    'warning': 'warning',
    'info': 'info'
  }
  return colorMap[severity] || 'info'
}

// ==================== 生命周期 ====================

onMounted(() => {
  loadDirectoryData()
  pagination.value.total = mockMembers.value.length
})
</script>

<style scoped lang="scss">
.member-directory-management {
  padding: 20px;

  .page-header {
    margin-bottom: 20px;

    h2 {
      margin: 0 0 10px 0;
      font-size: 24px;
      color: #303133;
    }

    .subtitle {
      margin: 0;
      font-size: 14px;
      color: #909399;
    }
  }

  .stats-row {
    margin-bottom: 20px;

    .stat-card {
      .stat-content {
        display: flex;
        align-items: center;
        gap: 15px;

        .stat-icon {
          width: 50px;
          height: 50px;
          display: flex;
          align-items: center;
          justify-content: center;
          border-radius: 8px;
        }

        .stat-info {
          flex: 1;

          .stat-value {
            font-size: 24px;
            font-weight: 700;
            color: #303133;
            line-height: 1.2;
          }

          .stat-label {
            font-size: 13px;
            color: #909399;
            margin-top: 4px;
          }
        }
      }
    }
  }

  .operation-card {
    margin-bottom: 20px;
  }

  .main-content {
    .filter-card {
      min-height: 600px;

      .filter-section {
        margin-bottom: 20px;

        h4 {
          margin: 0 0 10px 0;
          font-size: 14px;
          color: #606266;
          font-weight: 600;
        }
      }
    }

    .list-card {
      .batch-actions {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 15px;
        margin-bottom: 15px;
        background: #f5f7fa;
        border-radius: 4px;

        span {
          font-size: 14px;
          font-weight: 600;
          color: #303133;
        }
      }

      .member-name {
        display: flex;
        align-items: center;
        gap: 5px;

        .warning-icon {
          color: #e6a23c;
        }
      }

      .code-text {
        font-family: monospace;
        font-size: 12px;
        color: #606266;
      }

      .shareholding-full {
        color: #67c23a;
        font-weight: 600;
      }

      .shareholding-majority {
        color: #409eff;
        font-weight: 600;
      }

      .shareholding-normal {
        color: #909399;
      }

      .warnings {
        display: flex;
        flex-wrap: wrap;
        gap: 4px;
      }

      .pagination-container {
        margin-top: 20px;
        display: flex;
        justify-content: flex-end;
      }
    }
  }
}
</style>
