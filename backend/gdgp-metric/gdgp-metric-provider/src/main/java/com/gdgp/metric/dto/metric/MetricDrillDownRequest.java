package com.gdgp.metric.dto.metric;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotEmpty;
import java.util.List;
import java.util.Map;

/**
 * 指标下钻分析请求DTO
 *
 * 支持按维度层级逐级下钻分析数据
 */
@ApiModel(description = "指标下钻分析请求参数")
public class MetricDrillDownRequest {

    @ApiModelProperty(value = "指标编码", required = true, example = "M001")
    @NotEmpty(message = "指标编码不能为空")
    private String metricCode;

    @ApiModelProperty(value = "当前下钻路径（维度层级）", example = "[\"org_id\", \"dept_id\", \"team_id\"]")
    private List<String> drillPath;

    @ApiModelProperty(value = "当前层级索引", example = "0")
    private Integer currentLevel = 0;

    @ApiModelProperty(value = "父级维度值（用于筛选）", example = "{\"org_id\": \"1001\"}")
    private Map<String, Object> parentFilters;

    @ApiModelProperty(value = "时间范围-开始日期", example = "2026-01-01")
    private String startDate;

    @ApiModelProperty(value = "时间范围-结束日期", example = "2026-03-31")
    private String endDate;

    @ApiModelProperty(value = "聚合类型", example = "SUM", allowableValues = "SUM,AVG,MAX,MIN,COUNT")
    private String aggregationType = "SUM";

    @ApiModelProperty(value = "排序字段", example = "metric_value")
    private String orderBy = "metric_value";

    @ApiModelProperty(value = "排序方向", example = "DESC", allowableValues = "ASC,DESC")
    private String orderDirection = "DESC";

    @ApiModelProperty(value = "返回前N条记录", example = "20")
    private Integer limit = 20;

    public String getMetricCode() {
        return metricCode;
    }

    public void setMetricCode(String metricCode) {
        this.metricCode = metricCode;
    }

    public List<String> getDrillPath() {
        return drillPath;
    }

    public void setDrillPath(List<String> drillPath) {
        this.drillPath = drillPath;
    }

    public Integer getCurrentLevel() {
        return currentLevel;
    }

    public void setCurrentLevel(Integer currentLevel) {
        this.currentLevel = currentLevel;
    }

    public Map<String, Object> getParentFilters() {
        return parentFilters;
    }

    public void setParentFilters(Map<String, Object> parentFilters) {
        this.parentFilters = parentFilters;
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

    public String getAggregationType() {
        return aggregationType;
    }

    public void setAggregationType(String aggregationType) {
        this.aggregationType = aggregationType;
    }

    public String getOrderBy() {
        return orderBy;
    }

    public void setOrderBy(String orderBy) {
        this.orderBy = orderBy;
    }

    public String getOrderDirection() {
        return orderDirection;
    }

    public void setOrderDirection(String orderDirection) {
        this.orderDirection = orderDirection;
    }

    public Integer getLimit() {
        return limit;
    }

    public void setLimit(Integer limit) {
        this.limit = limit;
    }

    @Override
    public String toString() {
        return "MetricDrillDownRequest{" +
                "metricCode='" + metricCode + '\'' +
                ", drillPath=" + drillPath +
                ", currentLevel=" + currentLevel +
                ", parentFilters=" + parentFilters +
                ", startDate='" + startDate + '\'' +
                ", endDate='" + endDate + '\'' +
                ", aggregationType='" + aggregationType + '\'' +
                ", orderBy='" + orderBy + '\'' +
                ", orderDirection='" + orderDirection + '\'' +
                ", limit=" + limit +
                '}';
    }
}
