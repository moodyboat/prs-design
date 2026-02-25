package com.gdgp.metric.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gdgp.metric.entity.ArchitectureData;
import com.gdgp.metric.entity.ArchitectureLineage;
import com.gdgp.metric.mapper.ArchitectureDataMapper;
import com.gdgp.metric.mapper.ArchitectureLineageMapper;
import com.gdgp.metric.service.ArchitectureScannerService;
import com.gdgp.metric.service.OpenRewriteScanner;
import com.gdgp.metric.vo.ArchitectureEdge;
import com.gdgp.metric.vo.ArchitectureGraphVO;
import com.gdgp.metric.vo.ArchitectureNode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 架构扫描服务实现
 */
@Service
public class ArchitectureScannerServiceImpl implements ArchitectureScannerService {

    @Autowired
    private ArchitectureDataMapper architectureDataMapper;

    @Autowired
    private ArchitectureLineageMapper architectureLineageMapper;

    @Autowired
    private OpenRewriteScanner openRewriteScanner;

    @Override
    public String triggerScan(String scanType) throws Exception {
        // 调用OpenRewrite进行真实扫描
        return openRewriteScanner.scanArchitecture(scanType);
    }

    @Override
    public ArchitectureGraphVO getArchitectureGraph(String layer, String nodeType) {
        String batchId = getLatestScanBatchId();
        if (batchId == null) {
            return new ArchitectureGraphVO();
        }

        LambdaQueryWrapper<ArchitectureData> nodeWrapper = new LambdaQueryWrapper<>();
        nodeWrapper.eq(ArchitectureData::getScanBatchId, batchId);

        if (layer != null && !layer.isEmpty()) {
            nodeWrapper.eq(ArchitectureData::getArchitectureType, layer);
        }
        if (nodeType != null && !nodeType.isEmpty()) {
            nodeWrapper.eq(ArchitectureData::getNodeType, nodeType);
        }

        List<ArchitectureData> nodes = architectureDataMapper.selectList(nodeWrapper);

        LambdaQueryWrapper<ArchitectureLineage> edgeWrapper = new LambdaQueryWrapper<>();
        edgeWrapper.eq(ArchitectureLineage::getScanBatchId, batchId);
        List<ArchitectureLineage> edges = architectureLineageMapper.selectList(edgeWrapper);

        ArchitectureGraphVO vo = new ArchitectureGraphVO();
        vo.setNodes(convertToNodeVOs(nodes));
        vo.setEdges(convertToEdgeVOs(edges));
        vo.setScanBatchId(batchId);

        ArchitectureGraphVO.Statistics stats = new ArchitectureGraphVO.Statistics();
        stats.setTotalNodes(nodes.size());
        stats.setTotalEdges(edges.size());
        vo.setStatistics(stats);

        return vo;
    }

    @Override
    public ArchitectureGraphVO getNodeLineage(String nodeId, String direction) {
        String latestBatchId = getLatestScanBatchId();
        if (latestBatchId == null) {
            return new ArchitectureGraphVO();
        }

        Set<String> visitedNodes = new HashSet<>();
        Set<String> visitedEdges = new HashSet<>();
        List<ArchitectureData> nodes = new ArrayList<>();
        List<ArchitectureLineage> edges = new ArrayList<>();

        findLineageNodes(nodeId, direction, latestBatchId,
                visitedNodes, visitedEdges, nodes, edges, 0, 5);

        ArchitectureGraphVO vo = new ArchitectureGraphVO();
        vo.setNodes(convertToNodeVOs(nodes));
        vo.setEdges(convertToEdgeVOs(edges));

        ArchitectureGraphVO.Statistics stats = new ArchitectureGraphVO.Statistics();
        stats.setTotalNodes(nodes.size());
        stats.setTotalEdges(edges.size());
        vo.setStatistics(stats);

        return vo;
    }

