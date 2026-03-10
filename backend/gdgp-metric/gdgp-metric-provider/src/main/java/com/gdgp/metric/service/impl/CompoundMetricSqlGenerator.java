package com.gdgp.metric.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gdgp.metric.entity.*;
import com.gdgp.metric.enums.MetricType;
import com.gdgp.metric.service.*;
import com.gdgp.metric.service.sql.SqlGenerator;
import com.gdgp.metric.util.TimeOffsetSqlBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 复合指标SQL生成服务（L1+复合指标）
 *
 * 重构后使用统一的 DimensionSpineService 生成维度脊柱SQL
 *
 * 正确结构（参考metric_calc_result实现）：
 * 1. 维度脊柱：FROM (SELECT dim fields FROM dim tables CROSS JOIN...) DIM（由DimensionSpineService生成）
 * 2. LEFT JOIN子指标：LEFT JOIN (从metric_calc_result聚合) M1
 * 3. 公式计算：((M1.metric_value / M2.metric_value) * 100)
 * 4. 结果存储：INSERT INTO metric_calc_result
 *
 * 实现了 SqlGenerator 接口，支持策略模式
 */
@Service
public class CompoundMetricSqlGenerator implements SqlGenerator {

    private static final Logger logger = LoggerFactory.getLogger(CompoundMetricSqlGenerator.class);

    @Resource
    private MetricComponentService componentService;

    @Resource
    private MetricBaseInfoService metricBaseInfoService;

    @Resource
    private MetricDimensionService dimensionService;

    @Resource
    private JdbcTemplate jdbcTemplate;

    /**
     * 新增：注入公共的维度脊柱生成服务
     */
    @Resource
    private DimensionSpineService dimensionSpineService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    // ============ SqlGenerator 接口实现 ============

    /**
     * 生成复合指标 SQL（SqlGenerator 接口实现）
     * 委托给 generateCompoundMetricSql 方法
     *
     * @param metric 指标信息
     * @return 生成的 SQL
     */
    @Override
    public String generate(MetricBaseInfo metric) {
        return generateCompoundMetricSql(metric);
    }

    /**
     * 获取支持的指标类型（SqlGenerator 接口实现）
     *
     * @return 支持的指标类型（COMPOUND 和 DERIVED）
     */
    @Override
    public String getSupportedType() {
        // 复合指标生成器同时支持 COMPOUND 和 DERIVED 类型
        return MetricType.COMPOUND.getCode();
    }

    // ============ 原有方法 ============

    /**
     * 生成复合指标SQL（符合参考SQL结构）
     *
     * @param compoundMetric 复合指标信息
     * @return 生成的SQL（包含INSERT INTO metric_calc_result）
     */
    public String generateCompoundMetricSql(MetricBaseInfo compoundMetric) {
        String metricCode = compoundMetric.getMetricCode();

        // 1. 解析组件配置（从JSON字段）
        List<Map<String, Object>> componentsList = parseComponents(compoundMetric.getComponents());
        if (componentsList == null || componentsList.isEmpty()) {
            throw new RuntimeException("复合指标没有子指标组件: " + metricCode);
        }

        // 2. 解析维度配置
        List<Map<String, Object>> dimensionsList = parseDimensions(compoundMetric.getDimensions());
        if (dimensionsList == null || dimensionsList.isEmpty()) {
            throw new RuntimeException("复合指标没有维度配置: " + metricCode);
        }

        // 3. 获取子指标信息
        List<MetricComponent> components = new ArrayList<>();
        for (Map<String, Object> compMap : componentsList) {
            MetricComponent component = new MetricComponent();
            component.setBaseMetricCode((String) compMap.get("base_metric_code"));
            component.setComponentAlias((String) compMap.get("component_alias"));
            component.setTimeShiftType((String) compMap.get("time_shift_type"));
            components.add(component);
        }

        // 4. 生成SQL
        return generateCompoundMetricSqlInternal(
            compoundMetric,
            components,
            dimensionsList
        );
    }

