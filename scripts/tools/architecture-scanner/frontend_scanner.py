#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
前端代码扫描器
扫描Vue组件、路由和API调用
"""

import os
import re
import json
from pathlib import Path


class FrontendScanner:
    def __init__(self, frontend_root):
        self.frontend_root = Path(frontend_root)
        self.nodes = []
        self.edges = []
        self.api_calls = {}  # 组件 -> API调用映射

    def scan(self):
        """执行前端扫描"""
        print(f"开始扫描前端代码: {self.frontend_root}")

        # 扫描路由配置
        self._scan_router()

        # 扫描视图组件
        self._scan_views()

        # 扫描API定义
        self._scan_api()

        # 扫描组件
        self._scan_components()

        # 生成API调用关系
        self._generate_api_relations()

        print(f"前端扫描完成: {len(self.nodes)} 个节点, {len(self.edges)} 条边")
        return self.nodes, self.edges

    def _scan_router(self):
        """扫描路由配置"""
        router_path = self.frontend_root / 'src' / 'router'
        if not router_path.exists():
            return

        for router_file in router_path.glob('**/*.js'):
            self._parse_router_file(router_file)

    def _parse_router_file(self, file_path):
        """解析路由文件"""
        try:
            with open(file_path, 'r', encoding='utf-8') as f:
                content = f.read()

            # 提取路由定义
            # 匹配格式: path: '/xxx', component: xxx
            route_pattern = r"path:\s*['\"]([^'\"]+)['\"]"
            component_pattern = r"component:\s*(?:\(\)\s*=>\s*import\(['\"]([^'\"]+)['\"]\)|(\w+))"

            paths = re.findall(route_pattern, content)
            components = re.findall(component_pattern, content)

            for i, path in enumerate(paths):
                node_id = f"frontend_route_{path.replace('/', '_')}"

                node = {
                    'id': node_id,
                    'name': path,
                    'type': 'route',
                    'layer': 'frontend',
                    'path': str(file_path.relative_to(self.frontend_root)),
                    'metadata': {
                        'route_path': path,
                        'file': str(file_path.name)
                    }
                }
                self.nodes.append(node)

                # 如果有组件信息，创建关系
                if i < len(components) and (components[i][0] or components[i][1]):
                    comp_name = components[i][0] or components[i][1]
                    target_id = f"frontend_component_{comp_name}"

                    edge = {
                        'source': node_id,
                        'target': target_id,
                        'relation': 'loads',
                        'detail': {
                            'type': 'route_to_component'
                        }
                    }
                    self.edges.append(edge)

        except Exception as e:
            print(f"解析路由文件失败 {file_path}: {e}")

    def _scan_views(self):
        """扫描视图组件"""
        views_path = self.frontend_root / 'src' / 'views'
        if not views_path.exists():
            return

        for vue_file in views_path.glob('**/*.vue'):
            self._parse_vue_component(vue_file, 'view')

    def _scan_components(self):
        """扫描通用组件"""
        components_path = self.frontend_root / 'src' / 'components'
        if not components_path.exists():
            return

        for vue_file in components_path.glob('**/*.vue'):
            self._parse_vue_component(vue_file, 'component')

    def _parse_vue_component(self, file_path, component_type):
        """解析Vue组件"""
        try:
            with open(file_path, 'r', encoding='utf-8') as f:
                content = f.read()

            # 提取组件名称
            name_match = re.search(r"name:\s*['\"]([^'\"]+)['\"]", content)
            component_name = name_match.group(1) if name_match else file_path.stem

            node_id = f"frontend_{component_type}_{component_name}"

            node = {
                'id': node_id,
                'name': component_name,
                'type': 'component',
                'layer': 'frontend',
                'path': str(file_path.relative_to(self.frontend_root)),
                'metadata': {
                    'component_type': component_type,
                    'file': str(file_path.name)
                }
            }
            self.nodes.append(node)

            # 提取API调用
            api_imports = re.findall(r"import\s+\{([^}]+)\}\s+from\s+['\"]@/api/([^'\"]+)['\"]", content)
            api_calls_inline = re.findall(r"axios\.[^(]+\(['\"]([^'\"]+)['\"]", content)

            # 记录API调用
            api_list = []
            for imports, api_module in api_imports:
                for imp in imports.split(','):
                    imp = imp.strip()
                    api_list.append(f"{api_module}.{imp}")

            api_list.extend(api_calls_inline)

            if api_list:
                self.api_calls[node_id] = api_list

        except Exception as e:
            print(f"解析Vue组件失败 {file_path}: {e}")

    def _scan_api(self):
        """扫描API定义"""
        api_path = self.frontend_root / 'src' / 'api'
        if not api_path.exists():
            return

        for api_file in api_path.glob('**/*.js'):
            self._parse_api_file(api_file)

    def _parse_api_file(self, file_path):
        """解析API文件"""
        try:
            with open(file_path, 'r', encoding='utf-8') as f:
                content = f.read()

            # 提取函数定义和URL
            # 匹配格式: export function xxx() { return axios.get('/api/xxx') }
            func_pattern = r"export\s+(?:async\s+)?function\s+(\w+)"
            url_pattern = r"axios\.[^(]+\(['\"]([^'\"]+)['\"]"

            functions = re.findall(func_pattern, content)

            for func_name in functions:
                node_id = f"frontend_api_{func_name}"

                node = {
                    'id': node_id,
                    'name': func_name,
                    'type': 'api',
                    'layer': 'frontend',
                    'path': str(file_path.relative_to(self.frontend_root)),
                    'metadata': {
                        'function': func_name,
                        'file': str(file_path.name)
                    }
                }
                self.nodes.append(node)

        except Exception as e:
            print(f"解析API文件失败 {file_path}: {e}")

    def _generate_api_relations(self):
        """生成API调用关系"""
        for component_id, api_list in self.api_calls.items():
            for api_ref in api_list:
                # api_ref 格式: module.function 或 URL
                if '.' in api_ref:
                    api_node_id = f"frontend_api_{api_ref.split('.')[-1]}"

                    edge = {
                        'source': component_id,
                        'target': api_node_id,
                        'relation': 'calls',
                        'detail': {
                            'api': api_ref
                        }
                    }
                    self.edges.append(edge)
