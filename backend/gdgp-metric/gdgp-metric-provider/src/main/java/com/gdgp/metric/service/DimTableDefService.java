package com.gdgp.metric.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.gdgp.metric.dto.DimensionFieldDto;
import com.gdgp.metric.entity.DimTableDef;

import java.util.List;
import java.util.Map;

public interface DimTableDefService extends IService<DimTableDef> {

    /**
     * 分页查询维度表（支持筛选）
     */
    IPage<DimTableDef> queryPage(Page<DimTableDef> page, String tableCode, String tableName, String tableComment, String tableType);

    /**
     * 预览维度表（包含字段列表、记录数、示例数据）
     */
    Map<String, Object> previewDimensionTable(Long id);

    /**
     * 查询维度列表（包括维度和属性）
     */
    List<Map<String, Object>> getDimensionList();

    /**
     * 生成维度查询SQL
     */
    String generateDimensionSql(String tableCode, String columnName, String dimensionName);

    /**
     * 执行SQL查询
     */
    List<Map<String, Object>> executeQuery(String tableCode, String sql);

    /**
     * 生成维度脊柱SQL
     */
    String generateDimensionSpineSql(List<DimensionFieldDto> dimensionFields);
}
