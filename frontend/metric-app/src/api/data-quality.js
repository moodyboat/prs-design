import request from '@/utils/request'

/**
 * 执行数据质量检查
 * @param {Object} data - 检查请求参数
 * @returns {Promise}
 */
export const checkDataQuality = (data) => {
  return request({
    url: '/api/v1/data-quality/check',
    method: 'post',
    data
  })
}
