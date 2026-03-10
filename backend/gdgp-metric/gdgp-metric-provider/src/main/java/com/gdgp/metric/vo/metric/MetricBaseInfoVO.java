package com.gdgp.metric.vo.metric;

import com.gdgp.metric.vo.BaseVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 指标基础信息VO
 * <p>
 * 用于返回给前端的指标信息（包含格式化后的数据）
 *
 * @author Claude Code
 * @since 2026-03-09
 */
@ApiModel(description = "指标基础信息VO")
public class MetricBaseInfoVO extends BaseVO {

    @ApiModelProperty(value = "指标ID")
    private Long id;

    @ApiModelProperty(value = "指标编码")
    private String metricCode;

    @ApiModelProperty(value = "指标名称")
    private String metricName;

    @ApiModelProperty(value = "指标类型（BASE/COMPOUND/DERIVED）")
    private String metricType;

    @ApiModelProperty(value = "指标层级（0=L0, 1=L1, 2=L2...）")
    private Integer metricLevel;

    @ApiModelProperty(value = "事实表编码")
    private String factTableCode;

    @ApiModelProperty(value = "事实表名称")
    private String factTableName;

    @ApiModelProperty(value = "聚合函数")
    private String aggregationFunction;

    @ApiModelProperty(value = "聚合字段")
    private String aggregationField;

    @ApiModelProperty(value = "指标单位")
    private String metricUnit;

    @ApiModelProperty(value = "精度（小数位数）")
    private Integer precision;

    @ApiModelProperty(value = "计算公式（复合指标）")
    private String formulaExpression;

    @ApiModelProperty(value = "数据格式")
    private String dataFormat;

    @ApiModelProperty(value = "业务描述")
    private String businessDescription;

    @ApiModelProperty(value = "技术说明")
    private String technicalNotes;

    @ApiModelProperty(value = "状态（DRAFT/ACTIVE/DEPRECATED）")
    private String status;

    @ApiModelProperty(value = "版本号")
    private Integer version;

    @ApiModelProperty(value = "维度列表（JSON格式）")
    private String dimensions;

    @ApiModelProperty(value = "子指标列表（复合指标）")
    private String childMetrics;

    @ApiModelProperty(value = "是否启用（0=禁用，1=启用）")
    private Integer isEnabled;

    @ApiModelProperty(value = "排序序号")
    private Integer sortOrder;

    @ApiModelProperty(value = "扩展配置（JSON格式）")
    private String extConfig;

    // ========== 扩展字段（非数据库字段，用于前端展示）==========

    @ApiModelProperty(value = "指标类型名称（中文）")
    private String metricTypeName;

    @ApiModelProperty(value = "指标层级名称（中文）")
    private String metricLevelName;

    @ApiModelProperty(value = "状态名称（中文）")
    private String statusName;

    @ApiModelProperty(value = "是否有公式")
    private Boolean hasFormula;

    @ApiModelProperty(value = "子指标数量")
    private Integer childMetricCount;

    @ApiModelProperty(value = "维度数量")
    private Integer dimensionCount;

    @ApiModelProperty(value = "最近计算时间")
    private LocalDateTime lastCalcTime;

    @ApiModelProperty(value = "最近计算结果")
    private BigDecimal lastCalcValue;

    @ApiModelProperty(value = "数据质量评分")
    private Integer dataQualityScore;

    // ========== Getters and Setters ==========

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

    public String getMetricName() {
        return metricName;
    }

    public void setMetricName(String metricName) {
        this.metricName = metricName;
    }

    public String getMetricType() {
        return metricType;
    }

    public void setMetricType(String metricType) {
        this.metricType = metricType;
    }

    public Integer getMetricLevel() {
        return metricLevel;
    }

    public void setMetricLevel(Integer metricLevel) {
        this.metricLevel = metricLevel;
    }

    public String getFactTableCode() {
        return factTableCode;
    }

    public void setFactTableCode(String factTableCode) {
        this.factTableCode = factTableCode;
    }

    public String getFactTableName() {
        return factTableName;
    }

    public void setFactTableName(String factTableName) {
        this.factTableName = factTableName;
    }

    public String getAggregationFunction() {
        return aggregationFunction;
    }

    public void setAggregationFunction(String aggregationFunction) {
        this.aggregationFunction = aggregationFunction;
    }

    public String getAggregationField() {
        return aggregationField;
    }

    public void setAggregationField(String aggregationField) {
        this.aggregationField = aggregationField;
    }

    public String getMetricUnit() {
        return metricUnit;
    }

    public void setMetricUnit(String metricUnit) {
        this.metricUnit = metricUnit;
    }

    public Integer getPrecision() {
        return precision;
    }

    public void setPrecision(Integer precision) {
        this.precision = precision;
    }

    public String getFormulaExpression() {
        return formulaExpression;
    }

    public void setFormulaExpression(String formulaExpression) {
        this.formulaExpression = formulaExpression;
    }

    public String getDataFormat() {
        return dataFormat;
    }

    public void setDataFormat(String dataFormat) {
        this.dataFormat = dataFormat;
    }

    public String getBusinessDescription() {
        return businessDescription;
    }

    public void setBusinessDescription(String businessDescription) {
        this.businessDescription = businessDescription;
    }

    public String getTechnicalNotes() {
        return technicalNotes;
    }

    public void setTechnicalNotes(String technicalNotes) {
        this.technicalNotes = technicalNotes;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    public String getDimensions() {
        return dimensions;
    }

    public void setDimensions(String dimensions) {
        this.dimensions = dimensions;
    }

    public String getChildMetrics() {
        return childMetrics;
    }

    public void setChildMetrics(String childMetrics) {
        this.childMetrics = childMetrics;
    }

    public Integer getIsEnabled() {
        return isEnabled;
    }

    public void setIsEnabled(Integer isEnabled) {
        this.isEnabled = isEnabled;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public String getExtConfig() {
        return extConfig;
    }

    public void setExtConfig(String extConfig) {
        this.extConfig = extConfig;
    }

    public String getMetricTypeName() {
        return metricTypeName;
    }

    public void setMetricTypeName(String metricTypeName) {
        this.metricTypeName = metricTypeName;
    }

    public String getMetricLevelName() {
        return metricLevelName;
    }

    public void setMetricLevelName(String metricLevelName) {
        this.metricLevelName = metricLevelName;
    }

    public String getStatusName() {
        return statusName;
    }

    public void setStatusName(String statusName) {
        this.statusName = statusName;
    }

    public Boolean getHasFormula() {
        return hasFormula;
    }

    public void setHasFormula(Boolean hasFormula) {
        this.hasFormula = hasFormula;
    }

    public Integer getChildMetricCount() {
        return childMetricCount;
    }

    public void setChildMetricCount(Integer childMetricCount) {
        this.childMetricCount = childMetricCount;
    }

    public Integer getDimensionCount() {
        return dimensionCount;
    }

    public void setDimensionCount(Integer dimensionCount) {
        this.dimensionCount = dimensionCount;
    }

    public LocalDateTime getLastCalcTime() {
        return lastCalcTime;
    }

    public void setLastCalcTime(LocalDateTime lastCalcTime) {
        this.lastCalcTime = lastCalcTime;
    }

    public BigDecimal getLastCalcValue() {
        return lastCalcValue;
    }

    public void setLastCalcValue(BigDecimal lastCalcValue) {
        this.lastCalcValue = lastCalcValue;
    }

    public Integer getDataQualityScore() {
        return dataQualityScore;
    }

    public void setDataQualityScore(Integer dataQualityScore) {
        this.dataQualityScore = dataQualityScore;
    }
}
