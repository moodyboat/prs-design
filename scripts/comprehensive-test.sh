#!/bin/bash

# PRS指标定义系统 - 综合自动化测试套件
# 包含：功能测试、性能测试、数据一致性测试

BASE_URL="http://localhost:21050"
REPORT_DIR="test-reports/$(date '+%Y%m%d_%H%M%S')"
mkdir -p "$REPORT_DIR"

# 测试统计
TOTAL=0
PASS=0
FAIL=0
PERF_TOTAL=0
PERF_PASS=0
PERF_FAIL=0

# 颜色定义
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

# 日志函数
log_info() {
    echo -e "${BLUE}[INFO]${NC} $1" | tee -a "$REPORT_DIR/test.log"
}

log_success() {
    echo -e "${GREEN}[PASS]${NC} $1" | tee -a "$REPORT_DIR/test.log"
}

log_error() {
    echo -e "${RED}[FAIL]${NC} $1" | tee -a "$REPORT_DIR/test.log"
}

log_warning() {
    echo -e "${YELLOW}[WARN]${NC} $1" | tee -a "$REPORT_DIR/test.log"
}

# API测试函数（增强版）
test_api() {
    local name=$1
    local method=$2
    local endpoint=$3
    local data=$4
    local expected_code=$5  # 预期HTTP状态码，默认200
    local validation=$6      # JSON验证表达式（可选）

    TOTAL=$((TOTAL + 1))
    local test_name="测试 $TOTAL: $name"

    log_info "执行: $test_name"
    echo "  方法: $method"
    echo "  端点: $endpoint"

    local start_time=$(python3 -c 'import time; print(int(time.time() * 1000))' 2>/dev/null || echo "0")

    if [ "$method" = "GET" ]; then
        response=$(curl -s -w "\n%{http_code}" "$BASE_URL$endpoint")
    else
        if [ -z "$data" ]; then
            response=$(curl -s -w "\n%{http_code}" -X $method "$BASE_URL$endpoint")
        else
            response=$(curl -s -w "\n%{http_code}" -X $method "$BASE_URL$endpoint" \
                -H "Content-Type: application/json" \
                -d "$data")
        fi
    fi

    local end_time=$(python3 -c 'import time; print(int(time.time() * 1000))' 2>/dev/null || echo "0")
    local duration=$((end_time - start_time))

    http_code=$(echo "$response" | tail -n1)
    body=$(echo "$response" | sed '$d')

    echo "  HTTP状态: $http_code"
    echo "  响应时间: ${duration}ms"

    local test_passed=true

    # 检查HTTP状态码
    if [ "$http_code" != "${expected_code:-200}" ]; then
        test_passed=false
        log_error "  HTTP状态码不匹配: 预期 ${expected_code:-200}, 实际 $http_code"
    fi

    # JSON验证（如果提供）
    if [ -n "$validation" ] && [ "$test_passed" = true ]; then
        if echo "$body" | jq -e "$validation" > /dev/null 2>&1; then
            log_success "  JSON验证通过: $validation"
        else
            test_passed=false
            log_error "  JSON验证失败: $validation"
        fi
    fi

    if [ "$test_passed" = true ]; then
        PASS=$((PASS + 1))
        log_success "$test_name ✅ (HTTP $http_code, ${duration}ms)"
        echo "$name|$http_code|${duration}ms|PASS" >> "$REPORT_DIR/results.csv"
    else
        FAIL=$((FAIL + 1))
        log_error "$test_name ❌ (HTTP $http_code, ${duration}ms)"
        echo "  响应内容: $body" | head -c 500 | tee -a "$REPORT_DIR/test.log"
        echo "$name|$http_code|${duration}ms|FAIL" >> "$REPORT_DIR/results.csv"
    fi

    echo ""
}

# 性能测试函数
test_performance() {
    local name=$1
    local endpoint=$2
    local threshold_ms=$3  # 性能阈值（毫秒）

    PERF_TOTAL=$((PERF_TOTAL + 1))
    log_info "性能测试 $PERF_TOTAL: $name"

    local total_time=0
    local iterations=5
    local failed_iterations=0

    for i in $(seq 1 $iterations); do
        local start_time=$(python3 -c 'import time; print(int(time.time() * 1000))' 2>/dev/null || echo "0")
        response=$(curl -s -w "\n%{http_code}" "$BASE_URL$endpoint")
        local end_time=$(python3 -c 'import time; print(int(time.time() * 1000))' 2>/dev/null || echo "0")
        local duration=$((end_time - start_time))
        total_time=$((total_time + duration))

        if [ $duration -gt $threshold_ms ]; then
            failed_iterations=$((failed_iterations + 1))
            log_warning "  迭代 $i: ${duration}ms (超过阈值 ${threshold_ms}ms)"
        fi
    done

    local avg_time=$((total_time / iterations))

    if [ $failed_iterations -eq 0 ]; then
        PERF_PASS=$((PERF_PASS + 1))
        log_success "  平均响应时间: ${avg_time}ms ✅"
        echo "$name|${avg_time}ms|${threshold_ms}ms|PASS" >> "$REPORT_DIR/perf.csv"
    else
        PERF_FAIL=$((PERF_FAIL + 1))
        log_error "  平均响应时间: ${avg_time}ms ❌ (阈值: ${threshold_ms}ms, 失败: $failed_iterations/$iterations)"
        echo "$name|${avg_time}ms|${threshold_ms}ms|FAIL" >> "$REPORT_DIR/perf.csv"
    fi
    echo ""
}

