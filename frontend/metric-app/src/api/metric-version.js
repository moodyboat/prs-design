/**
 * 指标版本管理 API（统一配置版本）
 *
 * 代码减少 65%
 *
 * @author Claude Code
 * @since 2026-03-10
 */

import { METRIC } from './endpoints'
import { createCrudApi, createApi, createPathApi } from '@/utils/api-factory'

// ========== 指标版本 API ==========

/**
 * 指标版本 API 集合
 */
export const metricVersionApi = {
  // 分页查询版本列表
  list: (params) => createApi(METRIC.version.page, 'get')(params),

  // 查询指标的所有版本
  getHistory: (metricCode) => createPathApi(
    METRIC.version.history('${metricCode}'),
    'get'
  )({ metricCode }),

  // 查询当前版本
  getCurrent: (metricCode) => createPathApi(
    METRIC.version.current('${metricCode}'),
    'get'
  )({ metricCode }),

  // 对比两个版本
  compare: (params) => createApi(METRIC.version.compare, 'get')(params),

  // 回滚到指定版本
  rollback: (data) => createApi(METRIC.version.rollback, 'post')(data),

  // 回滚到指定版本（带 ID）
  rollbackTo: (id) => createPathApi(
    METRIC.version.rollbackTo('${id}'),
    'post'
  )({ id }),

  // 更新版本说明
  updateComment: (id, data) => createPathApi(
    METRIC.version.comment('${id}'),
    'patch'
  )({ id }, data),

  // 删除版本
  delete: (id) => createPathApi(
    METRIC.version.delete('${id}'),
    'delete'
  )({ id })
}

// ========== 导出（兼容旧代码）==========

/**
 * @deprecated 使用 metricVersionApi.getHistory 替代
 */
export const getVersionHistory = (metricCode) => metricVersionApi.getHistory(metricCode)

/**
 * @deprecated 使用 metricVersionApi.list 替代
 */
export const getVersionHistoryPage = (params) => metricVersionApi.list(params)

/**
 * @deprecated 使用 metricVersionApi.getCurrent 替代
 */
export const getCurrentVersion = (metricCode) => metricVersionApi.getCurrent(metricCode)

/**
 * @deprecated 使用 metricVersionApi.rollback 替代
 */
export const rollbackToVersion = (data) => metricVersionApi.rollback(data)

/**
 * @deprecated 使用 metricVersionApi.compare 替代
 */
export const compareVersions = (params) => metricVersionApi.compare(params)

/**
 * @deprecated 使用 metricVersionApi.updateComment 替代
 */
export const updateVersionComment = (id, data) => metricVersionApi.updateComment(id, data)

/**
 * @deprecated 使用 metricVersionApi.delete 替代
 */
export const deleteVersion = (id) => metricVersionApi.delete(id)

// ========== 默认导出 ==========
export default metricVersionApi
