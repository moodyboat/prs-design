package com.gdgp.metric.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.gdgp.metric.util.AesEncryptUtil;

import java.time.LocalDateTime;

/**
 * 数据源配置实体类
 */
@TableName("data_source_config")
public class DataSourceConfig {

    // 密钥配置（与DataSourceConfigServiceImpl保持一致）
    private static final String ENCRYPTION_KEY = "12345678901234567890123456789012"; // 32字节
    private static final String ENCRYPTION_IV = "1234567890123456"; // 16字节

    @TableId(type = IdType.AUTO)
    private Long id;

    private String sourceName;
    private String sourceType;
    private String host;
    private Integer port;
    private String databaseName;
    private String username;
    private String passwordEncrypted;  // 数据库中存储的加密密码

    // 以下字段在数据库中不存在，标记为非表字段
    @TableField(exist = false)
    private String sourceCode;
    @TableField(exist = false)
    private String schemaName;
    @TableField(exist = false)
    private String connectionParams;
    @TableField(exist = false)
    private Integer isEnable;
    @TableField(exist = false)
    private String password;  // 临时字段，用于返回解密后的明文密码给前端

    private Integer isActive;

    private String createdBy;

    private String updatedBy;

    private LocalDateTime createdTime;

    private LocalDateTime updatedTime;

    @TableLogic
    private Integer isDeleted;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSourceCode() {
        return sourceCode;
    }

    public void setSourceCode(String sourceCode) {
        this.sourceCode = sourceCode;
    }

    public String getSourceName() {
        return sourceName;
    }

    public void setSourceName(String sourceName) {
        this.sourceName = sourceName;
    }

    public String getSourceType() {
        return sourceType;
    }

    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public Integer getPort() {
        return port;
    }

    public void setPort(Integer port) {
        this.port = port;
    }

    public String getDatabaseName() {
        return databaseName;
    }

    public void setDatabaseName(String databaseName) {
        this.databaseName = databaseName;
    }

    public String getSchemaName() {
        return schemaName;
    }

    public void setSchemaName(String schemaName) {
        this.schemaName = schemaName;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordEncrypted() {
        return passwordEncrypted;
    }

    public void setPasswordEncrypted(String passwordEncrypted) {
        this.passwordEncrypted = passwordEncrypted;
    }

    /**
     * 获取解密后的明文密码
     * 如果password字段有值，直接返回（前端传入或已解密）
     * 否则解密passwordEncrypted字段并返回
     *
     * @return 明文密码
     */
    public String getPassword() {
        // 优先返回已解密的密码（用于前端传入的情况）
        if (this.password != null && !this.password.isEmpty()) {
            return this.password;
        }

        // 解密加密的密码
        if (this.passwordEncrypted != null && !this.passwordEncrypted.isEmpty()) {
            try {
                return AesEncryptUtil.decrypt(
                    this.passwordEncrypted,
                    ENCRYPTION_KEY,
                    ENCRYPTION_IV
                );
            } catch (Exception e) {
                // 解密失败，返回null
                return null;
            }
        }

        return null;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConnectionParams() {
        return connectionParams;
    }

    public void setConnectionParams(String connectionParams) {
        this.connectionParams = connectionParams;
    }

    public Integer getIsEnable() {
        return isEnable;
    }

    public void setIsEnable(Integer isEnable) {
        this.isEnable = isEnable;
    }

    public Integer getIsActive() {
        return isActive;
    }

    public void setIsActive(Integer isActive) {
        this.isActive = isActive;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }

    public Integer getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Integer isDeleted) {
        this.isDeleted = isDeleted;
    }

    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    public void setCreatedTime(LocalDateTime createdTime) {
        this.createdTime = createdTime;
    }

    public LocalDateTime getUpdatedTime() {
        return updatedTime;
    }

    public void setUpdatedTime(LocalDateTime updatedTime) {
        this.updatedTime = updatedTime;
    }
}
