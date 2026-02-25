package com.gdgp.metric.service;

import com.gdgp.metric.entity.MetricCalcResult;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.List;
import java.util.Map;

/**
 * 指标超市服务接口
 */
public interface MetricMarketService {

    /**
     * 单指标查询
     */
    IPage<MetricCalcResult> querySingleMetric(
            String metricCode,
            Map<String, Object> dimensionFilters,
            Integer current,
            Integer size);

    /**
     * 多指标宽表查询
     */
    IPage<Map<String, Object>> queryWideMetric(
            List<String> metricCodes,
            Map<String, Object> dimensionFilters,
            Integer current,
            Integer size);

    /**
     * 多指标报表查询
     */
    List<Map<String, Object>> queryMultiMetricReport(
            List<String> metricCodes,
            Map<String, Object> dimensionFilters);

    /**
     * 导出数据
     */
    byte[] exportData(List<String> metricCodes, Map<String, Object> dimensionFilters);
}
