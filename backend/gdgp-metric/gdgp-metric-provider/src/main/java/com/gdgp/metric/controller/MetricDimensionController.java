package com.gdgp.metric.controller;

import com.gdgp.metric.service.MetricBaseInfoService;
import com.gdgp.metric.service.MetricDimensionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 指标维度绑定Controller
 */
@Api(tags = "指标维度管理")
@RestController
@RequestMapping("/v1/metric/dimension")
public class MetricDimensionController {

    private static final Logger log = LoggerFactory.getLogger(MetricDimensionController.class);

    @Autowired
    private MetricDimensionService metricDimensionService;

    @Autowired
    private MetricBaseInfoService metricBaseInfoService;

    /**
     * 查询指标的维度列表
     */
    @ApiOperation(value = "查询指标维度列表", notes = "获取指定指标绑定的所有维度")
    @GetMapping("/list")
    public List<String> list(
            @ApiParam(value = "指标编码", required = true, example = "M_LOAN_BALANCE")
            @RequestParam String metricCode) {
        return metricBaseInfoService.getMetricDimensions(metricCode);
    }

    /**
     * 批量保存维度绑定
     */
    @ApiOperation(value = "批量保存维度绑定", notes = "为指标批量绑定维度")
    @PostMapping("/batch-save")
    public ResponseEntity<Map<String, Object>> batchSave(
            @ApiParam(value = "指标编码", required = true)
            @RequestParam String metricCode,
            @ApiParam(value = "维度字段编码列表", required = true)
            @RequestBody List<String> dimFieldCodes) {
        try {
            log.info("Batch saving dimensions for metric: {}, dimensions: {}", metricCode, dimFieldCodes);
            metricDimensionService.batchSave(metricCode, dimFieldCodes);
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "维度绑定保存成功");
            result.put("metricCode", metricCode);
            result.put("dimensionCount", dimFieldCodes.size());
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Failed to batch save dimensions for metric: {}", metricCode, e);
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "保存失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * 计算并保存公共维度（复合指标）
     */
    @ApiOperation(value = "计算公共维度", notes = "计算复合指标的公共维度并保存")
    @PostMapping("/calculate-common")
    public ResponseEntity<Map<String, Object>> calculateCommonDimensions(
            @ApiParam(value = "复合指标编码", required = true)
            @RequestParam String compoundMetricCode,
            @ApiParam(value = "组件指标编码列表", required = true)
            @RequestBody List<String> componentMetricCodes) {
        try {
            log.info("Calculating common dimensions for compound metric: {}", compoundMetricCode);
            List<String> commonDimensions = metricDimensionService.calculateAndSaveCommonDimensions(
                    compoundMetricCode, componentMetricCodes);
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("dimensions", commonDimensions);
            result.put("count", commonDimensions.size());
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Failed to calculate common dimensions for: {}", compoundMetricCode, e);
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "计算失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * 获取公共维度（不保存）
     */
    @ApiOperation(value = "获取公共维度", notes = "获取复合指标的公共维度但不保存")
    @PostMapping("/get-common")
    public ResponseEntity<Map<String, Object>> getCommonDimensions(
            @ApiParam(value = "复合指标编码", required = true)
            @RequestParam String compoundMetricCode,
            @ApiParam(value = "组件指标编码列表", required = true)
            @RequestBody List<String> componentMetricCodes) {
        try {
            log.info("Getting common dimensions for compound metric: {}", compoundMetricCode);
            List<String> commonDimensions = metricDimensionService.getCommonDimensions(
                    compoundMetricCode, componentMetricCodes);
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("dimensions", commonDimensions);
            result.put("count", commonDimensions.size());
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Failed to get common dimensions for: {}", compoundMetricCode, e);
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "获取失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
}
