package com.gdgp.metric.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

/**
 * 字段用途配置实体类
 */
@TableName("field_usage_config")
public class FieldUsageConfig extends BaseEntity {

    // 覆盖 BaseEntity 的审计字段，标记为不存在于数据库
    @TableField(exist = false)
    private String createdBy;

    @TableField(exist = false)
    private LocalDateTime createdTime;

    @TableField(exist = false)
    private String updatedBy;

    @TableField(exist = false)
    private LocalDateTime updatedTime;

    @TableField(exist = false)
    private Integer isDeleted;


    private String usageCode;
    private String usageName;
    private String description;
    private Integer displayOrder;
    private Integer isActive;
    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsageCode() {
        return usageCode;
    }

    public void setUsageCode(String usageCode) {
        this.usageCode = usageCode;
    }

    public String getUsageName() {
        return usageName;
    }

    public void setUsageName(String usageName) {
        this.usageName = usageName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }

    public Integer getIsActive() {
        return isActive;
    }

    public void setIsActive(Integer isActive) {
        this.isActive = isActive;
    }

    public LocalDateTime getUpdatedTime() {
        return updatedTime;
    }

    public void setUpdatedTime(LocalDateTime updatedTime) {
        this.updatedTime = updatedTime;
    }
}
