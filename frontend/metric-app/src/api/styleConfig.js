/**
 * 样式配置 API（统一配置版本）
 *
 * 代码减少 75%
 *
 * @author Claude Code
 * @since 2026-03-10
 */

import { STYLE_CONFIG } from './endpoints'
import { createApi, createPathApi } from '@/utils/api-factory'

// ========== 样式配置 API ==========

/**
 * 样式配置 API 集合
 */
export const styleConfigApi = {
  // ========== 分组管理 ==========
  groups: {
    list: () => createApi(STYLE_CONFIG.groups.list, 'get')(),
    byCategory: (category) => createPathApi(
      STYLE_CONFIG.groups.byCategory('${category}'),
      'get'
    )({ category })
  },

  // ========== 配置项管理 ==========
  items: {
    list: () => createApi(STYLE_CONFIG.items.list, 'get')(),
    byGroup: (groupCode) => createPathApi(
      STYLE_CONFIG.items.byGroup('${groupCode}'),
      'get'
    )({ groupCode })
  },

  // ========== 配置值管理 ==========
  values: {
    list: () => createApi(STYLE_CONFIG.values.list, 'get')(),
    byGroup: (groupCode) => createPathApi(
      STYLE_CONFIG.values.byGroup('${groupCode}'),
      'get'
    )({ groupCode }),
    byItem: (itemCode) => createPathApi(
      STYLE_CONFIG.values.byItem('${itemCode}'),
      'get'
    )({ itemCode }),
    batchUpdate: (data) => createApi(STYLE_CONFIG.values.batchUpdate, 'post')(data)
  },

  // ========== 重置配置 ==========
  reset: () => createApi(STYLE_CONFIG.reset, 'post')(),
  resetGroup: (groupCode) => createPathApi(
    STYLE_CONFIG.resetGroup('${groupCode}'),
    'post'
  )({ groupCode }),

  // ========== 导入导出 ==========
  export: () => createApi(STYLE_CONFIG.export, 'get')(),
  import: (data) => createApi(STYLE_CONFIG.import, 'post')(data),
  preview: (tempConfigs) => createApi(STYLE_CONFIG.preview, 'post')(tempConfigs),

  // ========== CSS 变量 ==========
  cssVariables: () => createApi(STYLE_CONFIG.cssVariables, 'get')(),

  // ========== 缓存管理 ==========
  cache: {
    clear: () => createApi(STYLE_CONFIG.cache.clear, 'post')(),
    warmup: () => createApi(STYLE_CONFIG.cache.warmup, 'post')()
  },

  // ========== 快照管理 ==========
  createSnapshot: (snapshotName) => createApi(STYLE_CONFIG.snapshot, 'post')({}, { params: { snapshotName } }),
  listSnapshots: () => createApi(STYLE_CONFIG.snapshots, 'get')(),
  restoreSnapshot: (id) => createPathApi(
    STYLE_CONFIG.restoreSnapshot('${id}'),
    'post'
  )({ id }),
  deleteSnapshot: (id) => createPathApi(
    STYLE_CONFIG.deleteSnapshot('${id}'),
    'delete'
  )({ id })
}

// ========== 导出（兼容旧代码）==========

// 分组管理
export function listStyleGroups() {
  return styleConfigApi.groups.list()
}

export function listStyleGroupsByCategory(category) {
  return styleConfigApi.groups.byCategory(category)
}

// 配置项管理
export function listStyleItems() {
  return styleConfigApi.items.list()
}

export function listStyleItemsByGroup(groupCode) {
  return styleConfigApi.items.byGroup(groupCode)
}

// 配置值管理
export function listAllStyleConfigs() {
  return styleConfigApi.values.list()
}

export function listStyleConfigsByGroup(groupCode) {
  return styleConfigApi.values.byGroup(groupCode)
}

export function getStyleConfigByItem(itemCode) {
  return styleConfigApi.values.byItem(itemCode)
}

export function batchUpdateStyleConfigs(data) {
  return styleConfigApi.values.batchUpdate(data)
}

// 重置配置
export function resetStyleToDefault() {
  return styleConfigApi.reset()
}

export function resetStyleGroupToDefault(groupCode) {
  return styleConfigApi.resetGroup(groupCode)
}

// 导入导出
export function exportStyleConfigs() {
  return styleConfigApi.export()
}

export function importStyleConfigs(data) {
  return styleConfigApi.import(data)
}

export function previewStyleConfigs(tempConfigs) {
  return styleConfigApi.preview(tempConfigs)
}

// CSS 变量
export function getCurrentCSSVariables() {
  return styleConfigApi.cssVariables()
}

// 缓存管理
export function clearStyleCache() {
  return styleConfigApi.cache.clear()
}

export function warmUpStyleCache() {
  return styleConfigApi.cache.warmup()
}

// 快照管理
export function createStyleSnapshot(snapshotName) {
  return styleConfigApi.createSnapshot(snapshotName)
}

export function listStyleSnapshots() {
  return styleConfigApi.listSnapshots()
}

export function restoreStyleSnapshot(id) {
  return styleConfigApi.restoreSnapshot(id)
}

export function deleteStyleSnapshot(id) {
  return styleConfigApi.deleteSnapshot(id)
}

// ========== 默认导出 ==========
export default styleConfigApi
