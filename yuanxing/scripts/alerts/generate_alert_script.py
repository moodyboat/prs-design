#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
全风系统 - 预警检查脚本生成工具

功能：
1. 从配置文件读取预警规则配置
2. 生成Python预警检查脚本
3. 支持批量检查指标数据
4. 生成预警结果并输出到数据库
"""

import os
import sys
import json
from datetime import datetime, timedelta
from typing import Dict, List, Any, Optional
import logging

# 配置日志
logging.basicConfig(
    level=logging.INFO,
    format='%(asctime)s - %(name)s - %(levelname)s - %(message)s',
    handlers=[
        logging.FileHandler('alert_checker.log'),
        logging.StreamHandler(sys.stdout)
    ]
)

logger = logging.getLogger(__name__)


class AlertScriptGenerator:
    """预警检查脚本生成器"""

    def __init__(self, config_path: str = 'src/config/alertRules.js'):
        """
        初始化生成器

        Args:
            config_path: 预警规则配置文件路径
        """
        self.config_path = config_path
        self.rules = self._load_rules_from_config()

    def _load_rules_from_config(self) -> Dict[str, Any]:
        """从配置文件加载规则"""
        try:
            # 读取JavaScript配置文件
            with open(self.config_path, 'r', encoding='utf-8') as f:
                content = f.read()

            # 简单解析：提取规则对象
            # 注意：这里需要根据实际配置文件格式调整
            # 实际应用中可以使用JS解析器或转换为JSON格式

            logger.info(f"已加载配置文件: {self.config_path}")
            return {}

        except Exception as e:
            logger.error(f"加载配置文件失败: {e}")
            return {}

    def generate_python_script(self, script_name: str = 'check_alerts.py') -> str:
        """
        生成Python预警检查脚本

        Args:
            script_name: 生成的脚本文件名

        Returns:
            生成的脚本内容
        """
        script_template = '''#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
{script_name}

功能：
- 批量检查监管指标、风险指标
- 根据预警规则判断预警级别
- 生成预警结果并写入数据库
- 支持命令行参数指定检查类型

使用方法：
    python {script_name} --type regulatory   # 检查监管指标
    python {script_name} --type liquidity    # 检查流动性风险
    python {script_name} --type operational  # 检查操作风险
    python {script_name} --type financial    # 检查财务预警
    python {script_name} --type all          # 检查所有类型

作者：自动生成
生成时间：{generate_time}
"""

import sys
import os
import json
import logging
import argparse
from datetime import datetime, timedelta
from typing import Dict, List, Any, Optional
import traceback

# 数据库连接配置（根据实际情况修改）
DB_CONFIG = {{
    'host': 'localhost',
    'port': 5432,
    'database': 'risk_management',
    'user': 'postgres',
    'password': 'your_password'
}}

# 日志配置
logging.basicConfig(
    level=logging.INFO,
    format='%(asctime)s - %(name)s - %(levelname)s - %(message)s',
    handlers=[
        logging.FileHandler('alert_execution.log'),
        logging.StreamHandler(sys.stdout)
    ]
)

logger = logging.getLogger(__name__)


class DatabaseManager:
    """数据库管理器"""

    def __init__(self, config: Dict):
        self.config = config
        self.connection = None

    def connect(self):
        """连接数据库"""
        try:
            import psycopg2
            self.connection = psycopg2.connect(**self.config)
            logger.info("数据库连接成功")
        except Exception as e:
            logger.error(f"数据库连接失败: {{e}}")
            raise

    def close(self):
        """关闭数据库连接"""
        if self.connection:
            self.connection.close()
            logger.info("数据库连接已关闭")

    def execute_query(self, sql: str, params: tuple = None):
        """执行SQL查询"""
        try:
            cursor = self.connection.cursor()
            cursor.execute(sql, params)
            self.connection.commit()
            return cursor
        except Exception as e:
            logger.error(f"执行查询失败: {{e}}\\nSQL: {{sql}}")
            self.connection.rollback()
            raise

    def fetch_all(self, cursor):
        """获取所有查询结果"""
        try:
            columns = [desc[0] for desc in cursor.description]
            results = cursor.fetchall()
            return [dict(zip(columns, row)) for row in results]
        except Exception as e:
            logger.error(f"获取结果失败: {{e}}")
            raise

    def insert_alert_result(self, alert_data: Dict):
        """插入预警结果"""
        sql = """
            INSERT INTO risk_alert_result (
                alert_id,
                rule_code,
                rule_name,
                alert_level,
                current_value,
                threshold_value,
                alert_message,
                check_time,
                status,
                created_at
            ) VALUES (
                %s, %s, %s, %s, %s, %s, %s, %s, %s, %s
            )
        """
        params = (
            alert_data['alert_id'],
            alert_data['rule_code'],
            alert_data['rule_name'],
            alert_data['alert_level'],
            alert_data['current_value'],
            alert_data['threshold_value'],
            alert_data['alert_message'],
            alert_data['check_time'],
            alert_data['status'],
            datetime.now()
        )

        return self.execute_query(sql, params)


