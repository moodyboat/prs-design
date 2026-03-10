package com.gdgp.metric.listener;

import com.gdgp.metric.event.MetricCreatedEvent;
import com.gdgp.metric.event.MetricUpdatedEvent;
import com.gdgp.metric.event.MetricDeletedEvent;
import com.gdgp.metric.event.ScriptGeneratedEvent;
import com.gdgp.metric.enums.MetricType;
import com.gdgp.metric.entity.MetricScript;
import com.gdgp.metric.service.MetricBaseInfoService;
import com.gdgp.metric.service.MetricScriptService;
import com.gdgp.metric.service.ScriptGenerationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.LocalDateTime;

/**
 * 指标事件监听器
 * <p>
 * 监听指标创建/更新/删除事件，自动生成或删除脚本
 * 使用异步监听，避免影响主业务流程
 * <p>
 * 解耦作用：MetricBaseInfoService不再直接依赖MetricScriptService
 *
 * @author Claude Code
 * @since 2026-03-10
 */
@Component
public class MetricEventListener {

    private static final Logger log = LoggerFactory.getLogger(MetricEventListener.class);

    @Autowired
    private ScriptGenerationService scriptGenerationService;

    @Autowired
    private MetricScriptService metricScriptService;

    @Autowired
    private MetricBaseInfoService metricBaseInfoService;

    /**
     * 监听指标创建事件
     * <p>
     * 使用@TransactionalEventListener确保在事务提交后才执行
     * 如果指标创建失败回滚，不会生成脚本
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleMetricCreated(MetricCreatedEvent event) {
        log.info("🎉 收到指标创建事件: {}", event);

        try {
            String metricCode = event.getMetricCode();
            String metricType = event.getMetricType();

            // 基础指标：自动生成SQL
            if (MetricType.BASE.getCode().equals(metricType)) {
                log.info("开始为L0基础指标生成SQL: {}", metricCode);
                try {
                    String sql = metricBaseInfoService.generateMetricSql(metricCode);
                    log.info("✅ SQL生成成功: {}", metricCode);
                } catch (Exception e) {
                    log.warn("⚠️ SQL生成失败（不影响指标保存）: {} - {}", metricCode, e.getMessage());
                }
            }
            // 复合指标：生成计算脚本
            else if (MetricType.COMPOUND.getCode().equals(metricType) ||
                     MetricType.DERIVED.getCode().equals(metricType)) {
                log.info("开始为L1+复合指标生成SQL: {}", metricCode);
                try {
                    // 复合指标也使用SQL生成
                    metricBaseInfoService.generateMetricSql(metricCode);
                    log.info("✅ SQL生成成功: {}", metricCode);
                } catch (Exception e) {
                    log.warn("⚠️ SQL生成失败（不影响指标保存）: {} - {}", metricCode, e.getMessage());
                }
            }

        } catch (Exception e) {
            log.error("❌ 处理指标创建事件失败: {}", event, e);
            // 不抛出异常，避免影响主业务
        }
    }

    /**
     * 监听指标更新事件
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleMetricUpdated(MetricUpdatedEvent event) {
        log.info("🔄 收到指标更新事件: {}", event);

        try {
            String metricCode = event.getMetricCode();
            String metricType = event.getMetricType();

            // 基础指标：重新生成SQL
            if (MetricType.BASE.getCode().equals(metricType)) {
                log.info("开始为L0基础指标重新生成SQL: {}", metricCode);
                try {
                    String sql = metricBaseInfoService.generateMetricSql(metricCode);
                    log.info("✅ SQL重新生成成功: {}", metricCode);
                } catch (Exception e) {
                    log.warn("⚠️ SQL重新生成失败: {} - {}", metricCode, e.getMessage());
                }
            }
            // 复合指标：重新生成脚本
            else if (MetricType.COMPOUND.getCode().equals(metricType) ||
                     MetricType.DERIVED.getCode().equals(metricType)) {
                log.info("开始为L1+复合指标重新生成SQL: {}", metricCode);
                try {
                    // 复合指标也使用SQL生成
                    metricBaseInfoService.generateMetricSql(metricCode);
                    log.info("✅ SQL重新生成成功: {}", metricCode);
                } catch (Exception e) {
                    log.warn("⚠️ SQL重新生成失败: {} - {}", metricCode, e.getMessage());
                }
            }

        } catch (Exception e) {
            log.error("❌ 处理指标更新事件失败: {}", event, e);
        }
    }

    /**
     * 监听SQL生成事件
     * <p>
     * 保存生成的SQL到metric_script表
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleScriptGenerated(ScriptGeneratedEvent event) {
        log.info("💾 收到SQL生成事件: {}", event);

        try {
            String metricCode = event.getMetricCode();
            String metricName = event.getMetricName();
            String sqlContent = event.getSqlContent();

            // 保存SQL到metric_script表
            MetricScript script = new MetricScript();
            script.setScriptCode("SCRIPT_" + metricCode + "_" + System.currentTimeMillis());
            script.setScriptName("指标-" + metricName);
            script.setMetricCode(metricCode);
            script.setScriptContent(sqlContent);
            script.setScriptType("AUTO");
            script.setIsActive(1);
            // ✅ 移除硬编码审计字段，BaseService 会自动填充

            boolean saved = metricScriptService.save(script);
            if (saved) {
                log.info("✅ SQL已保存到metric_script表: {}", metricCode);
            } else {
                log.warn("⚠️ SQL保存失败: {}", metricCode);
            }

        } catch (Exception e) {
            log.error("❌ 处理SQL生成事件失败: {}", event, e);
        }
    }

    /**
     * 监听指标删除事件
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleMetricDeleted(MetricDeletedEvent event) {
        log.info("🗑️  收到指标删除事件: {}", event);

        try {
            String metricCode = event.getMetricCode();

            // 删除相关脚本（通过删除metric_script表中的记录）
            try {
                // 使用LambdaQueryWrapper删除
                metricScriptService.remove(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.gdgp.metric.entity.MetricScript>()
                        .eq(com.gdgp.metric.entity.MetricScript::getMetricCode, metricCode)
                );
                log.info("✅ 指标脚本已删除: {}", metricCode);
            } catch (Exception e) {
                log.warn("⚠️ 删除指标脚本失败: {} - {}", metricCode, e.getMessage());
            }

        } catch (Exception e) {
            log.error("❌ 处理指标删除事件失败: {}", event, e);
        }
    }
}
