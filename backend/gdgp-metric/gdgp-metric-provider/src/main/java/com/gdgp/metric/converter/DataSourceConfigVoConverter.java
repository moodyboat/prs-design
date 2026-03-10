package com.gdgp.metric.converter;

import com.gdgp.metric.entity.DataSourceConfig;
import com.gdgp.metric.service.DataTableDefService;
import com.gdgp.metric.service.DimTableDefService;
import com.gdgp.metric.util.DataSourceUtil;
import com.gdgp.metric.vo.datasource.DataSourceConfigVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.util.List;

/**
 * 数据源配置VO转换器
 * <p>
 * 统一处理DataSourceConfig相关的Entity到VO转换
 * 包括格式化字段、扩展字段、连接测试等
 * <p>
 * 职责：
 * - Entity → VO 转换
 * - 格式化字段（sourceTypeName, statusName等）
 * - 扩展字段（connectionStatus, tableCount等）
 * - 连接测试
 *
 * @author Claude Code
 * @since 2026-03-10
 */
@Component
public class DataSourceConfigVoConverter {

    private static final Logger log = LoggerFactory.getLogger(DataSourceConfigVoConverter.class);

    @Autowired(required = false)
    private DataTableDefService dataTableDefService;

    @Autowired(required = false)
    private DimTableDefService dimTableDefService;

    /**
     * Entity → VO 转换（单个）
     */
    public DataSourceConfigVO toVo(DataSourceConfig entity) {
        if (entity == null) {
            return null;
        }

        DataSourceConfigVO vo = BeanConverter.toVo(entity, DataSourceConfigVO.class);

        // 格式化状态字段
        vo.setStatus(formatIsActiveToString(entity.getIsActive()));

        // 解密密码供前端使用（entity.getPassword()已自动解密）
        vo.setPassword(entity.getPassword());

        // 添加扩展字段
        enrichVo(vo, entity);

        return vo;
    }

    /**
     * 批量 Entity → VO 转换
     */
    public List<DataSourceConfigVO> toVoList(List<DataSourceConfig> entities) {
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
    public com.baomidou.mybatisplus.core.metadata.IPage<DataSourceConfigVO> toVoPage(
            com.baomidou.mybatisplus.core.metadata.IPage<DataSourceConfig> entityPage) {

        if (entityPage == null) {
            return null;
        }

        // 转换记录
        List<DataSourceConfigVO> voRecords = toVoList(entityPage.getRecords());

        // 创建新的分页对象
        com.baomidou.mybatisplus.core.metadata.IPage<DataSourceConfigVO> voPage =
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
    private void enrichVo(DataSourceConfigVO vo, DataSourceConfig entity) {
        // 格式化数据源类型名称
        vo.setSourceTypeName(formatDataSourceType(vo.getSourceType()));

        // 格式化状态名称
        vo.setStatusName(formatStatusFromCode(vo.getStatus()));

        // 构建JDBC URL
        vo.setJdbcUrl(buildJdbcUrl(entity));

        // 密码状态
        if (org.springframework.util.StringUtils.hasText(vo.getPassword())) {
            vo.setPasswordStatus("已设置");
        } else {
            vo.setPasswordStatus("未设置");
        }

        // 扩展字段：关联维度表数量
        if (dimTableDefService != null) {
            try {
                com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.gdgp.metric.entity.DimTableDef> wrapper =
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
                wrapper.eq(com.gdgp.metric.entity.DimTableDef::getSourceId, entity.getId());
                long dimTableCount = dimTableDefService.count(wrapper);
                vo.setDimensionTableCount((int) dimTableCount);
            } catch (Exception e) {
                log.warn("[DataSourceConfigVoConverter] 统计维度表数量失败: sourceId={}",
                    entity.getId(), e);
                vo.setDimensionTableCount(0);
            }
        } else {
            vo.setDimensionTableCount(0);
        }

        // 扩展字段：关联事实表数量
        if (dataTableDefService != null) {
            try {
                com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.gdgp.metric.entity.DataTableDef> wrapper =
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
                wrapper.eq(com.gdgp.metric.entity.DataTableDef::getSourceId, entity.getId());
                long factTableCount = dataTableDefService.count(wrapper);
                vo.setFactTableCount((int) factTableCount);
            } catch (Exception e) {
                log.warn("[DataSourceConfigVoConverter] 统计事实表数量失败: sourceId={}",
                    entity.getId(), e);
                vo.setFactTableCount(0);
            }
        } else {
            vo.setFactTableCount(0);
        }

        // 扩展字段：连接状态（默认为unknown，避免每次查询都测试连接）
        // 优化建议：可以添加异步连接测试或缓存连接状态
        vo.setConnectionStatus("unknown");
        vo.setConnectionStatusName("未知");

        // 默认不为默认数据源
        vo.setIsDefault(false);
    }

    /**
     * 格式化数据源类型
     */
    private String formatDataSourceType(String sourceType) {
        if (!org.springframework.util.StringUtils.hasText(sourceType)) {
            return "未知类型";
        }

        switch (sourceType.toUpperCase()) {
            case "MYSQL":
                return "MySQL";
            case "POSTGRESQL":
                return "PostgreSQL";
            case "ORACLE":
                return "Oracle";
            case "SQLSERVER":
                return "SQL Server";
            default:
                return sourceType;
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

    /**
     * 构建JDBC URL
     */
    private String buildJdbcUrl(DataSourceConfig config) {
        if ("MySQL".equalsIgnoreCase(config.getSourceType())) {
            return String.format("jdbc:mysql://%s:%d/%s?useSSL=false&serverTimezone=Asia/Shanghai",
                    config.getHost(),
                    config.getPort(),
                    config.getDatabaseName()
            );
        }
        // 其他数据库类型可以在此扩展
        return null;
    }
}
