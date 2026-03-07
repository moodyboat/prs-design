package com.gdgp.metric.dto.dimension;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 维度脊柱SQL生成响应DTO
 */
@ApiModel(description = "维度脊柱SQL生成响应")
public class DimensionSpineResponse {

    @ApiModelProperty(value = "生成的SQL语句")
    private String sql;

    @ApiModelProperty(value = "维度字段列表")
    private java.util.List<DimensionFieldDto> dimensions;

    @ApiModelProperty(value = "涉及的表列表")
    private java.util.List<String> tables;

    public String getSql() {
        return sql;
    }

    public void setSql(String sql) {
        this.sql = sql;
    }

    public java.util.List<DimensionFieldDto> getDimensions() {
        return dimensions;
    }

    public void setDimensions(java.util.List<DimensionFieldDto> dimensions) {
        this.dimensions = dimensions;
    }

    public java.util.List<String> getTables() {
        return tables;
    }

    public void setTables(java.util.List<String> tables) {
        this.tables = tables;
    }

    /**
     * 维度字段信息DTO
     */
    public static class DimensionFieldDto {
        @ApiModelProperty(value = "字段编码")
        private String fieldCode;

        @ApiModelProperty(value = "字段名称")
        private String fieldName;

        @ApiModelProperty(value = "所属表编码")
        private String tableCode;

        public String getFieldCode() {
            return fieldCode;
        }

        public void setFieldCode(String fieldCode) {
            this.fieldCode = fieldCode;
        }

        public String getFieldName() {
            return fieldName;
        }

        public void setFieldName(String fieldName) {
            this.fieldName = fieldName;
        }

        public String getTableCode() {
            return tableCode;
        }

        public void setTableCode(String tableCode) {
            this.tableCode = tableCode;
        }
    }
}
