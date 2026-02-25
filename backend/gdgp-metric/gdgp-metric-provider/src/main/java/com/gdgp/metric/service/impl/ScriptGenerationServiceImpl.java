package com.gdgp.metric.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gdgp.metric.entity.MetricBaseInfo;
import com.gdgp.metric.entity.MetricLayerScript;
import com.gdgp.metric.entity.MetricScript;
import com.gdgp.metric.mapper.MetricBaseInfoMapper;
import com.gdgp.metric.service.MetricDependencyService;
import com.gdgp.metric.service.MetricLayerScriptService;
import com.gdgp.metric.service.MetricScriptService;
import com.gdgp.metric.service.ScriptGenerationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 脚本生成服务实现
 */
@Service
public class ScriptGenerationServiceImpl implements ScriptGenerationService {

    @Autowired
    private MetricDependencyService dependencyService;

    @Autowired
    private MetricLayerScriptService layerScriptService;

    @Autowired
    private MetricBaseInfoServiceImpl baseInfoService;

    @Autowired
    private CompoundMetricSqlGenerator compoundMetricSqlGenerator;

    @Autowired
    private MetricScriptService scriptService;

    @Autowired
    private MetricBaseInfoMapper metricBaseInfoMapper;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    @Transactional
    public List<MetricLayerScript> generateAllScripts() {
        // 1. 刷新依赖关系缓存
        dependencyService.refreshDependencyCache();

        // 2. 获取层级顺序
        List<List<String>> layers = dependencyService.calculateLayerOrder();

        // 3. 生成批次号
        String batchCode = "BATCH_" + System.currentTimeMillis();

        // 4. 为每个层级生成脚本
        List<MetricLayerScript> result = new ArrayList<>();
        for (int layer = 0; layer < layers.size(); layer++) {
            List<String> metricCodes = layers.get(layer);
            if (!metricCodes.isEmpty()) {
                MetricLayerScript layerScript = generateLayerScript(layer, metricCodes, batchCode);
                result.add(layerScript);
            }
        }

        return result;
    }

    @Override
    @Transactional
    public MetricLayerScript generateLayerScript(int layer, List<String> metricCodes, String batchCode) {
        // 1. 生成层级编码
        String layerCode = "LAYER_L" + layer + "_" + System.currentTimeMillis();

        // 2. 为每个指标生成SQL并保存到 metric_script（唯一数据源）
        for (String metricCode : metricCodes) {
            try {
                String sql = generateMetricSql(metricCode);

                // ✅ 保存或更新 metric_script（唯一数据源）
                MetricScript script = new MetricScript();
                script.setScriptCode("SCRIPT_" + metricCode + "_" + System.currentTimeMillis());
                script.setMetricCode(metricCode);
                script.setScriptContent(sql);  // ✅ 脚本内容只存储在这里
                script.setMetricLevel(layer);
                script.setScriptType("AUTO");
                script.setBatchCode(batchCode);
                script.setIsActive(1);
                script.setCreatedBy("system");
                script.setCreatedTime(LocalDateTime.now());
                script.setIsDeleted(0);

                scriptService.save(script);
            } catch (Exception e) {
                throw new RuntimeException("生成指标SQL失败: " + metricCode + ", 错误: " + e.getMessage(), e);
            }
        }

        // 3. 保存层级脚本元数据（不存储脚本内容）
        MetricLayerScript layerScript = new MetricLayerScript();
        layerScript.setLayerCode(layerCode);
        layerScript.setLayerLevel(layer);
        layerScript.setScriptName("L" + layer + "层级脚本");
        // ❌ 不再设置 scriptContent（冗余数据）
        // layerScript.setScriptContent(combinedScript.toString());
        layerScript.setMetricCount(metricCodes.size());
        try {
            layerScript.setMetricCodes(objectMapper.writeValueAsString(metricCodes));
            layerScript.setExecutionOrder(objectMapper.writeValueAsString(metricCodes));  // ✅ 新增：执行顺序
        } catch (JsonProcessingException e) {
            layerScript.setMetricCodes(String.join(",", metricCodes));
            layerScript.setExecutionOrder(String.join(",", metricCodes));
        }
        layerScript.setGenerationBatch(batchCode);
        layerScript.setIsActive(1);
        layerScript.setCreatedBy("system");
        layerScript.setCreatedTime(LocalDateTime.now());
        layerScript.setIsDeleted(0);

        layerScriptService.save(layerScript);

        // 4. 更新 metric_script 表中的 layer_script_id（建立关联）
        List<MetricScript> scripts = scriptService.lambdaQuery()
                .in(MetricScript::getMetricCode, metricCodes)
                .eq(MetricScript::getScriptType, "AUTO")
                .eq(MetricScript::getBatchCode, batchCode)
                .list();

        for (MetricScript script : scripts) {
            script.setLayerScriptId(layerScript.getId());
            scriptService.updateById(script);
        }

        return layerScript;
    }

    @Override
    public String generateMetricSql(String metricCode) {
        // 查询指标类型
        MetricBaseInfo metric = metricBaseInfoMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<MetricBaseInfo>()
                        .eq(MetricBaseInfo::getMetricCode, metricCode)
                        .eq(MetricBaseInfo::getIsDeleted, 0)
        );

        if (metric == null) {
            throw new RuntimeException("指标不存在: " + metricCode);
        }

