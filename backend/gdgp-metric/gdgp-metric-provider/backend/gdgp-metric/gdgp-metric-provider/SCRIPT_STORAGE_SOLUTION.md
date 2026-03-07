# L1+脚本物理存储解决方案

## 目标
将所有层级（L0/L1/L2...）的指标SQL统一存储到 `metric_script` 表

## 实现方案

### 方案A：自动生成并存储（推荐）⭐

**实现步骤**：

1. **添加脚本生成API**
   ```java
   @PostMapping("/generate-and-save/{metricCode}")
   public boolean generateAndSaveScript(@PathVariable String metricCode) {
       // 1. 生成SQL
       String sql = metricBaseInfoService.generateMetricSql(metricCode);
       
       // 2. 检查是否已存在
       MetricScript existing = metricScriptService.getByMetricCode(metricCode);
       if (existing != null) {
           // 更新SQL内容
           existing.setScriptContent(sql);
           return metricScriptService.updateById(existing);
       } else {
           // 创建新记录
           MetricScript script = new MetricScript();
           script.setScriptCode("SCRIPT_" + metricCode + "_" + System.currentTimeMillis());
           script.setScriptName("指标-" + metricInfo.getMetricName());
           script.setMetricCode(metricCode);
           script.setMetricLevel(metricInfo.getMetricLevel());
           script.setScriptContent(sql);
           return metricScriptService.save(script);
       }
   }
   ```

2. **批量生成所有指标脚本**
   ```java
   @PostMapping("/generate-all-metrics")
   public Map<String, Object> generateAllMetricScripts() {
       List<MetricBaseInfo> allMetrics = metricBaseInfoService.list();
       int success = 0;
       int failed = 0;
       
       for (MetricBaseInfo metric : allMetrics) {
           try {
               generateAndSaveScript(metric.getMetricCode());
               success++;
           } catch (Exception e) {
               failed++;
               log.error("生成脚本失败: {}", metric.getMetricCode(), e);
           }
       }
       
       return Map.of(
           "total", allMetrics.size(),
           "success", success,
           "failed", failed
       );
   }
   ```

3. **修改脚本列表查询**
   ```java
   @GetMapping("/list")
   public IPage<MetricScript> list(
           @RequestParam(defaultValue = "1") Integer current,
           @RequestParam(defaultValue = "10") Integer size,
           @RequestParam(required = false) String scriptCode,
           @RequestParam(required = false) String scriptName,
           @RequestParam(required = false) Integer metricLevel) {
       
       // 如果查询L1+，先尝试生成脚本
       if (metricLevel != null && metricLevel > 0) {
           // 查询该层级的所有指标
           List<MetricBaseInfo> metrics = 
               metricBaseInfoService.list(new QueryWrapper<MetricBaseInfo>()
                   .eq("metricLevel", metricLevel)
                   .eq("isActive", 1));
           
           // 为没有脚本的指标生成脚本
           for (MetricBaseInfo metric : metrics) {
               long count = metricScriptService.count(
                   new QueryWrapper<MetricScript>()
                       .eq("metricCode", metric.getMetricCode())
               );
               
               if (count == 0) {
                   generateAndSaveScript(metric.getMetricCode());
               }
           }
       }
       
       // 正常查询
       // ... existing query logic
   }
   ```

### 方案B：脚本生成时机

**触发脚本生成的时机**：

1. **指标保存时自动生成**
   ```java
   @PostMapping
   public boolean save(@RequestBody MetricBaseInfo metric) {
       boolean saved = metricBaseInfoService.save(metric);
       
       if (saved && metric.getMetricLevel() > 0) {
           // 为L1+指标自动生成脚本
           generateAndSaveScript(metric.getMetricCode());
       }
       
       return saved;
   }
   ```

2. **批量刷新按钮**
   - 在脚本列表页面添加"重新生成脚本"按钮
   - 点击后扫描所有指标，为没有脚本的指标生成脚本

3. **调度时生成**
   - 在ETL调度开始前，确保所有指标都有对应脚本
   - 如缺失则自动生成

### 数据结构

**metric_script 表字段**：
- `id`: 主键
- `script_code`: 脚本编码（唯一）
- `script_name`: 脚本名称
- `metric_code`: 关联指标编码
- `metric_level`: 指标层级（0=L0, 1=L1...）
- `script_content`: SQL脚本内容
- `script_type`: 脚本类型（AUTO=自动生成, MANUAL=手动编写）
- `is_active`: 是否启用
- `created_time`: 创建时间
- `updated_time`: 更新时间

## 执行计划

### 阶段1：API开发（30分钟）
- [x] 验证L1 SQL生成正确性
- [ ] 实现脚本生成并保存API
- [ ] 实现批量生成API
- [ ] 修改脚本列表查询逻辑

### 阶段2：前端集成（20分钟）
- [ ] 脚本列表显示L0/L1/L2...
- [ ] 添加"重新生成脚本"按钮
- [ ] 优化查询性能

### 阶段3：测试验证（10分钟）
- [ ] L0脚本正常
- [ ] L1脚本正常
- [ ] 跨层级依赖正常

## 预期效果

**执行前**：
- 查询L1脚本：0条
- metric_script表：只有L0指标

**执行后**：
- 查询L1脚本：16条（所有L1指标）
- metric_script表：包含L0/L1/L2...所有指标
- 统一管理，统一执行

