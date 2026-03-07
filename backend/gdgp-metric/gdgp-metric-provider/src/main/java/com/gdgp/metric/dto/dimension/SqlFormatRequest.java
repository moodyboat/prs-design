package com.gdgp.metric.dto.dimension;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotBlank;

/**
 * SQL格式化请求DTO
 */
@ApiModel(description = "SQL格式化请求参数")
public class SqlFormatRequest {

    @ApiModelProperty(value = "要格式化的SQL语句", required = true)
    @NotBlank(message = "SQL不能为空")
    private String sql;

    @ApiModelProperty(value = "缩进空格数", example = "2")
    private Integer indentSpaces = 2;

    public String getSql() {
        return sql;
    }

    public void setSql(String sql) {
        this.sql = sql;
    }

    public Integer getIndentSpaces() {
        return indentSpaces;
    }

    public void setIndentSpaces(Integer indentSpaces) {
        this.indentSpaces = indentSpaces;
    }

    @Override
    public String toString() {
        return "SqlFormatRequest{" +
                "sql='" + sql + '\'' +
                ", indentSpaces=" + indentSpaces +
                '}';
    }
}
