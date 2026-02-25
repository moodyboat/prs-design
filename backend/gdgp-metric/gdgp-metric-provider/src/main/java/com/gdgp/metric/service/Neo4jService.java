package com.gdgp.metric.service;

import com.gdgp.metric.entity.ArchitectureData;
import com.gdgp.metric.entity.ArchitectureLineage;
import org.neo4j.driver.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Neo4j图谱服务
 */
@Service
public class Neo4jService {

    @Autowired
    private Driver neo4jDriver;

    /**
     * 清空图谱数据
     */
    public void clearGraph() {
        try (Session session = neo4jDriver.session()) {
            session.writeTransaction(tx -> {
                tx.run("MATCH (n) DETACH DELETE n");
                return null;
            });
        }
    }

    /**
     * 创建节点
     */
    public void createNode(ArchitectureData node) {
        try (Session session = neo4jDriver.session()) {
            session.writeTransaction(tx -> {
                String cypher = String.format(
                    "CREATE (n:Node {" +
                    "nodeId: $nodeId, " +
                    "nodeName: $nodeName, " +
                    "nodeType: $nodeType, " +
                    "nodePath: $nodePath, " +
                    "metadata: $metadata, " +
                    "batchId: $batchId" +
                    "})"
                );

                tx.run(cypher,
                    Values.parameters(
                        "nodeId", node.getNodeId(),
                        "nodeName", node.getNodeName(),
                        "nodeType", node.getNodeType(),
                        "nodePath", node.getNodePath(),
                        "metadata", node.getMetadata(),
                        "batchId", node.getScanBatchId()
                    )
                );
                return null;
            });
        }
    }

    /**
     * 创建关系
     */
    public void createRelationship(ArchitectureLineage lineage) {
        try (Session session = neo4jDriver.session()) {
            session.writeTransaction(tx -> {
                String cypher = String.format(
                    "MATCH (a:Node {nodeId: $source}), (b:Node {nodeId: $target}) " +
                    "CREATE (a)-[:RELATES_TO {relation: $relation, detail: $detail}]->(b)"
                );

                tx.run(cypher,
                    Values.parameters(
                        "source", lineage.getSourceNodeId(),
                        "target", lineage.getTargetNodeId(),
                        "relation", lineage.getRelationType(),
                        "detail", lineage.getRelationDetail()
                    )
                );
                return null;
            });
        }
    }

    /**
     * 获取整个图谱数据
     */
    public Map<String, Object> getGraph() {
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> nodes = new ArrayList<>();
        List<Map<String, Object>> edges = new ArrayList<>();

        try (Session session = neo4jDriver.session()) {
            // 获取所有节点
            session.readTransaction(tx -> {
                Result nodeResult = tx.run("MATCH (n:Node) RETURN n.nodeId AS id, n.nodeName AS name, " +
                             "n.nodeType AS type, n.nodePath AS path, n.metadata AS metadata");

                while (nodeResult.hasNext()) {
                    org.neo4j.driver.Record record = nodeResult.next();
                    Map<String, Object> node = new HashMap<>();
                    node.put("id", record.get("id").asString());
                    node.put("name", record.get("name").asString());
                    node.put("type", record.get("type").asString());
                    node.put("path", record.get("path").asString());
                    node.put("metadata", record.get("metadata").asString());
                    nodes.add(node);
                }
                return null;
            });

            // 获取所有关系
            session.readTransaction(tx -> {
                Result edgeResult = tx.run("MATCH (a)-[r:RELATES_TO]->(b) " +
                             "RETURN a.nodeId AS source, b.nodeId AS target, " +
                             "r.relation AS relation, r.detail AS detail");

                while (edgeResult.hasNext()) {
                    org.neo4j.driver.Record record = edgeResult.next();
                    Map<String, Object> edge = new HashMap<>();
                    edge.put("source", record.get("source").asString());
                    edge.put("target", record.get("target").asString());
                    edge.put("relation", record.get("relation").asString());
                    edge.put("detail", record.get("detail").asString());
                    edges.add(edge);
                }
                return null;
            });
        }

        result.put("nodes", nodes);
        result.put("edges", edges);
        return result;
    }

