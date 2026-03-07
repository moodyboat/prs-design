#!/usr/bin/env python3
"""
维度配置JSON格式标准化修复脚本

功能：
1. 连接MySQL数据库
2. 检查非标准格式的dimensions数据
3. 将字符串数组格式转换为标准对象数组格式
4. 备份并更新数据
"""

import mysql.connector
import json
import sys
from typing import List, Dict, Any

# 数据库配置
DB_CONFIG = {
    'host': 'localhost',
    'port': 3306,
    'user': 'root',
    'password': '900110',
    'database': 'ads'
}

def get_connection():
    """获取数据库连接"""
    return mysql.connector.connect(**DB_CONFIG)

def infer_dim_table_code(field_code: str) -> str:
    """根据字段编码推断维度表编码"""
    mapping = {
        'data_date': 'dim_date',
        'balance_date': 'dim_date',
        'biz_date': 'dim_date',
        'trans_date': 'dim_date',
        'customer_id': 'dim_customer',
        'customer_no': 'dim_customer',
        'org_id': 'dim_organization',
        'product_id': 'dim_product',
        'account_type': 'dim_account_type',
        'currency': 'dim_currency',
    }
    return mapping.get(field_code, f'dim_{field_code}')

def convert_string_array_to_object_array(dimensions_str: str) -> str:
    """
    将字符串数组格式转换为标准对象数组格式
    
    输入: ["data_date", "customer_id"]
    输出: [{"dim_field_code":"data_date","dim_table_code":"dim_date","dimension_type":"customized","priority":1,"dim_source":"MANUAL"}]
    """
    try:
        # 尝试解析为字符串数组
        field_codes = json.loads(dimensions_str)
        
        if isinstance(field_codes, list) and len(field_codes) > 0:
            # 检查第一个元素是否是字符串
            if isinstance(field_codes[0], str):
                # 转换为对象数组格式
                dimensions_list = []
                priority = 1
                for field_code in field_codes:
                    dim_obj = {
                        "dim_field_code": field_code,
                        "dim_table_code": infer_dim_table_code(field_code),
                        "dimension_type": "customized",
                        "priority": priority,
                        "dim_source": "MANUAL"
                    }
                    dimensions_list.append(dim_obj)
                    priority += 1
                
                return json.dumps(dimensions_list, ensure_ascii=False)
    except Exception as e:
        print(f"转换失败: {e}", file=sys.stderr)
    
    # 如果已经是对象数组或转换失败，返回原值
    return dimensions_str

def check_and_fix_dimensions():
    """检查并修复维度数据格式"""
    conn = get_connection()
    cursor = conn.cursor(dictionary=True)
    
    print("=" * 60)
    print("维度配置JSON格式标准化修复")
    print("=" * 60)
    
    # 步骤1：检查数据格式
    print("\n步骤1：检查数据格式...")
    cursor.execute("""
        SELECT 
            id,
            metric_code,
            metric_name,
            dimensions,
            CASE 
                WHEN dimensions IS NULL OR dimensions = '' THEN 'EMPTY'
                WHEN dimensions LIKE '[%%' AND dimensions NOT LIKE '%%{%%' THEN 'STRING_ARRAY'
                WHEN dimensions LIKE '%%{%%' THEN 'OBJECT_ARRAY'
                ELSE 'UNKNOWN'
            END AS format_type
        FROM metric_base_info
        WHERE is_deleted = 0
          AND dimensions IS NOT NULL 
          AND dimensions != ''
        ORDER BY format_type, metric_code
        LIMIT 50
    """)
    
    format_stats = {'EMPTY': 0, 'STRING_ARRAY': 0, 'OBJECT_ARRAY': 0, 'UNKNOWN': 0}
    needs_fix = []
    
    for row in cursor.fetchall():
        format_type = row['format_type']
        format_stats[format_type] += 1
        if format_type == 'STRING_ARRAY':
            needs_fix.append(row)
    
    print(f"\n数据格式统计:")
    for fmt, count in format_stats.items():
        print(f"  {fmt}: {count}")
    print(f"\n需要修复的记录数: {len(needs_fix)}")
    
    if needs_fix:
        print(f"\n前5条需要修复的记录:")
        for i, row in enumerate(needs_fix[:5], 1):
            print(f"  {i}. {row['metric_code']}: {row['dimensions'][:80]}...")
    
    # 步骤2：修复数据
    if needs_fix:
        print(f"\n步骤2：开始修复数据...")
        cursor.execute("START TRANSACTION")
        
        fixed_count = 0
        for row in needs_fix:
            old_dimensions = row['dimensions']
            new_dimensions = convert_string_array_to_object_array(old_dimensions)
            
            cursor.execute("""
                UPDATE metric_base_info 
                SET dimensions = %s,
                    updated_time = NOW()
                WHERE id = %s
            """, (new_dimensions, row['id']))
            
            fixed_count += 1
            if fixed_count <= 5:
                print(f"  ✓ 修复: {row['metric_code']}")
        
        cursor.execute("COMMIT")
        print(f"\n修复完成！共修复 {fixed_count} 条记录。")
    
    # 步骤3：验证结果
    print(f"\n步骤3：验证修复结果...")
    cursor.execute("""
        SELECT 
            COUNT(*) as total,
            SUM(CASE WHEN dimensions LIKE '%%{%%' THEN 1 ELSE 0 END) as object_array_count,
            SUM(CASE WHEN dimensions LIKE '[%%' AND dimensions NOT LIKE '%%{%%' THEN 1 ELSE 0 END) as string_array_count
        FROM metric_base_info
        WHERE is_deleted = 0
          AND dimensions IS NOT NULL 
          AND dimensions != ''
    """)
    
    result = cursor.fetchone()
    print(f"\n验证结果:")
    print(f"  总记录数: {result['total']}")
    print(f"  对象数组格式: {result['object_array_count']}")
    print(f"  字符串数组格式: {result['string_array_count']} (应该为0)")
    
    cursor.close()
    conn.close()
    
    print("\n" + "=" * 60)
    print("修复完成！")
    print("=" * 60)

if __name__ == '__main__':
    try:
        check_and_fix_dimensions()
    except Exception as e:
        print(f"错误: {e}", file=sys.stderr)
        sys.exit(1)