class AlertChecker:
    """预警检查器"""

    def __init__(self, rules_config: Dict):
        self.rules = rules_config
        self.alerts = []

    def check_indicator(self, rule_code: str, current_value: float,
                        extra_data: Dict = None) -> Optional[Dict]:
        """
        检查单个指标

        Args:
            rule_code: 规则代码
            current_value: 当前指标值
            extra_data: 额外数据（如分子分母等）

        Returns:
            预警信息字典，如果不需要预警则返回None
        """
        rule = self.rules.get(rule_code)

        if not rule:
            logger.warning(f"规则不存在: {{rule_code}}")
            return None

        alert_level = None
        threshold_value = None

        # 根据规则类型检查
        if 'thresholds' in rule:
            alert_level, threshold_value = self._check_threshold_rule(
                current_value, rule['thresholds']
            )
        elif 'conditions' in rule:
            alert_level = self._check_condition_rule(
                current_value, extra_data, rule['conditions']
            )

        if alert_level and alert_level != 'normal':
            return {{
                'rule_code': rule_code,
                'rule_name': rule['name'],
                'alert_level': alert_level,
                'current_value': current_value,
                'threshold_value': threshold_value,
                'alert_message': self._generate_alert_message(rule, alert_level, current_value, threshold_value),
                'check_time': datetime.now().strftime('%Y-%m-%d %H:%M:%S'),
                'status': 'pending'
            }}

        return None

    def _check_threshold_rule(self, current_value: float, thresholds: Dict) -> tuple:
        """检查阈值型规则"""
        alert_level = 'normal'
        threshold_value = None

        # 判断指标类型（率/比例类 vs 绝对值类）
        is_ratio = any(keyword in thresholds.get('rule_name', '') for keyword in ['率', '比例', '覆盖率', '充足率'])

        if is_ratio:
            # 对于率和比例，数值越低越严重
            if current_value <= thresholds.get('critical', float('inf')):
                alert_level = 'critical'
                threshold_value = thresholds.get('critical')
            elif current_value <= thresholds.get('alert', float('inf')):
                alert_level = 'alert'
                threshold_value = thresholds.get('alert')
            elif current_value <= thresholds.get('warning', float('inf')):
                alert_level = 'warning'
                threshold_value = thresholds.get('warning')
            elif current_value >= thresholds.get('normal', 0):
                alert_level = 'normal'
                threshold_value = thresholds.get('normal')
        else:
            # 对于绝对值类，根据业务特性判断
            if current_value >= thresholds.get('critical', float('-inf')):
                alert_level = 'critical'
                threshold_value = thresholds.get('critical')
            elif current_value >= thresholds.get('alert', float('-inf')):
                alert_level = 'alert'
                threshold_value = thresholds.get('alert')
            elif current_value >= thresholds.get('warning', float('-inf')):
                alert_level = 'warning'
                threshold_value = thresholds.get('warning')
            elif current_value <= thresholds.get('normal', float('inf')):
                alert_level = 'normal'
                threshold_value = thresholds.get('normal')

        return alert_level, threshold_value

    def _check_condition_rule(self, current_value: float, extra_data: Dict,
                               conditions: Dict) -> str:
        """检查条件型规则"""
        alerts = []

        for key, expected_value in conditions.items():
            if key in extra_data:
                actual_value = extra_data[key]

                if isinstance(expected_value, list):
                    if actual_value in expected_value:
                        alerts.append(f"{{key}}: {{actual_value}}")
                elif isinstance(expected_value, bool):
                    if actual_value == expected_value:
                        alerts.append(f"{{key}}: {{actual_value}}")
                elif isinstance(expected_value, (int, float)):
                    if actual_value >= expected_value:
                        alerts.append(f"{{key}}: {{actual_value}} (阈值: {{expected_value}})")

        if alerts:
            return 'warning' if len(alerts) <= 2 else 'alert'
        return 'normal'

    def _generate_alert_message(self, rule: Dict, level: str, value: float,
                               threshold: float) -> str:
        """生成预警消息"""
        level_names = {{
            'critical': '严重',
            'alert': '报警',
            'warning': '预警',
            'info': '信息',
            'normal': '正常'
        }}

        threshold_text = f"（阈值: {{threshold}}" if threshold else ""

        if 'formula' in rule:
            return f"{{level_names[level]}}: {{rule['name']}}当前值为{{value}}{{threshold_text}}，计算公式：{{rule['formula']}}"
        else:
            return f"{{level_names[level]}}: {{rule['name']}}当前值为{{value}}{{threshold_text}}"

    def batch_check_indicators(self, indicators: List[Dict]) -> List[Dict]:
        """
        批量检查指标

        Args:
            indicators: 指标列表，每个元素包含 {{code, value, extra_data}}

        Returns:
            预警列表
        """
        self.alerts = []

        for indicator in indicators:
            alert = self.check_indicator(
                indicator['code'],
                indicator['value'],
                indicator.get('extra_data', {{}})
            )

            if alert:
                self.alerts.append(alert)

        return self.alerts

    def generate_alert_id(self) -> str:
        """生成预警ID"""
        timestamp = datetime.now().strftime('%Y%m%d%H%M%S')
        random_suffix = os.urandom(4).hex()[:6]
        return f"ALT{{timestamp}}{{random_suffix}}"

    def save_alerts_to_db(self, db_manager: DatabaseManager) -> int:
        """将预警结果保存到数据库"""
        saved_count = 0

        for alert in self.alerts:
            try:
                alert['alert_id'] = self.generate_alert_id()
                db_manager.insert_alert_result(alert)
                saved_count += 1
                logger.info(f"预警已保存: {{alert['alert_id']}} - {{alert['rule_name']}}")
            except Exception as e:
                logger.error(f"保存预警失败: {{e}}")
                alert['status'] = 'failed'

        return saved_count


