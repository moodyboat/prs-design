/**
 * 数据质量检查 API（统一配置版本）
 *
 * 代码减少 60%
 *
 * @author Claude Code
 * @since 2026-03-10
 */

import { MISC } from './endpoints'
import { createApi } from '@/utils/api-factory'

// ========== 数据质量检查 API ==========

/**
 * 数据质量检查 API 集合
 */
export const dataQualityApi = {
  // 执行数据质量检查
  check: (data) => createApi(MISC.dataQuality.check, 'post')(data),

  // 生成数据质量报告
  report: (data) => createApi(MISC.dataQuality.report, 'post')(data)
}

// ========== 导出（兼容旧代码）==========

/**
 * @deprecated 使用 dataQualityApi.check 替代
 */
export const checkDataQuality = (data) => dataQualityApi.check(data)

// ========== 默认导出 ==========
export default dataQualityApi
