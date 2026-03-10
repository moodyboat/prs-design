import { storeToRefs } from 'pinia'
import { computed } from 'vue'
import { useAppStore, useUserStore, useMetricStore, useDimensionStore, useConfigStore } from '@/stores'

/**
 * 使用应用状态的Composable
 * 简化组件中对Store的访问
 */
export function useAppState() {
  const store = useAppStore()
  const {
    isLoading,
    globalLoading,
    sidebarCollapsed,
    breadcrumb,
    pageTitle
  } = storeToRefs(store)

  return {
    ...store,

    // 响应式状态
    isLoading,
    globalLoading,
    sidebarCollapsed,
    breadcrumb,
    pageTitle
  }
}

/**
 * 使用用户信息的Composable
 */
export function useUser() {
  const store = useUserStore()
  const { currentUser, username, displayName, isAuthenticated } = storeToRefs(store)

  return {
    ...store,

    // 响应式状态
    currentUser,
    username,
    displayName: computed(() => displayName.value),
    isAuthenticated
  }
}

/**
 * 使用指标数据的Composable
 */
export function useMetrics() {
  const store = useMetricStore()
  const { metricList, loading, error, baseMetrics, compoundMetrics } = storeToRefs(store)

  return {
    ...store,

    // 响应式状态
    metricList,
    loading,
    error,
    baseMetrics,
    compoundMetrics
  }
}

/**
 * 使用维度数据的Composable
 */
export function useDimensions() {
  const store = useDimensionStore()
  const { dimensionTables, loading, error, activeTables } = storeToRefs(store)

  return {
    ...store,

    // 响应式状态
    dimensionTables,
    loading,
    error,
    activeTables
  }
}

/**
 * 使用系统配置的Composable
 */
export function useConfigs() {
  const store = useConfigStore()
  const {
    aggregationFunctions,
    dataTypes,
    fieldUsages,
    metricTypes,
    loading
  } = storeToRefs(store)

  return {
    ...store,

    // 响应式状态
    aggregationFunctions,
    dataTypes,
    fieldUsages,
    metricTypes,
    loading
  }
}
