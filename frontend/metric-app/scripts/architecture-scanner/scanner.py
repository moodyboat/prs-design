#!/usr/bin/env python3
"""
架构扫描器 - 真实扫描项目代码
扫描范围：
1. 后端Java代码（Controller/Service/Mapper/Entity）
2. 前端Vue代码（Components/API/Views）
3. 数据库表结构
4. 真实的调用关系
"""

import os
import re
import json
import hashlib
from datetime import datetime
from pathlib import Path
from collections import defaultdict

class ArchitectureScanner:
    def __init__(self, project_root):
        self.project_root = Path(project_root)
        self.backend_root = self.project_root / "backend" / "gdgp-metric" / "gdgp-metric-provider" / "src" / "main" / "java" / "com" / "gdgp" / "metric"
        self.frontend_root = self.project_root / "frontend" / "metric-app" / "src"
        self.sql_root = self.project_root / "sql"

        self.nodes = []
        self.edges = []
        self.code_stats = defaultdict(lambda: {"files": 0, "lines": 0, "classes": 0, "functions": 0})

    def scan_all(self):
        """扫描所有代码"""
        print("=" * 80)
        print("开始真实架构扫描")
        print("=" * 80)

        # 扫描后端
        self.scan_backend()

        # 扫描前端
        self.scan_frontend()

        # 扫描数据库
        self.scan_database()

        # 分析调用关系
        self.analyze_relationships()

        # 打印统计
        self.print_statistics()

        return self.generate_result()

    def scan_backend(self):
        """扫描后端Java代码"""
        print("\n[后端扫描] 扫描目录:", self.backend_root)

        if not self.backend_root.exists():
            print("  [警告] 后端目录不存在")
            return

        # 扫描Controller
        controller_dir = self.backend_root / "controller"
        if controller_dir.exists():
            self.scan_java_files(controller_dir, "controller", "backend")

        # 扫描Service
        service_dir = self.backend_root / "service"
        if service_dir.exists():
            self.scan_java_files(service_dir, "service", "backend")

        # 扫描Mapper
        mapper_dir = self.backend_root / "mapper"
        if mapper_dir.exists():
            self.scan_java_files(mapper_dir, "mapper", "backend")

        # 扫描Entity
        entity_dir = self.backend_root / "entity"
        if entity_dir.exists():
            self.scan_java_files(entity_dir, "entity", "backend")

    def scan_java_files(self, directory, node_type, layer):
        """扫描Java文件"""
        for java_file in directory.glob("*.java"):
            try:
                with open(java_file, 'r', encoding='utf-8') as f:
                    content = f.read()
                    lines = content.count('\n') + 1

                    # 提取类名
                    class_match = re.search(r'public\s+(?:class|interface)\s+(\w+)', content)
                    if class_match:
                        class_name = class_match.group(1)

                        # 统计方法数
                        methods = len(re.findall(r'public\s+\w+\s+\w+\s*\(', content))

                        # 添加节点
                        node = {
                            "id": class_name,
                            "name": class_name,
                            "type": node_type,
                            "layer": layer,
                            "path": str(java_file.relative_to(self.project_root)),
                            "lines": lines,
                            "methods": methods,
                            "metadata": json.dumps({
                                "file_size": java_file.stat().st_size,
                                "methods": methods,
                                "lines": lines
                            })
                        }
                        self.nodes.append(node)

                        # 统计
                        self.code_stats[layer]["files"] += 1
                        self.code_stats[layer]["lines"] += lines
                        self.code_stats[f"{layer}_{node_type}"]["files"] += 1
                        self.code_stats[f"{layer}_{node_type}"]["lines"] += lines

                        print(f"  [发现] {node_type}: {class_name} ({lines} 行, {methods} 个方法)")

            except Exception as e:
                print(f"  [错误] 无法读取文件 {java_file}: {e}")

    def scan_frontend(self):
        """扫描前端代码"""
        print("\n[前端扫描] 扫描目录:", self.frontend_root)

        if not self.frontend_root.exists():
            print("  [警告] 前端目录不存在")
            return

        # 扫描Views
        views_dir = self.frontend_root / "views"
        if views_dir.exists():
            self.scan_vue_files(views_dir, "component", "frontend")

        # 扫描API
        api_dir = self.frontend_root / "api"
        if api_dir.exists():
            self.scan_js_files(api_dir, "api", "frontend")

        # 扫描Router
        router_dir = self.frontend_root / "router"
        if router_dir.exists():
            self.scan_js_files(router_dir, "route", "frontend")

    def scan_vue_files(self, directory, node_type, layer):
        """扫描Vue文件"""
        for vue_file in directory.rglob("*.vue"):
            try:
                with open(vue_file, 'r', encoding='utf-8') as f:
                    content = f.read()
                    lines = content.count('\n') + 1

                    # 提取组件名
                    name_match = re.search(r'name:\s*[\'"](\w+)[\'"]', content)
                    if name_match:
                        component_name = name_match.group(1)
                    else:
                        component_name = vue_file.stem

                    # 统计函数数
                    functions = len(re.findall(r'function\s+\w+|const\s+\w+\s*=\s*\(', content))

                    # 添加节点
                    node = {
                        "id": component_name,
                        "name": component_name,
                        "type": node_type,
                        "layer": layer,
                        "path": str(vue_file.relative_to(self.project_root)),
                        "lines": lines,
                        "functions": functions,
                        "metadata": json.dumps({
                            "file_size": vue_file.stat().st_size,
                            "functions": functions,
                            "lines": lines
                        })
                    }
                    self.nodes.append(node)

                    # 统计
                    self.code_stats[layer]["files"] += 1
                    self.code_stats[layer]["lines"] += lines

                    print(f"  [发现] {node_type}: {component_name} ({lines} 行, {functions} 个函数)")

            except Exception as e:
                print(f"  [错误] 无法读取文件 {vue_file}: {e}")

    def scan_js_files(self, directory, node_type, layer):
        """扫描JavaScript文件"""
        for js_file in directory.glob("*.js"):
            try:
                with open(js_file, 'r', encoding='utf-8') as f:
                    content = f.read()
                    lines = content.count('\n') + 1

                    file_name = js_file.stem

                    # 统计函数数
                    functions = len(re.findall(r'function\s+\w+|const\s+\w+\s*=\s*\(.*\)\s*=>|export\s+function\s+\w+', content))

                    # 添加节点
                    node = {
                        "id": f"{file_name}_{node_type}",
                        "name": file_name,
                        "type": node_type,
                        "layer": layer,
                        "path": str(js_file.relative_to(self.project_root)),
                        "lines": lines,
                        "functions": functions,
                        "metadata": json.dumps({
                            "file_size": js_file.stat().st_size,
                            "functions": functions,
                            "lines": lines
                        })
                    }
                    self.nodes.append(node)

                    # 统计
                    self.code_stats[layer]["files"] += 1
                    self.code_stats[layer]["lines"] += lines

                    print(f"  [发现] {node_type}: {file_name} ({lines} 行, {functions} 个函数)")

            except Exception as e:
                print(f"  [错误] 无法读取文件 {js_file}: {e}")

    def scan_database(self):
        """扫描数据库表结构"""
        print("\n[数据库扫描] 扫描目录:", self.sql_root)

        if not self.sql_root.exists():
            print("  [警告] SQL目录不存在")
            return

        # 扫描SQL文件
        for sql_file in self.sql_root.glob("*.sql"):
            try:
                with open(sql_file, 'r', encoding='utf-8') as f:
                    content = f.read()

                    # 提取表名
                    tables = re.findall(r'CREATE\s+TABLE\s+(?:IF\s+NOT\s+EXISTS\s+)?[`\w]*\.?(\w+)', content, re.IGNORECASE)

                    for table_name in tables:
                        # 添加节点
                        node = {
                            "id": table_name,
                            "name": table_name,
                            "type": "table",
                            "layer": "database",
                            "path": f"ads.{table_name}",
                            "lines": content.count('\n') + 1,
                            "metadata": json.dumps({
                                "source_file": str(sql_file.name)
                            })
                        }
                        self.nodes.append(node)

                        # 统计
                        self.code_stats["database"]["files"] += 1

                        print(f"  [发现] table: {table_name}")

            except Exception as e:
                print(f"  [错误] 无法读取文件 {sql_file}: {e}")

    def analyze_relationships(self):
        """分析真实的调用关系"""
        print("\n[关系分析] 分析代码调用关系...")

        # 读取所有Java文件内容，分析import和调用关系
        java_files = {}
        for node in self.nodes:
            if node["layer"] == "backend" and node["type"] in ["controller", "service", "mapper"]:
                file_path = self.project_root / node["path"]
                if file_path.exists():
                    try:
                        with open(file_path, 'r', encoding='utf-8') as f:
                            java_files[node["id"]] = f.read()
                    except:
                        pass

        # 分析Controller -> Service的关系
        for node in self.nodes:
            if node["type"] == "controller":
                content = java_files.get(node["id"], "")

                # 查找@Autowired注入的Service
                services = re.findall(r'@Autowired\s+private\s+(\w+Service)', content)
                for service_name in services:
                    if service_name in java_files:
                        self.edges.append({
                            "source": node["id"],
                            "target": service_name,
                            "relation": "INJECTS",
                            "detail": f"Controller注入Service"
                        })
                        print(f"  [关系] {node['id']} -> {service_name} (INJECTS)")

        # 分析Service -> Mapper的关系
        for node in self.nodes:
            if node["type"] == "service":
                content = java_files.get(node["id"], "")

                # 查找@Autowired注入的Mapper
                mappers = re.findall(r'@Autowired\s+private\s+(\w+Mapper)', content)
                for mapper_name in mappers:
                    if mapper_name in java_files:
                        self.edges.append({
                            "source": node["id"],
                            "target": mapper_name,
                            "relation": "USES",
                            "detail": f"Service使用Mapper"
                        })
                        print(f"  [关系] {node['id']} -> {mapper_name} (USES)")

        # 分析Mapper -> Table的关系（从SQL文件）
        for node in self.nodes:
            if node["type"] == "mapper":
                content = java_files.get(node["id"], "")

                # 从Mapper接口推断表名
                table_match = re.search(r'@TableName\("(\w+)"\)', content)
                if table_match:
                    table_name = table_match.group(1)
                    # 查找对应的表节点
                    for table_node in self.nodes:
                        if table_node["type"] == "table" and table_node["id"] == table_name:
                            self.edges.append({
                                "source": node["id"],
                                "target": table_name,
                                "relation": "QUERIES",
                                "detail": f"Mapper查询表"
                            })
                            print(f"  [关系] {node['id']} -> {table_name} (QUERIES)")

        # 分析前端API -> 后端Controller的关系
        api_files = {}
        for node in self.nodes:
            if node["type"] == "api":
                file_path = self.project_root / node["path"]
                if file_path.exists():
                    try:
                        with open(file_path, 'r', encoding='utf-8') as f:
                            content = f.read()
                            # 提取API路径
                            api_paths = re.findall(r'url:\s*[\'"]([^\'"]+)[\'"]', content)
                            api_files[node["id"]] = api_paths
                    except:
                        pass

        # 匹配API路径和Controller
        for api_node_id, api_paths in api_files.items():
            for api_path in api_paths:
                # 从路径推断Controller
                if '/v1/' in api_path:
                    path_parts = api_path.split('/')
                    if len(path_parts) > 2:
                        resource = path_parts[2].capitalize()
                        # 查找匹配的Controller
                        for node in self.nodes:
                            if node["type"] == "controller" and resource.lower() in node["id"].lower():
                                self.edges.append({
                                    "source": api_node_id,
                                    "target": node["id"],
                                    "relation": "REQUESTS",
                                    "detail": f"前端API调用 {api_path}"
                                })
                                print(f"  [关系] {api_node_id} -> {node['id']} (REQUESTS via {api_path})")

        # 分析前端Component -> API的关系
        for node in self.nodes:
            if node["type"] == "component":
                file_path = self.project_root / node["path"]
                if file_path.exists():
                    try:
                        with open(file_path, 'r', encoding='utf-8') as f:
                            content = f.read()
                            # 查找import的API
                            imports = re.findall(r'import\s+.*\s+from\s+[\'"]@/api/(\w+)', content)
                            for api_name in imports:
                                api_node_id = f"{api_name}_api"
                                # 查找API节点
                                for api_node in self.nodes:
                                    if api_node["id"] == api_node_id:
                                        self.edges.append({
                                            "source": node["id"],
                                            "target": api_node_id,
                                            "relation": "CALLS",
                                            "detail": f"组件调用API"
                                        })
                                        print(f"  [关系] {node['id']} -> {api_node_id} (CALLS)")
                    except:
                        pass

    def print_statistics(self):
        """打印统计信息"""
        print("\n" + "=" * 80)
        print("代码统计")
        print("=" * 80)

        total_files = 0
        total_lines = 0

        for key, stats in sorted(self.code_stats.items()):
            if "_" not in key:  # 只显示顶层统计
                print(f"\n{key.upper()}:")
                print(f"  文件数: {stats['files']}")
                print(f"  总行数: {stats['lines']}")
                total_files += stats['files']
                total_lines += stats['lines']

        print(f"\n总计:")
        print(f"  总文件数: {total_files}")
        print(f"  总代码行数: {total_lines}")
        print(f"  节点数: {len(self.nodes)}")
        print(f"  关系数: {len(self.edges)}")
        print("=" * 80)

    def generate_result(self):
        """生成结果"""
        batch_id = f"BATCH_{datetime.now().strftime('%Y%m%d_%H%M%S')}"
        scan_time = datetime.now().isoformat()

        # 添加扫描元数据到节点
        for node in self.nodes:
            node["batch_id"] = batch_id
            node["scan_time"] = scan_time

        # 添加扫描元数据到边
        for edge in self.edges:
            edge["batch_id"] = batch_id
            edge["scan_time"] = scan_time

        return {
            "nodes": self.nodes,
            "edges": self.edges,
            "batch_id": batch_id,
            "scan_time": scan_time,
            "statistics": {
                "total_nodes": len(self.nodes),
                "total_edges": len(self.edges),
                "code_stats": dict(self.code_stats)
            }
        }