def load_rules_config(config_path: str) -> Dict:
    """
    加载预警规则配置

    Args:
        config_path: 配置文件路径（支持JS或JSON格式）

    Returns:
        规则配置字典
    """
    # 尝试从JavaScript配置文件加载
    try:
        import json

        # 尝试读取JSON格式的配置文件
        json_path = config_path.replace('.js', '.json')
        if os.path.exists(json_path):
            with open(json_path, 'r', encoding='utf-8') as f:
                rules = json.load(f)
            logger.info(f"从JSON配置文件加载了 {{len(rules)}} 条规则")
            return rules

        # 如果JSON文件不存在，返回默认规则
        logger.warning(f"未找到JSON配置文件: {{json_path}}，使用默认规则")

    except Exception as e:
        logger.error(f"加载配置文件失败: {{e}}")

    # 返回默认规则
    return {{
        'R001': {{
            'code': 'R001',
            'name': '资本充足率',
            'thresholds': {{
                'critical': 10,
                'alert': 10.5,
                'warning': 11,
                'normal': 12
            }}
        }},
        'R002': {{
            'code': 'R002',
            'name': '流动性比例',
            'thresholds': {{
                'critical': 20,
                'alert': 25,
                'warning': 30,
                'normal': 35
            }}
        }},
        'R003': {{
            'code': 'R003',
            'name': '贷款比例',
            'thresholds': {{
                'critical': 80,
                'alert': 75,
                'warning': 70,
                'normal': 65
            }}
        }}
    }}


def load_indicator_data(check_type: str) -> List[Dict]:
    """
    从数据库或文件加载指标数据

    Args:
        check_type: 检查类型（regulatory/liquidity/operational/financial/all）

    Returns:
        指标数据列表
    """
    # TODO: 根据check_type从数据库或文件加载实际数据
    # 这里先返回模拟数据用于演示

    mock_data = {{
        'regulatory': [
            {{'code': 'R001', 'name': '资本充足率', 'value': 10.2, 'extra_data': {{'numerator': 1020, 'denominator': 10000}}}},
            {{'code': 'R002', 'name': '流动性比例', 'value': 22.5}},
            {{'code': 'R006', 'name': '不良贷款率', 'value': 2.8}}
        ],
        'liquidity': [
            {{'code': 'L002', 'name': '流动性比例', 'value': 22.5}},
            {{'code': 'L005', 'name': '存贷比', 'value': 72}}
        ],
        'operational': [
            {{'code': 'O001', 'name': '大额交易限额', 'value': 450000, 'extra_data': {{'transaction_type': '对私'}}}}
        ],
        'financial': [
            {{'code': 'F001', 'name': '销售利润持续下降', 'value': -15, 'extra_data': {{'consecutive_quarters': 3}}}}
        ]
    }}

    return mock_data.get(check_type, mock_data.get('all', []))


