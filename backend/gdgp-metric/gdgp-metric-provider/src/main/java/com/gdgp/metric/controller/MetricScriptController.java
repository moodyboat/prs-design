package com.gdgp.metric.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gdgp.metric.entity.MetricLayerScript;
import com.gdgp.metric.entity.MetricScript;
import com.gdgp.metric.service.DistributedLockService;
import com.gdgp.metric.service.MetricDependencyService;
import com.gdgp.metric.service.MetricScriptService;
import com.gdgp.metric.service.ScriptGenerationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 指标脚本管理Controller（单指标粒度）
 *
 * 职责：
 * - 管理单个指标的计算脚本（CRUD）
 * - 单指标粒度的脚本生成和执行
 * - 查看指标依赖关系和层级顺序
 *
 * 使用场景：
 * 1. 开发调试：查看/修改单个指标的SQL脚本
 * 2. 脚本测试：单独执行某个指标的脚本
 * 3. 依赖分析：查看指标间的依赖关系图
 *
 * 与 MetricLayerScriptController 的区别：
 * - 本Controller：单指标粒度，适合开发调试
 * - MetricLayerScriptController：层级粒度（L0/L1/L2...），适合生产调度
 *
 * @see MetricLayerScriptController 批量层级脚本执行
 */
@RestController
@RequestMapping("/v1/metric/script")
public class MetricScriptController {

    @Autowired
    private MetricScriptService metricScriptService;

    @Autowired
    private DistributedLockService distributedLockService;

    @Autowired
    private ScriptGenerationService scriptGenerationService;

    @Autowired
    private MetricDependencyService dependencyService;

    @Autowired
    private com.gdgp.metric.service.MetricBaseInfoService metricBaseInfoService;

