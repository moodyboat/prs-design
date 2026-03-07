/**
 * 通用状态常量
 * <p>
 * 统一管理所有状态相关的常量，避免硬编码
 * </p>
 *
 * @author Claude Code
 * @since 2026-03-07
 */

/**
 * 激活状态枚举
 */
export const ActiveStatus = {
  INACTIVE: 0,
  ACTIVE: 1
}

/**
 * 激活状态映射
 * 数字到文本的映射关系
 */
export const ActiveStatusMap = {
  [ActiveStatus.INACTIVE]: '未激活',
  [ActiveStatus.ACTIVE]: '已激活'
}

/**
 * 激活状态选项列表
 * 用于 el-select 的选项
 */
export const ActiveStatusOptions = [
  { label: '未激活', value: ActiveStatus.INACTIVE },
  { label: '已激活', value: ActiveStatus.ACTIVE }
]

/**
 * 获取激活状态文本
 * @param {number} status 状态值
 * @returns {string} 状态文本
 */
export function getActiveStatusText(status) {
  return ActiveStatusMap[status] || '未知状态'
}

/**
 * 逻辑删除枚举
 */
export const IsDeleted = {
  NO: 0,
  YES: 1
}

/**
 * 性别枚举（如果需要）
 */
export const Gender = {
  MALE: 1,
  FEMALE: 2,
  UNKNOWN: 0
}
