import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import {
  listDimensionTables,
  listDimensionFields,
  getDimensionTableByCode
} from '@/api/dimension-table'
import { ElMessage } from 'element-plus'

/**
 * 维度数据缓存Store
 * 缓存维度表和字段信息，减少重复API调用
 */
export const useDimensionStore = defineStore('dimension', () => {
  // 状态
  const dimensionTables = ref([])
  const dimensionTableMap = ref(new Map()) // code -> table 映射
  const dimensionFieldsMap = ref(new Map()) // tableCode -> fields[] 映射
  const loading = ref(false)
  const error = ref(null)
  const lastFetchTime = ref(null)
  const cacheExpiry = 5 * 60 * 1000 // 5分钟缓存

  // 计算属性
  const activeTables = computed(() =>
    dimensionTables.value.filter(t => t.isActive === 1)
  )

  const isCacheExpired = computed(() => {
    if (!lastFetchTime.value) return true
    return Date.now() - lastFetchTime.value > cacheExpiry
  })

  /**
   * 加载维度表列表（带缓存）
   */
  async function loadDimensionTables(forceRefresh = false) {
    // 如果有缓存且未过期，直接返回
    if (!forceRefresh && !isCacheExpired.value && dimensionTables.value.length > 0) {
      console.log('[DimensionStore] 使用缓存的维度表列表')
      return dimensionTables.value
    }

    loading.value = true
    error.value = null

    try {
      const response = await listDimensionTables({
        current: 1,
        size: 1000
      })

      if (response.success) {
        dimensionTables.value = response.records || []

        // 更新Map
        dimensionTableMap.value.clear()
        dimensionTables.value.forEach(table => {
          dimensionTableMap.value.set(table.tableCode, table)
        })

        lastFetchTime.value = Date.now()

        console.log('[DimensionStore] 维度表列表加载成功:', {
          total: dimensionTables.value.length,
          active: activeTables.value.length
        })

        return dimensionTables.value
      } else {
        throw new Error(response.message || '加载失败')
      }
    } catch (err) {
      console.error('[DimensionStore] 维度表列表加载失败:', err)
      error.value = err
      ElMessage.error('维度表列表加载失败')
      throw err
    } finally {
      loading.value = false
    }
  }

  /**
   * 根据编码获取维度表（优先从缓存）
   */
  async function getDimensionTableByCodeWithCache(code) {
    // 先从缓存查找
    const cached = dimensionTableMap.value.get(code)
    if (cached) {
      console.log('[DimensionStore] 从缓存获取维度表:', code)
      return cached
    }

    // 缓存未命中，调用API
    try {
      const table = await getDimensionTableByCode(code)
      if (table) {
        dimensionTableMap.value.set(code, table)
        return table
      }
      throw new Error('维度表不存在')
    } catch (err) {
      console.error('[DimensionStore] 获取维度表失败:', code, err)
      throw err
    }
  }

  /**
   * 获取维度字段列表（带缓存）
   */
  async function getDimensionFieldsWithCache(tableCode) {
    // 先从缓存查找
    const cached = dimensionFieldsMap.value.get(tableCode)
    if (cached) {
      console.log('[DimensionStore] 从缓存获取维度字段:', tableCode)
      return cached
    }

    // 调用API获取
    loading.value = true
    try {
      const fields = await listDimensionFields(tableCode)
      if (fields) {
        dimensionFieldsMap.value.set(tableCode, fields)
        return fields
      }
      throw new Error('获取字段失败')
    } catch (err) {
      console.error('[DimensionStore] 维度字段获取失败:', tableCode, err)
      throw err
    } finally {
      loading.value = false
    }
  }

  /**
   * 清除缓存
   */
  function clearCache() {
    dimensionTables.value = []
    dimensionTableMap.value.clear()
    dimensionFieldsMap.value.clear()
    lastFetchTime.value = null
    console.log('[DimensionStore] 缓存已清除')
  }

  /**
   * 清除指定表的字段缓存
   */
  function clearFieldsCache(tableCode) {
    dimensionFieldsMap.value.delete(tableCode)
    console.log('[DimensionStore] 字段缓存已清除:', tableCode)
  }

  /**
   * 刷新维度表列表
   */
  async function refresh() {
    return loadDimensionTables(true)
  }

  return {
    // 状态
    dimensionTables,
    loading,
    error,

    // 计算属性
    activeTables,
    isCacheExpired,

    // 方法
    loadDimensionTables,
    getDimensionTableByCodeWithCache,
    getDimensionFieldsWithCache,
    clearCache,
    clearFieldsCache,
    refresh
  }
})
