package com.gdgp.metric.converter;

import com.gdgp.metric.entity.DimensionRelation;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * 维度关联转换器
 */
@Mapper(componentModel = "spring")
public interface DimensionRelationConverter {

    @Mapping(target = "parentTableCode", source = "parentTableCode")
    @Mapping(target = "parentFieldCode", source = "parentFieldCode")
    @Mapping(target = "childTableCode", source = "childTableCode")
    @Mapping(target = "childFieldCode", source = "childFieldCode")
    DimensionRelationDTO toDTO(DimensionRelation entity);
}