    @Override
    public String getLatestScanBatchId() {
        LambdaQueryWrapper<ArchitectureData> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(ArchitectureData::getScanTime);
        wrapper.last("LIMIT 1");

        ArchitectureData latest = architectureDataMapper.selectOne(wrapper);
        return latest != null ? latest.getScanBatchId() : null;
    }

    private void findLineageNodes(String nodeId, String direction, String batchId,
                                   Set<String> visitedNodes, Set<String> visitedEdges,
                                   List<ArchitectureData> nodes, List<ArchitectureLineage> edges,
                                   int depth, int maxDepth) {
        if (depth >= maxDepth || visitedNodes.contains(nodeId)) {
            return;
        }

        visitedNodes.add(nodeId);

        LambdaQueryWrapper<ArchitectureData> nodeQuery = new LambdaQueryWrapper<>();
        nodeQuery.eq(ArchitectureData::getScanBatchId, batchId);
        nodeQuery.eq(ArchitectureData::getNodeId, nodeId);
        ArchitectureData node = architectureDataMapper.selectOne(nodeQuery);

        if (node != null) {
            nodes.add(node);
        }

        if ("upstream".equals(direction) || "both".equals(direction)) {
            LambdaQueryWrapper<ArchitectureLineage> upstreamQuery = new LambdaQueryWrapper<>();
            upstreamQuery.eq(ArchitectureLineage::getScanBatchId, batchId);
            upstreamQuery.eq(ArchitectureLineage::getTargetNodeId, nodeId);
            List<ArchitectureLineage> upstreamEdges = architectureLineageMapper.selectList(upstreamQuery);

            for (ArchitectureLineage edge : upstreamEdges) {
                String edgeId = String.valueOf(System.identityHashCode(edge));
                if (!visitedEdges.contains(edgeId)) {
                    visitedEdges.add(edgeId);
                    edges.add(edge);
                    findLineageNodes(edge.getSourceNodeId(), direction, batchId,
                            visitedNodes, visitedEdges, nodes, edges, depth + 1, maxDepth);
                }
            }
        }

        if ("downstream".equals(direction) || "both".equals(direction)) {
            LambdaQueryWrapper<ArchitectureLineage> downstreamQuery = new LambdaQueryWrapper<>();
            downstreamQuery.eq(ArchitectureLineage::getScanBatchId, batchId);
            downstreamQuery.eq(ArchitectureLineage::getSourceNodeId, nodeId);
            List<ArchitectureLineage> downstreamEdges = architectureLineageMapper.selectList(downstreamQuery);

            for (ArchitectureLineage edge : downstreamEdges) {
                String edgeId = String.valueOf(System.identityHashCode(edge));
                if (!visitedEdges.contains(edgeId)) {
                    visitedEdges.add(edgeId);
                    edges.add(edge);
                    findLineageNodes(edge.getTargetNodeId(), direction, batchId,
                            visitedNodes, visitedEdges, nodes, edges, depth + 1, maxDepth);
                }
            }
        }
    }

    private List<ArchitectureNode> convertToNodeVOs(List<ArchitectureData> nodes) {
        return nodes.stream().map(node -> {
            ArchitectureNode vo = new ArchitectureNode();
            vo.setId(node.getNodeId());
            vo.setName(node.getNodeName());
            vo.setType(node.getNodeType());
            vo.setPath(node.getNodePath());
            vo.setLayer(node.getArchitectureType());
            vo.setLabel(node.getNodeName());
            return vo;
        }).collect(Collectors.toList());
    }

    private List<ArchitectureEdge> convertToEdgeVOs(List<ArchitectureLineage> edges) {
        return edges.stream().map(edge -> {
            ArchitectureEdge vo = new ArchitectureEdge();
            vo.setSource(edge.getSourceNodeId());
            vo.setTarget(edge.getTargetNodeId());
            vo.setRelation(edge.getRelationType());
            vo.setLabel(edge.getRelationType());
            return vo;
        }).collect(Collectors.toList());
    }
}
