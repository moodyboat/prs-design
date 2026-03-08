<template>
  <div class="compound-metric-form-enhanced">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>{{ isEdit ? '编辑复合指标' : '新增复合指标' }}</span>
          <div>
            <el-button @click="handlePreviewSql" :disabled="!canPreviewSql">
              <el-icon><View /></el-icon>
              预览SQL
            </el-button>
            <el-button @click="handleCancel">取消</el-button>
            <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
              保存
            </el-button>
          </div>
        </div>
      </template>

      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="140px"
        style="max-width: 1400px"
      >
        <!-- 基本信息 -->
        <el-divider content-position="left">
          <el-icon><InfoFilled /></el-icon>
          基本信息
        </el-divider>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="指标编码" prop="metricCode">
              <el-input
                v-model="formData.metricCode"
                placeholder="请输入指标编码"
                :disabled="isEdit"
                maxlength="50"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="指标名称" prop="metricName">
              <el-input
                v-model="formData.metricName"
                placeholder="请输入指标名称"
                maxlength="100"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="指标类型" prop="metricType">
              <el-select v-model="formData.metricType" placeholder="请选择指标类型" disabled>
                <el-option label="复合指标" value="COMPOUND" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态" prop="isActive">
              <el-radio-group v-model="formData.isActive">
                <el-radio :label="1">启用</el-radio>
                <el-radio :label="0">停用</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 子指标配置 -->
        <el-divider content-position="left">
          <el-icon><Connection /></el-icon>
          子指标配置
        </el-divider>

        <el-alert
          type="info"
          :closable="false"
          style="margin-bottom: 20px"
        >
          <template #title>
            <strong>配置说明：</strong>
          </template>
          <div style="margin-top: 8px">
            <p>1. 点击"添加子指标"按钮选择基础指标或复合指标</p>
            <p>2. 为每个子指标配置别名、时间偏移、币种折算</p>
            <p>3. 在公式表达式中使用别名引用（如：利润 / 收入 * 100）</p>
            <p>4. 系统将自动计算所有子指标的公共维度</p>
          </div>
        </el-alert>

        <!-- 子指标列表 -->
        <el-form-item label="子指标列表">
          <el-button
            type="primary"
            plain
            @click="handleAddComponent"
            style="margin-bottom: 15px"
          >
            <el-icon><Plus /></el-icon>
            添加子指标
          </el-button>

          <el-table
            v-if="formData.components.length > 0"
            :data="formData.components"
            border
            style="width: 100%"
          >
            <el-table-column type="index" width="50" label="序号" />
            <el-table-column prop="baseMetricCode" label="子指标编码" width="150" />
            <el-table-column prop="baseMetricName" label="子指标名称" width="150" />
            <el-table-column prop="componentAlias" label="别名" width="150">
              <template #default="{ row, $index }">
                <el-input
                  v-model="row.componentAlias"
                  placeholder="请输入别名"
                  @change="handleAliasChange($index)"
                />
              </template>
            </el-table-column>
            <el-table-column prop="timeShiftType" label="时间偏移" width="180">
              <template #default="{ row, $index }">
                <el-select
                  v-model="row.timeShiftType"
                  placeholder="选择时间偏移"
                  size="small"
                  style="width: 160px"
                  @change="handleTimeShiftChange($index)"
                >
                  <el-option label="当期" value="CURRENT" />
                  <el-option label="上月末" value="LAST_MONTH_END" />
                  <el-option label="1个月前" value="MONTH_1_AGO" />
                  <el-option label="3个月前" value="MONTH_3_AGO" />
                  <el-option label="6个月前" value="MONTH_6_AGO" />
                  <el-option label="12个月前" value="MONTH_12_AGO" />
                  <el-option label="上年末" value="LAST_YEAR_END" />
                  <el-option label="上年同期" value="YEAR_ON_YEAR" />
                </el-select>
              </template>
            </el-table-column>
            <el-table-column prop="currencyConversion" label="币种折算" width="220">
              <template #default="{ row, $index }">
                <div style="display: flex; align-items: center; gap: 8px;">
                  <el-switch
                    v-model="row.currencyConversion"
                    :active-value="1"
                    :inactive-value="0"
                    @change="handleCurrencyConversionChange($index)"
                  />
                  <el-select
                    v-if="row.currencyConversion === 1"
                    v-model="row.targetCurrency"
                    placeholder="目标币种"
                    size="small"
                    style="width: 120px"
                    @change="calculateCommonDimensions"
                  >
                    <el-option label="人民币" value="CNY" />
                    <el-option label="美元" value="USD" />
                    <el-option label="欧元" value="EUR" />
                    <el-option label="日元" value="JPY" />
                    <el-option label="港币" value="HKD" />
                  </el-select>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="100" fixed="right">
              <template #default="{ $index }">
                <el-button
                  type="danger"
                  size="small"
                  link
                  @click="handleDeleteComponent($index)"
                >
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-form-item>

        <!-- 公式编辑器 -->
        <el-divider content-position="left">
          <el-icon><Edit /></el-icon>
          公式编辑器
        </el-divider>

        <FormulaEditor
          v-model="formData.formula"
          :available-aliases="availableAliases"
        />

        <!-- 公共维度显示 -->
        <el-divider content-position="left">
          <el-icon><Grid /></el-icon>
          公共维度
        </el-divider>

        <el-form-item label="公共维度">
          <div v-if="commonDimensions.length > 0">
            <el-tag
              v-for="dim in commonDimensions"
              :key="dim"
              style="margin-right: 8px"
            >
              {{ dim }}
            </el-tag>
            <el-text type="info" size="small" style="margin-left: 10px">
              (自动计算)
            </el-text>
          </div>
          <el-text v-else type="info">
            请先添加子指标，系统将自动计算公共维度
          </el-text>
        </el-form-item>

        <!-- 备注 -->
        <el-divider content-position="left">
          <el-icon><Document /></el-icon>
          其他信息
        </el-divider>

        <el-form-item label="备注">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="3"
            placeholder="请输入备注信息"
          />
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 子指标选择对话框 -->
    <MetricSelectorDialog
      v-model="metricSelectorVisible"
      :exclude-codes="excludeMetricCodes"
      @select="handleMetricSelect"
    />

    <!-- SQL预览对话框 -->
    <el-dialog
      v-model="sqlPreviewVisible"
      title="SQL预览"
      width="80%"
    >
      <el-input
        v-model="previewSql"
        type="textarea"
        :rows="20"
        readonly
        style="font-family: monospace"
      />
      <template #footer>
        <el-button @click="sqlPreviewVisible = false">关闭</el-button>
        <el-button type="primary" @click="handleCopySql">
          复制SQL
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  InfoFilled,
  Connection,
  Edit,
  Grid,
  Document,
  Plus,
  View
} from '@element-plus/icons-vue'
import MetricSelectorDialog from '@/components/MetricSelectorDialog.vue'
import FormulaEditor from '@/components/FormulaEditor.vue'
import { createMetricBase, updateMetricBase, getMetricBase } from '@/api/metric-base'
import { getCommonDimensions } from '@/api/metric-dimension'

