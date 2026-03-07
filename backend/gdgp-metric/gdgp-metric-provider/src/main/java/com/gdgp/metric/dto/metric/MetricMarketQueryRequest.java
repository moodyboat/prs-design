package com.gdgp.metric.dto.metric;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;
import java.util.List;
import java.util.Map;

/**
 * 指标市场查询请求DTO
 *
 * 支持复杂条件查询：
 * - 多指标查询
 * - 多维度筛选
 * - 时间范围查询
 * - 排序和分页
 */
@ApiModel(description = "指标市场查询请求参数")
public class MetricMarketQueryRequest {

    @ApiModelProperty(value = "指标编码列表", example = "[\"M001\", \"M002\"]")
    @NotEmpty(message = "指标编码列表不能为空")
    private List<String> metricCodes;

    @ApiModelProperty(value = "维度筛选条件", example = "{\"data_date\": \"2026-03-06\", \"customer_no\": \"C001\"}")
    private Map<String, Object> dimensionFilters;

    @ApiModelProperty(value = "时间范围-开始日期", example = "2026-01-01")
    private String startDate;

    @ApiModelProperty(value = "时间范围-结束日期", example = "2026-03-31")
    private String endDate;

    @ApiModelProperty(value = "排序字段", example = "data_date")
    private String orderBy;

    @ApiModelProperty(value = "排序方向", example = "DESC", allowableValues = "ASC,DESC")
    private String orderDirection = "DESC";

    @ApiModelProperty(value = "页码", example = "1")
    @Min(value = 1, message = "页码必须大于0")
    private Integer current = 1;

    @ApiModelProperty(value = "每页大小", example = "20")
    @Min(value = 1, message = "每页大小必须大于0")
    private Integer size = 20;

    @ApiModelProperty(value = "是否返回聚合数据", example = "true")
    private Boolean aggregate = false;

    @ApiModelProperty(value = "聚合维度列表", example = "[\"customer_no\", \"product_code\"]")
    private List<String> aggregateBy;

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

    public Boolean getAggregate() {
        return aggregate;
    }

    public void setAggregate(Boolean aggregate) {
        this.aggregate = aggregate;
    }

    public List<String> getAggregateBy() {
        return aggregateBy;
    }

    public void setAggregateBy(List<String> aggregateBy) {
        this.aggregateBy = aggregateBy;
    }

    @Override
    public String toString() {
        return "MetricMarketQueryRequest{" +
                "metricCodes=" + metricCodes +
                ", dimensionFilters=" + dimensionFilters +
                ", startDate='" + startDate + '\'' +
                ", endDate='" + endDate + '\'' +
                ", orderBy='" + orderBy + '\'' +
                ", orderDirection='" + orderDirection + '\'' +
                ", current=" + current +
                ", size=" + size +
                ", aggregate=" + aggregate +
                ", aggregateBy=" + aggregateBy +
                '}';
    }
}
