package com.gdgp.metric.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gdgp.metric.entity.MetricBaseInfo;
import java.util.List;

public interface MetricBaseInfoService extends IService<MetricBaseInfo> {

    /**
     * 根据指标编码获取指标
     */
    MetricBaseInfo getByCode(String metricCode);

    /**
     * 生成指标SQL
     */
    String generateMetricSql(String metricCode);

    /**
     * 查询基础指标列表（根据事实表编码）
     */
    List<MetricBaseInfo> listByFactTable(String factTableCode);

    /**
     * 按指标类型查询列表
     * @param metricType 指标类型：BASE, COMPOUND, DERIVED, 或 null（查询全部）
     * @return 指标列表
     */
    List<MetricBaseInfo> listByType(String metricType);

    /**
     * 创建复合指标（包括保存组件信息）
     * @param metric 复合指标信息
     * @return 是否成功
     */
    boolean createCompoundMetric(MetricBaseInfo metric);

    /**
     * 更新复合指标（包括更新组件信息）
     * @param metric 复合指标信息
     * @return 是否成功
     */
    boolean updateCompoundMetric(MetricBaseInfo metric);
}
