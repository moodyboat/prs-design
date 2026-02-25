package com.gdgp.metric.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gdgp.metric.entity.MetricVersion;
import java.util.Map;

/**
 * 版本管理服务接口
 */
public interface MetricVersionService extends IService<MetricVersion> {

    /**
     * 创建版本快照
     */
    MetricVersion createSnapshot(String versionName, String versionDesc);

    /**
     * 对比两个版本
     */
    Map<String, Object> compareVersions(String versionNo1, String versionNo2);

    /**
     * 回滚到指定版本
     */
    boolean rollbackToVersion(String versionNo);
}
