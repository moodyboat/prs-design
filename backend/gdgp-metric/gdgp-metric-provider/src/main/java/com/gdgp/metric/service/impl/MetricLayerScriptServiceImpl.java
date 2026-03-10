package com.gdgp.metric.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gdgp.metric.entity.MetricLayerScript;
import com.gdgp.metric.mapper.MetricLayerScriptMapper;
import com.gdgp.metric.service.MetricLayerScriptService;
import org.springframework.stereotype.Service;

import java.util.List;

import com.gdgp.metric.service.BaseService;
/**
 * 层级脚本服务实现
 */
@Service
public class MetricLayerScriptServiceImpl extends BaseService<MetricLayerScriptMapper, MetricLayerScript>
        implements MetricLayerScriptService {

    @Override
    public List<MetricLayerScript> getByLayer(Integer layer) {
        return list(new LambdaQueryWrapper<MetricLayerScript>()
                .eq(MetricLayerScript::getLayerLevel, layer)
                .eq(MetricLayerScript::getIsActive, 1)
                .eq(MetricLayerScript::getIsDeleted, 0)
                .orderByDesc(MetricLayerScript::getCreatedTime));
    }

    @Override
    public MetricLayerScript getByLayerCode(String layerCode) {
        return getOne(new LambdaQueryWrapper<MetricLayerScript>()
                .eq(MetricLayerScript::getLayerCode, layerCode)
                .eq(MetricLayerScript::getIsActive, 1)
                .eq(MetricLayerScript::getIsDeleted, 0));
    }
}
