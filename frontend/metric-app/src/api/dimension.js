import { baseInstance } from '@/utils/request'

/**
 * 查询维度表列表
 */
export const listDimTables = (params) => {
  return baseInstance({
    url: '/v1/dimension/table/list',
    method: 'post',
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
