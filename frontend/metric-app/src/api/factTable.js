// 事实表管理API
import { baseInstance } from '@/utils/request'

/**
 * 分页查询事实表列表
 */
export const listFactTables = (params) => {
  return baseInstance({
    url: '/v1/fact/table/list',
    method: 'post',
    data: params
  })
}

/**
 * 查询事实表详情
 * @deprecated 当前未使用，但保留用于完整的CRUD API。如需在详情页查看事实表信息时可使用。
 */
export const getFactTable = (id) => {
  return baseInstance({
    url: `/v1/fact/table/${id}`,
    method: 'get'
  })
}

/**
 * 新增事实表
 */
export const createFactTable = (data) => {
  return baseInstance({
    url: '/v1/fact/table',
    method: 'post',
    data
  })
}

/**
 * 修改事实表
 */
export const updateFactTable = (data) => {
  return baseInstance({
    url: '/v1/fact/table',
    method: 'put',
    data
  })
}

/**
 * 删除事实表
 */
export const deleteFactTable = (id) => {
  return baseInstance({
    url: `/v1/fact/table/${id}`,
    method: 'delete'
  })
}

/**
 * 同步表结构
 */
export const syncSchema = (tableCode) => {
  return baseInstance({
    url: `/v1/fact/table/sync-schema/${tableCode}`,
    method: 'post'
  })
}

// ==================== 事实表字段管理 ====================

/**
 * 查询字段列表
 */
export const listFactFields = (params) => {
  return baseInstance({
    url: '/v1/data-table/field/list',
    method: 'post',
    data: params
  })
}

/**
 * 查询字段详情
 * @deprecated 当前未使用，但保留用于完整的CRUD API。如需在详情页查看字段信息时可使用。
 */
export const getFactField = (id) => {
  return baseInstance({
    url: `/v1/data-table/field/${id}`,
    method: 'get'
  })
}

/**
 * 新增字段
 */
export const createFactField = (data) => {
  return baseInstance({
    url: '/v1/data-table/field',
    method: 'post',
    data
  })
}

/**
 * 修改字段
 */
export const updateFactField = (data) => {
  return baseInstance({
    url: '/v1/data-table/field',
    method: 'put',
    data
  })
}

/**
 * 删除字段
 */
export const deleteFactField = (id) => {
  return baseInstance({
    url: `/v1/data-table/field/${id}`,
    method: 'delete'
  })
}

// ==================== 字段用途配置 ====================

/**
 * 查询字段用途列表
 * @deprecated 当前未使用，但保留用于完整的API功能。如需查看字段用途配置时可使用。
 */
export const listFieldUsage = (tableCode) => {
  return baseInstance({
    url: '/v1/data-table/field/usage/list',
    method: 'get',
    params: { tableCode }
  })
}

/**
 * 保存字段用途 (使用通用的更新接口)
 */
export const saveFieldUsage = (data) => {
  return baseInstance({
    url: '/v1/data-table/field',
    method: 'put',
    data
  })
}

/**
 * 批量更新字段
 */
export const batchUpdateFields = (fields) => {
  return baseInstance({
    url: '/v1/data-table/field/batch',
    method: 'post',
    data: fields
  })
}

// ==================== 维度表和字段查询 ====================

/**
 * 查询所有维度表列表（用于字段关联配置）
 */
export const listDimensionTables = (params) => {
  return baseInstance({
    url: '/v1/dimension/table/list',
    method: 'post',
    data: params || { current: 1, size: 1000 }
  })
}

/**
 * 查询维度表的字段列表
 */
export const listDimensionFields = (tableCode) => {
  return baseInstance({
    url: '/v1/dimension/field/list',
    method: 'post',
    data: { tableCode, current: 1, size: 1000 }
  })
}
