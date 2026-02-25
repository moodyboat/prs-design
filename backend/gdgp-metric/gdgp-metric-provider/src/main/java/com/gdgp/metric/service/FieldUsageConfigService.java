package com.gdgp.metric.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gdgp.metric.entity.FieldUsageConfig;

import java.util.List;

/**
 * 字段用途配置Service接口
 */
public interface FieldUsageConfigService extends IService<FieldUsageConfig> {

    /**
     * 获取所有启用的字段用途
     */
    List<FieldUsageConfig> getAllActive();
}
