package com.gdgp.metric.service;

import com.gdgp.metric.dto.metric.MetricDrillDownRequest;
import com.gdgp.metric.dto.metric.MetricDrillDownResponse;
import com.gdgp.metric.dto.metric.MetricMarketQueryRequest;
import com.gdgp.metric.dto.metric.MetricMarketQueryResponse;
import com.gdgp.metric.dto.metric.MetricReportRequest;
import com.gdgp.metric.dto.metric.MetricReportResponse;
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

    /**
     * 复杂条件查询（新增）
     *
     * 支持功能：
     * - 多指标查询
     * - 多维度筛选
     * - 时间范围查询
     * - 排序和分页
     * - 聚合查询
     *
     * @param request 查询请求参数
     * @return 查询响应
     */
    MetricMarketQueryResponse query(MetricMarketQueryRequest request);

    /**
     * 指标下钻分析（新增）
     *
     * 支持按维度层级逐级下钻分析数据
     *
     * @param request 下钻请求参数
     * @return 下钻响应
     */
    MetricDrillDownResponse drillDown(MetricDrillDownRequest request);

    /**
     * 多指标报表生成（新增）
     *
     * 支持功能：
     * - 多指标数据合并
     * - 行维度/列维度配置
     * - 百分比、环比计算
     * - 多种报表类型（表格、图表、透视表）
     * - 分页支持
     *
     * @param request 报表生成请求参数
     * @return 报表生成响应
     */
    MetricReportResponse generateReport(MetricReportRequest request);
}
