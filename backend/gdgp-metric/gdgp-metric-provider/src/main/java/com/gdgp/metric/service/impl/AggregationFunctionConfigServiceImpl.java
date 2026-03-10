package com.gdgp.metric.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gdgp.metric.entity.AggregationFunctionConfig;
import com.gdgp.metric.mapper.AggregationFunctionConfigMapper;
import com.gdgp.metric.service.AggregationFunctionConfigService;
import com.gdgp.metric.util.QueryBuilder;
import org.springframework.stereotype.Service;

import java.util.List;

import com.gdgp.metric.service.BaseService;
/**
 * 聚合函数配置Service实现
 */
@Service
public class AggregationFunctionConfigServiceImpl extends BaseService<AggregationFunctionConfigMapper, AggregationFunctionConfig>
        implements AggregationFunctionConfigService {

    @Override
    public List<AggregationFunctionConfig> getAllActive() {
        // 使用QueryBuilder简化代码：4行 → 3行
        LambdaQueryWrapper<AggregationFunctionConfig> wrapper = QueryBuilder.<AggregationFunctionConfig>of()
                .eq(AggregationFunctionConfig::getIsActive, 1)
                .orderByAsc(AggregationFunctionConfig::getDisplayOrder)
                .build();
        return list(wrapper);
    }
}
