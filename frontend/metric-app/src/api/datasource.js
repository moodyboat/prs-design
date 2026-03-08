import { baseInstance } from '@/utils/request'

/**
 * 查询数据源列表
 */
export const listDataSources = (params) => {
  return baseInstance({
    url: '/v1/datasource/list',
    method: 'get',
    params
  })
}

/**
 * 查询数据源详情
 */
export const getDataSource = (id) => {
  return baseInstance({
    url: `/v1/datasource/${id}`,
    method: 'get'
  })
}

/**
 * 创建数据源
 */
export const createDataSource = (data) => {
  return baseInstance({
    url: '/v1/datasource',
    method: 'post',
    data
  })
}

/**
 * 修改数据源
 */
export const updateDataSource = (data) => {
  return baseInstance({
    url: '/v1/datasource',
    method: 'put',
    data
  })
}

/**
 * 删除数据源
 */
export const deleteDataSource = (id) => {
  return baseInstance({
    url: `/v1/datasource/${id}`,
    method: 'delete'
  })
}

/**
 * 测试数据源连接（通过ID）
 */
export const testConnection = (id) => {
  return baseInstance({
    url: `/v1/datasource/test/${id}`,
    method: 'post'
  })
}

/**
 * 测试数据源连接（通过配置对象，用于新增前的测试）
 */
export const testConnectionByConfig = (data) => {
  return baseInstance({
    url: '/v1/datasource/test',
    method: 'post',
    data
  })
}
