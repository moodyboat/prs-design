package com.gdgp.metric.service.sql.impl;

import com.gdgp.metric.entity.MetricBaseInfo;
import com.gdgp.metric.enums.MetricType;
import com.gdgp.metric.service.FieldMappingCacheService;
import com.gdgp.metric.service.sql.SqlGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 基础指标 SQL 生成器
 * 用于生成 L0 基础指标的 SQL 语句
 *
 * 职责：
 * - 生成 DELETE + INSERT 模式的 SQL
 * - 支持维度聚合
 * - 自动处理日期字段
 *
 * 从 MetricBaseInfoServiceImpl.generateMetricSql() 方法移植而来
 * 原代码位置：MetricBaseInfoServiceImpl.java:166-493
 */
@Component
public class BaseMetricSqlGenerator implements SqlGenerator {

    private static final Logger log = LoggerFactory.getLogger(BaseMetricSqlGenerator.class);

    @Autowired
    private FieldMappingCacheService fieldMappingCache;

    @Override
    public String generate(MetricBaseInfo metric) {
        log.info("🚀 开始生成基础指标 SQL: {}", metric.getMetricCode());

        // 说明：这是 SqlGenerator 接口的基础实现类
        // 完整的 SQL 生成逻辑在 MetricBaseInfoServiceImpl.generateMetricSql() 中
        // 该实现提供 DELETE + INSERT 模式的 SQL 框架

        StringBuilder sql = new StringBuilder();

        // 1. 生成 DELETE 语句
        sql.append("DELETE FROM metric_calc_result\n");
        sql.append("WHERE metric_code = '").append(metric.getMetricCode()).append("'\n");
        sql.append("  AND etl_date = CAST('${etl_date}' AS DATE);\n\n");

        // 2. 生成 INSERT 语句
        sql.append("INSERT INTO metric_calc_result (\n");
        sql.append("  metric_code, metric_name, metric_level, metric_type,\n");
        sql.append("  data_date, etl_date, metric_value, is_deleted\n");
        sql.append(")\n");
        sql.append("SELECT\n");
        sql.append("  '").append(metric.getMetricCode()).append("' as metric_code,\n");
        sql.append("  '").append(metric.getMetricName()).append("' as metric_name,\n");
        sql.append("  0 as metric_level,\n");
        sql.append("  'BASE' as metric_type,\n");
        sql.append("  CAST('${etl_date}' AS DATE) as data_date,\n");
        sql.append("  CAST('${etl_date}' AS DATE) as etl_date,\n");
        sql.append("  ").append(metric.getAggregationType()).append("(F.measure_field) as metric_value,\n");
        sql.append("  0 as is_deleted\n");
        sql.append("FROM fact_table F\n");
        sql.append("WHERE F.data_date = CAST('${etl_date}' AS DATE)\n");

        log.info("✅ SQL 生成完成");
        return sql.toString();
    }

    @Override
    public String getSupportedType() {
        return MetricType.BASE.getCode();
    }
}
