#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
后端代码扫描器
扫描Java Controller、Service、Entity、Mapper
"""

import os
import re
import json
from pathlib import Path


class BackendScanner:
    def __init__(self, backend_root):
        self.backend_root = Path(backend_root)
        self.nodes = []
        self.edges = []
        self.class_info = {}  # 类信息缓存

    def scan(self):
        """执行后端扫描"""
        print(f"开始扫描后端代码: {self.backend_root}")

        java_root = self.backend_root / 'src' / 'main' / 'java'
        if not java_root.exists():
            print(f"Java源码目录不存在: {java_root}")
            return self.nodes, self.edges

        # 扫描Controller
        self._scan_controllers(java_root)

        # 扫描Service
        self._scan_services(java_root)

        # 扫描Entity
        self._scan_entities(java_root)

        # 扫描Mapper
        self._scan_mappers(java_root)

        # 生成调用关系
        self._generate_dependencies()

        print(f"后端扫描完成: {len(self.nodes)} 个节点, {len(self.edges)} 条边")
        return self.nodes, self.edges

    def _scan_controllers(self, java_root):
        """扫描Controller类"""
        for java_file in java_root.glob('**/controller/*.java'):
            self._parse_controller(java_file)

    def _parse_controller(self, file_path):
        """解析Controller文件"""
        try:
            with open(file_path, 'r', encoding='utf-8') as f:
                content = f.read()

            # 提取类名
            class_match = re.search(r'public\s+class\s+(\w+Controller)', content)
            if not class_match:
                return

            class_name = class_match.group(1)
            node_id = f"backend_controller_{class_name}"

            # 提取请求映射
            request_mapping = re.search(r'@RequestMapping\(["\']([^"\']+)["\']', content)
            base_path = request_mapping.group(1) if request_mapping else ''

            # 提取方法
            methods = []
            method_patterns = [
                (r'@GetMapping\(["\']([^"\']+)["\']', 'GET'),
                (r'@PostMapping\(["\']([^"\']+)["\']', 'POST'),
                (r'@PutMapping\(["\']([^"\']+)["\']', 'PUT'),
                (r'@DeleteMapping\(["\']([^"\']+)["\']', 'DELETE'),
            ]

            for pattern, method_type in method_patterns:
                for match in re.finditer(pattern, content):
                    method_path = match.group(1)
                    methods.append({
                        'type': method_type,
                        'path': base_path + method_path
                    })

            node = {
                'id': node_id,
                'name': class_name,
                'type': 'controller',
                'layer': 'backend',
                'path': str(file_path.relative_to(self.backend_root)),
                'metadata': {
                    'base_path': base_path,
                    'methods': methods,
                    'file': str(file_path.name)
                }
            }
            self.nodes.append(node)

            # 保存类信息用于依赖分析
            self.class_info[class_name] = {
                'id': node_id,
                'type': 'controller',
                'content': content
            }

        except Exception as e:
            print(f"解析Controller失败 {file_path}: {e}")

    def _scan_services(self, java_root):
        """扫描Service类"""
        for java_file in java_root.glob('**/service/**/*.java'):
            if 'impl' in str(java_file):
                self._parse_service_impl(java_file)
            else:
                self._parse_service(java_file)

    def _parse_service(self, file_path):
        """解析Service接口"""
        try:
            with open(file_path, 'r', encoding='utf-8') as f:
                content = f.read()

            # 提取接口名
            interface_match = re.search(r'public\s+interface\s+(\w+Service)', content)
            if not interface_match:
                return

            interface_name = interface_match.group(1)
            node_id = f"backend_service_{interface_name}"

            node = {
                'id': node_id,
                'name': interface_name,
                'type': 'service',
                'layer': 'backend',
                'path': str(file_path.relative_to(self.backend_root)),
                'metadata': {
                    'file': str(file_path.name),
                    'type': 'interface'
                }
            }
            self.nodes.append(node)

            self.class_info[interface_name] = {
                'id': node_id,
                'type': 'service',
                'content': content
            }

        except Exception as e:
            print(f"解析Service失败 {file_path}: {e}")

    def _parse_service_impl(self, file_path):
        """解析Service实现类"""
        try:
            with open(file_path, 'r', encoding='utf-8') as f:
                content = f.read()

            # 提取类名
            class_match = re.search(r'public\s+class\s+(\w+ServiceImpl)', content)
            if not class_match:
                return

            class_name = class_match.group(1)
            node_id = f"backend_service_impl_{class_name}"

            # 提取实现的接口
            implements_match = re.search(r'implements\s+(\w+Service)', content)
            interface_name = implements_match.group(1) if implements_match else None

            node = {
                'id': node_id,
                'name': class_name,
                'type': 'service',
                'layer': 'backend',
                'path': str(file_path.relative_to(self.backend_root)),
                'metadata': {
                    'file': str(file_path.name),
                    'type': 'implementation',
                    'implements': interface_name
                }
            }
            self.nodes.append(node)

            # 创建实现关系
            if interface_name:
                interface_id = f"backend_service_{interface_name}"
                edge = {
                    'source': node_id,
                    'target': interface_id,
                    'relation': 'implements',
                    'detail': {}
                }
                self.edges.append(edge)

            self.class_info[class_name] = {
                'id': node_id,
                'type': 'service',
                'content': content
            }

        except Exception as e:
            print(f"解析ServiceImpl失败 {file_path}: {e}")

    def _scan_entities(self, java_root):
        """扫描Entity类"""
        for java_file in java_root.glob('**/entity/*.java'):
            self._parse_entity(java_file)

    def _parse_entity(self, file_path):
        """解析Entity文件"""
        try:
            with open(file_path, 'r', encoding='utf-8') as f:
                content = f.read()

            # 提取类名
            class_match = re.search(r'public\s+class\s+(\w+)', content)
            if not class_match:
                return

            class_name = class_match.group(1)
            node_id = f"backend_entity_{class_name}"

            # 提取表名
            table_match = re.search(r'@TableName\(["\']([^"\']+)["\']', content)
            table_name = table_match.group(1) if table_match else None

            # 提取字段
            fields = []
            field_pattern = r'private\s+\w+\s+(\w+);'
            fields = re.findall(field_pattern, content)

            node = {
                'id': node_id,
                'name': class_name,
                'type': 'entity',
                'layer': 'backend',
                'path': str(file_path.relative_to(self.backend_root)),
                'metadata': {
                    'table_name': table_name,
                    'fields': fields,
                    'file': str(file_path.name)
                }
            }
            self.nodes.append(node)

            self.class_info[class_name] = {
                'id': node_id,
                'type': 'entity',
                'table_name': table_name,
                'content': content
            }

        except Exception as e:
            print(f"解析Entity失败 {file_path}: {e}")

    def _scan_mappers(self, java_root):
        """扫描Mapper接口"""
        for java_file in java_root.glob('**/mapper/*.java'):
            self._parse_mapper(java_file)

    def _parse_mapper(self, file_path):
        """解析Mapper文件"""
        try:
            with open(file_path, 'r', encoding='utf-8') as f:
                content = f.read()

            # 提取接口名
            interface_match = re.search(r'public\s+interface\s+(\w+Mapper)', content)
            if not interface_match:
                return

            interface_name = interface_match.group(1)
            node_id = f"backend_mapper_{interface_name}"

            node = {
                'id': node_id,
                'name': interface_name,
                'type': 'mapper',
                'layer': 'backend',
                'path': str(file_path.relative_to(self.backend_root)),
                'metadata': {
                    'file': str(file_path.name)
                }
            }
            self.nodes.append(node)

            self.class_info[interface_name] = {
                'id': node_id,
                'type': 'mapper',
                'content': content
            }

        except Exception as e:
            print(f"解析Mapper失败 {file_path}: {e}")

    def _generate_dependencies(self):
        """生成依赖关系"""
        for class_name, info in self.class_info.items():
            content = info['content']

            # 查找依赖的其他类
            for other_class, other_info in self.class_info.items():
                if other_class == class_name:
                    continue

                # 检查是否引用了该类
                if other_class in content:
                    # 确定关系类型
                    relation = self._determine_relation(info['type'], other_info['type'])

                    edge = {
                        'source': info['id'],
                        'target': other_info['id'],
                        'relation': relation,
                        'detail': {}
                    }
                    self.edges.append(edge)

    def _determine_relation(self, source_type, target_type):
        """确定关系类型"""
        relations = {
            ('controller', 'service'): 'calls',
            ('service', 'mapper'): 'queries',
            ('service', 'entity'): 'depends_on',
            ('mapper', 'entity'): 'queries',
        }
        return relations.get((source_type, target_type), 'depends_on')
