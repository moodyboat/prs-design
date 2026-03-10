package com.gdgp.metric.converter;

import com.gdgp.metric.entity.DataTableDef;
import com.gdgp.metric.service.DataSourceConfigService;
import com.gdgp.metric.service.DataFieldDefService;
import com.gdgp.metric.service.MetricBaseInfoService;
import com.gdgp.metric.vo.fact.DataTableDefVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 事实表定义VO转换器
 * <p>
 * 统一处理DataTableDef相关的Entity到VO转换
 * 包括格式化字段、扩展字段、关联数据等
 * <p>
 * 职责：
 * - Entity → VO 转换
 * - 格式化字段（statusName等）
 * - 扩展字段（recordCount, fieldCount, metricCount等）
 * - 关联查询（sourceName等）
 *
 * @author Claude Code
 * @since 2026-03-10
 */
@Component
public class DataTableDefVoConverter {

    private static final Logger log = LoggerFactory.getLogger(DataTableDefVoConverter.class);

    @Autowired(required = false)
    private DataSourceConfigService dataSourceConfigService;

    @Autowired(required = false)
    private DataFieldDefService dataFieldDefService;

    @Autowired(required = false)
    private MetricBaseInfoService metricBaseInfoService;

    /**
     * Entity → VO 转换（单个）
     */
    public DataTableDefVO toVo(DataTableDef entity) {
        if (entity == null) {
            return null;
        }

        DataTableDefVO vo = BeanConverter.toVo(entity, DataTableDefVO.class);

        // 格式化状态字段
        vo.setStatus(formatIsActiveToString(entity.getIsActive()));

        // 添加扩展字段
        enrichVo(vo, entity);

        return vo;
    }

    /**
     * 批量 Entity → VO 转换
     */
    public List<DataTableDefVO> toVoList(List<DataTableDef> entities) {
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
    public com.baomidou.mybatisplus.core.metadata.IPage<DataTableDefVO> toVoPage(
            com.baomidou.mybatisplus.core.metadata.IPage<DataTableDef> entityPage) {

        if (entityPage == null) {
            return null;
        }

        // 转换记录
        List<DataTableDefVO> voRecords = toVoList(entityPage.getRecords());

        // 创建新的分页对象
        com.baomidou.mybatisplus.core.metadata.IPage<DataTableDefVO> voPage =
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
    private void enrichVo(DataTableDefVO vo, DataTableDef entity) {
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
                log.warn("[DataTableDefVoConverter] 查询数据源名称失败: sourceId={}",
                    entity.getDataSourceId(), e);
            }
        }

        // 扩展字段：字段数量
        if (dataFieldDefService != null && entity.getTableCode() != null) {
            try {
                List<com.gdgp.metric.entity.DataFieldDef> fields =
                    dataFieldDefService.listByTableCode(entity.getTableCode());
                vo.setFieldCount(fields != null ? fields.size() : 0);
            } catch (Exception e) {
                log.warn("[DataTableDefVoConverter] 统计字段数量失败: tableCode={}",
                    entity.getTableCode(), e);
                vo.setFieldCount(0);
            }
        } else {
            vo.setFieldCount(0);
        }

        // 扩展字段：关联指标数量
        if (metricBaseInfoService != null && entity.getTableCode() != null) {
            try {
                com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.gdgp.metric.entity.MetricBaseInfo> wrapper =
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
                wrapper.eq(com.gdgp.metric.entity.MetricBaseInfo::getFactTableCode, entity.getTableCode());
                long metricCount = metricBaseInfoService.count(wrapper);
                vo.setMetricCount((int) metricCount);
            } catch (Exception e) {
                log.warn("[DataTableDefVoConverter] 统计关联指标数量失败: tableCode={}",
                    entity.getTableCode(), e);
                vo.setMetricCount(0);
            }
        } else {
            vo.setMetricCount(0);
        }

        // 扩展字段：记录总数（需要查询数据库，暂时设置为null）
        // 优化建议：可以添加缓存或异步查询优化
        vo.setRecordCount(null);

        // 扩展字段：是否已接入数据（暂时设置为false）
        // 优化建议：可以通过查询表是否有数据来判断
        vo.setHasData(false);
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
