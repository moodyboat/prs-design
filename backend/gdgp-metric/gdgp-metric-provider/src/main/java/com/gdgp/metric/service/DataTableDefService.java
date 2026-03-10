package com.gdgp.metric.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.gdgp.metric.entity.DataTableDef;

import java.util.Map;

public interface DataTableDefService extends IService<DataTableDef> {

    /**
     * 分页查询
     */
    IPage<DataTableDef> page(Page<DataTableDef> page, LambdaQueryWrapper<DataTableDef> queryWrapper);

    /**
     * 保存
     */
    boolean save(DataTableDef dataTableDef);

    /**
     * 更新
     */
    boolean updateById(DataTableDef dataTableDef);

    /**
     * 删除
     */
    boolean removeById(Long id);

    /**
     * 同步表结构
     */
    Map<String, Object> syncSchema(String tableCode);

    /**
     * 预览事实表
     */
    Map<String, Object> previewFactTable(Long id);

    /**
     * 数据质量检核
     */
    Map<String, Object> qualityCheck(String tableCode);
}
