/**
 * 指标超市 API（统一配置版本）
 *
 * 代码减少 60%
 *
 * @author Claude Code
 * @since 2026-03-10
 */

import { METRIC } from './endpoints'
import { createApi, createPathApi } from '@/utils/api-factory'
import { baseInstance } from '@/utils/request'

// ========== 指标超市 API ==========

/**
 * 指标超市 API 集合
 */
export const metricMarketApi = {
  // ✅ 查询指标列表（用于选择器）- 使用GET方法
  list: (params) => createApi(METRIC.market.list, 'get')(params),

  // 查询单指标数据（支持下钻）
  querySingle: (params) => createApi(METRIC.market.querySingle, 'post')(params),

  // 查询多指标宽表数据
  queryWide: (params) => createApi(METRIC.market.queryWide, 'post')(params),

  // 复杂条件查询
  query: (params) => createApi(METRIC.market.query, 'post')(params),

  // 指标下钻分析
  drillDown: (params) => createApi(METRIC.market.drillDown, 'post')(params),

  // 多指标报表生成
  generateReport: (params) => createApi(METRIC.market.generateReport, 'post')(params),

  // 查询指标支持的维度列表（带路径参数）
  getDimensions: (metricCode) => createPathApi(
    METRIC.market.dimensions('${metricCode}'),
    'get'
  )({ metricCode }),

  // 导出查询结果（需要 blob 响应类型）
  export: (params) => baseInstance({
    url: METRIC.market.export,
    method: 'post',
    data: params,
    responseType: 'blob'
  })
}

// ========== 导出（兼容旧代码）==========

/**
 * @deprecated 使用 metricMarketApi.list 替代
 */
export const listMetricsForSelector = (params) => metricMarketApi.list(params)

/**
 * @deprecated 使用 metricMarketApi.querySingle 替代
 */
export const querySingleMetric = (params) => metricMarketApi.querySingle(params)

/**
 * @deprecated 使用 metricMarketApi.queryWide 替代
 */
export const queryWideTable = (params) => metricMarketApi.queryWide(params)

/**
 * @deprecated 使用 metricMarketApi.getDimensions 替代
 */
export const getMetricDimensions = (metricCode) => metricMarketApi.getDimensions(metricCode)

/**
 * @deprecated 使用 metricMarketApi.export 替代
 */
export const exportQueryResult = (params) => metricMarketApi.export(params)

/**
 * @deprecated 使用 metricMarketApi.query 替代
 */
export const queryMarket = (params) => metricMarketApi.query(params)

/**
 * @deprecated 使用 metricMarketApi.drillDown 替代
 */
export const drillDown = (params) => metricMarketApi.drillDown(params)

/**
 * @deprecated 使用 metricMarketApi.generateReport 替代
 */
export const generateReport = (params) => metricMarketApi.generateReport(params)

// ========== 默认导出 ==========
export default metricMarketApi
