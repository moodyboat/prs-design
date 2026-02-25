package com.gdgp.metric.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;

/**
 * 层级脚本实体
 *
 * 架构优化（v2.11.0）：
 * - scriptContent 字段已废弃：不再存储合并脚本，改为动态聚合
 * - executionOrder 字段新增：存储执行顺序
 */
@TableName("metric_layer_script")
public class MetricLayerScript {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String layerCode;
    private Integer layerLevel;
    private String scriptName;
    private Integer metricCount;
    private String metricCodes;

    /**
     * 执行顺序（JSON数组）
     * 存储该层级指标的执行顺序
     */
    private String executionOrder;

    private String generationBatch;
    private Integer isActive;
    private String createdBy;
    private LocalDateTime createdTime;
    private String updatedBy;
    private LocalDateTime updatedTime;
    @TableLogic
    private Integer isDeleted;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLayerCode() {
        return layerCode;
    }

    public void setLayerCode(String layerCode) {
        this.layerCode = layerCode;
    }

    public Integer getLayerLevel() {
        return layerLevel;
    }

    public void setLayerLevel(Integer layerLevel) {
        this.layerLevel = layerLevel;
    }

    public String getScriptName() {
        return scriptName;
    }

    public void setScriptName(String scriptName) {
        this.scriptName = scriptName;
    }

    public Integer getMetricCount() {
        return metricCount;
    }

    public void setMetricCount(Integer metricCount) {
        this.metricCount = metricCount;
    }

    public String getMetricCodes() {
        return metricCodes;
    }

    public void setMetricCodes(String metricCodes) {
        this.metricCodes = metricCodes;
    }

    public String getGenerationBatch() {
        return generationBatch;
    }

    public void setGenerationBatch(String generationBatch) {
        this.generationBatch = generationBatch;
    }

    public Integer getIsActive() {
        return isActive;
    }

    public void setIsActive(Integer isActive) {
        this.isActive = isActive;
    }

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

    public String getExecutionOrder() {
        return executionOrder;
    }

    public void setExecutionOrder(String executionOrder) {
        this.executionOrder = executionOrder;
    }
}