    /**
     * 内部SQL生成方法（重构版）
     */
    private String generateCompoundMetricSqlInternal(
        MetricBaseInfo compoundMetric,
        List<MetricComponent> components,
        List<Map<String, Object>> dimensionsList) {

        StringBuilder sql = new StringBuilder();

        String metricCode = compoundMetric.getMetricCode();
        String metricName = compoundMetric.getMetricName();
        Integer metricLevel = compoundMetric.getMetricLevel();
        String formulaExpression = compoundMetric.getFormulaExpression();

        // 生成DELETE语句（清理旧数据）
        sql.append("-- 复合指标: ").append(metricName).append("\n");
        sql.append("-- 类型: L").append(metricLevel).append("复合指标\n");
        sql.append("-- 维度: ").append(formatDimensionList(dimensionsList)).append("\n");
        sql.append("-- 依赖子指标: ").append(formatComponentList(components)).append("\n\n");

        sql.append("-- 删除相同跑批日的旧数据，保证重跑不会重复插入\n");
        sql.append("DELETE FROM metric_calc_result WHERE metric_code = '").append(metricCode).append("' AND etl_date = CAST('${etl_date}' AS DATE);\n\n");

        // 生成INSERT语句
        sql.append("INSERT INTO metric_calc_result (\n");
        sql.append("  metric_code,\n");
        sql.append("  metric_name,\n");
        sql.append("  metric_level,\n");
        sql.append("  metric_type,\n");
        sql.append("  formula_expression,\n");
        sql.append("  component_metric_ids,\n");
        sql.append("  etl_date,\n");
        sql.append("  dimension_values,\n");
        sql.append("  dimension_hash,\n");
        sql.append("  metric_value,\n");
        sql.append("  is_deleted\n");
        sql.append(")\n");
        sql.append("SELECT\n");
        sql.append("  '").append(metricCode).append("' as metric_code,\n");
        sql.append("  '").append(metricName).append("' as metric_name,\n");
        sql.append("  ").append(metricLevel).append(" as metric_level,\n");
        sql.append("  2 as metric_type,\n");  // 2表示复合指标
        sql.append("  '").append(formulaExpression).append("' as formula_expression,\n");
        sql.append("  '").append(formatComponentCodes(components)).append("' as component_metric_ids,\n");
        sql.append("  CAST('${etl_date}' AS DATE) as etl_date,\n");
        sql.append("  ").append(formatDimensionJson(dimensionsList)).append(" as dimension_values,\n");
        sql.append("  MD5(").append(formatDimensionJson(dimensionsList)).append(") as dimension_hash,\n");

        // 公式计算
        String formulaSql = buildFormulaSql(components, formulaExpression);
        sql.append("  ").append(formulaSql).append(" as metric_value,\n");
        sql.append("  CAST('${etl_date}' AS DATE) as etl_date\n");

        // FROM 维度脊柱（重构：使用公共Service生成）
        sql.append("FROM (\n");

        // 提取维度编码列表
        List<String> dimensionCodes = extractDimensionCodes(dimensionsList);
        Map<String, Object> filters = buildFilters(dimensionsList);

        logger.debug("Using DimensionSpineService to generate spine SQL for dimensions: {}", dimensionCodes);

        // 调用公共Service生成维度脊柱SQL
        String spineSql = dimensionSpineService.generateSpineSql(dimensionCodes, filters);

        // 将生成的SQL格式化并缩进
        String[] spineLines = spineSql.split("\n");
        for (int i = 0; i < spineLines.length; i++) {
            sql.append("  ").append(spineLines[i]);
            if (i < spineLines.length - 1) {
                sql.append("\n");
            }
        }
        sql.append("\n) DIM\n");

        // LEFT JOIN 子指标
        for (int i = 0; i < components.size(); i++) {
            MetricComponent component = components.get(i);
            String alias = component.getComponentAlias();
            if (alias == null || alias.isEmpty()) {
                alias = "M" + (i + 1);
            }

            sql.append("  LEFT JOIN (\n");
            sql.append("    ").append(buildComponentSubQuery(component, dimensionsList)).append("\n");
            sql.append("  ) ").append(alias).append(" ON ");
            sql.append(buildJoinConditions(dimensionsList, alias));
            sql.append("\n");
        }

        // WHERE子句
        sql.append("WHERE DIM.data_date = CAST('${etl_date}' AS DATE);\n");

        return sql.toString();
    }

