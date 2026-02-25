package com.gdgp.metric.service.impl;

import com.gdgp.metric.entity.*;
import com.gdgp.metric.service.*;
import com.gdgp.metric.util.CurrencyConversionSqlBuilder;
import com.gdgp.metric.util.TimeOffsetSqlBuilder;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 复合指标SQL生成服务
 * 专门处理复合指标（L1+）的SQL生成逻辑
 */
@Service
public class CompoundMetricSqlGenerator {

    @Resource
    private MetricComponentService componentService;

    @Resource
    private MetricBaseInfoService metricBaseInfoService;

    @Resource
    private MetricDimensionService dimensionService;

    @Resource
    private MetricScriptService scriptService;

    @Resource
    private FieldMappingCacheService cacheService;

    @Resource
    private JdbcTemplate jdbcTemplate;

    /**
     * 生成复合指标SQL
     *
     * @param compoundMetric 复合指标信息
     * @param formula 公式表达式（使用别名）
     * @return 生成的SQL
     */
    public String generateCompoundMetricSql(MetricBaseInfo compoundMetric, String formula) {
        String metricCode = compoundMetric.getMetricCode();

        // 1. 查询所有组件（使用已更新的MetricComponentService）
        List<MetricComponent> components = componentService.getByCompoundMetricCode(metricCode);

        if (components == null || components.isEmpty()) {
            throw new RuntimeException("复合指标没有子指标组件: " + metricCode);
        }

        // 2. 获取公共维度
        List<String> componentCodes = components.stream()
                .map(MetricComponent::getBaseMetricCode)
                .collect(Collectors.toList());

        List<MetricDimension> commonDimensions = dimensionService.listByMetricCode(metricCode);

        if (commonDimensions.isEmpty()) {
            // 如果没有维度，自动计算并保存
            dimensionService.calculateAndSaveCommonDimensions(metricCode, componentCodes);
            commonDimensions = dimensionService.listByMetricCode(metricCode);
        }

        // 3. 生成维度主表（Spine）
        String dimTableSql = generateDimensionSpine(commonDimensions);

        // 4. 为每个组件生成子查询
        Map<String, String> aliasToColumnMap = new HashMap<>();
        StringBuilder joinClauses = new StringBuilder();
        int componentIndex = 1;

        for (MetricComponent component : components) {
            String subQuery = generateComponentSubQuery(component, commonDimensions, componentIndex);
            String alias = component.getComponentAlias();
            if (alias == null || alias.isEmpty()) {
                alias = "M" + componentIndex;
            }

            joinClauses.append("\n").append(subQuery).append(" ").append(alias).append("\n");
            joinClauses.append("  ON ");

            // JOIN条件：维度字段匹配
            List<String> joinConditions = new ArrayList<>();
            for (MetricDimension dim : commonDimensions) {
                joinConditions.add(alias + "." + dim.getDimFieldCode() + " = DIM." + dim.getDimFieldCode());
            }
            joinClauses.append(String.join(" AND ", joinConditions));
            joinClauses.append("\n");

            // 记录别名到列名的映射
            aliasToColumnMap.put(alias, alias + ".metric_value");

            componentIndex++;
        }

        // 5. 生成最终的SELECT列表
        StringBuilder selectList = new StringBuilder();
        for (MetricDimension dim : commonDimensions) {
            selectList.append("DIM.").append(dim.getDimFieldCode()).append(",\n");
        }

        // 替换公式中的别名为实际列名
        String finalFormula = formula;
        for (Map.Entry<String, String> entry : aliasToColumnMap.entrySet()) {
            finalFormula = finalFormula.replace(entry.getKey(), entry.getValue());
        }
        selectList.append(finalFormula).append(" AS metric_value\n");

        // 6. 组装完整SQL
        StringBuilder finalSql = new StringBuilder();
        finalSql.append("SELECT\n");
        finalSql.append(selectList);
        finalSql.append("FROM (\n");
        finalSql.append(dimTableSql).append("\n");
        finalSql.append(") DIM\n");
        finalSql.append(joinClauses);

        String sqlStr = finalSql.toString();

        // 7. 保存SQL到metric_script表
        MetricScript script = new MetricScript();
        script.setScriptCode("SCRIPT_" + metricCode + "_" + System.currentTimeMillis());
        script.setScriptName("复合指标-" + compoundMetric.getMetricName());
        script.setMetricCode(metricCode);
        script.setScriptContent(sqlStr);
        script.setScriptType("AUTO_COMPOUND");
        script.setIsActive(1);
        script.setCreatedBy("system");
        script.setCreatedTime(java.time.LocalDateTime.now());
        script.setIsDeleted(0);
        scriptService.save(script);

        return sqlStr;
    }

