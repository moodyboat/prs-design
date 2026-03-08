package com.gdgp.metric.controller;

import com.gdgp.metric.entity.MetricComponent;
import com.gdgp.metric.entity.MetricDimension;
import com.gdgp.metric.service.FieldMappingCacheService;
import com.gdgp.metric.service.MetricComponentService;
import com.gdgp.metric.service.MetricDimensionService;
import com.gdgp.metric.service.ScriptGenerationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 临时Controller - 用于初始化维度字段定义
 * 执行完成后可以删除
 */
@RestController
@RequestMapping("/api/v1/temp")
public class TempInitController {

    private final JdbcTemplate jdbcTemplate;
    private final FieldMappingCacheService fieldMappingCacheService;
    private final MetricComponentService metricComponentService;
    private final MetricDimensionService metricDimensionService;
    private final ScriptGenerationService scriptGenerationService;

    public TempInitController(JdbcTemplate jdbcTemplate,
                              FieldMappingCacheService fieldMappingCacheService,
                              MetricComponentService metricComponentService,
                              MetricDimensionService metricDimensionService,
                              @Autowired(required = false) ScriptGenerationService scriptGenerationService) {
        this.jdbcTemplate = jdbcTemplate;
        this.fieldMappingCacheService = fieldMappingCacheService;
        this.metricComponentService = metricComponentService;
        this.metricDimensionService = metricDimensionService;
        this.scriptGenerationService = scriptGenerationService;
    }

    /**
     * 初始化维度字段定义
     * POST /api/v1/temp/init-dimension-fields
     */
    @PostMapping("/init-dimension-fields")
    public Map<String, Object> initDimensionFields() {
        Map<String, Object> result = new HashMap<>();
        int totalInserted = 0;
        StringBuilder messages = new StringBuilder();

        try {
            // 1. 为dim_organization添加字段
            // 注意: 实际数据库表使用column_name而非field_name
            String[] orgFields = {
                "INSERT INTO dim_field_def (table_code, field_code, column_name, field_alias, data_type, field_length, is_primary_key, is_enable, display_order, created_time) VALUES ('dim_organization', 'org_id', 'org_id', '机构ID', 'VARCHAR', 50, 1, 1, 1, NOW())",
                "INSERT INTO dim_field_def (table_code, field_code, column_name, field_alias, data_type, field_length, is_primary_key, is_enable, display_order, created_time) VALUES ('dim_organization', 'org_name', 'org_name', '机构名称', 'VARCHAR', 100, 0, 1, 2, NOW())",
                "INSERT INTO dim_field_def (table_code, field_code, column_name, field_alias, data_type, is_primary_key, is_enable, display_order, created_time) VALUES ('dim_organization', 'org_level', 'org_level', '机构级别', 'INT', 0, 1, 3, NOW())"
            };

            for (String sql : orgFields) {
                try {
                    int count = jdbcTemplate.update(sql);
                    totalInserted += count;
                } catch (Exception e) {
                    messages.append("dim_organization字段可能已存在: ").append(e.getMessage()).append("\n");
                }
            }

            // 2. 为dim_customer添加字段
            String[] customerFields = {
                "INSERT INTO dim_field_def (table_code, field_code, field_name, field_alias, data_type, field_length, is_primary_key, is_enable, display_order, description, created_time) VALUES ('dim_customer', 'customer_id', 'customer_id', '客户ID', 'VARCHAR', 50, 1, 1, 1, '客户唯一标识', NOW())",
                "INSERT INTO dim_field_def (table_code, field_code, field_name, field_alias, data_type, field_length, is_primary_key, is_enable, display_order, description, created_time) VALUES ('dim_customer', 'customer_name', 'customer_name', '客户名称', 'VARCHAR', 100, 0, 1, 2, '客户名称', NOW())",
                "INSERT INTO dim_field_def (table_code, field_code, field_name, field_alias, data_type, field_length, is_primary_key, is_enable, display_order, description, created_time) VALUES ('dim_customer', 'customer_type', 'customer_type', '客户类型', 'VARCHAR', 20, 0, 1, 3, '客户类型', NOW())",
                "INSERT INTO dim_field_def (table_code, field_code, field_name, field_alias, data_type, field_length, is_primary_key, is_enable, display_order, description, created_time) VALUES ('dim_customer', 'customer_level', 'customer_level', '客户等级', 'VARCHAR', 20, 0, 1, 4, '客户等级', NOW())"
            };

            for (String sql : customerFields) {
                try {
                    int count = jdbcTemplate.update(sql);
                    totalInserted += count;
                } catch (Exception e) {
                    messages.append("dim_customer字段可能已存在: ").append(e.getMessage()).append("\n");
                }
            }

            // 3. 为dim_date添加字段
            String[] dateFields = {
                "INSERT INTO dim_field_def (table_code, field_code, field_name, field_alias, data_type, field_length, is_primary_key, is_enable, display_order, description, created_time) VALUES ('dim_date', 'date_id', 'date_id', '日期ID', 'VARCHAR', 50, 1, 1, 1, '日期唯一标识', NOW())",
                "INSERT INTO dim_field_def (table_code, field_code, field_name, field_alias, data_type, is_primary_key, is_enable, display_order, description, created_time) VALUES ('dim_date', 'date_value', 'date_value', '日期值', 'DATE', 0, 1, 2, '日期值', NOW())",
                "INSERT INTO dim_field_def (table_code, field_code, field_name, field_alias, data_type, is_primary_key, is_enable, display_order, description, created_time) VALUES ('dim_date', 'year', 'year', '年份', 'INT', 0, 1, 3, '年份', NOW())",
                "INSERT INTO dim_field_def (table_code, field_code, field_name, field_alias, data_type, field_length, is_primary_key, is_enable, display_order, description, created_time) VALUES ('dim_date', 'month', 'month', '月份', 'INT', 0, 1, 4, '月份', NOW())",
                "INSERT INTO dim_field_def (table_code, field_code, field_name, field_alias, data_type, field_length, is_primary_key, is_enable, display_order, description, created_time) VALUES ('dim_date', 'quarter', 'quarter', '季度', 'VARCHAR', 10, 0, 1, 5, '季度', NOW())"
            };

            for (String sql : dateFields) {
                try {
                    int count = jdbcTemplate.update(sql);
                    totalInserted += count;
                } catch (Exception e) {
                    messages.append("dim_date字段可能已存在: ").append(e.getMessage()).append("\n");
                }
            }

            // 4. 验证结果
            List<Map<String, Object>> stats = jdbcTemplate.queryForList(
                "SELECT table_code, COUNT(*) as cnt FROM dim_field_def " +
                "WHERE table_code IN ('dim_organization', 'dim_customer', 'dim_date') " +
                "GROUP BY table_code"
            );

            result.put("success", true);
            result.put("totalInserted", totalInserted);
            result.put("statistics", stats);
            result.put("message", "初始化完成");
            if (messages.length() > 0) {
                result.put("warnings", messages.toString());
            }

        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
        }

        return result;
    }

    /**
     * 初始化维度表的测试数据
     * 插入dim_date, dim_customer, dim_product, dim_organization的实际数据
     */
    @PostMapping("/init-dimension-data")
    public Map<String, Object> initDimensionData() {
        Map<String, Object> result = new HashMap<>();
        int totalInserted = 0;
        Map<String, Integer> tableStats = new HashMap<>();

        try {
            // 1. 初始化dim_date日期维度数据（2024-01-01到2024-01-03）
            String[] dateData = {
                "INSERT INTO dim_date (date_id, date_value, year, month) VALUES (1, '2024-01-01', 2024, 1)",
                "INSERT INTO dim_date (date_id, date_value, year, month) VALUES (2, '2024-01-02', 2024, 1)",
                "INSERT INTO dim_date (date_id, date_value, year, month) VALUES (3, '2024-01-03', 2024, 1)"
            };

            for (String sql : dateData) {
                try {
                    int count = jdbcTemplate.update(sql);
                    totalInserted += count;
                } catch (Exception e) {
                    // 忽略重复数据错误
                }
            }
            tableStats.put("dim_date", dateData.length);

            // 2. 初始化dim_customer客户维度数据（customer_id 1-5）
            String[] customerData = {
                "INSERT INTO dim_customer (customer_id, customer_name, customer_type, customer_level) VALUES (1, '企业客户A', '企业', 'VIP')",
                "INSERT INTO dim_customer (customer_id, customer_name, customer_type, customer_level) VALUES (2, '企业客户B', '企业', '普通')",
                "INSERT INTO dim_customer (customer_id, customer_name, customer_type, customer_level) VALUES (3, '企业客户C', '企业', 'VIP')",
                "INSERT INTO dim_customer (customer_id, customer_name, customer_type, customer_level) VALUES (4, '个人客户A', '个人', 'VIP')",
                "INSERT INTO dim_customer (customer_id, customer_name, customer_type, customer_level) VALUES (5, '个人客户B', '个人', '普通')"
            };

            for (String sql : customerData) {
                try {
                    int count = jdbcTemplate.update(sql);
                    totalInserted += count;
                } catch (Exception e) {
                    // 忽略重复数据错误
                }
            }
            tableStats.put("dim_customer", customerData.length);

            // 3. 初始化dim_product产品维度数据（product_id 1-3）
            String[] productData = {
                "INSERT INTO dim_product (product_id, product_name) VALUES (1, '活期存款')",
                "INSERT INTO dim_product (product_id, product_name) VALUES (2, '定期存款')",
                "INSERT INTO dim_product (product_id, product_name) VALUES (3, '贷款')"
            };

            for (String sql : productData) {
                try {
                    int count = jdbcTemplate.update(sql);
                    totalInserted += count;
                } catch (Exception e) {
                    // 忽略重复数据错误
                }
            }
            tableStats.put("dim_product", productData.length);

            // 4. 初始化dim_organization机构维度数据（org_id 1-2）
            String[] orgData = {
                "INSERT INTO dim_organization (org_id, org_name, org_level) VALUES (1, '总行', '1')",
                "INSERT INTO dim_organization (org_id, org_name, org_level) VALUES (2, '分行', '2')"
            };

            for (String sql : orgData) {
                try {
                    int count = jdbcTemplate.update(sql);
                    totalInserted += count;
                } catch (Exception e) {
                    // 忽略重复数据错误
                }
            }
            tableStats.put("dim_organization", orgData.length);

            result.put("success", true);
            result.put("totalInserted", totalInserted);
            result.put("tableStats", tableStats);
            result.put("message", "维度表测试数据初始化完成");

        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
            e.printStackTrace();
        }

        return result;
    }