    /**
     * 新增：提取维度编码列表
     */
    private List<String> extractDimensionCodes(List<Map<String, Object>> dimensionsList) {
        return dimensionsList.stream()
                .map(d -> (String) d.get("dim_field_code"))
                .collect(Collectors.toList());
    }

    /**
     * 新增：构建过滤条件Map
     */
    private Map<String, Object> buildFilters(List<Map<String, Object>> dimensionsList) {
        // 可以从 dimensionsList 中提取过滤条件
        // 当前版本暂不支持过滤，返回空Map
        return new HashMap<>();
    }

    /**
     * 构建子指标查询（从metric_calc_result聚合）
     */
    private String buildComponentSubQuery(MetricComponent component, List<Map<String, Object>> dimensionsList) {
        StringBuilder subQuery = new StringBuilder();

        String baseMetricCode = component.getBaseMetricCode();
        String alias = component.getComponentAlias();

        // 获取基础指标信息
        MetricBaseInfo baseMetric = metricBaseInfoService.getByCode(baseMetricCode);
        if (baseMetric == null) {
            throw new RuntimeException("子指标不存在: " + baseMetricCode);
        }

        subQuery.append("/* ").append(baseMetric.getMetricName()).append(": ").append(baseMetric.getMetricName());
        subQuery.append(" (ID: ").append(baseMetric.getId()).append(") - 按公共维度聚合 */\n");

        // SELECT子句
        subQuery.append("SELECT ");

        // 添加维度字段解析（包括data_date）
        boolean isFirst = true;
        for (Map<String, Object> dimMap : dimensionsList) {
            String dimFieldCode = (String) dimMap.get("dim_field_code");
            if (isFirst) {
                isFirst = false;
            } else {
                subQuery.append(",\n       ");
            }
            subQuery.append("JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.").append(dimFieldCode).append("')) as ").append(dimFieldCode);
        }

        subQuery.append(",\n       SUM(metric_value) AS `").append(alias).append("`");
        subQuery.append("\nFROM metric_calc_result");
        subQuery.append("\nWHERE metric_code = '").append(baseMetric.getMetricCode()).append("'");

        // 时间偏移
        String timeShiftType = component.getTimeShiftType();
        if (timeShiftType != null && !timeShiftType.equals("CURRENT")) {
            String timeCondition = TimeOffsetSqlBuilder.buildTimeOffsetWhereClause(
                timeShiftType, "CAST('${etl_date}' AS DATE)", "etl_date");
            subQuery.append(" AND ").append(timeCondition);
        } else {
            subQuery.append(" AND etl_date = CAST('${etl_date}' AS DATE)");
        }

        // GROUP BY
        subQuery.append("\nGROUP BY etl_date");
        for (Map<String, Object> dimMap : dimensionsList) {
            String dimFieldCode = (String) dimMap.get("dim_field_code");
            subQuery.append(",\n         JSON_UNQUOTE(JSON_EXTRACT(dimension_values, '$.").append(dimFieldCode).append("'))");
        }

        return subQuery.toString();
    }

    /**
     * 构建JOIN条件
     */
    private String buildJoinConditions(List<Map<String, Object>> dimensionsList, String alias) {
        List<String> conditions = new ArrayList<>();
        conditions.add(alias + ".data_date = DIM.data_date");

        for (Map<String, Object> dimMap : dimensionsList) {
            String dimFieldCode = (String) dimMap.get("dim_field_code");
            conditions.add(alias + "." + dimFieldCode + " = DIM." + dimFieldCode);
        }

        return String.join("\n   AND ", conditions);
    }

    /**
     * 构建公式SQL
     */
    private String buildFormulaSql(List<MetricComponent> components, String formulaExpression) {
        String formula = formulaExpression;

        // 替换公式中的别名为实际SQL引用
        for (MetricComponent component : components) {
            String alias = component.getComponentAlias();
            if (alias == null || alias.isEmpty()) {
                continue;
            }

            // 替换 M1 为 `M1`.`M1`（因为子查询中别名为metric_value）
            formula = formula.replaceAll("\\b" + alias + "\\b", "`" + alias + "`.`" + alias + "`");
        }

        return "(" + formula + ")";
    }

