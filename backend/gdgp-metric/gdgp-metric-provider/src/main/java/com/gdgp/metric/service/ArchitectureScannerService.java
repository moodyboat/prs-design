package com.gdgp.metric.service;

import com.gdgp.metric.vo.ArchitectureGraphVO;

/**
 * 架构扫描服务接口
 */
public interface ArchitectureScannerService {

    /**
     * 触发架构扫描
     *
     * @param scanType 扫描类型：all/frontend/backend/database
     * @return 扫描批次ID
     */
    String triggerScan(String scanType) throws Exception;

    /**
     * 获取架构图谱数据
     *
     * @param layer 可选过滤层级：frontend/backend/database
     * @param nodeType 可选过滤节点类型
     * @return 架构图谱数据
     */
    ArchitectureGraphVO getArchitectureGraph(String layer, String nodeType);

    /**
     * 获取节点血缘关系
     *
     * @param nodeId 节点ID
     * @param direction 方向：upstream/downstream/both
     * @return 血缘关系图
     */
    ArchitectureGraphVO getNodeLineage(String nodeId, String direction);

    /**
     * 获取最新扫描批次ID
     *
     * @return 批次ID
     */
    String getLatestScanBatchId();
}
