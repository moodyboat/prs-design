import { baseInstance } from '@/utils/request'

/**
 * 查询脚本列表（分页）
 */
export const listScripts = (params) => {
  return baseInstance({
    url: '/v1/metric/script/list',
    method: 'get',
    params
  })
}

/**
 * 查询脚本详情
 * @deprecated 当前未使用，但保留用于完整的CRUD API。如需查看脚本详情时可使用。
 */
export const getScript = (id) => {
  return baseInstance({
    url: `/v1/metric/script/${id}`,
    method: 'get'
  })
}

/**
 * 新增脚本
 * @deprecated 当前未使用，但保留用于完整的CRUD API。如需手动创建脚本时可使用。
 */
export const createScript = (data) => {
  return baseInstance({
    url: '/v1/metric/script',
    method: 'post',
    data
  })
}

/**
 * 更新脚本
 * @deprecated 当前未使用，但保留用于完整的CRUD API。如需编辑脚本内容时可使用。
 */
export const updateScript = (data) => {
  return baseInstance({
    url: '/v1/metric/script',
    method: 'put',
    data
  })
}

/**
 * 删除脚本
 */
export const deleteScript = (id) => {
  return baseInstance({
    url: `/v1/metric/script/${id}`,
    method: 'delete'
  })
}

/**
 * 自动生成脚本
 * @deprecated 当前未使用，但保留用于API完整性。如需自动生成指标脚本时可使用。
 */
export const autoGenerateScript = (metricCode) => {
  return baseInstance({
    url: `/v1/metric/script/auto-generate/${metricCode}`,
    method: 'post'
  })
}

/**
 * 执行脚本
 */
export const executeScript = (scriptCode) => {
  return baseInstance({
    url: `/v1/metric/script/execute/${scriptCode}`,
    method: 'post'
  })
}

/**
 * 查询脚本执行日志列表（分页）
 */
export const listScriptExecLogs = (params) => {
  return baseInstance({
    url: '/v1/metric/script-exec-log/list',
    method: 'get',
    params
  })
}

/**
 * 查询脚本执行日志详情
 * @deprecated 当前未使用，但保留用于完整的CRUD API。如需查看执行日志详情时可使用。
 */
export const getScriptExecLog = (id) => {
  return baseInstance({
    url: `/v1/metric/script-exec-log/${id}`,
    method: 'get'
  })
}
