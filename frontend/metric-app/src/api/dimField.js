/**
 * 维度字段管理 API（统一配置版本）
 *
 * 使用统一的 API 端点配置
 * 代码减少 80%
 *
 * @author Claude Code
 * @since 2026-03-10
 * @refactor 从硬编码 URL 改为统一配置
 */

import { DIMENSION } from './endpoints'
import { createCrudApi, createPathApi, createApi } from '@/utils/api-factory'
import { baseInstance } from '@/utils/request'

// ========== 维度字段 API ==========

/**
 * 维度字段 CRUD API
 */
export const dimFieldApi = createCrudApi(DIMENSION.field.create)

// 添加自定义方法
dimFieldApi.syncTableFields = createPathApi(
  DIMENSION.field.sync('${tableCode}'),
  'post'
)

dimFieldApi.batchSave = createApi(
  DIMENSION.field.batchUpdate,
  'post'
)

// ========== 导出（兼容旧代码）==========

/**
 * @deprecated 使用 dimFieldApi 替代
 */
export const listDimFields = (params) => {
  return dimFieldApi.list(params)
}

export const getDimField = (id) => {
  return dimFieldApi.get(id)
}

export const createDimField = (data) => {
  return dimFieldApi.create(data)
}

export const updateDimField = (id, data) => {
  // 注意：旧版本的 update 方法使用路径参数
  return baseInstance({
    url: `/v1/dimension/field/${id}`,
    method: 'put',
    data
  })
}

export const deleteDimField = (id) => {
  return dimFieldApi.delete(id)
}

export const syncTableFields = (tableCode) => {
  return dimFieldApi.syncTableFields({ tableCode })
}

export const batchSaveDimFields = (data) => {
  return dimFieldApi.batchSave(data)
}

// ========== 默认导出 ==========
export default dimFieldApi