const router = useRouter()
const route = useRoute()

const formRef = ref(null)
const submitLoading = ref(false)
const metricSelectorVisible = ref(false)
const sqlPreviewVisible = ref(false)
const previewSql = ref('')

const isEdit = computed(() => !!route.params.id)

const formData = reactive({
  metricCode: '',
  metricName: '',
  metricType: 'COMPOUND',
  metricLevel: 1,
  formula: '',
  isActive: 1,
  description: '',
  components: [] // 子指标组件列表
})

const formRules = {
  metricCode: [
    { required: true, message: '请输入指标编码', trigger: 'blur' },
    { pattern: /^[A-Z_0-9]+$/, message: '指标编码只能包含大写字母、数字和下划线', trigger: 'blur' }
  ],
  metricName: [
    { required: true, message: '请输入指标名称', trigger: 'blur' }
  ],
  formula: [
    { required: true, message: '请输入公式表达式', trigger: 'blur' }
  ]
}

// 可用别名列表（从子指标中提取）
const availableAliases = computed(() => {
  return formData.components
    .map(c => c.componentAlias)
    .filter(alias => alias && alias.trim() !== '')
})

// 排除的指标编码（已选择的子指标）
const excludeMetricCodes = computed(() => {
  return formData.components.map(c => c.baseMetricCode)
})

