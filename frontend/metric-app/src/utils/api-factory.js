/**
 * API 工厂函数
 *
 * 提供通用的 CRUD 方法生成器，减少重复代码
 *
 * @author Claude Code
 * @since 2026-03-10
 */

import { baseInstance } from '@/utils/request'

/**
 * 创建通用的 CRUD API 方法
 *
 * @param {string} baseUrl - API 基础路径
 * @returns {object} CRUD 方法对象
 *
 * @example
 * const dimTableApi = createCrudApi('/v1/dimension/table')
 * // 使用
 * dimTableApi.list({ current: 1, size: 10 })
 * dimTableApi.get(1)
 * dimTableApi.create({ ... })
 * dimTableApi.update({ id: 1, ... })
 * dimTableApi.delete(1)
 */
export function createCrudApi(baseUrl) {
  return {
    /**
     * 列表查询
     * @param {object} params - 查询参数
     * @returns {Promise}
     */
    list: (params) => {
      return baseInstance({
        url: `${baseUrl}/list`,
        method: 'get',
        params
      })
    },

    /**
     * 详情查询
     * @param {number|string} id - 实体 ID
     * @returns {Promise}
     */
    get: (id) => {
      return baseInstance({
        url: `${baseUrl}/${id}`,
        method: 'get'
      })
    },

    /**
     * 创建实体
     * @param {object} data - 实体数据
     * @returns {Promise}
     */
    create: (data) => {
      return baseInstance({
        url: baseUrl,
        method: 'post',
        data
      })
    },

    /**
     * 更新实体（支持两种调用方式）
     *
     * @example
     * // 方式1：对象包含 id（向后兼容）
     * update({ id: 1, name: 'test' })
     *
     * // 方式2：分开传递 id 和 data
     * update(1, { name: 'test' })
     *
     * @param {number|string|object} idOrData - 实体 ID 或数据对象
     * @param {object} [data] - 实体数据（当第一个参数是 ID 时使用）
     * @returns {Promise}
     */
    update: (idOrData, data) => {
      let url, requestData

      if (typeof idOrData === 'object' && idOrData.id) {
        // 方式1: 对象包含 id
        url = `${baseUrl}/${idOrData.id}`
        requestData = idOrData
      } else if (typeof idOrData === 'number' || typeof idOrData === 'string') {
        // 方式2: 分离的 id 和 data
        url = `${baseUrl}/${idOrData}`
        requestData = data
      } else {
        throw new Error('update 方法需要 id 或包含 id 的对象')
      }

      return baseInstance({
        url,
        method: 'put',
        data: requestData
      })
    },

    /**
     * 删除实体
     * @param {number|string} id - 实体 ID
     * @returns {Promise}
     */
    delete: (id) => {
      return baseInstance({
        url: `${baseUrl}/${id}`,
        method: 'delete'
      })
    }
  }
}

/**
 * 创建 POST 方法的列表查询 API
 *
 * @param {string} url - API 端点 URL
 * @returns {Function} 列表查询函数
 *
 * @example
 * const listDimTables = createPostListApi('/v1/dimension/table/list')
 * listDimTables({ current: 1, size: 10 })
 */
export function createPostListApi(url) {
  return (params) => {
    return baseInstance({
      url,
      method: 'post',
      data: params
    })
  }
}

/**
 * 创建 GET 方法的列表查询 API
 *
 * @param {string} url - API 端点 URL
 * @returns {Function} 列表查询函数
 *
 * @example
 * const listDimTables = createGetListApi('/v1/dimension/table/list')
 * listDimTables({ current: 1, size: 10 })
 */
export function createGetListApi(url) {
  return (params) => {
    return baseInstance({
      url,
      method: 'get',
      params
    })
  }
}

/**
 * 创建自定义 API 方法
 *
 * @param {string} url - API 端点 URL
 * @param {string} method - HTTP 方法（get/post/put/delete）
 * @param {object} options - 额外配置选项
 * @returns {Function} API 调用函数
 *
 * @example
 * const syncSchema = createApi('/v1/dimension/table/sync-schema', 'post')
 * syncSchema({ tableCode: 'xxx' })
 */
export function createApi(url, method = 'get', options = {}) {
  return (dataOrParams, config = {}) => {
    const isGetOrDelete = ['get', 'delete'].includes(method.toLowerCase())

    return baseInstance({
      url,
      method,
      [isGetOrDelete ? 'params' : 'data']: dataOrParams,
      ...options,
      ...config
    })
  }
}

/**
 * 创建带路径参数的 API
 *
 * @param {string} urlTemplate - URL 模板（如：'/v1/entity/${id}/action'）
 * @param {string} method - HTTP 方法
 * @returns {Function} API 调用函数
 *
 * @example
 * const syncSchema = createPathApi('/v1/dimension/table/${tableCode}/sync-schema', 'post')
 * syncSchema({ tableCode: 'xxx' })
 */
export function createPathApi(urlTemplate, method = 'post') {
  return (pathParams, dataOrParams, config = {}) => {
    // 替换路径参数
    let url = urlTemplate
    if (pathParams) {
      Object.keys(pathParams).forEach(key => {
        url = url.replace(`\${${key}}`, pathParams[key])
      })
    }

    const isGetOrDelete = ['get', 'delete'].includes(method.toLowerCase())

    return baseInstance({
      url,
      method,
      [isGetOrDelete ? 'params' : 'data']: dataOrParams,
      ...config
    })
  }
}

// ========== 高级用法：组合函数 ==========

/**
 * 创建完整的 CRUD + 自定义 API
 *
 * @param {object} endpoints - 端点配置
 * @returns {object} 完整的 API 对象
 *
 * @example
 * const dimTableApi = createApiSet({
 *   baseUrl: '/v1/dimension/table',
 *   customs: {
 *     syncSchema: (tableCode) => `/v1/dimension/table/sync-schema/${tableCode}`,
 *     preview: (id) => `/v1/dimension/table/preview/${id}`
 *   }
 * })
 */
export function createApiSet({ baseUrl, customs = {} }) {
  const crud = createCrudApi(baseUrl)

  const customApis = {}
  Object.keys(customs).forEach(key => {
    const urlOrFn = customs[key]

    if (typeof urlOrFn === 'function') {
      // 动态 URL
      customApis[key] = (...args) => {
        const url = urlOrFn(...args)
        return createApi(url)(args[args.length - 1])
      }
    } else {
      // 静态 URL
      customApis[key] = createApi(urlOrFn)
    }
  })

  return {
    ...crud,
    ...customApis
  }
}

export default {
  createCrudApi,
  createPostListApi,
  createGetListApi,
  createApi,
  createPathApi,
  createApiSet
}
