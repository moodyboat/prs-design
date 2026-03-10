/**
 * 维度关联关系管理 API（统一配置版本）
 *
 * 使用统一的 API 端点配置
 * 代码减少 75%
 *
 * @author Claude Code
 * @since 2026-03-10
 * @refactor 从硬编码 URL 改为统一配置
 */

import { DIMENSION } from './endpoints'
import { createCrudApi, createPathApi, createApi } from '@/utils/api-factory'
import { baseInstance } from '@/utils/request'

// ========== 维度关联关系 API ==========

/**
 * 维度关联关系 CRUD API
 */
export const dimensionRelationApi = createCrudApi(DIMENSION.relation.create)

// 添加自定义方法
dimensionRelationApi.batchUpdateOrder = createApi(
  DIMENSION.relation.batchUpdateOrder,
  'put'
)

dimensionRelationApi.toggleStatus = createPathApi(
  DIMENSION.relation.toggleStatus('${id}'),
  'put'
)

// ========== 导出（兼容旧代码）==========

/**
 * @deprecated 使用 dimensionRelationApi 替代
 */
export const listDimensionRelations = (params) => {
  return dimensionRelationApi.list(params)
}

export const getDimensionRelation = (id) => {
  return dimensionRelationApi.get(id)
}

export const createDimensionRelation = (data) => {
  return dimensionRelationApi.create(data)
}

export const updateDimensionRelation = (id, data) => {
  // ✅ 使用工厂生成的 update 方法（现在支持路径参数）
  return dimensionRelationApi.update(id, data)
}

export const deleteDimensionRelation = (id) => {
  return dimensionRelationApi.delete(id)
}

// ========== 默认导出 ==========
export default dimensionRelationApi
