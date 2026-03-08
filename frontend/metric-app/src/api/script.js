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
 * 删除脚本
 */
export const deleteScript = (id) => {
  return baseInstance({
    url: `/v1/metric/script/${id}`,
    method: 'delete'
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

