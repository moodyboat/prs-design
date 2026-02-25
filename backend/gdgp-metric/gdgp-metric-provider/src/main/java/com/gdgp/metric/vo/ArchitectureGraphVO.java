package com.gdgp.metric.vo;

import java.util.List;

/**
 * 架构图谱VO
 */
public class ArchitectureGraphVO {

    private List<ArchitectureNode> nodes;
    private List<ArchitectureEdge> edges;
    private String scanTime;
    private String scanBatchId;
    private Statistics statistics;

    public List<ArchitectureNode> getNodes() {
        return nodes;
    }

    public void setNodes(List<ArchitectureNode> nodes) {
        this.nodes = nodes;
    }

    public List<ArchitectureEdge> getEdges() {
        return edges;
    }

    public void setEdges(List<ArchitectureEdge> edges) {
        this.edges = edges;
    }

    public String getScanTime() {
        return scanTime;
    }

    public void setScanTime(String scanTime) {
        this.scanTime = scanTime;
    }

    public String getScanBatchId() {
        return scanBatchId;
    }

    public void setScanBatchId(String scanBatchId) {
        this.scanBatchId = scanBatchId;
    }

    public Statistics getStatistics() {
        return statistics;
    }

    public void setStatistics(Statistics statistics) {
        this.statistics = statistics;
    }

    public static class Statistics {
        private Integer totalNodes;
        private Integer totalEdges;
        private Integer frontendNodes;
        private Integer backendNodes;
        private Integer databaseNodes;

        public Integer getTotalNodes() {
            return totalNodes;
        }

        public void setTotalNodes(Integer totalNodes) {
            this.totalNodes = totalNodes;
        }

        public Integer getTotalEdges() {
            return totalEdges;
        }

        public void setTotalEdges(Integer totalEdges) {
            this.totalEdges = totalEdges;
        }

        public Integer getFrontendNodes() {
            return frontendNodes;
        }

        public void setFrontendNodes(Integer frontendNodes) {
            this.frontendNodes = frontendNodes;
        }

        public Integer getBackendNodes() {
            return backendNodes;
        }

        public void setBackendNodes(Integer backendNodes) {
            this.backendNodes = backendNodes;
        }

        public Integer getDatabaseNodes() {
            return databaseNodes;
        }

        public void setDatabaseNodes(Integer databaseNodes) {
            this.databaseNodes = databaseNodes;
        }
    }
}