def main():
    import sys

    # 项目根目录
    project_root = Path(__file__).parent.parent.parent

    scanner = ArchitectureScanner(project_root)
    result = scanner.scan_all()

    # 保存结果
    output_file = project_root / "architecture-scan-result.json"
    with open(output_file, 'w', encoding='utf-8') as f:
        json.dump(result, f, ensure_ascii=False, indent=2)

    print(f"\n扫描结果已保存到: {output_file}")

    # 生成SQL插入语句
    sql_file = project_root / "architecture-insert.sql"
    with open(sql_file, 'w', encoding='utf-8') as f:
        f.write("-- 架构扫描结果 - SQL插入语句\n")
        f.write(f"-- 批次ID: {result['batch_id']}\n")
        f.write(f"-- 扫描时间: {result['scan_time']}\n\n")

        f.write("-- 清空旧数据\n")
        f.write("DELETE FROM architecture_lineage;\n")
        f.write("DELETE FROM architecture_data;\n\n")

        f.write("-- 插入节点数据\n")
        for node in result['nodes']:
            metadata = node.get('metadata', '{}').replace("'", "\\'")
            sql = f"INSERT INTO architecture_data (architecture_type, node_id, node_name, node_type, node_path, metadata, scan_batch_id, scan_time) VALUES "
            sql += f"('code', '{node['id']}', '{node['name']}', '{node['type']}', '{node['path']}', '{metadata}', '{node['batch_id']}', '{node['scan_time']}');\n"
            f.write(sql)

        f.write("\n-- 插入关系数据\n")
        for edge in result['edges']:
            detail = edge.get('detail', '').replace("'", "\\'")
            sql = f"INSERT INTO architecture_lineage (source_node_id, target_node_id, relation_type, relation_detail, scan_batch_id, scan_time) VALUES "
            sql += f"('{edge['source']}', '{edge['target']}', '{edge['relation']}', '{detail}', '{edge['batch_id']}', '{edge['scan_time']}');\n"
            f.write(sql)

    print(f"SQL插入语句已生成: {sql_file}")

    return 0


if __name__ == "__main__":
    sys.exit(main())
