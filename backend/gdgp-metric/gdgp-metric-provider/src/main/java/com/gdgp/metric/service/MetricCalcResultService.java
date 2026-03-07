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
     * @param metricCode 指标编码
     * @param etlDate ETL日期（可选，格式：yyyy-MM-dd，默认为当天）
     */
    boolean calculate(String metricCode, String etlDate);
}
