/**
 * 复合指标API（已废弃）
 *
 * @deprecated 请使用 metric-base.js 统一管理所有指标
 *             所有复合指标操作已迁移到 /v1/metric/base
 *
 * 迁移指南：
 * - listMetricCompound() → listMetricBase({ metricType: 'COMPOUND' })
 * - getMetricCompound(id) → getMetricBase(id)
 * - createMetricCompound(data) → createMetricBase({ ...data, metricType: 'COMPOUND' })
 * - updateMetricCompound(data) → updateMetricBase(data)
 * - deleteMetricCompound(id) → deleteMetricBase(id)
 * - listAvailableMetrics() → listMetricBase({ metricType: 'BASE' })
 */

import { baseInstance } from '@/utils/request'
import { listMetricBase, getMetricBase, createMetricBase, updateMetricBase, deleteMetricBase } from './metric-base'

/**
 * 查询复合指标列表（分页）
 * @deprecated 请使用 listMetricBase({ metricType: 'COMPOUND' })
 */
export const listMetricCompound = (params) => {
  console.warn('[已废弃API] listMetricCompound 请使用 listMetricBase({ metricType: "COMPOUND" }) 替代')
  return listMetricBase({ ...params, metricType: 'COMPOUND' })
}

/**
 * 查询复合指标详情
 * @deprecated 请使用 getMetricBase(id)
 */
export const getMetricCompound = (id) => {
  console.warn('[已废弃API] getMetricCompound 请使用 getMetricBase(id) 替代')
  return getMetricBase(id)
}

/**
 * 新增复合指标
 * @deprecated 请使用 createMetricBase({ ...data, metricType: 'COMPOUND' })
 */
export const createMetricCompound = (data) => {
  console.warn('[已废弃API] createMetricCompound 请使用 createMetricBase 替代')
  return createMetricBase({ ...data, metricType: 'COMPOUND' })
}

/**
 * 更新复合指标
 * @deprecated 请使用 updateMetricBase(data)
 */
export const updateMetricCompound = (data) => {
  console.warn('[已废弃API] updateMetricCompound 请使用 updateMetricBase 替代')
  return updateMetricBase(data)
}

/**
 * 删除复合指标
 * @deprecated 请使用 deleteMetricBase(id)
 */
export const deleteMetricCompound = (id) => {
  console.warn('[已废弃API] deleteMetricCompound 请使用 deleteMetricBase(id) 替代')
  return deleteMetricBase(id)
}

/**
 * 查询所有基础指标（用于子指标选择）
 * @deprecated 请使用 listMetricBase({ metricType: 'BASE' })
 */
export const listAvailableMetrics = () => {
  console.warn('[已废弃API] listAvailableMetrics 请使用 listMetricBase({ metricType: "BASE" }) 替代')
  return listMetricBase({ metricType: 'BASE', current: 1, size: 10000 })
}

