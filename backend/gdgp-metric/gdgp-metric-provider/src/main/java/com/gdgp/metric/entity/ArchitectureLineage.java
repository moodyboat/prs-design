package com.gdgp.metric.entity;

import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

/**
 * 架构血缘关系实体
 */
@TableName("architecture_lineage")
public class ArchitectureLineage extends BaseEntity {

    private Long id;
    private String sourceNodeId;
    private String targetNodeId;
    private String relationType;
    private String relationDetail;
    private String scanBatchId;
    private LocalDateTime scanTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSourceNodeId() {
        return sourceNodeId;
    }

    public void setSourceNodeId(String sourceNodeId) {
        this.sourceNodeId = sourceNodeId;
    }

    public String getTargetNodeId() {
        return targetNodeId;
    }

    public void setTargetNodeId(String targetNodeId) {
        this.targetNodeId = targetNodeId;
    }

    public String getRelationType() {
        return relationType;
    }

    public void setRelationType(String relationType) {
        this.relationType = relationType;
    }

    public String getRelationDetail() {
        return relationDetail;
    }

    public void setRelationDetail(String relationDetail) {
        this.relationDetail = relationDetail;
    }

    public String getScanBatchId() {
        return scanBatchId;
    }

    public void setScanBatchId(String scanBatchId) {
        this.scanBatchId = scanBatchId;
    }

    public LocalDateTime getScanTime() {
        return scanTime;
    }

    public void setScanTime(LocalDateTime scanTime) {
        this.scanTime = scanTime;
    }
}
