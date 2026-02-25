import { baseInstance } from '@/utils/request'

/**
 * 查询维度关联关系列表
 */
export const listDimensionRelations = (params) => {
  return baseInstance({
    url: '/v1/dimension/relation/list',
    method: 'get',
    params
  })
}

/**
 * 查询维度关联关系详情
 */
export const getDimensionRelation = (id) => {
  return baseInstance({
    url: `/v1/dimension/relation/${id}`,
    method: 'get'
  })
}

/**
 * 创建维度关联关系
 */
export const createDimensionRelation = (data) => {
  return baseInstance({
    url: '/v1/dimension/relation',
    method: 'post',
    data
  })
}

/**
 * 修改维度关联关系
 */
export const updateDimensionRelation = (id, data) => {
  return baseInstance({
    url: `/v1/dimension/relation/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除维度关联关系
 */
export const deleteDimensionRelation = (id) => {
  return baseInstance({
    url: `/v1/dimension/relation/${id}`,
    method: 'delete'
  })
}
