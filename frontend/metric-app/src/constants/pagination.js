/**
 * 分页配置常量
 * <p>
 * 统一管理所有分页相关的配置，避免硬编码
 * </p>
 *
 * @author Claude Code
 * @since 2026-03-07
 */

/**
 * 分页大小选项列表
 * 用于 el-pagination 的 :page-sizes 属性
 */
export const PAGE_SIZES = [10, 20, 50, 100]

/**
 * 默认分页大小
 */
export const DEFAULT_PAGE_SIZE = 10

/**
 * 选择器的下拉大小（用于显示大量选项）
 */
export const SELECTOR_SIZE = 1000

/**
 * 大选择器的下拉大小（用于显示超大量选项）
 */
export const LARGE_SELECTOR_SIZE = 10000

/**
 * 默认当前页码
 */
export const DEFAULT_CURRENT_PAGE = 1

/**
 * 分页配置对象
 * 用于直接解构到组件的 data 或 reactive
 */
export const DEFAULT_PAGINATION = {
  current: DEFAULT_CURRENT_PAGE,
  size: DEFAULT_PAGE_SIZE,
  total: 0
}