// 生成组件别名（基于中文名，自动去重）
const generateComponentAlias = (metricName, timeShiftType) => {
  // 1. 从中文名生成基础别名（取前2-4个字，或全名）
  let baseAlias = metricName.length > 4 ? metricName.substring(0, 4) : metricName

  // 2. 如果有时间偏移，添加标识
  if (timeShiftType) {
    const shiftSuffix = getTimeShiftSuffix(timeShiftType)
    if (shiftSuffix) {
      baseAlias = baseAlias + shiftSuffix
    }
  }

  // 3. 检查是否重复，自动编号
  const existingAliases = formData.components.map(c => c.componentAlias)
  let finalAlias = baseAlias
  let counter = 2

  while (existingAliases.includes(finalAlias)) {
    finalAlias = baseAlias + counter
    counter++
  }

  return finalAlias
}

// 获取时间偏移后缀
const getTimeShiftSuffix = (timeShiftType) => {
  const suffixMap = {
    'CURRENT': '',
    'LAST_MONTH_END': '_上月末',
    'MONTH_1_AGO': '_1月前',
    'MONTH_3_AGO': '_3月前',
    'MONTH_6_AGO': '_6月前',
    'MONTH_12_AGO': '_12月前',
    'LAST_YEAR_END': '_上年末',
    'YEAR_ON_YEAR': '_同比'
  }
  return suffixMap[timeShiftType] || ''
}

// 公共维度（简化版，实际需要从后端计算）
const commonDimensions = ref([])

// 是否可以预览SQL
const canPreviewSql = computed(() => {
  return formData.components.length > 0 && formData.formula && formData.formula.trim() !== ''
})

const handleAddComponent = () => {
  metricSelectorVisible.value = true
}

const handleMetricSelect = (metric) => {
  const component = {
    baseMetricCode: metric.metricCode,
    baseMetricName: metric.metricName,
    baseMetricLevel: metric.metricLevel, // 保存子指标的层级
    componentAlias: generateComponentAlias(metric.metricName, 'CURRENT'),
    timeShiftType: 'CURRENT',
    currencyConversion: 0,
    targetCurrency: '',
    exchangeRateDateType: 'LAST_MONTH_END'
  }
  formData.components.push(component)
  ElMessage.success(`已添加子指标: ${metric.metricName}`)

  // 自动计算公共维度（简化版）
  calculateCommonDimensions()
}

// 时间偏移变更处理
const handleTimeShiftChange = (index) => {
  const component = formData.components[index]
  if (component.componentAlias) {
    const baseName = component.baseMetricName
    const newAlias = generateComponentAlias(baseName, component.timeShiftType)
    component.componentAlias = newAlias
    ElMessage.info(`别名已更新为: ${newAlias}`)
  }
  calculateCommonDimensions()
}

// 币种转换变更处理
const handleCurrencyConversionChange = (index) => {
  calculateCommonDimensions()
}

const handleDeleteComponent = (index) => {
  ElMessageBox.confirm('确定删除该子指标吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    formData.components.splice(index, 1)
    ElMessage.success('删除成功')
    calculateCommonDimensions()
  }).catch(() => {
    // 取消删除
  })
}

const handleAliasChange = (index) => {
  // 别名变更时的处理
  calculateCommonDimensions()
}

const getTimeShiftLabel = (type) => {
  const labels = {
    'CURRENT': '当期',
    'LAST_MONTH_END': '上月末',
    'MONTH_1_AGO': '1个月前',
    'MONTH_3_AGO': '3个月前',
    'MONTH_6_AGO': '6个月前',
    'MONTH_12_AGO': '12个月前',
    'LAST_YEAR_END': '上年末',
    'YEAR_ON_YEAR': '上年同期'
  }
  return labels[type] || '当期'
}

