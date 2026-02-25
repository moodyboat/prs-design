package com.gdgp.metric.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;

@TableName("metric_base_info")
public class MetricBaseInfo {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String metricCode;
    private String metricName;
    private Integer metricLevel;
    private String metricType;
    private String factTableCode;
    private String aggregationType;
    private String aggregationParams;
    private String timeRangeConfig;
    private String formulaExpression;
    private String dimensions;  // 维度配置（JSON数组）- 从metric_dimension合并
    private String components;  // 组件配置（JSON数组）- 从metric_component合并
    private String metricUnit;
    private String dataDateType;
    private String description;
    private String metricFieldCode;  // 度量字段编码（数据库字段）
    private String metricComment;
    private Integer isActive;

    // 辅助字段（不映射到数据库）
    @TableField(exist = false)
    private String metricFieldCodes;  // JSON数组，存储多个度量字段编码（兼容性）

    @TableField(exist = false)
    private String factTableName;  // 事实表名称（用于SQL生成）

    @TableField(exist = false)
    private Long dataSourceId;  // 数据源ID（用于执行SQL）

    @TableField(exist = false)
    private java.util.List<String> dimensionCodes;  // 维度编码列表（用于保存维度绑定）
    private String createdBy;
    private LocalDateTime createdTime;
    private String updatedBy;
    private LocalDateTime updatedTime;
    @TableLogic
    private Integer isDeleted;

    // Pagination fields (not mapped to database)
    @TableField(exist = false)
    private Long current;

    @TableField(exist = false)
    private Long size;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getMetricCode() { return metricCode; }
    public void setMetricCode(String metricCode) { this.metricCode = metricCode; }

    public String getMetricName() { return metricName; }
    public void setMetricName(String metricName) { this.metricName = metricName; }

    public Integer getMetricLevel() { return metricLevel; }
    public void setMetricLevel(Integer metricLevel) { this.metricLevel = metricLevel; }

    public String getMetricType() { return metricType; }
    public void setMetricType(String metricType) { this.metricType = metricType; }

    public String getFactTableCode() { return factTableCode; }
    public void setFactTableCode(String factTableCode) { this.factTableCode = factTableCode; }

    public String getAggregationType() { return aggregationType; }
    public void setAggregationType(String aggregationType) { this.aggregationType = aggregationType; }

    public String getAggregationParams() { return aggregationParams; }
    public void setAggregationParams(String aggregationParams) { this.aggregationParams = aggregationParams; }

    public String getTimeRangeConfig() { return timeRangeConfig; }
    public void setTimeRangeConfig(String timeRangeConfig) { this.timeRangeConfig = timeRangeConfig; }

    public String getFormulaExpression() { return formulaExpression; }
    public void setFormulaExpression(String formulaExpression) { this.formulaExpression = formulaExpression; }

    public String getDimensions() { return dimensions; }
    public void setDimensions(String dimensions) { this.dimensions = dimensions; }

    public String getComponents() { return components; }
    public void setComponents(String components) { this.components = components; }

    public String getMetricUnit() { return metricUnit; }
    public void setMetricUnit(String metricUnit) { this.metricUnit = metricUnit; }

    public String getDataDateType() { return dataDateType; }
    public void setDataDateType(String dataDateType) { this.dataDateType = dataDateType; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getMetricFieldCode() { return metricFieldCode; }
    public void setMetricFieldCode(String metricFieldCode) { this.metricFieldCode = metricFieldCode; }

    public String getMetricFieldCodes() { return metricFieldCodes; }
    public void setMetricFieldCodes(String metricFieldCodes) { this.metricFieldCodes = metricFieldCodes; }

    public String getMetricComment() { return metricComment; }
    public void setMetricComment(String metricComment) { this.metricComment = metricComment; }

    public Integer getIsActive() { return isActive; }
    public void setIsActive(Integer isActive) { this.isActive = isActive; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    public LocalDateTime getCreatedTime() { return createdTime; }
    public void setCreatedTime(LocalDateTime createdTime) { this.createdTime = createdTime; }

    public String getUpdatedBy() { return updatedBy; }
    public void setUpdatedBy(String updatedBy) { this.updatedBy = updatedBy; }

    public LocalDateTime getUpdatedTime() { return updatedTime; }
    public void setUpdatedTime(LocalDateTime updatedTime) { this.updatedTime = updatedTime; }

    public Integer getIsDeleted() { return isDeleted; }
    public void setIsDeleted(Integer isDeleted) { this.isDeleted = isDeleted; }

    public Long getCurrent() { return current; }
    public void setCurrent(Long current) { this.current = current; }

    public Long getSize() { return size; }
    public void setSize(Long size) { this.size = size; }

    public String getFactTableName() { return factTableName; }
    public void setFactTableName(String factTableName) { this.factTableName = factTableName; }

    public Long getDataSourceId() { return dataSourceId; }
    public void setDataSourceId(Long dataSourceId) { this.dataSourceId = dataSourceId; }

    public java.util.List<String> getDimensionCodes() { return dimensionCodes; }
    public void setDimensionCodes(java.util.List<String> dimensionCodes) { this.dimensionCodes = dimensionCodes; }
}
