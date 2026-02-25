package com.gdgp.metric.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gdgp.metric.entity.DataSourceConfig;
import com.gdgp.metric.mapper.DataSourceConfigMapper;
import com.gdgp.metric.service.DataSourceConfigService;
import com.gdgp.metric.util.AesEncryptUtil;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 数据源配置Service实现
 */
@Service
public class DataSourceConfigServiceImpl extends ServiceImpl<DataSourceConfigMapper, DataSourceConfig>
        implements DataSourceConfigService {

    private static final String ENCRYPTION_KEY = "12345678901234567890123456789012"; // 32字节
    private static final String ENCRYPTION_IV = "1234567890123456"; // 16字节

    @Override
    public IPage<DataSourceConfig> queryPage(Page<DataSourceConfig> page, String sourceName) {
        LambdaQueryWrapper<DataSourceConfig> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(sourceName)) {
            wrapper.like(DataSourceConfig::getSourceName, sourceName);
        }
        wrapper.orderByDesc(DataSourceConfig::getCreatedTime);
        return page(page, wrapper);
    }

    @Override
    public boolean testConnection(Long id) {
        DataSourceConfig config = getById(id);
        if (config == null) {
            throw new RuntimeException("数据源不存在");
        }

        // TODO: 实现数据库连接测试
        // 1. 解密密码
        // 2. 根据数据源类型加载驱动
        // 3. 建立连接测试
        return true;
    }

    @Override
    public boolean create(DataSourceConfig config) {
        // 密码加密
        String encryptedPassword = AesEncryptUtil.encrypt(
                config.getPasswordEncrypted(),
                ENCRYPTION_KEY,
                ENCRYPTION_IV
        );
        config.setPasswordEncrypted(encryptedPassword);
        return save(config);
    }

    @Override
    public boolean update(DataSourceConfig config) {
        // 获取旧配置
        DataSourceConfig oldConfig = getById(config.getId());
        if (oldConfig == null) {
            throw new RuntimeException("数据源不存在");
        }

        // 如果密码被修改（与原密码不同），重新加密
        if (config.getPasswordEncrypted() != null && !config.getPasswordEncrypted().equals(oldConfig.getPasswordEncrypted())) {
            String encryptedPassword = AesEncryptUtil.encrypt(
                    config.getPasswordEncrypted(),
                    ENCRYPTION_KEY,
                    ENCRYPTION_IV
            );
            config.setPasswordEncrypted(encryptedPassword);
        }
        return updateById(config);
    }

    @Override
    public boolean delete(Long id) {
        return removeById(id);
    }
}
