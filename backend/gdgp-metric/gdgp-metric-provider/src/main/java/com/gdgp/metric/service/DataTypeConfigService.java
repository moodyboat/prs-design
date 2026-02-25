package com.gdgp.metric.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gdgp.metric.entity.DataTypeConfig;

import java.util.List;

/**
 * 数据类型配置Service接口
 */
public interface DataTypeConfigService extends IService<DataTypeConfig> {

    /**
     * 获取所有启用的数据类型
     */
    List<DataTypeConfig> getAllActive();
}
