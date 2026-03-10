import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import {
  listMetricBase,
  getMetricByCode,
  generateMetricSql
} from '@/api/metric-base'
import { ElMessage } from 'element-plus'

/**
 * 指标数据缓存Store
 * 缓存指标列表和详情，减少重复API调用
 */
export const useMetricStore = defineStore('metric', () => {
  // 状态
  const metricList = ref([])
  const metricMap = ref(new Map()) // code -> metric 映射
  const sqlCache = ref(new Map()) // code -> SQL 映射
  const loading = ref(false)
  const error = ref(null)
  const lastFetchTime = ref(null)
  const cacheExpiry = 5 * 60 * 1000 // 5分钟缓存

  // 计算属性
  const baseMetrics = computed(() =>
    metricList.value.filter(m => m.metricType === 'BASE')
  )

  const compoundMetrics = computed(() =>
    metricList.value.filter(m => m.metricType === 'COMPOUND')
  )

  const isCacheExpired = computed(() => {
    if (!lastFetchTime.value) return true
    return Date.now() - lastFetchTime.value > cacheExpiry
  })

  /**
   * 加载指标列表（带缓存）
   */
  async function loadMetricList(forceRefresh = false) {
    // 如果有缓存且未过期，直接返回
    if (!forceRefresh && !isCacheExpired.value && metricList.value.length > 0) {
      console.log('[MetricStore] 使用缓存的指标列表')
      return metricList.value
    }

    loading.value = true
    error.value = null

    try {
      const response = await listMetricBase({
        current: 1,
        size: 1000 // 获取所有指标
      })

      if (response.success) {
        metricList.value = response.records || []

        // 更新Map
        metricMap.value.clear()
        metricList.value.forEach(metric => {
          metricMap.value.set(metric.metricCode, metric)
        })

        lastFetchTime.value = Date.now()

        console.log('[MetricStore] 指标列表加载成功:', {
          total: metricList.value.length,
          base: baseMetrics.value.length,
          compound: compoundMetrics.value.length
        })

        return metricList.value
      } else {
        throw new Error(response.message || '加载失败')
      }
    } catch (err) {
      console.error('[MetricStore] 指标列表加载失败:', err)
      error.value = err
      ElMessage.error('指标列表加载失败')
      throw err
    } finally {
      loading.value = false
    }
  }

  /**
   * 根据编码获取指标（优先从缓存）
   */
  async function getMetricByCodeWithCache(code) {
    // 先从缓存查找
    const cached = metricMap.value.get(code)
    if (cached) {
      console.log('[MetricStore] 从缓存获取指标:', code)
      return cached
    }

    // 缓存未命中，调用API
    try {
      const metric = await getMetricByCode(code)
      if (metric) {
        metricMap.value.set(code, metric)
        return metric
      }
      throw new Error('指标不存在')
    } catch (err) {
      console.error('[MetricStore] 获取指标失败:', code, err)
      throw err
    }
  }

  /**
   * 生成指标SQL（带缓存）
   */
  async function generateSqlWithCache(code) {
    // 先从缓存查找
    const cached = sqlCache.value.get(code)
    if (cached) {
      console.log('[MetricStore] 从缓存获取SQL:', code)
      return cached
    }

    // 调用API生成
    try {
      const sql = await generateMetricSql(code)
      if (sql) {
        sqlCache.value.set(code, sql)
        return sql
      }
      throw new Error('SQL生成失败')
    } catch (err) {
      console.error('[MetricStore] SQL生成失败:', code, err)
      throw err
    }
  }

  /**
   * 清除缓存
   */
  function clearCache() {
    metricList.value = []
    metricMap.value.clear()
    sqlCache.value.clear()
    lastFetchTime.value = null
    console.log('[MetricStore] 缓存已清除')
  }

  /**
   * 清除SQL缓存
   */
  function clearSqlCache(code = null) {
    if (code) {
      sqlCache.value.delete(code)
      console.log('[MetricStore] SQL缓存已清除:', code)
    } else {
      sqlCache.value.clear()
      console.log('[MetricStore] 所有SQL缓存已清除')
    }
  }

  /**
   * 刷新指标列表
   */
  async function refresh() {
    return loadMetricList(true)
  }

  return {
    // 状态
    metricList,
    loading,
    error,

    // 计算属性
    baseMetrics,
    compoundMetrics,
    isCacheExpired,

    // 方法
    loadMetricList,
    getMetricByCodeWithCache,
    generateSqlWithCache,
    clearCache,
    clearSqlCache,
    refresh
  }
})
