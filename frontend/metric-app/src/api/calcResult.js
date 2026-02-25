import request from '@/utils/request'

/**
 * 获取计算结果列表
 */
export function getCalcResultList(params) {
  return request({
    url: '/api/v1/calc-result/list',
    method: 'post',
    data: params
  })
}

/**
 * 获取计算结果详情
 */
export function getCalcResultDetail(params) {
  return request({
    url: '/api/v1/calc-result/detail',
    method: 'get',
    params
  })
}

/**
 * 导出计算结果
 */
export function exportCalcResult(resultId) {
  return request({
    url: `/api/v1/calc-result/export/${resultId}`,
    method: 'get',
    responseType: 'blob'
  })
}

/**
 * 删除计算结果
 */
export function deleteCalcResult(resultId) {
  return request({
    url: `/api/v1/calc-result/${resultId}`,
    method: 'delete'
  })
}

/**
 * 批量删除计算结果
 */
export function batchDeleteCalcResult(resultIds) {
  return request({
    url: '/api/v1/calc-result/batch-delete',
    method: 'post',
    data: resultIds
  })
}
