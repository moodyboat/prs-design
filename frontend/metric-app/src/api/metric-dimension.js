import request from '@/utils/request'

/**
 * 计算公共维度（维度交集）
 */
export function calculateCommonDimensions(compoundMetricCode, componentMetricCodes) {
  return request({
    url: '/api/v1/metric/dimension/calculate-common',
    method: 'post',
    params: { compoundMetricCode },
    data: componentMetricCodes
  })
}

/**
 * 获取公共维度（不保存）
 */
export function getCommonDimensions(compoundMetricCode, componentMetricCodes) {
  return request({
    url: '/api/v1/metric/dimension/get-common',
    method: 'post',
    params: { compoundMetricCode },
    data: componentMetricCodes
  })
}

/**
 * 查询指标的维度列表
 */
export function getMetricDimensions(metricCode) {
  return request({
    url: '/api/v1/metric/dimension/list',
    method: 'get',
    params: { metricCode }
  })
}

/**
 * 批量保存维度绑定
 */
export function batchSaveDimensions(metricCode, dimFieldCodes) {
  return request({
    url: '/api/v1/metric/dimension/batch-save',
    method: 'post',
    params: { metricCode },
    data: dimFieldCodes
  })
}
