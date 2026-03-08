package com.gdgp.metric.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

/**
 * 样式配置项实体类
 */
@TableName("style_config_item")
public class StyleConfigItem {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 所属分组编码
     */
    private String groupCode;

    /**
     * 配置项编码（如：primaryColor, fontSize）
     */
    private String itemCode;

    /**
     * 配置项名称
     */
    private String itemName;

    /**
     * 值类型（color/font-size/spacing等）
     */
    private String valueType;

    /**
     * 默认值
     */
    private String defaultValue;

    /**
     * CSS变量名（如：--el-color-primary）
     */
    private String cssVarName;

    /**
     * 输入控件类型（color-picker/text/select等）
     */
    private String inputType;

    /**
     * 可选值列表（JSON）
     */
    private String valueOptions;

    /**
     * 是否必填
     */
    private Integer isRequired;

    /**
     * 显示顺序
     */
    private Integer displayOrder;

    /**
     * 配置项说明
     */
    private String description;

    /**
     * 创建时间
     */
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    private LocalDateTime updatedTime;

    /**
     * 是否删除（逻辑删除）
     */
    @TableLogic
    private Integer isDeleted;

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

    public String getItemCode() {
        return itemCode;
    }

    public void setItemCode(String itemCode) {
        this.itemCode = itemCode;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getValueType() {
        return valueType;
    }

    public void setValueType(String valueType) {
        this.valueType = valueType;
    }

    public String getDefaultValue() {
        return defaultValue;
    }

    public void setDefaultValue(String defaultValue) {
        this.defaultValue = defaultValue;
    }

    public String getCssVarName() {
        return cssVarName;
    }

    public void setCssVarName(String cssVarName) {
        this.cssVarName = cssVarName;
    }

    public String getInputType() {
        return inputType;
    }

    public void setInputType(String inputType) {
        this.inputType = inputType;
    }

    public String getValueOptions() {
        return valueOptions;
    }

    public void setValueOptions(String valueOptions) {
        this.valueOptions = valueOptions;
    }

    public Integer getIsRequired() {
        return isRequired;
    }

    public void setIsRequired(Integer isRequired) {
        this.isRequired = isRequired;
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

    public Integer getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Integer isDeleted) {
        this.isDeleted = isDeleted;
    }

    @Override
    public String toString() {
        return "StyleConfigItem{" +
                "id=" + id +
                ", groupCode='" + groupCode + '\'' +
                ", itemCode='" + itemCode + '\'' +
                ", itemName='" + itemName + '\'' +
                ", valueType='" + valueType + '\'' +
                ", defaultValue='" + defaultValue + '\'' +
                ", cssVarName='" + cssVarName + '\'' +
                ", inputType='" + inputType + '\'' +
                ", valueOptions='" + valueOptions + '\'' +
                ", isRequired=" + isRequired +
                ", displayOrder=" + displayOrder +
                ", description='" + description + '\'' +
                ", createdTime=" + createdTime +
                ", updatedTime=" + updatedTime +
                ", isDeleted=" + isDeleted +
                '}';
    }
}
