package com.gdgp.metric.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gdgp.metric.entity.MetricScript;

public interface MetricScriptService extends IService<MetricScript> {

    /**
     * 自动生成脚本
     */
    String autoGenerateScript(String metricCode);

    /**
     * 计算脚本哈希
     */
    String calculateScriptHash(String scriptContent);

    /**
     * 执行脚本
     */
    boolean executeScript(String scriptCode);
}