def main():
    """主函数"""
    parser = argparse.ArgumentParser(description='全风系统预警检查脚本')
    parser.add_argument('--type', required=True,
                       choices=['regulatory', 'liquidity', 'operational', 'financial', 'all'],
                       help='检查类型')
    parser.add_argument('--config', default='src/config/alertRules.js',
                       help='配置文件路径')
    parser.add_argument('--dry-run', action='store_true',
                       help='试运行，不写入数据库')

    args = parser.parse_args()

    logger.info(f"开始执行预警检查，类型: {{args.type}}")
    logger.info(f"配置文件路径: {{args.config}}")

    # 加载规则配置
    rules_config = load_rules_config(args.config)

    # 创建数据库管理器
    if not args.dry_run:
        db_manager = DatabaseManager(DB_CONFIG)
        db_manager.connect()

    try:
        # 创建预警检查器
        checker = AlertChecker(rules_config)

        # 加载指标数据
        indicators = load_indicator_data(args.type)
        logger.info(f"加载了 {{len(indicators)}} 条指标数据")

        # 批量检查
        alerts = checker.batch_check_indicators(indicators)
        logger.info(f"检查完成，发现 {{len(alerts)}} 条预警")

        # 打印预警摘要
        if alerts:
            print("\\n" + "="*80)
            print("预警检查结果摘要")
            print("="*80)
            print(f"总计预警数: {{len(alerts)}}")
            print(f"  - 严重(critical): {{sum(1 for a in alerts if a['alert_level'] == 'critical')}}")
            print(f"  - 报警(alert): {{sum(1 for a in alerts if a['alert_level'] == 'alert')}}")
            print(f"  - 预警(warning): {{sum(1 for a in alerts if a['alert_level'] == 'warning')}}")
            print("="*80)

            # 打印详细预警（前10条）
            print("\\n详细预警列表（前10条）:")
            for i, alert in enumerate(alerts[:10]):
                print(f"{{i+1}}. [{{alert['alert_level']}}] {{alert['rule_name']}}")
                print(f"   当前值: {{alert['current_value']}}")
                print(f"   阈值: {{alert['threshold_value']}}")
                print(f"   消息: {{alert['alert_message']}}")
                print()
        else:
            print("✓ 所有指标正常，无需预警")

        # 保存到数据库
        if not args.dry_run:
            saved_count = checker.save_alerts_to_db(db_manager)
            print(f"\\n已保存 {{saved_count}} 条预警到数据库")

    except Exception as e:
        logger.error(f"预警检查失败: {{e}}\\n{{traceback.format_exc()}}")
        return 1
    finally:
        if not args.dry_run:
            db_manager.close()

    logger.info("预警检查完成")
    return 0


if __name__ == '__main__':
    sys.exit(main())
'''

        # 填充模板变量
        script_content = script_template.format(
            script_name=script_name,
            generate_time=datetime.now().strftime('%Y-%m-%d %H:%M:%S')
        )

        return script_content

    def generate_bash_script(self, script_name: str = 'check_alerts.sh') -> str:
        """
        生成Bash shell脚本

        Args:
            script_name: 生成的脚本文件名

        Returns:
            生成的脚本内容
        """
        script_template = '''#!/bin/bash
# {script_name}
# 自动生成时间：{generate_time}

# 设置错误时终止
set -e

# 配置
PYTHON_EXE="{{python3}}"
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
CONFIG_FILE="{{config_path}}"
DB_HOST="{{db_host}}"
DB_PORT="{{db_port}}"
DB_NAME="{{db_name}}"
DB_USER="{{db_user}}"
CHECK_TYPE="{{check_type}}"

echo "========================================"
echo "全风系统预警检查脚本"
echo "========================================"
echo "检查类型: $CHECK_TYPE"
echo "配置文件: $CONFIG_FILE"
echo "数据库: $DB_HOST:$DB_PORT/$DB_NAME"
echo "检查时间: $(date '+%Y-%m-%d %H:%M:%S')"
echo "========================================"
echo ""

# 执行Python脚本
$PYTHON_EXE $SCRIPT_DIR/check_alerts.py \\
    --type $CHECK_TYPE \\
    --config $CONFIG_FILE

