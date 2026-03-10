package com.gdgp.metric.event;

import org.springframework.context.ApplicationEvent;

/**
 * 指标更新事件
 * <p>
 * 当指标更新成功后发布此事件，解耦MetricBaseInfoService和MetricScriptService的循环依赖
 *
 * @author Claude Code
 * @since 2026-03-10
 */
public class MetricUpdatedEvent extends ApplicationEvent {

    private final String metricCode;
    private final String metricType;
    private final Integer metricLevel;

    /**
     * Create a new {@code ApplicationEvent}.
     *
     * @param source the object on which the event initially occurred (never {@code null})
     */
    public MetricUpdatedEvent(Object source, String metricCode, String metricType, Integer metricLevel) {
        super(source);
        this.metricCode = metricCode;
        this.metricType = metricType;
        this.metricLevel = metricLevel;
    }

    public String getMetricCode() {
        return metricCode;
    }

    public String getMetricType() {
        return metricType;
    }

    public Integer getMetricLevel() {
        return metricLevel;
    }

    @Override
    public String toString() {
        return "MetricUpdatedEvent{" +
                "metricCode='" + metricCode + '\'' +
                ", metricType='" + metricType + '\'' +
                ", metricLevel=" + metricLevel +
                '}';
    }
}
