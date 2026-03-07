# 快速启动指南

**版本**: v1.0.0
**最后更新**: 2026-03-06

---

## 🚀 一键启动

### 前置条件
- MySQL 8.0+ (port 3306)
- Redis 6.0+ (port 6379)

### 启动步骤

```bash
# 终端1: 启动后端
cd backend/gdgp-metric/gdgp-metric-provider
mvn spring-boot:run

# 终端2: 启动前端
cd frontend/metric-app
npm install && npm run dev
```

访问: **http://localhost:5173**

---

## 📋 已完成功能模块

| 模块 | 路径 | 状态 |
|------|------|------|
| 数据源管理 | `/datasource` | ✅ |
| 维度表定义 | `/dimension/table` | ✅ |
| 维度字段定义 | `/dimension/field` | ✅ |
| 维度关联关系 | `/dimension/relation` | ✅ |
| 事实表管理 | `/fact-table` | ✅ |
| 基础指标 | `/metric/base` | ✅ |
| 复合指标 | `/metric/compound` | ✅ |
| 脚本列表 | `/script` | ✅ |
| 指标超市 | `/metric-market` | ✅ |
| 架构扫描 | `/system/architecture` | ✅ |

---

## 🧪 快速测试

### 自动化API测试（推荐）
```bash
# 一键测试所有模块API健康状态
bash scripts/test-all-apis.sh

# 测试覆盖13个模块：
# - 数据源管理
# - 维度表/字段/关系管理
# - 事实表/字段管理
# - 基础/复合指标管理
# - 脚本管理
# - 指标超市
# - 架构扫描
# - 配置管理
# - 汇率管理
# - 指标维度管理
```

### 手动功能测试

#### 1. 数据源连接测试 (1分钟)
- 访问 `/datasource`
- 点击"新增数据源"
- 填写连接信息: `localhost:3306`, `ads`, `root`, `900110`
- 点击"测试连接"

### 2. 基础指标创建 (3分钟)
- 访问 `/metric/base`
- 点击"新增指标"
- 选择事实表和度量字段
- 选择聚合函数（SUM/COUNT/AVG等）
- 查看自动生成的SQL

### 3. 指标查询分析 (3分钟)
- 访问 `/metric-market`
- 选择指标并配置维度下钻
- 查看数据表格和ECharts趋势图
- 导出Excel

### API文档查看
```bash
# 访问Swagger/Knife4j交互式API文档
open http://localhost:21050/doc.html

# 支持在线测试所有API端点
# 查看请求/响应示例
# 查看接口定义和参数说明
```

---

## 🔧 故障排查

### 后端启动失败
```bash
# 检查MySQL
mysql -u root -p900110 -e "SELECT 1"

# 检查Redis
redis-cli ping

# 检查端口
lsof -i:21050
```

### 前端无法访问API
1. 确认后端运行在21050端口
2. 检查 `vite.config.js` 的proxy配置
3. 确认API路径以 `/api` 开头

### 数据库连接失败
```bash
# 重新初始化数据库
mysql -u root -p900110 ads < sql/init-database.sql
```

---

## 📚 相关文档

| 文档 | 说明 |
|------|------|
| [README.md](./README.md) | 项目总览 |
| [CLAUDE.md](./CLAUDE.md) | 开发指南 |
| [PROGRESS.md](./PROGRESS.md) | 项目进度 |
| [metric-definition-design.md](./metric-definition-design.md) | 设计文档 |
