package com.gdgp.metric.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gdgp.metric.entity.FieldUsageConfig;
import com.gdgp.metric.mapper.FieldUsageConfigMapper;
import com.gdgp.metric.service.FieldUsageConfigService;
import org.springframework.stereotype.Service;

import java.util.List;

import com.gdgp.metric.service.BaseService;
/**
 * 字段用途配置Service实现
 */
@Service
public class FieldUsageConfigServiceImpl extends BaseService<FieldUsageConfigMapper, FieldUsageConfig>
        implements FieldUsageConfigService {

    @Override
    public List<FieldUsageConfig> getAllActive() {
        LambdaQueryWrapper<FieldUsageConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FieldUsageConfig::getIsActive, 1)
                .orderByAsc(FieldUsageConfig::getDisplayOrder);
        return list(wrapper);
    }
}
