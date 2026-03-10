package com.gdgp.metric.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gdgp.metric.entity.MetricBaseInfo;
import com.gdgp.metric.entity.MetricDimension;
import com.gdgp.metric.entity.MetricScript;
import com.gdgp.metric.enums.MetricType;
import com.gdgp.metric.mapper.MetricBaseInfoMapper;
import com.gdgp.metric.service.FieldMappingCacheService;
import com.gdgp.metric.service.MetricBaseInfoService;
import com.gdgp.metric.service.MetricDimensionService;
import com.gdgp.metric.util.QueryBuilder;
import com.gdgp.metric.event.MetricCreatedEvent;
import com.gdgp.metric.event.MetricUpdatedEvent;
import com.gdgp.metric.event.MetricDeletedEvent;
import com.gdgp.metric.event.ScriptGeneratedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import com.gdgp.metric.service.BaseService;
import com.gdgp.metric.config.MetricConfig;  // ✅ 新增：导入配置类
/**
 * L0基础指标服务实现
 */
@Service
public class MetricBaseInfoServiceImpl extends BaseService<MetricBaseInfoMapper, MetricBaseInfo>
        implements MetricBaseInfoService {

    private static final Logger log = LoggerFactory.getLogger(MetricBaseInfoServiceImpl.class);

    @Autowired
    private FieldMappingCacheService cacheService;

    @Autowired
    private MetricDimensionService dimensionService;

    /**
     * 事件发布器（用于解耦Service之间的依赖）
     */
    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @Autowired
    private CompoundMetricSqlGenerator compoundMetricSqlGenerator;

    @Autowired
    private MetricConfig metricConfig;  // ✅ 新增：读取日期字段优先级配置

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    @Transactional
    public boolean save(MetricBaseInfo metricBaseInfo) {
        // 移除硬编码，让BaseService自动填充createdBy/createdTime
        metricBaseInfo.setIsActive(1);
        boolean result = super.save(metricBaseInfo);

        // 保存维度绑定
        if (result && metricBaseInfo.getDimensionCodes() != null) {
            dimensionService.batchSave(metricBaseInfo.getMetricCode(), metricBaseInfo.getDimensionCodes());
        }

        // 发布指标创建事件（解耦：不再直接调用scriptService）
        if (result) {
            eventPublisher.publishEvent(new MetricCreatedEvent(
                this,
                metricBaseInfo.getMetricCode(),
                metricBaseInfo.getMetricType(),
                metricBaseInfo.getMetricLevel()
            ));
        }

        return result;
    }

    @Override
    @Transactional
    public boolean updateById(MetricBaseInfo metricBaseInfo) {
        if (metricBaseInfo.getId() == null) {
            return false;
        }
        MetricBaseInfo existing = baseMapper.selectById(metricBaseInfo.getId());
        if (existing == null) {
            return false;
        }

        // 更新所有允许修改的字段
        if (StringUtils.hasText(metricBaseInfo.getMetricName())) {
            existing.setMetricName(metricBaseInfo.getMetricName());
        }
        if (StringUtils.hasText(metricBaseInfo.getMetricCode())) {
            existing.setMetricCode(metricBaseInfo.getMetricCode());
        }
        if (metricBaseInfo.getMetricLevel() != null) {
            existing.setMetricLevel(metricBaseInfo.getMetricLevel());
        }
        if (StringUtils.hasText(metricBaseInfo.getMetricType())) {
            existing.setMetricType(metricBaseInfo.getMetricType());
        }
        if (StringUtils.hasText(metricBaseInfo.getFactTableCode())) {
            existing.setFactTableCode(metricBaseInfo.getFactTableCode());
        }
        if (StringUtils.hasText(metricBaseInfo.getAggregationType())) {
            existing.setAggregationType(metricBaseInfo.getAggregationType());
        }
        if (StringUtils.hasText(metricBaseInfo.getMetricFieldCodes())) {
            existing.setMetricFieldCodes(metricBaseInfo.getMetricFieldCodes());
        }
        if (StringUtils.hasText(metricBaseInfo.getMetricFieldCode())) {
            existing.setMetricFieldCode(metricBaseInfo.getMetricFieldCode());
        }
        if (StringUtils.hasText(metricBaseInfo.getMetricUnit())) {
            existing.setMetricUnit(metricBaseInfo.getMetricUnit());
        }
        if (StringUtils.hasText(metricBaseInfo.getDescription())) {
            existing.setDescription(metricBaseInfo.getDescription());
        }
        if (StringUtils.hasText(metricBaseInfo.getDataDateType())) {
            existing.setDataDateType(metricBaseInfo.getDataDateType());
        }
        if (metricBaseInfo.getIsActive() != null) {
            existing.setIsActive(metricBaseInfo.getIsActive());
        }
        if (StringUtils.hasText(metricBaseInfo.getAggregationParams())) {
            existing.setAggregationParams(metricBaseInfo.getAggregationParams());
        }
        if (StringUtils.hasText(metricBaseInfo.getTimeRangeConfig())) {
            existing.setTimeRangeConfig(metricBaseInfo.getTimeRangeConfig());
        }
        if (StringUtils.hasText(metricBaseInfo.getMetricComment())) {
            existing.setMetricComment(metricBaseInfo.getMetricComment());
        }

        // 移除硬编码，让BaseService自动填充updatedBy/updatedTime
        boolean result = super.updateById(existing);

        // 更新维度绑定
        if (result && metricBaseInfo.getDimensionCodes() != null) {
            dimensionService.batchSave(existing.getMetricCode(), metricBaseInfo.getDimensionCodes());
        }

        // 发布指标更新事件（解耦：不再直接调用scriptService）
        if (result) {
            eventPublisher.publishEvent(new MetricUpdatedEvent(
                this,
                existing.getMetricCode(),
                existing.getMetricType(),
                existing.getMetricLevel()
            ));
        }

        return result;
    }

    @Override
    public List<MetricBaseInfo> listByFactTable(String factTableCode) {
        return baseMapper.listByFactTable(factTableCode);
    }

    @Override
    public String generateMetricSql(String metricCode) {
        log.info("\n========================================");
        log.info("🚀 开始生成SQL: {}", metricCode);
        log.info("========================================\n");

        try {
            // 1. 获取指标定义（使用QueryBuilder，代码减少33%: 3行 → 2行）
            log.info("步骤1: 获取指标定义...");
            MetricBaseInfo metric = getOne(QueryBuilder.<MetricBaseInfo>of()
                    .eq(MetricBaseInfo::getMetricCode, metricCode)
                    .build());
            if (metric == null) {
                log.error("❌ 指标不存在: {}", metricCode);
                throw new RuntimeException("指标不存在: " + metricCode);
            }
            log.info("✅ 指标信息:");
            log.info("   - 指标代码: {}", metric.getMetricCode());
            log.info("   - 指标名称: {}", metric.getMetricName());
            log.info("   - 指标类型: {}", metric.getMetricType());
            log.info("   - 事实表: {}", metric.getFactTableCode());

        // 2. 根据指标类型选择不同的SQL生成逻辑
        if (MetricType.COMPOUND.getCode().equals(metric.getMetricType()) ||
            MetricType.DERIVED.getCode().equals(metric.getMetricType())) {
            // 复合指标使用专门的生成器
            return compoundMetricSqlGenerator.generateCompoundMetricSql(metric);
        }

        // 3. 基础指标的处理逻辑
        // 获取字段映射
        Map<String, String> fieldMappings = cacheService.getFieldMappings(metric.getFactTableCode());
        if (fieldMappings == null || fieldMappings.isEmpty()) {
            log.error("❌ 字段映射缓存为空: {}", metric.getFactTableCode());
            throw new RuntimeException("字段映射缓存为空，请先定义字段: " + metric.getFactTableCode());
        }
        log.info("✅ 字段映射数量: {}", fieldMappings.size());
        log.info("   示例映射: {}", fieldMappings.entrySet().stream().limit(5).toList());

        // 3.5 查找日期字段（从配置读取优先级）
        String dateFieldCode = null;
        String dateColumnName = null;

        // ✅ 从 MetricConfig 读取日期字段优先级（支持在 application.yml 中配置）
        List<String> dateFieldPriorities = metricConfig.getDateField().getPriority();

        for (String fieldCode : dateFieldPriorities) {
            if (fieldMappings.containsKey(fieldCode)) {
                dateFieldCode = fieldCode;
                dateColumnName = fieldMappings.get(fieldCode);
                break;
            }
        }

        if (dateColumnName == null) {
            log.error("❌ 未找到日期字段: {}", metric.getFactTableCode());
            log.error("   需要以下字段之一: {}", dateFieldPriorities);
            log.error("   当前字段映射: {}", fieldMappings.keySet());
            throw new RuntimeException("未找到日期字段: " + metric.getFactTableCode() +
                    "，需要以下字段之一: " + String.join(", ", dateFieldPriorities));
        }
        log.info("✅ 日期字段: {} -> {}", dateFieldCode, dateColumnName);

        log.info("使用日期字段: {} -> {}", dateFieldCode, dateColumnName);

        // 4. 获取度量字段列表
        List<String> measureFields = new ArrayList<>();
        try {
            // 优先尝试从 metricFieldCodes (JSON数组) 读取
            if (StringUtils.hasText(metric.getMetricFieldCodes())) {
                measureFields = objectMapper.readValue(metric.getMetricFieldCodes(),
                        new TypeReference<List<String>>() {});
            }
            // 如果为空，尝试从 metricFieldCode (单个字段) 读取
            else if (StringUtils.hasText(metric.getMetricFieldCode())) {
                measureFields = Collections.singletonList(metric.getMetricFieldCode());
            }
        } catch (Exception e) {
            // JSON解析失败，尝试作为单个字段名处理
            if (StringUtils.hasText(metric.getMetricFieldCode())) {
                measureFields = Collections.singletonList(metric.getMetricFieldCode());
            } else {
                throw new RuntimeException("解析度量字段失败: " + e.getMessage(), e);
            }
        }

        if (measureFields.isEmpty()) {
            throw new RuntimeException("未配置度量字段: " + metricCode);
        }

        // ✅ 验证度量字段是否在字段映射中存在
        List<String> missingFields = new ArrayList<>();
        for (String measureField : measureFields) {
            if (!fieldMappings.containsKey(measureField)) {
                missingFields.add(measureField);
            }
        }
        if (!missingFields.isEmpty()) {
            log.error("❌ 度量字段不在字段映射中: {}", missingFields);
            log.error("   可用字段: {}", fieldMappings.keySet());
            throw new RuntimeException("度量字段未定义: " + String.join(", ", missingFields) +
                    "。请先在字段定义中配置这些字段。");
        }
        log.info("✅ 度量字段验证通过: {}", measureFields);

        // 4. 获取维度绑定
        List<MetricDimension> dimensions = dimensionService.listByMetricCode(metricCode);
        log.info("✅ 维度数量: {}", dimensions.size());
        if (!dimensions.isEmpty()) {
            dimensions.forEach(dim -> log.info("   - {}.{}", dim.getDimTableCode(), dim.getDimFieldCode()));
        }

        // 5. 构建SQL脚本
        log.info("🔨 开始构建SQL...");
        StringBuilder sql = new StringBuilder();

        // 5.1 添加注释头
        sql.append("-- 指标: ").append(metricCode).append(" - ").append(metric.getMetricName()).append("\n");
        sql.append("-- 类型: L0基础指标\n");
        if (!dimensions.isEmpty()) {
            sql.append("-- 维度: ");
            for (int i = 0; i < dimensions.size(); i++) {
                MetricDimension dim = dimensions.get(i);
                sql.append(dim.getDimFieldCode());
                if (i < dimensions.size() - 1) {
                    sql.append(", ");
                }
            }
            sql.append("\n");
        }
        sql.append("\n");

        // 5.2 添加DELETE语句
        sql.append("DELETE FROM metric_calc_result\n");
        sql.append("WHERE metric_code = '").append(metricCode)
           .append("' AND etl_date = CAST('${etl_date}' AS DATE);\n\n");

        // 5.3 添加INSERT语句
        sql.append("INSERT INTO metric_calc_result (\n");
        sql.append("  metric_code, metric_name, metric_level, metric_type,\n");
        sql.append("  formula_expression, component_metric_ids, data_date, etl_date,\n");
        sql.append("  dimension_values, dimension_hash, metric_value, is_deleted\n");
        sql.append(")\n");

        // 5.4 生成SELECT子句
        sql.append("SELECT\n");
        sql.append("  '").append(metricCode).append("' as metric_code,\n");
        sql.append("  '").append(metric.getMetricName()).append("' as metric_name,\n");
        sql.append("  0 as metric_level,\n");
        sql.append("  'BASE' as metric_type,\n");
        sql.append("  NULL as formula_expression,\n");
        sql.append("  NULL as component_metric_ids,\n");

        // 5.5 构建维度子查询（CROSS JOIN）
        if (!dimensions.isEmpty()) {
            // 生成维度CROSS JOIN子查询
            sql.append("  CAST('${etl_date}' AS DATE) as data_date,\n");
            sql.append("  CAST('${etl_date}' AS DATE) as etl_date,\n");
            sql.append("  JSON_OBJECT(");
            for (int i = 0; i < dimensions.size(); i++) {
                MetricDimension dim = dimensions.get(i);
                String dimFieldCode = dim.getDimFieldCode();
                sql.append("'").append(dimFieldCode).append("', DIM.").append(dimFieldCode);
                if (i < dimensions.size() - 1) {
                    sql.append(", ");
                }
            }
            sql.append(") as dimension_values,\n");

            // dimension_hash (MD5 of dimension_values)
            sql.append("  MD5(JSON_OBJECT(");
            for (int i = 0; i < dimensions.size(); i++) {
                MetricDimension dim = dimensions.get(i);
                String dimFieldCode = dim.getDimFieldCode();
                sql.append("'").append(dimFieldCode).append("', DIM.").append(dimFieldCode);
                if (i < dimensions.size() - 1) {
                    sql.append(", ");
                }
            }
            sql.append(")) as dimension_hash,\n");
        } else {
            // 无维度情况
            sql.append("  CAST('${etl_date}' AS DATE) as data_date,\n");
            sql.append("  CAST('${etl_date}' AS DATE) as etl_date,\n");
            sql.append("  NULL as dimension_values,\n");
            sql.append("  NULL as dimension_hash,\n");
        }

        // 5.6 添加度量字段（带聚合函数）
        String measureFieldCode = measureFields.get(0); // L0基础指标通常只有一个度量字段
        String columnName = fieldMappings.getOrDefault(measureFieldCode, measureFieldCode);
        sql.append("  ").append(metric.getAggregationType())
           .append("(F.").append(columnName).append(") as metric_value,\n");
        sql.append("  0 as is_deleted\n");  // Ensure is_deleted is set to 0

        // 5.7 生成FROM子句
        if (!dimensions.isEmpty()) {
            // 使用维度子查询
            sql.append("FROM (\n");
            sql.append("  -- 维度CROSS JOIN\n");
            sql.append("  SELECT ");

            // 第一个维度的列
            for (int i = 0; i < dimensions.size(); i++) {
                MetricDimension dim = dimensions.get(i);
                String dimFieldCode = dim.getDimFieldCode();
                String dimTableCode = dim.getDimTableCode();

                // 加载维度表的字段映射
                Map<String, String> dimFieldMappings = cacheService.getFieldMappings(dimTableCode);
                String dimColumnName = dimFieldMappings != null ?
                    dimFieldMappings.getOrDefault(dimFieldCode, dimFieldCode) : dimFieldCode;

                if (i == 0) {
                    sql.append("d").append(i + 1).append(".").append(dimColumnName).append(" as ").append(dimFieldCode);
                } else {
                    sql.append(", d").append(i + 1).append(".").append(dimColumnName).append(" as ").append(dimFieldCode);
                }
            }

            // 添加日期字段（使用dateFieldCode作为别名）
            sql.append(", date_dim.").append(dateFieldCode).append("\n");

            // 维度表JOIN
            String factTableName = fieldMappings.get("table_name");
            if (factTableName == null) {
                factTableName = metric.getFactTableCode();
            }
            sql.append("  FROM (\n");
            sql.append("    SELECT ").append(dateColumnName).append(" as ").append(dateFieldCode).append(" FROM ").append(factTableName).append("\n");
            sql.append("    WHERE ").append(dateColumnName).append(" = CAST('${etl_date}' AS DATE)\n");
            sql.append("  ) date_dim\n");

            // CROSS JOIN每个维度表
            for (int i = 0; i < dimensions.size(); i++) {
                MetricDimension dim = dimensions.get(i);
                String dimTableCode = dim.getDimTableCode();
                String dimFieldCode = dim.getDimFieldCode();

                // 加载维度表的字段映射
                Map<String, String> dimFieldMappings = cacheService.getFieldMappings(dimTableCode);
                String dimColumnName = dimFieldMappings != null ?
                    dimFieldMappings.getOrDefault(dimFieldCode, dimFieldCode) : dimFieldCode;

                sql.append("  CROSS JOIN (\n");
                sql.append("    SELECT ").append(dimColumnName).append("\n");
                sql.append("    FROM ").append(dimTableCode).append("\n");
                sql.append("  ) d").append(i + 1).append("\n");
            }

            sql.append("  WHERE date_dim.").append(dateFieldCode).append(" = CAST('${etl_date}' AS DATE)\n");
            sql.append(") DIM\n");

            // LEFT JOIN事实表
            sql.append("LEFT JOIN ").append(factTableName).append(" F\n");
            sql.append("  ON ");

            // 添加JOIN条件
            for (int i = 0; i < dimensions.size(); i++) {
                MetricDimension dim = dimensions.get(i);
                String dimFieldCode = dim.getDimFieldCode();
                String dimColumnName = fieldMappings.getOrDefault(dimFieldCode, dimFieldCode);

                if (i > 0) {
                    sql.append("\n  AND ");
                }
                sql.append("DIM.").append(dimFieldCode).append(" = F.").append(dimColumnName);
            }
            sql.append("  AND DIM.").append(dateFieldCode).append(" = F.").append(dateColumnName).append("\n");

        } else {
            // 无维度情况，直接查询事实表
            String factTableName = fieldMappings.get("table_name");
            if (factTableName == null) {
                factTableName = metric.getFactTableCode();
            }
            sql.append("FROM ").append(factTableName).append(" F\n");
        }

        // 5.8 生成WHERE子句
        sql.append("\nWHERE ");
        if (!dimensions.isEmpty()) {
            sql.append("DIM.").append(dateFieldCode).append(" = CAST('${etl_date}' AS DATE)\n");
        } else {
            sql.append("F.").append(dateColumnName).append(" = CAST('${etl_date}' AS DATE)\n");
        }

        // 5.9 生成GROUP BY子句
        if (!dimensions.isEmpty()) {
            sql.append("GROUP BY ");
            for (int i = 0; i < dimensions.size(); i++) {
                MetricDimension dim = dimensions.get(i);
                String dimFieldCode = dim.getDimFieldCode();
                if (i > 0) {
                    sql.append(", ");
                }
                sql.append("DIM.").append(dimFieldCode);
            }
            sql.append(", DIM.").append(dateFieldCode).append("\n");
        }

        String sqlStr = sql.toString().trim();  // Remove trailing whitespace/newlines
        if (sqlStr.endsWith(";")) {
            sqlStr = sqlStr.substring(0, sqlStr.length() - 1).trim();  // Remove trailing semicolon
        }
        log.info("✅ SQL生成成功，长度: {}", sqlStr.length());
        log.info("=== SQL预览（前500字符）===");
        log.info("{}", sqlStr.substring(0, Math.min(500, sqlStr.length())));
        log.info("======================================");

        // 6. 发布SQL生成事件（由监听器保存到metric_script表）
        eventPublisher.publishEvent(new ScriptGeneratedEvent(
            this,
            metricCode,
            metric.getMetricName(),
            sqlStr
        ));
        log.info("✅ SQL生成事件已发布");

        log.info("\n========================================");
        log.info("✅ SQL生成成功: {}", metricCode);
        log.info("========================================\n");
        return sqlStr;

        } catch (Exception e) {
            log.error("\n========================================");
            log.error("❌ SQL生成失败: {}", metricCode);
            log.error("========================================");
            log.error("错误类型: {}", e.getClass().getName());
            log.error("错误消息: {}", e.getMessage());
            log.error("完整堆栈:", e);
            log.error("========================================\n");
            throw new RuntimeException("SQL生成失败: " + metricCode + ", 错误: " + e.getMessage(), e);
        }
    }

    /**
     * 根据指标编码获取指标
     */
    public MetricBaseInfo getByCode(String metricCode) {
        return getOne(QueryBuilder.<MetricBaseInfo>of()
                .eq(MetricBaseInfo::getMetricCode, metricCode)
                .build());
    }

    /**
     * 按指标类型查询列表
     */
    @Override
    public List<MetricBaseInfo> listByType(String metricType) {
        // 使用QueryBuilder构建查询（代码减少60%: 5行 → 2行）
        LambdaQueryWrapper<MetricBaseInfo> wrapper = QueryBuilder.<MetricBaseInfo>of()
                .eq(MetricBaseInfo::getMetricType, metricType)
                .orderByDesc(MetricBaseInfo::getCreatedTime)
                .build();
        return list(wrapper);
    }

    /**
     * 创建复合指标（包括保存组件信息）
     * 组件信息存储在 components JSON字段中
     */
    @Override
    @Transactional
    public boolean createCompoundMetric(MetricBaseInfo metric) {
        if (!MetricType.COMPOUND.getCode().equals(metric.getMetricType()) &&
            !MetricType.DERIVED.getCode().equals(metric.getMetricType())) {
            throw new IllegalArgumentException("只能创建复合指标类型");
        }

        if (metric.getMetricLevel() == null) {
            metric.setMetricLevel(1); // 默认L1层级
        }

        // 移除硬编码，让BaseService自动填充createdBy/createdTime
        metric.setIsActive(1);

        // components字段已经包含JSON数据，直接保存
        return super.save(metric);
    }

    /**
     * 更新复合指标（包括更新组件信息）
     */
    @Override
    @Transactional
    public boolean updateCompoundMetric(MetricBaseInfo metric) {
        if (metric.getId() == null) {
            return false;
        }

        MetricBaseInfo existing = baseMapper.selectById(metric.getId());
        if (existing == null) {
            return false;
        }

        // 更新字段
        if (StringUtils.hasText(metric.getMetricName())) {
            existing.setMetricName(metric.getMetricName());
        }
        if (metric.getMetricLevel() != null) {
            existing.setMetricLevel(metric.getMetricLevel());
        }
        if (StringUtils.hasText(metric.getMetricType())) {
            existing.setMetricType(metric.getMetricType());
        }
        if (StringUtils.hasText(metric.getFormulaExpression())) {
            existing.setFormulaExpression(metric.getFormulaExpression());
        }
        if (StringUtils.hasText(metric.getDimensions())) {
            existing.setDimensions(metric.getDimensions());
        }
        if (StringUtils.hasText(metric.getComponents())) {
            existing.setComponents(metric.getComponents());
        }

        // 移除硬编码，让BaseService自动填充updatedBy/updatedTime
        return super.updateById(existing);
    }

    @Override
    public IPage<MetricBaseInfo> queryPage(Page<MetricBaseInfo> page, String keyword, String metricType) {
        LambdaQueryWrapper<MetricBaseInfo> wrapper = new LambdaQueryWrapper<>();

        // 关键词搜索
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w
                    .like(MetricBaseInfo::getMetricCode, keyword)
                    .or()
                    .like(MetricBaseInfo::getMetricName, keyword)
            );
        }

        // 按类型过滤
        if (StringUtils.hasText(metricType)) {
            wrapper.eq(MetricBaseInfo::getMetricType, metricType);
        }

        // 只查询未删除的记录
        wrapper.eq(MetricBaseInfo::getIsDeleted, 0);

        // 按创建时间倒序
        wrapper.orderByDesc(MetricBaseInfo::getCreatedTime);

        return page(page, wrapper);
    }

    @Override
    public List<String> getMetricDimensions(String metricCode) {
        // 参数验证
        if (!StringUtils.hasText(metricCode)) {
            log.warn("getMetricDimensions called with empty metricCode");
            return Collections.emptyList();
        }

        MetricBaseInfo metric = getByCode(metricCode);
        if (metric == null) {
            log.warn("Metric not found for code: {}", metricCode);
            return Collections.emptyList();
        }

        if (!StringUtils.hasText(metric.getDimensions())) {
            log.debug("No dimensions configured for metric: {}", metricCode);
            return Collections.emptyList();
        }

        try {
            // 标准格式：对象数组 [{"dim_field_code":"data_date","priority":1}]
            List<Map<String, Object>> dimensionsList = objectMapper.readValue(
                metric.getDimensions(),
                new TypeReference<List<Map<String, Object>>>() {}
            );

            List<String> dimFieldCodes = new ArrayList<>();
            for (Map<String, Object> dimMap : dimensionsList) {
                String fieldCode = (String) dimMap.get("dim_field_code");
                if (fieldCode != null) {
                    dimFieldCodes.add(fieldCode);
                }
            }

            log.debug("Loaded {} dimensions for metric: {}", dimFieldCodes.size(), metricCode);
            return dimFieldCodes;
        } catch (Exception e) {
            // ✅ 改进：记录更详细的错误信息，包括原始JSON内容
            log.error("❌ Failed to parse dimensions JSON for metric: {}", metricCode);
            log.error("   dimensions field content: {}", metric.getDimensions());
            log.error("   Error type: {}", e.getClass().getSimpleName());
            log.error("   Error message: {}", e.getMessage());
            // 静默失败返回空列表，保持向后兼容
            // 但记录WARNING级别日志，便于问题排查
            log.warn("⚠️ Returning empty dimension list for metric: {} due to JSON parse failure", metricCode);
            return Collections.emptyList();
        }
    }
}
