package com.gdgp.metric.dto;

import java.util.List;

/**
 * 维度字段DTO
 */
public class DimensionFieldDto {

    /**
     * 表编码
     */
    private String tableCode;

    /**
     * 列名
     */
    private String columnName;

    /**
     * 维度名称（别名）
     */
    private String dimensionName;

    public DimensionFieldDto() {
    }

    public DimensionFieldDto(String tableCode, String columnName, String dimensionName) {
        this.tableCode = tableCode;
        this.columnName = columnName;
        this.dimensionName = dimensionName;
    }

    public String getTableCode() {
        return tableCode;
    }

    public void setTableCode(String tableCode) {
        this.tableCode = tableCode;
    }

    public String getColumnName() {
        return columnName;
    }

    public void setColumnName(String columnName) {
        this.columnName = columnName;
    }

    public String getDimensionName() {
        return dimensionName;
    }

    public void setDimensionName(String dimensionName) {
        this.dimensionName = dimensionName;
    }
}
