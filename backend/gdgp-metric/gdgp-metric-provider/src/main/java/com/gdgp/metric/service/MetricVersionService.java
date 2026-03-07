package com.gdgp.metric.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.gdgp.metric.entity.MetricBaseInfo;
import com.gdgp.metric.entity.MetricVersion;

import java.util.List;

/**
 * 指标版本管理服务接口
 */
public interface MetricVersionService extends IService<MetricVersion> {

    /**
     * 创建指标版本
     *
     * @param metric 指标信息
     * @param operationType 操作类型（CREATE-创建, UPDATE-更新, DELETE-删除）
     * @param versionComment 版本说明
     * @param operator 操作人
     * @return 版本记录
     */
    MetricVersion createVersion(MetricBaseInfo metric, String operationType, String versionComment, String operator);

    /**
     * 查询指标的所有版本
     *
     * @param metricCode 指标编码
     * @return 版本列表
     */
    List<MetricVersion> getVersionsByMetricCode(String metricCode);

    /**
     * 查询指标的当前版本
     *
     * @param metricCode 指标编码
     * @return 当前版本
     */
    MetricVersion getCurrentVersion(String metricCode);

    /**
     * 分页查询指标版本
     *
     * @param page 分页参数
     * @param metricCode 指标编码
     * @return 版本分页列表
     */
    IPage<MetricVersion> versionHistory(Page<MetricVersion> page, String metricCode);

    /**
     * 回滚到指定版本
     *
     * @param metricCode 指标编码
     * @param version 目标版本号
     * @param operator 操作人
     * @return 回滚后的当前版本
     */
    MetricVersion rollbackToVersion(String metricCode, Integer version, String operator);

    /**
     * 比较两个版本的差异
     *
     * @param metricCode 指标编码
     * @param version1 版本1
     * @param version2 版本2
     * @return 版本差异信息
     */
    String compareVersions(String metricCode, Integer version1, Integer version2);

    /**
     * 删除指定版本（逻辑删除）
     *
     * @param id 版本ID
     * @return 是否成功
     */
    boolean deleteVersion(Long id);

    /**
     * 清理指标的所有历史版本（保留当前版本）
     *
     * @param metricCode 指标编码
     * @return 清理的版本数量
     */
    int cleanHistoryVersions(String metricCode);

    /**
     * 更新版本说明（新增 - F6）
     *
     * @param id 版本ID
     * @param versionComment 版本说明
     * @param operator 操作人
     * @return 是否成功
     */
    boolean updateVersionComment(Long id, String versionComment, String operator);

    /**
     * 更新版本信息（新增 - F6）
     *
     * @param version 版本对象
     * @return 是否成功
     */
    boolean updateVersion(MetricVersion version);
}
