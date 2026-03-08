import { baseInstance } from '@/utils/request'

/**
 * 查询维度字段列表
 */
export const listDimFields = (params) => {
  return baseInstance({
    url: '/v1/dimension/field/list',
    method: 'get',
    params
  })
}

/**
 * 查询维度字段详情
 */
export const getDimField = (id) => {
  return baseInstance({
    url: `/v1/dimension/field/${id}`,
    method: 'get'
  })
}

/**
 * 创建维度字段
 */
export const createDimField = (data) => {
  return baseInstance({
    url: '/v1/dimension/field',
    method: 'post',
    data
  })
}

/**
 * 修改维度字段
 */
export const updateDimField = (id, data) => {
  return baseInstance({
    url: `/v1/dimension/field/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除维度字段
 */
export const deleteDimField = (id) => {
  return baseInstance({
    url: `/v1/dimension/field/${id}`,
    method: 'delete'
  })
}

/**
 * 同步表字段元数据
 * 从数据库表结构同步字段信息
 */
export const syncTableFields = (tableCode) => {
  return baseInstance({
    url: `/v1/dimension/field/sync/${tableCode}`,
    method: 'post'
  })
}

/**
 * 批量保存维度字段
 */
export const batchSaveDimFields = (data) => {
  return baseInstance({
    url: '/v1/dimension/field/batch',
    method: 'post',
    data
  })
}