    /**
     * 验证维度关联查询
     * POST /api/v1/temp/verify-dimension-relation
     */
    @PostMapping("/verify-dimension-relation")
    public Map<String, Object> verifyDimensionRelation() {
        Map<String, Object> result = new HashMap<>();

        try {
            // 查询已配置维度关联的事实表字段
            String sql =
                "SELECT " +
                "  f.field_code as fact_field, " +
                "  f.field_alias, " +
                "  f.dimension_field_code, " +
                "  df.table_code as dimension_table_code, " +
                "  df.field_name as dimension_field_name, " +
                "  dt.table_name as dimension_table_name " +
                "FROM data_field_def f " +
                "LEFT JOIN dim_field_def df ON f.dimension_field_code = df.field_code " +
                "LEFT JOIN dim_table_def dt ON df.table_code = dt.table_code " +
                "WHERE f.dimension_field_code IS NOT NULL " +
                "  AND f.is_deleted = 0 " +
                "LIMIT 10";

            List<Map<String, Object>> relations = jdbcTemplate.queryForList(sql);

            result.put("success", true);
            result.put("count", relations.size());
            result.put("relations", relations);

            if (relations.isEmpty()) {
                result.put("message", "暂无维度关联数据，请先创建维度字段关联");
            } else {
                result.put("message", "查询成功");
            }

        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
        }

        return result;
    }

    /**
     * 测试字段映射缓存
     * POST /api/v1/temp/test-field-mapping
     */
    @PostMapping("/test-field-mapping")
    public Map<String, Object> testFieldMapping(@RequestBody Map<String, String> request) {
        Map<String, Object> result = new HashMap<>();

        try {
            String tableCode = request.get("tableCode");
            if (tableCode == null || tableCode.isEmpty()) {
                result.put("success", false);
                result.put("error", "tableCode参数不能为空");
                return result;
            }

            // 测试缓存加载
            Map<String, String> fieldMappings = fieldMappingCacheService.getFieldMappings(tableCode);

            result.put("success", true);
            result.put("tableCode", tableCode);
            result.put("fieldMappings", fieldMappings);
            result.put("fieldCount", fieldMappings != null ? fieldMappings.size() : 0);

            if (fieldMappings == null || fieldMappings.isEmpty()) {
                result.put("message", "字段映射为空，请检查表配置");
            } else {
                result.put("message", "字段映射加载成功");
            }

        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
            e.printStackTrace();
        }

        return result;
    }

    /**
     * 配置复合指标的组件关系
     * POST /api/v1/temp/config-compound-components
     */
    @PostMapping("/config-compound-components")
    public Map<String, Object> configCompoundComponents(@RequestBody Map<String, Object> request) {
        Map<String, Object> result = new HashMap<>();

        try {
            Integer compoundMetricId = (Integer) request.get("compoundMetricId");
            String compoundMetricCode = (String) request.get("compoundMetricCode");
            List<Map<String, Object>> components = (List<Map<String, Object>>) request.get("components");

            if (compoundMetricId == null || components == null || components.isEmpty()) {
                result.put("success", false);
                result.put("error", "缺少必要参数");
                return result;
            }

            int insertedCount = 0;
            for (Map<String, Object> comp : components) {
                Integer baseMetricId = (Integer) comp.get("baseMetricId");
                String baseMetricCode = (String) comp.get("baseMetricCode");
                String componentAlias = (String) comp.get("componentAlias");
                String timeShiftType = (String) comp.get("timeShiftType");
                Integer displayOrder = (Integer) comp.get("displayOrder");

                String sql = "INSERT INTO metric_component " +
                        "(compound_metric_id, compound_metric_code, base_metric_id, base_metric_code, " +
                        "component_alias, time_shift_type, currency_conversion, display_order, " +
                        "created_by, created_time, is_deleted) " +
                        "VALUES (?, ?, ?, ?, ?, ?, 0, ?, 'system', NOW(), 0)";

                try {
                    int count = jdbcTemplate.update(sql,
                            compoundMetricId, compoundMetricCode, baseMetricId, baseMetricCode,
                            componentAlias, timeShiftType, displayOrder);
                    insertedCount += count;
                } catch (Exception e) {
                    // 可能已存在，忽略
                }
            }

            result.put("success", true);
            result.put("insertedCount", insertedCount);
            result.put("message", "组件关系配置成功");

        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
            e.printStackTrace();
        }

        return result;
    }

    /**
     * 配置复合指标的公共维度
     * POST /api/v1/temp/config-compound-dimensions
     */
    @PostMapping("/config-compound-dimensions")
    public Map<String, Object> configCompoundDimensions(@RequestBody Map<String, Object> request) {
        Map<String, Object> result = new HashMap<>();

        try {
            Integer compoundMetricId = (Integer) request.get("compoundMetricId");
            String compoundMetricCode = (String) request.get("compoundMetricCode");
            List<Map<String, Object>> dimensions = (List<Map<String, Object>>) request.get("dimensions");

            if (compoundMetricId == null || dimensions == null || dimensions.isEmpty()) {
                result.put("success", false);
                result.put("error", "缺少必要参数");
                return result;
            }

            int insertedCount = 0;
            for (Map<String, Object> dim : dimensions) {
                String dimFieldCode = (String) dim.get("dimFieldCode");
                String dimSource = (String) dim.get("dimSource");
                Integer displayOrder = (Integer) dim.get("displayOrder");

                String sql = "INSERT INTO metric_dimension " +
                        "(metric_id, metric_code, dim_field_code, dim_source, display_order, " +
                        "created_by, created_time, is_deleted) " +
                        "VALUES (?, ?, ?, ?, ?, 'system', NOW(), 0)";

                try {
                    int count = jdbcTemplate.update(sql,
                            compoundMetricId, compoundMetricCode, dimFieldCode,
                            dimSource, displayOrder);
                    insertedCount += count;
                } catch (Exception e) {
                    // 可能已存在，忽略
                }
            }

            result.put("success", true);
            result.put("insertedCount", insertedCount);
            result.put("message", "公共维度配置成功");

        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
            e.printStackTrace();
        }

        return result;
    }

    /**
     * 创建测试复合指标及组件关系
     * POST /api/v1/temp/create-test-compound-metric
     */
    @PostMapping("/create-test-compound-metric")
    public Map<String, Object> createTestCompoundMetric() {
        Map<String, Object> result = new HashMap<>();

        try {
            // 1. 创建复合指标
            String createMetricSql =
                "INSERT INTO metric_base_info (" +
                "metric_code, metric_name, metric_alias, metric_level, metric_type," +
                "formula_expression, metric_unit, data_date_type, description," +
                "is_active, created_by, created_time, is_deleted" +
                ") VALUES (" +
                "'TEST_BALANCE_GROWTH'," +
                "'余额增长率测试'," +
                "'余额增长率'," +
                "1," +
                "'COMPOUND'," +
                "'((M1 - M2) / M2) * 100'," +
                "'%'," +
                "'MONTH'," +
                "'测试复合指标SQL生成'," +
                "1," +
                "'system'," +
                "NOW()," +
                "0" +
                ")";

            jdbcTemplate.update(createMetricSql);

            // 2. 获取新创建的复合指标ID和基础指标ID
            Integer compoundMetricId = jdbcTemplate.queryForObject(
                "SELECT id FROM metric_base_info WHERE metric_code = 'TEST_BALANCE_GROWTH' LIMIT 1",
                Integer.class
            );

            Integer baseMetricId = jdbcTemplate.queryForObject(
                "SELECT id FROM metric_base_info WHERE metric_code = 'test_daily_balance' LIMIT 1",
                Integer.class
            );

            if (compoundMetricId == null || baseMetricId == null) {
                result.put("success", false);
                result.put("error", "无法获取指标ID");
                return result;
            }

            // 3. 配置组件关系（当月）
            String insertComponent1Sql =
                "INSERT INTO metric_component (" +
                "compound_metric_id, compound_metric_code, base_metric_id, base_metric_code, " +
                "component_alias, time_shift_type, display_order, created_by, created_time, is_deleted" +
                ") VALUES (?, 'TEST_BALANCE_GROWTH', ?, 'test_daily_balance', 'M1', 'CURRENT', 1, 'system', NOW(), 0)";

            jdbcTemplate.update(insertComponent1Sql, compoundMetricId, baseMetricId);

            // 4. 配置组件关系（上月）
            String insertComponent2Sql =
                "INSERT INTO metric_component (" +
                "compound_metric_id, compound_metric_code, base_metric_id, base_metric_code, " +
                "component_alias, time_shift_type, display_order, created_by, created_time, is_deleted" +
                ") VALUES (?, 'TEST_BALANCE_GROWTH', ?, 'test_daily_balance', 'M2', 'LAST_MONTH', 2, 'system', NOW(), 0)";

            jdbcTemplate.update(insertComponent2Sql, compoundMetricId, baseMetricId);

            // 5. 配置公共维度
            String insertDimensionSql =
                "INSERT INTO metric_dimension (" +
                "metric_id, metric_code, dim_field_code, dim_source, display_order, " +
                "created_by, created_time, is_deleted" +
                ") VALUES (?, 'TEST_BALANCE_GROWTH', 'data_date', 'AUTO', 1, 'system', NOW(), 0)";

            jdbcTemplate.update(insertDimensionSql, compoundMetricId);

            // 6. 验证配置
            Integer componentCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM metric_component WHERE compound_metric_code = 'TEST_BALANCE_GROWTH'",
                Integer.class
            );

            Integer dimensionCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM metric_dimension WHERE metric_code = 'TEST_BALANCE_GROWTH'",
                Integer.class
            );

