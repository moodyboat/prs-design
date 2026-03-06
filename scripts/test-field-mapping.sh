#!/bin/bash

echo "=== 测试字段映射缓存功能 ==="
echo ""

# 通过TempInitController测试字段映射
echo "1. 测试fact_daily_balance表的字段映射:"
curl -s -X POST http://localhost:21050/api/v1/temp/test-field-mapping \
  -H "Content-Type: application/json" \
  -d '{
    "tableCode": "fact_daily_balance"
  }' | python3 -c "
import sys, json
try:
    data = json.load(sys.stdin)
    if data.get('success'):
        mappings = data.get('fieldMappings', {})
        print(f'  ✅ 字段映射加载成功，共 {len(mappings)} 个字段')
        for field_code, column_name in list(mappings.items())[:5]:
            print(f'     {field_code} -> {column_name}')
    else:
        error = data.get('error', '未知错误')
        print(f'  ❌ 失败: {error}')
except Exception as e:
    print(f'  ⚠️  无法解析响应: {e}')
"
