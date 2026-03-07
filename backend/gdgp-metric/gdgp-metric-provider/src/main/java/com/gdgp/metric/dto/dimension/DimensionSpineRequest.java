package com.gdgp.metric.dto.dimension;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotEmpty;
import java.util.List;
import java.util.Map;

/**
 * 维度脊柱SQL生成请求DTO
 */
@ApiModel(description = "维度脊柱SQL生成请求参数")
public class DimensionSpineRequest {

    @ApiModelProperty(value = "维度字段编码列表", example = "[\"customer_no\", \"data_date\", \"product_code\"]", required = true)
    @NotEmpty(message = "维度编码列表不能为空")
    private List<String> dimensionCodes;

    @ApiModelProperty(value = "过滤条件", example = "{\"data_date\": \"2026-03-06\"}", required = false)
    private Map<String, Object> filters;

    public List<String> getDimensionCodes() {
        return dimensionCodes;
    }

    public void setDimensionCodes(List<String> dimensionCodes) {
        this.dimensionCodes = dimensionCodes;
    }

    public Map<String, Object> getFilters() {
        return filters;
    }

    public void setFilters(Map<String, Object> filters) {
        this.filters = filters;
    }

    @Override
    public String toString() {
        return "DimensionSpineRequest{" +
                "dimensionCodes=" + dimensionCodes +
                ", filters=" + filters +
                '}';
    }
}
