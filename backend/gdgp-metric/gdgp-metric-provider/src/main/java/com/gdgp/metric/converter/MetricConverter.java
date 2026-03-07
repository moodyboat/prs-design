package com.gdgp.metric.converter;

import com.gdgp.metric.dto.BaseDTO;
import com.gdgp.metric.entity.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 指标相关实体与DTO转换器
 * <p>
 * 使用MapStruct自动生成转换代码，替代手工的BeanUtils.copyProperties
 * </p>
 *
 * @author Claude Code
 * @since 2026-03-07
 */
@Mapper(
    componentModel = "spring",
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
    uses = {
        DimensionRelationConverter.class,
        MetricComponentConverter.class
    }
)
public interface MetricConverter {

    /**
     * Entity -> DTO
     */
    @Mapping(target = "createTime", dateFormat = "yyyy-MM-dd HH:mm:ss")
    BaseDTO.MetricQueryDTO toDTO(MetricBaseInfo entity);

    /**
     * DTO -> Entity
     */
    @Mapping(target = "createTime", dateFormat = "yyyy-MM-dd HH:mm:ss")
    MetricBaseInfo toEntity(BaseDTO.MetricQueryDTO dto);

    /**
     * 维度表 Entity -> DTO
     */
    DimTableDTO toDTO(DimTableDef entity);

    /**
     * 维度表 DTO -> Entity
     */
    DimTableDef toEntity(DimTableDTO dto);

    /**
     * 维度字段 Entity -> DTO
     */
    DimFieldDTO toDTO(DimFieldDef entity);

    /**
     * 维度字段 DTO -> Entity
     */
    DimFieldDef toEntity(DimFieldDTO dto);

    /**
     * 事实表 Entity -> DTO
     */
    FactTableDTO toDTO(DataTableDef entity);

    /**
     * 事实表 DTO -> Entity
     */
    DataTableDef toEntity(FactTableDTO dto);

    /**
     * 维度关联 Entity -> DTO
     */
    @Mapping(target = "parentTableCode", source = "parentTable.tableCode")
    @Mapping(target = "childTableCode", source = "childTable.tableCode")
    DimensionRelationDTO toDTO(DimensionRelation entity);

    /**
     * 批量转换
     */
    List<DimTableDTO> toDimTableDTOList(List<DimTableDef> entities);
    List<DimFieldDTO> toDimFieldDTOList(List<DimFieldDef> entities);
}

/**
 * 维度表DTO
 */
class DimTableDTO {
    private Long id;
    private String tableCode;
    private String tableName;
    private Integer dimensionType;
    private Integer rowCount;
    // getters and setters
}

/**
 * 维度字段DTO
 */
class DimFieldDTO {
    private Long id;
    private String tableCode;
    private String fieldCode;
    private String fieldName;
    private String dataType;
    private Integer isPrimaryKey;
    // getters and setters
}

/**
 * 事实表DTO
 */
class FactTableDTO {
    private Long id;
    private String tableCode;
    private String tableName;
    private String dataSourceId;
    // getters and setters
}

/**
 * 维度关联DTO
 */
class DimensionRelationDTO {
    private Long id;
    private String parentTableCode;
    private String parentFieldCode;
    private String childTableCode;
    private String childFieldCode;
    private String relationType;
    // getters and setters
}

/**
 * 分页查询结果DTO
 */
class PageResultDTO<T> {
    private List<T> records;
    private Long total;
    private Integer current;
    private Integer size;
    // getters and setters
}
