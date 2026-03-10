package com.gdgp.metric.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 数据库修复临时控制器
 * 用于执行表结构修复 SQL
 *
 * @author Claude Code
 * @since 2026-03-10
 */
@RestController
@RequestMapping("/v1/admin/db-fix")
public class DatabaseFixController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * 修复 metric_calc_result 表的审计字段
     *
     * POST /v1/admin/db-fix/fix-calc-result
     */
    @PostMapping("/fix-calc-result")
    public Map<String, Object> fixCalcResultTable() {
        try {
            // 检查当前表结构
            List<Map<String, Object>> columns = jdbcTemplate.queryForList("SHOW COLUMNS FROM metric_calc_result WHERE Field = 'updated_by'");

            if (!columns.isEmpty()) {
                return Map.of(
                    "success", true,
                    "message", "updated_by 字段已存在，无需修复",
                    "timestamp", System.currentTimeMillis()
                );
            }

            // 执行修复 SQL - 分步添加每个字段
            String[] sqlStatements = {
                "ALTER TABLE metric_calc_result ADD COLUMN created_by VARCHAR(50) NULL COMMENT '创建人'",
                "ALTER TABLE metric_calc_result ADD COLUMN updated_by VARCHAR(50) NULL COMMENT '更新人'",
                "ALTER TABLE metric_calc_result ADD COLUMN created_time DATETIME NULL COMMENT '创建时间'",
                "ALTER TABLE metric_calc_result ADD COLUMN updated_time DATETIME NULL COMMENT '更新时间'",
                "ALTER TABLE metric_calc_result ADD COLUMN is_deleted TINYINT DEFAULT 0 COMMENT '逻辑删除'"
            };

            for (String sql : sqlStatements) {
                try {
                    jdbcTemplate.execute(sql);
                } catch (Exception e) {
                    // 忽略字段已存在的错误
                    if (!e.getMessage().contains("Duplicate column")) {
                        throw e;
                    }
                }
            }

            // 添加索引
            String[] indexStatements = {
                "CREATE INDEX idx_created_time ON metric_calc_result(created_time)",
                "CREATE INDEX idx_updated_time ON metric_calc_result(updated_time)",
                "CREATE INDEX idx_created_by ON metric_calc_result(created_by)",
                "CREATE INDEX idx_updated_by ON metric_calc_result(updated_by)",
                "CREATE INDEX idx_is_deleted ON metric_calc_result(is_deleted)"
            };

            int indexCreated = 0;
            for (String sql : indexStatements) {
                try {
                    jdbcTemplate.execute(sql);
                    indexCreated++;
                } catch (Exception e) {
                    // 忽略索引已存在的错误
                    if (!e.getMessage().contains("Duplicate key name")) {
                        // 非关键错误，记录但继续
                        System.err.println("Warning: " + e.getMessage());
                    }
                }
            }

            return Map.of(
                "success", true,
                "message", "metric_calc_result 表审计字段添加完成（添加了 5 个字段和 " + indexCreated + " 个索引）",
                "timestamp", System.currentTimeMillis()
            );

        } catch (Exception e) {
            return Map.of(
                "success", false,
                "message", "修复失败: " + e.getMessage(),
                "error", e.getClass().getSimpleName(),
                "timestamp", System.currentTimeMillis()
            );
        }
    }

    /**
     * 修复 fact_subject_balance 表的 BALANCE_DT 字段类型
     * 从 VARCHAR(10) 修改为 DATE
     *
     * POST /v1/admin/db-fix/fix-balance-dt
     */
    @PostMapping("/fix-balance-dt")
    public Map<String, Object> fixBalanceDtFieldType() {
        try {
            // 检查当前字段类型
            List<Map<String, Object>> columns = jdbcTemplate.queryForList(
                "SHOW COLUMNS FROM fact_subject_balance WHERE Field = 'BALANCE_DT'"
            );

            if (columns.isEmpty()) {
                return Map.of(
                    "success", false,
                    "message", "BALANCE_DT 字段不存在",
                    "timestamp", System.currentTimeMillis()
                );
            }

            String currentType = (String) columns.get(0).get("Type");
            System.out.println("[DEBUG] Current BALANCE_DT type: " + currentType);

            // 检查是否已经是 DATE 类型
            if (currentType.equalsIgnoreCase("date")) {
                return Map.of(
                    "success", true,
                    "message", "BALANCE_DT 字段已经是 DATE 类型，无需修改",
                    "currentType", currentType,
                    "timestamp", System.currentTimeMillis()
                );
            }

            // 执行类型修改
            String alterSql = "ALTER TABLE fact_subject_balance MODIFY COLUMN BALANCE_DT DATE COMMENT '余额日期'";
            jdbcTemplate.execute(alterSql);

            // 验证修改结果
            List<Map<String, Object>> newColumns = jdbcTemplate.queryForList(
                "SHOW COLUMNS FROM fact_subject_balance WHERE Field = 'BALANCE_DT'"
            );
            String newType = (String) newColumns.get(0).get("Type");

            return Map.of(
                "success", true,
                "message", "BALANCE_DT 字段类型已成功修改",
                "previousType", currentType,
                "newType", newType,
                "timestamp", System.currentTimeMillis()
            );

        } catch (Exception e) {
            e.printStackTrace();
            return Map.of(
                "success", false,
                "message", "修改失败: " + e.getMessage(),
                "error", e.getClass().getSimpleName(),
                "timestamp", System.currentTimeMillis()
            );
        }
    }

    /**
     * 检查表结构
     *
     * GET /v1/admin/db-fix/check-table?table=metric_calc_result
     */
    @PostMapping("/check-table")
    public Map<String, Object> checkTableStructure(String table) {
        try {
            List<Map<String, Object>> columns = jdbcTemplate.queryForList("DESCRIBE " + table);

            return Map.of(
                "success", true,
                "table", table,
                "columns", columns,
                "columnCount", columns.size(),
                "timestamp", System.currentTimeMillis()
            );
        } catch (Exception e) {
            return Map.of(
                "success", false,
                "message", "检查失败: " + e.getMessage(),
                "error", e.getClass().getSimpleName(),
                "timestamp", System.currentTimeMillis()
            );
        }
    }
}
