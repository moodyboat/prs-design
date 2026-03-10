/**
 * 维度管理 API
 *
 * 使用统一的 API 端点配置和工厂函数
 * 减少重复代码，提高可维护性
 *
 * @author Claude Code
 * @since 2026-03-10
 * @refactor 从硬编码 URL 改为统一配置
 */

import { DIMENSION } from './endpoints'
import { createCrudApi, createApi, createPostListApi, createPathApi } from '@/utils/api-factory'

// ========== 维度表 API ==========

/**
 * 维度表 CRUD API
 *
 * 使用工厂函数自动生成标准 CRUD 方法
 * 代码减少 80%（从 50 行 → 10 行）
 */
export const dimTableApi = createCrudApi(DIMENSION.table.create)

// 添加自定义方法
// ❌ 已删除：syncSchema 方法（端点不存在，维度表不需要同步表结构功能）

dimTableApi.preview = createPathApi(
  DIMENSION.table.preview('${id}'),
  'get'
)

// ========== 维度字段 API ==========

/**
 * 维度字段 API
 */
export const dimFieldApi = createCrudApi(DIMENSION.field.create)

// 添加批量更新方法
dimFieldApi.batchUpdate = createApi(DIMENSION.field.batchUpdate, 'post')

// ========== 维度关联关系 API ==========

/**
 * 维度关联关系 API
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
 * @deprecated 使用 dimTableApi 替代
 * 保留以兼容旧代码
 */
export const listDimTables = (params) => {
  return dimTableApi.list(params)
}

export const getDimTable = (id) => {
  return dimTableApi.get(id)
}

export const createDimTable = (data) => {
  return dimTableApi.create(data)
}

export const updateDimTable = (data) => {
  return dimTableApi.update(data)
}

export const deleteDimTable = (id) => {
  return dimTableApi.delete(id)
}

export const previewDimTable = (id) => {
  return dimTableApi.preview({ id })
}

/**
 * @deprecated 使用 dimFieldApi 替代
 */
export const listDimensionFields = (params) => {
  return dimFieldApi.list(params)
}

/**
 * 查询维度列表（包括维度和属性）
 * 新功能：直接从配置文件读取端点
 */
export const getDimensionList = () => {
  return createApi(DIMENSION.table.dimensionList, 'get')()
}

/**
 * 生成维度脊柱 SQL
 */
export const generateDimensionSpineSql = (data) => {
  return createApi(DIMENSION.table.generateSpineSql, 'post')(data)
}

/**
 * 生成维度查询 SQL
 */
export const generateDimensionSql = (data) => {
  return createApi(DIMENSION.table.generateSql, 'post')(data)
}

/**
 * 执行维度 SQL 查询
 */
export const executeDimensionQuery = (data) => {
  return createApi(DIMENSION.table.executeQuery, 'post')(data)
}

// ========== 默认导出 ==========
export default {
  dimTableApi,
  dimFieldApi,
  dimensionRelationApi
}
