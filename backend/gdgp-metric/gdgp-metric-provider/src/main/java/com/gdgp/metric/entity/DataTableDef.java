package com.gdgp.metric.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;

@TableName("data_table_def")
public class DataTableDef extends BaseEntity {

    private String tableCode;
    private String tableName;

    @TableField("data_source_id")
    private Long dataSourceId;

    private String tableType;
    private Long rowCount;
    private String description;

    // 数据源名称（非数据库字段，用于显示）
    private transient String sourceName;

    // isActive（非数据库字段，用于业务逻辑）
    @TableField(exist = false)
    private Integer isActive;

    // Getters and Setters
    public String getTableCode() { return tableCode; }
    public void setTableCode(String tableCode) { this.tableCode = tableCode; }

    public String getTableName() { return tableName; }
    public void setTableName(String tableName) { this.tableName = tableName; }

    public Long getDataSourceId() { return dataSourceId; }
    public void setDataSourceId(Long dataSourceId) { this.dataSourceId = dataSourceId; }

    public String getTableType() { return tableType; }
    public void setTableType(String tableType) { this.tableType = tableType; }

    public Long getRowCount() { return rowCount; }
    public void setRowCount(Long rowCount) { this.rowCount = rowCount; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getSourceName() { return sourceName; }
    public void setSourceName(String sourceName) { this.sourceName = sourceName; }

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
