import { baseInstance } from '@/utils/request'

/**
 * 查询指标列表（分页）- 统一管理基础指标和复合指标
 * @param {Object} params - 查询参数
 * @param {String} params.metricType - 指标类型过滤：BASE/COMPOUND/DERIVED，不传则查询全部
 * @param {Number} params.metricLevel - 指标层级过滤：0/1/2...，不传则查询全部
 */
export const listMetricBase = (params) => {
  return baseInstance({
    url: '/v1/metric/base/list',
    method: 'post',
    data: params
  })
}

/**
 * 查询所有基础指标（用于子指标选择）
 * @deprecated 请使用 listMetricBase({ metricType: 'BASE' })
 */
export const listAvailableMetrics = () => {
  return listMetricBase({ metricType: 'BASE', current: 1, size: 10000 })
}

/**
 * 根据事实表编码查询指标列表
 */
export const listByFactTable = (factTableCode) => {
  return baseInstance({
    url: `/v1/metric/base/list-by-fact/${factTableCode}`,
    method: 'get'
  })
}

/**
 * 查询指标详情（基础指标或复合指标）
 */
export const getMetricBase = (id) => {
  return baseInstance({
    url: `/v1/metric/base/${id}`,
    method: 'get'
  })
}

/**
 * 新增指标（自动判断类型）
 * - 如果 metricType 为 COMPOUND 或 DERIVED，将调用复合指标创建逻辑
 * - 否则调用基础指标创建逻辑
 */
export const createMetricBase = (data) => {
  return baseInstance({
    url: '/v1/metric/base',
    method: 'post',
    data
  })
}

/**
 * 更新指标（自动判断类型）
 * - 如果 metricType 为 COMPOUND 或 DERIVED，将调用复合指标更新逻辑
 * - 否则调用基础指标更新逻辑
 */
export const updateMetricBase = (data) => {
  return baseInstance({
    url: '/v1/metric/base',
    method: 'post',
    data
  })
}

/**
 * 删除指标
 */
export const deleteMetricBase = (id) => {
  return baseInstance({
    url: `/v1/metric/base/${id}`,
    method: 'delete'
  })
}

/**
 * 生成指标SQL
 */
export const generateMetricSql = (metricCode) => {
  return baseInstance({
    url: `/v1/metric/base/generate-sql/${metricCode}`,
    method: 'get'
  })
}

// ==================== 以下为兼容旧API的别名方法 ====================

/**
 * 查询基础指标列表
 * @deprecated 请使用 listMetricBase({ metricType: 'BASE' })
 */
export const listBaseMetrics = (params) => {
  return listMetricBase({ ...params, metricType: 'BASE' })
}

/**
 * 查询复合指标列表
 * @deprecated 请使用 listMetricBase({ metricType: 'COMPOUND' })
 */
export const listCompoundMetrics = (params) => {
  return listMetricBase({ ...params, metricType: 'COMPOUND' })
}

