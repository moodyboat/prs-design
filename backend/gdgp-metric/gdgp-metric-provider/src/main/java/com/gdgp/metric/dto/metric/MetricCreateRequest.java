package com.gdgp.metric.dto.metric;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 指标创建请求DTO
 * <p>
 * 用于创建新指标的请求参数
 *
 * @author Claude Code
 * @since 2026-03-09
 */
@ApiModel(description = "指标创建请求DTO")
public class MetricCreateRequest {

    @ApiModelProperty(value = "指标编码", required = true, example = "TOTAL_LOAN_BAL")
    @NotBlank(message = "指标编码不能为空")
    @Size(max = 100, message = "指标编码长度不能超过100")
    private String metricCode;

    @ApiModelProperty(value = "指标名称", required = true, example = "贷款总余额")
    @NotBlank(message = "指标名称不能为空")
    @Size(max = 200, message = "指标名称长度不能超过200")
    private String metricName;

    @ApiModelProperty(value = "指标类型（BASE/COMPOUND/DERIVED）", required = true, example = "BASE")
    @NotBlank(message = "指标类型不能为空")
    private String metricType;

    @ApiModelProperty(value = "指标层级（0=L0, 1=L1, 2=L2...）", example = "0")
    private Integer metricLevel;

    @ApiModelProperty(value = "事实表编码", example = "fact_daily_balance")
    @Size(max = 100, message = "事实表编码长度不能超过100")
    private String factTableCode;

    @ApiModelProperty(value = "聚合函数（SUM/COUNT/AVG/MAX/MIN）", example = "SUM")
    private String aggregationFunction;

    @ApiModelProperty(value = "聚合字段", example = "balance_amount")
    private String aggregationField;

    @ApiModelProperty(value = "指标单位", example = "元")
    @Size(max = 20, message = "指标单位长度不能超过20")
    private String metricUnit;

    @ApiModelProperty(value = "精度（小数位数）", example = "2")
    private Integer precision;

    @ApiModelProperty(value = "计算公式（复合指标使用）", example = "M1 / M2 * 100")
    private String formulaExpression;

    @ApiModelProperty(value = "数据格式（NUMBER/PERCENT/STRING）", example = "NUMBER")
    private String dataFormat;

    @ApiModelProperty(value = "业务描述", example = "统计所有贷款的余额总和")
    @Size(max = 1000, message = "业务描述长度不能超过1000")
    private String businessDescription;

    @ApiModelProperty(value = "技术说明")
    @Size(max = 1000, message = "技术说明长度不能超过1000")
    private String technicalNotes;

    @ApiModelProperty(value = "状态（DRAFT/ACTIVE/DEPRECATED）", example = "ACTIVE")
    private String status;

    @ApiModelProperty(value = "维度列表（JSON格式）")
    private String dimensions;

    @ApiModelProperty(value = "子指标列表（复合指标，JSON格式）")
    private String childMetrics;

    @ApiModelProperty(value = "扩展配置（JSON格式）")
    private String extConfig;

    // ========== Getters and Setters ==========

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

    public String getExtConfig() {
        return extConfig;
    }

    public void setExtConfig(String extConfig) {
        this.extConfig = extConfig;
    }

    @Override
    public String toString() {
        return "MetricCreateRequest{" +
                "metricCode='" + metricCode + '\'' +
                ", metricName='" + metricName + '\'' +
                ", metricType='" + metricType + '\'' +
                ", metricLevel=" + metricLevel +
                ", factTableCode='" + factTableCode + '\'' +
                ", aggregationFunction='" + aggregationFunction + '\'' +
                ", aggregationField='" + aggregationField + '\'' +
                ", metricUnit='" + metricUnit + '\'' +
                ", precision=" + precision +
                ", formulaExpression='" + formulaExpression + '\'' +
                ", dataFormat='" + dataFormat + '\'' +
                ", businessDescription='" + businessDescription + '\'' +
                ", technicalNotes='" + technicalNotes + '\'' +
                ", status='" + status + '\'' +
                ", dimensions='" + dimensions + '\'' +
                ", childMetrics='" + childMetrics + '\'' +
                ", extConfig='" + extConfig + '\'' +
                '}';
    }
}
