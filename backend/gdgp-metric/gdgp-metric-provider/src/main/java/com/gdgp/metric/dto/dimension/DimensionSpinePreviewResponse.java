package com.gdgp.metric.dto.dimension;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;
import java.util.Map;

/**
 * 维度脊柱SQL预览响应DTO
 */
@ApiModel(description = "维度脊柱SQL预览响应（含数据）")
public class DimensionSpinePreviewResponse extends DimensionSpineResponse {

    @ApiModelProperty(value = "预览数据")
    private List<Map<String, Object>> data;

    @ApiModelProperty(value = "列名列表")
    private List<String> columns;

    @ApiModelProperty(value = "总行数")
    private Long total;

    @ApiModelProperty(value = "执行计划")
    private String executionPlan;

    @ApiModelProperty(value = "执行时间（毫秒）")
    private Long executionTime;

    public List<Map<String, Object>> getData() {
        return data;
    }

    public void setData(List<Map<String, Object>> data) {
        this.data = data;
    }

    public List<String> getColumns() {
        return columns;
    }

    public void setColumns(List<String> columns) {
        this.columns = columns;
    }

    public Long getTotal() {
        return total;
    }

    public void setTotal(Long total) {
        this.total = total;
    }

    public String getExecutionPlan() {
        return executionPlan;
    }

    public void setExecutionPlan(String executionPlan) {
        this.executionPlan = executionPlan;
    }

    public Long getExecutionTime() {
        return executionTime;
    }

    public void setExecutionTime(Long executionTime) {
        this.executionTime = executionTime;
    }
}
