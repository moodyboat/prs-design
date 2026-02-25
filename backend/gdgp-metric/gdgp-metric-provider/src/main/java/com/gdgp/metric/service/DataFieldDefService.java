package com.gdgp.metric.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gdgp.metric.entity.DataFieldDef;

import java.util.List;

/**
 * 数据字段服务接口
 */
public interface DataFieldDefService {

    /**
     * 分页查询
     */
    IPage<DataFieldDef> page(Page<DataFieldDef> page, LambdaQueryWrapper<DataFieldDef> queryWrapper);

    /**
     * 根据ID查询
     */
    DataFieldDef getById(Long id);

    /**
     * 保存
     */
    boolean save(DataFieldDef dataFieldDef);

    /**
     * 更新
     */
    boolean updateById(DataFieldDef dataFieldDef);

    /**
     * 删除
     */
    boolean removeById(Long id);

    /**
     * 根据表编码查询字段列表
     */
    List<DataFieldDef> listByTableCode(String tableCode);
}
