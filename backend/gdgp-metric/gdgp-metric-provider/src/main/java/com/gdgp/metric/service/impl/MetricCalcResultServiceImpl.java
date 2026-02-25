package com.gdgp.metric.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gdgp.metric.entity.MetricCalcResult;
import com.gdgp.metric.mapper.MetricCalcResultMapper;
import com.gdgp.metric.service.MetricCalcResultService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class MetricCalcResultServiceImpl extends ServiceImpl<MetricCalcResultMapper, MetricCalcResult>
        implements MetricCalcResultService {

    @Override
    public boolean batchCalculate(List<String> metricCodes) {
        // TODO: 实现批量计算逻辑
        // 1. 遍历指标列表
        // 2. 获取每个指标的SQL
        // 3. 执行SQL
        // 4. 存储结果
        return true;
    }

    @Override
    public boolean calculate(String metricCode) {
        // TODO: 实现单个指标计算
        // 1. 获取指标SQL
        // 2. 执行SQL
        // 3. 存储结果
        return true;
    }
}