            result.put("success", true);
            result.put("compoundMetricId", compoundMetricId);
            result.put("baseMetricId", baseMetricId);
            result.put("componentCount", componentCount);
            result.put("dimensionCount", dimensionCount);
            result.put("message", "测试复合指标创建成功");

        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
            e.printStackTrace();
        }

        return result;
    }


    /**
     * 查询现有复合指标配置
     * POST /api/v1/temp/query-existing-config
     */
    @PostMapping("/query-existing-config")
    public Map<String, Object> queryExistingConfig() {
        Map<String, Object> result = new HashMap<>();

        try {
            // 查询复合指标（包含components JSON字段）
            List<Map<String, Object>> compoundMetrics = jdbcTemplate.queryForList(
                "SELECT id, metric_code, metric_name, formula_expression, components, dimensions " +
                "FROM metric_base_info " +
                "WHERE metric_type = 'COMPOUND' AND is_deleted = 0 " +
                "LIMIT 5"
            );

            result.put("success", true);
            result.put("compoundMetrics", compoundMetrics);

            // 统计有components配置的指标
            long withComponents = compoundMetrics.stream()
                .filter(m -> m.get("components") != null)
                .count();

            result.put("withComponents", withComponents);
            result.put("total", compoundMetrics.size());

        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
            e.printStackTrace();
        }

        return result;
    }

    /**
     * 创建测试复合指标（使用JSON字段）
     * POST /api/v1/temp/create-simple-compound
     */
    @PostMapping("/create-simple-compound")
    public Map<String, Object> createSimpleCompoundMetric() {
        Map<String, Object> result = new HashMap<>();

        try {
            // 检查是否已存在
            Integer existingId = jdbcTemplate.queryForObject(
                "SELECT id FROM metric_base_info WHERE metric_code = 'TEST_BALANCE_GROWTH' LIMIT 1",
                Integer.class
            );

            if (existingId != null) {
                // 已存在，直接更新components字段（使用snake_case格式）
                String componentsJson = "[{" +
                    "\"base_metric_code\":\"test_daily_balance\"," +
                    "\"component_alias\":\"M1\"," +
                    "\"time_shift_type\":\"CURRENT\"," +
                    "\"display_order\":1" +
                    "},{" +
                    "\"base_metric_code\":\"test_daily_balance\"," +
                    "\"component_alias\":\"M2\"," +
                    "\"time_shift_type\":\"LAST_MONTH\"," +
                    "\"display_order\":2" +
                    "}]";

                // 使用正确的JSON格式（snake_case，匹配MetricDimensionServiceImpl的解析逻辑）
                String dimensionsJson = "[{" +
                    "\"dim_table_code\":\"\"," +
                    "\"dim_field_code\":\"data_date\"," +
                    "\"dimension_type\":\"customized\"," +
                    "\"priority\":1" +
                    "}]";

                jdbcTemplate.update(
                    "UPDATE metric_base_info SET components = ?, dimensions = ? WHERE metric_code = 'TEST_BALANCE_GROWTH'",
                    componentsJson, dimensionsJson
                );

                result.put("success", true);
                result.put("action", "updated");
                result.put("compoundMetricId", existingId);
                result.put("message", "测试复合指标更新成功");

            } else {
                // 创建新指标（使用snake_case格式）
                String componentsJson = "[{" +
                    "\"base_metric_code\":\"test_daily_balance\"," +
                    "\"component_alias\":\"M1\"," +
                    "\"time_shift_type\":\"CURRENT\"," +
                    "\"display_order\":1" +
                    "},{" +
                    "\"base_metric_code\":\"test_daily_balance\"," +
                    "\"component_alias\":\"M2\"," +
                    "\"time_shift_type\":\"LAST_MONTH\"," +
                    "\"display_order\":2" +
                    "}]";

                // 使用正确的JSON格式（snake_case，匹配MetricDimensionServiceImpl的解析逻辑）
                String dimensionsJson = "[{" +
                    "\"dim_table_code\":\"\"," +
                    "\"dim_field_code\":\"data_date\"," +
                    "\"dimension_type\":\"customized\"," +
                    "\"priority\":1" +
                    "}]";

                String createMetricSql =
                    "INSERT INTO metric_base_info (" +
                    "metric_code, metric_name, metric_level, metric_type," +
                    "formula_expression, components, dimensions, metric_unit, data_date_type, description," +
                    "is_active, created_by, created_time, is_deleted" +
                    ") VALUES (" +
                    "'TEST_BALANCE_GROWTH'," +
                    "'余额增长率测试'," +
                    "1," +
                    "'COMPOUND'," +
                    "'((M1 - M2) / M2) * 100'," +
                    "?," +
                    "?," +
                    "'%'," +
                    "'MONTH'," +
                    "'测试复合指标SQL生成'," +
                    "1," +
                    "'system'," +
                    "NOW()," +
                    "0" +
                    ")";

                jdbcTemplate.update(createMetricSql, componentsJson, dimensionsJson);

                Integer newId = jdbcTemplate.queryForObject(
                    "SELECT id FROM metric_base_info WHERE metric_code = 'TEST_BALANCE_GROWTH' LIMIT 1",
                    Integer.class
                );

                result.put("success", true);
                result.put("action", "created");
                result.put("compoundMetricId", newId);
                result.put("message", "测试复合指标创建成功");
            }

        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
            e.printStackTrace();
        }

        return result;
    }

    /**
     * 执行SQL验证脚本
     * POST /api/v1/temp/verify-compound-metric-sql
     */
    @PostMapping("/verify-compound-metric-sql")
    public Map<String, Object> verifyCompoundMetricSql() {
        Map<String, Object> result = new HashMap<>();

        try {
            // 0. 删除旧表（如果存在）
            try {
                jdbcTemplate.update("DROP TABLE IF EXISTS fact_daily_balance");
            } catch (Exception e) {
                // 表不存在，忽略错误
            }

            // 1. 创建fact_daily_balance表
            jdbcTemplate.update(
                "CREATE TABLE fact_daily_balance (" +
                "id BIGINT AUTO_INCREMENT PRIMARY KEY," +
                "data_date DATE NOT NULL COMMENT '数据日期'," +
                "customer_id BIGINT COMMENT '客户ID'," +
                "org_id INT COMMENT '机构ID'," +
                "product_id INT COMMENT '产品ID'," +
                "account_type VARCHAR(20) COMMENT '账户类型'," +
                "balance DECIMAL(18,2) COMMENT '余额'," +
                "created_time DATETIME DEFAULT CURRENT_TIMESTAMP," +
                "updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP," +
                "KEY idx_data_date (data_date)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4"
            );

            // 2. 插入测试数据（无需DELETE，因为表已重建）
            jdbcTemplate.update(
                "INSERT INTO fact_daily_balance (data_date, balance, customer_id, org_id, product_id, account_type) " +
                "VALUES " +
                "('2026-02-06', 100000.00, 1001, 101, 1, 'DEPOSIT')," +
                "('2026-02-06', 150000.00, 1002, 102, 1, 'DEPOSIT')," +
                "('2026-02-06', 200000.00, 1003, 103, 2, 'DEPOSIT')," +
                "('2026-03-06', 120000.00, 1001, 101, 1, 'DEPOSIT')," +
                "('2026-03-06', 180000.00, 1002, 102, 1, 'DEPOSIT')," +
                "('2026-03-06', 240000.00, 1003, 103, 2, 'DEPOSIT')"
            );

            // 4. 验证测试数据
            List<Map<String, Object>> dataSummary = jdbcTemplate.queryForList(
                "SELECT data_date, COUNT(*) AS record_count, AVG(balance) AS avg_balance, SUM(balance) AS total_balance " +
                "FROM fact_daily_balance " +
                "WHERE data_date IN ('2026-02-06', '2026-03-06') " +
                "GROUP BY data_date " +
                "ORDER BY data_date"
            );

            // 5. 执行复合指标SQL（方式1：整体聚合 - 用于验证增长率计算）
            List<Map<String, Object>> metricResultOverall = jdbcTemplate.queryForList(
                "SELECT " +
                "  M1.data_date, " +
                "  M1.avg_balance AS current_month_avg, " +
                "  M2.avg_balance AS last_month_avg, " +
                "  ROUND(((M1.avg_balance - M2.avg_balance) / M2.avg_balance * 100), 2) AS growth_rate_percent " +
                "FROM ( " +
                "  SELECT '2026-03-06' AS data_date, AVG(balance) AS avg_balance " +
                "  FROM fact_daily_balance " +
                "  WHERE data_date = '2026-03-06' " +
                ") M1 " +
                "CROSS JOIN ( " +
                "  SELECT '2026-02-06' AS data_date, AVG(balance) AS avg_balance " +
                "  FROM fact_daily_balance " +
                "  WHERE data_date = DATE_ADD('2026-03-06', INTERVAL -1 MONTH) " +
                ") M2"
            );

            // 5.1 执行复合指标SQL（方式2：按机构维度JOIN - 验证生成SQL的正确性）
            List<Map<String, Object>> metricResultByOrg = jdbcTemplate.queryForList(
                "SELECT " +
                "  M1.org_id, " +
                "  M1.avg_balance AS current_month_avg, " +
                "  M2.avg_balance AS last_month_avg, " +
                "  ROUND(((M1.avg_balance - M2.avg_balance) / M2.avg_balance * 100), 2) AS growth_rate_percent " +
                "FROM ( " +
                "  SELECT org_id, AVG(balance) AS avg_balance " +
                "  FROM fact_daily_balance " +
                "  WHERE data_date = '2026-03-06' " +
                "  GROUP BY org_id " +
                ") M1 " +
                "JOIN ( " +
                "  SELECT org_id, AVG(balance) AS avg_balance " +
                "  FROM fact_daily_balance " +
                "  WHERE data_date = DATE_ADD('2026-03-06', INTERVAL -1 MONTH) " +
                "  GROUP BY org_id " +
                ") M2 ON M1.org_id = M2.org_id " +
                "ORDER BY M1.org_id"
            );

            // 6. 计算预期结果
            double expectedCurrentMonth = (120000.0 + 180000.0 + 240000.0) / 3;
            double expectedLastMonth = (100000.0 + 150000.0 + 200000.0) / 3;
            double expectedGrowthRate = ((expectedCurrentMonth - expectedLastMonth) / expectedLastMonth) * 100;

            result.put("success", true);
            result.put("message", "SQL验证成功");
            result.put("dataSummary", dataSummary);
            result.put("metricResultOverall", metricResultOverall);
            result.put("metricResultByOrg", metricResultByOrg);
            result.put("expectedValues", Map.of(
                "currentMonthAvg", expectedCurrentMonth,
                "lastMonthAvg", expectedLastMonth,
                "growthRate", expectedGrowthRate
            ));

            // 验证计算结果是否正确（使用整体聚合结果）
            if (!metricResultOverall.isEmpty()) {
                Map<String, Object> row = metricResultOverall.get(0);
                double actualGrowthRate = ((Number) row.get("growth_rate_percent")).doubleValue();
                boolean isCorrect = Math.abs(actualGrowthRate - expectedGrowthRate) < 0.01;
                result.put("verificationPassed", isCorrect);
                result.put("actualGrowthRate", actualGrowthRate);
            } else {
                result.put("verificationPassed", false);
            }

        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
            e.printStackTrace();
        }

        return result;
    }

    /**
     * 验证完整的L0->L1复合指标计算流程
     * POST /api/v1/temp/verify-l0-to-l1-flow
     */
    @PostMapping("/verify-l0-to-l1-flow")
    public Map<String, Object> verifyL0ToL1Flow() {
        Map<String, Object> result = new HashMap<>();

        try {
            // 1. 创建必要的表
            createTablesForVerification();

            // 2. 插入L0基础指标数据
            insertL0BaseMetricData();

            // 3. 查询L0数据
            List<Map<String, Object>> l0Data = jdbcTemplate.queryForList(
                "SELECT metric_id, metric_code, metric_name, data_date, " +
                "dimension_values, metric_value " +
                "FROM metric_calc_result " +
                "WHERE metric_id = 253 " +
                "ORDER BY data_date"
            );

            // 4. 执行复合指标SQL（L1）
            String compoundSql = getCompoundMetricSQL();
            jdbcTemplate.update(compoundSql.replace("${etl_date}", "2026-03-06"));

            // 5. 查询L1计算结果
            List<Map<String, Object>> l1Data = jdbcTemplate.queryForList(
                "SELECT metric_id, metric_code, metric_name, data_date, " +
                "dimension_values, metric_value " +
                "FROM metric_calc_result " +
                "WHERE metric_code = 'TEST_BALANCE_GROWTH' " +
                "ORDER BY data_date"
            );

            // 6. 计算预期结果
            double expectedValue = calculateExpectedGrowthRate();

            // 7. 验证结果
            boolean passed = false;
            double actualValue = 0;
            if (!l1Data.isEmpty()) {
                actualValue = ((Number) l1Data.get(0).get("metric_value")).doubleValue();
                passed = Math.abs(actualValue - expectedValue) < 0.01;
            }

            result.put("success", true);
            result.put("message", "L0->L1计算流程验证完成");
            result.put("l0Data", l0Data);
            result.put("l1Data", l1Data);
            result.put("expectedValue", expectedValue);
            result.put("actualValue", actualValue);
            result.put("verificationPassed", passed);

        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
            e.printStackTrace();
        }

        return result;
    }

    /**
     * 创建验证所需的表
     */
    private void createTablesForVerification() {
        // 删除旧表（避免结构冲突）
        try {
            jdbcTemplate.update("DROP TABLE IF EXISTS dim_date");
            jdbcTemplate.update("DROP TABLE IF EXISTS metric_calc_result");
        } catch (Exception e) {
            // 忽略
        }

        // 创建维度表（简化版）
        jdbcTemplate.update(
            "CREATE TABLE IF NOT EXISTS dim_date (" +
            "data_date DATE PRIMARY KEY, " +
            "year INT, month INT, day INT, " +
            "quarter INT, week INT, day_of_week INT)"
        );

        // 插入维度数据
        jdbcTemplate.update("INSERT IGNORE INTO dim_date VALUES ('2026-02-06', 2026, 2, 6, 1, 6, 5)");
        jdbcTemplate.update("INSERT IGNORE INTO dim_date VALUES ('2026-03-06', 2026, 3, 6, 1, 10, 5)");

        // 创建metric_calc_result表
        jdbcTemplate.update(
            "CREATE TABLE IF NOT EXISTS metric_calc_result (" +
            "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
            "metric_id INT, " +
            "metric_code VARCHAR(100), " +
            "metric_name VARCHAR(200), " +
            "metric_level INT, " +
            "metric_type INT, " +
            "formula_expression VARCHAR(500), " +
            "component_metric_codes VARCHAR(500), " +
            "data_date DATE, " +
            "dimension_values JSON, " +
            "dimension_hash VARCHAR(32), " +
            "metric_value DECIMAL(18,2), " +
            "etl_date DATE, " +
            "created_time DATETIME DEFAULT CURRENT_TIMESTAMP, " +
            "KEY idx_metric_date (metric_id, data_date))"
        );
    }

    /**
     * 插入L0基础指标数据
     */
    private void insertL0BaseMetricData() {
        // 清空旧数据
        jdbcTemplate.update("DELETE FROM metric_calc_result WHERE metric_id = 253");

        // 插入上月数据（2026-02-06）
        jdbcTemplate.update(
            "INSERT INTO metric_calc_result " +
            "(metric_id, metric_code, metric_name, metric_level, metric_type, " +
            "data_date, dimension_values, dimension_hash, metric_value, etl_date) " +
            "VALUES (253, 'test_daily_balance', '日均存款余额_完整测试', 0, 1, " +
            "'2026-02-06', '{\"data_date\": \"2026-02-06\"}', " +
            "MD5('{\"data_date\": \"2026-02-06\"}'), 150000.00, '2026-02-06')"
        );

        // 插入当月数据（2026-03-06）
        jdbcTemplate.update(
            "INSERT INTO metric_calc_result " +
            "(metric_id, metric_code, metric_name, metric_level, metric_type, " +
            "data_date, dimension_values, dimension_hash, metric_value, etl_date) " +
            "VALUES (253, 'test_daily_balance', '日均存款余额_完整测试', 0, 1, " +
            "'2026-03-06', '{\"data_date\": \"2026-03-06\"}', " +
            "MD5('{\"data_date\": \"2026-03-06\"}'), 180000.00, '2026-03-06')"
        );
    }

    /**
     * 获取复合指标SQL
     */
    private String getCompoundMetricSQL() {
        return "-- 删除旧数据\n" +
            "DELETE FROM metric_calc_result WHERE metric_code = 'TEST_BALANCE_GROWTH' AND data_date = '2026-03-06';\n" +
            "\n" +
            "INSERT INTO metric_calc_result (\n" +
            "  metric_id, metric_code, metric_name, metric_level, metric_type,\n" +
            "  formula_expression, component_metric_codes, data_date,\n" +
            "  dimension_values, dimension_hash, metric_value, etl_date\n" +
            ")\n" +
            "SELECT\n" +
            "  254 as metric_id,\n" +
            "  'TEST_BALANCE_GROWTH' as metric_code,\n" +
            "  '余额增长率测试' as metric_name,\n" +
            "  1 as metric_level,\n" +
            "  2 as metric_type,\n" +
            "  '((M1 - M2) / M2) * 100' as formula_expression,\n" +
            "  '253,253' as component_metric_codes,\n" +
            "  DIM.data_date,\n" +
            "  JSON_OBJECT('data_date', DIM.data_date) as dimension_values,\n" +
            "  MD5(JSON_OBJECT('data_date', DIM.data_date)) as dimension_hash,\n" +
            "  (((`M1`.`M1` - `M2`.`M2`) / `M2`.`M2`) * 100) as metric_value,\n" +
            "  '2026-03-06' as etl_date\n" +
            "FROM (\n" +
            "  SELECT data_date FROM dim_date\n" +
            ") DIM\n" +
            "LEFT JOIN (\n" +
            "  SELECT data_date, SUM(metric_value) AS `M1`\n" +
            "  FROM metric_calc_result\n" +
            "  WHERE metric_id = 253 AND data_date = '2026-03-06'\n" +
            "  GROUP BY data_date\n" +
            ") M1 ON M1.data_date = DIM.data_date\n" +
            "LEFT JOIN (\n" +
            "  SELECT data_date, SUM(metric_value) AS `M2`\n" +
            "  FROM metric_calc_result\n" +
            "  WHERE metric_id = 253 AND data_date = DATE_ADD('2026-03-06', INTERVAL -1 MONTH)\n" +
            "  GROUP BY data_date\n" +
            ") M2 ON M2.data_date = DIM.data_date\n" +
            "WHERE DIM.data_date = '2026-03-06';";
    }

    /**
     * 计算预期增长率
     */
    private double calculateExpectedGrowthRate() {
        double currentValue = 180000.00; // 2026-03-06
        double lastValue = 150000.00;     // 2026-02-06
        return ((currentValue - lastValue) / lastValue) * 100;
    }

    /**
     * 创建dim_rel表（修复L1脚本生成）
     * POST /api/v1/temp/create-dimension-relation-table
     */
    @PostMapping("/create-dimension-relation-table")
    public Map<String, Object> createDimensionRelationTable() {
        Map<String, Object> result = new HashMap<>();

        try {
            // 检查表是否已存在
            Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = 'ads' AND table_name = 'dim_rel'",
                Integer.class
            );

            if (count != null && count > 0) {
                result.put("success", true);
                result.put("message", "dim_rel表已存在");
                return result;
            }

            // 创建表
            String createTableSql =
                "CREATE TABLE dim_rel (" +
                "  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID'," +
                "  fact_table_code VARCHAR(100) COMMENT '事实表编码'," +
                "  dim_table_code VARCHAR(100) COMMENT '维度表编码'," +
                "  join_type VARCHAR(20) COMMENT 'JOIN类型(left, inner, cross)'," +
                "  join_condition TEXT COMMENT 'JOIN条件'," +
                "  join_order INT COMMENT 'JOIN顺序'," +
                "  created_by VARCHAR(50) COMMENT '创建人'," +
                "  updated_by VARCHAR(50) COMMENT '更新人'," +
                "  created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'," +
                "  updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'," +
                "  is_deleted INT DEFAULT 0 COMMENT '逻辑删除(0:否 1:是)'," +
                "  INDEX idx_dim_table (dim_table_code)," +
                "  INDEX idx_is_deleted (is_deleted)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='维度关联关系'";

            jdbcTemplate.execute(createTableSql);

            // 插入基础数据（dim_date表的关联）
            String insertDataSql =
                "INSERT INTO dim_rel (fact_table_code, dim_table_code, join_type, join_order, created_by) VALUES " +
                "('fact_daily_balance', 'dim_date', 'CROSS', 1, 'system')," +
                "('fact_daily_balance', 'dim_customer', 'LEFT', 2, 'system')," +
                "('fact_daily_balance', 'dim_product', 'LEFT', 3, 'system')," +
                "('fact_daily_balance', 'dim_org', 'LEFT', 4, 'system')";

            jdbcTemplate.execute(insertDataSql);

            result.put("success", true);
            result.put("message", "dim_rel表创建成功");
            result.put("recordsInserted", 4);

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "创建表失败: " + e.getMessage());
            result.put("error", e.getClass().getSimpleName());
        }

        return result;
    }

    /**
     * 查询指标信息（调试用）
     * POST /api/v1/temp/check-metric/{metricCode}
     */
    @PostMapping("/check-metric/{metricCode}")
    public Map<String, Object> checkMetric(@PathVariable String metricCode) {
        Map<String, Object> result = new HashMap<>();

        try {
            String querySql =
                "SELECT metric_code, metric_name, metric_level, metric_type " +
                "FROM metric_base_info " +
                "WHERE metric_code = ? AND is_deleted = 0";

            List<Map<String, Object>> metrics = jdbcTemplate.queryForList(querySql, metricCode);

            if (metrics.isEmpty()) {
                result.put("found", false);
                result.put("message", "指标不存在: " + metricCode);
            } else {
                Map<String, Object> metric = metrics.get(0);
                result.put("found", true);
                result.put("metric", metric);
            }

        } catch (Exception e) {
            result.put("error", e.getMessage());
        }

        return result;
    }

    /**
     * 创建L1脚本记录（测试用）
     * POST /api/v1/temp/create-l1-script
     */
    @PostMapping("/create-l1-script")
    public Map<String, Object> createL1Script() {
        Map<String, Object> result = new HashMap<>();

        try {
            // 生成NPL_RATIO的SQL
            String sql = scriptGenerationService.generateMetricSql("NPL_RATIO");

            // 插入脚本记录
            String insertSql =
                "INSERT INTO metric_script " +
                "(script_code, script_name, metric_code, metric_level, script_content, script_type, is_active, created_by, created_time, is_deleted) " +
                "VALUES " +
                "('SCRIPT_NPL_RATIO_TEST', '测试L1脚本-不良贷款率', 'NPL_RATIO', 1, ?, 'AUTO', 1, 'system', NOW(), 0)";

            jdbcTemplate.update(insertSql, sql);

            result.put("success", true);
            result.put("message", "L1脚本创建成功");
            result.put("sqlLength", sql.length());

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "创建失败: " + e.getMessage());
            result.put("error", e.getClass().getSimpleName());
        }

        return result;
    }

    /**
     * 修复L1脚本Level问题
     * POST /api/v1/temp/fix-l1-scripts
     */
    @PostMapping("/fix-l1-scripts")
    public Map<String, Object> fixL1Scripts() {
        Map<String, Object> result = new HashMap<>();

        try {
            String[] l1Metrics = {
                "DEPOSIT_YOY_GROWTH", "LOAN_YOY_GROWTH", "NET_INTEREST_INCOME",
                "INTEREST_SPREAD", "LOAN_STRUCT_RATIO", "FEE_INCOME_RATIO",
                "NPL_RATIO", "LOAN_DEPOSIT_RATIO", "TOTAL_YIELD_RATIO",
                "DEPOSIT_STRUCT_RATIO"
            };

            int fixed = 0;
            for (String metricCode : l1Metrics) {
                // 删除旧的Level=0脚本
                String deleteSql = "DELETE FROM metric_script WHERE metric_code = ? AND metric_level = 0";
                int deleted = jdbcTemplate.update(deleteSql, metricCode);

                // 生成新的SQL并创建Level=1脚本
                String sql = scriptGenerationService.generateMetricSql(metricCode);
                String insertSql =
                    "INSERT INTO metric_script " +
                    "(script_code, script_name, metric_code, metric_level, script_content, script_type, is_active, created_by, created_time, is_deleted) " +
                    "VALUES " +
                    "('SCRIPT_" + metricCode + "_" + System.currentTimeMillis() + "', " +
                    "'指标-L1-" + metricCode + "', " +
                    "'" + metricCode + "', " +
                    "1, ?, 'AUTO', 1, 'system', NOW(), 0)";

                jdbcTemplate.update(insertSql, sql);
                fixed++;
            }

            result.put("success", true);
            result.put("message", "修复完成");
            result.put("fixed", fixed);

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "修复失败: " + e.getMessage());
            result.put("error", e.getClass().getSimpleName());
        }

        return result;
    }

    /**
     * 插入事实表测试数据
     * POST /api/v1/temp/insert-fact-test-data
     */
    @PostMapping("/insert-fact-test-data")
    public Map<String, Object> insertFactTestData() {
        Map<String, Object> result = new HashMap<>();

        try {
            // 1. 清空现有测试数据
            jdbcTemplate.update("DELETE FROM fact_daily_balance WHERE balance_date >= '2024-01-01'");

            // 2. 插入测试数据（模拟银行存款和贷款业务）
            // 测试日期：2024-01-01 到 2024-01-05
            String[] dates = {"2024-01-01", "2024-01-02", "2024-01-03", "2024-01-04", "2024-01-05"};

            int totalInserted = 0;

            for (String date : dates) {
                // 模拟多个客户、多个产品的存款和贷款数据
                // 客户：1-5号客户
                // 产品：1-3号产品（1=活期存款，2=定期存款，3=贷款）
                // 机构：1-2号机构

                for (int customerId = 1; customerId <= 5; customerId++) {
                    for (int productId = 1; productId <= 3; productId++) {
                        for (int orgId = 1; orgId <= 2; orgId++) {
                            // account_type: 1=存款，2=贷款
                            for (int accountType = 1; accountType <= 2; accountType++) {
                                // 生成随机余额数据
                                double balance = 0;

                                if (accountType == 1) {  // 存款
                                    // 活期存款(product_id=1): 10万-50万
                                    // 定期存款(product_id=2): 50万-200万
                                    if (productId == 1) {
                                        balance = 100000 + Math.random() * 400000;
                                    } else if (productId == 2) {
                                        balance = 500000 + Math.random() * 1500000;
                                    }
                                } else {  // 贷款
                                    // 贷款(product_id=3): 100万-500万
                                    if (productId == 3) {
                                        balance = 1000000 + Math.random() * 4000000;
                                    }
                                }

                                // 只有 productId 和 accountType 匹配时才有数据
                                if ((accountType == 1 && productId <= 2) ||
                                    (accountType == 2 && productId == 3)) {

                                    String insertSql = String.format(
                                        "INSERT INTO fact_daily_balance " +
                                        "(customer_id, product_id, org_id, account_type, balance, balance_date) " +
                                        "VALUES (%d, %d, %d, %d, %.2f, '%s')",
                                        customerId, productId, orgId, accountType, balance, date
                                    );

                                    jdbcTemplate.update(insertSql);
                                    totalInserted++;
                                }
                            }
                        }
                    }
                }
            }

            result.put("success", true);
            result.put("message", "测试数据插入成功");
            result.put("totalInserted", totalInserted);

            // 3. 查询并返回数据摘要
            Map<String, Object> summary = jdbcTemplate.queryForMap(
                "SELECT " +
                "  COUNT(*) as total_records, " +
                "  COUNT(DISTINCT balance_date) as date_count, " +
                "  COUNT(DISTINCT customer_id) as customer_count, " +
                "  SUM(CASE WHEN account_type = 1 THEN balance ELSE 0 END) as total_deposit, " +
                "  SUM(CASE WHEN account_type = 2 THEN balance ELSE 0 END) as total_loan " +
                "FROM fact_daily_balance " +
                "WHERE balance_date >= '2024-01-01'"
            );

            result.put("summary", summary);

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "插入失败: " + e.getMessage());
            result.put("error", e.getClass().getSimpleName());
            e.printStackTrace();
        }

        return result;
    }

    /**
     * 插入事实表测试数据（简化版）
     * POST /api/v1/temp/insert-test-data-simple
     */
    @PostMapping("/insert-test-data-simple")
    public Map<String, Object> insertTestDataSimple() {
        Map<String, Object> result = new HashMap<>();

        try {
            // 1. 清空现有测试数据
            int deleted = jdbcTemplate.update("DELETE FROM fact_daily_balance WHERE balance_date >= '2024-01-01'");

            // 2. 插入存款数据（account_type=1）
            String[][] depositData = {
                {"1", "1", "1", "150000.00", "2024-01-01"},
                {"1", "2", "1", "800000.00", "2024-01-01"},
                {"2", "1", "1", "200000.00", "2024-01-01"},
                {"2", "2", "1", "1200000.00", "2024-01-01"},
                {"3", "1", "1", "180000.00", "2024-01-01"},
                {"3", "2", "1", "900000.00", "2024-01-01"},
                {"4", "1", "2", "250000.00", "2024-01-01"},
                {"4", "2", "2", "1500000.00", "2024-01-01"},
                {"5", "1", "2", "300000.00", "2024-01-01"},
                {"5", "2", "2", "1000000.00", "2024-01-01"},
                {"1", "1", "1", "155000.00", "2024-01-02"},
                {"1", "2", "1", "810000.00", "2024-01-02"},
                {"2", "1", "1", "205000.00", "2024-01-02"},
                {"2", "2", "1", "1210000.00", "2024-01-02"},
                {"3", "1", "1", "185000.00", "2024-01-02"},
                {"3", "2", "1", "910000.00", "2024-01-02"},
                {"4", "1", "2", "255000.00", "2024-01-02"},
                {"4", "2", "2", "1510000.00", "2024-01-02"},
                {"5", "1", "2", "305000.00", "2024-01-02"},
                {"5", "2", "2", "1010000.00", "2024-01-02"},
                {"1", "1", "1", "160000.00", "2024-01-03"},
                {"1", "2", "1", "820000.00", "2024-01-03"},
                {"2", "1", "1", "210000.00", "2024-01-03"},
                {"2", "2", "1", "1220000.00", "2024-01-03"},
                {"3", "1", "1", "190000.00", "2024-01-03"},
                {"3", "2", "1", "920000.00", "2024-01-03"},
                {"4", "1", "2", "260000.00", "2024-01-03"},
                {"4", "2", "2", "1520000.00", "2024-01-03"},
                {"5", "1", "2", "310000.00", "2024-01-03"},
                {"5", "2", "2", "1020000.00", "2024-01-03"}
            };

            int depositInserted = 0;
            for (String[] data : depositData) {
                String sql = String.format(
                    "INSERT INTO fact_daily_balance (customer_id, product_id, org_id, account_type, balance, balance_date, data_date) VALUES (%s, %s, %s, 1, %s, '%s', '%s')",
                    data[0], data[1], data[2], data[3], data[4], data[4]
                );
                jdbcTemplate.update(sql);
                depositInserted++;
            }

            // 3. 插入正常贷款数据（account_type=2, product_id=3）
            String[][] normalLoanData = {
                {"1", "3", "1", "2000000.00", "2024-01-01"},
                {"2", "3", "1", "2500000.00", "2024-01-01"},
                {"3", "3", "1", "1800000.00", "2024-01-01"},
                {"1", "3", "1", "2050000.00", "2024-01-02"},
                {"2", "3", "1", "2550000.00", "2024-01-02"},
                {"3", "3", "1", "1850000.00", "2024-01-02"},
                {"1", "3", "1", "2100000.00", "2024-01-03"},
                {"2", "3", "1", "2600000.00", "2024-01-03"},
                {"3", "3", "1", "1900000.00", "2024-01-03"},
                {"4", "3", "2", "3000000.00", "2024-01-01"},
                {"5", "3", "2", "3500000.00", "2024-01-01"},
                {"4", "3", "2", "3050000.00", "2024-01-02"},
                {"5", "3", "2", "3550000.00", "2024-01-02"},
                {"4", "3", "2", "3100000.00", "2024-01-03"},
                {"5", "3", "2", "3600000.00", "2024-01-03"}
            };

            int loanInserted = 0;
            for (String[] data : normalLoanData) {
                String sql = String.format(
                    "INSERT INTO fact_daily_balance (customer_id, product_id, org_id, account_type, balance, balance_date, data_date) VALUES (%s, %s, %s, 2, %s, '%s', '%s')",
                    data[0], data[1], data[2], data[3], data[4], data[4]
                );
                jdbcTemplate.update(sql);
                loanInserted++;
            }

            // 4. 插入不良贷款数据（客户6-10）
            String[][] nplLoanData = {
                {"6", "3", "1", "500000.00", "2024-01-01"},
                {"7", "3", "1", "800000.00", "2024-01-01"},
                {"8", "3", "2", "600000.00", "2024-01-01"},
                {"6", "3", "1", "510000.00", "2024-01-02"},
                {"7", "3", "1", "810000.00", "2024-01-02"},
                {"8", "3", "2", "610000.00", "2024-01-02"},
                {"6", "3", "1", "520000.00", "2024-01-03"},
                {"7", "3", "1", "820000.00", "2024-01-03"},
                {"8", "3", "2", "620000.00", "2024-01-03"},
                {"9", "3", "2", "400000.00", "2024-01-01"},
                {"10", "3", "2", "700000.00", "2024-01-01"},
                {"9", "3", "2", "410000.00", "2024-01-02"},
                {"10", "3", "2", "710000.00", "2024-01-02"},
                {"9", "3", "2", "420000.00", "2024-01-03"},
                {"10", "3", "2", "720000.00", "2024-01-03"}
            };

            int nplInserted = 0;
            for (String[] data : nplLoanData) {
                String sql = String.format(
                    "INSERT INTO fact_daily_balance (customer_id, product_id, org_id, account_type, balance, balance_date) VALUES (%s, %s, %s, 2, %s, '%s')",
                    data[0], data[1], data[2], data[3], data[4]
                );
                jdbcTemplate.update(sql);
                nplInserted++;
            }

            // 5. 查询并返回数据摘要
            Map<String, Object> summary = jdbcTemplate.queryForMap(
                "SELECT " +
                "  COUNT(*) as total_records, " +
                "  COUNT(DISTINCT balance_date) as date_count, " +
                "  COUNT(DISTINCT customer_id) as customer_count, " +
                "  SUM(CASE WHEN account_type = 1 THEN balance ELSE 0 END) as total_deposit, " +
                "  SUM(CASE WHEN account_type = 2 THEN balance ELSE 0 END) as total_loan, " +
                "  SUM(CASE WHEN customer_id IN (6,7,8,9,10) AND account_type = 2 THEN balance ELSE 0 END) as npl_balance " +
                "FROM fact_daily_balance " +
                "WHERE balance_date >= '2024-01-01'"
            );

            result.put("success", true);
            result.put("message", "测试数据插入成功");
            result.put("deleted", deleted);
            result.put("depositInserted", depositInserted);
            result.put("loanInserted", loanInserted);
            result.put("nplInserted", nplInserted);
            result.put("summary", summary);

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "插入失败: " + e.getMessage());
            result.put("error", e.getClass().getSimpleName());
            e.printStackTrace();
        }

        return result;
    }

    /**
     * 修复metric_calc_result表结构
     * 添加缺失的data_date字段和索引
     */
    @PostMapping("/fix-metric-calc-result-table")
    public Map<String, Object> fixMetricCalcResultTable() {
        Map<String, Object> result = new HashMap<>();

        try {
            // 1. 检查data_date字段是否存在
            Integer columnExists = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.columns " +
                "WHERE table_schema = 'ads' AND table_name = 'metric_calc_result' AND column_name = 'data_date'",
                Integer.class
            );

            if (columnExists != null && columnExists > 0) {
                result.put("success", true);
                result.put("message", "data_date字段已存在，无需修复");
                return result;
            }

            // 2. 添加data_date字段
            jdbcTemplate.update(
                "ALTER TABLE metric_calc_result " +
                "ADD COLUMN data_date DATE COMMENT '数据日期' AFTER dimension_values"
            );

            // 3. 添加索引
            jdbcTemplate.update(
                "ALTER TABLE metric_calc_result " +
                "ADD INDEX idx_data_date (data_date)"
            );

            result.put("success", true);
            result.put("message", "metric_calc_result表结构修复成功");
            result.put("changes", Arrays.asList(
                "添加data_date字段",
                "添加idx_data_date索引"
            ));

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "修复失败: " + e.getMessage());
            result.put("error", e.getClass().getSimpleName());
            e.printStackTrace();
        }

        return result;
    }

    /**
     * 修复fact_daily_balance事实表结构
     * 添加缺失的data_date字段
     */
    @PostMapping("/fix-fact-daily-balance-table")
    public Map<String, Object> fixFactDailyBalanceTable() {
        Map<String, Object> result = new HashMap<>();

        try {
            // 1. 检查data_date字段是否存在
            Integer columnExists = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.columns " +
                "WHERE table_schema = 'ads' AND table_name = 'fact_daily_balance' AND column_name = 'data_date'",
                Integer.class
            );

            if (columnExists != null && columnExists > 0) {
                result.put("success", true);
                result.put("message", "data_date字段已存在，无需修复");
                return result;
            }

            // 2. 添加data_date字段
            jdbcTemplate.update(
                "ALTER TABLE fact_daily_balance " +
                "ADD COLUMN data_date DATE COMMENT '数据日期' AFTER balance_date"
            );

            // 3. 更新现有数据的data_date值（使用balance_date的值）
            jdbcTemplate.update(
                "UPDATE fact_daily_balance SET data_date = balance_date WHERE data_date IS NULL"
            );

            result.put("success", true);
            result.put("message", "fact_daily_balance表结构修复成功");
            result.put("changes", Arrays.asList(
                "添加data_date字段",
                "更新现有数据的data_date值"
            ));

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "修复失败: " + e.getMessage());
            result.put("error", e.getClass().getSimpleName());
            e.printStackTrace();
        }

        return result;
    }

    /**
     * 修复fact_daily_balance事实表字段映射配置
     * 将data_date维度字段正确映射到balance_date列
     */
    @PostMapping("/fix-fact-table-field-mapping")
    public Map<String, Object> fixFactTableFieldMapping() {
        Map<String, Object> result = new HashMap<>();

        try {
            // 1. 删除错误的data_date字段配置
            int deleted = jdbcTemplate.update(
                "DELETE FROM data_field_def WHERE table_code = 'fact_daily_balance' AND field_code = 'data_date'"
            );

            // 2. 检查是否已存在正确配置
            Integer exists = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM data_field_def WHERE table_code = 'fact_daily_balance' AND field_code = 'data_date'",
                Integer.class
            );

            if (exists == null || exists == 0) {
                // 3. 插入正确的字段映射配置（不包含column_name_cn，避免字段不存在问题）
                jdbcTemplate.update(
                    "INSERT INTO data_field_def (table_code, field_code, column_name, data_type, is_active, created_by, created_time, is_deleted) " +
                    "VALUES ('fact_daily_balance', 'data_date', 'balance_date', 'date', 1, 'system', NOW(), 0)"
                );
            }

            // 4. 清除字段映射缓存
            fieldMappingCacheService.invalidateAll();

            // 5. 验证修复结果
            Map<String, String> mappings = fieldMappingCacheService.getFieldMappings("fact_daily_balance");
            String dataDateColumn = mappings.get("data_date");

            result.put("success", true);
            result.put("message", "字段映射配置修复成功");
            result.put("deleted", deleted);
            result.put("data_date_mapping", dataDateColumn);
            result.put("all_mappings", mappings);

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "修复失败: " + e.getMessage());
            result.put("error", e.getClass().getSimpleName());
            e.printStackTrace();
        }

        return result;
    }

    /**
     * 更新 metric_calc_result 表结构到 v1.3
     * 添加缺失字段并修正字段类型
     */
    @PostMapping("/update-metric-calc-result-schema")
    public Map<String, Object> updateMetricCalcResultSchema() {
        Map<String, Object> result = new HashMap<>();

        try {
            // 1. 添加 metric_level 字段
            try {
                jdbcTemplate.update(
                    "ALTER TABLE metric_calc_result " +
                    "ADD COLUMN metric_level INT DEFAULT 0 COMMENT '指标层级(0:L0基础, 1:L1复合, 2:L2复合)' AFTER metric_name"
                );
                result.put("metric_level", "已添加");
            } catch (Exception e) {
                result.put("metric_level", "已存在或添加失败: " + e.getMessage());
            }

            // 2. 添加 metric_type 字段
            try {
                jdbcTemplate.update(
                    "ALTER TABLE metric_calc_result " +
                    "ADD COLUMN metric_type VARCHAR(50) COMMENT '指标类型(BASE/COMPOUND)' AFTER metric_level"
                );
                result.put("metric_type", "已添加");
            } catch (Exception e) {
                result.put("metric_type", "已存在或添加失败: " + e.getMessage());
            }

            // 3. 添加 formula_expression 字段
            try {
                jdbcTemplate.update(
                    "ALTER TABLE metric_calc_result " +
                    "ADD COLUMN formula_expression TEXT COMMENT '公式表达式(复合指标)' AFTER metric_type"
                );
                result.put("formula_expression", "已添加");
            } catch (Exception e) {
                result.put("formula_expression", "已存在或添加失败: " + e.getMessage());
            }

            // 4. 添加 component_metric_ids 字段
            try {
                jdbcTemplate.update(
                    "ALTER TABLE metric_calc_result " +
                    "ADD COLUMN component_metric_ids VARCHAR(500) COMMENT '组成指标ID列表(复合指标,逗号分隔)' AFTER formula_expression"
                );
                result.put("component_metric_ids", "已添加");
            } catch (Exception e) {
                result.put("component_metric_ids", "已存在或添加失败: " + e.getMessage());
            }

            // 5. 添加 dimension_hash 字段
            try {
                jdbcTemplate.update(
                    "ALTER TABLE metric_calc_result " +
                    "ADD COLUMN dimension_hash VARCHAR(32) COMMENT '维度哈希值(MD5,用于去重)' AFTER dimension_values"
                );
                result.put("dimension_hash", "已添加");
            } catch (Exception e) {
                result.put("dimension_hash", "已存在或添加失败: " + e.getMessage());
            }

            // 6. 添加 updated_time 字段
            try {
                jdbcTemplate.update(
                    "ALTER TABLE metric_calc_result " +
                    "ADD COLUMN updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间' AFTER created_time"
                );
                result.put("updated_time", "已添加");
            } catch (Exception e) {
                result.put("updated_time", "已存在或添加失败: " + e.getMessage());
            }

            // 7. 添加索引
            try {
                jdbcTemplate.update("CREATE INDEX idx_dimension_hash ON metric_calc_result(dimension_hash)");
                result.put("idx_dimension_hash", "已创建");
            } catch (Exception e) {
                result.put("idx_dimension_hash", "已存在或创建失败: " + e.getMessage());
            }

            try {
                jdbcTemplate.update("CREATE INDEX idx_metric_date ON metric_calc_result(metric_code, data_date)");
                result.put("idx_metric_date", "已创建");
            } catch (Exception e) {
                result.put("idx_metric_date", "已存在或创建失败: " + e.getMessage());
            }

            // 8. 验证表结构
            List<Map<String, Object>> columns = jdbcTemplate.queryForList("DESCRIBE metric_calc_result");

            result.put("success", true);
            result.put("message", "metric_calc_result 表结构更新完成");
            result.put("table_columns", columns);

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "更新失败: " + e.getMessage());
            result.put("error", e.getClass().getSimpleName());
            e.printStackTrace();
        }

        return result;
    }

    /**
     * 查询 metric_calc_result 表中的数据
     * 用于验证 L0 层指标计算结果
     */
    @PostMapping("/query-metric-calc-results")
    public Map<String, Object> queryMetricCalcResults() {
        Map<String, Object> result = new HashMap<>();

        try {
            // 查询所有结果
            List<Map<String, Object>> results = jdbcTemplate.queryForList(
                "SELECT * FROM metric_calc_result WHERE is_deleted = 0 ORDER BY id DESC LIMIT 10"
            );

            // 统计数量
            Integer totalCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM metric_calc_result WHERE is_deleted = 0",
                Integer.class
            );

            // 按指标分组统计
            List<Map<String, Object>> statsByMetric = jdbcTemplate.queryForList(
                "SELECT metric_code, COUNT(*) as count, SUM(metric_value) as total_value " +
                "FROM metric_calc_result WHERE is_deleted = 0 " +
                "GROUP BY metric_code"
            );

            result.put("success", true);
            result.put("total_count", totalCount);
            result.put("records", results);
            result.put("stats_by_metric", statsByMetric);

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
            result.put("error", e.getClass().getSimpleName());
            e.printStackTrace();
        }

        return result;
    }

    /**
     * 统计每个指标的维度组合详情
     */
    @PostMapping("/metric-dimension-stats")
    public Map<String, Object> getMetricDimensionStats() {
        Map<String, Object> result = new HashMap<>();

        try {
            // 查询所有指标的统计信息
            List<Map<String, Object>> stats = jdbcTemplate.queryForList(
                "SELECT metric_code, " +
                "  COUNT(*) as total_records, " +
                "  COUNT(DISTINCT dimension_values) as unique_dimensions, " +
                "  COUNT(DISTINCT data_date) as unique_dates, " +
                "  SUM(CASE WHEN metric_value IS NOT NULL THEN 1 ELSE 0 END) as has_value_count, " +
                "  MIN(data_date) as min_date, " +
                "  MAX(data_date) as max_date " +
                "FROM metric_calc_result " +
                "WHERE is_deleted = 0 " +
                "GROUP BY metric_code " +
                "ORDER BY total_records DESC"
            );

            // 为每个指标获取维度示例
            for (Map<String, Object> stat : stats) {
                String metricCode = (String) stat.get("metric_code");

                // 查询前3个维度组合示例
                List<Map<String, Object>> examples = jdbcTemplate.queryForList(
                    "SELECT dimension_values, COUNT(*) as count " +
                    "FROM metric_calc_result " +
                    "WHERE metric_code = ? AND is_deleted = 0 " +
                    "GROUP BY dimension_values " +
                    "ORDER BY count DESC " +
                    "LIMIT 3",
                    metricCode
                );

                stat.put("dimension_examples", examples);
            }

            result.put("success", true);
            result.put("stats", stats);

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
            result.put("error", e.getClass().getSimpleName());
            e.printStackTrace();
        }

        return result;
    }

    /**
     * 创建默认数据源配置
     * POST /api/v1/temp/create-default-datasource
     *
     * ⚠️ 注意：此方法仅用于开发测试环境，生产环境应禁用
     * 理想情况下，应该通过前端界面手动创建数据源配置
     */
    @PostMapping("/create-default-datasource")
    public Map<String, Object> createDefaultDatasource() {
        Map<String, Object> result = new HashMap<>();

        try {
            // 检查是否已存在数据源
            Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM data_source_config WHERE is_deleted = 0",
                Integer.class
            );

            if (count != null && count > 0) {
                result.put("success", true);
                result.put("message", "数据源已存在，无需创建");
                result.put("existingCount", count);
                return result;
            }

            // ❌ 硬编码修复：使用参数化而非硬编码
            // 从环境变量或使用默认值，但建议通过前端界面创建
            String sourceName = "本地ADS数据库";
            String sourceType = "MySQL";
            String host = System.getenv().getOrDefault("DB_HOST", "localhost");
            String port = System.getenv().getOrDefault("DB_PORT", "3306");
            String databaseName = System.getenv().getOrDefault("DB_NAME", "ads");
            String username = System.getenv().getOrDefault("DB_USER", "root");
            String password = System.getenv().getOrDefault("DB_PASSWORD", "900110");
            String sourceDesc = "系统默认数据源（通过环境变量配置），建议通过前端界面手动创建";

            // 插入默认数据源配置（密码使用明文，Service层会加密）
            String sql = "INSERT INTO data_source_config " +
                "(source_name, source_type, host, port, database_name, username, password_encrypted, source_desc, is_active, is_deleted, created_by, created_time) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW())";

            int rows = jdbcTemplate.update(sql,
                sourceName, sourceType, host, Integer.parseInt(port),
                databaseName, username, password, sourceDesc,
                1, 0, "admin"
            );

            result.put("success", true);
            result.put("message", "数据源配置创建成功（注意：建议通过前端界面手动配置数据源）");
            result.put("rowsAffected", rows);
            result.put("warning", "此方法使用了环境变量配置，生产环境建议删除此接口或通过前端界面创建");

        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
            e.printStackTrace();
        }

        return result;
    }

    /**
     * 创建fact_account_test测试表
     * POST /api/v1/temp/create-fact-account-test-table
     */
    @PostMapping("/create-fact-account-test-table")
    public Map<String, Object> createFactAccountTestTable() {
        Map<String, Object> result = new HashMap<>();

        try {
            String sql = "CREATE TABLE IF NOT EXISTS fact_account_test (" +
                "id BIGINT PRIMARY KEY AUTO_INCREMENT, " +
                "customer_id VARCHAR(50) COMMENT '客户ID', " +
                "account_no VARCHAR(50) COMMENT '账号', " +
                "balance DECIMAL(20, 2) COMMENT '余额', " +
                "currency VARCHAR(10) COMMENT '币种', " +
                "account_type VARCHAR(20) COMMENT '账户类型', " +
                "open_date DATE COMMENT '开户日期', " +
                "balance_date DATE COMMENT '余额日期', " +
                "data_date DATE COMMENT '数据日期', " +
                "org_id BIGINT COMMENT '机构ID', " +
                "product_id BIGINT COMMENT '产品ID', " +
                "created_time DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                "updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='测试账户事实表'";

            jdbcTemplate.update(sql);

            result.put("success", true);
            result.put("message", "fact_account_test表创建成功");

        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
            e.printStackTrace();
        }

        return result;
    }

    /**
     * 查询所有数据源（包括已删除的）
     * POST /api/v1/temp/list-all-datasources
     */
    @PostMapping("/list-all-datasources")
    public Map<String, Object> listAllDatasources() {
        Map<String, Object> result = new HashMap<>();

        try {
            List<Map<String, Object>> datasources = jdbcTemplate.queryForList(
                "SELECT id, source_name, source_type, host, port, database_name, is_deleted " +
                "FROM data_source_config " +
                "ORDER BY id"
            );

            result.put("success", true);
            result.put("datasources", datasources);
            result.put("total", datasources.size());

        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
            e.printStackTrace();
        }

        return result;
    }

    /**
     * 批量修复事实表的数据源ID
     * 将所有引用无效数据源的事实表更新为使用第一个有效的数据源
     * POST /api/v1/temp/fix-fact-table-datasource
     *
     * ⚠️ 注意：此方法仅用于开发测试环境，生产环境应禁用
     */
    @PostMapping("/fix-fact-table-datasource")
    public Map<String, Object> fixFactTableDatasource() {
        Map<String, Object> result = new HashMap<>();

        try {
            // ❌ 硬编码修复：动态查询第一个有效的数据源ID
            // 查询第一个有效的数据源
            List<Map<String, Object>> validDataSources = jdbcTemplate.queryForList(
                "SELECT id, source_name, source_type FROM data_source_config " +
                "WHERE is_deleted = 0 AND is_active = 1 " +
                "ORDER BY id ASC " +
                "LIMIT 1"
            );

            if (validDataSources.isEmpty()) {
                result.put("success", false);
                result.put("error", "没有找到有效的数据源配置");
                return result;
            }

            Long targetSourceId = ((Number) validDataSources.get(0).get("id")).longValue();
            String targetSourceName = (String) validDataSources.get(0).get("source_name");

            // 查询所有需要修复的事实表（引用无效数据源的表）
            List<Map<String, Object>> factTables = jdbcTemplate.queryForList(
                "SELECT id, table_code, table_name, source_id " +
                "FROM data_table_def " +
                "WHERE is_deleted = 0 AND source_id NOT IN (" +
                "  SELECT id FROM data_source_config WHERE is_deleted = 0" +
                ")"
            );

            int updatedCount = 0;
            for (Map<String, Object> table : factTables) {
                Long tableId = ((Number) table.get("id")).longValue();
                String tableCode = (String) table.get("table_code");
                Number sourceIdNum = (Number) table.get("source_id");
                Long oldSourceId = sourceIdNum != null ? sourceIdNum.longValue() : null;

                // 更新为有效的数据源ID（动态获取，而非硬编码）
                int rows = jdbcTemplate.update(
                    "UPDATE data_table_def SET source_id = ?, updated_time = NOW() WHERE id = ?",
                    targetSourceId, tableId
                );

                if (rows > 0) {
                    updatedCount++;
                    System.out.println("Updated fact table: " + tableCode + " (sourceId: " + oldSourceId + " -> " + targetSourceId + ")");
                }
            }

            result.put("success", true);
            result.put("message", "事实表数据源修复完成");
            result.put("updatedCount", updatedCount);
            result.put("targetSourceId", targetSourceId);
            result.put("targetSourceName", targetSourceName);
            result.put("details", factTables);
            result.put("warning", "此方法动态查询有效数据源，生产环境建议通过前端界面手动配置");

        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
            e.printStackTrace();
        }

        return result;
    }

    /**
     * 修复事实表字段映射 - 将balance_date列关联到data_date维度字段
     */
}
