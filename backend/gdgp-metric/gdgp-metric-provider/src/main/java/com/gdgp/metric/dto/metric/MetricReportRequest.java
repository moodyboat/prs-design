package com.gdgp.metric.dto.metric;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotEmpty;
import java.util.List;
import java.util.Map;

/**
 * 多指标报表生成请求DTO
 */
@ApiModel(description = "多指标报表生成请求")
public class MetricReportRequest {

    @ApiModelProperty(value = "指标编码列表", required = true, example = "[\"M001\", \"M002\"]")
    @NotEmpty(message = "指标编码列表不能为空")
    private List<String> metricCodes;

    @ApiModelProperty(value = "维度筛选条件", example = "{\"org_id\": \"123\"}")
    private Map<String, Object> dimensionFilters;

    @ApiModelProperty(value = "开始日期", example = "2024-01-01")
    private String startDate;

    @ApiModelProperty(value = "结束日期", example = "2024-12-31")
    private String endDate;

    @ApiModelProperty(value = "行维度（用于分组）", example = "[\"org_id\", \"product_type\"]")
    private List<String> rowDimensions;

    @ApiModelProperty(value = "列维度（用于列展开）", example = "[\"data_date\"]")
    private List<String> columnDimensions;

    @ApiModelProperty(value = "是否显示百分比", example = "false")
    private Boolean showPercentage = false;

    @ApiModelProperty(value = "是否显示环比", example = "false")
    private Boolean showYoY = false;

    @ApiModelProperty(value = "报表类型", example = "TABLE")
    private String reportType = "TABLE"; // TABLE, CHART, PIVOT

    @ApiModelProperty(value = "排序字段")
    private String orderBy;

    @ApiModelProperty(value = "排序方向", example = "DESC")
    private String orderDirection;

    @ApiModelProperty(value = "每页大小（0表示不分页）", example = "0")
    private Integer pageSize = 0;

    @ApiModelProperty(value = "页码", example = "1")
    private Integer currentPage = 1;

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

    public List<String> getRowDimensions() {
        return rowDimensions;
    }

    public void setRowDimensions(List<String> rowDimensions) {
        this.rowDimensions = rowDimensions;
    }

    public List<String> getColumnDimensions() {
        return columnDimensions;
    }

    public void setColumnDimensions(List<String> columnDimensions) {
        this.columnDimensions = columnDimensions;
    }

    public Boolean getShowPercentage() {
        return showPercentage;
    }

    public void setShowPercentage(Boolean showPercentage) {
        this.showPercentage = showPercentage;
    }

    public Boolean getShowYoY() {
        return showYoY;
    }

    public void setShowYoY(Boolean showYoY) {
        this.showYoY = showYoY;
    }

    public String getReportType() {
        return reportType;
    }

    public void setReportType(String reportType) {
        this.reportType = reportType;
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

    public Integer getPageSize() {
        return pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }

    public Integer getCurrentPage() {
        return currentPage;
    }

    public void setCurrentPage(Integer currentPage) {
        this.currentPage = currentPage;
    }
}
