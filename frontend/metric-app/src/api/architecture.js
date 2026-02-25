/**
 * 架构扫描 API
 */
import { baseInstance } from '@/utils/request'

/**
 * 触发架构扫描
 * @param {string} scanType - 扫描类型：all/frontend/backend/database
 * @returns {Promise}
 */
export function triggerScan(scanType = 'all') {
  return baseInstance({
    url: '/v1/system/architecture/scan',
    method: 'post',
    params: { scanType }
  })
}

/**
 * 获取架构图谱数据
 * @param {object} params - 查询参数
 * @param {string} params.layer - 层级过滤：frontend/backend/database
 * @param {string} params.nodeType - 节点类型过滤
 * @returns {Promise}
 */
export function getArchitectureData(params = {}) {
  return baseInstance({
    url: '/v1/system/architecture/data',
    method: 'get',
    params
  })
}

/**
 * 获取节点血缘关系
 * @param {string} nodeId - 节点ID
 * @param {string} direction - 方向：upstream/downstream/both
 * @returns {Promise}
 */
export function getNodeLineage(nodeId, direction = 'both') {
  return baseInstance({
    url: `/v1/system/architecture/lineage/${nodeId}`,
    method: 'get',
    params: { direction }
  })
}

/**
 * 获取最新扫描批次信息
 * @returns {Promise}
 */
export function getLatestBatch() {
  return baseInstance({
    url: '/v1/system/architecture/batch/latest',
    method: 'get'
  })
}
