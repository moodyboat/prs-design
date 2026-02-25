package com.gdgp.metric.service;

import com.gdgp.metric.entity.MetricDimension;
import java.util.List;

/**
 * 指标维度绑定Service（已废弃）
 * 数据现在存储在 metric_base_info.dimensions JSON字段中
 * 此接口仅为向后兼容保留，建议直接操作 MetricBaseInfo
 */
@Deprecated
public interface MetricDimensionService {

    /**
     * 批量保存维度
     */
    void batchSave(String metricCode, List<String> dimTableCodes);

    /**
     * 根据指标编码查询维度列表
     */
    List<MetricDimension> listByMetricCode(String metricCode);

    /**
     * 删除指标的所有维度
     */
    void deleteByMetricCode(String metricCode);

    /**
     * 计算并保存公共维度（复合指标）
     */
    List<String> calculateAndSaveCommonDimensions(String compoundMetricCode, List<String> componentMetricCodes);

    /**
     * 获取公共维度（不保存）
     */
    List<String> getCommonDimensions(String compoundMetricCode, List<String> componentMetricCodes);
}
