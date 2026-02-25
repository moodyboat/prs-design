import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getAllConfigs } from '@/api/config'
import { ElMessage } from 'element-plus'

/**
 * 系统配置Store
 * 管理所有动态配置项（聚合函数、数据类型、字段用途、指标类型）
 */
export const useConfigStore = defineStore('config', () => {
  // 状态
  const aggregationFunctions = ref([])
  const dataTypes = ref([])
  const fieldUsages = ref([])
  const metricTypes = ref([])
  const loading = ref(false)
  const loaded = ref(false)
  const error = ref(null)

  /**
   * 加载所有配置（带降级策略）
   * 如果API调用失败，使用最小默认配置确保系统可用
   */
  async function loadConfigs() {
    // 避免重复加载
    if (loaded.value) {
      return
    }

    loading.value = true
    error.value = null

    try {
      const response = await getAllConfigs()

      aggregationFunctions.value = response.aggregationFunctions || []
      dataTypes.value = response.dataTypes || []
      fieldUsages.value = response.fieldUsages || []
      metricTypes.value = response.metricTypes || []

      loaded.value = true

      console.log('[ConfigStore] 配置加载成功:', {
        aggregationFunctions: aggregationFunctions.value.length,
        dataTypes: dataTypes.value.length,
        fieldUsages: fieldUsages.value.length,
        metricTypes: metricTypes.value.length
      })

    } catch (err) {
      console.error('[ConfigStore] 配置加载失败，使用降级配置:', err)
      error.value = err

      // 降级策略：使用最小默认配置
      aggregationFunctions.value = [
        { functionCode: 'SUM', functionName: '求和' },
        { functionCode: 'AVG', functionName: '平均值' },
        { functionCode: 'COUNT', functionName: '计数' },
        { functionCode: 'MIN', functionName: '最小值' },
        { functionCode: 'MAX', functionName: '最大值' }
      ]

      dataTypes.value = [
        { typeCode: 'VARCHAR', typeName: '字符串', typeCategory: 'STRING' },
        { typeCode: 'INT', typeName: '整数', typeCategory: 'NUMERIC' },
        { typeCode: 'DECIMAL', typeName: '精确小数', typeCategory: 'NUMERIC' },
        { typeCode: 'DATE', typeName: '日期', typeCategory: 'DATE' },
        { typeCode: 'DATETIME', typeName: '日期时间', typeCategory: 'DATE' }
      ]

      fieldUsages.value = [
        { usageCode: 'DIMENSION', usageName: '维度' },
        { usageCode: 'MEASURE', usageName: '度量' },
        { usageCode: 'BOTH', usageName: '通用' }
      ]

      metricTypes.value = [
        { typeCode: 'BASE', typeName: '基础指标', level: 0 },
        { typeCode: 'COMPOUND', typeName: '复合指标', level: 1 }
      ]

      loaded.value = true

      // 友好提示（仅在开发环境）
      if (import.meta.env.DEV) {
        ElMessage.warning('配置加载失败，使用默认配置')
      }
    } finally {
      loading.value = false
    }
  }

  /**
   * 重新加载配置
   */
  async function reloadConfigs() {
    loaded.value = false
    await loadConfigs()
  }

  /**
   * 根据functionCode获取聚合函数名称
   */
  function getAggregationFunctionName(functionCode) {
    const func = aggregationFunctions.value.find(f => f.functionCode === functionCode)
    return func ? func.functionName : functionCode
  }

  /**
   * 根据typeCode获取数据类型名称
   */
  function getDataTypeName(typeCode) {
    const type = dataTypes.value.find(t => t.typeCode === typeCode)
    return type ? type.typeName : typeCode
  }

  /**
   * 根据usageCode获取字段用途名称
   */
  function getFieldUsageName(usageCode) {
    const usage = fieldUsages.value.find(u => u.usageCode === usageCode)
    return usage ? usage.usageName : usageCode
  }

  /**
   * 根据typeCode获取指标类型名称
   */
  function getMetricTypeName(typeCode) {
    const type = metricTypes.value.find(t => t.typeCode === typeCode)
    return type ? type.typeName : typeCode
  }

  return {
    // 状态
    aggregationFunctions,
    dataTypes,
    fieldUsages,
    metricTypes,
    loading,
    loaded,
    error,

    // 方法
    loadConfigs,
    reloadConfigs,
    getAggregationFunctionName,
    getDataTypeName,
    getFieldUsageName,
    getMetricTypeName
  }
})
