package com.gdgp.metric.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gdgp.metric.entity.MetricLayerScript;
import java.util.List;

/**
 * 层级脚本服务
 */
public interface MetricLayerScriptService extends IService<MetricLayerScript> {

    /**
     * 根据层级查询脚本
     */
    List<MetricLayerScript> getByLayer(Integer layer);

    /**
     * 根据层级编码查询
     */
    MetricLayerScript getByLayerCode(String layerCode);
}
