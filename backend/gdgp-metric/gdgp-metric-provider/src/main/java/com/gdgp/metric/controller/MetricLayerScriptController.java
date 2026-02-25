package com.gdgp.metric.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gdgp.metric.entity.MetricLayerScript;
import com.gdgp.metric.service.DistributedLockService;
import com.gdgp.metric.service.MetricLayerScriptService;
import com.gdgp.metric.service.ScriptGenerationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 层级脚本管理Controller（批量层级粒度）
 *
 * 职责：
 * - 管理按层级（L0/L1/L2...）组织的批量脚本
 * - 按依赖顺序批量执行所有层级脚本（L0 → L1 → L2 → ...）
 * - 重新生成所有层级的脚本
 *
 * 使用场景：
 * 1. 生产调度：批量执行所有指标计算（ETL调度）
 * 2. 全量刷新：重新生成所有层级的SQL脚本
 * 3. 层级管理：查看/执行特定层级的脚本
 *
 * 与 MetricScriptController 的区别：
 * - 本Controller：批量层级粒度，适合生产调度
 * - MetricScriptController：单指标粒度，适合开发调试
 *
 * 执行流程：
 * 1. POST /execute-all - 自动按依赖顺序执行所有层级（L0 → L1 → L2...）
 * 2. POST /execute/{layerCode} - 执行指定层级
 * 3. POST /regenerate - 重新生成所有层级脚本
 *
 * @see MetricScriptController 单指标脚本管理
 */
@RestController
@RequestMapping("/v1/metric/layer-script")
public class MetricLayerScriptController {

    @Autowired
    private MetricLayerScriptService layerScriptService;

    @Autowired
    private ScriptGenerationService scriptGenerationService;

    @Autowired
    private DistributedLockService distributedLockService;

    /**
     * 层级脚本列表
     */
    @PostMapping("/list")
    public IPage<MetricLayerScript> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer layer) {

        Page<MetricLayerScript> page = new Page<>(current, size);
        LambdaQueryWrapper<MetricLayerScript> wrapper = new LambdaQueryWrapper<>();

        if (layer != null) {
            wrapper.eq(MetricLayerScript::getLayerLevel, layer);
        }

        wrapper.eq(MetricLayerScript::getIsActive, 1)
               .eq(MetricLayerScript::getIsDeleted, 0)
               .orderByDesc(MetricLayerScript::getCreatedTime);

        return layerScriptService.page(page, wrapper);
    }

    /**
     * 获取层级脚本详情
     */
    @GetMapping("/{id}")
    public MetricLayerScript getById(@PathVariable Long id) {
        return layerScriptService.getById(id);
    }

    /**
     * 根据层级编码获取脚本
     */
    @GetMapping("/code/{layerCode}")
    public MetricLayerScript getByLayerCode(@PathVariable String layerCode) {
        return layerScriptService.getByLayerCode(layerCode);
    }

    /**
     * 执行层级脚本
     */
    @PostMapping("/execute/{layerCode}")
    public Map<String, Object> executeLayerScript(@PathVariable String layerCode) {
        String lockKey = "layer_script:" + layerCode;

        boolean locked = distributedLockService.tryLock(lockKey);
        if (!locked) {
            throw new RuntimeException("层级脚本正在执行中，请勿重复提交");
        }

        try {
            boolean success = scriptGenerationService.executeLayerScript(layerCode);
            Map<String, Object> result = new HashMap<>();
            result.put("success", success);
            result.put("message", success ? "执行成功" : "执行失败");
            return result;
        } finally {
            distributedLockService.unlock(lockKey);
        }
    }

    /**
     * 执行所有层级脚本（按层级顺序：L0→L1→L2...）
     */
    @PostMapping("/execute-all")
    public Map<String, Object> executeAllLayerScripts() {
        String lockKey = "layer_script:execute_all";

        boolean locked = distributedLockService.tryLock(lockKey);
        if (!locked) {
            throw new RuntimeException("层级脚本正在执行中，请勿重复提交");
        }

        try {
            boolean success = scriptGenerationService.executeAllLayerScripts();
            Map<String, Object> result = new HashMap<>();
            result.put("success", success);
            result.put("message", success ? "所有层级脚本执行成功" : "部分层级脚本执行失败");
            return result;
        } finally {
            distributedLockService.unlock(lockKey);
        }
    }

    /**
     * 重新生成层级脚本
     */
    @PostMapping("/regenerate")
    public List<MetricLayerScript> regenerateAllScripts() {
        return scriptGenerationService.generateAllScripts();
    }

    /**
     * 获取指定层级的脚本列表
     */
    @GetMapping("/by-layer/{layer}")
    public List<MetricLayerScript> getByLayer(@PathVariable Integer layer) {
        return layerScriptService.getByLayer(layer);
    }

    /**
     * 获取层级脚本内容（动态聚合）
     *
     * 从 metric_script 动态聚合脚本内容，确保总是返回最新版本。
     * 推荐使用此接口，而不是读取 metric_layer_script.scriptContent（已废弃）。
     *
     * @param layerCode 层级编码
     * @return 合并后的脚本内容
     */
    @GetMapping("/content/{layerCode}")
    public String getLayerScriptContent(@PathVariable String layerCode) {
        return scriptGenerationService.getLayerScriptContent(layerCode);
    }
}