    @GetMapping("/list")
    public IPage<MetricScript> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String scriptCode,
            @RequestParam(required = false) String scriptName,
            @RequestParam(required = false) Integer metricLevel) {
        Page<MetricScript> page = new Page<>(current, size);
        LambdaQueryWrapper<MetricScript> wrapper = new LambdaQueryWrapper<>();

        // 添加查询条件
        if (scriptCode != null && !scriptCode.isEmpty()) {
            wrapper.like(MetricScript::getScriptCode, scriptCode);
        }
        if (scriptName != null && !scriptName.isEmpty()) {
            wrapper.like(MetricScript::getScriptName, scriptName);
        }
        if (metricLevel != null) {
            wrapper.eq(MetricScript::getMetricLevel, metricLevel);
        }

        // 按创建时间倒序
        wrapper.orderByDesc(MetricScript::getCreatedTime);

        return metricScriptService.page(page, wrapper);
    }

    @GetMapping("/{id}")
    public MetricScript getById(@PathVariable Long id) {
        return metricScriptService.getById(id);
    }

    @PostMapping
    public boolean create(@RequestBody MetricScript script) {
        // 计算脚本哈希
        String hash = metricScriptService.calculateScriptHash(script.getScriptContent());
        script.setScriptHash(hash);
        return metricScriptService.save(script);
    }

    @PutMapping
    public boolean update(@RequestBody MetricScript script) {
        // 更新时重新计算哈希
        String hash = metricScriptService.calculateScriptHash(script.getScriptContent());
        script.setScriptHash(hash);
        return metricScriptService.updateById(script);
    }

    @DeleteMapping("/{id}")
    public boolean delete(@PathVariable Long id) {
        return metricScriptService.removeById(id);
    }

    @PostMapping("/auto-generate/{metricCode}")
    public String autoGenerate(@PathVariable String metricCode) {
        return metricScriptService.autoGenerateScript(metricCode);
    }

    @PostMapping("/execute/{scriptCode}")
    public boolean execute(@PathVariable String scriptCode) {
        // 生成锁key
        String lockKey = distributedLockService.generateScriptLockKey(scriptCode);

        // 尝试获取锁
        boolean locked = distributedLockService.tryLock(lockKey);
        if (!locked) {
            throw new RuntimeException("脚本正在执行中，请勿重复提交");
        }

        try {
            // 执行脚本
            return metricScriptService.executeScript(scriptCode);
        } finally {
            // 释放锁
            distributedLockService.unlock(lockKey);
        }
    }

    /**
     * 生成并保存指标脚本
     * 用于为L1+复合指标生成并保存脚本到metric_script表
     */
    @PostMapping("/generate-and-save/{metricCode}")
    public Map<String, Object> generateAndSaveScript(@PathVariable String metricCode) {
        Map<String, Object> result = new HashMap<>();

        try {
            // 1. 生成SQL
            String sql = scriptGenerationService.generateMetricSql(metricCode);

            // 2. 查询指标信息
            com.gdgp.metric.entity.MetricBaseInfo metric =
                metricBaseInfoService.lambdaQuery()
                    .eq(com.gdgp.metric.entity.MetricBaseInfo::getMetricCode, metricCode)
                    .one();

            if (metric == null) {
                result.put("success", false);
                result.put("message", "指标不存在: " + metricCode);
                return result;
            }

            // 3. 检查是否已存在脚本（获取最新的一条）
            MetricScript existing = metricScriptService.lambdaQuery()
                    .eq(MetricScript::getMetricCode, metricCode)
                    .orderByDesc(MetricScript::getCreatedTime)
                    .last("LIMIT 1")
                    .one();

            if (existing != null) {
                // 更新SQL内容
                existing.setScriptContent(sql);
                existing.setUpdatedTime(java.time.LocalDateTime.now());
                metricScriptService.updateById(existing);
                result.put("action", "updated");
            } else {
                // 创建新脚本记录
                MetricScript script = new MetricScript();
                script.setScriptCode("SCRIPT_" + metricCode + "_" + System.currentTimeMillis());
                script.setScriptName("指标-" + metric.getMetricName());
                script.setMetricCode(metricCode);
                script.setMetricLevel(metric.getMetricLevel());
                script.setScriptContent(sql);
                script.setScriptType("AUTO");
                script.setIsActive(1);
                script.setCreatedBy("system");
                script.setCreatedTime(java.time.LocalDateTime.now());
                script.setIsDeleted(0);

                metricScriptService.save(script);
                result.put("action", "created");
            }

            result.put("success", true);
            result.put("metricCode", metricCode);
            result.put("metricLevel", metric.getMetricLevel());
            result.put("scriptLength", sql.length());

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "生成脚本失败: " + e.getMessage());
            result.put("error", e.getClass().getSimpleName());
        }

        return result;
    }

    /**
     * 批量生成所有指标的脚本
     * 为所有没有脚本的指标生成并保存脚本
     */
    @PostMapping("/generate-all-metrics")
    public Map<String, Object> generateAllMetricScripts(
            @RequestParam(required = false, defaultValue = "false") boolean forceRegenerate) {

        Map<String, Object> result = new HashMap<>();

        try {
            // 1. 查询所有启用的指标
            List<com.gdgp.metric.entity.MetricBaseInfo> allMetrics =
                metricBaseInfoService.lambdaQuery()
                    .eq(com.gdgp.metric.entity.MetricBaseInfo::getIsActive, 1)
                    .eq(com.gdgp.metric.entity.MetricBaseInfo::getIsDeleted, 0)
                    .list();

            int total = allMetrics.size();
            int success = 0;
            int failed = 0;
            int skipped = 0;
            List<String> errorMetrics = new java.util.ArrayList<>();

            for (com.gdgp.metric.entity.MetricBaseInfo metric : allMetrics) {
                try {
                    // 检查是否已存在脚本
                    long count = metricScriptService.lambdaQuery()
                            .eq(MetricScript::getMetricCode, metric.getMetricCode())
                            .count();

                    if (count > 0 && !forceRegenerate) {
                        skipped++;
                        continue;
                    }

                    // 生成并保存脚本
                    Map<String, Object> genResult = generateAndSaveScript(metric.getMetricCode());

                    if (Boolean.TRUE.equals(genResult.get("success"))) {
                        success++;
                    } else {
                        failed++;
                        errorMetrics.add(metric.getMetricCode() + ": " + genResult.get("message"));
                    }

                } catch (Exception e) {
                    failed++;
                    errorMetrics.add(metric.getMetricCode() + ": " + e.getMessage());
                }
            }

            result.put("success", true);
            result.put("total", total);
            result.put("success", success);
            result.put("failed", failed);
            result.put("skipped", skipped);
            result.put("errors", errorMetrics);

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "批量生成失败: " + e.getMessage());
            result.put("error", e.getClass().getSimpleName());
        }

        return result;
    }

    /**
     * 生成所有层级脚本
     */
    @PostMapping("/generate-all")
    public List<MetricLayerScript> generateAllScripts() {
        return scriptGenerationService.generateAllScripts();
    }

    /**
     * 查看依赖图
     */
    @GetMapping("/dependency-graph")
    public Map<String, Object> getDependencyGraph() {
        Map<String, Object> result = new HashMap<>();
        result.put("graph", dependencyService.buildDependencyGraph());
        return result;
    }

    /**
     * 查看层级顺序
     */
    @GetMapping("/layer-order")
    public Map<String, Object> getLayerOrder() {
        Map<String, Object> result = new HashMap<>();
        result.put("layers", dependencyService.calculateLayerOrder());
        return result;
    }

    /**
     * 检测循环依赖
     */
    @GetMapping("/check-circular/{metricCode}")
    public Map<String, Object> checkCircularDependency(@PathVariable String metricCode) {
        Map<String, Object> result = new HashMap<>();
        List<String> cycle = dependencyService.detectCircularDependency(metricCode);
        result.put("hasCycle", cycle != null);
        result.put("cyclePath", cycle);
        return result;
    }

    /**
     * 刷新依赖缓存
     */
    @PostMapping("/refresh-dependency")
    public Map<String, Object> refreshDependency() {
        dependencyService.refreshDependencyCache();
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "依赖缓存已刷新");
        return result;
    }
}
