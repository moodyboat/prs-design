import { baseInstance } from '@/utils/request'

/**
 * 查询指标列表（用于选择器）
 */
export const listMetricsForSelector = (params) => {
  return baseInstance({
    url: '/v1/metric/market/list',
    method: 'post',
    data: params
  })
}

/**
 * 查询单指标数据（支持下钻）
 */
export const querySingleMetric = (params) => {
  return baseInstance({
    url: '/v1/metric/market/query-single',
    method: 'post',
    data: params
  })
}

/**
 * 查询多指标宽表数据
 */
export const queryWideTable = (params) => {
  return baseInstance({
    url: '/v1/metric/market/query-wide',
    method: 'post',
    data: params
  })
}

/**
 * 查询指标支持的维度列表
 */
export const getMetricDimensions = (metricCode) => {
  return baseInstance({
    url: `/v1/metric/market/dimensions/${metricCode}`,
    method: 'get'
  })
}

/**
 * 导出查询结果
 */
export const exportQueryResult = (params) => {
  return baseInstance({
    url: '/v1/metric/market/export',
    method: 'post',
    data: params,
    responseType: 'blob'
  })
}

/**
 * 获取指标趋势数据（用于图表）
 */
export const getMetricTrend = (params) => {
  return baseInstance({
    url: '/v1/metric/market/trend',
    method: 'post',
    data: params
  })
}
