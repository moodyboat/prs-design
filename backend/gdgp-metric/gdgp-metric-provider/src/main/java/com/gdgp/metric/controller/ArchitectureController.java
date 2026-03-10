package com.gdgp.metric.controller;

import com.gdgp.metric.service.ArchitectureScannerService;
import com.gdgp.metric.service.Neo4jService;
import com.gdgp.metric.vo.ArchitectureGraphVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 架构扫描与可视化Controller
 *
 * <p><b>开发环境专用</b> - 此Controller仅在spring.profiles.active=dev时启用</p>
 *
 * 提供两类数据源API：
 * 1. /graph系列：直接从Neo4j图数据库查询（推荐使用）
 * 2. /data系列：从MySQL关系数据库查询扫描结果（兼容旧版，已废弃）
 *
 * <p>⚠️ 警告：生产环境请确保spring.profiles.active不包含dev</p>
 */
@RestController
@RequestMapping("/v1/system/architecture")
@Profile("dev")
public class ArchitectureController {

    private static final Logger logger = LoggerFactory.getLogger(ArchitectureController.class);

    @Autowired
    private ArchitectureScannerService architectureScannerService;

    @Autowired
    private Neo4jService neo4jService;

    /**
     * 触发架构扫描
     */
    @PostMapping("/scan")
    public ResponseEntity<String> triggerScan(@RequestParam(defaultValue = "all") String scanType) {
        try {
            String batchId = architectureScannerService.triggerScan(scanType);
            return ResponseEntity.ok(batchId);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        }
    }

    /**
     * 获取架构图谱数据（从MySQL扫描结果）
     *
     * @deprecated 建议使用 GET /graph，直接从Neo4j查询性能更好
     * @param layer 层级过滤（frontend/backend/database）
     * @param nodeType 节点类型过滤
     * @return ArchitectureGraphVO格式的图谱数据
     */
    @GetMapping("/data")
    @Deprecated
    public ResponseEntity<ArchitectureGraphVO> getArchitectureData(
            @RequestParam(required = false) String layer,
            @RequestParam(required = false) String nodeType) {
        try {
            ArchitectureGraphVO graph = architectureScannerService.getArchitectureGraph(layer, nodeType);
            return ResponseEntity.ok(graph);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 获取节点血缘关系（从MySQL扫描结果）
     *
     * @deprecated 建议使用 GET /graph/lineage/{nodeId}，支持深度控制
     */
    @GetMapping("/lineage/{nodeId}")
    @Deprecated
    public ResponseEntity<ArchitectureGraphVO> getNodeLineage(
            @PathVariable String nodeId,
            @RequestParam(defaultValue = "both") String direction) {
        try {
            ArchitectureGraphVO lineage = architectureScannerService.getNodeLineage(nodeId, direction);
            return ResponseEntity.ok(lineage);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 获取最新扫描批次信息
     */
    @GetMapping("/batch/latest")
    public ResponseEntity<String> getLatestBatch() {
        try {
            String batchId = architectureScannerService.getLatestScanBatchId();
            return ResponseEntity.ok(batchId);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 获取架构图谱数据（从Neo4j图数据库，推荐使用）
     *
     * 优势：
     * 1. 直接查询Neo4j，性能更好
     * 2. 支持复杂的图遍历查询
     * 3. 返回原生图数据格式，适合前端可视化
     *
     * @return Map格式的图谱数据，包含nodes和edges数组
     */
    @GetMapping("/graph")
    public ResponseEntity<Map<String, Object>> getGraph() {
        try {
            logger.info("[ArchitectureController] 开始获取图谱数据");
            Map<String, Object> graph = neo4jService.getGraph();
            logger.info("[ArchitectureController] 图谱数据获取成功，节点数: {}, 关系数: {}",
                    ((List<?>)graph.get("nodes")).size(),
                    ((List<?>)graph.get("edges")).size());
            return ResponseEntity.ok(graph);
        } catch (Exception e) {
            logger.error("[ArchitectureController] 获取图谱失败: {}", e.getMessage(), e);
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("nodes", new ArrayList<>());
            errorResult.put("edges", new ArrayList<>());
            errorResult.put("error", e.getMessage());
            return ResponseEntity.ok(errorResult);
        }
    }

    /**
     * 获取节点血缘关系（从Neo4j图数据库，推荐使用）
     *
     * @param nodeId 节点ID
     * @param direction 方向：upstream（上游）/ downstream（下游）/ both（双向）
     * @param depth 遍历深度，默认5层
     * @return Map格式的血缘图谱数据
     */
    @GetMapping("/graph/lineage/{nodeId}")
    public ResponseEntity<Map<String, Object>> getGraphLineage(
            @PathVariable String nodeId,
            @RequestParam(defaultValue = "both") String direction,
            @RequestParam(defaultValue = "5") int depth) {
        try {
            Map<String, Object> lineage = neo4jService.getNodeLineage(nodeId, direction, depth);
            return ResponseEntity.ok(lineage);
        } catch (Exception e) {
            logger.error("[ArchitectureController] 获取血缘关系失败: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }
}
