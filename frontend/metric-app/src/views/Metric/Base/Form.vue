<template>
  <div class="metric-base-form">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>{{ isEdit ? '编辑基础指标' : '新增基础指标' }}</span>
          <div>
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
        style="max-width: 900px"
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
              <el-select v-model="formData.metricType" placeholder="请选择指标类型">
                <el-option label="原子指标" value="ATOMIC" />
                <el-option label="衍生指标" value="DERIVED" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="指标单位" prop="metricUnit">
              <el-input
                v-model="formData.metricUnit"
                placeholder="请输入指标单位（如：元、%）"
                maxlength="20"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="数据日期类型" prop="dataDateType">
              <el-select v-model="formData.dataDateType" placeholder="请选择数据日期类型">
                <el-option label="日" value="DAY" />
                <el-option label="月" value="MONTH" />
                <el-option label="年" value="YEAR" />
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

        <el-form-item label="描述" prop="description">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="3"
            placeholder="请输入指标描述"
            maxlength="500"
          />
        </el-form-item>

        <!-- 数据源配置 -->
        <el-divider content-position="left">
          <el-icon><DataAnalysis /></el-icon>
          数据源配置
        </el-divider>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="事实表" prop="factTableCode">
              <el-select
                v-model="formData.factTableCode"
                placeholder="请选择事实表"
                filterable
                @change="handleFactTableChange"
              >
                <el-option
                  v-for="item in factTableList"
                  :key="item.tableCode"
                  :label="item.tableName"
                  :value="item.tableCode"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="度量字段" prop="metricFieldCode">
              <el-select
                v-model="formData.metricFieldCode"
                placeholder="请选择度量字段"
                filterable
                :disabled="!formData.factTableCode"
              >
                <el-option
                  v-for="item in metricFieldList"
                  :key="item.fieldCode"
                  :label="`${item.fieldName} (${item.fieldCode})`"
                  :value="item.fieldCode"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 聚合配置 -->
        <el-divider content-position="left">
          <el-icon><TrendCharts /></el-icon>
          聚合配置
        </el-divider>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="聚合函数" prop="aggregationType">
              <el-select
                v-model="formData.aggregationType"
                placeholder="请选择聚合函数"
                @change="handleAggregationTypeChange"
              >
                <el-option
                  v-for="func in configStore.aggregationFunctions"
                  :key="func.functionCode"
                  :label="`${func.functionName} (${func.functionCode})`"
                  :value="func.functionCode"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12" v-if="showDaysParam">
            <el-form-item label="天数" prop="aggregationParams">
              <el-input-number
                v-model="aggregationDays"
                :min="1"
                :max="365"
                placeholder="请输入天数"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="聚合参数" prop="aggregationParams">
          <el-input
            v-model="formData.aggregationParams"
            type="textarea"
            :rows="3"
            placeholder='JSON格式，如：{"days": 7}'
          />
          <div class="form-tip">
            聚合函数参数（JSON格式），用于SUM_DIV_DAYS等需要参数的函数。例如：{"days": 7}
          </div>
        </el-form-item>

        <el-form-item label="时间范围配置" prop="timeRangeConfig">
          <el-input
            v-model="formData.timeRangeConfig"
            type="textarea"
            :rows="3"
            placeholder='JSON格式，如：{"type": "LAST_N_DAYS", "value": 30}'
          />
          <div class="form-tip">
            时间范围配置（JSON格式），用于筛选数据时间范围
          </div>
        </el-form-item>

        <el-form-item label="备注" prop="metricComment">
          <el-input
            v-model="formData.metricComment"
            type="textarea"
            :rows="3"
            placeholder="请输入备注信息"
            maxlength="500"
          />
        </el-form-item>

        <!-- 过滤条件配置 -->
        <el-divider content-position="left">
          <el-icon><Filter /></el-icon>
          过滤条件配置
        </el-divider>

        <el-alert
          type="info"
          :closable="false"
          style="margin-bottom: 20px"
        >
          <template #title>
            <strong>过滤条件说明：</strong>
          </template>
          <div style="margin-top: 8px">
            <p>• 过滤条件将添加到生成的SQL WHERE子句中</p>
            <p>• 示例：amount > 0 AND status = 'VALID'</p>
            <p>• 使用数据库实际字段名（不是field_code）</p>
          </div>
        </el-alert>

        <el-form-item label="过滤条件" prop="filterCondition">
          <el-input
            v-model="formData.filterCondition"
            type="textarea"
            :rows="4"
            placeholder="例如：amount > 0 AND status = 'VALID'"
          />
          <div class="form-tip">
            WHERE子句的过滤条件，直接使用SQL语法
          </div>
        </el-form-item>

        <!-- 折币配置 -->
        <el-divider content-position="left">
          <el-icon><Coin /></el-icon>
          折币配置
        </el-divider>

        <el-form-item label="是否折币" prop="needCurrencyConversion">
          <el-switch
            v-model="formData.needCurrencyConversion"
            :active-value="1"
            :inactive-value="0"
            active-text="是"
            inactive-text="否"
            @change="handleCurrencyConversionChange"
          />
        </el-form-item>

        <el-row :gutter="20" v-if="formData.needCurrencyConversion === 1">
          <el-col :span="12">
            <el-form-item label="目标币种" prop="targetCurrency">
              <el-select v-model="formData.targetCurrency" placeholder="请选择目标币种">
                <el-option label="人民币 (CNY)" value="CNY" />
                <el-option label="美元 (USD)" value="USD" />
                <el-option label="欧元 (EUR)" value="EUR" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="折币汇率表" prop="exchangeRateTable">
              <el-select v-model="formData.exchangeRateTable" placeholder="请选择汇率表">
                <el-option label="汇率配置表" value="exchange_rate_config" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 维度自动引用 -->
        <el-divider content-position="left">
          <el-icon><Grid /></el-icon>
          维度配置（自动引用）
        </el-divider>

        <el-alert
          type="warning"
          :closable="false"
          style="margin-bottom: 20px"
        >
          <template #title>
            <strong>维度说明：</strong>
          </template>
          <div style="margin-top: 8px">
            <p>• 维度自动从事实表配置中继承，无需手动配置</p>
            <p>• 以下维度将在生成SQL时自动应用</p>
          </div>
        </el-alert>

        <el-form-item label="关联维度">
          <el-tag
            v-for="dim in inheritedDimensions"
            :key="dim.dimFieldCode"
            type="info"
            style="margin-right: 8px; margin-bottom: 8px"
          >
            {{ dim.dimFieldName }} ({{ dim.dimFieldCode }})
          </el-tag>
          <el-tag v-if="inheritedDimensions.length === 0" type="info">
            该事实表暂无配置维度
          </el-tag>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  InfoFilled,
  DataAnalysis,
  TrendCharts,
  Filter,
  Coin,
  Grid
} from '@element-plus/icons-vue'
import {
  getMetricBase,
  createMetricBase,
  updateMetricBase
} from '@/api/metric-base'
import { listFactTables, listFactFields } from '@/api/factTable'
import { useConfigStore } from '@/stores/config'
import { SELECTOR_SIZE } from '@/constants/pagination'

