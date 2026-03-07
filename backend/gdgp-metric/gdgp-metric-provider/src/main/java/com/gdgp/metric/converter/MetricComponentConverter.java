package com.gdgp.metric.converter;

import com.gdgp.metric.entity.MetricComponent;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * 指标组件转换器
 */
@Mapper(componentModel = "spring")
public interface MetricComponentConverter {

    @Mapping(target = "metricCodes", source = "componentMetricIds")
    MetricComponentDTO toDTO(MetricComponent entity);
}

/**
 * 指标组件DTO
 */
class MetricComponentDTO {
    private Long id;
    private String metricCode;
    private String metricIds;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMetricCode() {
        return metricCode;
    }

    public void setMetricCode(String metricCode) {
        this.metricCode = metricCode;
    }

    public String getMetricIds() {
        return metricIds;
    }

    public void setMetricIds(String metricIds) {
        this.metricIds = metricIds;
    }
}
