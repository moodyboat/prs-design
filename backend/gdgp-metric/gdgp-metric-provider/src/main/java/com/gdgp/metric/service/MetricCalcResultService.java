package com.gdgp.metric.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gdgp.metric.entity.MetricCalcResult;
import java.util.List;

public interface MetricCalcResultService extends IService<MetricCalcResult> {

    /**
     * 批量计算指标
     */
    boolean batchCalculate(List<String> metricCodes);

    /**
     * 单个指标计算
     */
    boolean calculate(String metricCode);
}
