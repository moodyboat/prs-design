package com.gdgp.metric.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

/**
 * 维度关联关系实体
 */
@TableName("dim_rel")
public class DimensionRelation extends BaseEntity {

        /**
     * 事实表编码
     */
    private String factTableCode;

    /**
     * 维度表编码
     */
    private String dimTableCode;

    /**
     * JOIN类型：left, inner, cross
     */
    private String joinType;

    /**
     * JOIN条件
     */
    private String joinCondition;

    /**
     * JOIN顺序
     */
    private Integer joinOrder;

    // ✅ 以下字段由 BaseEntity 提供，无需重复定义：
    // - id, createdBy, createdTime, updatedBy, updatedTime, isDeleted

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFactTableCode() {
        return factTableCode;
    }

    public void setFactTableCode(String factTableCode) {
        this.factTableCode = factTableCode;
    }

    public String getDimTableCode() {
        return dimTableCode;
    }

    public void setDimTableCode(String dimTableCode) {
        this.dimTableCode = dimTableCode;
    }

    public String getJoinType() {
        return joinType;
    }

    public void setJoinType(String joinType) {
        this.joinType = joinType;
    }

    public String getJoinCondition() {
        return joinCondition;
    }

    public void setJoinCondition(String joinCondition) {
        this.joinCondition = joinCondition;
    }

    public Integer getJoinOrder() {
        return joinOrder;
    }

    public void setJoinOrder(Integer joinOrder) {
        this.joinOrder = joinOrder;
    }

    // ✅ BaseEntity 提供的 getter/setter 无需重复定义
    // createdBy, createdTime, updatedBy, updatedTime, isDeleted
}
