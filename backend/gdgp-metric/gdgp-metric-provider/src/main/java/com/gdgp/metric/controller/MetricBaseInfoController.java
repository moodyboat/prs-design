package com.gdgp.metric.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gdgp.metric.entity.MetricBaseInfo;
import com.gdgp.metric.service.MetricBaseInfoService;
import com.gdgp.metric.service.MetricScriptService;
import com.gdgp.metric.service.ScriptGenerationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 指标管理Controller（统一管理基础指标和复合指标）
 */
@RestController
@RequestMapping("/v1/metric/base")
public class MetricBaseInfoController {

    private static final Logger logger = LoggerFactory.getLogger(MetricBaseInfoController.class);

    @Autowired
    private MetricBaseInfoService metricBaseInfoService;

    @Autowired
    private MetricScriptService metricScriptService;

    @Autowired
    private ScriptGenerationService scriptGenerationService;

    /**
     * 查询指标列表（支持按类型过滤）
     */
    @PostMapping("/list")
    public IPage<MetricBaseInfo> list(@RequestBody MetricBaseInfo query) {
        Page<MetricBaseInfo> page = new Page<>(
            query.getCurrent() != null ? query.getCurrent() : 1,
            query.getSize() != null ? query.getSize() : 10
        );
        LambdaQueryWrapper<MetricBaseInfo> wrapper = new LambdaQueryWrapper<>();
        if (org.springframework.util.StringUtils.hasText(query.getMetricCode())) {
            wrapper.like(MetricBaseInfo::getMetricCode, query.getMetricCode());
        }
        if (org.springframework.util.StringUtils.hasText(query.getMetricName())) {
            wrapper.like(MetricBaseInfo::getMetricName, query.getMetricName());
        }
        if (org.springframework.util.StringUtils.hasText(query.getFactTableCode())) {
            wrapper.eq(MetricBaseInfo::getFactTableCode, query.getFactTableCode());
        }
        // 支持按指标类型过滤
        if (org.springframework.util.StringUtils.hasText(query.getMetricType())) {
            wrapper.eq(MetricBaseInfo::getMetricType, query.getMetricType());
        }
        // 支持按指标层级过滤
        if (query.getMetricLevel() != null) {
            wrapper.eq(MetricBaseInfo::getMetricLevel, query.getMetricLevel());
        }
        wrapper.eq(MetricBaseInfo::getIsDeleted, 0);
        wrapper.orderByDesc(MetricBaseInfo::getCreatedTime);
        return metricBaseInfoService.page(page, wrapper);
    }

    /**
     * 根据事实表编码查询指标列表
     */
    @GetMapping("/list-by-fact/{factTableCode}")
    public Object listByFactTable(@PathVariable String factTableCode) {
        return metricBaseInfoService.listByFactTable(factTableCode);
    }

    /**
     * 查询基础指标详情
     */
    @GetMapping("/{id}")
    public MetricBaseInfo getById(@PathVariable Long id) {
        return metricBaseInfoService.getById(id);
    }

    /**
     * 新增或更新指标（Upsert模式）
     *
     * 如果请求体中包含id，则为更新操作；否则为新增操作
     * 支持：基础指标（BASE）和复合指标（COMPOUND/DERIVED）
     *
     * 注意：此接口已合并原有的 POST（创建）和 PUT（更新）功能
     * 前端统一使用此接口，无需区分创建和更新
     */
    @PostMapping
    public boolean upsert(@RequestBody MetricBaseInfo metricBaseInfo) {
        // 提取指标编码和层级（用于后续脚本生成）
        String metricCode = metricBaseInfo.getMetricCode();
        Integer metricLevel = metricBaseInfo.getMetricLevel();

        // 判断是更新还是新增
        boolean isUpdate = metricBaseInfo.getId() != null;

        // 根据指标类型选择不同的方法
        boolean result;
        if ("COMPOUND".equals(metricBaseInfo.getMetricType()) || "DERIVED".equals(metricBaseInfo.getMetricType())) {
            if (isUpdate) {
                result = metricBaseInfoService.updateCompoundMetric(metricBaseInfo);
            } else {
                result = metricBaseInfoService.createCompoundMetric(metricBaseInfo);
            }
        } else {
            if (isUpdate) {
                result = metricBaseInfoService.updateById(metricBaseInfo);
            } else {
                result = metricBaseInfoService.save(metricBaseInfo);
            }
        }

        // 指标保存成功后，自动生成/更新脚本
        if (result && metricCode != null && metricLevel != null) {
            try {
                logger.info("开始自动生成指标脚本: metricCode={}, metricLevel={}", metricCode, metricLevel);

                // 生成SQL
                String sql = scriptGenerationService.generateMetricSql(metricCode);

                // 查询是否已存在脚本
                LambdaQueryWrapper<com.gdgp.metric.entity.MetricScript> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(com.gdgp.metric.entity.MetricScript::getMetricCode, metricCode);
                wrapper.eq(com.gdgp.metric.entity.MetricScript::getMetricLevel, metricLevel);
                com.gdgp.metric.entity.MetricScript existingScript = metricScriptService.getOne(wrapper);

                if (existingScript != null) {
                    // 更新现有脚本
                    existingScript.setScriptContent(sql);
                    metricScriptService.updateById(existingScript);
                    logger.info("更新指标脚本成功: metricCode={}, scriptId={}", metricCode, existingScript.getId());
                } else {
                    // 创建新脚本
                    com.gdgp.metric.entity.MetricScript script = new com.gdgp.metric.entity.MetricScript();
                    script.setMetricCode(metricCode);
                    script.setMetricLevel(metricLevel);
                    script.setScriptContent(sql);
                    metricScriptService.save(script);
                    logger.info("创建指标脚本成功: metricCode={}, metricLevel={}", metricCode, metricLevel);
                }
            } catch (Exception e) {
                // 脚本生成失败不影响指标保存
                logger.error("自动生成指标脚本失败: metricCode=" + metricCode, e);
            }
        }

        return result;
    }

    /**
     * 删除基础指标
     */
    @DeleteMapping("/{id}")
    public boolean delete(@PathVariable Long id) {
        return metricBaseInfoService.removeById(id);
    }

    /**
     * 生成指标SQL
     */
    @GetMapping("/generate-sql/{metricCode}")
    public String generateSql(@PathVariable String metricCode) {
        return metricBaseInfoService.generateMetricSql(metricCode);
    }
}
