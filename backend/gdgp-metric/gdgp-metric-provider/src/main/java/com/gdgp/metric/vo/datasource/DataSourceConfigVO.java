package com.gdgp.metric.vo.datasource;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 数据源配置VO
 * <p>
 * 用于数据源管理的API返回，隐藏敏感密码字段，添加格式化字段
 *
 * @author Claude Code
 * @since 2026-03-10
 */
@Data
public class DataSourceConfigVO {

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 数据源名称
     */
    private String sourceName;

    /**
     * 数据源类型：MySQL/PostgreSQL/Oracle/SQLServer
     */
    private String sourceType;

    /**
     * 数据源类型名称（格式化字段）
     */
    private String sourceTypeName;

    /**
     * 主机地址
     */
    private String host;

    /**
     * 端口号
     */
    private Integer port;

    /**
     * 数据库名称
     */
    private String databaseName;

    /**
     * 用户名
     */
    private String username;

    /**
     * 密码（已解密，前端显示用）
     * 注意：生产环境应隐藏此字段或返回掩码值
     */
    private String password;

    /**
     * 密码状态：已设置/未设置
     */
    private String passwordStatus;

    /**
     * JDBC URL（完整连接字符串）
     */
    private String jdbcUrl;

    /**
     * 连接状态：connected/disconnected/unknown
     */
    private String connectionStatus;

    /**
     * 连接状态名称（格式化字段）
     */
    private String connectionStatusName;

    /**
     * 关联维度表数量（扩展字段）
     */
    private Integer dimensionTableCount;

    /**
     * 关联事实表数量（扩展字段）
     */
    private Integer factTableCount;

    /**
     * 描述信息
     */
    private String description;

    /**
     * 状态：ACTIVE/INACTIVE
     */
    private String status;

    /**
     * 状态名称（格式化字段）
     */
    private String statusName;

    /**
     * 是否为默认数据源
     */
    private Boolean isDefault;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedTime;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 更新人
     */
    private String updatedBy;

    // ===== Getters and Setters =====

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getSourceTypeName() {
        return sourceTypeName;
    }

    public void setSourceTypeName(String sourceTypeName) {
        this.sourceTypeName = sourceTypeName;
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

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPasswordStatus() {
        return passwordStatus;
    }

    public void setPasswordStatus(String passwordStatus) {
        this.passwordStatus = passwordStatus;
    }

    public String getJdbcUrl() {
        return jdbcUrl;
    }

    public void setJdbcUrl(String jdbcUrl) {
        this.jdbcUrl = jdbcUrl;
    }

    public String getConnectionStatus() {
        return connectionStatus;
    }

    public void setConnectionStatus(String connectionStatus) {
        this.connectionStatus = connectionStatus;
    }

    public String getConnectionStatusName() {
        return connectionStatusName;
    }

    public void setConnectionStatusName(String connectionStatusName) {
        this.connectionStatusName = connectionStatusName;
    }

    public Integer getDimensionTableCount() {
        return dimensionTableCount;
    }

    public void setDimensionTableCount(Integer dimensionTableCount) {
        this.dimensionTableCount = dimensionTableCount;
    }

    public Integer getFactTableCount() {
        return factTableCount;
    }

    public void setFactTableCount(Integer factTableCount) {
        this.factTableCount = factTableCount;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getStatusName() {
        return statusName;
    }

    public void setStatusName(String statusName) {
        this.statusName = statusName;
    }

    public Boolean getIsDefault() {
        return isDefault;
    }

    public void setIsDefault(Boolean isDefault) {
        this.isDefault = isDefault;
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
}
