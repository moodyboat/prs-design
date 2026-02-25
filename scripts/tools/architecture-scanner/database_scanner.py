#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
数据库结构扫描器
扫描MySQL数据库表、字段和关系
"""

import pymysql
import json


class DatabaseScanner:
    def __init__(self, db_config):
        self.db_config = db_config
        self.nodes = []
        self.edges = []

    def scan(self):
        """执行数据库扫描"""
        print(f"开始扫描数据库: {self.db_config['database']}")

        try:
            connection = pymysql.connect(
                host=self.db_config['host'],
                port=self.db_config['port'],
                user=self.db_config['user'],
                password=self.db_config['password'],
                database=self.db_config['database'],
                charset='utf8mb4'
            )

            with connection.cursor() as cursor:
                # 扫描表结构
                self._scan_tables(cursor)

                # 扫描外键关系
                self._scan_foreign_keys(cursor)

            connection.close()
            print(f"数据库扫描完成: {len(self.nodes)} 个节点, {len(self.edges)} 条边")
            return self.nodes, self.edges

        except Exception as e:
            print(f"数据库扫描失败: {e}")
            return [], []

    def _scan_tables(self, cursor):
        """扫描表结构"""
        # 查询所有表
        cursor.execute("""
            SELECT TABLE_NAME, TABLE_COMMENT
            FROM information_schema.TABLES
            WHERE TABLE_SCHEMA = %s
        """, (self.db_config['database'],))

        tables = cursor.fetchall()

        for table_name, table_comment in tables:
            node_id = f"database_table_{table_name}"

            # 查询表字段
            cursor.execute("""
                SELECT COLUMN_NAME, DATA_TYPE, COLUMN_COMMENT, COLUMN_KEY
                FROM information_schema.COLUMNS
                WHERE TABLE_SCHEMA = %s AND TABLE_NAME = %s
                ORDER BY ORDINAL_POSITION
            """, (self.db_config['database'], table_name))

            columns = cursor.fetchall()
            fields = []

            for col_name, col_type, col_comment, col_key in columns:
                fields.append({
                    'name': col_name,
                    'type': col_type,
                    'comment': col_comment,
                    'key': col_key
                })

            node = {
                'id': node_id,
                'name': table_name,
                'type': 'table',
                'layer': 'database',
                'path': f"{self.db_config['database']}.{table_name}",
                'metadata': {
                    'database': self.db_config['database'],
                    'table_name': table_name,
                    'table_comment': table_comment,
                    'fields': fields
                }
            }
            self.nodes.append(node)

    def _scan_foreign_keys(self, cursor):
        """扫描外键关系"""
        cursor.execute("""
            SELECT
                TABLE_NAME,
                COLUMN_NAME,
                REFERENCED_TABLE_NAME,
                REFERENCED_COLUMN_NAME
            FROM information_schema.KEY_COLUMN_USAGE
            WHERE TABLE_SCHEMA = %s
            AND REFERENCED_TABLE_NAME IS NOT NULL
        """, (self.db_config['database'],))

        foreign_keys = cursor.fetchall()

        for table_name, column_name, ref_table, ref_column in foreign_keys:
            source_id = f"database_table_{table_name}"
            target_id = f"database_table_{ref_table}"

            edge = {
                'source': source_id,
                'target': target_id,
                'relation': 'foreign_key',
                'detail': {
                    'column': column_name,
                    'referenced_column': ref_column
                }
            }
            self.edges.append(edge)
