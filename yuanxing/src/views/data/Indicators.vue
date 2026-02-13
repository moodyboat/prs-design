<template>
  <div class="indicators-management">
    <div class="page-header">
      <h2>指标管理 - 配置中心</h2>
      <div class="header-actions">
        <el-button @click="dimensionDialogVisible = true">
          <el-icon><Setting /></el-icon>
          维度配置
        </el-button>
        <el-button type="primary" @click="handleAddBasic">
          <el-icon><Plus /></el-icon>
          新增基础指标
        </el-button>
        <el-button type="warning" @click="handleAddDerived">
          <el-icon><Operation /></el-icon>
          新增衍生指标
        </el-button>
      </div>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <el-statistic title="基础指标" :value="basicIndicators.length">
            <template #prefix>
              <el-icon color="#409EFF"><DataLine /></el-icon>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <el-statistic title="衍生指标" :value="derivedIndicators.length">
            <template #prefix>
              <el-icon color="#E6A23C"><Operation /></el-icon>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <el-statistic title="公共维度" :value="dimensions.length">
            <template #prefix>
              <el-icon color="#67C23A"><Grid /></el-icon>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <el-statistic title="来源表" :value="sourceTables.length">
            <template #prefix>
              <el-icon color="#F56C6C"><Files /></el-icon>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
    </el-row>

    <!-- 指标列表 -->
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>指标列表</span>
          <div class="search-filters">
            <el-input
              v-model="searchText"
              placeholder="搜索指标名称、编码"
              style="width: 250px"
              clearable
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
            <el-select v-model="filterCategory" placeholder="全部分类" style="width: 120px" clearable>
              <el-option label="财务" value="财务" />
              <el-option label="风险" value="风险" />
              <el-option label="运营" value="运营" />
              <el-option label="监管" value="监管" />
            </el-select>
            <el-select v-model="filterType" placeholder="全部类型" style="width: 120px" clearable>
              <el-option label="基础指标" value="basic" />
              <el-option label="衍生指标" value="derived" />
            </el-select>
          </div>
        </div>
      </template>

      <el-table :data="filteredIndicators" stripe>
        <el-table-column prop="name" label="指标名称" width="180" />
        <el-table-column prop="code" label="指标编码" width="150" />
        <el-table-column prop="type" label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.type === 'basic' ? 'success' : 'warning'">
              {{ row.type === 'basic' ? '基础' : '衍生' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="category" label="分类" width="100">
          <template #default="{ row }">
            <el-tag type="info">{{ row.category }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sourceTable" label="来源表" width="150" />
        <el-table-column prop="formula" label="计算公式" min-width="200" show-overflow-tooltip />
        <el-table-column prop="dimensions" label="支持维度" width="200">
          <template #default="{ row }">
            <el-tag
              v-for="dim in (row.dimensions || [])"
              :key="dim"
              size="small"
              style="margin: 2px"
            >
              {{ getDimensionName(dim) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="200">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleView(row)">查看</el-button>
            <el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="primary" size="small" @click="handleTest(row)">测试</el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 维度配置对话框 -->
    <el-dialog
      v-model="dimensionDialogVisible"
      title="公共维度配置"
      width="900px"
      :close-on-click-modal="false"
    >
      <el-tabs v-model="dimensionTab">
        <el-tab-pane label="维度清单" name="list">
          <div class="tab-header">
            <el-alert
              title="公共维度说明"
              type="info"
              :closable="false"
              style="flex: 1"
            >
              公共维度是所有指标共有的分析维度，如客户号、币种、机构等。配置后可在指标中选择使用。
            </el-alert>
            <el-button type="primary" size="small" @click="addDimension">
              <el-icon><Plus /></el-icon>
              新增维度
            </el-button>
          </div>

          <el-table :data="dimensions" border size="small" max-height="400">
            <el-table-column type="index" label="序号" width="60" />
            <el-table-column prop="code" label="维度编码" width="150" />
            <el-table-column prop="name" label="维度名称" width="150" />
            <el-table-column prop="table" label="来源维度表" width="180" />
            <el-table-column prop="field" label="来源字段" width="150" />
            <el-table-column label="操作" width="150">
              <template #default="{ row }">
                <el-button link type="primary" size="small" @click="editDimension(row)">编辑</el-button>
                <el-button link type="danger" size="small" @click="deleteDimension(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="批量导入" name="import">
          <el-alert
            title="批量导入维度表结构"
            type="info"
            :closable="false"
            style="margin-bottom: 16px"
          >
            上传包含维度表结构的Excel文件，系统将自动识别维度字段
          </el-alert>
          <el-upload
            action="#"
            :auto-upload="false"
            accept=".xlsx,.xls"
            :on-change="handleUpload"
            drag
          >
            <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
            <div class="el-upload__text">
              将文件拖到此处，或<em>点击上传</em>
            </div>
            <template #tip>
              <div class="el-upload__tip">
                支持 .xlsx、.xls 格式的Excel文件
              </div>
            </template>
          </el-upload>
        </el-tab-pane>
      </el-tabs>
    </el-dialog>

    <!-- 新增/编辑基础指标对话框 -->
    <el-dialog
      v-model="indicatorDialogVisible"
      :title="indicatorDialogTitle"
      width="800px"
      :close-on-click-modal="false"
    >
      <el-form :model="indicatorForm" :rules="indicatorRules" ref="indicatorFormRef" label-width="120px">
        <el-divider content-position="left">基本信息</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="指标名称" prop="name">
              <el-input v-model="indicatorForm.name" placeholder="请输入指标名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="指标编码" prop="code">
              <el-input v-model="indicatorForm.code" placeholder="如：BAL_AVG" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="指标分类" prop="category">
              <el-select v-model="indicatorForm.category" placeholder="请选择分类">
                <el-option label="财务" value="财务" />
                <el-option label="风险" value="风险" />
                <el-option label="运营" value="运营" />
                <el-option label="监管" value="监管" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="数据单位">
              <el-input v-model="indicatorForm.unit" placeholder="如：万元、%" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">数据来源配置</el-divider>
        <el-form-item label="来源表" prop="sourceTable">
          <el-select v-model="indicatorForm.sourceTable" placeholder="请选择来源表" style="width: 100%">
            <el-option label="dtl1（明细表1）" value="dtl1" />
            <el-option label="dtl2（明细表2）" value="dtl2" />
            <el-option label="dtl_loan（贷款明细）" value="dtl_loan" />
            <el-option label="dtl_deposit（存款明细）" value="dtl_deposit" />
          </el-select>
        </el-form-item>

        <el-form-item label="计算字段" prop="field">
          <el-input v-model="indicatorForm.field" placeholder="如：balance（余额字段）">
            <template #append>
              <el-button @click="showFieldHelp">字段说明</el-button>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item label="聚合方式" prop="aggregation">
          <el-radio-group v-model="indicatorForm.aggregation">
            <el-radio label="SUM">求和</el-radio>
            <el-radio label="AVG">平均</el-radio>
            <el-radio label="COUNT">计数</el-radio>
            <el-radio label="MAX">最大值</el-radio>
            <el-radio label="MIN">最小值</el-radio>
            <el-radio label="CUSTOM">自定义</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="自定义公式" v-if="indicatorForm.aggregation === 'CUSTOM'">
          <el-input
            v-model="indicatorForm.formula"
            type="textarea"
            :rows="3"
            placeholder="如：sum(balance*rate)/sum(balance)"
          />
          <div class="help-text">
            支持SQL聚合函数，如：sum()、avg()、count()、max()、min()
          </div>
        </el-form-item>

        <el-divider content-position="left">维度与筛选</el-divider>
        <el-form-item label="支持维度" prop="dimensions">
          <el-checkbox-group v-model="indicatorForm.dimensions">
            <el-checkbox
              v-for="dim in dimensions"
              :key="dim.code"
              :label="dim.code"
            >
              {{ dim.name }}
            </el-checkbox>
          </el-checkbox-group>
        </el-form-item>

        <el-form-item label="筛选条件">
          <el-button size="small" @click="addFilter">
            <el-icon><Plus /></el-icon>
            添加条件
          </el-button>
          <div v-for="(filter, index) in indicatorForm.filters" :key="index" class="filter-row">
            <el-input v-model="filter.field" placeholder="字段名" size="small" style="width: 120px" />
            <el-select v-model="filter.operator" size="small" style="width: 80px">
              <el-option label="=" value="=" />
              <el-option label="IN" value="IN" />
              <el-option label=">" value=">" />
              <el-option label="<" value="<" />
              <el-option label=">=" value=">=" />
              <el-option label="<=" value="<=" />
              <el-option label="LIKE" value="LIKE" />
            </el-select>
            <el-input v-model="filter.value" placeholder="值" size="small" style="width: 150px" />
            <el-button link type="danger" size="small" @click="removeFilter(index)">
              <el-icon><Delete /></el-icon>
              删除
            </el-button>
          </div>
        </el-form-item>

        <el-form-item label="指标描述">
          <el-input
            v-model="indicatorForm.description"
            type="textarea"
            :rows="2"
            placeholder="请输入指标描述"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="indicatorDialogVisible = false">取消</el-button>
        <el-button @click="previewSQL">预览SQL</el-button>
        <el-button type="primary" @click="saveIndicator">保存</el-button>
      </template>
    </el-dialog>

    <!-- 查看指标详情对话框 -->
    <el-dialog
      v-model="viewDialogVisible"
      title="指标详情"
      width="700px"
    >
      <div v-if="currentIndicator">
        <el-descriptions :column="2" border>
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
          <el-descriptions-item label="计算公式" :span="2">
            <code class="formula-code">{{ currentIndicator.formula }}</code>
          </el-descriptions-item>
          <el-descriptions-item label="支持维度" :span="2">
            <el-tag
              v-for="dim in (currentIndicator.dimensions || [])"
              :key="dim"
              size="small"
              style="margin: 2px"
            >
              {{ getDimensionName(dim) }}
            </el-tag>
          </el-descriptions-item>
        </el-descriptions>

        <el-divider>生成的SQL</el-divider>
        <div class="sql-preview">
          <pre><code>{{ generateIndicatorSQL(currentIndicator) }}</code></pre>
        </div>
      </div>
    </el-dialog>

    <!-- SQL预览对话框 -->
    <el-dialog
      v-model="sqlDialogVisible"
      title="SQL预览"
      width="80%"
    >
      <el-input
        v-model="previewSQLContent"
        type="textarea"
        :rows="15"
        readonly
        style="font-family: 'Monaco', 'Consolas', monospace"
      />
      <template #footer>
        <el-button @click="copySQL">复制SQL</el-button>
        <el-button type="primary" @click="sqlDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const searchText = ref('')
const filterCategory = ref('')
const filterType = ref('')
const dimensionDialogVisible = ref(false)
const indicatorDialogVisible = ref(false)
const viewDialogVisible = ref(false)
const sqlDialogVisible = ref(false)
const dimensionTab = ref('list')
const previewSQLContent = ref('')
const currentIndicator = ref(null)

// 公共维度配置
const dimensions = ref([
  { code: 'dim01_custno', name: '客户号', table: 'dim_cust', field: 'custno' },
  { code: 'dim02_ccy', name: '币种', table: 'dim_ccy', field: 'ccy' },
  { code: 'dim03_custplate', name: '客户板块', table: 'dim_cust', field: 'custplate' },
  { code: 'dim04_org', name: '机构', table: 'dim_org', field: 'org_id' },
  { code: 'dim05_product', name: '产品', table: 'dim_product', field: 'product_id' }
])

// 基础指标
const basicIndicators = ref([
  {
    id: 1,
    name: '月日均余额',
    code: 'BAL_AVG',
    category: '财务',
    type: 'basic',
    sourceTable: 'dtl1',
    field: 'balance1',
    aggregation: 'CUSTOM',
    formula: 'sum(balance1)/count(distinct data_date)',
    dimensions: ['dim01_custno', 'dim02_ccy'],
    filters: [],
    unit: '万元',
    description: '按月计算的平均每日余额'
  },
  {
    id: 2,
    name: '月末余额',
    code: 'BAL_END',
    category: '财务',
    type: 'basic',
    sourceTable: 'dtl1',
    field: 'balance1',
    aggregation: 'SUM',
    formula: 'sum(balance1)',
    dimensions: ['dim01_custno', 'dim02_ccy'],
    filters: [],
    unit: '万元',
    description: '月末时点余额'
  },
  {
    id: 3,
    name: '收入当月发生额',
    code: 'INC_MONTH',
    category: '财务',
    type: 'basic',
    sourceTable: 'dtl2',
    field: 'accrual3',
    aggregation: 'SUM',
    formula: 'sum(accrual3)',
    dimensions: ['dim01_custno', 'dim02_ccy'],
    filters: [],
    unit: '万元',
    description: '当月收入累计发生额'
  }
])

// 衍生指标
const derivedIndicators = ref([
  {
    id: 101,
    name: '余额环比',
    code: 'BAL_MOM',
    category: '财务',
    type: 'derived',
    formula: 'BAL_END(当月)/BAL_END(上月)',
    dimensions: ['dim01_custno', 'dim02_ccy'],
    baseIndicators: ['BAL_END'],
    unit: '%',
    description: '当月末余额与上月末余额的比值'
  }
])

// 指标表单
const indicatorFormRef = ref()
const indicatorDialogTitle = ref('新增基础指标')
const indicatorForm = reactive({
  name: '',
  code: '',
  category: '',
  type: 'basic',
  sourceTable: '',
  field: '',
  aggregation: 'SUM',
  formula: '',
  dimensions: [],
  filters: [],
  unit: '',
  description: ''
})

const indicatorRules = {
  name: [{ required: true, message: '请输入指标名称', trigger: 'blur' }],
  code: [
    { required: true, message: '请输入指标编码', trigger: 'blur' },
    { pattern: /^[A-Z0-9_]+$/, message: '只能包含大写字母、数字和下划线', trigger: 'blur' }
  ],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  sourceTable: [{ required: true, message: '请选择来源表', trigger: 'change' }],
  field: [{ required: true, message: '请输入字段', trigger: 'blur' }],
  dimensions: [
    { type: 'array', min: 1, message: '请至少选择一个维度', trigger: 'change' }
  ]
}

// 所有指标
const allIndicators = computed(() => {
  return [...basicIndicators.value, ...derivedIndicators.value]
})

// 来源表统计
const sourceTables = computed(() => {
  const tables = new Set()
  allIndicators.value.forEach(ind => {
    if (ind.sourceTable) tables.add(ind.sourceTable)
  })
  return Array.from(tables)
})

// 过滤后的指标
const filteredIndicators = computed(() => {
  return allIndicators.value.filter(item => {
    const matchSearch = !searchText.value ||
      item.name.includes(searchText.value) ||
      item.code.includes(searchText.value)
    const matchCategory = !filterCategory.value || item.category === filterCategory.value
    const matchType = !filterType.value || item.type === filterType.value
    return matchSearch && matchCategory && matchType
  })
})

// 方法
const getDimensionName = (code) => {
  const dim = dimensions.value.find(d => d.code === code)
  return dim ? dim.name : code
}

const handleAddBasic = () => {
  indicatorDialogTitle.value = '新增基础指标'
  Object.assign(indicatorForm, {
    name: '',
    code: '',
    category: '',
    type: 'basic',
    sourceTable: '',
    field: '',
    aggregation: 'SUM',
    formula: '',
    dimensions: [],
    filters: [],
    unit: '',
    description: ''
  })
  indicatorDialogVisible.value = true
}

const handleAddDerived = () => {
  ElMessage.info('衍生指标配置功能开发中')
}

const handleView = (row) => {
  currentIndicator.value = row
  viewDialogVisible.value = true
}

const handleEdit = (row) => {
  if (row.type === 'derived') {
    ElMessage.info('衍生指标编辑功能开发中')
    return
  }
  indicatorDialogTitle.value = '编辑基础指标'
  Object.assign(indicatorForm, { ...row })
  indicatorDialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除指标"${row.name}"吗？`, '提示', {
    type: 'warning'
  }).then(() => {
    if (row.type === 'basic') {
      const index = basicIndicators.value.findIndex(i => i.id === row.id)
      basicIndicators.value.splice(index, 1)
    } else {
      const index = derivedIndicators.value.findIndex(i => i.id === row.id)
      derivedIndicators.value.splice(index, 1)
    }
    ElMessage.success('删除成功')
  })
}

const handleTest = (row) => {
  ElMessage.success(`正在测试指标"${row.name}"...`)
  // TODO: 实现指标测试功能
}

const addDimension = () => {
  ElMessageBox.prompt('请输入维度信息（格式：编码,名称,来源表,字段）', '新增维度', {
    inputPlaceholder: 'dim06_region,地区,dim_region,region_id',
    inputPattern: /^([^,]+),([^,]+),([^,]+),([^,]+)$/,
    inputErrorMessage: '格式不正确，请使用：编码,名称,来源表,字段'
  }).then(({ value }) => {
    const [code, name, table, field] = value.split(',').map(s => s.trim())
    dimensions.value.push({ code, name, table, field })
    ElMessage.success('添加成功')
  })
}

const editDimension = (row) => {
  ElMessageBox.prompt('请输入维度信息', '编辑维度', {
    inputValue: `${row.code},${row.name},${row.table},${row.field}`,
    inputPlaceholder: '编码,名称,来源表,字段',
    inputPattern: /^([^,]+),([^,]+),([^,]+),([^,]+)$/,
    inputErrorMessage: '格式不正确'
  }).then(({ value }) => {
    const [code, name, table, field] = value.split(',').map(s => s.trim())
    const index = dimensions.value.findIndex(d => d.code === row.code)
    dimensions.value[index] = { code, name, table, field }
    ElMessage.success('更新成功')
  })
}

const deleteDimension = (row) => {
  ElMessageBox.confirm(`确定删除维度"${row.name}"吗？`, '提示', {
    type: 'warning'
  }).then(() => {
    const index = dimensions.value.findIndex(d => d.code === row.code)
    dimensions.value.splice(index, 1)
    ElMessage.success('删除成功')
  })
}

const addFilter = () => {
  indicatorForm.filters.push({ field: '', operator: '=', value: '' })
}

const removeFilter = (index) => {
  indicatorForm.filters.splice(index, 1)
}

const saveIndicator = () => {
  indicatorFormRef.value.validate((valid) => {
    if (valid) {
      const newIndicator = {
        id: Date.now(),
        ...indicatorForm,
        formula: indicatorForm.aggregation === 'CUSTOM'
          ? indicatorForm.formula
          : `${indicatorForm.aggregation.toLowerCase()}(${indicatorForm.field})`,
        filters: [...indicatorForm.filters]
      }
      basicIndicators.value.push(newIndicator)
      ElMessage.success('保存成功')
      indicatorDialogVisible.value = false
    }
  })
}

const previewSQL = () => {
  indicatorFormRef.value.validate((valid) => {
    if (valid) {
      const formula = indicatorForm.aggregation === 'CUSTOM'
        ? indicatorForm.formula
        : `${indicatorForm.aggregation.toLowerCase()}(${indicatorForm.field})`

      const dimFields = (indicatorForm.dimensions || [])
        .map(d => {
          const dim = dimensions.value.find(dim => dim.code === d)
          return dim ? dim.field : d
        })
        .join(',\n\t\t')

      const sql = `SELECT
\t${dimFields},
\t${formula} AS ${indicatorForm.code}
FROM ${indicatorForm.sourceTable}
WHERE data_date BETWEEN '2023-01-01' AND '2023-01-31'
${indicatorForm.filters.length > 0 ? `\tAND ${indicatorForm.filters.map(f => `${f.field} ${f.operator} '${f.value}'`).join('\n\tAND ')}` : ''}
GROUP BY
\t${dimFields}`

      previewSQLContent.value = sql
      sqlDialogVisible.value = true
    }
  })
}

const generateIndicatorSQL = (indicator) => {
  if (indicator.type === 'derived') {
    return `-- 衍生指标: ${indicator.name}\n-- 公式: ${indicator.formula}\n-- 引用基础指标: ${indicator.baseIndicators.join(', ')}`
  }

  const dimFields = (indicator.dimensions || [])
    .map(d => {
      const dim = dimensions.value.find(dim => dim.code === d)
      return dim ? dim.field : d
    })
    .join(',\n\t')

  return `SELECT
\t${dimFields},
\t${indicator.formula} AS ${indicator.code}
FROM ${indicator.sourceTable}
WHERE data_date BETWEEN '2023-01-01' AND '2023-01-31'
${indicator.filters.length > 0 ? `\tAND ${indicator.filters.map(f => `${f.field} ${f.operator} '${f.value}'`).join('\n\tAND ')}` : ''}
GROUP BY
\t${dimFields}`
}

const copySQL = () => {
  navigator.clipboard.writeText(previewSQLContent.value)
  ElMessage.success('SQL已复制到剪贴板')
}

const showFieldHelp = () => {
  ElMessage.info('请输入来源表中的字段名，如：balance（余额字段）')
}

const handleUpload = (file) => {
  ElMessage.success(`文件"${file.name}"上传成功，正在解析...`)
}
</script>

<style scoped lang="scss">
.indicators-management {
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

  .stats-row {
    margin-bottom: 20px;

    .stat-card {
      text-align: center;
    }
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    flex-wrap: wrap;
    gap: 16px;

    .search-filters {
      display: flex;
      gap: 12px;
      flex-wrap: wrap;
    }
  }

  .tab-header {
    display: flex;
    gap: 12px;
    align-items: center;
    margin-bottom: 16px;
  }

  .filter-row {
    display: flex;
    gap: 8px;
    margin-bottom: 8px;
  }

  .help-text {
    font-size: 12px;
    color: #909399;
    margin-top: 4px;
  }

  .formula-code {
    background: #f5f7fa;
    padding: 4px 8px;
    border-radius: 4px;
    font-size: 12px;
  }

  .sql-preview {
    background: #1e1e1e;
    border-radius: 6px;
    padding: 12px;
    max-height: 400px;
    overflow-y: auto;

    pre {
      margin: 0;
      color: #d4d4d4;
      font-size: 12px;
      font-family: 'Monaco', 'Consolas', monospace;
      line-height: 1.5;
    }
  }
}
</style>
