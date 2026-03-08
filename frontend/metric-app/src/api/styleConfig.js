/**
 * 样式配置API
 */
import baseInstance from '@/utils/request'

/**
 * 获取所有分组
 */
export function listStyleGroups() {
  return baseInstance({
    url: '/v1/style-config/groups',
    method: 'get'
  })
}

/**
 * 根据类型获取分组
 */
export function listStyleGroupsByCategory(category) {
  return baseInstance({
    url: `/v1/style-config/groups/category/${category}`,
    method: 'get'
  })
}

/**
 * 获取所有配置项
 */
export function listStyleItems() {
  return baseInstance({
    url: '/v1/style-config/items',
    method: 'get'
  })
}

/**
 * 根据分组获取配置项
 */
export function listStyleItemsByGroup(groupCode) {
  return baseInstance({
    url: `/v1/style-config/items/group/${groupCode}`,
    method: 'get'
  })
}

/**
 * 获取所有激活的配置值
 */
export function listAllStyleConfigs() {
  return baseInstance({
    url: '/v1/style-config/values',
    method: 'get'
  })
}

/**
 * 根据分组获取配置值
 */
export function listStyleConfigsByGroup(groupCode) {
  return baseInstance({
    url: `/v1/style-config/values/group/${groupCode}`,
    method: 'get'
  })
}

/**
 * 获取单个配置值
 */
export function getStyleConfigByItem(itemCode) {
  return baseInstance({
    url: `/v1/style-config/values/item/${itemCode}`,
    method: 'get'
  })
}

/**
 * 批量更新配置值
 */
export function batchUpdateStyleConfigs(data) {
  return baseInstance({
    url: '/v1/style-config/values/batch',
    method: 'post',
    data
  })
}

/**
 * 重置为默认配置
 */
export function resetStyleToDefault() {
  return baseInstance({
    url: '/v1/style-config/reset',
    method: 'post'
  })
}

/**
 * 重置指定分组为默认配置
 */
export function resetStyleGroupToDefault(groupCode) {
  return baseInstance({
    url: `/v1/style-config/reset/${groupCode}`,
    method: 'post'
  })
}

/**
 * 导出配置（JSON格式）
 */
export function exportStyleConfigs() {
  return baseInstance({
    url: '/v1/style-config/export',
    method: 'get'
  })
}

/**
 * 导入配置（JSON格式）
 */
export function importStyleConfigs(data) {
  return baseInstance({
    url: '/v1/style-config/import',
    method: 'post',
    data
  })
}

/**
 * 预览配置（生成CSS变量）
 */
export function previewStyleConfigs(tempConfigs) {
  return baseInstance({
    url: '/v1/style-config/preview',
    method: 'post',
    data: tempConfigs
  })
}

/**
 * 获取当前生效的CSS变量
 */
export function getCurrentCSSVariables() {
  return baseInstance({
    url: '/v1/style-config/css-variables',
    method: 'get'
  })
}

/**
 * 清除样式配置缓存
 */
export function clearStyleCache() {
  return baseInstance({
    url: '/v1/style-config/cache/clear',
    method: 'post'
  })
}

/**
 * 预热缓存
 */
export function warmUpStyleCache() {
  return baseInstance({
    url: '/v1/style-config/cache/warmup',
    method: 'post'
  })
}

/**
 * 创建配置快照
 */
export function createStyleSnapshot(snapshotName) {
  return baseInstance({
    url: '/v1/style-config/snapshot',
    method: 'post',
    params: { snapshotName }
  })
}

/**
 * 获取所有快照
 */
export function listStyleSnapshots() {
  return baseInstance({
    url: '/v1/style-config/snapshots',
    method: 'get'
  })
}

/**
 * 恢复快照
 */
export function restoreStyleSnapshot(id) {
  return baseInstance({
    url: `/v1/style-config/snapshot/${id}/restore`,
    method: 'post'
  })
}

/**
 * 删除快照
 */
export function deleteStyleSnapshot(id) {
  return baseInstance({
    url: `/v1/style-config/snapshot/${id}`,
    method: 'delete'
  })
}
