package com.gdgp.metric.event;

import org.springframework.context.ApplicationEvent;

/**
 * 指标删除事件
 * <p>
 * 当指标删除成功后发布此事件，解耦MetricBaseInfoService和MetricScriptService的循环依赖
 *
 * @author Claude Code
 * @since 2026-03-10
 */
public class MetricDeletedEvent extends ApplicationEvent {

    private final String metricCode;
    private final String metricType;

    /**
     * Create a new {@code ApplicationEvent}.
     *
     * @param source the object on which the event initially occurred (never {@code null})
     */
    public MetricDeletedEvent(Object source, String metricCode, String metricType) {
        super(source);
        this.metricCode = metricCode;
        this.metricType = metricType;
    }

    public String getMetricCode() {
        return metricCode;
    }

    public String getMetricType() {
        return metricType;
    }

    @Override
    public String toString() {
        return "MetricDeletedEvent{" +
                "metricCode='" + metricCode + '\'' +
                ", metricType='" + metricType + '\'' +
                '}';
    }
}
