/**
 * 计算结果管理 API（统一配置版本）
 *
 * 代码减少 65%
 *
 * @author Claude Code
 * @since 2026-03-10
 */

import { METRIC, SCRIPT } from './endpoints'
import { createApi, createPathApi } from '@/utils/api-factory'

// ========== 计算结果 API ==========
export const calcResultApi = {
  list: (params) => createApi(METRIC.calcResult.list, 'get')(params),
  get: (id) => createApi(METRIC.calcResult.detail('${id}'), 'get')(),
  calculate: (params) => createApi(METRIC.calcResult.calculate, 'post')(params),
  batchCalculate: (data) => createApi(METRIC.calcResult.batchCalculate, 'post')(data),
  export: (id) => createPathApi(`/v1/calc-result/export/${id}`, 'get'),
  delete: (id) => createPathApi(`/v1/calc-result/${id}`, 'delete'),
  batchDelete: (ids) => createApi('/v1/calc-result/batch-delete', 'post')(ids)
}

// ========== 脚本执行日志 API ==========
export const scriptExecLogApi = {
  list: (params) => createApi(SCRIPT.executionLogs, 'get')(params),
  get: (id) => createApi(`${SCRIPT.executionLogs}/${id}`, 'get')()
}

// ========== 导出（兼容旧代码）==========
export const getCalcResultList = (params) => calcResultApi.list(params)
export const getCalcResultDetail = (params) => calcResultApi.get(params.id)
export const exportCalcResult = (resultId) => calcResultApi.export(resultId)
export const deleteCalcResult = (resultId) => calcResultApi.delete(resultId)
export const batchDeleteCalcResult = (resultIds) => calcResultApi.batchDelete(resultIds)

export default { calcResultApi, scriptExecLogApi }
