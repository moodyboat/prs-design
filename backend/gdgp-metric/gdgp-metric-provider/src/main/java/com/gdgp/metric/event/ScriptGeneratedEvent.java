package com.gdgp.metric.event;

import org.springframework.context.ApplicationEvent;

/**
 * SQL脚本生成事件
 * <p>
 * 当SQL生成成功后发布此事件，保存到metric_script表
 *
 * @author Claude Code
 * @since 2026-03-10
 */
public class ScriptGeneratedEvent extends ApplicationEvent {

    private final String metricCode;
    private final String metricName;
    private final String sqlContent;

    /**
     * Create a new {@code ApplicationEvent}.
     *
     * @param source       the object on which the event initially occurred (never {@code null})
     * @param metricCode   指标编码
     * @param metricName   指标名称
     * @param sqlContent   生成的SQL内容
     */
    public ScriptGeneratedEvent(Object source, String metricCode, String metricName, String sqlContent) {
        super(source);
        this.metricCode = metricCode;
        this.metricName = metricName;
        this.sqlContent = sqlContent;
    }

    public String getMetricCode() {
        return metricCode;
    }

    public String getMetricName() {
        return metricName;
    }

    public String getSqlContent() {
        return sqlContent;
    }

    @Override
    public String toString() {
        return "ScriptGeneratedEvent{" +
                "metricCode='" + metricCode + '\'' +
                ", metricName='" + metricName + '\'' +
                ", sqlLength=" + (sqlContent != null ? sqlContent.length() : 0) +
                '}';
    }
}
