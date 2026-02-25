package com.gdgp.metric.controller;

import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 汇率配置Controller
 */
@RestController
@RequestMapping("/v1/exchange-rate")
public class ExchangeRateController {

    /**
     * 获取可用的目标币种列表
     * @return 币种列表
     */
    @GetMapping("/available-currencies")
    public List<String> getAvailableTargetCurrencies() {
        // 返回支持的币种列表
        return Arrays.asList("USD", "CNY", "EUR", "GBP", "JPY", "HKD", "SGD", "AUD", "CAD", "CHF");
    }

    /**
     * 检查汇率是否存在
     * @param sourceCurrency 源币种
     * @param targetCurrency 目标币种
     * @param rateDate 汇率日期
     * @return 是否存在
     */
    @GetMapping("/check")
    public Boolean checkExchangeRate(
            @RequestParam String sourceCurrency,
            @RequestParam String targetCurrency,
            @RequestParam String rateDate) {
        // 简化版本：总是返回true
        // 实际应该查询exchange_rate_config表
        return true;
    }
}
