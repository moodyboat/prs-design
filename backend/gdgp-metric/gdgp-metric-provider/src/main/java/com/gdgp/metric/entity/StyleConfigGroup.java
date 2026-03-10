package com.gdgp.metric.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

/**
 * 样式分组实体类
 */
@TableName("style_config_group")
public class StyleConfigGroup extends BaseEntity {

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


    /**
     * 分组编码（如：brand, menu, button）
     */
    private String groupCode;

    /**
     * 分组名称
     */
    private String groupName;

    /**
     * 分组类型（global/component）
     */
    private String groupCategory;

    /**
     * 显示顺序
     */
    private Integer displayOrder;

    /**
     * 分组描述
     */
    private String description;

    /**
     * 是否激活
     */
    private Integer isActive;

    /**
     * 创建时间
     */
    /**
     * 更新时间
     */
    /**
     * 是否删除（逻辑删除）
     */
    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getGroupCode() {
        return groupCode;
    }

    public void setGroupCode(String groupCode) {
        this.groupCode = groupCode;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public String getGroupCategory() {
        return groupCategory;
    }

    public void setGroupCategory(String groupCategory) {
        this.groupCategory = groupCategory;
    }

    public Integer getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getIsActive() {
        return isActive;
    }

    public void setIsActive(Integer isActive) {
        this.isActive = isActive;
    }

    @Override
    public String toString() {
        return "StyleConfigGroup{" +
                "id=" + id +
                ", groupCode='" + groupCode + '\'' +
                ", groupName='" + groupName + '\'' +
                ", groupCategory='" + groupCategory + '\'' +
                ", displayOrder=" + displayOrder +
                ", description='" + description + '\'' +
                ", isActive=" + isActive +
                ", createdTime=" + createdTime +
                ", updatedTime=" + updatedTime +
                ", isDeleted=" + isDeleted +
                '}';
    }
}
