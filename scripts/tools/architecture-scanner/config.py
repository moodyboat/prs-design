#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
架构扫描器配置
"""

import os

# 项目根目录
PROJECT_ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))

# 前端目录
FRONTEND_ROOT = os.path.join(PROJECT_ROOT, 'frontend', 'metric-app')

# 后端目录
BACKEND_ROOT = os.path.join(PROJECT_ROOT, 'backend', 'gdgp-metric', 'gdgp-metric-provider')

# 数据库配置
DATABASE_CONFIG = {
    'host': 'localhost',
    'port': 3306,
    'database': 'ads',
    'user': 'root',
    'password': '900110'
}

# 输出目录
OUTPUT_DIR = os.path.join(PROJECT_ROOT, 'architecture-scan-results')

# 扫描配置
SCAN_CONFIG = {
    'backend': {
        'include_patterns': ['*.java'],
        'exclude_patterns': ['*Test.java', '*Tests.java', 'target/**'],
        'scan_controllers': True,
        'scan_services': True,
        'scan_entities': True,
        'scan_mappers': True
    },
    'frontend': {
        'include_patterns': ['*.vue', '*.js'],
        'exclude_patterns': ['node_modules/**', 'dist/**'],
        'scan_views': True,
        'scan_components': True,
        'scan_api': True,
        'scan_router': True
    },
    'database': {
        'scan_tables': True,
        'scan_columns': True,
        'scan_relations': True
    }
}

# 节点类型映射
NODE_TYPES = {
    'backend': {
        'controller': 'controller',
        'service': 'service',
        'entity': 'entity',
        'mapper': 'mapper'
    },
    'frontend': {
        'view': 'component',
        'component': 'component',
        'api': 'api',
        'route': 'route'
    },
    'database': {
        'table': 'table'
    }
}

# 关系类型
RELATION_TYPES = {
    'calls': '调用',
    'depends_on': '依赖',
    'queries': '查询',
    'contains': '包含',
    'imports': '引用'
}
