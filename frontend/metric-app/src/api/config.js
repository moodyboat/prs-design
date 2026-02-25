import request from '@/utils/request'

/**
 * 获取所有配置（推荐使用，减少HTTP请求）
 * 前端应用启动时调用一次，缓存到Pinia Store
 */
export function getAllConfigs() {
  return request({
    url: '/v1/config/all',
    method: 'get'
  })
}

/**
 * 单独获取聚合函数配置
 */
export function getAggregationFunctions() {
  return request({
    url: '/v1/config/aggregation-functions',
    method: 'get'
  })
}

/**
 * 单独获取数据类型配置
 */
export function getDataTypes() {
  return request({
    url: '/v1/config/data-types',
    method: 'get'
  })
}

/**
 * 单独获取字段用途配置
 */
export function getFieldUsages() {
  return request({
    url: '/v1/config/field-usages',
    method: 'get'
  })
}

/**
 * 单独获取指标类型配置
 */
export function getMetricTypes() {
  return request({
    url: '/v1/config/metric-types',
    method: 'get'
  })
}
