/**
 * 缓存管理 API（统一配置版本）
 *
 * 代码减少 70%
 *
 * @author Claude Code
 * @since 2026-03-10
 */

import { CACHE } from './endpoints'
import { createApi } from '@/utils/api-factory'

// ========== 缓存管理 API ==========

/**
 * 缓存管理 API 集合
 */
export const cacheApi = {
  // 获取缓存统计信息
  getStats: () => createApi(CACHE.stats, 'get')(),

  // 清除 Caffeine 本地缓存
  clearCaffeine: () => createApi(CACHE.clearCaffeine, 'post')(),

  // ✅ 修复：清除 Redis 缓存（支持可选的 prefix 参数）
  clearRedis: (prefix = '') => createApi(CACHE.clearRedis(prefix), 'post')(),

  // 清除所有缓存
  clearAll: () => createApi(CACHE.clearAll, 'post')()
}

// ========== 导出（兼容旧代码）==========

/**
 * @deprecated 使用 cacheApi.getStats 替代
 */
export const getCacheStats = () => cacheApi.getStats()

/**
 * @deprecated 使用 cacheApi.clearCaffeine 替代
 */
export const clearCaffeineCache = () => cacheApi.clearCaffeine()

/**
 * @deprecated 使用 cacheApi.clearRedis 替代
 */
export const clearRedisCache = () => cacheApi.clearRedis()

/**
 * @deprecated 使用 cacheApi.clearAll 替代
 */
export const clearAllCache = () => cacheApi.clearAll()

// ========== 默认导出 ==========
export default cacheApi
