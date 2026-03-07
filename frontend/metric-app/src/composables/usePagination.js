/**
 * 分页逻辑组合式函数 (Composable)
 * <p>
 * 统一管理分页相关的状态和逻辑，避免在多个组件中重复编写相同的分页代码
 * </p>
 *
 * @author Claude Code
 * @since 2026-03-07
 *
 * @example
 * ```js
 * import { usePagination } from '@/composables/usePagination'
 *
 * export default {
 *   setup() {
 *     const { pagination, handlePageChange, handleSizeChange } = usePagination()
 *
 *     const loadData = async () => {
 *       const { current, size } = pagination.value
 *       const res = await api.list({ page: current, pageSize: size })
 *       // ...
 *     }
 *
 *     return { pagination, handlePageChange, handleSizeChange, loadData }
 *   }
 * }
 * ```
 */
import { reactive } from 'vue'
import { DEFAULT_PAGINATION } from '@/constants/pagination'

/**
 * 使用分页逻辑
 *
 * @param {Object} options - 配置选项
 * @param {number} options.current - 初始页码，默认为 1
 * @param {number} options.size - 初始每页数量，默认为 10
 * @param {Function} options.onPageChange - 页码变化时的回调函数
 * @param {Function} options.onSizeChange - 每页数量变化时的回调函数
 * @returns {Object} 分页相关的状态和方法
 */
export function usePagination(options = {}) {
  const {
    current = DEFAULT_PAGINATION.current,
    size = DEFAULT_PAGINATION.size,
    onPageChange,
    onSizeChange
  } = options

  // 分页状态
  const pagination = reactive({
    current,
    size,
    total: 0
  })

  /**
   * 处理页码变化
   * @param {number} page - 新的页码
   */
  const handlePageChange = (page) => {
    pagination.current = page
    if (onPageChange) {
      onPageChange(page)
    }
  }

  /**
   * 处理每页数量变化
   * @param {number} pageSize - 新的每页数量
   */
  const handleSizeChange = (pageSize) => {
    pagination.size = pageSize
    // 当每页数量变化时，重置到第一页
    pagination.current = 1
    if (onSizeChange) {
      onSizeChange(pageSize)
    }
  }

  /**
   * 重置分页状态
   */
  const resetPagination = () => {
    pagination.current = DEFAULT_PAGINATION.current
    pagination.size = DEFAULT_PAGINATION.size
    pagination.total = 0
  }

  /**
   * 设置总记录数
   * @param {number} total - 总记录数
   */
  const setTotal = (total) => {
    pagination.total = total
  }

  /**
   * 获取当前分页参数
   * @returns {Object} 包含 current 和 size 的对象
   */
  const getPaginationParams = () => {
    return {
      current: pagination.current,
      size: pagination.size
    }
  }

  return {
    pagination,
    handlePageChange,
    handleSizeChange,
    resetPagination,
    setTotal,
    getPaginationParams
  }
}

export default usePagination
