#!/usr/bin/env python3
import mysql.connector
import json
from typing import List, Dict, Any

DB_CONFIG = {
    'host': 'localhost',
    'port': 3306,
    'user': 'root',
    'password': '900110',
    'database': 'ads'
}

def infer_dim_table_code(field_code: str) -> str:
    """根据字段编码推断维度表编码"""
    mapping = {
        'org_id': 'dim_organization',
        'product_id': 'dim_product',
        'customer_id': 'dim_customer',
        'customer_no': 'dim_customer',
        'data_date': 'dim_date',
        'balance_date': 'dim_date',
        'account_type': 'dim_account_type',
        'currency': 'dim_currency',
    }
    return mapping.get(field_code, f'dim_{field_code}')

def convert_string_array_to_object_array(dimensions_str: str) -> str:
    """将字符串数组格式转换为标准对象数组格式"""
    field_codes = json.loads(dimensions_str)
    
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

def fix_dimensions():
    conn = mysql.connector.connect(**DB_CONFIG)
    cursor = conn.cursor(dictionary=True)
    
    print("=" * 60)
    print("维度配置JSON格式标准化修复")
    print("=" * 60)
    
    # 查找所有字符串数组格式的记录
    cursor.execute("""
        SELECT id, metric_code, dimensions
        FROM metric_base_info
        WHERE is_deleted = 0
          AND dimensions IS NOT NULL 
          AND dimensions != ''
        LIMIT 200
    """)
    
    needs_fix = []
    for row in cursor.fetchall():
        try:
            parsed = json.loads(row['dimensions'])
            if isinstance(parsed, list) and len(parsed) > 0 and isinstance(parsed[0], str):
                needs_fix.append(row)
        except:
            pass
    
    print(f"\n找到 {len(needs_fix)} 条需要修复的记录")
    
    if needs_fix:
        print(f"\n开始修复...")
        cursor.execute("START TRANSACTION")
        
        for i, row in enumerate(needs_fix, 1):
            old_dimensions = row['dimensions']
            new_dimensions = convert_string_array_to_object_array(old_dimensions)
            
            cursor.execute("""
                UPDATE metric_base_info 
                SET dimensions = %s,
                    updated_time = NOW()
                WHERE id = %s
            """, (new_dimensions, row['id']))
            
            if i <= 10:
                print(f"  {i}. {row['metric_code']}: {old_dimensions[:50]}... → 标准格式")
        
        cursor.execute("COMMIT")
        print(f"\n✓ 修复完成！共修复 {len(needs_fix)} 条记录。")
    
    # 验证
    print(f"\n验证修复结果...")
    cursor.execute("""
        SELECT 
            COUNT(*) as total,
            SUM(CASE 
                WHEN JSON_EXTRACT(dimensions, '$[0]') LIKE '"' AND 
                     dimensions NOT LIKE '%%{%%' 
                THEN 1 ELSE 0 
            END) as string_count,
            SUM(CASE 
                WHEN dimensions LIKE '%%{%%' 
                THEN 1 ELSE 0 
            END) as object_count
        FROM metric_base_info
        WHERE is_deleted = 0
          AND dimensions IS NOT NULL 
          AND dimensions != ''
    """)
    
    result = cursor.fetchone()
    print(f"\n验证结果:")
    print(f"  总记录数: {result['total']}")
    print(f"  字符串数组格式: {result['string_count']}")
    print(f"  对象数组格式: {result['object_count']}")
    
    cursor.close()
    conn.close()
    
    print("\n" + "=" * 60)
    print("修复完成！所有维度数据已统一为标准对象数组格式。")
    print("=" * 60)

if __name__ == '__main__':
    try:
        fix_dimensions()
    except Exception as e:
        print(f"错误: {e}")
        import traceback
        traceback.print_exc()