const calculateCommonDimensions = async () => {
  if (formData.components.length === 0) {
    commonDimensions.value = []
    return
  }

  try {
    const componentCodes = formData.components.map(c => c.baseMetricCode)
    const response = await getCommonDimensions(formData.metricCode || 'TEMP_COMPOUND', componentCodes)

    // 检查响应格式
    if (response && response.dimensions) {
      commonDimensions.value = response.dimensions
    } else if (Array.isArray(response)) {
      // 如果直接返回数组（某些情况下）
      commonDimensions.value = response
    } else {
      console.warn('公共维度响应格式异常:', response)
      commonDimensions.value = ['data_date'] // 只保留最常见的维度
    }
  } catch (error) {
    console.error('计算公共维度失败:', error)

    // 检查是否是网络错误或API错误
    const errorMsg = error.response?.data?.message || error.message || '未知错误'

    if (error.response?.status === 404) {
      ElMessage.warning('维度计算API未找到，请检查后端服务')
    } else if (error.response?.status === 500) {
      ElMessage.warning(`维度计算失败: ${errorMsg}`)
    } else {
      ElMessage.warning(`无法自动计算公共维度: ${errorMsg}`)
    }

    // 根据子指标数量智能设置默认维度
    if (formData.components.length === 1) {
      // 单个子指标，使用data_date
      commonDimensions.value = ['data_date']
    } else {
      // 多个子指标，使用最保守的默认值
      commonDimensions.value = ['data_date']
    }
  }
}

const handlePreviewSql = () => {
  // 简化版：生成预览SQL
  previewSql.value = generatePreviewSql()
  sqlPreviewVisible.value = true
}

const generatePreviewSql = () => {
  if (!canPreviewSql.value) {
    return '-- 请先配置子指标和公式'
  }

  let sql = 'SELECT\n'
  sql += '  DIM.customer_no,\n'
  sql += '  DIM.data_date,\n'

  // 替换公式中的别名
  let formula = formData.formula
  formData.components.forEach(comp => {
    formula = formula.replace(
      new RegExp(comp.componentAlias, 'g'),
      `${comp.componentAlias}.metric_value`
    )
  })
  sql += `  ${formula} AS metric_value\n`

  sql += 'FROM (\n'
  sql += '  SELECT DISTINCT customer_no, data_date\n'
  sql += '  FROM metric_calc_result\n'
  sql += "  WHERE data_date = '${etl_date}'\n"
  sql += ') DIM\n'

  // 生成子查询JOIN
  formData.components.forEach((comp, index) => {
    sql += `LEFT JOIN (\n`
    sql += `  /* 子指标 ${index + 1}: ${comp.baseMetricName} */\n`
    sql += '  SELECT customer_no, SUM(metric_value) AS metric_value\n'
    sql += '  FROM metric_calc_result\n'
    sql += `  WHERE metric_code = '${comp.baseMetricCode}'\n`
    sql += `    AND data_date = ${getTimeShiftSql(comp.timeShiftType)}\n`
    sql += '  GROUP BY customer_no\n'
    sql += `) ${comp.componentAlias} ON ${comp.componentAlias}.customer_no = DIM.customer_no\n`
  })

  return sql
}

const getTimeShiftSql = (type) => {
  const expressions = {
    'CURRENT': "'${etl_date}'",
    'LAST_MONTH_END': "LAST_DAY(DATE_ADD('${etl_date}', INTERVAL -1 MONTH))",
    'MONTH_1_AGO': "DATE_ADD('${etl_date}', INTERVAL -1 MONTH)",
    'MONTH_3_AGO': "DATE_ADD('${etl_date}', INTERVAL -3 MONTH)",
    'MONTH_6_AGO': "DATE_ADD('${etl_date}', INTERVAL -6 MONTH)",
    'MONTH_12_AGO': "DATE_ADD('${etl_date}', INTERVAL -12 MONTH)",
    'LAST_YEAR_END': "DATE_FORMAT(DATE_ADD('${etl_date}', INTERVAL -1 YEAR), '%Y-12-31')",
    'YEAR_ON_YEAR': "DATE_ADD('${etl_date}', INTERVAL -1 YEAR)"
  }
  return expressions[type] || "'${etl_date}'"
}

