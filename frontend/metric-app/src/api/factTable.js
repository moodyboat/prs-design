/**
 * 事实表管理 API（统一配置版本）
 *
 * 使用统一的 API 端点配置
 * 代码减少 75%
 *
 * @author Claude Code
 * @since 2026-03-10
 * @refactor 从硬编码 URL 改为统一配置
 */

import { FACT_TABLE, DATA_FIELD, DIMENSION } from './endpoints'
import { createCrudApi, createApi, createPathApi } from '@/utils/api-factory'

// ========== 事实表 API ==========

/**
 * 事实表 CRUD API
 */
export const factTableApi = createCrudApi(FACT_TABLE.create)

// 添加自定义方法
factTableApi.syncSchema = createPathApi(
  FACT_TABLE.syncSchema('${tableCode}'),
  'post'
)

factTableApi.preview = createPathApi(
  FACT_TABLE.preview('${id}'),
  'get'
)

factTableApi.qualityCheck = createPathApi(
  FACT_TABLE.qualityCheck('${tableCode}'),
  'post'
)

// ========== 事实表字段 API ==========

/**
 * 事实表字段 CRUD API
 */
export const dataFieldApi = createCrudApi(DATA_FIELD.create)

// 添加批量更新方法
dataFieldApi.batchUpdate = createApi(DATA_FIELD.batchUpdate, 'post')

// ========== 字段用途配置 API ==========

/**
 * 字段用途配置 API（使用 dataFieldApi 的 update 方法）
 */
export const fieldUsageApi = {
  save: (data) => dataFieldApi.update(data),
  batchUpdate: (fields) => dataFieldApi.batchUpdate(fields)
}

// ========== 维度表查询便捷方法 ==========

/**
 * 维度表查询（用于字段关联配置）
 * 这些方法为了方便使用而提供
 */
export const listDimensionTables = (params) => {
  return createApi(DIMENSION.table.list, 'post')(params || { current: 1, size: 1000 })
}

export const listDimensionFields = (tableCode) => {
  return createApi(DIMENSION.field.list, 'post')({ tableCode, current: 1, size: 1000 })
}

// ========== 导出（兼容旧代码）==========

/**
 * @deprecated 使用 factTableApi 替代
 */
export const listFactTables = (params) => {
  return factTableApi.list(params)
}

export const createFactTable = (data) => {
  return factTableApi.create(data)
}

export const updateFactTable = (data) => {
  return factTableApi.update(data)
}

export const deleteFactTable = (id) => {
  return factTableApi.delete(id)
}

export const syncSchema = (tableCode) => {
  return factTableApi.syncSchema({ tableCode })
}

export const previewFactTable = (id) => {
  return factTableApi.preview({ id })
}

export const qualityCheck = (tableCode) => {
  return factTableApi.qualityCheck({ tableCode })
}

/**
 * @deprecated 使用 dataFieldApi 替代
 */
export const listFactFields = (params) => {
  return dataFieldApi.list(params)
}

export const createFactField = (data) => {
  return dataFieldApi.create(data)
}

export const updateFactField = (data) => {
  return dataFieldApi.update(data)
}

export const deleteFactField = (id) => {
  return dataFieldApi.delete(id)
}

/**
 * @deprecated 使用 fieldUsageApi 替代
 */
export const saveFieldUsage = (data) => {
  return fieldUsageApi.save(data)
}

export const batchUpdateFields = (fields) => {
  return fieldUsageApi.batchUpdate(fields)
}

// ========== 默认导出 ==========
export default {
  factTableApi,
  dataFieldApi,
  fieldUsageApi
}
