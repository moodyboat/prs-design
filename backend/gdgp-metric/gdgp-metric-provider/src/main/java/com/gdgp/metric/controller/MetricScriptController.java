package com.gdgp.metric.controller;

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

    @PostMapping("/list")
    public IPage<MetricScript> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<MetricScript> page = new Page<>(current, size);
        return metricScriptService.page(page);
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
