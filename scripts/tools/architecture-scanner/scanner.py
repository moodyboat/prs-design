#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
架构扫描器主脚本
协调整个扫描流程
"""

import argparse
import json
import os
import sys
from datetime import datetime
from pathlib import Path

# 添加当前目录到Python路径
sys.path.insert(0, os.path.dirname(__file__))

from config import *
from frontend_scanner import FrontendScanner
from backend_scanner import BackendScanner
from database_scanner import DatabaseScanner
from lineage_generator import LineageGenerator


class ArchitectureScanner:
    def __init__(self, batch_id, scan_type='all'):
        self.batch_id = batch_id
        self.scan_type = scan_type
        self.nodes = []
        self.edges = []

    def scan(self):
        """执行扫描"""
        print(f"开始架构扫描 [批次ID: {self.batch_id}, 扫描类型: {self.scan_type}]")

        try:
            # 扫描前端
            if self.scan_type in ['all', 'frontend']:
                frontend_scanner = FrontendScanner(FRONTEND_ROOT)
                fe_nodes, fe_edges = frontend_scanner.scan()
                self.nodes.extend(fe_nodes)
                self.edges.extend(fe_edges)

            # 扫描后端
            if self.scan_type in ['all', 'backend']:
                backend_scanner = BackendScanner(BACKEND_ROOT)
                be_nodes, be_edges = backend_scanner.scan()
                self.nodes.extend(be_nodes)
                self.edges.extend(be_edges)

            # 扫描数据库
            if self.scan_type in ['all', 'database']:
                db_scanner = DatabaseScanner(DATABASE_CONFIG)
                db_nodes, db_edges = db_scanner.scan()
                self.nodes.extend(db_nodes)
                self.edges.extend(db_edges)

            # 生成血缘关系
            lineage_gen = LineageGenerator(self.nodes, self.edges)
            self.nodes, self.edges = lineage_gen.generate_lineage()

            # 保存结果
            self._save_results()

            print(f"扫描完成！共发现 {len(self.nodes)} 个节点, {len(self.edges)} 条边")

        except Exception as e:
            print(f"扫描失败: {e}")
            import traceback
            traceback.print_exc()
            sys.exit(1)

    def _save_results(self):
        """保存扫描结果"""
        # 创建输出目录
        output_dir = Path(OUTPUT_DIR) / self.batch_id
        output_dir.mkdir(parents=True, exist_ok=True)

        # 保存节点
        nodes_file = output_dir / 'nodes.json'
        with open(nodes_file, 'w', encoding='utf-8') as f:
            json.dump(self.nodes, f, ensure_ascii=False, indent=2)
        print(f"节点数据已保存到: {nodes_file}")

        # 保存边
        edges_file = output_dir / 'edges.json'
        with open(edges_file, 'w', encoding='utf-8') as f:
            json.dump(self.edges, f, ensure_ascii=False, indent=2)
        print(f"边数据已保存到: {edges_file}")

        # 保存摘要信息
        summary = {
            'batch_id': self.batch_id,
            'scan_type': self.scan_type,
            'scan_time': datetime.now().isoformat(),
            'statistics': {
                'total_nodes': len(self.nodes),
                'total_edges': len(self.edges),
                'frontend_nodes': len([n for n in self.nodes if n['layer'] == 'frontend']),
                'backend_nodes': len([n for n in self.nodes if n['layer'] == 'backend']),
                'database_nodes': len([n for n in self.nodes if n['layer'] == 'database'])
            }
        }

        summary_file = output_dir / 'summary.json'
        with open(summary_file, 'w', encoding='utf-8') as f:
            json.dump(summary, f, ensure_ascii=False, indent=2)
        print(f"摘要信息已保存到: {summary_file}")


def main():
    parser = argparse.ArgumentParser(description='架构扫描器')
    parser.add_argument('--batch-id', required=True, help='扫描批次ID')
    parser.add_argument('--scan-type', default='all',
                       choices=['all', 'frontend', 'backend', 'database'],
                       help='扫描类型')
    parser.add_argument('--project-root', help='项目根目录')

    args = parser.parse_args()

    # 如果指定了项目根目录，更新配置
    if args.project_root:
        global PROJECT_ROOT, FRONTEND_ROOT, BACKEND_ROOT, OUTPUT_DIR
        PROJECT_ROOT = args.project_root
        FRONTEND_ROOT = os.path.join(PROJECT_ROOT, 'frontend', 'metric-app')
        BACKEND_ROOT = os.path.join(PROJECT_ROOT, 'backend', 'gdgp-metric', 'gdgp-metric-provider')
        OUTPUT_DIR = os.path.join(PROJECT_ROOT, 'architecture-scan-results')

    # 执行扫描
    scanner = ArchitectureScanner(args.batch_id, args.scan_type)
    scanner.scan()


if __name__ == '__main__':
    main()
