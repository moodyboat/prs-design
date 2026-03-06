<template>
  <div class="metric-compound-form">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>{{ isEdit ? '编辑复合指标' : '新增复合指标' }}</span>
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
        style="max-width: 1200px"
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

        <!-- 子指标选择 -->
        <el-divider content-position="left">
          <el-icon><Connection /></el-icon>
          子指标选择
        </el-divider>

        <el-alert
          type="info"
          :closable="false"
          style="margin-bottom: 20px"
        >
          <template #title>
            <strong>使用说明：</strong>
          </template>
          <div style="margin-top: 8px">
            1. 点击"添加子指标"按钮选择基础指标<br>
            2. 为每个子指标配置时间偏移（可选）<br>
            3. 在公式表达式中使用子指标名称引用，如：子指标A + 子指标B
          </div>
        </el-alert>

        <el-form-item label="子指标列表">
          <div class="component-container">
            <el-button
              type="primary"
              plain
              @click="showMetricSelector"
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
              <el-table-column prop="baseMetricName" label="子指标名称" width="200" />
              <el-table-column prop="baseMetricCode" label="指标编码" width="180" />
              <el-table-column label="时间偏移类型" width="180">
                <template #default="{ row, $index }">
                  <el-select v-model="row.timeShiftType" placeholder="请选择" size="small">
                    <el-option label="当前" value="CURRENT" />
                    <el-option label="上月" value="LAST_MONTH" />
                    <el-option label="上月末" value="LAST_MONTH_END" />
                    <el-option label="上年末" value="LAST_YEAR_END" />
                    <el-option label="按月偏移" value="MONTH_OFFSET" />
                  </el-select>
                </template>
              </el-table-column>
              <el-table-column label="偏移月数" width="120">
                <template #default="{ row }">
                  <el-input-number
                    v-if="row.timeShiftType === 'MONTH_OFFSET'"
                    v-model="row.timeShiftValue"
                    :min="-120"
                    :max="120"
                    size="small"
                  />
                  <span v-else>-</span>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="100" align="center">
                <template #default="{ $index }">
                  <el-button
                    type="danger"
                    link
                    @click="removeComponent($index)"
                  >
                    删除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>

            <el-empty
              v-else
              description="暂无子指标，请点击上方按钮添加"
              :image-size="100"
            />
          </div>
        </el-form-item>

        <!-- 公式配置 -->
        <el-divider content-position="left">
          <el-icon><EditPen /></el-icon>
          公式配置
        </el-divider>

        <el-alert
          type="warning"
          :closable="false"
          style="margin-bottom: 20px"
        >
          <template #title>
            <strong>公式语法说明：</strong>
          </template>
          <div style="margin-top: 8px">
            • 使用子指标名称作为变量：子指标A + 子指标B<br>
            • 支持的运算符：+ - * / ( )<br>
            • 示例：(子指标A + 子指标B) / 子指标C * 100
          </div>
        </el-alert>

        <el-form-item label="公式表达式" prop="formula">
          <el-input
            v-model="formData.formula"
            type="textarea"
            :rows="4"
            placeholder="请输入公式表达式，如：(指标A + 指标B) / 指标C * 100"
          />
          <div class="form-tip">
            提示：公式中的变量名必须与上方子指标列表中的名称完全一致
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
      </el-form>
    </el-card>

    <!-- 子指标选择对话框 -->
    <el-dialog
      v-model="metricSelectorVisible"
      title="选择子指标"
      width="70%"
      :close-on-click-modal="false"
    >
      <el-form :inline="true" style="margin-bottom: 15px">
        <el-form-item label="搜索">
          <el-input
            v-model="metricSearchKeyword"
            placeholder="输入指标编码或名称搜索"
            clearable
            @keyup.enter="filterMetrics"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="filterMetrics">搜索</el-button>
        </el-form-item>
      </el-form>

      <el-table
        v-loading="metricLoading"
        :data="filteredMetricList"
        border
        highlight-current-row
        @current-change="handleMetricSelect"
        style="width: 100%"
        max-height="400"
      >
        <el-table-column prop="metricCode" label="指标编码" width="180" />
        <el-table-column prop="metricName" label="指标名称" width="200" />
        <el-table-column prop="metricType" label="指标类型" width="120" align="center">
          <template #default="{ row }">
            <el-tag :type="row.metricLevel === 0 ? 'success' : 'warning'">
              L{{ row.metricLevel }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="aggregationType" label="聚合函数" width="150" />
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
      </el-table>

      <template #footer>
        <el-button @click="metricSelectorVisible = false">取消</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  InfoFilled,
  Connection,
  EditPen,
  Plus
} from '@element-plus/icons-vue'
import {
  getMetricCompound,
  createMetricCompound,
  updateMetricCompound,
  listAvailableMetrics
} from '@/api/metric-compound'

const route = useRoute()
const router = useRouter()

// 数据定义
const formRef = ref(null)
const submitLoading = ref(false)
const metricSelectorVisible = ref(false)
const metricLoading = ref(false)
const metricSearchKeyword = ref('')
const allMetricList = ref([])
const filteredMetricList = ref([])

const isEdit = computed(() => !!route.params.id)

