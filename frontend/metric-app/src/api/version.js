import request from '@/utils/request'

/**
 * 获取版本列表
 */
export function getVersionList(params) {
  return request({
    url: '/api/v1/version/list',
    method: 'post',
    data: params
  })
}

/**
 * 获取版本详情
 */
export function getVersionDetail(versionId) {
  return request({
    url: `/api/v1/version/${versionId}`,
    method: 'get'
  })
}

/**
 * 根据指标编码获取版本列表
 */
export function getVersionListByMetric(metricCode) {
  return request({
    url: `/api/v1/version/metric/${metricCode}`,
    method: 'get'
  })
}

/**
 * 版本对比
 */
export function compareVersions(currentVersionId, compareVersionId) {
  return request({
    url: '/api/v1/version/compare',
    method: 'post',
    data: {
      currentVersionId,
      compareVersionId
    }
  })
}

/**
 * 版本回滚
 */
export function rollbackVersion(versionId) {
  return request({
    url: `/api/v1/version/rollback/${versionId}`,
    method: 'post'
  })
}

/**
 * 获取版本差异
 */
export function getVersionDiff(versionId1, versionId2) {
  return request({
    url: '/api/v1/version/diff',
    method: 'get',
    params: {
      versionId1,
      versionId2
    }
  })
}
