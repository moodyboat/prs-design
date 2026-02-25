package com.gdgp.metric.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.gdgp.metric.entity.MetricCalcResult;
import com.gdgp.metric.service.MetricMarketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1/metric/market")
public class MetricMarketController {

    @Autowired
    private MetricMarketService metricMarketService;

    /**
     * 单指标查询
     */
    @PostMapping("/query-single")
    public IPage<MetricCalcResult> querySingleMetric(
            @RequestBody Map<String, Object> params) {
        String metricCode = (String) params.get("metricCode");
        Integer current = (Integer) params.getOrDefault("current", 1);
        Integer size = (Integer) params.getOrDefault("size", 10);
        @SuppressWarnings("unchecked")
        Map<String, Object> dimensionFilters = (Map<String, Object>) params.get("dimensionFilters");
        return metricMarketService.querySingleMetric(metricCode, dimensionFilters, current, size);
    }

    /**
     * 多指标宽表查询
     */
    @PostMapping("/query-wide")
    public IPage<Map<String, Object>> queryWideMetric(
            @RequestBody Map<String, Object> params) {
        @SuppressWarnings("unchecked")
        List<String> metricCodes = (List<String>) params.get("metricCodes");
        Integer current = (Integer) params.getOrDefault("current", 1);
        Integer size = (Integer) params.getOrDefault("size", 10);
        @SuppressWarnings("unchecked")
        Map<String, Object> dimensionFilters = (Map<String, Object>) params.get("dimensionFilters");
        return metricMarketService.queryWideMetric(metricCodes, dimensionFilters, current, size);
    }

    /**
     * 多指标报表查询
     */
    @PostMapping("/multi-report")
    public List<Map<String, Object>> queryMultiMetricReport(
            @RequestBody List<String> metricCodes,
            @RequestParam(required = false) Map<String, Object> dimensionFilters) {
        return metricMarketService.queryMultiMetricReport(metricCodes, dimensionFilters);
    }

    /**
     * 导出数据
     */
    @PostMapping("/export")
    public byte[] exportData(
            @RequestBody List<String> metricCodes,
            @RequestParam(required = false) Map<String, Object> dimensionFilters) {
        return metricMarketService.exportData(metricCodes, dimensionFilters);
    }
}