const route = useRoute()
const router = useRouter()
const configStore = useConfigStore()

// 数据定义
const formRef = ref(null)
const submitLoading = ref(false)
const factTableList = ref([])
const metricFieldList = ref([])
const inheritedDimensions = ref([]) // 继承的维度列表

const isEdit = computed(() => !!route.params.id)

const formData = reactive({
  id: null,
  metricCode: '',
  metricName: '',
  metricLevel: 0, // L0基础指标
  metricType: 'BASE', // 修改为BASE
  factTableCode: '',
  metricFieldCode: '',
  aggregationType: '',
  aggregationParams: '',
  timeRangeConfig: '',
  metricUnit: '',
  dataDateType: 'DAY',
  description: '',
  metricComment: '',
  filterCondition: '', // 新增：过滤条件
  needCurrencyConversion: 0, // 新增：是否折币
  targetCurrency: '', // 新增：目标币种
  exchangeRateTable: '', // 新增：折币汇率表
  isActive: 1
})

const formRules = {
  metricCode: [
    { required: true, message: '请输入指标编码', trigger: 'blur' },
    { pattern: /^[A-Z0-9_]+$/, message: '指标编码只能包含大写字母、数字和下划线', trigger: 'blur' }
  ],
  metricName: [
    { required: true, message: '请输入指标名称', trigger: 'blur' }
  ],
  metricType: [
    { required: true, message: '请选择指标类型', trigger: 'change' }
  ],
  factTableCode: [
    { required: true, message: '请选择事实表', trigger: 'change' }
  ],
  metricFieldCode: [
    { required: true, message: '请选择度量字段', trigger: 'change' }
  ],
  aggregationType: [
    { required: true, message: '请选择聚合函数', trigger: 'change' }
  ]
}

