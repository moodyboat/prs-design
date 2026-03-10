# 🚀 快速环境配置指南

## 1. 后端配置（5分钟）

### 步骤1: 复制环境变量模板

```bash
cd backend/gdgp-metric/gdgp-metric-provider
cp .env.template .env.local
```

### 步骤2: 修改.env.local文件

```bash
# 编辑配置（填写数据库密码等）
vi .env.local
```

**必须修改的配置**:
```bash
DB_PASSWORD=your_actual_password  # ⚠️ 改为你的MySQL密码
NEO4J_PASSWORD=your_actual_password  # ⚠️ 改为你的Neo4j密码
```

### 步骤3: 启动后端

```bash
mvn spring-boot:run
```

---

## 2. 前端配置（2分钟）

### 步骤1: 复制环境变量模板

```bash
cd frontend/metric-app
cp .env.example .env.local
```

### 步骤2: 修改.env.local文件（如果需要）

```bash
# 默认配置已足够，如需修改API地址：
vi .env.local
```

### 步骤3: 启动前端

```bash
npm run dev
```

---

## 3. 验证配置

### 测试后端
```bash
curl http://localhost:21050/v1/dimension/table/list
```

预期返回JSON数据。

### 测试前端
```bash
open http://localhost:5173
```

浏览器应该打开指标定义系统。

---

## 4. 常见问题

### Q: 数据库连接失败？
**A**: 检查.env.local中的DB_PASSWORD是否正确。

### Q: 前端无法访问后端API？
**A**: 确认后端已启动在21050端口。

### Q: 如何切换到生产环境？
**A**: 设置环境变量 `export SPRING_PROFILES_ACTIVE=prod`

---

## 5. 需要帮助？

查看完整文档: [docs/运维/环境配置指南.md](docs/运维/环境配置指南.md)

---

**预计总耗时**: 7-10分钟 ✅
