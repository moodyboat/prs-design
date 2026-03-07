import request from '@/utils/request'

/**
 * 获取缓存统计信息
 * @returns {Promise}
 */
export const getCacheStats = () => {
  return request({
    url: '/api/v1/cache/stats',
    method: 'get'
  })
}

/**
 * 清除Caffeine本地缓存
 * @returns {Promise}
 */
export const clearCaffeineCache = () => {
  return request({
    url: '/api/v1/cache/clear/caffeine',
    method: 'post'
  })
}

/**
 * 清除Redis缓存
 * @returns {Promise}
 */
export const clearRedisCache = () => {
  return request({
    url: '/api/v1/cache/clear/redis',
    method: 'post'
  })
}

/**
 * 清除所有缓存
 * @returns {Promise}
 */
export const clearAllCache = () => {
  return request({
    url: '/api/v1/cache/clear/all',
    method: 'post'
  })
}
