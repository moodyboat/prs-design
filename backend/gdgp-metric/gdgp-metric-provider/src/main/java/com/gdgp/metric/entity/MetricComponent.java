package com.gdgp.metric.entity;

import java.time.LocalDateTime;

/**
 * 复合指标组件实体（DTO/VO）
 * 注意：此类仅用于数据传输，不映射数据库表
 * 实际数据存储在 metric_base_info.components JSON字段中
 */
public class MetricComponent {

    private Long id;
    private String compoundMetricCode;
    private String baseMetricCode;
    private String componentAlias;
    private String timeShiftType;
    private String currencyConversion;
    private Integer displayOrder;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
    private Integer isDeleted;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCompoundMetricCode() {
        return compoundMetricCode;
    }

    public void setCompoundMetricCode(String compoundMetricCode) {
        this.compoundMetricCode = compoundMetricCode;
    }

    public String getBaseMetricCode() {
        return baseMetricCode;
    }

    public void setBaseMetricCode(String baseMetricCode) {
        this.baseMetricCode = baseMetricCode;
    }

    public String getComponentAlias() {
        return componentAlias;
    }

    public void setComponentAlias(String componentAlias) {
        this.componentAlias = componentAlias;
    }

    public String getTimeShiftType() {
        return timeShiftType;
    }

    public void setTimeShiftType(String timeShiftType) {
        this.timeShiftType = timeShiftType;
    }

    public String getCurrencyConversion() {
        return currencyConversion;
    }

    public void setCurrencyConversion(String currencyConversion) {
        this.currencyConversion = currencyConversion;
    }

    public Integer getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }

    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    public void setCreatedTime(LocalDateTime createdTime) {
        this.createdTime = createdTime;
    }

    public LocalDateTime getUpdatedTime() {
        return updatedTime;
    }

    public void setUpdatedTime(LocalDateTime updatedTime) {
        this.updatedTime = updatedTime;
    }

    public Integer getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Integer isDeleted) {
        this.isDeleted = isDeleted;
    }
}