        // 根据指标类型路由到不同的生成器
        String metricType = metric.getMetricType();
        if ("BASE".equalsIgnoreCase(metricType)) {
            return baseInfoService.generateMetricSql(metricCode);
        } else if ("COMPOUND".equalsIgnoreCase(metricType) || "DERIVED".equalsIgnoreCase(metricType)) {
            // 使用CompoundMetricSqlGenerator生成复合指标SQL
            String formula = metric.getFormulaExpression();
            if (formula == null || formula.isEmpty()) {
                throw new RuntimeException("复合指标缺少公式表达式: " + metricCode);
            }
            return compoundMetricSqlGenerator.generateCompoundMetricSql(metric, formula);
        } else {
            throw new RuntimeException("未知的指标类型: " + metricType);
        }
    }

    @Override
    public List<MetricLayerScript> getLayerScripts(Integer layer) {
        if (layer != null) {
            return layerScriptService.getByLayer(layer);
        }
        return layerScriptService.list();
    }

    @Override
    @Transactional
    public boolean executeLayerScript(String layerCode) {
        MetricLayerScript layerScript = layerScriptService.getByLayerCode(layerCode);
        if (layerScript == null) {
            throw new RuntimeException("层级脚本不存在: " + layerCode);
        }

        // 获取层级脚本中的所有指标
        List<String> metricCodes;
        try {
            metricCodes = objectMapper.readValue(layerScript.getMetricCodes(),
                    objectMapper.getTypeFactory().constructCollectionType(List.class, String.class));
        } catch (JsonProcessingException e) {
            // 如果JSON解析失败，尝试逗号分隔
            metricCodes = List.of(layerScript.getMetricCodes().split(","));
        }

        // 执行每个指标的脚本
        boolean allSuccess = true;
        for (String metricCode : metricCodes) {
            try {
                // 获取最新的脚本
                MetricScript script = scriptService.lambdaQuery()
                        .eq(MetricScript::getMetricCode, metricCode)
                        .eq(MetricScript::getScriptType, "AUTO")
                        .orderByDesc(MetricScript::getCreatedTime)
                        .last("LIMIT 1")
                        .one();

                if (script != null) {
                    boolean success = scriptService.executeScript(script.getScriptCode());
                    if (!success) {
                        allSuccess = false;
                    }
                }
            } catch (Exception e) {
                allSuccess = false;
            }
        }

        return allSuccess;
    }

    @Override
    @Transactional
    public boolean executeAllLayerScripts() {
        // 获取层级顺序
        List<List<String>> layers = dependencyService.calculateLayerOrder();

        // 按层级顺序执行
        for (int layer = 0; layer < layers.size(); layer++) {
            List<String> metricCodes = layers.get(layer);
            if (!metricCodes.isEmpty()) {
                // 获取该层级最新的脚本
                List<MetricLayerScript> layerScripts = layerScriptService.getByLayer(layer);
                if (!layerScripts.isEmpty()) {
                    MetricLayerScript latestScript = layerScripts.get(0);
                    boolean success = executeLayerScript(latestScript.getLayerCode());
                    if (!success) {
                        return false;
                    }
                } else {
                    // 如果没有层级脚本，生成一个
                    String batchCode = "BATCH_" + System.currentTimeMillis();
                    MetricLayerScript newScript = generateLayerScript(layer, metricCodes, batchCode);
                    boolean success = executeLayerScript(newScript.getLayerCode());
                    if (!success) {
                        return false;
                    }
                }
            }
        }

        return true;
    }

    @Override
    public String getLayerScriptContent(String layerCode) {
        // 1. 获取层级元数据
        MetricLayerScript layerScript = layerScriptService.getByLayerCode(layerCode);
        if (layerScript == null) {
            throw new RuntimeException("层级脚本不存在: " + layerCode);
        }

        // 2. 解析指标列表
        List<String> metricCodes;
        try {
            metricCodes = objectMapper.readValue(layerScript.getMetricCodes(),
                    objectMapper.getTypeFactory().constructCollectionType(List.class, String.class));
        } catch (JsonProcessingException e) {
            // 如果JSON解析失败，尝试逗号分隔
            metricCodes = List.of(layerScript.getMetricCodes().split(","));
        }

        // 3. 动态聚合每个指标的脚本（从 metric_script 查询，唯一数据源）
        StringBuilder combinedScript = new StringBuilder();
        combinedScript.append("-- ==========================================\n");
        combinedScript.append("-- 层级脚本: L").append(layerScript.getLayerLevel()).append("\n");
        combinedScript.append("-- 层级编码: ").append(layerScript.getLayerCode()).append("\n");
        combinedScript.append("-- 生成时间: ").append(layerScript.getCreatedTime()).append("\n");
        combinedScript.append("-- 指标数量: ").append(layerScript.getMetricCount()).append("\n");
        combinedScript.append("-- ==========================================\n\n");

        for (int i = 0; i < metricCodes.size(); i++) {
            String metricCode = metricCodes.get(i);

            // ✅ 从 metric_script 查询（唯一数据源）
            MetricScript script = scriptService.lambdaQuery()
                    .eq(MetricScript::getMetricCode, metricCode)
                    .eq(MetricScript::getIsActive, 1)
                    .eq(MetricScript::getIsDeleted, 0)
                    .orderByDesc(MetricScript::getCreatedTime)
                    .last("LIMIT 1")
                    .one();

            if (script != null) {
                combinedScript.append("-- ========== 指标 ").append(i + 1).append(": ").append(metricCode).append(" ==========\n");
                combinedScript.append("-- 脚本编码: ").append(script.getScriptCode()).append("\n");
                combinedScript.append("-- 生成时间: ").append(script.getCreatedTime()).append("\n\n");
                combinedScript.append(script.getScriptContent()).append("\n\n");
            } else {
                combinedScript.append("-- ❌ 指标 ").append(i + 1).append(": ").append(metricCode).append(" 的脚本不存在\n\n");
            }
        }

        return combinedScript.toString();
    }
}
