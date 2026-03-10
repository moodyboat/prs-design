package com.gdgp.metric.entity;

import java.time.LocalDateTime;

/**
 * 指标维度绑定实体类（DTO/VO）
 * 注意：此类仅用于数据传输，不映射数据库表
 * 实际数据存储在 metric_base_info.dimensions JSON字段中
 */
public class MetricDimension extends BaseEntity {

    private Long id;
    private String metricCode;
    private String dimensionType;  // 'table' 或 'field'
    private String dimTableCode;
    private String dimFieldCode;
    private Integer priority;
    // ✅ 删除 isActive（使用 BaseEntity.isDeleted 替代）
    // ✅ 删除 isDeleted（BaseEntity 已提供）


    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMetricCode() {
        return metricCode;
    }

    public void setMetricCode(String metricCode) {
        this.metricCode = metricCode;
    }

    public String getDimensionType() {
        return dimensionType;
    }

    public void setDimensionType(String dimensionType) {
        this.dimensionType = dimensionType;
    }

    public String getDimTableCode() {
        return dimTableCode;
    }

    public void setDimTableCode(String dimTableCode) {
        this.dimTableCode = dimTableCode;
    }

    public String getDimFieldCode() {
        return dimFieldCode;
    }

    public void setDimFieldCode(String dimFieldCode) {
        this.dimFieldCode = dimFieldCode;
    }

    public Integer getPriority() {
        return priority;
    }

    public void setPriority(Integer priority) {
        this.priority = priority;
    }

    // ✅ 删除 isActive 的 getter/setter（字段已删除，使用 BaseEntity.isDeleted）

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    public void setCreatedTime(LocalDateTime createdTime) {
        this.createdTime = createdTime;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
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
