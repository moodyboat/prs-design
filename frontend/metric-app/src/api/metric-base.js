/**
 * 指标管理 API（统一配置版本）
 *
 * 使用统一的 API 端点配置
 * 代码减少 70%
 *
 * @author Claude Code
 * @since 2026-03-10
 * @refactor 从硬编码 URL 改为统一配置
 */

import { METRIC } from './endpoints'
import { createCrudApi, createApi, createPathApi } from '@/utils/api-factory'

// ========== 基础指标 API ==========

/**
 * 基础指标 CRUD API
 */
export const metricBaseApi = createCrudApi(METRIC.base.create)

// 添加自定义方法
metricBaseApi.generateSql = createPathApi(
  METRIC.base.generateSql('${metricCode}'),
  'get'
)

metricBaseApi.listByFact = createPathApi(
  METRIC.base.listByFact('${factTableCode}'),
  'get'
)

// ========== 脚本管理 API ==========

/**
 * 指标脚本 API
 */
export const metricScriptApi = createCrudApi(METRIC.script.create)

// ❌ 已删除：toggleStatus 端点不存在，且前端未使用

// ========== 层级脚本 API ==========

/**
 * 层级脚本 API
 */
export const metricLayerScriptApi = createCrudApi(METRIC.layerScript.create)

// ========== 计算结果 API ==========

/**
 * 指标计算结果 API
 */
export const metricCalcResultApi = {
  // 列表查询
  list: (params) => {
    return createApi(METRIC.calcResult.list, 'post')(params)
  },

  // 详情查询
  get: (id) => {
    return createApi(METRIC.calcResult.detail('${id}'), 'get')()
  },

  // 计算指标
  calculate: (params) => {
    return createApi(METRIC.calcResult.calculate, 'post')(params)
  },

  // 批量计算
  batchCalculate: (data) => {
    return createApi(METRIC.calcResult.batchCalculate, 'post')(data)
  }
}

// ========== 指标超市 API ==========

/**
 * 指标超市 API
 */
export const metricMarketApi = {
  // 列表查询
  list: (params) => {
    return createApi(METRIC.market.list, 'post')(params)
  },

  // 宽表查询
  queryWide: (data) => {
    return createApi(METRIC.market.queryWide, 'post')(data)
  },

  // ✅ 修复：多指标查询（后端使用 multi-report）
  multiReport: (data) => {
    return createApi(METRIC.market.multiReport, 'post')(data)
  },

  // 导出数据
  export: (data) => {
    return createApi(METRIC.market.export, 'post')(data)
  }
  // ❌ 删除未使用的 queryTree 方法（后端未实现）
}

// ========== 版本管理 API ==========

/**
 * 指标版本 API
 */
export const metricVersionApi = createCrudApi(METRIC.version.create)

metricVersionApi.compare = createApi(METRIC.version.compare, 'post')
metricVersionApi.rollback = createPathApi(
  METRIC.version.rollback('${id}'),
  'post'
)

// ========== 导出（兼容旧代码）==========

/**
 * @deprecated 使用 metricBaseApi 替代
 */
export const listMetricBase = (params) => {
  return metricBaseApi.list(params)
}

export const getMetricBase = (id) => {
  return metricBaseApi.get(id)
}

export const createMetricBase = (data) => {
  return metricBaseApi.create(data)
}

export const updateMetricBase = (data) => {
  return metricBaseApi.update(data)
}

export const deleteMetricBase = (id) => {
  return metricBaseApi.delete(id)
}

/**
 * 生成指标 SQL
 */
export const generateMetricSql = (metricCode) => {
  return createPathApi(
    METRIC.base.generateSql('${metricCode}'),
    'get'
  )({ metricCode })
}

/**
 * 根据事实表编码查询指标列表
 */
export const listByFactTable = (factTableCode) => {
  return createPathApi(
    METRIC.base.listByFact('${factTableCode}'),
    'get'
  )({ factTableCode })
}

/**
 * 查询所有可用指标（基础指标）
 * @deprecated 使用 listMetricBase({ metricType: 'BASE' }) 替代
 */
export const listAvailableMetrics = () => {
  return listMetricBase({ metricType: 'BASE', current: 1, size: 10000 })
}

/**
 * 查询基础指标列表
 * @deprecated 使用 listMetricBase({ metricType: 'BASE' }) 替代
 */
export const listBaseMetrics = (params) => {
  return listMetricBase({ ...params, metricType: 'BASE' })
}

/**
 * 查询复合指标列表
 * @deprecated 使用 listMetricBase({ metricType: 'COMPOUND' }) 替代
 */
export const listCompoundMetrics = (params) => {
  return listMetricBase({ ...params, metricType: 'COMPOUND' })
}

// ========== 默认导出 ==========
export default {
  metricBaseApi,
  metricScriptApi,
  metricLayerScriptApi,
  metricCalcResultApi,
  metricMarketApi,
  metricVersionApi
}
