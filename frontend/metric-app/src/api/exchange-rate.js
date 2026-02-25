import request from '@/utils/request'

/**
 * 获取可用的目标币种列表
 */
export function getAvailableTargetCurrencies() {
  return request({
    url: '/api/v1/exchange-rate/available-currencies',
    method: 'get'
  })
}

/**
 * 获取汇率列表
 */
export function getExchangeRates(params) {
  return request({
    url: '/api/v1/exchange-rate/list',
    method: 'post',
    data: params
  })
}

/**
 * 检查汇率是否存在
 */
export function checkExchangeRate(sourceCurrency, targetCurrency, rateDate) {
  return request({
    url: '/api/v1/exchange-rate/check',
    method: 'get',
    params: {
      sourceCurrency,
      targetCurrency,
      rateDate
    }
  })
}
