package com.gdgp.metric.service;

import com.gdgp.metric.dto.dimension.*;

import java.util.List;
import java.util.Map;

/**
 * 维度脊柱生成服务接口
 *
 * 核心功能：根据维度配置动态生成维度脊柱SQL
 *
 * 维度脊柱是指由多个维度表CROSS JOIN生成的笛卡尔积，
 * 作为FROM子句在所有指标查询中使用，确保维度完整性。
 */
public interface DimensionSpineService {

    /**
     * 生成维度脊柱SQL
     *
     * @param dimensionCodes 维度字段编码列表（如：["customer_no", "data_date", "product_code"]）
     * @param filters 过滤条件（可选，如：{"data_date": "2026-03-06"}）
     * @return 维度脊柱SQL
     */
    String generateSpineSql(List<String> dimensionCodes, Map<String, Object> filters);

    /**
     * 生成维度脊柱SQL（带预览）
     *
     * @param dimensionCodes 维度字段编码列表
     * @param filters 过滤条件
     * @param previewRows 预览行数
     * @return 预览响应（SQL + 数据 + 执行计划）
     */
    DimensionSpinePreviewResponse generateSpineSqlWithPreview(
            List<String> dimensionCodes,
            Map<String, Object> filters,
            int previewRows
    );

    /**
     * 验证SQL语法
     *
     * @param sql SQL语句
     * @return 验证结果
     */
    SqlValidationResponse validateSql(String sql);

    /**
     * 从配置表生成维度脊柱SQL
     *
     * @param configId 配置ID（metric_dimension表中的ID）
     * @return 维度脊柱SQL
     */
    String generateSpineSqlFromConfig(Long configId);

    /**
     * 格式化SQL
     *
     * @param sql 原始SQL
     * @param indentSpaces 缩进空格数
     * @return 格式化后的SQL
     */
    String formatSql(String sql, int indentSpaces);

    /**
     * 执行SQL预览
     *
     * @param sql 要执行的SQL
     * @param limit 限制返回行数
     * @return 预览结果
     */
    DimensionSpinePreviewResponse executeSqlPreview(String sql, int limit);

    /**
     * 获取SQL执行计划
     *
     * @param sql 要分析的SQL
     * @return 执行计划
     */
    String explainSql(String sql);
}