# 数据一致性测试
test_data_consistency() {
    log_info "数据一致性测试"
    echo ""

    # 测试1: 检查数据源配置完整性
    log_info "检查数据源配置..."
    response=$(curl -s "$BASE_URL/v1/datasource/list?current=1&size=100")
    if echo "$response" | jq -e '.records | length > 0' > /dev/null 2>&1; then
        log_success "数据源配置存在"
    else
        log_error "数据源配置为空或获取失败"
    fi

    # 测试2: 检查维度表与字段关系
    log_info "检查维度表与字段关系..."
    response=$(curl -s "$BASE_URL/v1/dimension/table/list?current=1&size=100")
    table_count=$(echo "$response" | jq -r '.total // 0')
    log_info "  维度表数量: $table_count"

    if [ "$table_count" -gt 0 ]; then
        log_success "维度表配置正常"
    else
        log_warning "维度表数量为0，可能需要初始化"
    fi

    # 测试3: 检查指标配置完整性
    log_info "检查指标配置..."
    response=$(curl -s -X POST "$BASE_URL/v1/metric/base/list" \
        -H "Content-Type: application/json" \
        -d '{"current":1,"size":100}')
    metric_count=$(echo "$response" | jq -r '.total // 0')
    log_info "  指标数量: $metric_count"

    base_count=$(echo "$response" | jq -r '[.records[] | select(.metricType=="BASE")] | length // 0')
    compound_count=$(echo "$response" | jq -r '[.records[] | select(.metricType=="COMPOUND")] | length // 0')

    log_info "  基础指标: $base_count"
    log_info "  复合指标: $compound_count"

    if [ "$metric_count" -gt 0 ]; then
        log_success "指标配置正常"
    else
        log_warning "指标数量为0，可能需要初始化"
    fi
    echo ""
}

