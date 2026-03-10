package com.gdgp.metric.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;

@TableName("data_field_def")
public class DataFieldDef extends BaseEntity {

        private String tableCode;
    private String fieldCode;
    private String columnName;

    // ✅ 使用MyBatis-Plus默认命名规则（自动驼峰→下划线）
    private String fieldType;      // → field_type
    private String fieldComment;   // → field_comment
    private String fieldUsage;     // → field_usage

    // ✅ 移除exist=false，映射到实际数据库列
    private String fieldAlias;                    // → field_alias ✅
    private String dimensionFieldCode;            // → dimension_field_code ✅
    private Integer displayOrder;                 // → display_order ✅
    private Integer isEnable;                    // → is_enable ✅
    private Integer isActive;                    // → is_active ✅

    // ✅ 以下字段为前端辅助字段（不持久化）
    @TableField(exist = false)
    private String dimensionTableCode;

    @TableField(exist = false)
    private String fieldPurpose;

    @TableField(exist = false)
    private String dataType;

    @TableField(exist = false)
    private Integer fieldLength;

    // Getters and Setters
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
