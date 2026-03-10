package com.gdgp.metric.dto.metric;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.Size;

/**
 * 指标更新请求DTO
 * <p>
 * 用于更新现有指标的请求参数（所有字段都是可选的）
 *
 * @author Claude Code
 * @since 2026-03-09
 */
@ApiModel(description = "指标更新请求DTO")
public class MetricUpdateRequest {

    @ApiModelProperty(value = "指标名称", example = "贷款总余额（更新）")
    @Size(max = 200, message = "指标名称长度不能超过200")
    private String metricName;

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

    @ApiModelProperty(value = "版本号（乐观锁）", example = "1")
    private Integer version;

    // ========== Getters and Setters ==========

    public String getMetricName() {
        return metricName;
    }

    public void setMetricName(String metricName) {
        this.metricName = metricName;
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

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    @Override
    public String toString() {
        return "MetricUpdateRequest{" +
                "metricName='" + metricName + '\'' +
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
                ", version=" + version +
                '}';
    }
}
