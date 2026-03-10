package com.gdgp.metric.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

/**
 * 维度表定义实体
 */
@TableName("dim_table_def")
public class DimTableDef extends BaseEntity {

    private String tableCode;
    private String tableName;

    @TableField("data_source_id")
    private Long dataSourceId;

    private Long rowCount;

    private String description;

    // 数据源名称（非数据库字段，用于显示）
    private transient String sourceName;

    // Getters and Setters
    public String getTableCode() { return tableCode; }
    public void setTableCode(String tableCode) { this.tableCode = tableCode; }

    public String getTableName() { return tableName; }
    public void setTableName(String tableName) { this.tableName = tableName; }

    public Long getDataSourceId() { return dataSourceId; }
    public void setDataSourceId(Long dataSourceId) { this.dataSourceId = dataSourceId; }

    public Long getRowCount() { return rowCount; }
    public void setRowCount(Long rowCount) { this.rowCount = rowCount; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getSourceName() { return sourceName; }
    public void setSourceName(String sourceName) { this.sourceName = sourceName; }
}
