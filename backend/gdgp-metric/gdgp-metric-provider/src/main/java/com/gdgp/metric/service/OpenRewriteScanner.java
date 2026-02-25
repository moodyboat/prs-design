package com.gdgp.metric.service;

import com.gdgp.metric.entity.ArchitectureData;
import com.gdgp.metric.entity.ArchitectureLineage;
import com.gdgp.metric.mapper.ArchitectureDataMapper;
import com.gdgp.metric.mapper.ArchitectureLineageMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 架构扫描服务 - 扫描项目代码，生成架构血缘图谱
 */
@Service
public class OpenRewriteScanner {

    @Autowired
    private ArchitectureDataMapper dataMapper;

    @Autowired
    private ArchitectureLineageMapper lineageMapper;

    @Autowired
    private Neo4jService neo4jService;

    private String projectRoot = "/Users/gonghang/Desktop/产品/prs-design";
    private String backendRoot = projectRoot + "/backend/gdgp-metric/gdgp-metric-provider/src/main/java/com/gdgp/metric";
    private String frontendRoot = projectRoot + "/frontend/metric-app/src";

    public String scanArchitecture(String scanType) {
        String batchId = "BATCH_" + System.currentTimeMillis();
        LocalDateTime scanTime = LocalDateTime.now();

        System.out.println("================================================================================");
        System.out.println("开始架构扫描");
        System.out.println("================================================================================");
        System.out.println("批次ID: " + batchId);
        System.out.println();

        // 清空旧数据（MySQL和Neo4j）
        dataMapper.delete(null);
        lineageMapper.delete(null);
        neo4jService.clearGraph();
        System.out.println("已清空MySQL和Neo4j数据");

        List<ArchitectureData> nodes = new ArrayList<>();
        List<ArchitectureLineage> edges = new ArrayList<>();

        if ("all".equals(scanType) || "backend".equals(scanType)) {
            nodes.addAll(scanBackendJava(batchId, scanTime));
        }

        if ("all".equals(scanType) || "frontend".equals(scanType)) {
            nodes.addAll(scanFrontend(batchId, scanTime));
        }

        if ("all".equals(scanType) || "database".equals(scanType)) {
            nodes.addAll(scanDatabase(batchId, scanTime));
        }

        edges.addAll(analyzeRelationships(nodes, batchId, scanTime));

        // 保存到MySQL
        System.out.println("\n保存数据到MySQL...");
        for (ArchitectureData node : nodes) {
            dataMapper.insert(node);
        }
        for (ArchitectureLineage edge : edges) {
            lineageMapper.insert(edge);
        }

        // 保存到Neo4j
        System.out.println("保存数据到Neo4j图谱...");
        for (ArchitectureData node : nodes) {
            neo4jService.createNode(node);
        }
        for (ArchitectureLineage edge : edges) {
            neo4jService.createRelationship(edge);
        }

        System.out.println("\n扫描完成！节点数: " + nodes.size() + ", 关系数: " + edges.size());
        System.out.println("数据已保存到MySQL和Neo4j");
        return batchId;
    }

    private List<ArchitectureData> scanBackendJava(String batchId, LocalDateTime scanTime) {
        List<ArchitectureData> nodes = new ArrayList<>();
        Path backendPath = Paths.get(backendRoot);

        if (!Files.exists(backendPath)) {
            System.out.println("  [警告] 后端目录不存在: " + backendRoot);
            return nodes;
        }

        try {
            List<Path> javaFiles = Files.walk(backendPath)
                .filter(p -> p.toString().endsWith(".java"))
                .collect(Collectors.toList());

            System.out.println("  找到 " + javaFiles.size() + " 个Java文件");

            for (Path javaFile : javaFiles) {
                try {
                    String content = new String(Files.readAllBytes(javaFile));
                    String relativePath = backendPath.relativize(javaFile).toString();
                    int lines = content.split("\n").length;

                    String className = extractClassName(content);
                    if (className == null) continue;

                    String nodeType = classifyJavaType(content, relativePath);
                    String packageName = extractPackageName(content);
                    int methodCount = countMethods(content);

                    ArchitectureData node = new ArchitectureData();
                    node.setArchitectureType("code");
                    node.setNodeId("backend_" + nodeType + "_" + className);
                    node.setNodeName(className);
                    node.setNodeType(nodeType);
                    node.setNodePath("backend/gdgp-metric/gdgp-metric-provider/src/main/java/com/gdgp/metric/" + relativePath);
                    node.setMetadata("{\"package\":\"" + packageName + "\",\"lines\":" + lines + ",\"methods\":" + methodCount + "}");
                    node.setScanBatchId(batchId);
                    node.setScanTime(scanTime);

                    nodes.add(node);
                    System.out.println("    [发现] " + nodeType + ": " + className + " (" + lines + " 行)");

                } catch (IOException e) {
                    System.out.println("    [错误] 无法读取: " + javaFile);
                }
            }

        } catch (IOException e) {
            System.out.println("  [错误] 扫描后端失败: " + e.getMessage());
        }

        return nodes;
    }

