package com.gdgp.metric.dto.quality;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotEmpty;
import java.util.List;
import java.util.Map;

/**
 * 数据质量检查请求DTO
 */
@ApiModel(description = "数据质量检查请求")
public class DataQualityCheckRequest {

    @ApiModelProperty(value = "指标编码列表", required = true)
    @NotEmpty(message = "指标编码列表不能为空")
    private List<String> metricCodes;

    @ApiModelProperty(value = "维度筛选条件")
    private Map<String, Object> dimensionFilters;

    @ApiModelProperty(value = "开始日期", example = "2024-01-01")
    private String startDate;

    @ApiModelProperty(value = "结束日期", example = "2024-12-31")
    private String endDate;

    @ApiModelProperty(value = "检查类型", example = "COMPLETENESS")
    private String checkType; // COMPLETENESS, DUPLICATION, OUTLIERS, FRESHNESS, ALL

    @ApiModelProperty(value = "采样率", example = "1.0")
    private Double sampleRate = 1.0;

    @ApiModelProperty(value = "是否生成详细报告")
    private Boolean generateDetailReport = true;

    // Getters and Setters
    public List<String> getMetricCodes() {
        return metricCodes;
    }

    public void setMetricCodes(List<String> metricCodes) {
        this.metricCodes = metricCodes;
    }

    public Map<String, Object> getDimensionFilters() {
        return dimensionFilters;
    }

    public void setDimensionFilters(Map<String, Object> dimensionFilters) {
        this.dimensionFilters = dimensionFilters;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public String getCheckType() {
        return checkType;
    }

    public void setCheckType(String checkType) {
        this.checkType = checkType;
    }

    public Double getSampleRate() {
        return sampleRate;
    }

    public void setSampleRate(Double sampleRate) {
        this.sampleRate = sampleRate;
    }

    public Boolean getGenerateDetailReport() {
        return generateDetailReport;
    }

    public void setGenerateDetailReport(Boolean generateDetailReport) {
        this.generateDetailReport = generateDetailReport;
    }
}
