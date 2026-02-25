package com.gdgp.metric.service;

import com.gdgp.metric.entity.MetricLayerScript;
import java.util.List;

/**
 * 脚本生成服务
 */
public interface ScriptGenerationService {

    /**
     * 生成所有层级的脚本
     * @return 生成的层级脚本列表
     */
    List<MetricLayerScript> generateAllScripts();

    /**
     * 生成指定层级的脚本
     * @param layer 层级（0=L0, 1=L1, ...）
     * @param metricCodes 指标编码列表
     * @param batchCode 批次号
     * @return 层级脚本
     */
    MetricLayerScript generateLayerScript(int layer, List<String> metricCodes, String batchCode);

    /**
     * 生成单个指标的SQL脚本
     * @param metricCode 指标编码
     * @return SQL脚本内容
     */
    String generateMetricSql(String metricCode);

    /**
     * 获取层级脚本列表
     * @param layer 层级（可选）
     * @return 层级脚本列表
     */
    List<MetricLayerScript> getLayerScripts(Integer layer);

    /**
     * 执行层级脚本
     * @param layerCode 层级编码
     * @return 执行是否成功
     */
    boolean executeLayerScript(String layerCode);

    /**
     * 执行所有层级脚本（按层级顺序）
     * @return 执行是否成功
     */
    boolean executeAllLayerScripts();

    /**
     * 获取层级脚本内容（动态聚合）
     *
     * 从 metric_script 动态聚合脚本内容，确保总是返回最新版本
     *
     * @param layerCode 层级编码
     * @return 合并后的脚本内容
     */
    String getLayerScriptContent(String layerCode);
}
