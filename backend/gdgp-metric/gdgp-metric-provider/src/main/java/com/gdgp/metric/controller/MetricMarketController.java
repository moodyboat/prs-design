package com.gdgp.metric.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gdgp.metric.dto.MetricQueryRequest;
import com.gdgp.metric.entity.MetricBaseInfo;
import com.gdgp.metric.entity.MetricCalcResult;
import com.gdgp.metric.service.MetricBaseInfoService;
import com.gdgp.metric.service.MetricMarketService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

@Api(tags = "指标超市管理")
@RestController
@RequestMapping("/v1/metric/market")
public class MetricMarketController {

    private static final Logger log = LoggerFactory.getLogger(MetricMarketController.class);

    @Autowired
    private MetricMarketService metricMarketService;

    @Autowired
    private MetricBaseInfoService metricBaseInfoService;

    /**
     * 查询指标列表（用于选择器）
     */
    @ApiOperation(value = "查询指标列表", notes = "支持关键词搜索和类型过滤，用于指标选择器")
    @PostMapping("/list")
    public IPage<MetricBaseInfo> listMetrics(
            @ApiParam(value = "查询请求参数", required = true)
            @Valid @RequestBody MetricQueryRequest request) {
        log.info("Querying metrics with request: {}", request);
        Page<MetricBaseInfo> page = new Page<>(request.getCurrent(), request.getSize());
        IPage<MetricBaseInfo> result = metricBaseInfoService.queryPage(
                page,
                request.getKeyword(),
                request.getMetricType()
        );
        log.info("Found {} metrics", result.getRecords().size());
        return result;
    }

    /**
     * 查询指标支持的维度列表
     */
    @ApiOperation(value = "查询指标维度", notes = "获取指定指标支持的维度列表")
    @GetMapping("/dimensions/{metricCode}")
    public List<String> getMetricDimensions(
            @ApiParam(value = "指标编码", required = true, example = "M_LOAN_BALANCE")
            @PathVariable String metricCode) {
        return metricBaseInfoService.getMetricDimensions(metricCode);
    }

    /**
     * 单指标查询
     */
    @PostMapping("/query-single")
    public IPage<MetricCalcResult> querySingleMetric(
            @RequestBody Map<String, Object> params) {
        String metricCode = (String) params.get("metricCode");
        Integer current = (Integer) params.getOrDefault("current", 1);
        Integer size = (Integer) params.getOrDefault("size", 10);

        // 处理dimensionFilters - 支持数组和Map两种格式
        Map<String, Object> dimensionFilters = new java.util.HashMap<>();
        Object filtersObj = params.get("dimensionFilters");
        if (filtersObj instanceof Map) {
            // 如果是Map格式，直接使用
            @SuppressWarnings("unchecked")
            Map<String, Object> filters = (Map<String, Object>) filtersObj;
            dimensionFilters = filters;
        } else if (filtersObj instanceof List) {
            // 如果是数组格式：[{dimField: "org_id", operator: "=", value: "123"}]
            // 转换为Map格式：{"org_id": "123"}
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> filterList = (List<Map<String, Object>>) filtersObj;
            for (Map<String, Object> filter : filterList) {
                String dimField = (String) filter.get("dimField");
                Object value = filter.get("value");
                if (dimField != null && value != null) {
                    dimensionFilters.put(dimField, value);
                }
            }
        }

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
