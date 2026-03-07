import request from '@/utils/request'

/**
 * 生成维度脊柱SQL
 * @param {Object} data - 请求参数
 * @param {String[]} data.dimensionCodes - 维度字段编码列表
 * @param {Object} data.filters - 过滤条件（可选）
 * @returns {Promise<{sql: String}>}
 */
export function generateSpineSql(data) {
  return request({
    url: '/api/v1/dimension/spine/generate',
    method: 'post',
    data
  })
}

/**
 * 生成维度脊柱SQL（带预览）
 * @param {Object} data - 请求参数
 * @param {String[]} data.dimensionCodes - 维度字段编码列表
 * @param {Object} data.filters - 过滤条件（可选）
 * @param {Number} data.previewRows - 预览行数
 * @returns {Promise<{sql: String, data: Array, columns: Array, executionPlan: String}>}
 */
export function generateSpineSqlWithPreview(data) {
  return request({
    url: '/api/v1/dimension/spine/generate-with-preview',
    method: 'post',
    data
  })
}

/**
 * 执行SQL预览
 * @param {Object} data - 请求参数
 * @param {String} data.sql - 要执行的SQL
 * @param {Number} data.limit - 限制返回行数
 * @returns {Promise<{data: Array, columns: Array, total: Number}>}
 */
export function executeSqlPreview(data) {
  return request({
    url: '/api/v1/dimension/spine/preview',
    method: 'post',
    data
  })
}

/**
 * 验证SQL语法
 * @param {Object} data - 请求参数
 * @param {String} data.sql - 要验证的SQL
 * @returns {Promise<{valid: Boolean, message: String, errors: Array}>}
 */
export function validateSql(data) {
  return request({
    url: '/api/v1/dimension/spine/validate',
    method: 'post',
    data
  })
}

/**
 * 获取SQL执行计划
 * @param {Object} data - 请求参数
 * @param {String} data.sql - 要分析的SQL
 * @returns {Promise<{plan: String}>}
 */
export function explainSql(data) {
  return request({
    url: '/api/v1/dimension/spine/explain',
    method: 'post',
    data
  })
}

/**
 * 格式化SQL
 * @param {Object} data - 请求参数
 * @param {String} data.sql - 要格式化的SQL
 * @returns {Promise<{sql: String}>}
 */
export function formatSql(data) {
  return request({
    url: '/api/v1/dimension/spine/format',
    method: 'post',
    data
  })
}

/**
 * 从配置表生成维度脊柱SQL
 * @param {Number} configId - 配置ID（metric_dimension表中的ID）
 * @returns {Promise<{sql: String}>}
 */
export function generateSpineSqlFromConfig(configId) {
  return request({
    url: `/api/v1/dimension/spine/from-config/${configId}`,
    method: 'get'
  })
}
