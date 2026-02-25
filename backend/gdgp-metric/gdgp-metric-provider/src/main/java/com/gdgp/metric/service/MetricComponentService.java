package com.gdgp.metric.service;

import com.gdgp.metric.entity.MetricComponent;
import java.util.List;

/**
 * 复合指标组件Service（已废弃）
 * 数据现在存储在 metric_base_info.components JSON字段中
 * 此接口仅为向后兼容保留，建议直接操作 MetricBaseInfo
 */
@Deprecated
public interface MetricComponentService {

    /**
     * 根据复合指标编码查询组件列表
     */
    List<MetricComponent> getByCompoundMetricCode(String compoundMetricCode);

    /**
     * 批量保存组件
     */
    void saveComponents(String compoundMetricCode, List<MetricComponent> components);

    /**
     * 删除复合指标的所有组件
     */
    void deleteByCompoundMetricCode(String compoundMetricCode);
}
