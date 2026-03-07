package com.gdgp.metric.dto.metric;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;
import java.util.Map;

/**
 * 多指标报表生成响应DTO
 */
@ApiModel(description = "多指标报表生成响应")
public class MetricReportResponse {

    @ApiModelProperty(value = "报表数据")
    private List<ReportRow> records;

    @ApiModelProperty(value = "报表列定义")
    private List<ReportColumn> columns;

    @ApiModelProperty(value = "行维度列表")
    private List<String> rowDimensions;

    @ApiModelProperty(value = "列维度列表")
    private List<String> columnDimensions;

    @ApiModelProperty(value = "指标列表")
    private List<MetricInfo> metrics;

    @ApiModelProperty(value = "总计行")
    private Map<String, Object> totals;

    @ApiModelProperty(value = "统计信息")
    private ReportStatistics statistics;

    @ApiModelProperty(value = "报表类型")
    private String reportType;

    @ApiModelProperty(value = "总记录数")
    private Long total;

    @ApiModelProperty(value = "当前页")
    private Integer current;

    @ApiModelProperty(value = "每页大小")
    private Integer size;

    /**
     * 报表数据行
     */
    public static class ReportRow {
        @ApiModelProperty(value = "维度值")
        private Map<String, Object> dimensionValues;

        @ApiModelProperty(value = "指标值（key为指标编码）")
        private Map<String, Object> metricValues;

        @ApiModelProperty(value = "行号")
        private Integer rowNum;

        public Map<String, Object> getDimensionValues() {
            return dimensionValues;
        }

        public void setDimensionValues(Map<String, Object> dimensionValues) {
            this.dimensionValues = dimensionValues;
        }

        public Map<String, Object> getMetricValues() {
            return metricValues;
        }

        public void setMetricValues(Map<String, Object> metricValues) {
            this.metricValues = metricValues;
        }

        public Integer getRowNum() {
            return rowNum;
        }

        public void setRowNum(Integer rowNum) {
            this.rowNum = rowNum;
        }
    }

    /**
     * 报表列定义
     */
    public static class ReportColumn {
        @ApiModelProperty(value = "列编码")
        private String code;

        @ApiModelProperty(value = "列名称")
        private String name;

        @ApiModelProperty(value = "列类型")
        private String type; // DIMENSION, METRIC, CALCULATED

        @ApiModelProperty(value = "数据类型")
        private String dataType; // STRING, NUMBER, DATE

        @ApiModelProperty(value = "列宽")
        private Integer width;

        @ApiModelProperty(value = "是否可排序")
        private Boolean sortable;

        @ApiModelProperty(value = "格式化模式")
        private String formatPattern;

        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getDataType() {
            return dataType;
        }

        public void setDataType(String dataType) {
            this.dataType = dataType;
        }

        public Integer getWidth() {
            return width;
        }

        public void setWidth(Integer width) {
            this.width = width;
        }

        public Boolean getSortable() {
            return sortable;
        }

        public void setSortable(Boolean sortable) {
            this.sortable = sortable;
        }

        public String getFormatPattern() {
            return formatPattern;
        }

        public void setFormatPattern(String formatPattern) {
            this.formatPattern = formatPattern;
        }
    }

    /**
     * 指标信息
     */
    public static class MetricInfo {
        @ApiModelProperty(value = "指标编码")
        private String metricCode;

        @ApiModelProperty(value = "指标名称")
        private String metricName;

        @ApiModelProperty(value = "指标单位")
        private String unit;

        @ApiModelProperty(value = "数据格式")
        private String format;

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

        public String getUnit() {
            return unit;
        }

        public void setUnit(String unit) {
            this.unit = unit;
        }

        public String getFormat() {
            return format;
        }

        public void setFormat(String format) {
            this.format = format;
        }
    }

    /**
     * 报表统计信息
     */
    public static class ReportStatistics {
        @ApiModelProperty(value = "总行数")
        private Long totalRows;

        @ApiModelProperty(value = "总列数")
        private Integer totalColumns;

        @ApiModelProperty(value = "生成时间（毫秒）")
        private Long generationTime;

        @ApiModelProperty(value = "数据时间范围")
        private String dateRange;

        public Long getTotalRows() {
            return totalRows;
        }

        public void setTotalRows(Long totalRows) {
            this.totalRows = totalRows;
        }

        public Integer getTotalColumns() {
            return totalColumns;
        }

        public void setTotalColumns(Integer totalColumns) {
            this.totalColumns = totalColumns;
        }

        public Long getGenerationTime() {
            return generationTime;
        }

        public void setGenerationTime(Long generationTime) {
            this.generationTime = generationTime;
        }

        public String getDateRange() {
            return dateRange;
        }

        public void setDateRange(String dateRange) {
            this.dateRange = dateRange;
        }
    }

    // Getters and Setters
    public List<ReportRow> getRecords() {
        return records;
    }

    public void setRecords(List<ReportRow> records) {
        this.records = records;
    }

    public List<ReportColumn> getColumns() {
        return columns;
    }

    public void setColumns(List<ReportColumn> columns) {
        this.columns = columns;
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

    public List<MetricInfo> getMetrics() {
        return metrics;
    }

    public void setMetrics(List<MetricInfo> metrics) {
        this.metrics = metrics;
    }

    public Map<String, Object> getTotals() {
        return totals;
    }

    public void setTotals(Map<String, Object> totals) {
        this.totals = totals;
    }

    public ReportStatistics getStatistics() {
        return statistics;
    }

    public void setStatistics(ReportStatistics statistics) {
        this.statistics = statistics;
    }

    public String getReportType() {
        return reportType;
    }

    public void setReportType(String reportType) {
        this.reportType = reportType;
    }

    public Long getTotal() {
        return total;
    }

    public void setTotal(Long total) {
        this.total = total;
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
}