    /**
     * 获取节点血缘
     */
    public Map<String, Object> getNodeLineage(String nodeId, String direction, int depth) {
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> nodes = new ArrayList<>();
        List<Map<String, Object>> edges = new ArrayList<>();

        try (Session session = neo4jDriver.session()) {
            String cypher;

            if ("upstream".equals(direction)) {
                cypher = String.format(
                    "MATCH path = (n:Node {nodeId: $nodeId})<-[*1..%d]-(m:Node) " +
                    "RETURN DISTINCT m.nodeId AS id, m.nodeName AS name, " +
                    "m.nodeType AS type, m.nodePath AS path", depth
                );
            } else if ("downstream".equals(direction)) {
                cypher = String.format(
                    "MATCH path = (n:Node {nodeId: $nodeId})-[*1..%d]->(m:Node) " +
                    "RETURN DISTINCT m.nodeId AS id, m.nodeName AS name, " +
                    "m.nodeType AS type, m.nodePath AS path", depth
                );
            } else {
                cypher = String.format(
                    "MATCH path = (n:Node {nodeId: $nodeId})-[*1..%d]-(m:Node) " +
                    "RETURN DISTINCT m.nodeId AS id, m.nodeName AS name, " +
                    "m.nodeType AS type, m.nodePath AS path", depth
                );
            }

            Result nodeResult = session.readTransaction(tx -> {
                return tx.run(cypher, Values.parameters("nodeId", nodeId, "depth", depth));
            });

            while (nodeResult.hasNext()) {
                org.neo4j.driver.Record record = nodeResult.next();
                Map<String, Object> node = new HashMap<>();
                node.put("id", record.get("id").asString());
                node.put("name", record.get("name").asString());
                node.put("type", record.get("type").asString());
                node.put("path", record.get("path").asString());
                nodes.add(node);
            }

            // 添加中心节点
            Result centerResult = session.readTransaction(tx -> {
                return tx.run("MATCH (n:Node {nodeId: $nodeId}) " +
                             "RETURN n.nodeId AS id, n.nodeName AS name, " +
                             "n.nodeType AS type, n.nodePath AS path",
                             Values.parameters("nodeId", nodeId));
            });

            if (centerResult.hasNext()) {
                org.neo4j.driver.Record record = centerResult.next();
                Map<String, Object> centerNode = new HashMap<>();
                centerNode.put("id", record.get("id").asString());
                centerNode.put("name", record.get("name").asString());
                centerNode.put("type", record.get("type").asString());
                centerNode.put("path", record.get("path").asString());
                nodes.add(0, centerNode);
            }

            // 获取关系
            String edgeCypher;
            if ("upstream".equals(direction)) {
                edgeCypher = String.format(
                    "MATCH (a)-[r:RELATES_TO]->(b:Node {nodeId: $nodeId}) " +
                    "RETURN a.nodeId AS source, b.nodeId AS target, " +
                    "r.relation AS relation, r.detail AS detail"
                );
            } else if ("downstream".equals(direction)) {
                edgeCypher = String.format(
                    "MATCH (a:Node {nodeId: $nodeId})-[r:RELATES_TO]->(b) " +
                    "RETURN a.nodeId AS source, b.nodeId AS target, " +
                    "r.relation AS relation, r.detail AS detail"
                );
            } else {
                edgeCypher = String.format(
                    "MATCH (a:Node {nodeId: $nodeId})-[r:RELATES_TO]-(b) " +
                    "RETURN a.nodeId AS source, b.nodeId AS target, " +
                    "r.relation AS relation, r.detail AS detail"
                );
            }

            Result edgeResult = session.readTransaction(tx -> {
                return tx.run(edgeCypher, Values.parameters("nodeId", nodeId));
            });

            while (edgeResult.hasNext()) {
                org.neo4j.driver.Record record = edgeResult.next();
                Map<String, Object> edge = new HashMap<>();
                edge.put("source", record.get("source").asString());
                edge.put("target", record.get("target").asString());
                edge.put("relation", record.get("relation").asString());
                edge.put("detail", record.get("detail").asString());
                edges.add(edge);
            }
        }

        result.put("nodes", nodes);
        result.put("edges", edges);
        return result;
    }
}
