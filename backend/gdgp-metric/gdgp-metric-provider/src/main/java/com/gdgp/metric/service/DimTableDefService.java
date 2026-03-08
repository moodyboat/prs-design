package com.gdgp.metric.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.gdgp.metric.entity.DimTableDef;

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
}
