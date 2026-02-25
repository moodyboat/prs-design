package com.gdgp.metric.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gdgp.metric.entity.AggregationFunctionConfig;
import com.gdgp.metric.mapper.AggregationFunctionConfigMapper;
import com.gdgp.metric.service.AggregationFunctionConfigService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 聚合函数配置Service实现
 */
@Service
public class AggregationFunctionConfigServiceImpl extends ServiceImpl<AggregationFunctionConfigMapper, AggregationFunctionConfig>
        implements AggregationFunctionConfigService {

    @Override
    public List<AggregationFunctionConfig> getAllActive() {
        LambdaQueryWrapper<AggregationFunctionConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AggregationFunctionConfig::getIsActive, 1)
                .orderByAsc(AggregationFunctionConfig::getDisplayOrder);
        return list(wrapper);
    }
}
