package com.gdgp.metric.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.time.LocalDateTime;

/**
 * 指标版本管理实体
 *
 * 用于记录指标的版本历史，支持版本回滚功能
 */
@TableName("metric_version")
@ApiModel(description = "指标版本管理")
public class MetricVersion extends BaseEntity {

    @ApiModelProperty(value = "指标编码")
    private String metricCode;

    @ApiModelProperty(value = "指标名称")
    private String metricName;

    @ApiModelProperty(value = "指标类型（BASE-基础, COMPOUND-复合）")
    private String metricType;

    @ApiModelProperty(value = "指标级别（0-基础, 1-一级衍生, 2-二级衍生）")
    private Integer metricLevel;

    @ApiModelProperty(value = "事实表编码")
    private String factTableCode;

    @ApiModelProperty(value = "聚合类型（SUM, AVG, COUNT, MAX, MIN）")
    private String aggregationType;

    @ApiModelProperty(value = "聚合参数（JSON格式）")
    private String aggregationParams;

    @ApiModelProperty(value = "时间范围配置")
    private String timeRangeConfig;

    @ApiModelProperty(value = "公式表达式（复合指标用）")
    private String formulaExpression;

    @ApiModelProperty(value = "维度列表（JSON格式）")
    private String dimensions;

    @ApiModelProperty(value = "组件列表（JSON格式，复合指标用）")
    private String components;

    @ApiModelProperty(value = "指标单位")
    private String metricUnit;

    @ApiModelProperty(value = "数据日期类型（DAY, WEEK, MONTH, QUARTER, YEAR）")
    private String dataDateType;

    @ApiModelProperty(value = "指标描述")
    private String description;

    @ApiModelProperty(value = "指标字段编码")
    private String metricFieldCode;

    @ApiModelProperty(value = "指标字段编码列表（JSON格式）")
    private String metricFieldCodes;

    @ApiModelProperty(value = "指标备注")
    private String metricComment;

    @ApiModelProperty(value = "版本号")
    private Integer version;

    @ApiModelProperty(value = "版本说明")
    private String versionComment;

    @ApiModelProperty(value = "操作类型（CREATE-创建, UPDATE-更新, DELETE-删除）")
    private String operationType;

    @ApiModelProperty(value = "操作人")
    private String operator;

    @ApiModelProperty(value = "是否当前版本（0-否, 1-是）")
    private Integer isCurrent;

    // Getters and Setters
    public String getMetricCode() { return metricCode; }
    public void setMetricCode(String metricCode) { this.metricCode = metricCode; }

    public String getMetricName() { return metricName; }
    public void setMetricName(String metricName) { this.metricName = metricName; }

    public String getMetricType() { return metricType; }
    public void setMetricType(String metricType) { this.metricType = metricType; }

    public Integer getMetricLevel() { return metricLevel; }
    public void setMetricLevel(Integer metricLevel) { this.metricLevel = metricLevel; }

    public String getFactTableCode() { return factTableCode; }
    public void setFactTableCode(String factTableCode) { this.factTableCode = factTableCode; }

    public String getAggregationType() { return aggregationType; }
    public void setAggregationType(String aggregationType) { this.aggregationType = aggregationType; }

    public String getAggregationParams() { return aggregationParams; }
    public void setAggregationParams(String aggregationParams) { this.aggregationParams = aggregationParams; }

    public String getTimeRangeConfig() { return timeRangeConfig; }
    public void setTimeRangeConfig(String timeRangeConfig) { this.timeRangeConfig = timeRangeConfig; }

    public String getFormulaExpression() { return formulaExpression; }
    public void setFormulaExpression(String formulaExpression) { this.formulaExpression = formulaExpression; }

    public String getDimensions() { return dimensions; }
    public void setDimensions(String dimensions) { this.dimensions = dimensions; }

    public String getComponents() { return components; }
    public void setComponents(String components) { this.components = components; }

    public String getMetricUnit() { return metricUnit; }
    public void setMetricUnit(String metricUnit) { this.metricUnit = metricUnit; }

    public String getDataDateType() { return dataDateType; }
    public void setDataDateType(String dataDateType) { this.dataDateType = dataDateType; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getMetricFieldCode() { return metricFieldCode; }
    public void setMetricFieldCode(String metricFieldCode) { this.metricFieldCode = metricFieldCode; }

    public String getMetricFieldCodes() { return metricFieldCodes; }
    public void setMetricFieldCodes(String metricFieldCodes) { this.metricFieldCodes = metricFieldCodes; }

    public String getMetricComment() { return metricComment; }
    public void setMetricComment(String metricComment) { this.metricComment = metricComment; }

    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }

    public String getVersionComment() { return versionComment; }
    public void setVersionComment(String versionComment) { this.versionComment = versionComment; }

    public String getOperationType() { return operationType; }
    public void setOperationType(String operationType) { this.operationType = operationType; }

    public String getOperator() { return operator; }
    public void setOperator(String operator) { this.operator = operator; }

    public Integer getIsCurrent() { return isCurrent; }
    public void setIsCurrent(Integer isCurrent) { this.isCurrent = isCurrent; }

            }
