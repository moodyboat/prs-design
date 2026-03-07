#!/usr/bin/env python3
import mysql.connector
import json

DB_CONFIG = {
    'host': 'localhost',
    'port': 3306,
    'user': 'root',
    'password': '900110',
    'database': 'ads'
}

def check_dimensions_format():
    conn = mysql.connector.connect(**DB_CONFIG)
    cursor = conn.cursor(dictionary=True)
    
    print("检查维度数据格式...")
    
    cursor.execute("""
        SELECT id, metric_code, dimensions
        FROM metric_base_info
        WHERE is_deleted = 0
          AND dimensions IS NOT NULL 
          AND dimensions != ''
        LIMIT 20
    """)
    
    for row in cursor.fetchall():
        dimensions = row['dimensions']
        try:
            parsed = json.loads(dimensions)
            if isinstance(parsed, list):
                if len(parsed) > 0:
                    if isinstance(parsed[0], str):
                        print(f"{row['metric_code']}: 字符串数组格式")
                        print(f"  示例: {dimensions[:100]}")
                    elif isinstance(parsed[0], dict):
                        print(f"{row['metric_code']}: 对象数组格式 ✓")
                else:
                    print(f"{row['metric_code']}: 空数组")
            else:
                print(f"{row['metric_code']}: 非数组格式")
        except Exception as e:
            print(f"{row['metric_code']}: 解析失败 - {e}")
    
    cursor.close()
    conn.close()

if __name__ == '__main__':
    check_dimensions_format()