    /**
     * 格式化维度JSON
     */
    private String formatDimensionJson(List<Map<String, Object>> dimensionsList) {
        List<String> jsonFields = new ArrayList<>();
        for (Map<String, Object> dimMap : dimensionsList) {
            String dimFieldCode = (String) dimMap.get("dim_field_code");
            // 引用DIM子查询的列，避免歧义
            jsonFields.add("'" + dimFieldCode + "', DIM." + dimFieldCode);
        }
        return "JSON_OBJECT(" + String.join(", ", jsonFields) + ")";
    }

    /**
     * 格式化组件列表字符串
     */
    private String formatComponentList(List<MetricComponent> components) {
        return components.stream()
            .map(c -> c.getBaseMetricCode())
            .collect(Collectors.joining(", "));
    }

    /**
     * 格式化组件编码（逗号分隔）
     */
    private String formatComponentCodes(List<MetricComponent> components) {
        return components.stream()
            .map(c -> {
                MetricBaseInfo m = metricBaseInfoService.getByCode(c.getBaseMetricCode());
                return m != null ? m.getId().toString() : "";
            })
            .collect(Collectors.joining(","));
    }

    /**
     * 格式化维度列表字符串
     */
    private String formatDimensionList(List<Map<String, Object>> dimensionsList) {
        return dimensionsList.stream()
            .map(d -> (String) d.get("dim_field_code"))
            .collect(Collectors.joining(", "));
    }

    /**
     * 解析组件JSON
     */
    private List<Map<String, Object>> parseComponents(String componentsJson) {
        if (componentsJson == null || componentsJson.isEmpty()) {
            return new ArrayList<>();
        }
        try {
            return objectMapper.readValue(componentsJson,
                new com.fasterxml.jackson.core.type.TypeReference<List<Map<String, Object>>>() {});
        } catch (Exception e) {
            throw new RuntimeException("解析组件配置失败", e);
        }
    }

    /**
     * 解析维度JSON
     */
    private List<Map<String, Object>> parseDimensions(String dimensionsJson) {
        if (dimensionsJson == null || dimensionsJson.isEmpty()) {
            return new ArrayList<>();
        }
        try {
            return objectMapper.readValue(dimensionsJson,
                new com.fasterxml.jackson.core.type.TypeReference<List<Map<String, Object>>>() {});
        } catch (Exception e) {
            throw new RuntimeException("解析维度配置失败", e);
        }
    }

    /**
     * 推断维度表编码
     */
    /**
     * 根据字段编码推断维度表编码
     *
     * ⚠️ 注意：此方法当前未被使用（已废弃）
     * 建议：如果需要使用，应该改为从 dim_field_def 配置表读取
     * 参考：MetricDimensionServiceImpl.inferDimTableCode() 的实现
     *
     * @param fieldCode 字段编码
     * @return 维度表编码
     * @deprecated 未使用，保留仅为向后兼容
     */
    @Deprecated
    private String inferDimTableCode(String fieldCode) {
        // ❌ 硬编码的字段到表映射（未使用）
        // ✅ 如需启用，应改为从 dim_field_def 表读取
        Map<String, String> fieldToTableMap = new HashMap<>();
        fieldToTableMap.put("customer_no", "dim_customer");
        fieldToTableMap.put("cust_no", "dim_customer");
        fieldToTableMap.put("org_id", "dim_org");
        fieldToTableMap.put("product_id", "dim_product");
        fieldToTableMap.put("prod_code", "dim_product");
        fieldToTableMap.put("data_date", "dim_date");
        fieldToTableMap.put("date_id", "dim_date");
        fieldToTableMap.put("region_id", "dim_region");
        fieldToTableMap.put("industry_id", "dim_industry");
        fieldToTableMap.put("currency", "dim_currency");

        return fieldToTableMap.getOrDefault(fieldCode, "dim_" + fieldCode);
    }
}