    private List<ArchitectureData> scanFrontend(String batchId, LocalDateTime scanTime) {
        List<ArchitectureData> nodes = new ArrayList<>();
        Path frontendPath = Paths.get(frontendRoot);

        if (!Files.exists(frontendPath)) {
            System.out.println("  [警告] 前端目录不存在");
            return nodes;
        }

        try {
            List<Path> vueFiles = Files.walk(frontendPath)
                .filter(p -> p.toString().endsWith(".vue"))
                .collect(Collectors.toList());

            System.out.println("  找到 " + vueFiles.size() + " 个Vue文件");

            for (Path vueFile : vueFiles) {
                try {
                    String content = new String(Files.readAllBytes(vueFile));
                    String relativePath = frontendPath.relativize(vueFile).toString();
                    int lines = content.split("\n").length;

                    String componentName = extractVueComponentName(content, vueFile.getFileName().toString());

                    ArchitectureData node = new ArchitectureData();
                    node.setArchitectureType("code");
                    node.setNodeId("frontend_component_" + componentName);
                    node.setNodeName(componentName);
                    node.setNodeType("component");
                    node.setNodePath("frontend/metric-app/src/" + relativePath);
                    node.setMetadata("{\"lines\":" + lines + "}");
                    node.setScanBatchId(batchId);
                    node.setScanTime(scanTime);

                    nodes.add(node);
                    System.out.println("    [发现] component: " + componentName + " (" + lines + " 行)");

                } catch (IOException e) {
                    System.out.println("    [错误] 无法读取: " + vueFile);
                }
            }

            Path apiPath = frontendPath.resolve("api");
            if (Files.exists(apiPath)) {
                List<Path> apiFiles = Files.walk(apiPath)
                    .filter(p -> p.toString().endsWith(".js"))
                    .collect(Collectors.toList());

                for (Path apiFile : apiFiles) {
                    try {
                        String content = new String(Files.readAllBytes(apiFile));
                        String fileName = apiFile.getFileName().toString().replace(".js", "");
                        int lines = content.split("\n").length;

                        ArchitectureData node = new ArchitectureData();
                        node.setArchitectureType("code");
                        node.setNodeId("frontend_api_" + fileName);
                        node.setNodeName(fileName);
                        node.setNodeType("api");
                        node.setNodePath("frontend/metric-app/src/api/" + apiFile.getFileName());
                        node.setMetadata("{\"lines\":" + lines + "}");
                        node.setScanBatchId(batchId);
                        node.setScanTime(scanTime);

                        nodes.add(node);
                        System.out.println("    [发现] api: " + fileName + " (" + lines + " 行)");

                    } catch (IOException e) {
                        System.out.println("    [错误] 无法读取: " + apiFile);
                    }
                }
            }

        } catch (IOException e) {
            System.out.println("  [错误] 扫描前端失败: " + e.getMessage());
        }

        return nodes;
    }

    private List<ArchitectureData> scanDatabase(String batchId, LocalDateTime scanTime) {
        List<ArchitectureData> nodes = new ArrayList<>();
        Path sqlPath = Paths.get(projectRoot + "/sql");

        if (!Files.exists(sqlPath)) {
            System.out.println("  [警告] SQL目录不存在");
            return nodes;
        }

        try {
            List<Path> sqlFiles = Files.walk(sqlPath)
                .filter(p -> p.toString().endsWith(".sql"))
                .collect(Collectors.toList());

            System.out.println("  找到 " + sqlFiles.size() + " 个SQL文件");

            for (Path sqlFile : sqlFiles) {
                try {
                    String content = new String(Files.readAllBytes(sqlFile));
                    List<String> tables = extractTableNames(content);

                    for (String tableName : tables) {
                        ArchitectureData node = new ArchitectureData();
                        node.setArchitectureType("code");
                        node.setNodeId(tableName);
                        node.setNodeName(tableName);
                        node.setNodeType("table");
                        node.setNodePath("ads." + tableName);
                        node.setMetadata("{\"source\":\"" + sqlFile.getFileName() + "\"}");
                        node.setScanBatchId(batchId);
                        node.setScanTime(scanTime);

                        nodes.add(node);
                        System.out.println("    [发现] table: " + tableName);
                    }

                } catch (IOException e) {
                    System.out.println("    [错误] 无法读取: " + sqlFile);
                }
            }

        } catch (IOException e) {
            System.out.println("  [错误] 扫描SQL失败: " + e.getMessage());
        }

        return nodes;
    }

