package com.gdgp.metric.service;

import com.gdgp.metric.dto.quality.DataQualityCheckRequest;
import com.gdgp.metric.dto.quality.DataQualityCheckResponse;

/**
 * 数据质量检查服务接口
 */
public interface DataQualityService {

    /**
     * 执行数据质量检查
     *
     * 支持功能：
     * - 完整性检查：检测空值、缺失值
     * - 重复性检查：检测重复记录
     * - 异常值检查：检测统计异常值（基于标准差）
     * - 新鲜度检查：检测数据延迟、过期数据
     *
     * @param request 质量检查请求参数
     * @return 质量检查响应
     */
    DataQualityCheckResponse checkDataQuality(DataQualityCheckRequest request);

    /**
     * 完整性检查
     *
     * @param request 检查请求参数
     * @return 完整性检查结果（作为响应的一部分）
     */
    DataQualityCheckResponse.CompletenessCheck checkCompleteness(DataQualityCheckRequest request);

    /**
     * 重复性检查
     *
     * @param request 检查请求参数
     * @return 重复性检查结果（作为响应的一部分）
     */
    DataQualityCheckResponse.DuplicationCheck checkDuplication(DataQualityCheckRequest request);

    /**
     * 异常值检查
     *
     * @param request 检查请求参数
     * @return 异常值检查结果（作为响应的一部分）
     */
    DataQualityCheckResponse.OutlierCheck checkOutliers(DataQualityCheckRequest request);

    /**
     * 新鲜度检查
     *
     * @param request 检查请求参数
     * @return 新鲜度检查结果（作为响应的一部分）
     */
    DataQualityCheckResponse.FreshnessCheck checkFreshness(DataQualityCheckRequest request);
}
