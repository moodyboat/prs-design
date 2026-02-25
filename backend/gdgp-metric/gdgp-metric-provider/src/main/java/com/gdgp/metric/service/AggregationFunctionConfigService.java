package com.gdgp.metric.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gdgp.metric.entity.AggregationFunctionConfig;

import java.util.List;

/**
 * 聚合函数配置Service接口
 */
public interface AggregationFunctionConfigService extends IService<AggregationFunctionConfig> {

    /**
     * 获取所有启用的聚合函数
     */
    List<AggregationFunctionConfig> getAllActive();
}
