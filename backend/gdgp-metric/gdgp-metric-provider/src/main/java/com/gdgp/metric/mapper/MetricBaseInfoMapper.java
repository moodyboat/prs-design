package com.gdgp.metric.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gdgp.metric.entity.MetricBaseInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * L0基础指标Mapper
 */
@Mapper
public interface MetricBaseInfoMapper extends BaseMapper<MetricBaseInfo> {

    /**
     * 查询基础指标列表（根据事实表ID）
     */
    @Select("SELECT * FROM metric_base_info WHERE fact_table_code = #{factTableCode} AND is_deleted = 0")
    List<MetricBaseInfo> listByFactTable(@Param("factTableCode") String factTableCode);
}
