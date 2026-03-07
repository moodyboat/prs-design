package com.gdgp.metric.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gdgp.metric.entity.MetricVersion;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 指标版本管理 Mapper
 */
@Mapper
public interface MetricVersionMapper extends BaseMapper<MetricVersion> {

    /**
     * 查询指标的所有版本
     *
     * @param metricCode 指标编码
     * @return 版本列表
     */
    @Select("SELECT * FROM metric_version WHERE metric_code = #{metricCode} AND is_deleted = 0 ORDER BY version DESC")
    List<MetricVersion> selectVersionsByMetricCode(@Param("metricCode") String metricCode);

    /**
     * 查询指标的当前版本
     *
     * @param metricCode 指标编码
     * @return 当前版本
     */
    @Select("SELECT * FROM metric_version WHERE metric_code = #{metricCode} AND is_current = 1 AND is_deleted = 0 LIMIT 1")
    MetricVersion selectCurrentVersion(@Param("metricCode") String metricCode);

    /**
     * 查询指标的最大版本号
     *
     * @param metricCode 指标编码
     * @return 最大版本号
     */
    @Select("SELECT MAX(version) FROM metric_version WHERE metric_code = #{metricCode} AND is_deleted = 0")
    Integer selectMaxVersion(@Param("metricCode") String metricCode);
}