const showDaysParam = computed(() => {
  return formData.aggregationType === 'SUM_DIV_DAYS'
})

const aggregationDays = ref(7)

// 监听聚合函数变化
watch(aggregationDays, (val) => {
  if (showDaysParam.value) {
    formData.aggregationParams = JSON.stringify({ days: val })
  }
})

// 方法
const handleFactTableChange = async (tableCode) => {
  formData.metricFieldCode = ''
  inheritedDimensions.value = []

  if (!tableCode) {
    metricFieldList.value = []
    return
  }

  try {
    const res = await listFactFields({
      tableCode,
      current: 1,
      size: SELECTOR_SIZE
    })

    // 只显示度量类型的字段
    metricFieldList.value = (res.records || []).filter(
      field => field.fieldUsage === 'METRIC' || field.fieldUsage === 'DIMENSION_AND_METRIC'
    )

    // 自动加载维度（用于显示）
    const dimensionFields = (res.records || []).filter(
      field => field.fieldUsage === 'DIMENSION' || field.fieldUsage === 'DIMENSION_AND_METRIC'
    )
    inheritedDimensions.value = dimensionFields.map(field => ({
      dimFieldCode: field.fieldCode,
      dimFieldName: field.fieldName,
      dimTableCode: field.dimTableCode || tableCode
    }))
  } catch (error) {
    console.error('加载度量字段失败:', error)
    ElMessage.error('加载度量字段失败')
  }
}

const handleAggregationTypeChange = (type) => {
  if (type === 'SUM_DIV_DAYS') {
    formData.aggregationParams = JSON.stringify({ days: aggregationDays.value })
  } else {
    formData.aggregationParams = ''
  }
}

const handleCurrencyConversionChange = (val) => {
  if (val === 0) {
    formData.targetCurrency = ''
    formData.exchangeRateTable = ''
  }
}

const loadFactTables = async () => {
  try {
    const res = await listFactTables({ current: 1, size: SELECTOR_SIZE })
    factTableList.value = res.records || []
  } catch (error) {
    console.error('加载事实表失败:', error)
    ElMessage.error('加载事实表失败')
  }
}

const loadFormData = async () => {
  if (!route.params.id) return

  try {
    const data = await getMetricBase(route.params.id)
    Object.assign(formData, data)

    // 加载度量字段列表和维度
    if (formData.factTableCode) {
      const res = await listFactFields({
        tableCode: formData.factTableCode,
        current: 1,
        size: SELECTOR_SIZE
      })
      metricFieldList.value = (res.records || []).filter(
        field => field.fieldUsage === 'METRIC' || field.fieldUsage === 'DIMENSION_AND_METRIC'
      )

      // 加载维度信息
      const dimensionFields = (res.records || []).filter(
        field => field.fieldUsage === 'DIMENSION' || field.fieldUsage === 'DIMENSION_AND_METRIC'
      )
      inheritedDimensions.value = dimensionFields.map(field => ({
        dimFieldCode: field.fieldCode,
        dimFieldName: field.fieldName,
        dimTableCode: field.dimTableCode || formData.factTableCode
      }))
    }

    // 解析聚合参数
    if (formData.aggregationParams && formData.aggregationType === 'SUM_DIV_DAYS') {
      try {
        const params = JSON.parse(formData.aggregationParams)
        aggregationDays.value = params.days || 7
      } catch (e) {
        console.error('解析聚合参数失败:', e)
      }
    }
  } catch (error) {
    console.error('加载指标详情失败:', error)
    ElMessage.error('加载指标详情失败')
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return

  try {
    await formRef.value.validate()

    submitLoading.value = true

    if (isEdit.value) {
      await updateMetricBase(formData)
      ElMessage.success('更新成功')
    } else {
      await createMetricBase(formData)
      ElMessage.success('创建成功')
    }

    router.push('/metric/base')
  } catch (error) {
    if (error !== false) {
      console.error('保存失败:', error)
      ElMessage.error('保存失败')
    }
  } finally {
    submitLoading.value = false
  }
}

const handleCancel = () => {
  router.push('/metric/base')
}

// 生命周期
onMounted(() => {
  loadFactTables()
  loadFormData()
})
</script>

<style scoped>
.metric-base-form {
  height: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.form-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 5px;
  line-height: 1.5;
}

:deep(.el-divider__text) {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  color: #303133;
}

:deep(.el-select) {
  width: 100%;
}

:deep(.el-input-number) {
  width: 100%;
}
</style>
