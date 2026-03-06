package com.gdgp.metric.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gdgp.metric.entity.MetricBaseInfo;
import com.gdgp.metric.entity.MetricComponent;
import com.gdgp.metric.mapper.MetricBaseInfoMapper;
import com.gdgp.metric.service.MetricComponentService;
import com.gdgp.metric.service.MetricDependencyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 指标依赖关系管理服务实现
 */
@Service
public class MetricDependencyServiceImpl implements MetricDependencyService {

    @Autowired
    private MetricBaseInfoMapper metricBaseInfoMapper;

    @Autowired
    private MetricComponentService componentService;

    // 依赖图缓存
    private Map<String, Set<String>> dependencyGraph = new ConcurrentHashMap<>();

    // 层级顺序缓存
    private List<List<String>> layerOrder = new ArrayList<>();

    // 指标层级缓存
    private Map<String, Integer> metricLevelCache = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        refreshDependencyCache();
    }

    @Override
    public Map<String, Set<String>> buildDependencyGraph() {
        Map<String, Set<String>> graph = new HashMap<>();

        // 获取所有指标
        List<MetricBaseInfo> allMetrics = metricBaseInfoMapper.selectList(
                new LambdaQueryWrapper<MetricBaseInfo>()
                        .eq(MetricBaseInfo::getIsDeleted, 0)
                        .eq(MetricBaseInfo::getIsActive, 1)
        );

        // 初始化图（所有指标都有节点，包括没有依赖的）
        for (MetricBaseInfo metric : allMetrics) {
            graph.putIfAbsent(metric.getMetricCode(), new HashSet<>());
        }

        // 构建依赖关系（只处理复合指标）
        for (MetricBaseInfo metric : allMetrics) {
            if ("COMPOUND".equals(metric.getMetricType()) || "DERIVED".equals(metric.getMetricType())) {
                List<MetricComponent> components = componentService.getByCompoundMetricCode(metric.getMetricCode());
                Set<String> dependencies = components.stream()
                        .map(MetricComponent::getBaseMetricCode)
                        .collect(Collectors.toSet());
                graph.put(metric.getMetricCode(), dependencies);
            }
        }

        return graph;
    }

    @Override
    public List<List<String>> calculateLayerOrder() {
        if (!layerOrder.isEmpty()) {
            return layerOrder;
        }

        Map<String, Set<String>> graph = buildDependencyGraph();
        Map<String, Integer> inDegree = new HashMap<>();
        Map<String, Integer> levels = new HashMap<>();

        // 初始化入度
        for (String metricCode : graph.keySet()) {
            inDegree.putIfAbsent(metricCode, 0);
        }

        // 计算入度
        for (Set<String> dependencies : graph.values()) {
            for (String dependency : dependencies) {
                inDegree.merge(dependency, 0, (old, val) -> old); // 确保依赖存在
                // 注意：这里不增加入度，因为我们记录的是"谁依赖我"
            }
        }

        // 反向：记录每个指标被哪些指标依赖
        Map<String, Set<String>> dependedBy = new HashMap<>();
        for (Map.Entry<String, Set<String>> entry : graph.entrySet()) {
            String metric = entry.getKey();
            for (String dependency : entry.getValue()) {
                dependedBy.computeIfAbsent(dependency, k -> new HashSet<>()).add(metric);
            }
        }

        // 使用拓扑排序计算层级
        Queue<String> queue = new LinkedList<>();

        // 找出所有入度为0的节点（L0基础指标）
        for (Map.Entry<String, Integer> entry : inDegree.entrySet()) {
            String metricCode = entry.getKey();
            Set<String> dependencies = graph.getOrDefault(metricCode, new HashSet<>());
            if (dependencies.isEmpty()) { // 没有依赖
                queue.offer(metricCode);
                levels.put(metricCode, 0);
            }
        }

        // BFS计算层级
        while (!queue.isEmpty()) {
            String current = queue.poll();
            int currentLevel = levels.get(current);

            // 找到依赖当前指标的所有指标
            Set<String> dependents = dependedBy.getOrDefault(current, new HashSet<>());
            for (String dependent : dependents) {
                Set<String> dependencies = graph.get(dependent);
                int maxDependencyLevel = 0;
                boolean allDependenciesProcessed = true;

                for (String dependency : dependencies) {
                    if (!levels.containsKey(dependency)) {
                        allDependenciesProcessed = false;
                        break;
                    }
                    maxDependencyLevel = Math.max(maxDependencyLevel, levels.get(dependency));
                }

                if (allDependenciesProcessed) {
                    int newLevel = maxDependencyLevel + 1;
                    levels.put(dependent, newLevel);
                    queue.offer(dependent);
                }
            }
        }

        // 按层级分组
        int maxLevel = levels.values().stream().max(Integer::compare).orElse(0);
        List<List<String>> result = new ArrayList<>();
        for (int i = 0; i <= maxLevel; i++) {
            result.add(new ArrayList<>());
        }

        for (Map.Entry<String, Integer> entry : levels.entrySet()) {
            result.get(entry.getValue()).add(entry.getKey());
        }

        layerOrder = result;
        return result;
    }

    @Override
    public List<String> detectCircularDependency(String metricCode) {
        Map<String, Set<String>> graph = buildDependencyGraph();
        Set<String> visited = new HashSet<>();
        Set<String> recursionStack = new HashSet<>();
        List<String> path = new ArrayList<>();

        if (hasCycle(metricCode, graph, visited, recursionStack, path)) {
            return path;
        }

        return null;
    }

    /**
     * DFS检测环
     */
    private boolean hasCycle(String node, Map<String, Set<String>> graph,
                            Set<String> visited, Set<String> recursionStack, List<String> path) {
        visited.add(node);
        recursionStack.add(node);
        path.add(node);

        Set<String> dependencies = graph.getOrDefault(node, new HashSet<>());
        for (String dependency : dependencies) {
            if (!visited.contains(dependency)) {
                if (hasCycle(dependency, graph, visited, recursionStack, path)) {
                    return true;
                }
            } else if (recursionStack.contains(dependency)) {
                // 找到环，返回环的路径
                int startIndex = path.indexOf(dependency);
                path.add(dependency);
                return true;
            }
        }

        recursionStack.remove(node);
        path.remove(path.size() - 1);
        return false;
    }

    @Override
    public Set<String> getAllDependencies(String metricCode) {
        Map<String, Set<String>> graph = buildDependencyGraph();
        Set<String> allDependencies = new HashSet<>();
        collectDependencies(metricCode, graph, allDependencies);
        return allDependencies;
    }

    /**
     * 递归收集所有依赖
     */
    private void collectDependencies(String metricCode, Map<String, Set<String>> graph, Set<String> collected) {
        Set<String> directDependencies = graph.getOrDefault(metricCode, new HashSet<>());
        for (String dependency : directDependencies) {
            if (!collected.contains(dependency)) {
                collected.add(dependency);
                collectDependencies(dependency, graph, collected);
            }
        }
    }

    @Override
    public int getMetricLevel(String metricCode) {
        if (metricLevelCache.containsKey(metricCode)) {
            return metricLevelCache.get(metricCode);
        }

        List<List<String>> layers = calculateLayerOrder();
        for (int i = 0; i < layers.size(); i++) {
            if (layers.get(i).contains(metricCode)) {
                metricLevelCache.put(metricCode, i);
                return i;
            }
        }

        return 0; // 默认L0
    }

    @Override
    public void refreshDependencyCache() {
        dependencyGraph = buildDependencyGraph();
        layerOrder.clear();
        metricLevelCache.clear();
        calculateLayerOrder(); // 重新计算并缓存
    }
}
