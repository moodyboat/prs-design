package com.gdgp.metric.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

/**
 * 聚合函数配置实体类
 * 注意：配置表不包含审计字段（created_by 等），标记为不存在
 */
@TableName("aggregation_function_config")
public class AggregationFunctionConfig extends BaseEntity {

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

    private String functionCode;
    private String functionName;
    private String sqlTemplate;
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

    public String getFunctionCode() {
        return functionCode;
    }

    public void setFunctionCode(String functionCode) {
        this.functionCode = functionCode;
    }

    public String getFunctionName() {
        return functionName;
    }

    public void setFunctionName(String functionName) {
        this.functionName = functionName;
    }

    public String getSqlTemplate() {
        return sqlTemplate;
    }

    public void setSqlTemplate(String sqlTemplate) {
        this.sqlTemplate = sqlTemplate;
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
