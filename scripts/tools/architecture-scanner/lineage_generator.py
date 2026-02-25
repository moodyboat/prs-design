#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
血缘关系生成器
生成端到端的调用链和血缘关系
"""

import json


class LineageGenerator:
    def __init__(self, nodes, edges):
        self.nodes = nodes
        self.edges = edges
        self.node_map = {node['id']: node for node in nodes}

    def generate_lineage(self):
        """生成血缘关系"""
        print("开始生成血缘关系...")

        # 前端 -> 后端 血缘
        self._generate_frontend_backend_lineage()

        # 后端 -> 数据库 血缘
        self._generate_backend_database_lineage()

        # 端到端血缘
        self._generate_end_to_end_lineage()

        print(f"血缘关系生成完成: {len(self.edges)} 条边")
        return self.nodes, self.edges

    def _generate_frontend_backend_lineage(self):
        """生成前端到后端的血缘关系"""
        # 查找前端API节点
        api_nodes = [n for n in self.nodes if n['type'] == 'api' and n['layer'] == 'frontend']

        # 查找后端Controller节点
        controller_nodes = [n for n in self.nodes if n['type'] == 'controller' and n['layer'] == 'backend']

        # 匹配API调用
        for api_node in api_nodes:
            api_metadata = api_node.get('metadata', {})
            api_file = api_metadata.get('file', '')

            for ctrl_node in controller_nodes:
                ctrl_metadata = ctrl_node.get('metadata', {})
                methods = ctrl_metadata.get('methods', [])

                # 检查API是否对应Controller的方法
                # 这里通过URL路径匹配
                api_path = api_metadata.get('path', '')

                for method in methods:
                    if api_path and api_path in method.get('path', ''):
                        edge = {
                            'source': api_node['id'],
                            'target': ctrl_node['id'],
                            'relation': 'calls',
                            'detail': {
                                'type': 'frontend_to_backend',
                                'method': method.get('type'),
                                'path': method.get('path')
                            }
                        }
                        if edge not in self.edges:
                            self.edges.append(edge)

    def _generate_backend_database_lineage(self):
        """生成后端到数据库的血缘关系"""
        # 查找Entity节点
        entity_nodes = [n for n in self.nodes if n['type'] == 'entity' and n['layer'] == 'backend']

        # 查找数据库表节点
        table_nodes = [n for n in self.nodes if n['type'] == 'table' and n['layer'] == 'database']

        # 匹配Entity和表
        for entity_node in entity_nodes:
            entity_metadata = entity_node.get('metadata', {})
            table_name = entity_metadata.get('table_name')

            if not table_name:
                # 如果没有显式的表名，尝试通过类名推断
                # 假设类名转换为下划线格式就是表名
                class_name = entity_node['name']
                table_name = self._camel_to_snake(class_name)

            for table_node in table_nodes:
                if table_node['name'] == table_name:
                    edge = {
                        'source': entity_node['id'],
                        'target': table_node['id'],
                        'relation': 'maps_to',
                        'detail': {
                            'type': 'backend_to_database'
                        }
                    }
                    if edge not in self.edges:
                        self.edges.append(edge)

    def _generate_end_to_end_lineage(self):
        """生成端到端血缘关系（前端 -> 后端 -> 数据库）"""
        # 这个方法通过传递性关系生成完整的调用链
        # 例如：Component -> API -> Controller -> Service -> Mapper -> Entity -> Table
        pass  # 已经由前面的关系组合而成

    def _camel_to_snake(self, name):
        """驼峰转下划线"""
        import re
        s1 = re.sub('(.)([A-Z][a-z]+)', r'\1_\2', name)
        return re.sub('([a-z0-9])([A-Z])', r'\1_\2', s1).lower()

    def get_node_lineage(self, node_id, direction='both', depth=3):
        """获取指定节点的血缘关系"""
        visited = set()
        lineage_nodes = []
        lineage_edges = []

        self._traverse_lineage(node_id, direction, depth, visited, lineage_nodes, lineage_edges, 0)

        return lineage_nodes, lineage_edges

    def _traverse_lineage(self, node_id, direction, max_depth, visited, nodes, edges, current_depth):
        """递归遍历血缘关系"""
        if current_depth >= max_depth or node_id in visited:
            return

        visited.add(node_id)

        if node_id in self.node_map:
            nodes.append(self.node_map[node_id])

        # 向上游查找
        if direction in ['upstream', 'both']:
            for edge in self.edges:
                if edge['target'] == node_id:
                    edges.append(edge)
                    self._traverse_lineage(edge['source'], direction, max_depth,
                                          visited, nodes, edges, current_depth + 1)

        # 向下游查找
        if direction in ['downstream', 'both']:
            for edge in self.edges:
                if edge['source'] == node_id:
                    edges.append(edge)
                    self._traverse_lineage(edge['target'], direction, max_depth,
                                          visited, nodes, edges, current_depth + 1)
