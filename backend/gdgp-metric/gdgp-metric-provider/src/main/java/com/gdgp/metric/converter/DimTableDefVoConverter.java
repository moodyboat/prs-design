package com.gdgp.metric.converter;

import com.gdgp.metric.entity.DimTableDef;
import com.gdgp.metric.service.DataSourceConfigService;
import com.gdgp.metric.service.DimFieldDefService;
import com.gdgp.metric.vo.dimension.DimTableDefVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 维度表定义VO转换器
 * <p>
 * 统一处理DimTableDef相关的Entity到VO转换
 * 包括格式化字段、扩展字段、关联数据等
 * <p>
 * 职责：
 * - Entity → VO 转换
 * - 格式化字段（tableTypeName, statusName等）
 * - 扩展字段（recordCount, fieldCount等）
 * - 关联查询（sourceName等）
 *
 * @author Claude Code
 * @since 2026-03-10
 */
@Component
public class DimTableDefVoConverter {

    private static final Logger log = LoggerFactory.getLogger(DimTableDefVoConverter.class);

    @Autowired(required = false)
    private DataSourceConfigService dataSourceConfigService;

    @Autowired(required = false)
    private DimFieldDefService dimFieldDefService;

    /**
     * Entity → VO 转换（单个）
     */
    public DimTableDefVO toVo(DimTableDef entity) {
        if (entity == null) {
            return null;
        }

        DimTableDefVO vo = BeanConverter.toVo(entity, DimTableDefVO.class);

        // DimTableDef doesn't have isActive field, default to ACTIVE
        vo.setStatus("ACTIVE");

        // 添加扩展字段
        enrichVo(vo, entity);

        return vo;
    }

    /**
     * 批量 Entity → VO 转换
     */
    public List<DimTableDefVO> toVoList(List<DimTableDef> entities) {
        if (entities == null || entities.isEmpty()) {
            return List.of();
        }

        return entities.stream()
                .map(this::toVo)
                .toList();
    }

    /**
     * Page<Entity> → Page<VO> 转换
     */
    public com.baomidou.mybatisplus.core.metadata.IPage<DimTableDefVO> toVoPage(
            com.baomidou.mybatisplus.core.metadata.IPage<DimTableDef> entityPage) {

        if (entityPage == null) {
            return null;
        }

        // 转换记录
        List<DimTableDefVO> voRecords = toVoList(entityPage.getRecords());

        // 创建新的分页对象
        com.baomidou.mybatisplus.core.metadata.IPage<DimTableDefVO> voPage =
            new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(
                entityPage.getCurrent(),
                entityPage.getSize(),
                entityPage.getTotal()
            );
        voPage.setRecords(voRecords);

        return voPage;
    }

    /**
     * 丰富VO字段（添加格式化字段和扩展字段）
     */
    private void enrichVo(DimTableDefVO vo, DimTableDef entity) {
        // 格式化表类型名称
        vo.setTableTypeName(formatTableType(vo.getTableType()));

        // 格式化状态名称
        vo.setStatusName(formatStatusFromCode(vo.getStatus()));

        // 关联查询：数据源名称
        if (entity.getDataSourceId() != null && dataSourceConfigService != null) {
            try {
                com.gdgp.metric.entity.DataSourceConfig dataSource =
                    dataSourceConfigService.getById(entity.getDataSourceId());
                if (dataSource != null) {
                    vo.setSourceName(dataSource.getSourceName());
                }
            } catch (Exception e) {
                log.warn("[DimTableDefVoConverter] 查询数据源名称失败: sourceId={}",
                    entity.getDataSourceId(), e);
            }
        }

        // 扩展字段：字段数量
        if (dimFieldDefService != null && entity.getTableCode() != null) {
            try {
                com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.gdgp.metric.entity.DimFieldDef> wrapper =
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
                wrapper.eq(com.gdgp.metric.entity.DimFieldDef::getTableCode, entity.getTableCode());
                long fieldCount = dimFieldDefService.count(wrapper);
                vo.setFieldCount((int) fieldCount);
            } catch (Exception e) {
                log.warn("[DimTableDefVoConverter] 统计字段数量失败: tableCode={}",
                    entity.getTableCode(), e);
                vo.setFieldCount(0);
            }
        } else {
            vo.setFieldCount(0);
        }

        // 扩展字段：记录总数（需要查询数据库，这里暂时设置为null）
        // 优化建议：可以添加缓存或异步查询优化
        vo.setRecordCount(null);
    }

    /**
     * 格式化表类型
     */
    private String formatTableType(String tableType) {
        if (!org.springframework.util.StringUtils.hasText(tableType)) {
            return "未知类型";
        }

        switch (tableType) {
            case "default":
                return "默认维度表";
            case "custom":
                return "自定义维度表";
            default:
                return tableType;
        }
    }

    /**
     * 格式化状态值（Integer → String）
     */
    private String formatIsActiveToString(Integer isActive) {
        if (isActive == null) {
            return "INACTIVE";
        }
        return isActive == 1 ? "ACTIVE" : "INACTIVE";
    }

    /**
     * 格式化状态名称（从status字符串）
     */
    private String formatStatusFromCode(String status) {
        if (!org.springframework.util.StringUtils.hasText(status)) {
            return "未知状态";
        }

        switch (status) {
            case "ACTIVE":
                return "启用";
            case "INACTIVE":
                return "禁用";
            default:
                return status;
        }
    }
}
