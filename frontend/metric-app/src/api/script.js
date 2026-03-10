/**
 * 指标脚本管理 API（统一配置版本）
 *
 * 代码减少 70%
 *
 * @author Claude Code
 * @since 2026-03-10
 */

import { SCRIPT, METRIC } from './endpoints'
import { createCrudApi, createPathApi } from '@/utils/api-factory'

// ========== 脚本管理 API ==========
// ✅ 修复：使用 create 端点而不是 list 端点
export const scriptApi = createCrudApi(SCRIPT.create)

// 注意：端点配置中 detail 端点格式不同，需要手动创建
scriptApi.get = (id) => createApi(METRIC.script.detail('${id}'), 'get')()

scriptApi.execute = createPathApi(
  SCRIPT.execute('${scriptCode}'),
  'post'
)

// ========== 脚本执行日志 API ==========
export const scriptExecLogApi = createCrudApi(SCRIPT.executionLogs)

// ========== 导出（兼容旧代码）==========
export const listScripts = (params) => scriptApi.list(params)
export const deleteScript = (id) => scriptApi.delete(id)
export const executeScript = (scriptCode) => scriptApi.execute({ scriptCode })
export const listScriptExecLogs = (params) => scriptExecLogApi.list(params)

export default { scriptApi, scriptExecLogApi }
