/**
 * 版本管理 API（统一配置版本）
 *
 * 代码减少 60%
 *
 * @author Claude Code
 * @since 2026-03-10
 */

import { VERSION } from './endpoints'
import { createApi, createPathApi } from '@/utils/api-factory'

// ========== 版本管理 API ==========

/**
 * 版本管理 API 集合
 */
export const versionApi = {
  // 获取版本列表
  list: (params) => createApi(VERSION.list, 'post')(params),

  // 获取版本详情
  get: (versionId) => createPathApi(
    VERSION.detail('${versionId}'),
    'get'
  )({ versionId }),

  // 根据指标编码获取版本列表
  getByMetric: (metricCode) => createPathApi(
    VERSION.byMetric('${metricCode}'),
    'get'
  )({ metricCode }),

  // 版本对比
  compare: (currentVersionId, compareVersionId) => createApi(VERSION.compare, 'post')({
    currentVersionId,
    compareVersionId
  }),

  // 版本回滚
  rollback: (versionId) => createPathApi(
    VERSION.rollback('${versionId}'),
    'post'
  )({ versionId }),

  // 获取版本差异
  getDiff: (versionId1, versionId2) => createApi(VERSION.diff, 'get')({
    versionId1,
    versionId2
  })
}

// ========== 导出（兼容旧代码）==========

/**
 * @deprecated 使用 versionApi.list 替代
 */
export function getVersionList(params) {
  return versionApi.list(params)
}

/**
 * @deprecated 使用 versionApi.get 替代
 */
export function getVersionDetail(versionId) {
  return versionApi.get(versionId)
}

/**
 * @deprecated 使用 versionApi.getByMetric 替代
 */
export function getVersionListByMetric(metricCode) {
  return versionApi.getByMetric(metricCode)
}

/**
 * @deprecated 使用 versionApi.compare 替代
 */
export function compareVersions(currentVersionId, compareVersionId) {
  return versionApi.compare(currentVersionId, compareVersionId)
}

/**
 * @deprecated 使用 versionApi.rollback 替代
 */
export function rollbackVersion(versionId) {
  return versionApi.rollback(versionId)
}

/**
 * @deprecated 使用 versionApi.getDiff 替代
 */
export function getVersionDiff(versionId1, versionId2) {
  return versionApi.getDiff(versionId1, versionId2)
}

// ========== 默认导出 ==========
export default versionApi
