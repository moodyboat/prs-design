<template>
  <el-card shadow="never" class="currency-conversion-config">
    <template #header>
      <div class="card-header">
        <span>币种折算配置</span>
      </div>
    </template>

    <el-form-item label="是否币种折算">
      <el-switch
        v-model="localConfig.currencyConversion"
        :active-value="1"
        :inactive-value="0"
        active-text="是"
        inactive-text="否"
        @change="handleCurrencyConversionChange"
      />
    </el-form-item>

    <template v-if="localConfig.currencyConversion === 1">
      <el-form-item label="目标币种" prop="targetCurrency">
        <el-select
          v-model="localConfig.targetCurrency"
          placeholder="请选择目标币种"
          style="width: 100%"
          @change="handleConfigChange"
        >
          <el-option
            v-for="currency in availableCurrencies"
            :key="currency"
            :label="currency"
            :value="currency"
          >
            <span style="float: left">{{ currency }}</span>
            <span style="float: right; color: #8492a6; font-size: 13px">
              {{ getCurrencyName(currency) }}
            </span>
          </el-option>
        </el-select>
      </el-form-item>

      <el-form-item label="汇率日期" prop="exchangeRateDateType">
        <el-select
          v-model="localConfig.exchangeRateDateType"
          placeholder="请选择汇率日期类型"
          style="width: 100%"
          @change="handleConfigChange"
        >
          <el-option label="当月" value="CURRENT_MONTH" />
          <el-option label="上月末" value="LAST_MONTH_END" />
          <el-option label="上年末" value="LAST_YEAR_END" />
        </el-select>
      </el-form-item>

      <el-alert
        v-if="localConfig.targetCurrency"
        type="info"
        :closable="false"
        style="margin-top: 15px"
      >
        <template #title>
          <strong>币种折算说明：</strong>
        </template>
        <div style="margin-top: 8px">
          将所有币种的值折算为 <strong>{{ localConfig.targetCurrency }}</strong>，
          使用 <strong>{{ getExchangeRateDateLabel(localConfig.exchangeRateDateType) }}</strong> 的汇率
        </div>
      </el-alert>
    </template>
  </el-card>
</template>

<script setup>
import { ref, reactive, watch, onMounted } from 'vue'
import { getAvailableTargetCurrencies } from '@/api/exchange-rate'

const props = defineProps({
  modelValue: {
    type: Object,
    default: () => ({
      currencyConversion: 0,
      targetCurrency: '',
      exchangeRateDateType: 'LAST_MONTH_END'
    })
  }
})

const emit = defineEmits(['update:modelValue'])

const localConfig = reactive({
  currencyConversion: props.modelValue?.currencyConversion || 0,
  targetCurrency: props.modelValue?.targetCurrency || '',
  exchangeRateDateType: props.modelValue?.exchangeRateDateType || 'LAST_MONTH_END'
})

const availableCurrencies = ref([]) // 初始为空，从API加载

const currencyNames = {
  USD: '美元',
  CNY: '人民币',
  EUR: '欧元',
  GBP: '英镑',
  JPY: '日元'
}

const getCurrencyName = (code) => {
  return currencyNames[code] || code
}

const getExchangeRateDateLabel = (type) => {
  const labels = {
    'CURRENT_MONTH': '当月',
    'LAST_MONTH_END': '上月末',
    'LAST_YEAR_END': '上年末'
  }
  return labels[type] || type
}

const handleCurrencyConversionChange = () => {
  if (localConfig.currencyConversion === 0) {
    localConfig.targetCurrency = ''
    localConfig.exchangeRateDateType = 'LAST_MONTH_END'
  }
  handleConfigChange()
}

const handleConfigChange = () => {
  emit('update:modelValue', { ...localConfig })
}

const loadAvailableCurrencies = async () => {
  try {
    const response = await getAvailableTargetCurrencies()
    if (response && Array.isArray(response)) {
      availableCurrencies.value = response
    } else {
      // 如果API调用失败，使用默认值
      availableCurrencies.value = ['USD', 'CNY', 'EUR', 'GBP', 'JPY']
      console.warn('使用默认币种列表')
    }
  } catch (error) {
    console.error('加载可用币种失败:', error)
    // 失败时使用默认值
    availableCurrencies.value = ['USD', 'CNY', 'EUR', 'GBP', 'JPY']
  }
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

onMounted(() => {
  loadAvailableCurrencies()
})
</script>

<style scoped>
.currency-conversion-config {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
