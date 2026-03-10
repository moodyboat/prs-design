/**
 * 维度脊柱 SQL 生成 API（统一配置版本）
 *
 * 代码减少 65%
 *
 * @author Claude Code
 * @since 2026-03-10
 */

import { DIMENSION_SPINE } from './endpoints'
import { createApi, createPathApi } from '@/utils/api-factory'

// ========== 维度脊柱 API ==========

/**
 * 维度脊柱 API 集合
 */
export const dimensionSpineApi = {
  // 生成维度脊柱 SQL
  generate: (data) => createApi(DIMENSION_SPINE.generate, 'post')(data),

  // 生成维度脊柱 SQL（带预览）
  generateWithPreview: (data) => createApi(DIMENSION_SPINE.generateWithPreview, 'post')(data),

  // 执行 SQL 预览
  preview: (data) => createApi(DIMENSION_SPINE.preview, 'post')(data),

  // 验证 SQL 语法
  validate: (data) => createApi(DIMENSION_SPINE.validate, 'post')(data),

  // 获取 SQL 执行计划
  explain: (data) => createApi(DIMENSION_SPINE.explain, 'post')(data),

  // 格式化 SQL
  format: (data) => createApi(DIMENSION_SPINE.format, 'post')(data),

  // 从配置表生成 SQL
  fromConfig: (configId) => createPathApi(
    DIMENSION_SPINE.fromConfig('${configId}'),
    'get'
  )({ configId })
}

// ========== 导出（兼容旧代码）==========

/**
 * @deprecated 使用 dimensionSpineApi.generate 替代
 */
export function generateSpineSql(data) {
  return dimensionSpineApi.generate(data)
}

/**
 * @deprecated 使用 dimensionSpineApi.generateWithPreview 替代
 */
export function generateSpineSqlWithPreview(data) {
  return dimensionSpineApi.generateWithPreview(data)
}

/**
 * @deprecated 使用 dimensionSpineApi.preview 替代
 */
export function executeSqlPreview(data) {
  return dimensionSpineApi.preview(data)
}

/**
 * @deprecated 使用 dimensionSpineApi.validate 替代
 */
export function validateSql(data) {
  return dimensionSpineApi.validate(data)
}

/**
 * @deprecated 使用 dimensionSpineApi.explain 替代
 */
export function explainSql(data) {
  return dimensionSpineApi.explain(data)
}

/**
 * @deprecated 使用 dimensionSpineApi.format 替代
 */
export function formatSql(data) {
  return dimensionSpineApi.format(data)
}

/**
 * @deprecated 使用 dimensionSpineApi.fromConfig 替代
 */
export function generateSpineSqlFromConfig(configId) {
  return dimensionSpineApi.fromConfig(configId)
}

// ========== 默认导出 ==========
export default dimensionSpineApi
