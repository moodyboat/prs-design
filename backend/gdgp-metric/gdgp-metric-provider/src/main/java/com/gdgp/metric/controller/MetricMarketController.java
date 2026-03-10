package com.gdgp.metric.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gdgp.metric.dto.MetricQueryRequest;
import com.gdgp.metric.dto.metric.DataExportRequest;
import com.gdgp.metric.dto.metric.DataExportResponse;
import com.gdgp.metric.dto.metric.MetricDrillDownRequest;
import com.gdgp.metric.dto.metric.MetricDrillDownResponse;
import com.gdgp.metric.dto.metric.MetricMarketQueryRequest;
import com.gdgp.metric.dto.metric.MetricMarketQueryResponse;
import com.gdgp.metric.dto.metric.MetricReportRequest;
import com.gdgp.metric.dto.metric.MetricReportResponse;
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
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Api(tags = "指标超市管理")
@RestController
@RequestMapping("/v1/metric/market")
public class MetricMarketController {

    private static final Logger log = LoggerFactory.getLogger(MetricMarketController.class);

    @Autowired
    private MetricMarketService metricMarketService;

    @Autowired
    private MetricBaseInfoService metricBaseInfoService;

    @Autowired(required = false)
    private JdbcTemplate jdbcTemplate;

    /**
     * 查询指标列表（用于选择器）
     */
    @ApiOperation(value = "查询指标列表", notes = "支持关键词搜索和类型过滤，用于指标选择器")
    @GetMapping("/list")
    public IPage<MetricBaseInfo> listMetrics(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String metricType) {
        log.info("Querying metrics with keyword={}, metricType={}", keyword, metricType);
        Page<MetricBaseInfo> page = new Page<>(current, size);
        IPage<MetricBaseInfo> result = metricBaseInfoService.queryPage(
                page,
                keyword,
                metricType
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
     * 数据导出（更新接口 - Controller实现）
     *
     * 功能特性：
     * - 支持多种导出格式（Excel、CSV、JSON）
     * - 自定义导出字段
     * - 数据量限制
     * - Base64编码返回文件内容
     */
    @ApiOperation(value = "数据导出", notes = "导出指标数据为Excel/CSV/JSON格式")
    @PostMapping("/export")
    public DataExportResponse exportData(
            @ApiParam(value = "导出请求参数", required = true)
            @Valid @RequestBody DataExportRequest request) {

        log.info("Exporting data for metrics: {}, format: {}", request.getMetricCodes(), request.getExportFormat());

        long startTime = System.currentTimeMillis();
        DataExportResponse response = new DataExportResponse();

        try {
            // 1. 构建SQL并执行查询
            String sql = buildExportSql(request);
            List<Map<String, Object>> data = jdbcTemplate.queryForList(sql);

            // 限制最大行数
            if (request.getMaxRows() != null && request.getMaxRows() > 0 && data.size() > request.getMaxRows()) {
                log.warn("Data exceeds max rows: {}, truncating to: {}", data.size(), request.getMaxRows());
                data = data.subList(0, request.getMaxRows());
            }

            // 2. 根据格式生成文件内容
            byte[] fileContent;
            String fileType;
            String fileName = generateFileName(request);

            switch (request.getExportFormat().toUpperCase()) {
                case "EXCEL":
                case "CSV":
                    fileContent = exportToCsv(data, request);
                    fileType = "csv";
                    break;
                case "JSON":
                    fileContent = exportToJson(data, request);
                    fileType = "json";
                    break;
                default:
                    throw new RuntimeException("不支持的导出格式: " + request.getExportFormat());
            }

            // 3. Base64编码
            String base64Content = Base64.getEncoder().encodeToString(fileContent);

            // 4. 构建响应
            response.setFileName(fileName);
            response.setFileType(fileType);
            response.setFileSize((long) fileContent.length);
            response.setRecordCount((long) data.size());
            response.setColumnCount(request.getMetricCodes().size() +
                (request.getRowDimensions() != null ? request.getRowDimensions().size() : 0));
            response.setStatus("SUCCESS");
            response.setFileContent(base64Content);
            response.setExportTime(System.currentTimeMillis() - startTime);

            log.info("Export completed: {} rows, status: {}", data.size(), response.getStatus());

        } catch (Exception e) {
            log.error("Export failed", e);
            response.setStatus("FAILED");
            response.setErrorMessage(e.getMessage());
            response.setExportTime(System.currentTimeMillis() - startTime);
        }

        return response;
    }

    /**
     * 构建导出SQL
     */
    private String buildExportSql(DataExportRequest request) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT\n");

        // 添加维度列
        if (request.getRowDimensions() != null && !request.getRowDimensions().isEmpty()) {
            List<String> dimensionSelects = new ArrayList<>();
            for (String dimension : request.getRowDimensions()) {
                dimensionSelects.add("  JSON_UNQUOTE(JSON_EXTRACT(m.dimension_values, '$." + dimension + "')) AS " + dimension);
            }
            sql.append(String.join(",\n", dimensionSelects));
            sql.append(",\n");
        }

        // 添加指标值
        List<String> metricSelects = new ArrayList<>();
        for (String metricCode : request.getMetricCodes()) {
            metricSelects.add("  SUM(CASE WHEN m.metric_code = '" + metricCode + "' THEN m.metric_value ELSE 0 END) AS " + metricCode);
        }
        sql.append(String.join(",\n", metricSelects));

        // FROM子句
        sql.append("\nFROM metric_calc_result m\n");

        // WHERE子句
        List<String> conditions = new ArrayList<>();
        conditions.add("m.metric_code IN ('" + String.join("', '", request.getMetricCodes()) + "')");
        conditions.add("m.is_deleted = 0");

        if (request.getStartDate() != null && !request.getStartDate().isEmpty()) {
            conditions.add("m.data_date >= '" + request.getStartDate() + "'");
        }
        if (request.getEndDate() != null && !request.getEndDate().isEmpty()) {
            conditions.add("m.data_date <= '" + request.getEndDate() + "'");
        }

        if (!conditions.isEmpty()) {
            sql.append("WHERE ").append(String.join("\n  AND ", conditions)).append("\n");
        }

        // GROUP BY
        if (request.getRowDimensions() != null && !request.getRowDimensions().isEmpty()) {
            sql.append("GROUP BY ");
            List<String> groupByDimensions = new ArrayList<>();
            for (String dimension : request.getRowDimensions()) {
                groupByDimensions.add("JSON_UNQUOTE(JSON_EXTRACT(m.dimension_values, '$." + dimension + "'))");
            }
            sql.append(String.join(", ", groupByDimensions)).append("\n");
        }

        return sql.toString();
    }

    /**
     * 生成文件名
     */
    private String generateFileName(DataExportRequest request) {
        String fileName = request.getFileName();
        if (fileName == null || fileName.isEmpty()) {
            fileName = "指标数据导出";
        }

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        return fileName + "_" + timestamp + "." + request.getExportFormat().toLowerCase();
    }

    /**
     * 导出为CSV
     */
    private byte[] exportToCsv(List<Map<String, Object>> data, DataExportRequest request) {
        StringBuilder sb = new StringBuilder();

        // 表头
        if (Boolean.TRUE.equals(request.getIncludeHeader())) {
            List<String> headers = new ArrayList<>();
            if (request.getRowDimensions() != null) {
                headers.addAll(request.getRowDimensions());
            }
            headers.addAll(request.getMetricCodes());
            sb.append(String.join(",", headers)).append("\n");
        }

        // 数据行
        for (Map<String, Object> row : data) {
            List<String> values = new ArrayList<>();

            if (request.getRowDimensions() != null) {
                for (String dim : request.getRowDimensions()) {
                    values.add(formatCsvValue(row.get(dim)));
                }
            }

            for (String metric : request.getMetricCodes()) {
                values.add(formatCsvValue(row.get(metric)));
            }

            sb.append(String.join(",", values)).append("\n");
        }

        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    /**
     * 导出为JSON
     */
    private byte[] exportToJson(List<Map<String, Object>> data, DataExportRequest request) {
        StringBuilder sb = new StringBuilder();
        sb.append("[\n");

        for (int i = 0; i < data.size(); i++) {
            Map<String, Object> row = data.get(i);
            sb.append("  {");

            List<String> fields = new ArrayList<>();

            if (request.getRowDimensions() != null) {
                for (String dim : request.getRowDimensions()) {
                    fields.add("\"" + dim + "\": " + formatJsonValue(row.get(dim)));
                }
            }

            for (String metric : request.getMetricCodes()) {
                fields.add("\"" + metric + "\": " + formatJsonValue(row.get(metric)));
            }

            sb.append(String.join(", ", fields));
            sb.append("}");

            if (i < data.size() - 1) {
                sb.append(",");
            }
            sb.append("\n");
        }

        sb.append("]\n");
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    /**
     * 格式化CSV值
     */
    private String formatCsvValue(Object value) {
        if (value == null) {
            return "";
        }

        String strValue = value.toString();
        if (strValue.contains(",") || strValue.contains("\"") || strValue.contains("\n")) {
            strValue = "\"" + strValue.replace("\"", "\"\"") + "\"";
        }

        return strValue;
    }

    /**
     * 格式化JSON值
     */
    private String formatJsonValue(Object value) {
        if (value == null) {
            return "null";
        }

        if (value instanceof Number) {
            return value.toString();
        }

        if (value instanceof Boolean) {
            return value.toString();
        }

        String strValue = value.toString()
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t");

        return "\"" + strValue + "\"";
    }

    /**
     * 复杂条件查询（新增接口）
     *
     * 功能特性：
     * - 支持多指标查询
     * - 支持多维度筛选
     * - 支持时间范围查询
     * - 支持排序和分页
     * - 返回列定义和统计信息
     */
    @ApiOperation(value = "复杂条件查询", notes = "支持多指标、多维度、时间范围等复杂条件查询")
    @PostMapping("/query")
    public MetricMarketQueryResponse query(
            @ApiParam(value = "查询请求参数", required = true)
            @Valid @RequestBody MetricMarketQueryRequest request) {

        log.info("Executing market query: {}", request);
        MetricMarketQueryResponse response = metricMarketService.query(request);
        log.info("Query completed, returned {} records", response.getRecords() != null ?
                response.getRecords().size() : 0);

        return response;
    }

    /**
     * 指标下钻分析（新增接口）
     *
     * 功能特性：
     * - 按维度层级逐级下钻分析数据
     * - 返回层级信息和可下钻的下一级
     * - 提供聚合统计信息
     */
    @ApiOperation(value = "指标下钻分析", notes = "按维度层级逐级下钻分析数据")
    @PostMapping("/drill-down")
    public MetricDrillDownResponse drillDown(
            @ApiParam(value = "下钻请求参数", required = true)
            @Valid @RequestBody MetricDrillDownRequest request) {

        log.info("Executing drill-down for metric: {}, level: {}",
                request.getMetricCode(), request.getCurrentLevel());

        MetricDrillDownResponse response = metricMarketService.drillDown(request);

        log.info("Drill-down completed, returned {} records", response.getRecords() != null ?
                response.getRecords().size() : 0);

        return response;
    }

    /**
     * 多指标报表生成（新增接口）
     *
     * 功能特性：
     * - 支持多指标数据合并
     * - 支持行维度/列维度配置
     * - 支持百分比、环比计算
     * - 支持多种报表类型（表格、图表、透视表）
     * - 支持分页查询
     */
    @ApiOperation(value = "多指标报表生成", notes = "生成多指标合并报表")
    @PostMapping("/generate-report")
    public MetricReportResponse generateReport(
            @ApiParam(value = "报表生成请求参数", required = true)
            @Valid @RequestBody MetricReportRequest request) {

        log.info("Generating report for metrics: {}, type: {}",
                request.getMetricCodes(), request.getReportType());

        MetricReportResponse response = metricMarketService.generateReport(request);

        log.info("Report generated successfully, total rows: {}", response.getTotal());

        return response;
    }
}
