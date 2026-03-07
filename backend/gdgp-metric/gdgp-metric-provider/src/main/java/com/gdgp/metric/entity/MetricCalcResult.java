package com.gdgp.metric.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@TableName("metric_calc_result")
public class MetricCalcResult {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String metricCode;
    private String metricName;
    private Integer metricLevel;
    private String metricType;
    private String formulaExpression;
    private String componentMetricIds;

    // 数据日期（业务日期，单独字段因为极其常用）
    @TableField("data_date")
    private LocalDate dataDate;

    // ETL日期（数据处理日期）
    @TableField("etl_date")
    private LocalDate etlDate;

    // 维度值（JSON格式存储所有维度，如：{"customer_no": "C001", "product_id": "P001"}）
    private String dimensionValues;

    // 维度哈希值（MD5，用于去重）
    @TableField("dimension_hash")
    private String dimensionHash;
    private BigDecimal metricValue;
    private String calcBatchNo;
    @TableField("calc_time")
    private LocalDateTime calcTime;
    @TableField("data_source")
    private String dataSource;
    private String createdBy;
    private LocalDateTime createdTime;
    @TableLogic
    private Integer isDeleted;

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
    public String getFormulaExpression() { return formulaExpression; }
    public void setFormulaExpression(String formulaExpression) { this.formulaExpression = formulaExpression; }
    public String getComponentMetricIds() { return componentMetricIds; }
    public void setComponentMetricIds(String componentMetricIds) { this.componentMetricIds = componentMetricIds; }
    public LocalDate getDataDate() { return dataDate; }
    public void setDataDate(LocalDate dataDate) { this.dataDate = dataDate; }
    public LocalDate getEtlDate() { return etlDate; }
    public void setEtlDate(LocalDate etlDate) { this.etlDate = etlDate; }
    public String getDimensionValues() { return dimensionValues; }
    public void setDimensionValues(String dimensionValues) { this.dimensionValues = dimensionValues; }
    public String getDimensionHash() { return dimensionHash; }
    public void setDimensionHash(String dimensionHash) { this.dimensionHash = dimensionHash; }
    public BigDecimal getMetricValue() { return metricValue; }
    public void setMetricValue(BigDecimal metricValue) { this.metricValue = metricValue; }
    public String getCalcBatchNo() { return calcBatchNo; }
    public void setCalcBatchNo(String calcBatchNo) { this.calcBatchNo = calcBatchNo; }
    public LocalDateTime getCalcTime() { return calcTime; }
    public void setCalcTime(LocalDateTime calcTime) { this.calcTime = calcTime; }
    public String getDataSource() { return dataSource; }
    public void setDataSource(String dataSource) { this.dataSource = dataSource; }
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
    public LocalDateTime getCreatedTime() { return createdTime; }
    public void setCreatedTime(LocalDateTime createdTime) { this.createdTime = createdTime; }
    public Integer getIsDeleted() { return isDeleted; }
    public void setIsDeleted(Integer isDeleted) { this.isDeleted = isDeleted; }
}
