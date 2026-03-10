package com.gdgp.metric.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gdgp.metric.dto.dimension.*;
import com.gdgp.metric.entity.DimensionRelation;
import com.gdgp.metric.entity.DimFieldDef;
import com.gdgp.metric.service.DimensionRelationService;
import com.gdgp.metric.service.DimensionSpineService;
import com.gdgp.metric.service.DimFieldDefService;
import com.gdgp.metric.service.FieldMappingCacheService;
import com.gdgp.metric.util.QueryBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 维度脊柱生成服务实现
 *
 * 核心逻辑：
 * 1. 从 dim_rel 配置表读取关联关系
 * 2. 按 join_order 排序
 * 3. 验证时间维度必须存在
 * 4. 构建CROSS JOIN SQL
 * 5. 支持过滤条件（WHERE子句）
 * 6. 执行预览SQL获取数据
 * 7. 使用EXPLAIN获取执行计划
 */
@Service
public class DimensionSpineServiceImpl implements DimensionSpineService {

    private static final Logger logger = LoggerFactory.getLogger(DimensionSpineServiceImpl.class);

    @Autowired
    private DimensionRelationService dimensionRelationService;

    @Autowired
    private DimFieldDefService dimFieldDefService;

    @Autowired
    private FieldMappingCacheService fieldMappingCacheService;

    @Autowired(required = false)
    private JdbcTemplate jdbcTemplate;

    @Override
    public String generateSpineSql(List<String> dimensionCodes, Map<String, Object> filters) {
        if (dimensionCodes == null || dimensionCodes.isEmpty()) {
            throw new IllegalArgumentException("维度编码列表不能为空");
        }

        // 1. 加载维度字段定义
        List<DimFieldDef> fieldDefs = loadDimensionFields(dimensionCodes);

        // 2. 按表分组
        Map<String, List<DimFieldDef>> tableGroupMap = fieldDefs.stream()
                .collect(Collectors.groupingBy(DimFieldDef::getTableCode));

        // 3. 加载维度关联关系
        List<DimensionRelation> relations = loadDimensionRelations(new ArrayList<>(tableGroupMap.keySet()));

        // 4. 验证时间维度存在
        validateDateDimension(fieldDefs);

        // 5. 构建SQL
        return buildSpineSql(fieldDefs, relations, filters);
    }

    @Override
    public DimensionSpinePreviewResponse generateSpineSqlWithPreview(
            List<String> dimensionCodes,
            Map<String, Object> filters,
            int previewRows) {

        long startTime = System.currentTimeMillis();

        // 生成SQL
        String sql = generateSpineSql(dimensionCodes, filters);

        DimensionSpinePreviewResponse response = new DimensionSpinePreviewResponse();
        response.setSql(sql);

        // 执行预览
        try {
            Map<String, Object> previewResult = executeSqlInternal(sql, previewRows);
            response.setData((List<Map<String, Object>>) previewResult.get("data"));
            response.setColumns((List<String>) previewResult.get("columns"));
            response.setTotal((Long) previewResult.get("total"));
            response.setExecutionTime(System.currentTimeMillis() - startTime);
        } catch (Exception e) {
            logger.warn("SQL预览执行失败: {}", e.getMessage());
            response.setData(new ArrayList<>());
            response.setColumns(new ArrayList<>());
            response.setTotal(0L);
        }

        return response;
    }

    @Override
    public SqlValidationResponse validateSql(String sql) {
        SqlValidationResponse response = new SqlValidationResponse();

        if (!StringUtils.hasText(sql)) {
            response.setValid(false);
            response.setMessage("SQL不能为空");
            response.setErrors(Arrays.asList("SQL不能为空"));
            return response;
        }

        List<String> errors = new ArrayList<>();
        List<String> warnings = new ArrayList<>();

        // 基本语法检查
        String upperSql = sql.toUpperCase().trim();

        // 检查是否以SELECT开头
        if (!upperSql.startsWith("SELECT")) {
            errors.add("SQL必须以SELECT开头");
        }

        // 检查是否有FROM子句
        if (!upperSql.contains(" FROM ")) {
            errors.add("SQL缺少FROM子句");
        }

        // 检查常见错误
        if (upperSql.contains("SELECT *")) {
            warnings.add("不建议使用SELECT *，请明确列出所需字段");
        }

        if (upperSql.contains("CROSS JOIN") && upperSql.split("CROSS JOIN").length > 5) {
            warnings.add("多个CROSS JOIN可能导致性能问题，请检查是否必要");
        }

        if (sql.contains(";")) {
            warnings.add("SQL中包含分号，可能存在注入风险");
        }

        response.setValid(errors.isEmpty());
        response.setMessage(errors.isEmpty() ? "SQL语法检查通过" : "SQL语法检查失败");
        response.setErrors(errors.isEmpty() ? null : errors);
        response.setWarnings(warnings.isEmpty() ? null : warnings);

        return response;
    }

