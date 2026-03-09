import { baseInstance } from '@/utils/request'

/**
 * 查询维度表列表
 */
export const listDimTables = (params) => {
  return baseInstance({
    url: '/v1/dimension/table/list',
    method: 'get',
    params
  })
}

/**
 * 查询维度表详情
 */
export const getDimTable = (id) => {
  return baseInstance({
    url: `/v1/dimension/table/${id}`,
    method: 'get'
  })
}

/**
 * 创建维度表
 */
export const createDimTable = (data) => {
  return baseInstance({
    url: '/v1/dimension/table',
    method: 'post',
    data
  })
}

/**
 * 修改维度表
 */
export const updateDimTable = (data) => {
  return baseInstance({
    url: '/v1/dimension/table',
    method: 'put',
    data
  })
}

/**
 * 删除维度表
 */
export const deleteDimTable = (id) => {
  return baseInstance({
    url: `/v1/dimension/table/${id}`,
    method: 'delete'
  })
}

/**
 * 查询维度表的字段列表
 */
export const listDimensionFields = (params) => {
  return baseInstance({
    url: '/v1/dimension/field/list',
    method: 'get',
    params: params || { current: 1, size: 1000 }
  })
}

/**
 * 预览维度表（字段列表、记录数、示例数据）
 */
export const previewDimTable = (id) => {
  return baseInstance({
    url: `/v1/dimension/table/preview/${id}`,
    method: 'get'
  })
}

/**
 * 查询维度列表（包括维度和属性）
 */
export const getDimensionList = () => {
  return baseInstance({
    url: '/v1/dimension/table/dimension-list',
    method: 'get'
  })
}

/**
 * 生成维度查询SQL
 */
export const generateDimensionSql = (data) => {
  return baseInstance({
    url: '/v1/dimension/table/generate-sql',
    method: 'post',
    data
  })
}

/**
 * 执行维度SQL查询
 */
export const executeDimensionQuery = (data) => {
  return baseInstance({
    url: '/v1/dimension/table/execute-query',
    method: 'post',
    data
  })
}

/**
 * 生成维度脊柱SQL
 */
export const generateDimensionSpineSql = (data) => {
  return baseInstance({
    url: '/v1/dimension/table/generate-spine-sql',
    method: 'post',
    data
  })
}
