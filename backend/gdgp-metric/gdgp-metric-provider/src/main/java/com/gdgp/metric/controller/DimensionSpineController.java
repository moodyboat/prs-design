package com.gdgp.metric.controller;

import com.gdgp.metric.dto.dimension.*;
import com.gdgp.metric.service.DimensionSpineService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 维度脊柱生成Controller
 *
 * 核心功能：
 * 1. 生成维度脊柱SQL
 * 2. 执行SQL预览
 * 3. 验证SQL语法
 * 4. 格式化SQL
 * 5. 获取执行计划
 */
@Api(tags = "维度脊柱生成")
@RestController
@RequestMapping("/v1/dimension/spine")
public class DimensionSpineController {

    private static final Logger logger = LoggerFactory.getLogger(DimensionSpineController.class);

    @Autowired
    private DimensionSpineService dimensionSpineService;

    /**
     * POST /v1/dimension/spine/generate
     * 生成维度脊柱SQL
     */
    @ApiOperation(value = "生成维度脊柱SQL", notes = "根据维度编码列表生成维度脊柱SQL")
    @PostMapping("/generate")
    public DimensionSpineResponse generateSpineSql(
            @ApiParam(value = "生成请求参数", required = true)
            @Valid @RequestBody DimensionSpineRequest request) {

        logger.info("Generating spine SQL for dimensions: {}", request.getDimensionCodes());

        String sql = dimensionSpineService.generateSpineSql(
                request.getDimensionCodes(),
                request.getFilters()
        );

        DimensionSpineResponse response = new DimensionSpineResponse();
        response.setSql(sql);

        logger.info("Generated spine SQL successfully");
        return response;
    }

    /**
     * POST /v1/dimension/spine/generate-with-preview
     * 生成维度脊柱SQL（带预览）
     */
    @ApiOperation(value = "生成维度脊柱SQL（带预览）", notes = "生成SQL并返回预览数据")
    @PostMapping("/generate-with-preview")
    public DimensionSpinePreviewResponse generateSpineSqlWithPreview(
            @ApiParam(value = "生成请求参数", required = true)
            @Valid @RequestBody DimensionSpineRequest request) {

        logger.info("Generating spine SQL with preview for dimensions: {}", request.getDimensionCodes());

        DimensionSpinePreviewResponse response = dimensionSpineService.generateSpineSqlWithPreview(
                request.getDimensionCodes(),
                request.getFilters(),
                100  // 默认预览100行
        );

        logger.info("Generated spine SQL with preview successfully, execution time: {}ms",
                response.getExecutionTime());
        return response;
    }

    /**
     * POST /v1/dimension/spine/validate
     * 验证SQL语法
     */
    @ApiOperation(value = "验证SQL语法", notes = "检查SQL语法的正确性")
    @PostMapping("/validate")
    public SqlValidationResponse validateSql(
            @ApiParam(value = "验证请求参数", required = true)
            @Valid @RequestBody SqlValidationRequest request) {

        logger.info("Validating SQL");

        SqlValidationResponse response = dimensionSpineService.validateSql(request.getSql());

        logger.info("SQL validation result: valid={}", response.getValid());
        return response;
    }

    /**
     * POST /v1/dimension/spine/format
     * 格式化SQL
     */
    @ApiOperation(value = "格式化SQL", notes = "美化SQL输出格式")
    @PostMapping("/format")
    public String formatSql(
            @ApiParam(value = "格式化请求参数", required = true)
            @Valid @RequestBody SqlFormatRequest request) {

        logger.info("Formatting SQL");

        String formattedSql = dimensionSpineService.formatSql(
                request.getSql(),
                request.getIndentSpaces() != null ? request.getIndentSpaces() : 2
        );

        logger.info("SQL formatted successfully");
        return formattedSql;
    }

    /**
     * GET /v1/dimension/spine/from-config/{configId}
     * 从配置表生成维度脊柱SQL
     */
    @ApiOperation(value = "从配置表生成维度脊柱SQL", notes = "根据已保存的配置ID生成SQL")
    @GetMapping("/from-config/{configId}")
    public DimensionSpineResponse generateSpineSqlFromConfig(
            @ApiParam(value = "配置ID", required = true, example = "1")
            @PathVariable Long configId) {

        logger.info("Generating spine SQL from config: {}", configId);

        String sql = dimensionSpineService.generateSpineSqlFromConfig(configId);

        DimensionSpineResponse response = new DimensionSpineResponse();
        response.setSql(sql);

        logger.info("Generated spine SQL from config successfully");
        return response;
    }

    /**
     * POST /v1/dimension/spine/preview
     * 执行SQL预览
     */
    @ApiOperation(value = "执行SQL预览", notes = "执行SQL并返回预览数据")
    @PostMapping("/preview")
    public DimensionSpinePreviewResponse executeSqlPreview(
            @ApiParam(value = "预览请求参数", required = true)
            @RequestBody DimensionSqlPreviewRequest request) {

        logger.info("Executing SQL preview");

        DimensionSpinePreviewResponse response = dimensionSpineService.executeSqlPreview(
                request.getSql(),
                request.getLimit() != null ? request.getLimit() : 100
        );

        logger.info("SQL preview executed successfully, execution time: {}ms",
                response.getExecutionTime());
        return response;
    }

    /**
     * POST /v1/dimension/spine/explain
     * 获取SQL执行计划
     */
    @ApiOperation(value = "获取SQL执行计划", notes = "使用EXPLAIN分析SQL执行计划")
    @PostMapping("/explain")
    public String explainSql(
            @RequestBody DimensionSqlExplainRequest request) {

        logger.info("Explaining SQL");

        String executionPlan = dimensionSpineService.explainSql(request.getSql());

        logger.info("SQL execution plan generated");
        return executionPlan;
    }

    // ==================== 内部DTO ====================

    /**
     * SQL预览请求DTO（内部使用）
     */
    public static class DimensionSqlPreviewRequest {
        private String sql;
        private Integer limit;

        public String getSql() {
            return sql;
        }

        public void setSql(String sql) {
            this.sql = sql;
        }

        public Integer getLimit() {
            return limit;
        }

        public void setLimit(Integer limit) {
            this.limit = limit;
        }
    }

    /**
     * SQL执行计划请求DTO（内部使用）
     */
    public static class DimensionSqlExplainRequest {
        private String sql;

        public String getSql() {
            return sql;
        }

        public void setSql(String sql) {
            this.sql = sql;
        }
    }
}