echo ""
echo "========================================"
echo "预警检查执行完成"
echo "========================================"
'''

        # 填充模板变量
        script_content = script_template.format(
            script_name=script_name,
            generate_time=datetime.now().strftime('%Y-%m-%d %H:%M:%S'),
            config_path=os.path.basename(self.config_path),
            db_host='localhost',
            db_port=5432,
            db_name='risk_management',
            db_user='postgres',
            check_type='$1'
        )

        return script_content

    def write_script_to_file(self, script_content: str, file_path: str):
        """
        将脚本写入文件

        Args:
            script_content: 脚本内容
            file_path: 文件路径
        """
        try:
            with open(file_path, 'w', encoding='utf-8') as f:
                f.write(script_content)

            # 设置执行权限（如果是shell脚本）
            if file_path.endswith('.sh'):
                os.chmod(file_path, 0o755)

            logger.info(f"脚本已生成: {file_path}")
            return True
        except Exception as e:
            logger.error(f"写入脚本文件失败: {e}")
            return False

    def generate_all_scripts(self, output_dir: str = 'scripts/alerts'):
        """
        生成所有类型的预警检查脚本

        Args:
            output_dir: 输出目录
        """
        # 创建输出目录
        os.makedirs(output_dir, exist_ok=True)

        scripts_generated = []

        # 生成Python脚本
        python_script = self.generate_python_script('check_alerts.py')
        python_script_path = os.path.join(output_dir, 'check_alerts.py')
        if self.write_script_to_file(python_script, python_script_path):
            scripts_generated.append(python_script_path)

        # 生成Bash脚本
        bash_script = self.generate_bash_script('check_alerts.sh')
        bash_script_path = os.path.join(output_dir, 'check_alerts.sh')
        if self.write_script_to_file(bash_script, bash_script_path):
            scripts_generated.append(bash_script_path)

        logger.info(f"脚本生成完成，共生成 {len(scripts_generated)} 个脚本:")
        for script in scripts_generated:
            logger.info(f"  - {script}")

        return scripts_generated

    def export_rules_to_excel(self, output_file: str = 'docs/alert_rules_export.xlsx'):
        """
        导出规则到Excel文件（用于业务部门确认）

        Args:
            output_file: 输出文件路径
        """
        # TODO: 使用openpyxl或pandas生成Excel文件
        logger.info("规则导出功能待实现")
        pass


def main():
    """主函数"""
    import argparse

    parser = argparse.ArgumentParser(description='预警检查脚本生成工具')
    parser.add_argument('--output-dir', default='scripts/alerts',
                       help='脚本输出目录')
    parser.add_argument('--config', default='src/config/alertRules.js',
                       help='配置文件路径')
    parser.add_argument('--export-excel', action='store_true',
                       help='导出规则到Excel')

    args = parser.parse_args()

    # 生成器
    generator = AlertScriptGenerator(config_path=args.config)

    # 生成所有脚本
    scripts = generator.generate_all_scripts(output_dir=args.output_dir)

    # 可选：导出规则到Excel
    if args.export_excel:
        generator.export_rules_to_excel()

    print(f"\n✓ 脚本生成完成！")
    print(f"输出目录: {args.output_dir}")
    print(f"生成的脚本数量: {len(scripts)}")
    print(f"\n使用方法：")
    print(f"  Python脚本: python scripts/alerts/check_alerts.py --type regulatory")
    print(f"  Bash脚本: bash scripts/alerts/check_alerts.sh --type regulatory")

    return 0


if __name__ == '__main__':
    main()


class AlertRuleConfig:
    """预警规则配置管理"""

    def __init__(self):
        # 驾驶舱 - 监管指标规则
        self.regulatory_rules = {
            # 资本充足率
            'R001': {
                'code': 'R001',
                'name': '资本充足率',
                'thresholds': {
                    'critical': 10,
                    'alert': 10.5,
                    'warning': 11,
                    'normal': 12
                },
                'formula': '(资本净额 / 加权风险资产) × 100%',
                'frequency': 'daily',
                'unit': '%'
            },
            # 流动性比例
            'R002': {
                'code': 'R002',
                'name': '流动性比例',
                'thresholds': {
                    'critical': 20,
                    'alert': 25,
                    'warning': 30,
                    'normal': 35
                },
                'formula': '(流动性资产 / 流动性负债) × 100%',
                'frequency': 'daily',
                'unit': '%'
            },
            # TODO: 添加其他14项规则...
        }

    def get_rule(self, rule_code: str):
        """获取指定规则"""
        return self.regulatory_rules.get(rule_code)

    def get_all_rules(self):
        """获取所有规则"""
        return self.regulatory_rules
