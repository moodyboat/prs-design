package com.gdgp.metric.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

/**
 * 维度字段定义实体
 */
@TableName("dim_field_def")
public class DimFieldDef {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String tableCode;
    private String fieldCode;
    private String columnName;
    private String fieldType;
    private String fieldComment;
    private String dimensionName; // 维度名称（用于显示和UI）
    private Integer isPrimaryKey;
    private Integer isDimension; // 是否为维度：1=是维度，0=普通字段

    // 同质维度配置字段
    private String technicalFieldCode; // 技术维度字段编码（用于JOIN和关联）
    private String displayFieldCode;   // 业务展示维度编码（用于UI显示）
    private String relatedGroupKey;    // 关联组标识（同质维度用同一个key）

    private Integer isActive;
    private String createdBy;
    private LocalDateTime createdTime;
    private String updatedBy;
    private LocalDateTime updatedTime;
    @TableLogic
    private Integer isDeleted;

    // 临时字段（不存储到数据库）
    @TableField(exist = false)
    private Long enumCount; // 枚举数量（COUNT(DISTINCT field)）

    @TableField(exist = false)
    private Integer isTopLevel; // 是否末级维度（1=是，0=否）

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTableCode() { return tableCode; }
    public void setTableCode(String tableCode) { this.tableCode = tableCode; }

    public String getFieldCode() { return fieldCode; }
    public void setFieldCode(String fieldCode) { this.fieldCode = fieldCode; }

    public String getColumnName() { return columnName; }
    public void setColumnName(String columnName) { this.columnName = columnName; }

    public String getFieldType() { return fieldType; }
    public void setFieldType(String fieldType) { this.fieldType = fieldType; }

    public String getFieldComment() { return fieldComment; }
    public void setFieldComment(String fieldComment) { this.fieldComment = fieldComment; }

    public String getDimensionName() { return dimensionName; }
    public void setDimensionName(String dimensionName) { this.dimensionName = dimensionName; }

    public Integer getIsPrimaryKey() { return isPrimaryKey; }
    public void setIsPrimaryKey(Integer isPrimaryKey) { this.isPrimaryKey = isPrimaryKey; }

    public Integer getIsDimension() { return isDimension; }
    public void setIsDimension(Integer isDimension) { this.isDimension = isDimension; }

    public String getTechnicalFieldCode() { return technicalFieldCode; }
    public void setTechnicalFieldCode(String technicalFieldCode) { this.technicalFieldCode = technicalFieldCode; }

    public String getDisplayFieldCode() { return displayFieldCode; }
    public void setDisplayFieldCode(String displayFieldCode) { this.displayFieldCode = displayFieldCode; }

    public String getRelatedGroupKey() { return relatedGroupKey; }
    public void setRelatedGroupKey(String relatedGroupKey) { this.relatedGroupKey = relatedGroupKey; }

    public Long getEnumCount() { return enumCount; }
    public void setEnumCount(Long enumCount) { this.enumCount = enumCount; }

    public Integer getIsTopLevel() { return isTopLevel; }
    public void setIsTopLevel(Integer isTopLevel) { this.isTopLevel = isTopLevel; }

    public Integer getIsActive() { return isActive; }
    public void setIsActive(Integer isActive) { this.isActive = isActive; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    public LocalDateTime getCreatedTime() { return createdTime; }
    public void setCreatedTime(LocalDateTime createdTime) { this.createdTime = createdTime; }

    public String getUpdatedBy() { return updatedBy; }
    public void setUpdatedBy(String updatedBy) { this.updatedBy = updatedBy; }

    public LocalDateTime getUpdatedTime() { return updatedTime; }
    public void setUpdatedTime(LocalDateTime updatedTime) { this.updatedTime = updatedTime; }

    public Integer getIsDeleted() { return isDeleted; }
    public void setIsDeleted(Integer isDeleted) { this.isDeleted = isDeleted; }
}
