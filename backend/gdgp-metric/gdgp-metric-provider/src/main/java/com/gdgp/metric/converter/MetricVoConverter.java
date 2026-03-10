package com.gdgp.metric.converter;

import com.gdgp.metric.common.Result;
import com.gdgp.metric.entity.MetricBaseInfo;
import com.gdgp.metric.enums.MetricType;
import com.gdgp.metric.vo.metric.MetricBaseInfoVO;
import com.gdgp.metric.service.MetricBaseInfoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 指标VO转换器
 * <p>
 * 统一处理MetricBaseInfo相关的Entity到VO转换
 * 包括格式化字段、扩展字段、关联数据等
 * <p>
 * 职责：
 * - Entity → VO 转换
 * - 格式化字段（metricTypeName, statusName等）
 * - 扩展字段（hasFormula, childMetricCount等）
 *
 * @author Claude Code
 * @since 2026-03-10
 */
@Component
public class MetricVoConverter {

    private static final Logger log = LoggerFactory.getLogger(MetricVoConverter.class);

    @Autowired
    private MetricBaseInfoService metricBaseInfoService;

    /**
     * Entity → VO 转换（单个）
     */
    public MetricBaseInfoVO toVo(MetricBaseInfo entity) {
        if (entity == null) {
            return null;
        }

        MetricBaseInfoVO vo = BeanConverter.toVo(entity, MetricBaseInfoVO.class);

        // 格式化状态字段
        vo.setStatus(formatIsActiveToString(entity.getIsActive()));

        // ✅ 手动映射字段名不匹配的字段：aggregationType → aggregationFunction
        vo.setAggregationFunction(entity.getAggregationType());

        // 添加扩展字段
        enrichVo(vo, entity);

        return vo;
    }

    /**
     * 批量 Entity → VO 转换
     */
    public java.util.List<MetricBaseInfoVO> toVoList(java.util.List<MetricBaseInfo> entities) {
        if (entities == null || entities.isEmpty()) {
            return java.util.Collections.emptyList();
        }

        return entities.stream()
                .map(this::toVo)
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * Page<Entity> → Page<VO> 转换
     */
    public com.baomidou.mybatisplus.core.metadata.IPage<MetricBaseInfoVO> toVoPage(
            com.baomidou.mybatisplus.core.metadata.IPage<MetricBaseInfo> entityPage) {

        if (entityPage == null) {
            return null;
        }

        // 转换记录
        java.util.List<MetricBaseInfoVO> voRecords = toVoList(entityPage.getRecords());

        // 创建新的分页对象
        com.baomidou.mybatisplus.core.metadata.IPage<MetricBaseInfoVO> voPage =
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
    private void enrichVo(MetricBaseInfoVO vo, MetricBaseInfo entity) {
        // 格式化类型名称
        vo.setMetricTypeName(formatMetricType(vo.getMetricType()));

        // 格式化层级名称
        vo.setMetricLevelName(formatMetricLevel(vo.getMetricLevel()));

        // 格式化状态名称
        vo.setStatusName(formatStatusFromCode(vo.getStatus()));

        // 设置扩展字段
        vo.setHasFormula(org.springframework.util.StringUtils.hasText(vo.getFormulaExpression()));

        // 计算子指标数量
        if (vo.getChildMetrics() != null) {
            try {
                com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                java.util.List<java.util.Map<String, Object>> children =
                    mapper.readValue(vo.getChildMetrics(),
                        new com.fasterxml.jackson.core.type.TypeReference<java.util.List<java.util.Map<String, Object>>>() {});
                vo.setChildMetricCount(children != null ? children.size() : 0);
            } catch (Exception e) {
                vo.setChildMetricCount(0);
            }
        } else {
            vo.setChildMetricCount(0);
        }

        // 计算维度数量
        if (vo.getDimensions() != null) {
            try {
                com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                java.util.List<java.util.Map<String, Object>> dimensions =
                    mapper.readValue(vo.getDimensions(),
                        new com.fasterxml.jackson.core.type.TypeReference<java.util.List<java.util.Map<String, Object>>>() {});
                vo.setDimensionCount(dimensions != null ? dimensions.size() : 0);
            } catch (Exception e) {
                vo.setDimensionCount(0);
            }
        } else {
            vo.setDimensionCount(0);
        }
    }

    /**
     * 格式化指标类型
     */
    private String formatMetricType(String metricType) {
        if (!org.springframework.util.StringUtils.hasText(metricType)) {
            return "未知类型";
        }

        try {
            MetricType type = MetricType.fromCode(metricType);
            return type != null ? type.getDescription() : metricType;
        } catch (Exception e) {
            return metricType;
        }
    }

    /**
     * 格式化指标层级
     */
    private String formatMetricLevel(Integer metricLevel) {
        if (metricLevel == null) {
            return "未知层级";
        }
        return "L" + metricLevel;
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
            case "DRAFT":
                return "草稿";
            default:
                return status;
        }
    }
}
