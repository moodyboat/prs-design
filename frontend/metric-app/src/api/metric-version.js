import request from '@/utils/request'

/**
 * 查询指标的所有版本
 */
export const getVersionHistory = (metricCode) => {
  return request({
    url: `/v1/metric/version/history/${metricCode}`,
    method: 'get'
  })
}

/**
 * 分页查询指标版本
 */
export const getVersionHistoryPage = (params) => {
  return request({
    url: '/v1/metric/version/page',
    method: 'get',
    params
  })
}

/**
 * 查询当前版本
 */
export const getCurrentVersion = (metricCode) => {
  return request({
    url: `/v1/metric/version/current/${metricCode}`,
    method: 'get'
  })
}

/**
 * 回滚到指定版本
 */
export const rollbackToVersion = (data) => {
  return request({
    url: '/v1/metric/version/rollback',
    method: 'post',
    data
  })
}

/**
 * 比较两个版本
 */
export const compareVersions = (params) => {
  return request({
    url: '/v1/metric/version/compare',
    method: 'get',
    params
  })
}

/**
 * 更新版本说明
 */
export const updateVersionComment = (id, data) => {
  return request({
    url: `/v1/metric/version/comment/${id}`,
    method: 'patch',
    data
  })
}

/**
 * 更新版本信息
 * @deprecated 当前未使用，但保留用于完整的CRUD API。如需编辑版本完整信息时可使用。
 */
export const updateVersion = (id, data) => {
  return request({
    url: `/v1/metric/version/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除版本
 */
export const deleteVersion = (id) => {
  return request({
    url: `/v1/metric/version/${id}`,
    method: 'delete'
  })
}

/**
 * 清理历史版本
 * @deprecated 当前未使用，但保留用于API完整性。如需批量清理历史版本时可使用。
 */
export const cleanHistoryVersions = (metricCode) => {
  return request({
    url: `/v1/metric/version/clean/${metricCode}`,
    method: 'delete'
  })
}
