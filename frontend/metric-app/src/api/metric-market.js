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

/**
 * 复杂条件查询（新增）
 *
 * 支持多指标、多维度、时间范围等复杂条件查询
 * @param {Object} params - 查询参数
 * @param {Array<string>} params.metricCodes - 指标编码列表
 * @param {Object} params.dimensionFilters - 维度筛选条件
 * @param {string} params.startDate - 开始日期
 * @param {string} params.endDate - 结束日期
 * @param {string} params.orderBy - 排序字段
 * @param {string} params.orderDirection - 排序方向 (ASC/DESC)
 * @param {number} params.current - 页码
 * @param {number} params.size - 每页大小
 * @param {boolean} params.aggregate - 是否聚合
 * @param {Array<string>} params.aggregateBy - 聚合维度
 * @returns {Promise} 查询响应
 */
export const queryMarket = (params) => {
  return baseInstance({
    url: '/v1/metric/market/query',
    method: 'post',
    data: params
  })
}

/**
 * 指标下钻分析（新增）
 *
 * 支持按维度层级逐级下钻分析数据
 * @param {Object} params - 下钻参数
 * @param {string} params.metricCode - 指标编码
 * @param {Array<Object>} params.drillPath - 下钻路径
 * @param {number} params.currentLevel - 当前层级
 * @param {Object} params.parentFilters - 父级过滤条件
 * @param {string} params.startDate - 开始日期
 * @param {string} params.endDate - 结束日期
 * @param {string} params.aggregationType - 聚合类型 (SUM/AVG/COUNT/MAX/MIN)
 * @param {number} params.limit - 返回记录数限制
 * @returns {Promise} 下钻响应
 */
export const drillDown = (params) => {
  return baseInstance({
    url: '/v1/metric/market/drill-down',
    method: 'post',
    data: params
  })
}

/**
 * 多指标报表生成（新增）
 *
 * 支持多指标数据合并、行维度/列维度配置、百分比计算等
 * @param {Object} params - 报表生成参数
 * @param {Array<string>} params.metricCodes - 指标编码列表
 * @param {Object} params.dimensionFilters - 维度筛选条件
 * @param {string} params.startDate - 开始日期
 * @param {string} params.endDate - 结束日期
 * @param {Array<string>} params.rowDimensions - 行维度（用于分组）
 * @param {Array<string>} params.columnDimensions - 列维度（用于列展开）
 * @param {boolean} params.showPercentage - 是否显示百分比
 * @param {boolean} params.showYoY - 是否显示环比
 * @param {string} params.reportType - 报表类型 (TABLE/CHART/PIVOT)
 * @param {string} params.orderBy - 排序字段
 * @param {string} params.orderDirection - 排序方向 (ASC/DESC)
 * @param {number} params.pageSize - 每页大小（0表示不分页）
 * @param {number} params.currentPage - 页码
 * @returns {Promise} 报表生成响应
 */
export const generateReport = (params) => {
  return baseInstance({
    url: '/v1/metric/market/generate-report',
    method: 'post',
    data: params
  })
}