# 主测试流程
main() {
    echo "========================================"
    echo "  PRS指标定义系统 - 综合自动化测试"
    echo "========================================"
    echo ""
    echo "测试环境: $BASE_URL"
    echo "报告目录: $REPORT_DIR"
    echo "开始时间: $(date '+%Y-%m-%d %H:%M:%S')"
    echo ""

    # 创建CSV报告头
    echo "Test Name|HTTP Code|Duration|Status" > "$REPORT_DIR/results.csv"
    echo "Test Name|Avg Time|Threshold|Status" > "$REPORT_DIR/perf.csv"

    # ========== 第一部分：基础功能测试 ==========
    echo "========================================"
    echo "  第一部分：基础功能测试"
    echo "========================================"
    echo ""

    # 模块1: 数据源管理
    log_info "模块1: 数据源管理"
    test_api "查询数据源列表" "POST" "/v1/datasource/list?current=1&size=10"
    test_api "查询数据源详情(ID=1)" "GET" "/v1/datasource/1"

    # 模块2: 维度表管理
    log_info "模块2: 维度表管理"
    test_api "查询维度表列表" "POST" "/v1/dimension/table/list?current=1&size=10"
    test_api "查询维度表详情(ID=1)" "GET" "/v1/dimension/table/1"

    # 模块3: 维度字段管理
    log_info "模块3: 维度字段管理"
    test_api "查询维度字段列表" "GET" "/v1/dimension/field/list?current=1&size=10"
    test_api "查询维度字段详情(ID=1)" "GET" "/v1/dimension/field/1"

    # 模块4: 维度关联关系
    log_info "模块4: 维度关联关系"
    test_api "查询维度关联关系列表" "GET" "/v1/dimension/relation/list"

    # 模块5: 事实表管理
    log_info "模块5: 事实表管理"
    test_api "查询事实表列表" "POST" "/v1/fact/table/list" '{"current":1,"size":10}'
    test_api "查询事实表详情(ID=1)" "GET" "/v1/fact/table/1"

    # 模块6: 事实表字段管理
    log_info "模块6: 事实表字段管理"
    test_api "查询事实字段列表" "POST" "/v1/data-table/field/list" '{"current":1,"size":10}'
    test_api "查询字段用途列表" "GET" "/v1/data-table/field/usage/list?tableCode=fact01"

    # 模块7: 指标管理
    log_info "模块7: 指标管理"
    test_api "查询指标列表(全部)" "POST" "/v1/metric/base/list" '{"current":1,"size":10}'
    test_api "查询指标列表(基础)" "POST" "/v1/metric/base/list" '{"current":1,"size":10,"metricType":"BASE"}'
    test_api "查询指标列表(复合)" "POST" "/v1/metric/base/list" '{"current":1,"size":10,"metricType":"COMPOUND"}'
    test_api "查询指标详情(ID=1)" "GET" "/v1/metric/base/1"
    test_api "生成指标SQL(M_LOAN_BALANCE)" "GET" "/v1/metric/base/generate-sql/M_LOAN_BALANCE"

    # 模块8: 脚本管理
    log_info "模块8: 脚本管理"
    test_api "查询脚本列表" "POST" "/v1/metric/script/list?current=1&size=10"
    test_api "查询脚本详情(ID=1)" "GET" "/v1/metric/script/1"
    test_api "查询执行日志列表" "POST" "/v1/metric/script-exec-log/list?current=1&size=10"

    # 模块9: 指标超市
    log_info "模块9: 指标超市"
    test_api "查询指标列表(选择器)" "POST" "/v1/metric/market/list" '{"current":1,"size":10}'
    test_api "查询指标维度(M_LOAN_BALANCE)" "GET" "/v1/metric/market/dimensions/M_LOAN_BALANCE"

    # 模块10: 架构扫描
    log_info "模块10: 架构扫描"
    test_api "获取架构数据" "GET" "/v1/system/architecture/data"
    test_api "获取最新批次" "GET" "/v1/system/architecture/batch/latest"

    # 模块11: 配置管理
    log_info "模块11: 配置管理"
    test_api "获取所有配置" "GET" "/v1/config/all"
    test_api "获取聚合函数配置" "GET" "/v1/config/aggregation-functions"
    test_api "获取数据类型配置" "GET" "/v1/config/data-types"
    test_api "获取字段用途配置" "GET" "/v1/config/field-usages"
    test_api "获取指标类型配置" "GET" "/v1/config/metric-types"

    # 模块12: 汇率管理
    log_info "模块12: 汇率管理"
    test_api "获取可用币种" "GET" "/v1/exchange-rate/available-currencies"

    # 模块13: 指标维度管理
    log_info "模块13: 指标维度管理"
    test_api "获取指标维度列表" "GET" "/v1/metric/dimension/list?metricCode=M_LOAN_BALANCE"

    # 模块14: 数据质量监控
    log_info "模块14: 数据质量监控"
    test_api "执行数据质量检查" "POST" "/v1/data-quality/check" '{
        "metricCodes": ["M_LOAN_BALANCE"],
        "checkType": "COMPLETENESS"
    }'

    # 模块15: 缓存统计
    log_info "模块15: 缓存统计"
    test_api "获取缓存统计信息" "GET" "/v1/cache/stats"

    # 模块16: 维度脊柱生成
    log_info "模块16: 维度脊柱生成"
    test_api "生成维度脊柱SQL" "POST" "/v1/dimension/spine/generate" '{
        "dimensionCodes": ["date_value", "customer_id"],
        "filters": {}
    }'

    # ========== 第二部分：数据验证测试 ==========
    echo ""
    echo "========================================"
    echo "  第二部分：数据验证测试"
    echo "========================================"
    echo ""

    test_data_consistency

    # ========== 第三部分：性能测试 ==========
    echo ""
    echo "========================================"
    echo "  第三部分：性能测试"
    echo "========================================"
    echo ""

    log_info "性能测试（阈值: 1000ms）"
    test_performance "查询指标列表性能" "/v1/metric/market/list" 1000
    test_performance "查询维度表列表性能" "/v1/dimension/table/list?current=1&size=10" 1000
    test_performance "查询架构数据性能" "/v1/system/architecture/data" 2000
    test_performance "获取配置性能" "/v1/config/all" 500

    # ========== 第四部分：边界测试 ==========
    echo ""
    echo "========================================"
    echo "  第四部分：边界测试"
    echo "========================================"
    echo ""

    log_info "边界测试"
    test_api "分页参数-页码为1" "POST" "/v1/metric/market/list" '{"current":1,"size":10}' "200" '.current == 1'
    test_api "分页参数-最大页码" "POST" "/v1/metric/market/list" '{"current":999999,"size":10}' "200" '.current == 999999'
    test_api "分页参数-最大每页数量" "POST" "/v1/metric/market/list" '{"current":1,"size":100}' "200" '.size == 100'

    # ========== 生成测试报告 ==========
    echo ""
    echo "========================================"
    echo "  测试结果总结"
    echo "========================================"
    echo ""

    # 功能测试结果
    echo "【功能测试】"
    echo -e "  总计: $TOTAL"
    echo -e "  通过: ${GREEN}$PASS${NC}"
    echo -e "  失败: ${RED}$FAIL${NC}"
    if [ $TOTAL -gt 0 ]; then
        pass_rate=$(echo "scale=1; ($PASS * 100) / $TOTAL" | bc)
        echo -e "  通过率: ${pass_rate}%"
    fi

    # 性能测试结果
    echo ""
    echo "【性能测试】"
    echo -e "  总计: $PERF_TOTAL"
    echo -e "  通过: ${GREEN}$PERF_PASS${NC}"
    echo -e "  失败: ${RED}$PERF_FAIL${NC}"
    if [ $PERF_TOTAL -gt 0 ]; then
        perf_pass_rate=$(echo "scale=1; ($PERF_PASS * 100) / $PERF_TOTAL" | bc)
        echo -e "  通过率: ${perf_pass_rate}%"
    fi

    # 总体结果
    echo ""
    echo "结束时间: $(date '+%Y-%m-%d %H:%M:%S')"
    echo "测试报告: $REPORT_DIR"
    echo ""

    # 生成HTML报告
    cat > "$REPORT_DIR/report.html" <<EOF
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>测试报告 - PRS指标定义系统</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 20px; }
        h1 { color: #333; }
        .summary { background: #f5f5f5; padding: 15px; border-radius: 5px; margin-bottom: 20px; }
        .pass { color: #28a745; font-weight: bold; }
        .fail { color: #dc3545; font-weight: bold; }
        table { width: 100%; border-collapse: collapse; margin-top: 20px; }
        th, td { border: 1px solid #ddd; padding: 8px; text-align: left; }
        th { background-color: #4CAF50; color: white; }
        tr:nth-child(even) { background-color: #f2f2f2; }
    </style>
</head>
<body>
    <h1>PRS指标定义系统 - 自动化测试报告</h1>
    <div class="summary">
        <h2>测试概要</h2>
        <p><strong>测试时间:</strong> $(date '+%Y-%m-%d %H:%M:%S')</p>
        <p><strong>测试环境:</strong> $BASE_URL</p>
        <p><strong>功能测试:</strong> 总计 $TOTAL, 通过 <span class="pass">$PASS</span>, 失败 <span class="fail">$FAIL</span>, 通过率 $pass_rate%</p>
        <p><strong>性能测试:</strong> 总计 $PERF_TOTAL, 通过 <span class="pass">$PERF_PASS</span>, 失败 <span class="fail">$PERF_FAIL</span>, 通过率 $perf_pass_rate%</p>
    </div>

    <h2>功能测试详情</h2>
    <table>
        <tr>
            <th>测试名称</th>
            <th>HTTP状态码</th>
            <th>响应时间</th>
            <th>状态</th>
        </tr>
EOF

    # 读取CSV并生成表格
    while IFS='|' read -r name http_code duration status; do
        if [ "$status" = "PASS" ]; then
            status_class="pass"
        else
            status_class="fail"
        fi
        echo "        <tr><td>$name</td><td>$http_code</td><td>$duration</td><td class=\"$status_class\">$status</td></tr>" >> "$REPORT_DIR/report.html"
    done < "$REPORT_DIR/results.csv"

    cat >> "$REPORT_DIR/report.html" <<EOF
    </table>

    <h2>性能测试详情</h2>
    <table>
        <tr>
            <th>测试名称</th>
            <th>平均响应时间</th>
            <th>阈值</th>
            <th>状态</th>
        </tr>
EOF

    while IFS='|' read -r name avg_time threshold status; do
        if [ "$status" = "PASS" ]; then
            status_class="pass"
        else
            status_class="fail"
        fi
        echo "        <tr><td>$name</td><td>$avg_time</td><td>$threshold</td><td class=\"$status_class\">$status</td></tr>" >> "$REPORT_DIR/report.html"
    done < "$REPORT_DIR/perf.csv"

    cat >> "$REPORT_DIR/report.html" <<EOF
    </table>
</body>
</html>
EOF

    log_info "HTML报告已生成: $REPORT_DIR/report.html"

    # 判断总体结果
    total_fail=$((FAIL + PERF_FAIL))
    if [ $total_fail -eq 0 ]; then
        echo -e "${GREEN}✅ 所有测试通过！${NC}"
        return 0
    else
        echo -e "${RED}❌ 存在失败的测试 (失败数: $total_fail)${NC}"
        return 1
    fi
}

# 执行主测试流程
main
exit $?
