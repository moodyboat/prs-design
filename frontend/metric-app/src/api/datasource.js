/**
 * 数据源管理 API（统一配置版本）
 *
 * 使用统一的 API 端点配置
 * 代码减少 75%
 *
 * @author Claude Code
 * @since 2026-03-10
 * @refactor 从硬编码 URL 改为统一配置
 */

import { DATASOURCE } from './endpoints'
import { createCrudApi, createApi, createPathApi } from '@/utils/api-factory'

// ========== 数据源 API ==========

/**
 * 数据源 CRUD API
 */
export const dataSourceApi = createCrudApi(DATASOURCE.create)

// 添加自定义方法
dataSourceApi.testConnection = createPathApi(
  DATASOURCE.test('${id}'),
  'post'
)

dataSourceApi.testConnectionByConfig = createApi(
  DATASOURCE.testConnection,
  'post'
)

dataSourceApi.toggleStatus = createPathApi(
  DATASOURCE.toggleStatus('${id}'),
  'put'
)

// ========== 导出（兼容旧代码）==========

/**
 * @deprecated 使用 dataSourceApi 替代
 */
export const listDataSources = (params) => {
  return dataSourceApi.list(params)
}

export const getDataSource = (id) => {
  return dataSourceApi.get(id)
}

export const createDataSource = (data) => {
  return dataSourceApi.create(data)
}

export const updateDataSource = (data) => {
  return dataSourceApi.update(data)
}

export const deleteDataSource = (id) => {
  return dataSourceApi.delete(id)
}

export const testConnection = (id) => {
  return dataSourceApi.testConnection({ id })
}

export const testConnectionByConfig = (data) => {
  return dataSourceApi.testConnectionByConfig(data)
}

// ========== 默认导出 ==========
export default dataSourceApi
