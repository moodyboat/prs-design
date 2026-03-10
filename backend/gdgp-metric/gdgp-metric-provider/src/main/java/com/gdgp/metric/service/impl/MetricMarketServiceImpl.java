package com.gdgp.metric.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gdgp.metric.dto.metric.MetricDrillDownRequest;
import com.gdgp.metric.dto.metric.MetricDrillDownResponse;
import com.gdgp.metric.dto.metric.MetricReportRequest;
import com.gdgp.metric.dto.metric.MetricReportResponse;
import com.gdgp.metric.dto.metric.MetricMarketQueryRequest;
import com.gdgp.metric.dto.metric.MetricMarketQueryResponse;
import com.gdgp.metric.entity.MetricCalcResult;
import com.gdgp.metric.entity.MetricBaseInfo;
import com.gdgp.metric.mapper.MetricCalcResultMapper;
import com.gdgp.metric.service.MetricBaseInfoService;
import com.gdgp.metric.service.MetricMarketService;
import com.gdgp.metric.util.QueryBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class MetricMarketServiceImpl implements MetricMarketService {

    private static final Logger logger = LoggerFactory.getLogger(MetricMarketServiceImpl.class);

    @Autowired
    private MetricCalcResultMapper metricCalcResultMapper;

    @Autowired
    private MetricBaseInfoService metricBaseInfoService;

    @Autowired(required = false)
    private JdbcTemplate jdbcTemplate;

    @Override
    public IPage<MetricCalcResult> querySingleMetric(
            String metricCode,
            Map<String, Object> dimensionFilters,
            Integer current,
            Integer size) {

        Page<MetricCalcResult> page = new Page<>(current, size);
        // 使用QueryBuilder简化代码：5行 → 4行
        LambdaQueryWrapper<MetricCalcResult> wrapper = QueryBuilder.<MetricCalcResult>of()
                .eq(MetricCalcResult::getMetricCode, metricCode)
                .orderByDesc(MetricCalcResult::getCalcTime)
                .build();
        // TODO: 根据dimensionFilters添加条件
        return metricCalcResultMapper.selectPage(page, wrapper);
    }

    @Override
    public IPage<Map<String, Object>> queryWideMetric(
            List<String> metricCodes,
            Map<String, Object> dimensionFilters,
            Integer current,
            Integer size) {

        // TODO: 实现多指标宽表查询
        // 1. 查询所有指标的计算结果
        // 2. 按维度值进行分组和透视
        // 3. 返回宽表格式数据

        Page<Map<String, Object>> page = new Page<>(current, size);
        // 暂时返回空结果
        return page;
    }

    @Override
    public List<Map<String, Object>> queryMultiMetricReport(
            List<String> metricCodes,
            Map<String, Object> dimensionFilters) {

        // TODO: 实现多指标查询逻辑
        // 1. 根据指标编码和维度过滤条件查询
        // 2. 将多个指标值合并到一行
        List<Map<String, Object>> result = new ArrayList<>();
        return result;
    }

    @Override
    public byte[] exportData(List<String> metricCodes, Map<String, Object> dimensionFilters) {
        // TODO: 实现数据导出逻辑（Excel/CSV）
        // 1. 查询数据
        // 2. 使用POI/EasyExcel导出
        return new byte[0];
    }

    /**
     * 复杂条件查询（新增方法）
     */
    @Override
    public MetricMarketQueryResponse query(MetricMarketQueryRequest request) {
        long startTime = System.currentTimeMillis();

        logger.info("Executing metric market query: {}", request);

        MetricMarketQueryResponse response = new MetricMarketQueryResponse();
        response.setCurrent(request.getCurrent());
        response.setSize(request.getSize());

        try {
            // 1. 构建查询SQL
            String sql = buildQuerySql(request);

            // 2. 执行查询
            String countSql = buildCountSql(request);
            Long total = jdbcTemplate.queryForObject(countSql, Long.class);
            response.setTotal(total);

            // 3. 分页查询数据
            int offset = (request.getCurrent() - 1) * request.getSize();
            String paggedSql = addPaging(sql, request.getOrderBy(),
                    request.getOrderDirection(), offset, request.getSize());

            List<Map<String, Object>> rows = jdbcTemplate.queryForList(paggedSql);

            // 4. 转换为响应格式
            List<MetricMarketQueryResponse.MetricDataRow> records = convertToDataRows(rows);
            response.setRecords(records);

            // 5. 构建列定义
            response.setColumns(buildColumnDefinitions(request));

            // 6. 构建统计信息
            MetricMarketQueryResponse.QueryStatistics statistics = new MetricMarketQueryResponse.QueryStatistics();
            statistics.setExecutionTime(System.currentTimeMillis() - startTime);
            statistics.setAffectedRows((long) records.size());
            statistics.setTotalRecords(total);
            statistics.setMetricCount(request.getMetricCodes().size());
            statistics.setDimensionCount(request.getDimensionFilters() != null ?
                    request.getDimensionFilters().size() : 0);
            response.setStatistics(statistics);

            logger.info("Query executed successfully, returned {} records", records.size());

        } catch (Exception e) {
            logger.error("Query execution failed", e);
            response.setRecords(new ArrayList<>());
            response.setTotal(0L);

            MetricMarketQueryResponse.QueryStatistics statistics = new MetricMarketQueryResponse.QueryStatistics();
            statistics.setExecutionTime(System.currentTimeMillis() - startTime);
            statistics.setAffectedRows(0L);
            statistics.setTotalRecords(0L);
            response.setStatistics(statistics);
        }

        return response;
    }

    /**
     * 构建查询SQL
     */
    private String buildQuerySql(MetricMarketQueryRequest request) {
        StringBuilder sql = new StringBuilder();

        // SELECT子句
        sql.append("SELECT\n");
        sql.append("  m.metric_code,\n");
        sql.append("  m.metric_name,\n");
        sql.append("  m.data_date,\n");
        sql.append("  m.dimension_values,\n");
        sql.append("  m.dimension_hash,\n");
        sql.append("  m.metric_value,\n");
        sql.append("  m.etl_date\n");

        // FROM子句
        sql.append("FROM metric_calc_result m\n");

        // WHERE子句
        List<String> conditions = new ArrayList<>();

        // 指标编码过滤
        if (request.getMetricCodes() != null && !request.getMetricCodes().isEmpty()) {
            String codes = request.getMetricCodes().stream()
                    .map(code -> "'" + code + "'")
                    .collect(Collectors.joining(", "));
            conditions.add("m.metric_code IN (" + codes + ")");
        }

        // 维度过滤
        if (request.getDimensionFilters() != null && !request.getDimensionFilters().isEmpty()) {
            for (Map.Entry<String, Object> entry : request.getDimensionFilters().entrySet()) {
                String key = entry.getKey();
                Object value = entry.getValue();

                // 使用JSON_EXTRACT从dimension_values中提取值
                if (value instanceof String) {
                    conditions.add("JSON_UNQUOTE(JSON_EXTRACT(m.dimension_values, '$." + key + "')) = '" + value + "'");
                } else {
                    conditions.add("JSON_UNQUOTE(JSON_EXTRACT(m.dimension_values, '$." + key + "')) = " + value);
                }
            }
        }

        // 时间范围过滤
        if (StringUtils.hasText(request.getStartDate())) {
            conditions.add("m.data_date >= '" + request.getStartDate() + "'");
        }
        if (StringUtils.hasText(request.getEndDate())) {
            conditions.add("m.data_date <= '" + request.getEndDate() + "'");
        }

        if (!conditions.isEmpty()) {
            sql.append("WHERE ").append(String.join("\n  AND ", conditions)).append("\n");
        }

        // ORDER BY子句
        String orderBy = StringUtils.hasText(request.getOrderBy()) ? request.getOrderBy() : "m.data_date";
        String orderDirection = StringUtils.hasText(request.getOrderDirection()) ?
                request.getOrderDirection() : "DESC";
        sql.append("ORDER BY ").append(orderBy).append(" ").append(orderDirection);

        return sql.toString();
    }

    /**
     * 构建计数SQL
     */
    private String buildCountSql(MetricMarketQueryRequest request) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT COUNT(*) FROM metric_calc_result m\n");

        // WHERE子句（复用buildQuerySql的逻辑）
        List<String> conditions = new ArrayList<>();

        if (request.getMetricCodes() != null && !request.getMetricCodes().isEmpty()) {
            String codes = request.getMetricCodes().stream()
                    .map(code -> "'" + code + "'")
                    .collect(Collectors.joining(", "));
            conditions.add("m.metric_code IN (" + codes + ")");
        }

        if (request.getDimensionFilters() != null && !request.getDimensionFilters().isEmpty()) {
            for (Map.Entry<String, Object> entry : request.getDimensionFilters().entrySet()) {
                String key = entry.getKey();
                Object value = entry.getValue();
                if (value instanceof String) {
                    conditions.add("JSON_UNQUOTE(JSON_EXTRACT(m.dimension_values, '$." + key + "')) = '" + value + "'");
                } else {
                    conditions.add("JSON_UNQUOTE(JSON_EXTRACT(m.dimension_values, '$." + key + "')) = " + value);
                }
            }
        }

        if (StringUtils.hasText(request.getStartDate())) {
            conditions.add("m.data_date >= '" + request.getStartDate() + "'");
        }
        if (StringUtils.hasText(request.getEndDate())) {
            conditions.add("m.data_date <= '" + request.getEndDate() + "'");
        }

        if (!conditions.isEmpty()) {
            sql.append("WHERE ").append(String.join("\n  AND ", conditions)).append("\n");
        }

        return sql.toString();
    }

    /**
     * 添加分页
     */
    private String addPaging(String sql, String orderBy, String orderDirection,
                              int offset, int limit) {
        return sql + " LIMIT " + limit + " OFFSET " + offset;
    }

    /**
     * 转换为数据行
     */
    private List<MetricMarketQueryResponse.MetricDataRow> convertToDataRows(
            List<Map<String, Object>> rows) {

        return rows.stream().map(row -> {
            MetricMarketQueryResponse.MetricDataRow dataRow = new MetricMarketQueryResponse.MetricDataRow();
            dataRow.setMetricCode((String) row.get("metric_code"));
            dataRow.setMetricName((String) row.get("metric_name"));
            dataRow.setDataDate((String) row.get("data_date"));
            dataRow.setDimensionValues((String) row.get("dimension_values"));
            dataRow.setDimensionHash((String) row.get("dimension_hash"));

            Object metricValue = row.get("metric_value");
            if (metricValue instanceof Number) {
                dataRow.setMetricValue(((Number) metricValue).doubleValue());
            } else {
                dataRow.setMetricValue(0.0);
            }

            dataRow.setEtlDate((String) row.get("etl_date"));
            return dataRow;
        }).collect(Collectors.toList());
    }

    /**
     * 构建列定义
     */
    private List<MetricMarketQueryResponse.ColumnDef> buildColumnDefinitions(
            MetricMarketQueryRequest request) {

        List<MetricMarketQueryResponse.ColumnDef> columns = new ArrayList<>();

        // 基础列
        columns.add(createColumnDef("metricCode", "指标编码", "string", 150, true, true));
        columns.add(createColumnDef("metricName", "指标名称", "string", 200, true, false));
        columns.add(createColumnDef("dataDate", "数据日期", "date", 120, true, true));
        columns.add(createColumnDef("metricValue", "指标值", "decimal", 150, true, false));
        columns.add(createColumnDef("etlDate", "ETL日期", "date", 120, true, true));

        // 维度列（动态添加）
        if (request.getDimensionFilters() != null) {
            for (String dimKey : request.getDimensionFilters().keySet()) {
                columns.add(createColumnDef(dimKey, dimKey, "string", 120, true, true));
            }
        }

        return columns;
    }

    /**
     * 创建列定义
     */
    private MetricMarketQueryResponse.ColumnDef createColumnDef(
            String code, String name, String dataType, int width, boolean sortable, boolean filterable) {

        MetricMarketQueryResponse.ColumnDef column = new MetricMarketQueryResponse.ColumnDef();
        column.setCode(code);
        column.setName(name);
        column.setDataType(dataType);
        column.setWidth(width);
        column.setSortable(sortable);
        column.setFilterable(filterable);
        return column;
    }

    /**
     * 指标下钻分析（新增方法）
     */
    @Override
    public MetricDrillDownResponse drillDown(MetricDrillDownRequest request) {
        long startTime = System.currentTimeMillis();

        logger.info("Executing drill-down query for metric: {}", request.getMetricCode());

        MetricDrillDownResponse response = new MetricDrillDownResponse();

        try {
            // 1. 获取当前下钻层级
            String currentDimension = getCurrentDimension(request);
            Integer currentLevel = request.getCurrentLevel() != null ? request.getCurrentLevel() : 0;

            // 2. 构建SQL
            String sql = buildDrillDownSql(request, currentDimension);

            // 3. 执行查询
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql);

            // 4. 转换结果
            List<MetricDrillDownResponse.DrillDownDataRow> records = convertToDrillDownRows(rows, request);

            // 5. 构建层级信息
            MetricDrillDownResponse.DrillDownLevelInfo levelInfo = buildLevelInfo(request, currentLevel, currentDimension);

            // 6. 检测下一级维度
            List<MetricDrillDownResponse.NextLevelDimension> nextLevels = detectNextLevels(request, currentLevel);

            // 7. 计算聚合统计
            MetricDrillDownResponse.AggregationStatistics statistics = calculateStatistics(records);

            response.setRecords(records);
            response.setLevelInfo(levelInfo);
            response.setNextLevels(nextLevels);
            response.setStatistics(statistics);

            logger.info("Drill-down query completed, returned {} records", records.size());

        } catch (Exception e) {
            logger.error("Drill-down query failed", e);
            response.setRecords(new ArrayList<>());
            response.setLevelInfo(new MetricDrillDownResponse.DrillDownLevelInfo());
            response.setNextLevels(new ArrayList<>());
            response.setStatistics(new MetricDrillDownResponse.AggregationStatistics());
        }

        return response;
    }

    /**
     * 获取当前下钻维度
     */
    private String getCurrentDimension(MetricDrillDownRequest request) {
        List<String> drillPath = request.getDrillPath();
        if (drillPath == null || drillPath.isEmpty()) {
            return "data_date"; // 默认按日期下钻
        }

        Integer currentLevel = request.getCurrentLevel() != null ? request.getCurrentLevel() : 0;
        if (currentLevel < drillPath.size()) {
            return drillPath.get(currentLevel);
        }

        return drillPath.get(drillPath.size() - 1);
    }

    /**
     * 构建下钻SQL
     */
    private String buildDrillDownSql(MetricDrillDownRequest request, String currentDimension) {
        StringBuilder sql = new StringBuilder();

        // SELECT子句
        sql.append("SELECT\n");
        sql.append("  JSON_UNQUOTE(JSON_EXTRACT(m.dimension_values, '$.").append(currentDimension).append("')) AS dimension_value,\n");
        sql.append("  ").append(request.getAggregationType()).append("(m.metric_value) AS metric_value,\n");
        sql.append("  COUNT(*) AS record_count\n");

        // FROM子句
        sql.append("FROM metric_calc_result m\n");

        // WHERE子句
        List<String> conditions = new ArrayList<>();
        conditions.add("m.metric_code = '" + request.getMetricCode() + "'");

        // 时间范围
        if (StringUtils.hasText(request.getStartDate())) {
            conditions.add("m.data_date >= '" + request.getStartDate() + "'");
        }
        if (StringUtils.hasText(request.getEndDate())) {
            conditions.add("m.data_date <= '" + request.getEndDate() + "'");
        }

        // 父级过滤条件
        if (request.getParentFilters() != null && !request.getParentFilters().isEmpty()) {
            for (Map.Entry<String, Object> entry : request.getParentFilters().entrySet()) {
                String key = entry.getKey();
                Object value = entry.getValue();
                if (value instanceof String) {
                    conditions.add("JSON_UNQUOTE(JSON_EXTRACT(m.dimension_values, '$." + key + "')) = '" + value + "'");
                } else {
                    conditions.add("JSON_UNQUOTE(JSON_EXTRACT(m.dimension_values, '$." + key + "')) = " + value);
                }
            }
        }

        if (!conditions.isEmpty()) {
            sql.append("WHERE ").append(String.join("\n  AND ", conditions)).append("\n");
        }

        // GROUP BY子句
        sql.append("GROUP BY dimension_value\n");

        // ORDER BY子句
        String orderDirection = StringUtils.hasText(request.getOrderDirection()) ?
                request.getOrderDirection() : "DESC";
        sql.append("ORDER BY metric_value ").append(orderDirection);

        // LIMIT
        sql.append("\nLIMIT ").append(request.getLimit());

        return sql.toString();
    }

    /**
     * 转换为下钻数据行
     */
    private List<MetricDrillDownResponse.DrillDownDataRow> convertToDrillDownRows(
            List<Map<String, Object>> rows, MetricDrillDownRequest request) {

        // 计算总值用于占比计算
        Double totalValue = rows.stream()
                .mapToDouble(row -> {
                    Object value = row.get("metric_value");
                    if (value instanceof Number) {
                        return ((Number) value).doubleValue();
                    }
                    return 0.0;
                })
                .sum();

        return rows.stream().map(row -> {
            MetricDrillDownResponse.DrillDownDataRow dataRow = new MetricDrillDownResponse.DrillDownDataRow();

            // 维度值
            Map<String, Object> dimensionValues = new HashMap<>();
            dimensionValues.put("dimension_value", row.get("dimension_value"));
            dataRow.setDimensionValues(dimensionValues);

            // 指标值
            Object metricValue = row.get("metric_value");
            if (metricValue instanceof Number) {
                dataRow.setMetricValue(((Number) metricValue).doubleValue());
            } else {
                dataRow.setMetricValue(0.0);
            }

            // 占比
            if (totalValue > 0) {
                dataRow.setPercentage(dataRow.getMetricValue() / totalValue * 100);
            } else {
                dataRow.setPercentage(0.0);
            }

            // 子项数量
            Object recordCount = row.get("record_count");
            if (recordCount instanceof Number) {
                dataRow.setChildCount(((Number) recordCount).intValue());
            } else {
                dataRow.setChildCount(0);
            }

            // 是否有子级
            dataRow.setHasChildren(dataRow.getChildCount() > 0);

            return dataRow;
        }).collect(Collectors.toList());
    }

    /**
     * 构建层级信息
     */
    private MetricDrillDownResponse.DrillDownLevelInfo buildLevelInfo(
            MetricDrillDownRequest request, Integer currentLevel, String currentDimension) {

        MetricDrillDownResponse.DrillDownLevelInfo levelInfo = new MetricDrillDownResponse.DrillDownLevelInfo();
        levelInfo.setCurrentLevel(currentLevel);
        levelInfo.setCurrentLevelName(currentDimension);
        levelInfo.setLevelPath(request.getDrillPath());
        levelInfo.setTotalLevels(request.getDrillPath() != null ? request.getDrillPath().size() : 1);

        // 可以继续下钻的条件：当前层级小于总层级数
        boolean canDrillDown = request.getDrillPath() != null &&
                !request.getDrillPath().isEmpty() &&
                currentLevel < request.getDrillPath().size() - 1;
        levelInfo.setCanDrillDown(canDrillDown);

        return levelInfo;
    }

    /**
     * 检测下一级维度
     */
    private List<MetricDrillDownResponse.NextLevelDimension> detectNextLevels(
            MetricDrillDownRequest request, Integer currentLevel) {

        List<MetricDrillDownResponse.NextLevelDimension> nextLevels = new ArrayList<>();

        if (request.getDrillPath() != null && currentLevel + 1 < request.getDrillPath().size()) {
            String nextDimension = request.getDrillPath().get(currentLevel + 1);

            MetricDrillDownResponse.NextLevelDimension next = new MetricDrillDownResponse.NextLevelDimension();
            next.setDimensionCode(nextDimension);
            next.setDimensionName(nextDimension);
            next.setItemCount(0); // TODO: 实际查询子项数量

            nextLevels.add(next);
        }

        return nextLevels;
    }

    /**
     * 计算聚合统计
     */
    private MetricDrillDownResponse.AggregationStatistics calculateStatistics(
            List<MetricDrillDownResponse.DrillDownDataRow> records) {

        MetricDrillDownResponse.AggregationStatistics stats = new MetricDrillDownResponse.AggregationStatistics();

        if (records.isEmpty()) {
            stats.setTotalValue(0.0);
            stats.setAvgValue(0.0);
            stats.setMaxValue(0.0);
            stats.setMinValue(0.0);
            stats.setRecordCount(0L);
            return stats;
        }

        // Java 8 兼容的统计计算
        double total = 0.0;
        double max = Double.MIN_VALUE;
        double min = Double.MAX_VALUE;

        for (MetricDrillDownResponse.DrillDownDataRow row : records) {
            double value = row.getMetricValue();
            total += value;
            if (value > max) max = value;
            if (value < min) min = value;
        }

        stats.setTotalValue(total);
        stats.setAvgValue(total / records.size());
        stats.setMaxValue(max);
        stats.setMinValue(min);
        stats.setRecordCount((long) records.size());

        return stats;
    }

    /**
     * 多指标报表生成（实现）
     */
    @Override
    public MetricReportResponse generateReport(MetricReportRequest request) {
        MetricReportResponse response = new MetricReportResponse();
        response.setReportType(request.getReportType());
        response.setRowDimensions(request.getRowDimensions());
        response.setColumnDimensions(request.getColumnDimensions());
        response.setCurrent(request.getCurrentPage());
        response.setSize(request.getPageSize());

        try {
            // TODO: 实现报表生成逻辑
            logger.warn("Report generation not fully implemented yet");
            response.setRecords(new ArrayList<>());
            response.setTotal(0L);
            response.setColumns(new ArrayList<>());
            response.setMetrics(new ArrayList<>());

        } catch (Exception e) {
            logger.error("Failed to generate report", e);
            throw new RuntimeException("生成报表失败: " + e.getMessage(), e);
        }

        return response;
    }
}
