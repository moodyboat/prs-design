package com.gdgp.metric.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.gdgp.metric.entity.DataSourceConfig;

/**
 * 数据源配置Service接口
 */
public interface DataSourceConfigService extends IService<DataSourceConfig> {

    /**
     * 分页查询数据源
     */
    IPage<DataSourceConfig> queryPage(Page<DataSourceConfig> page, String sourceName);

    /**
     * 测试数据源连接（通过ID）
     */
    boolean testConnection(Long id);

    /**
     * 测试数据源连接（通过配置对象，用于新增前的测试）
     */
    boolean testConnectionByConfig(DataSourceConfig config);

    /**
     * 获取数据源下的所有表
     */
    java.util.List<java.util.Map<String, Object>> listTables(Long sourceId);

    /**
     * 新增数据源（密码加密）
     */
    boolean create(DataSourceConfig config);

    /**
     * 更新数据源
     */
    boolean update(DataSourceConfig config);

    /**
     * 删除数据源
     */
    boolean delete(Long id);
}