    @Override
    public String generateSpineSqlFromConfig(Long configId) {
        // TODO: 实现从metric_dimension配置表生成SQL
        // 需要注入 MetricDimensionService 并读取配置
        throw new UnsupportedOperationException("暂未实现");
    }

    @Override
    public String formatSql(String sql, int indentSpaces) {
        if (!StringUtils.hasText(sql)) {
            return "";
        }

        String indent = " ".repeat(Math.max(0, indentSpaces));

        // 简单SQL格式化
        return sql
                .replaceAll("\\s+", " ")  // 压缩空白
                .replaceAll("\\s*,\\s*", ",\\n" + indent)  // 列分隔
                .replaceAll("\\bSELECT\\b", "\\nSELECT\\n" + indent)
                .replaceAll("\\bFROM\\b", "\\nFROM\\n" + indent)
                .replaceAll("\\bWHERE\\b", "\\nWHERE\\n" + indent)
                .replaceAll("\\bAND\\b", "\\n" + indent + "AND ")
                .replaceAll("\\bOR\\b", "\\n" + indent + "OR ")
                .replaceAll("\\bJOIN\\b", "\\n" + indent + "JOIN ")
                .replaceAll("\\bLEFT JOIN\\b", "\\n" + indent + "LEFT JOIN ")
                .replaceAll("\\bRIGHT JOIN\\b", "\\n" + indent + "RIGHT JOIN ")
                .replaceAll("\\bINNER JOIN\\b", "\\n" + indent + "INNER JOIN ")
                .replaceAll("\\bCROSS JOIN\\b", "\\n" + indent + "CROSS JOIN ")
                .replaceAll("\\bGROUP BY\\b", "\\nGROUP BY\\n" + indent)
                .replaceAll("\\bORDER BY\\b", "\\nORDER BY\\n" + indent)
                .replaceAll("\\bLIMIT\\b", "\\nLIMIT ")
                .replaceAll("\\(\\s*", "(\\n" + indent)
                .replaceAll("\\s*\\)", "\\n)")
                .trim();
    }

    @Override
    public DimensionSpinePreviewResponse executeSqlPreview(String sql, int limit) {
        long startTime = System.currentTimeMillis();

        DimensionSpinePreviewResponse response = new DimensionSpinePreviewResponse();
        response.setSql(sql);

        try {
            Map<String, Object> previewResult = executeSqlInternal(sql, limit);
            response.setData((List<Map<String, Object>>) previewResult.get("data"));
            response.setColumns((List<String>) previewResult.get("columns"));
            response.setTotal((Long) previewResult.get("total"));
            response.setExecutionTime(System.currentTimeMillis() - startTime);
        } catch (Exception e) {
            logger.error("SQL执行失败", e);
            response.setData(new ArrayList<>());
            response.setColumns(new ArrayList<>());
            response.setTotal(0L);
        }

        return response;
    }

    @Override
    public String explainSql(String sql) {
        if (jdbcTemplate == null) {
            return "JdbcTemplate未配置，无法执行EXPLAIN";
        }

        try {
            String explainSql = "EXPLAIN " + sql;
            List<Map<String, Object>> result = jdbcTemplate.queryForList(explainSql);

            StringBuilder sb = new StringBuilder();
            sb.append("+----+-------------+-------+------+---------------+\n");
            sb.append("| id | select_type | table | type | possible_keys |\n");
            sb.append("+----+-------------+-------+------+---------------+\n");

            for (Map<String, Object> row : result) {
                sb.append("| ").append(row.getOrDefault("id", ""))
                        .append(" | ").append(row.getOrDefault("select_type", ""))
                        .append(" | ").append(row.getOrDefault("table", ""))
                        .append(" | ").append(row.getOrDefault("type", ""))
                        .append(" | ").append(row.getOrDefault("possible_keys", ""))
                        .append(" |\n");
            }

            sb.append("+----+-------------+-------+------+---------------+");
            return sb.toString();
        } catch (Exception e) {
            logger.error("EXPLAIN执行失败", e);
            return "EXPLAIN执行失败: " + e.getMessage();
        }
    }

    // ==================== 私有方法 ====================

    /**
     * 加载维度字段定义
     */
    private List<DimFieldDef> loadDimensionFields(List<String> dimensionCodes) {
        List<DimFieldDef> fields = new ArrayList<>();

        for (String fieldCode : dimensionCodes) {
            // 从缓存或数据库获取字段定义（使用QueryBuilder简化代码：5行 → 4行）
            LambdaQueryWrapper<DimFieldDef> wrapper = QueryBuilder.<DimFieldDef>of()
                    .eq(DimFieldDef::getFieldCode, fieldCode)
                    .eq(DimFieldDef::getIsDeleted, 0)
                    .last("LIMIT 1")  // 添加LIMIT以处理多个表有相同字段编码的情况
                    .build();

            List<DimFieldDef> fieldList = dimFieldDefService.list(wrapper);
            if (fieldList.isEmpty()) {
                throw new IllegalArgumentException("未找到维度字段定义: " + fieldCode);
            }
            DimFieldDef field = fieldList.get(0);
            fields.add(field);
        }

        return fields;
    }