const formData = reactive({
  id: null,
  metricCode: '',
  metricName: '',
  metricType: 'COMPOUND',
  formula: '',
  metricComment: '',
  isActive: 1,
  components: [] // 子指标列表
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
  formula: [
    { required: true, message: '请输入公式表达式', trigger: 'blur' }
  ]
}

// 方法
const showMetricSelector = async () => {
  metricSelectorVisible.value = true
  if (allMetricList.value.length === 0) {
    await loadAvailableMetrics()
  }
  filterMetrics()
}

const loadAvailableMetrics = async () => {
  metricLoading.value = true
  try {
    const res = await listAvailableMetrics()
    allMetricList.value = (res.records || []).filter(
      metric => !isEdit.value || metric.metricCode !== formData.metricCode
    )
    filteredMetricList.value = allMetricList.value
  } catch (error) {
    console.error('加载指标列表失败:', error)
    ElMessage.error('加载指标列表失败')
  } finally {
    metricLoading.value = false
  }
}

const filterMetrics = () => {
  if (!metricSearchKeyword.value) {
    filteredMetricList.value = allMetricList.value
  } else {
    const keyword = metricSearchKeyword.value.toLowerCase()
    filteredMetricList.value = allMetricList.value.filter(
      metric =>
        metric.metricCode.toLowerCase().includes(keyword) ||
        metric.metricName.toLowerCase().includes(keyword)
    )
  }
}

const handleMetricSelect = (row) => {
  if (!row) return

  // 检查是否已添加
  if (formData.components.some(c => c.baseMetricCode === row.metricCode)) {
    ElMessage.warning('该指标已添加')
    return
  }

  formData.components.push({
    baseMetricCode: row.metricCode,
    baseMetricName: row.metricName,
    timeShiftType: 'CURRENT',
    timeShiftValue: 0
  })

  metricSelectorVisible.value = false
  ElMessage.success(`已添加子指标：${row.metricName}`)
}

const removeComponent = (index) => {
  formData.components.splice(index, 1)
}

const loadFormData = async () => {
  if (!route.params.id) return

  try {
    const data = await getMetricCompound(route.params.id)

    // 解析JSON字符串为数组
    const parsedData = {
      ...data,
      components: [],
      dimensions: []
    }

    // 解析components字段（JSON字符串 → 数组）
    if (data.components && typeof data.components === 'string') {
      try {
        const components = JSON.parse(data.components)
        // 映射字段名：snake_case → camelCase
        parsedData.components = components.map(comp => ({
          baseMetricCode: comp.base_metric_code,
          baseMetricName: comp.base_metric_name || comp.baseMetricName,
          componentAlias: comp.component_alias || comp.componentAlias,
          timeShiftType: comp.time_shift_type || comp.timeShiftType,
          timeShiftValue: comp.time_shift_value || comp.timeShiftValue || 0,
          displayOrder: comp.display_order || comp.displayOrder
        }))
      } catch (e) {
        console.error('解析components字段失败:', e)
        parsedData.components = []
      }
    } else if (Array.isArray(data.components)) {
      // 如果已经是数组，也需要映射字段名
      parsedData.components = data.components.map(comp => ({
        baseMetricCode: comp.base_metric_code || comp.baseMetricCode,
        baseMetricName: comp.base_metric_name || comp.baseMetricName,
        componentAlias: comp.component_alias || comp.componentAlias,
        timeShiftType: comp.time_shift_type || comp.timeShiftType,
        timeShiftValue: comp.time_shift_value || comp.timeShiftValue || 0,
        displayOrder: comp.display_order || comp.displayOrder
      }))
    }

    // 解析dimensions字段（JSON字符串 → 数组）
    if (data.dimensions && typeof data.dimensions === 'string') {
      try {
        parsedData.dimensions = JSON.parse(data.dimensions)
      } catch (e) {
        console.error('解析dimensions字段失败:', e)
        parsedData.dimensions = []
      }
    } else if (Array.isArray(data.dimensions)) {
      parsedData.dimensions = data.dimensions
    }

    // 将解析后的数据赋值给formData
    Object.assign(formData, parsedData)
  } catch (error) {
    console.error('加载指标详情失败:', error)
    ElMessage.error('加载指标详情失败')
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return

  try {
    await formRef.value.validate()

    // 验证公式中是否包含子指标
    if (formData.components.length === 0) {
      ElMessage.warning('请至少添加一个子指标')
      return
    }

    submitLoading.value = true

    if (isEdit.value) {
      await updateMetricCompound(formData)
      ElMessage.success('更新成功')
    } else {
      await createMetricCompound(formData)
      ElMessage.success('创建成功')
    }

    router.push('/metric/compound')
  } catch (error) {
    if (error !== false) {
      console.error('保存失败:', error)
      if (error.response && error.response.data && error.response.data.message) {
        ElMessage.error(error.response.data.message)
      } else {
        ElMessage.error('保存失败')
      }
    }
  } finally {
    submitLoading.value = false
  }
}

const handleCancel = () => {
  router.push('/metric/compound')
}

// 生命周期
onMounted(() => {
  loadFormData()
})
</script>

<style scoped>
.metric-compound-form {
  height: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.component-container {
  width: 100%;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  padding: 15px;
  background: #fafafa;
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

:deep(.el-alert__title) {
  font-size: 14px;
}
</style>
