package com.gdgp.metric.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;

@TableName("data_field_def")
public class DataFieldDef {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String tableCode;
    private String fieldCode;
    private String fieldAlias;
    private String columnName;
    private String fieldType;
    private String fieldUsage;

    // 维度关联：只存储dimensionFieldCode，dimensionTableCode通过关联查询获取
    private String dimensionFieldCode;  // 维度字段编码（数据库有）
    private String fieldComment;       // 字段说明
    private Integer displayOrder;      // 显示顺序（数据库有）
    private Integer isEnable;
    private Integer isActive;

    // 前端展示字段，不存储到数据库
    @TableField(exist = false)
    private String dimensionTableCode;  // 前端级联选择用，通过dimensionFieldCode关联查询得到
    @TableField(exist = false)
    private String fieldPurpose;       // 字段用途：DIM/MEASURE/UNUSED
    @TableField(exist = false)
    private String dataType;          // 数据类型
    @TableField(exist = false)
    private Integer fieldLength;       // 字段长度

    private String createdBy;
    private LocalDateTime createdTime;
    private String updatedBy;
    private LocalDateTime updatedTime;
    @TableLogic
    private Integer isDeleted;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTableCode() { return tableCode; }
    public void setTableCode(String tableCode) { this.tableCode = tableCode; }

    public String getFieldCode() { return fieldCode; }
    public void setFieldCode(String fieldCode) { this.fieldCode = fieldCode; }

    public String getFieldAlias() { return fieldAlias; }
    public void setFieldAlias(String fieldAlias) { this.fieldAlias = fieldAlias; }

    public String getColumnName() { return columnName; }
    public void setColumnName(String columnName) { this.columnName = columnName; }

    public String getFieldType() { return fieldType; }
    public void setFieldType(String fieldType) { this.fieldType = fieldType; }

    public String getFieldUsage() { return fieldUsage; }
    public void setFieldUsage(String fieldUsage) { this.fieldUsage = fieldUsage; }

    public String getDimensionFieldCode() { return dimensionFieldCode; }
    public void setDimensionFieldCode(String dimensionFieldCode) { this.dimensionFieldCode = dimensionFieldCode; }

    public String getFieldComment() { return fieldComment; }
    public void setFieldComment(String fieldComment) { this.fieldComment = fieldComment; }

    public Integer getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(Integer displayOrder) { this.displayOrder = displayOrder; }

    public String getFieldPurpose() { return fieldPurpose; }
    public void setFieldPurpose(String fieldPurpose) { this.fieldPurpose = fieldPurpose; }

    public String getDimensionTableCode() { return dimensionTableCode; }
    public void setDimensionTableCode(String dimensionTableCode) { this.dimensionTableCode = dimensionTableCode; }

    public String getDataType() { return dataType; }
    public void setDataType(String dataType) { this.dataType = dataType; }

    public Integer getFieldLength() { return fieldLength; }
    public void setFieldLength(Integer fieldLength) { this.fieldLength = fieldLength; }

    public Integer getIsEnable() { return isEnable; }
    public void setIsEnable(Integer isEnable) { this.isEnable = isEnable; }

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

    // Pagination fields (not mapped to database)
    @TableField(exist = false)
    private Long current;

    @TableField(exist = false)
    private Long size;

    public Long getCurrent() { return current; }
    public void setCurrent(Long current) { this.current = current; }

    public Long getSize() { return size; }
    public void setSize(Long size) { this.size = size; }
}
