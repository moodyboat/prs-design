#!/bin/bash

# PRS指标定义系统 - 压力测试脚本
# 测试系统在高并发情况下的表现

BASE_URL="http://localhost:21050"
REPORT_DIR="test-reports/stress-test-$(date '+%Y%m%d_%H%M%S')"
mkdir -p "$REPORT_DIR"

# 颜色定义
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

echo "========================================"
echo "  PRS压力测试"
echo "========================================"
echo "报告目录: $REPORT_DIR"
echo "开始时间: $(date '+%Y-%m-%d %H:%M:%S')"
echo ""

# 测试配置
CONCURRENT_USERS=(1 5 10 20)
REQUESTS_PER_USER=10

# API端点列表
APIS=(
  "/v1/metric/market/list"
  "/v1/dimension/table/list?current=1&size=10"
  "/v1/config/all"
  "/v1/cache/stats"
)

# 压力测试函数
stress_test() {
  local concurrent_users=$1
  local requests=$2
  local api=$3

  echo -e "${BLUE}[压力测试]${NC} 并发用户: $concurrent_users, 请求/用户: $requests, API: $api"

  local total_requests=$((concurrent_users * requests))
  local start_time=$(python3 -c 'import time; print(int(time.time() * 1000))' 2>/dev/null || echo "0")
  local success_count=0
  local fail_count=0
  local total_time=0

  for ((user=1; user<=concurrent_users; user++)); do
    (
      for ((req=1; req<=requests; req++)); do
        local req_start=$(python3 -c 'import time; print(int(time.time() * 1000))' 2>/dev/null || echo "0")
        response=$(curl -s -w "\n%{http_code}" "$BASE_URL$api" 2>&1)
        local req_end=$(python3 -c 'import time; print(int(time.time() * 1000))' 2>/dev/null || echo "0")
        local req_time=$((req_end - req_start))

        http_code=$(echo "$response" | tail -n1)

        if [ "$http_code" = "200" ]; then
          echo "$user,$req,$api,200,$req_time" >> "$REPORT_DIR/stress-results.csv"
        else
          echo "$user,$req,$api,$http_code,$req_time" >> "$REPORT_DIR/stress-errors.csv"
        fi
      done
    ) &
  done

  wait

  local end_time=$(python3 -c 'import time; print(int(time.time() * 1000))' 2>/dev/null || echo "0")
  local total_duration=$((end_time - start_time))
  local avg_time=$((total_duration / total_requests))

  echo "  总请求数: $total_requests"
  echo "  总耗时: ${total_duration}ms"
  echo "  平均响应时间: ${avg_time}ms"
  echo "  吞吐量: $((total_requests * 1000 / total_duration)) 请求/秒"
  echo ""
}

# 创建CSV文件头
echo "User,Request,API,HTTPCode,ResponseTime" > "$REPORT_DIR/stress-results.csv"
echo "User,Request,API,HTTPCode,ResponseTime" > "$REPORT_DIR/stress-errors.csv"

# 对每个API进行压力测试
for api in "${APIS[@]}"; do
  echo -e "${BLUE}========================================${NC}"
  echo -e "${BLUE}测试API: $api${NC}"
  echo -e "${BLUE}========================================${NC}"

  for users in "${CONCURRENT_USERS[@]}"; do
    stress_test $users $REQUESTS_PER_USER "$api"
  done
done

# 生成压力测试报告
echo "生成压力测试报告..."

python3 << 'EOF' > "$REPORT_DIR/stress-test-report.md"
import sys
import csv
from collections import defaultdict

# 读取结果
results = []
with open('stress-results.csv', 'r') as f:
    reader = csv.DictReader(f)
    for row in reader:
        results.append(row)

# 统计
api_stats = defaultdict(lambda: {'count': 0, 'success': 0, 'fail': 0, 'total_time': 0})

for r in results:
    api = r['API']
    api_stats[api]['count'] += 1
    if r['HTTPCode'] == '200':
        api_stats[api]['success'] += 1
        api_stats[api]['total_time'] += int(r['ResponseTime'])
    else:
        api_stats[api]['fail'] += 1

# 输出报告
print("# 压力测试报告\n")
print("| API | 总请求数 | 成功 | 失败 | 成功率 | 平均响应时间 |")
print("|-----|---------|------|------|--------|------------|")

for api, stats in sorted(api_stats.items()):
    count = stats['count']
    success = stats['success']
    fail = stats['fail']
    success_rate = f"{(success/count*100):.1f}%"
    avg_time = f"{(stats['total_time']/success):.1f}ms" if success > 0 else "N/A"
    print(f"| {api} | {count} | {success} | {fail} | {success_rate} | {avg_time} |")

EOF

echo ""
echo "========================================"
echo "  压力测试完成"
echo "========================================"
echo "报告目录: $REPORT_DIR"
echo "结束时间: $(date '+%Y-%m-%d %H:%M:%S')"
echo ""

# 显示摘要
if [ -f "$REPORT_DIR/stress-results.csv" ]; then
  total_lines=$(wc -l < "$REPORT_DIR/stress-results.csv" | awk '{print $1}')
  success_count=$(awk -F',' '$4 == "200" {count++} END {print count}' "$REPORT_DIR/stress-results.csv")
  fail_count=$((total_lines - success_count - 1)) # 减1是因为标题行

  echo -e "${GREEN}✅ 压力测试完成${NC}"
  echo "  总请求数: $total_lines"
  echo "  成功: ${GREEN}$success_count${NC}"
  echo "  失败: ${RED}$fail_count${NC}"
  if [ $total_lines -gt 1 ]; then
    success_rate=$(python3 -c "print(f'{(success_count/(total_lines-1)*100):.1f}%')")
    echo "  成功率: $success_rate"
  fi
fi

echo ""
echo "详细报告: $REPORT_DIR/stress-test-report.md"
