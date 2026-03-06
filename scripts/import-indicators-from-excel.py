#!/usr/bin/env python3
"""
从Excel批量导入指标定义到PRS系统
"""

import pandas as pd
import requests
import json
import time
from datetime import datetime

# API配置
BASE_URL = "http://localhost:21050"
HEADERS = {"Content-Type": "application/json"}

# Excel文件路径
EXCEL_FILE = "/Users/gonghang/Desktop/产品/prs-design/应用集市设计参考.xlsx"

# 事实表映射（根据指标类型推断）
FACT_TABLE_MAPPING = {
    "营业总收入": "fact_daily_balance",
    "信贷业务收入": "fact_transaction",
    "贷款利息收入": "fact_transaction",
    "贷款余额": "fact_loan_balance",
    "存款余额": "fact_daily_balance",
}

# 聚合类型映射
AGGREGATION_MAPPING = {
    "总额": "SUM",
    "收入": "SUM",
    "余额": "SUM",
    "平均": "AVG",
    "比率": "AVG",
}

# 默认字段映射
DEFAULT_FIELD_MAPPING = {
    "收入类": "amount",
    "余额类": "balance",
    "其他": "value"
}

def read_indicators_from_excel():
    """从Excel读取指标定义"""
    df = pd.read_excel(EXCEL_FILE, sheet_name='指标清单')
    indicators = []

    for _, row in df.iterrows():
        indicator = {
            'metricCode': row['指标编码'],
            'metricName': row['指标名称'],
            'category1': row['一级分类'],
            'category2': row['二级分类'],
            'category3': row['三级分类'],
            'dataType': row['数据类型'],
            'sortOrder': row['排序号']
        }
        indicators.append(indicator)

    return indicators

def infer_fact_table(metric_name):
    """根据指标名称推断事实表"""
    for keyword, table in FACT_TABLE_MAPPING.items():
        if keyword in metric_name:
            return table
    # 默认使用日均余额表
    return "fact_daily_balance"

def infer_aggregation_type(metric_name):
    """根据指标名称推断聚合类型"""
    for keyword, agg_type in AGGREGATION_MAPPING.items():
        if keyword in metric_name:
            return agg_type
    # 默认SUM
    return "SUM"

def infer_field_code(metric_name):
    """根据指标名称推断字段编码"""
    if "收入" in metric_name or "收益" in metric_name:
        return "amount"
    elif "余额" in metric_name:
        return "balance"
    elif "比率" in metric_name or "率" in metric_name:
        return "rate"
    else:
        return "value"

def create_indicator_via_api(indicator):
    """通过API创建指标"""
    url = f"{BASE_URL}/v1/metric/base"

    # 推断配置
    fact_table = infer_fact_table(indicator['metricName'])
    aggregation = infer_aggregation_type(indicator['metricName'])
    field_code = infer_field_code(indicator['metricName'])

    # 构建请求体
    payload = {
        "metricCode": indicator['metricCode'],
        "metricName": indicator['metricName'],
        "metricLevel": 0,
        "metricType": "BASE",
        "factTableCode": fact_table,
        "aggregationType": aggregation,
        "aggregationParams": None,
        "metricFieldCode": field_code,
        "metricUnit": "元" if indicator['dataType'] == "金额" else indicator['dataType'],
        "dimensions": json.dumps(["org_id", "product_id"]),
        "description": f"{indicator['category1']} - {indicator['category2']}",
        "isActive": 1
    }

    try:
        response = requests.post(url, headers=HEADERS, json=payload, timeout=10)
        return response.status_code, response.json()
    except Exception as e:
        return None, {"error": str(e)}

def main():
    """主函数"""
    print("=" * 80)
    print("从Excel批量导入指标定义")
    print("=" * 80)
    print(f"时间: {datetime.now().strftime('%Y-%m-%d %H:%M:%S')}")
    print()

    # 读取Excel
    print("1. 读取Excel文件...")
    indicators = read_indicators_from_excel()
    print(f"   找到 {len(indicators)} 个指标")
    print()

    # 显示前5个指标
    print("2. 指标示例（前5个）:")
    for i, ind in enumerate(indicators[:5], 1):
        print(f"   {i}. {ind['metricCode']} - {ind['metricName']}")
        print(f"      分类: {ind['category1']} > {ind['category2']} > {ind['category3']}")
    print()

    # 开始创建
    print("3. 开始批量创建指标...")
    print("-" * 80)

    success_count = 0
    failed_count = 0
    failed_indicators = []

    for i, indicator in enumerate(indicators, 1):
        print(f"[{i}/{len(indicators)}] 创建 {indicator['metricCode']} - {indicator['metricName']}", end=" ... ")

        status_code, result = create_indicator_via_api(indicator)

        if status_code == 200 or status_code == 201:
            print("✅ 成功")
            success_count += 1
        else:
            print(f"❌ 失败 ({status_code})")
            print(f"   错误: {result}")
            failed_count += 1
            failed_indicators.append(indicator)

        # 避免请求过快
        time.sleep(0.1)

    # 统计
    print()
    print("=" * 80)
    print("导入完成")
    print("=" * 80)
    print(f"总指标数: {len(indicators)}")
    print(f"成功: {success_count}")
    print(f"失败: {failed_count}")
    print(f"成功率: {success_count/len(indicators)*100:.1f}%")

    if failed_indicators:
        print()
        print("失败的指标:")
        for ind in failed_indicators[:10]:
            print(f"  - {ind['metricCode']}: {ind['metricName']}")
        if len(failed_indicators) > 10:
            print(f"  ... 还有 {len(failed_indicators) - 10} 个")

if __name__ == "__main__":
    main()
