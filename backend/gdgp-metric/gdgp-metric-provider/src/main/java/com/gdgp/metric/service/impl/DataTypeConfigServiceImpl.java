package com.gdgp.metric.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gdgp.metric.entity.DataTypeConfig;
import com.gdgp.metric.mapper.DataTypeConfigMapper;
import com.gdgp.metric.service.DataTypeConfigService;
import org.springframework.stereotype.Service;

import java.util.List;

import com.gdgp.metric.service.BaseService;
/**
 * 数据类型配置Service实现
 */
@Service
public class DataTypeConfigServiceImpl extends BaseService<DataTypeConfigMapper, DataTypeConfig>
        implements DataTypeConfigService {

    @Override
    public List<DataTypeConfig> getAllActive() {
        LambdaQueryWrapper<DataTypeConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DataTypeConfig::getIsActive, 1)
                .orderByAsc(DataTypeConfig::getDisplayOrder);
        return list(wrapper);
    }
}