    /**
     * 加载维度关联关系
     */
    private List<DimensionRelation> loadDimensionRelations(List<String> tableCodes) {
        // 使用QueryBuilder简化代码：5行 → 4行
        LambdaQueryWrapper<DimensionRelation> wrapper = QueryBuilder.<DimensionRelation>of()
                .in(DimensionRelation::getDimTableCode, tableCodes)
                .eq(DimensionRelation::getIsDeleted, 0)
                .orderByAsc(DimensionRelation::getJoinOrder)
                .build();

        return dimensionRelationService.list(wrapper);
    }

    /**
     * 验证时间维度存在
     */
    private void validateDateDimension(List<DimFieldDef> fieldDefs) {
        boolean hasDateDim = fieldDefs.stream()
                .anyMatch(f -> f.getFieldCode().toLowerCase().contains("date") ||
                               f.getFieldCode().toLowerCase().contains("time"));

        if (!hasDateDim) {
            throw new IllegalArgumentException("维度脊柱必须包含时间维度（如data_date）");
        }
    }

    /**
     * 构建维度脊柱SQL
     */
    private String buildSpineSql(
            List<DimFieldDef> fieldDefs,
            List<DimensionRelation> relations,
            Map<String, Object> filters) {

        // 按表分组
        Map<String, List<DimFieldDef>> tableGroupMap = fieldDefs.stream()
                .collect(Collectors.groupingBy(DimFieldDef::getTableCode));

        List<String> tableCodes = new ArrayList<>(tableGroupMap.keySet());
        List<String> selectFields = new ArrayList<>();

        // 不再需要外层SELECT，直接构建CROSS JOIN，每表都用子查询
        StringBuilder sql = new StringBuilder();

        // 构建CROSS JOIN查询
        for (int i = 0; i < tableCodes.size(); i++) {
            String tableCode = tableCodes.get(i);
            List<DimFieldDef> fields = tableGroupMap.get(tableCode);

            if (i == 0) {
                // 第一个表
                sql.append("SELECT ");
                List<String> columnList = new ArrayList<>();
                for (DimFieldDef field : fields) {
                    String columnName = fieldMappingCacheService.getColumnName(tableCode, field.getFieldCode());
                    columnList.add(String.format("%s AS %s", columnName, field.getFieldCode()));
                }
                sql.append(String.join(", ", columnList));
                sql.append(" FROM ").append(tableCode).append("\n");
            } else {
                // 后续表使用CROSS JOIN子查询
                sql.append("CROSS JOIN (\n");
                sql.append("  SELECT ");
                List<String> columnList = new ArrayList<>();
                for (DimFieldDef field : fields) {
                    String columnName = fieldMappingCacheService.getColumnName(tableCode, field.getFieldCode());
                    columnList.add(String.format("%s AS %s", columnName, field.getFieldCode()));
                }
                sql.append(String.join(", ", columnList));
                sql.append(" FROM ").append(tableCode).append("\n");
                sql.append(") ").append(tableCode).append("\n");
            }
        }

        // 构建WHERE子句（过滤条件）
        if (filters != null && !filters.isEmpty()) {
            List<String> conditions = new ArrayList<>();
            for (Map.Entry<String, Object> entry : filters.entrySet()) {
                String fieldCode = entry.getKey();
                Object value = entry.getValue();

                // 找到对应的表和列
                DimFieldDef field = fieldDefs.stream()
                        .filter(f -> f.getFieldCode().equals(fieldCode))
                        .findFirst()
                        .orElse(null);

                if (field != null) {
                    String columnName = fieldMappingCacheService.getColumnName(field.getTableCode(), fieldCode);
                    if (value instanceof String) {
                        conditions.add(String.format("DIM.%s.%s = '%s'",
                                field.getTableCode(), columnName, value));
                    } else {
                        conditions.add(String.format("DIM.%s.%s = %s",
                                field.getTableCode(), columnName, value));
                    }
                }
            }

            if (!conditions.isEmpty()) {
                sql.append("\nWHERE\n  ").append(String.join("\n  AND ", conditions));
            }
        }

        return sql.toString();
    }

    /**
     * 内部方法：执行SQL
     */
    private Map<String, Object> executeSqlInternal(String sql, int limit) {
        if (jdbcTemplate == null) {
            throw new IllegalStateException("JdbcTemplate未配置");
        }

        // 添加LIMIT
        String limitedSql = sql;
        if (!sql.toUpperCase().contains("LIMIT")) {
            limitedSql = sql + " LIMIT " + limit;
        }

        List<Map<String, Object>> data = jdbcTemplate.queryForList(limitedSql);

        // 获取列名
        Set<String> columns = new LinkedHashSet<>();
        if (!data.isEmpty()) {
            columns.addAll(data.get(0).keySet());
        }

        Map<String, Object> result = new HashMap<>();
        result.put("data", data);
        result.put("columns", new ArrayList<>(columns));
        result.put("total", (long) data.size());

        return result;
    }
}
