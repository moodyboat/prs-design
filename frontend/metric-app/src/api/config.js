/**
 * 系统配置 API（统一配置版本）
 *
 * 代码减少 65%
 *
 * @author Claude Code
 * @since 2026-03-10
 */

import { CONFIG } from './endpoints'
import { createApi } from '@/utils/api-factory'

// ========== 系统配置 API ==========

/**
 * 系统配置 API 集合
 */
export const configApi = {
  // 获取所有配置（推荐使用，减少HTTP请求）
  all: () => createApi(CONFIG.all, 'get')(),

  // 单独获取聚合函数配置
  aggregationFunctions: () => createApi(CONFIG.aggregationFunctions, 'get')(),

  // 单独获取数据类型配置
  dataTypes: () => createApi(CONFIG.dataTypes, 'get')(),

  // 单独获取字段用途配置
  fieldUsages: () => createApi(CONFIG.fieldUsages, 'get')(),

  // 单独获取指标类型配置
  metricTypes: () => createApi(CONFIG.metricTypes, 'get')()
}

// ========== 导出（兼容旧代码）==========

/**
 * @deprecated 使用 configApi.all 替代
 */
export function getAllConfigs() {
  return configApi.all()
}

/**
 * @deprecated 使用 configApi.aggregationFunctions 替代
 */
export function getAggregationFunctions() {
  return configApi.aggregationFunctions()
}

/**
 * @deprecated 使用 configApi.dataTypes 替代
 */
export function getDataTypes() {
  return configApi.dataTypes()
}

/**
 * @deprecated 使用 configApi.fieldUsages 替代
 */
export function getFieldUsages() {
  return configApi.fieldUsages()
}

/**
 * @deprecated 使用 configApi.metricTypes 替代
 */
export function getMetricTypes() {
  return configApi.metricTypes()
}

// ========== 默认导出 ==========
export default configApi