    private List<ArchitectureLineage> analyzeRelationships(List<ArchitectureData> nodes,
                                                          String batchId, LocalDateTime scanTime) {
        List<ArchitectureLineage> edges = new ArrayList<>();
        Path backendPath = Paths.get(backendRoot);

        if (Files.exists(backendPath)) {
            try {
                List<Path> javaFiles = Files.walk(backendPath)
                    .filter(p -> p.toString().endsWith(".java"))
                    .collect(Collectors.toList());

                for (Path javaFile : javaFiles) {
                    try {
                        String content = new String(Files.readAllBytes(javaFile));
                        String className = extractClassName(content);
                        if (className == null) continue;

                        List<String> dependencies = extractAutowiredDependencies(content);
                        for (String dependency : dependencies) {
                            for (ArchitectureData node : nodes) {
                                if (node.getNodeName().equals(dependency)) {
                                    ArchitectureLineage edge = new ArchitectureLineage();
                                    edge.setSourceNodeId("backend_controller_" + className);
                                    edge.setTargetNodeId("backend_" + node.getNodeType() + "_" + dependency);
                                    edge.setRelationType("INJECTS");
                                    edge.setRelationDetail("@Autowired dependency");
                                    edge.setScanBatchId(batchId);
                                    edge.setScanTime(scanTime);

                                    edges.add(edge);
                                    System.out.println("    [关系] " + className + " -> " + dependency);
                                    break;
                                }
                            }
                        }

                    } catch (IOException e) {
                        // ignore
                    }
                }

            } catch (IOException e) {
                System.out.println("  [错误] 分析依赖失败: " + e.getMessage());
            }
        }

        return edges;
    }

    private String extractClassName(String content) {
        Pattern p = Pattern.compile("public\\s+(?:class|interface)\\s+(\\w+)");
        Matcher m = p.matcher(content);
        return m.find() ? m.group(1) : null;
    }

    private String classifyJavaType(String content, String path) {
        if (content.contains("@RestController") || content.contains("@Controller")) return "controller";
        if (content.contains("@Service")) return "service";
        if (content.contains("@Mapper")) return "mapper";
        if (path.contains("/entity/")) return "entity";
        if (path.contains("/service/")) return "service";
        if (path.contains("/mapper/")) return "mapper";
        return "unknown";
    }

    private String extractPackageName(String content) {
        Pattern p = Pattern.compile("package\\s+([\\w.]+);");
        Matcher m = p.matcher(content);
        return m.find() ? m.group(1) : "";
    }

    private int countMethods(String content) {
        Pattern p = Pattern.compile("public\\s+\\w+\\s+\\w+\\s*\\(");
        Matcher m = p.matcher(content);
        int count = 0;
        while (m.find()) count++;
        return count;
    }

    private String extractVueComponentName(String content, String fileName) {
        Pattern p = Pattern.compile("name:\\s*['\"](\\w+)['\"]");
        Matcher m = p.matcher(content);
        return m.find() ? m.group(1) : fileName.replace(".vue", "");
    }

    private List<String> extractTableNames(String content) {
        List<String> tables = new ArrayList<>();
        Pattern p = Pattern.compile("CREATE\\s+TABLE\\s+(?:IF\\s+NOT\\s+EXISTS\\s+)?[`\\w]*\\.?(\\w+)", Pattern.CASE_INSENSITIVE);
        Matcher m = p.matcher(content);
        while (m.find()) tables.add(m.group(1));
        return tables;
    }

    private List<String> extractAutowiredDependencies(String content) {
        List<String> dependencies = new ArrayList<>();
        Pattern p = Pattern.compile("@Autowired\\s+private\\s+(\\w+)\\s+\\w+;");
        Matcher m = p.matcher(content);
        while (m.find()) dependencies.add(m.group(1));
        return dependencies;
    }
}
