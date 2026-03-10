package com.gdgp.metric.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;

/**
 * 指标查询请求DTO
 */
@ApiModel(description = "指标查询请求参数")
public class MetricQueryRequest {

    @ApiModelProperty(value = "当前页码", example = "1", required = false)
    @Min(value = 1, message = "页码必须大于0")
    private Integer current = 1;

    @ApiModelProperty(value = "每页大小", example = "10", required = false)
    @Min(value = 1, message = "每页大小必须大于0")
    @Max(value = 100, message = "每页大小不能超过100")
    private Integer size = 10;

    @ApiModelProperty(value = "指标类型", example = "BASE", allowableValues = "BASE,COMPOUND,DERIVED", required = false)
    private String metricType;

    @ApiModelProperty(value = "指标编码（模糊查询）", example = "TOTAL_LOAN", required = false)
    private String metricCode;

    @ApiModelProperty(value = "指标名称（模糊查询）", example = "贷款总余额", required = false)
    private String metricName;

    @ApiModelProperty(value = "指标层级", example = "0", required = false)
    private Integer metricLevel;

    @ApiModelProperty(value = "事实表编码", example = "fact_daily_balance", required = false)
    private String factTableCode;

    @ApiModelProperty(value = "搜索关键词", example = "LOAN", required = false)
    private String keyword;

    // Getters and Setters
    public Integer getCurrent() {
        return current;
    }

    public void setCurrent(Integer current) {
        this.current = current;
    }

    public Integer getSize() {
        return size;
    }

    public void setSize(Integer size) {
        this.size = size;
    }

    public String getMetricType() {
        return metricType;
    }

    public void setMetricType(String metricType) {
        this.metricType = metricType;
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

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    @Override
    public String toString() {
        return "MetricQueryRequest{" +
                "current=" + current +
                ", size=" + size +
                ", metricType='" + metricType + '\'' +
                ", metricCode='" + metricCode + '\'' +
                ", metricName='" + metricName + '\'' +
                ", metricLevel=" + metricLevel +
                ", factTableCode='" + factTableCode + '\'' +
                ", keyword='" + keyword + '\'' +
                '}';
    }
}
