package com.gdgp.metric.dto.metric;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * 数据导出请求DTO
 */
@ApiModel(description = "数据导出请求")
public class DataExportRequest {

    @ApiModelProperty(value = "指标编码列表", required = true, example = "[\"M001\", \"M002\"]")
    @NotEmpty(message = "指标编码列表不能为空")
    private List<String> metricCodes;

    @ApiModelProperty(value = "维度筛选条件", example = "{\"org_id\": \"123\"}")
    private Map<String, Object> dimensionFilters;

    @ApiModelProperty(value = "开始日期", example = "2024-01-01")
    private String startDate;

    @ApiModelProperty(value = "结束日期", example = "2024-12-31")
    private String endDate;

    @ApiModelProperty(value = "导出格式", required = true, example = "EXCEL")
    @NotNull(message = "导出格式不能为空")
    private String exportFormat; // EXCEL, CSV, JSON

    @ApiModelProperty(value = "是否包含表头", example = "true")
    private Boolean includeHeader = true;

    @ApiModelProperty(value = "文件名", example = "指标数据导出")
    private String fileName;

    @ApiModelProperty(value = "是否压缩", example = "false")
    private Boolean compress = false;

    @ApiModelProperty(value = "导出字段列表（为空则导出所有字段）")
    private List<String> exportFields;

    @ApiModelProperty(value = "行维度（用于分组）")
    private List<String> rowDimensions;

    @ApiModelProperty(value = "最大导出行数（0表示不限制）", example = "100000")
    private Integer maxRows = 100000;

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

    public String getExportFormat() {
        return exportFormat;
    }

    public void setExportFormat(String exportFormat) {
        this.exportFormat = exportFormat;
    }

    public Boolean getIncludeHeader() {
        return includeHeader;
    }

    public void setIncludeHeader(Boolean includeHeader) {
        this.includeHeader = includeHeader;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public Boolean getCompress() {
        return compress;
    }

    public void setCompress(Boolean compress) {
        this.compress = compress;
    }

    public List<String> getExportFields() {
        return exportFields;
    }

    public void setExportFields(List<String> exportFields) {
        this.exportFields = exportFields;
    }

    public List<String> getRowDimensions() {
        return rowDimensions;
    }

    public void setRowDimensions(List<String> rowDimensions) {
        this.rowDimensions = rowDimensions;
    }

    public Integer getMaxRows() {
        return maxRows;
    }

    public void setMaxRows(Integer maxRows) {
        this.maxRows = maxRows;
    }
}
