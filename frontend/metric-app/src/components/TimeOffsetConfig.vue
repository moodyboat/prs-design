<template>
  <el-card shadow="never" class="time-offset-config">
    <template #header>
      <div class="card-header">
        <span>时间偏移配置</span>
      </div>
    </template>

    <el-form-item label="时间偏移类型" prop="timeShiftType">
      <el-select
        v-model="localConfig.timeShiftType"
        placeholder="请选择时间偏移类型"
        style="width: 100%"
        @change="handleTimeShiftChange"
      >
        <el-option
          v-for="item in timeOffsetTypes"
          :key="item.value"
          :label="item.label"
          :value="item.value"
        >
          <div style="display: flex; justify-content: space-between">
            <span>{{ item.label }}</span>
            <span style="color: #8492a6; font-size: 13px">{{ item.description }}</span>
          </div>
        </el-option>
      </el-select>
    </el-form-item>

    <el-alert
      v-if="generatedSql"
      type="info"
      :closable="false"
      style="margin-top: 15px"
    >
      <template #title>
        <strong>生成的SQL表达式：</strong>
      </template>
      <div style="margin-top: 8px; font-family: monospace">
        <code>{{ generatedSql }}</code>
      </div>
    </el-alert>
  </el-card>
</template>

<script setup>
import { ref, reactive, watch, computed } from 'vue'

const props = defineProps({
  modelValue: {
    type: Object,
    default: () => ({
      timeShiftType: 'CURRENT_MONTH'
    })
  }
})

const emit = defineEmits(['update:modelValue'])

const localConfig = reactive({
  timeShiftType: props.modelValue?.timeShiftType || 'CURRENT_MONTH'
})

// 时间偏移类型选项
const timeOffsetTypes = ref([
  { value: 'CURRENT_MONTH', label: '当月', description: '当前ETL日期' },
  { value: 'LAST_MONTH', label: '上月', description: 'ETL日期-1月' },
  { value: 'LAST_MONTH_END', label: '上月末', description: '上月最后一天' },
  { value: 'LAST_YEAR_END', label: '上年末', description: '去年最后一天' },
  { value: 'MONTH_1_AGO', label: '1个月前', description: 'ETL日期-1月' },
  { value: 'MONTH_3_AGO', label: '3个月前', description: 'ETL日期-3月' },
  { value: 'MONTH_12_AGO', label: '12个月前（同比）', description: 'ETL日期-12月' },
  { value: 'YEAR_START', label: '年初', description: '当前年第一天' },
  { value: 'YEAR_END', label: '年末', description: '当前年最后一天' }
])

// 生成SQL表达式预览
const generatedSql = computed(() => {
  return buildTimeOffsetSql(localConfig.timeShiftType, '${etl_date}')
})

const buildTimeOffsetSql = (type, param) => {
  const expressions = {
    'CURRENT_MONTH': param,
    'LAST_MONTH': `DATE_ADD(${param}, INTERVAL -1 MONTH)`,
    'LAST_MONTH_END': `LAST_DAY(DATE_ADD(${param}, INTERVAL -1 MONTH))`,
    'LAST_YEAR_END': `DATE_FORMAT(DATE_ADD(${param}, INTERVAL -1 YEAR), '%Y-12-31')`,
    'MONTH_1_AGO': `DATE_ADD(${param}, INTERVAL -1 MONTH)`,
    'MONTH_3_AGO': `DATE_ADD(${param}, INTERVAL -3 MONTH)`,
    'MONTH_12_AGO': `DATE_ADD(${param}, INTERVAL -12 MONTH)`,
    'YEAR_START': `DATE_FORMAT(${param}, '%Y-01-01')`,
    'YEAR_END': `DATE_FORMAT(${param}, '%Y-12-31')`
  }
  return expressions[type] || param
}

const handleTimeShiftChange = () => {
  emit('update:modelValue', { ...localConfig })
}

watch(
  () => props.modelValue,
  (newVal) => {
    if (newVal) {
      Object.assign(localConfig, newVal)
    }
  },
  { deep: true }
)
</script>

<style scoped>
.time-offset-config {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

code {
  background-color: #f5f7fa;
  padding: 2px 6px;
  border-radius: 3px;
  color: #409eff;
}
</style>
