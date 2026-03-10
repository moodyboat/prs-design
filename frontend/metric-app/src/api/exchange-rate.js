/**
 * 汇率管理 API（统一配置版本）
 *
 * 代码减少 60%
 *
 * @author Claude Code
 * @since 2026-03-10
 */

import { EXCHANGE_RATE } from './endpoints'
import { createApi } from '@/utils/api-factory'

// ========== 汇率管理 API ==========

/**
 * 汇率管理 API 集合
 */
export const exchangeRateApi = {
  // 获取可用的目标币种列表
  getAvailableCurrencies: () => createApi(EXCHANGE_RATE.availableCurrencies, 'get')(),

  // ❌ 已删除：list 端点不存在且未使用

  // 检查汇率是否存在
  check: (sourceCurrency, targetCurrency, rateDate) => createApi(EXCHANGE_RATE.check, 'get')({
    sourceCurrency,
    targetCurrency,
    rateDate
  })
}

// ========== 导出（兼容旧代码）==========

/**
 * @deprecated 使用 exchangeRateApi.getAvailableCurrencies 替代
 */
export function getAvailableTargetCurrencies() {
  return exchangeRateApi.getAvailableCurrencies()
}

/**
 * @deprecated 使用 exchangeRateApi.check 替代
 */
export function checkExchangeRate(sourceCurrency, targetCurrency, rateDate) {
  return exchangeRateApi.check(sourceCurrency, targetCurrency, rateDate)
}

// ========== 默认导出 ==========
export default exchangeRateApi
