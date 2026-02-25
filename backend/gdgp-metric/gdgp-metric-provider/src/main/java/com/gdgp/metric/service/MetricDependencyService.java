package com.gdgp.metric.service;

import com.gdgp.metric.entity.MetricBaseInfo;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 指标依赖关系管理服务
 */
public interface MetricDependencyService {

    /**
     * 构建指标依赖图
     * @return Map<指标编码, 依赖的指标编码列表>
     */
    Map<String, Set<String>> buildDependencyGraph();

    /**
     * 计算指标层级顺序（拓扑排序）
     * @return 按层级分组的指标列表，L0在index 0，L1在index 1，以此类推
     */
    List<List<String>> calculateLayerOrder();

    /**
     * 检测循环依赖
     * @param metricCode 起始指标编码
     * @return 如果存在循环依赖，返回循环路径；否则返回null
     */
    List<String> detectCircularDependency(String metricCode);

    /**
     * 获取指标的所有依赖（直接和间接）
     * @param metricCode 指标编码
     * @return 所有依赖的指标编码集合
     */
    Set<String> getAllDependencies(String metricCode);

    /**
     * 获取指标层级
     * @param metricCode 指标编码
     * @return 层级（0=L0, 1=L1, ...）
     */
    int getMetricLevel(String metricCode);

    /**
     * 刷新依赖图缓存
     */
    void refreshDependencyCache();
}
