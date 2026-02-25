package com.gdgp.metric.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@TableName("metric_calc_result")
public class MetricCalcResult {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long metricId;
    private String metricCode;
    private LocalDate dataDate;
    private String dimensionValues;
    private BigDecimal metricValue;
    private String calcBatchNo;
    private LocalDateTime calcTime;
    private String dataSource;
    private String createdBy;
    private LocalDateTime createdTime;
    @TableLogic
    private Integer isDeleted;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getMetricId() { return metricId; }
    public void setMetricId(Long metricId) { this.metricId = metricId; }
    public String getMetricCode() { return metricCode; }
    public void setMetricCode(String metricCode) { this.metricCode = metricCode; }
    public LocalDate getDataDate() { return dataDate; }
    public void setDataDate(LocalDate dataDate) { this.dataDate = dataDate; }
    public String getDimensionValues() { return dimensionValues; }
    public void setDimensionValues(String dimensionValues) { this.dimensionValues = dimensionValues; }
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