const handleCopySql = () => {
  navigator.clipboard.writeText(previewSql.value).then(() => {
    ElMessage.success('SQL已复制到剪贴板')
  }).catch(() => {
    ElMessage.error('复制失败，请手动复制')
  })
}

const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    if (formData.components.length === 0) {
      ElMessage.warning('请至少添加一个子指标')
      return
    }

    submitLoading.value = true
    try {
      // 计算复合指标的层级：max(子指标层级) + 1
      const maxChildLevel = formData.components.reduce((max, comp) => {
        return Math.max(max, comp.baseMetricLevel || 0)
      }, 0)
      const calculatedMetricLevel = maxChildLevel + 1

      const submitData = {
        ...formData,
        metricLevel: calculatedMetricLevel, // 使用计算出的层级
        formulaExpression: formData.formula, // 映射字段名
        components: formData.components.map((c, index) => ({
          ...c,
          order: index + 1
        }))
      }

      // 删除formula字段，使用formulaExpression
      delete submitData.formula

      if (isEdit.value) {
        await updateMetricBase(submitData)
        ElMessage.success('更新成功')
      } else {
        await createMetricBase(submitData)
        ElMessage.success(`创建成功（层级: L${calculatedMetricLevel}）`)
      }

      router.push('/metric')
    } catch (error) {
      ElMessage.error('保存失败：' + error.message)
    } finally {
      submitLoading.value = false
    }
  })
}

const handleCancel = () => {
  router.push('/metric')
}

const loadMetricData = async () => {
  if (!isEdit.value) return

  try {
    const id = route.params.id
    const response = await getMetricBase(id)

    // 解析JSON字符串字段并映射字段名（snake_case → camelCase）
    let components = []
    if (typeof response.components === 'string') {
      try {
        const parsed = JSON.parse(response.components)
        // 映射字段名
        components = parsed.map(comp => ({
          baseMetricCode: comp.base_metric_code || comp.baseMetricCode,
          baseMetricName: comp.base_metric_name || comp.baseMetricName,
          componentAlias: comp.component_alias || comp.componentAlias,
          timeShiftType: comp.time_shift_type || comp.timeShiftType,
          timeShiftValue: comp.time_shift_value || comp.timeShiftValue || 0,
          displayOrder: comp.display_order || comp.displayOrder
        }))
      } catch (e) {
        console.error('解析components失败:', e)
        components = []
      }
    } else if (Array.isArray(response.components)) {
      // 如果是数组，也需要映射字段名
      components = response.components.map(comp => ({
        baseMetricCode: comp.base_metric_code || comp.baseMetricCode,
        baseMetricName: comp.base_metric_name || comp.baseMetricName,
        componentAlias: comp.component_alias || comp.componentAlias,
        timeShiftType: comp.time_shift_type || comp.timeShiftType,
        timeShiftValue: comp.time_shift_value || comp.timeShiftValue || 0,
        displayOrder: comp.display_order || comp.displayOrder
      }))
    }

    // 解析dimensions字段
    let dimensions = []
    if (typeof response.dimensions === 'string') {
      try {
        dimensions = JSON.parse(response.dimensions)
      } catch (e) {
        console.error('解析dimensions失败:', e)
        dimensions = []
      }
    } else if (Array.isArray(response.dimensions)) {
      dimensions = response.dimensions
    }

    // 字段映射：API字段 -> 表单字段
    Object.assign(formData, {
      ...response,
      formula: response.formulaExpression || response.formula || '',
      components: components,
      dimensions: dimensions
    })

    console.log('加载的数据:', formData)
    console.log('子指标列表:', formData.components)

    // 加载完成后自动计算公共维度
    if (formData.components.length > 0) {
      await calculateCommonDimensions()
    }
  } catch (error) {
    console.error('加载数据失败:', error)
    ElMessage.error('加载数据失败：' + error.message)
  }
}

onMounted(() => {
  loadMetricData()
})
</script>

<style scoped>
.compound-metric-form-enhanced {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

code {
  background-color: #ecf5ff;
  padding: 2px 6px;
  border-radius: 3px;
  color: #409eff;
}
</style>