    /**
     * 生成组件子查询
     */
    private String generateComponentSubQuery(MetricComponent component, List<MetricDimension> commonDimensions, int componentIndex) {
        String baseMetricCode = component.getBaseMetricCode();

        // 获取基础指标定义
        MetricBaseInfo baseMetric = metricBaseInfoService.getByCode(baseMetricCode);
        if (baseMetric == null) {
            throw new RuntimeException("子指标不存在: " + baseMetricCode);
        }

        // 如果基础指标也是复合指标，需要递归生成
        // 这里简化处理，假设所有基础指标都是L0

        // 生成子查询
        StringBuilder subQuery = new StringBuilder();
        subQuery.append("LEFT JOIN (");

        // 生成时间偏移条件
        String timeShiftType = component.getTimeShiftType();
        if (timeShiftType == null || timeShiftType.isEmpty()) {
            timeShiftType = "CURRENT_MONTH";
        }
        String timeCondition = TimeOffsetSqlBuilder.buildTimeOffsetWhereClause(
                timeShiftType,
                "'${etl_date}'",
                "etl_date"
        );

        // 如果需要币种折算
        boolean needsCurrencyConversion = component.getCurrencyConversion() != null &&
                                          "1".equals(component.getCurrencyConversion());

        if (needsCurrencyConversion) {
            subQuery.append("\n    /* 子指标: ").append(baseMetric.getMetricName()).append(" - 币种折算 */\n");
            // 这里需要更复杂的逻辑，暂时简化
            subQuery.append("    SELECT\n");
            for (MetricDimension dim : commonDimensions) {
                subQuery.append("      ").append(dim.getDimFieldCode()).append(",\n");
            }
            subQuery.append("      SUM(metric_value) AS metric_value\n");
            subQuery.append("    FROM metric_calc_result\n");
            subQuery.append("    WHERE metric_code = '").append(baseMetricCode).append("'\n");
            subQuery.append("      AND ").append(timeCondition).append("\n");
            subQuery.append("    GROUP BY ").append(commonDimensions.stream()
                    .map(MetricDimension::getDimFieldCode)
                    .collect(Collectors.joining(", "))).append("\n");
        } else {
            subQuery.append("\n    /* 子指标: ").append(baseMetric.getMetricName()).append(" */\n");
            subQuery.append("    SELECT\n");
            for (MetricDimension dim : commonDimensions) {
                subQuery.append("      ").append(dim.getDimFieldCode()).append(",\n");
            }
            subQuery.append("      SUM(metric_value) AS metric_value\n");
            subQuery.append("    FROM metric_calc_result\n");
            subQuery.append("    WHERE metric_code = '").append(baseMetricCode).append("'\n");
            subQuery.append("      AND ").append(timeCondition).append("\n");
            subQuery.append("    GROUP BY ").append(commonDimensions.stream()
                    .map(MetricDimension::getDimFieldCode)
                    .collect(Collectors.joining(", "))).append("\n");
        }

        subQuery.append("  )");

        return subQuery.toString();
    }

    /**
     * 生成维度主表（Spine）
     */
    private String generateDimensionSpine(List<MetricDimension> dimensions) {
        // 简化版本：生成一个包含所有维度组合的子查询
        // 实际应该从事实表中提取唯一的维度组合

        StringBuilder spine = new StringBuilder();
        spine.append("SELECT DISTINCT\n");
        for (int i = 0; i < dimensions.size(); i++) {
            MetricDimension dim = dimensions.get(i);
            spine.append("  ").append(dim.getDimFieldCode());
            if (i < dimensions.size() - 1) {
                spine.append(",");
            }
            spine.append("\n");
        }
        spine.append("FROM metric_calc_result\n");
        spine.append("WHERE etl_date = '${etl_date}'");

        return spine.toString();
    }
}
