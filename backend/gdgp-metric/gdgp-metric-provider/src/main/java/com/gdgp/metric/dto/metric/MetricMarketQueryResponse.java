package com.gdgp.metric.dto.metric;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;
import java.util.Map;

/**
 * 指标市场查询响应DTO
 */
@ApiModel(description = "指标市场查询响应")
public class MetricMarketQueryResponse {

    @ApiModelProperty(value = "指标数据列表")
    private List<MetricDataRow> records;

    @ApiModelProperty(value = "总记录数")
    private Long total;

    @ApiModelProperty(value = "当前页码")
    private Integer current;

    @ApiModelProperty(value = "每页大小")
    private Integer size;

    @ApiModelProperty(value = "列定义（用于前端展示）")
    private List<ColumnDef> columns;

    @ApiModelProperty(value = "查询统计信息")
    private QueryStatistics statistics;

    /**
     * 指标数据行
     */
    public static class MetricDataRow {
        @ApiModelProperty(value = "指标编码")
        private String metricCode;

        @ApiModelProperty(value = "指标名称")
        private String metricName;

        @ApiModelProperty(value = "数据日期")
        private String dataDate;

        @ApiModelProperty(value = "维度值（JSON格式）")
        private String dimensionValues;

        @ApiModelProperty(value = "维度哈希（用于去重）")
        private String dimensionHash;

        @ApiModelProperty(value = "指标值")
        private Double metricValue;

        @ApiModelProperty(value = "ETL日期")
        private String etlDate;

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

        public String getDataDate() {
            return dataDate;
        }

        public void setDataDate(String dataDate) {
            this.dataDate = dataDate;
        }

        public String getDimensionValues() {
            return dimensionValues;
        }

        public void setDimensionValues(String dimensionValues) {
            this.dimensionValues = dimensionValues;
        }

        public String getDimensionHash() {
            return dimensionHash;
        }

        public void setDimensionHash(String dimensionHash) {
            this.dimensionHash = dimensionHash;
        }

        public Double getMetricValue() {
            return metricValue;
        }

        public void setMetricValue(Double metricValue) {
            this.metricValue = metricValue;
        }

        public String getEtlDate() {
            return etlDate;
        }

        public void setEtlDate(String etlDate) {
            this.etlDate = etlDate;
        }
    }

    /**
     * 列定义
     */
    public static class ColumnDef {
        @ApiModelProperty(value = "列编码")
        private String code;

        @ApiModelProperty(value = "列名称")
        private String name;

        @ApiModelProperty(value = "数据类型")
        private String dataType;

        @ApiModelProperty(value = "列宽度")
        private Integer width;

        @ApiModelProperty(value = "是否可排序")
        private Boolean sortable;

        @ApiModelProperty(value = "是否可筛选")
        private Boolean filterable;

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

        public Boolean getFilterable() {
            return filterable;
        }

        public void setFilterable(Boolean filterable) {
            this.filterable = filterable;
        }
    }

    /**
     * 查询统计信息
     */
    public static class QueryStatistics {
        @ApiModelProperty(value = "执行时间（毫秒）")
        private Long executionTime;

        @ApiModelProperty(value = "影响行数")
        private Long affectedRows;

        @ApiModelProperty(value = "数据总量")
        private Long totalRecords;

        @ApiModelProperty(value = "指标数量")
        private Integer metricCount;

        @ApiModelProperty(value = "维度数量")
        private Integer dimensionCount;

        public Long getExecutionTime() {
            return executionTime;
        }

        public void setExecutionTime(Long executionTime) {
            this.executionTime = executionTime;
        }

        public Long getAffectedRows() {
            return affectedRows;
        }

        public void setAffectedRows(Long affectedRows) {
            this.affectedRows = affectedRows;
        }

        public Long getTotalRecords() {
            return totalRecords;
        }

        public void setTotalRecords(Long totalRecords) {
            this.totalRecords = totalRecords;
        }

        public Integer getMetricCount() {
            return metricCount;
        }

        public void setMetricCount(Integer metricCount) {
            this.metricCount = metricCount;
        }

        public Integer getDimensionCount() {
            return dimensionCount;
        }

        public void setDimensionCount(Integer dimensionCount) {
            this.dimensionCount = dimensionCount;
        }
    }

    // Getters and Setters
    public List<MetricDataRow> getRecords() {
        return records;
    }

    public void setRecords(List<MetricDataRow> records) {
        this.records = records;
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

    public List<ColumnDef> getColumns() {
        return columns;
    }

    public void setColumns(List<ColumnDef> columns) {
        this.columns = columns;
    }

    public QueryStatistics getStatistics() {
        return statistics;
    }

    public void setStatistics(QueryStatistics statistics) {
        this.statistics = statistics;
    }
}
