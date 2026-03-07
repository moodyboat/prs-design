package com.gdgp.metric.controller;

import com.gdgp.metric.dto.quality.DataQualityCheckRequest;
import com.gdgp.metric.dto.quality.DataQualityCheckResponse;
import com.gdgp.metric.service.DataQualityService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * 数据质量检查 Controller
 */
@Api(tags = "数据质量检查")
@RestController
@RequestMapping("/v1/data-quality")
public class DataQualityController {

    private static final Logger logger = LoggerFactory.getLogger(DataQualityController.class);

    @Autowired
    private DataQualityService dataQualityService;

    /**
     * 执行数据质量检查
     *
     * 支持功能：
     * - 完整性检查：检测空值、缺失值
     * - 重复性检查：检测重复记录
     * - 异常值检查：检测统计异常值（基于标准差）
     * - 新鲜度检查：检测数据延迟、过期数据
     *
     * API端点: POST /v1/data-quality/check
     *
     * @param request 质量检查请求参数
     * @return 质量检查响应
     */
    @ApiOperation(value = "执行数据质量检查", notes = "对指定指标的数据进行质量检查，支持完整性、重复性、异常值、新鲜度四种检查类型")
    @PostMapping("/check")
    public DataQualityCheckResponse checkDataQuality(
            @RequestBody @Valid DataQualityCheckRequest request) {

        logger.info("Received data quality check request for metrics: {}, type: {}",
            request.getMetricCodes(), request.getCheckType());

        DataQualityCheckResponse response = dataQualityService.checkDataQuality(request);

        logger.info("Data quality check completed, overall score: {}", response.getOverallScore());
        return response;
    }
}
