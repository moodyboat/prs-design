package com.gdgp.metric.dto.dimension;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotBlank;

/**
 * SQL验证请求DTO
 */
@ApiModel(description = "SQL验证请求参数")
public class SqlValidationRequest {

    @ApiModelProperty(value = "要验证的SQL语句", required = true)
    @NotBlank(message = "SQL不能为空")
    private String sql;

    public String getSql() {
        return sql;
    }

    public void setSql(String sql) {
        this.sql = sql;
    }

    @Override
    public String toString() {
        return "SqlValidationRequest{" +
                "sql='" + sql + '\'' +
                '}';
    }
}
