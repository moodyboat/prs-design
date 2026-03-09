package com.gdgp.metric.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gdgp.metric.entity.DimFieldDef;
import com.gdgp.metric.entity.DimTableDef;
import com.gdgp.metric.entity.DataSourceConfig;
import com.gdgp.metric.service.DimFieldDefService;
import com.gdgp.metric.service.DimTableDefService;
import com.gdgp.metric.service.DataSourceConfigService;
import com.gdgp.metric.util.AesEncryptUtil;
import com.gdgp.metric.util.DataSourceUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.sql.*;
import java.util.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.LinkedList;
import java.util.Set;
import java.util.HashSet;

/**
 * 维度字段管理Controller
 */
@Api(tags = "维度字段管理")
@RestController
@RequestMapping("/v1/dimension/field")
public class DimFieldDefController {

    private static final Logger logger = LoggerFactory.getLogger(DimFieldDefController.class);

    @Autowired
    private DimFieldDefService dimFieldDefService;

    @Autowired
    private DimTableDefService dimTableDefService;

    @Autowired
    private DataSourceConfigService dataSourceConfigService;

    @Autowired(required = false)
    private JdbcTemplate jdbcTemplate;

    /**
     * 查询维度字段列表
     */
    @GetMapping("/list")
    public IPage<DimFieldDef> list(
            @RequestParam(required = false) String tableCode,
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<DimFieldDef> page = new Page<>(current, size);
        LambdaQueryWrapper<DimFieldDef> queryWrapper = new LambdaQueryWrapper<>();
        if (tableCode != null && !tableCode.isEmpty()) {
            queryWrapper.eq(DimFieldDef::getTableCode, tableCode);
        }
        // 维度字段优先显示，然后按ID排序
        queryWrapper.orderByDesc(DimFieldDef::getIsDimension)
                    .orderByAsc(DimFieldDef::getId);

        // 查询基础数据
        IPage<DimFieldDef> result = dimFieldDefService.page(page, queryWrapper);

        // 增强数据：添加枚举数量、同质维度识别等信息
        if (result.getRecords() != null && !result.getRecords().isEmpty() && tableCode != null) {
            // ⚠️ 先清空所有isTopLevel字段，确保使用动态计算的值
            result.getRecords().forEach(f -> f.setIsTopLevel(null));

            enhanceFieldData(result.getRecords(), tableCode);
        }

        return result;
    }

    /**
     * 增强字段数据：添加枚举数量、同质维度识别等信息
     */
    private void enhanceFieldData(List<DimFieldDef> fields, String tableCode) {
        // 1. 获取维度表定义
        LambdaQueryWrapper<DimTableDef> tableWrapper = new LambdaQueryWrapper<>();
        tableWrapper.eq(DimTableDef::getTableCode, tableCode);
        tableWrapper.eq(DimTableDef::getIsDeleted, 0);
        tableWrapper.last("LIMIT 1");
        DimTableDef dimTableDef = dimTableDefService.getOne(tableWrapper);

        if (dimTableDef == null) {
            return;
        }

        // 2. 获取数据源配置
        DataSourceConfig dataSourceConfig = dataSourceConfigService.getById(dimTableDef.getSourceId());
        if (dataSourceConfig == null) {
            return;
        }

        // 3. 查询每个字段的枚举数量
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        try {
            String dbUrl = "jdbc:mysql://" + dataSourceConfig.getHost() + ":" +
                          dataSourceConfig.getPort() + "/" + dataSourceConfig.getDatabaseName() +
                          "?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai";

            conn = DataSourceUtil.getConnection(
                dbUrl,
                dataSourceConfig.getUsername(),
                dataSourceConfig.getPassword()
            );

            // 查询每个字段的枚举数量
            for (DimFieldDef field : fields) {
                String countSql = String.format(
                    "SELECT COUNT(DISTINCT %s) as enum_count FROM %s",
                    field.getColumnName(),
                    dimTableDef.getTableName()
                );

                stmt = conn.createStatement();
                rs = stmt.executeQuery(countSql);

                if (rs.next()) {
                    field.setEnumCount(rs.getLong("enum_count"));
                }

                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
            }

            // 4. 识别同质维度（1:1关系）
            identifyHomogeneousDimensions(fields, tableCode, dimTableDef, conn);

            // 5. 标记末级维度（枚举数量最大的）
            markTopLevelDimensions(fields);

        } catch (Exception e) {
            logger.error("增强字段数据失败: {}", e.getMessage(), e);
        } finally {
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                logger.error("关闭数据库连接失败: {}", e.getMessage());
            }
        }
    }

    /**
     * 识别同质维度（1:1关系的字段）
     * 只判断是否满足严格的 1:1 关系，不要求字段必须标记为维度
     */
    /**
     * 识别同质维度（1:1关系的字段）
     * 使用聚类算法：所有两两满足1:1关系的字段归为一组
     */
    private void identifyHomogeneousDimensions(List<DimFieldDef> fields, String tableCode,
                                               DimTableDef dimTableDef, Connection conn)
            throws SQLException {
        String tableName = dimTableDef.getTableName();

        System.out.println("========== 开始识别同质字段，总字段数: " + fields.size() + " ==========");

        // 第一步：构建同质关系图
        Map<Long, Set<Long>> relationGraph = new HashMap<>();
        for (DimFieldDef field : fields) {
            relationGraph.put(field.getId(), new HashSet<>());
        }

        // 检查所有字段对
        for (int i = 0; i < fields.size(); i++) {
            for (int j = i + 1; j < fields.size(); j++) {
                DimFieldDef field1 = fields.get(i);
                DimFieldDef field2 = fields.get(j);

                if (field1.getEnumCount() == null || field2.getEnumCount() == null) {
                    continue;
                }

                // 检查是否为1:1关系
                String checkSql = String.format(
                    "SELECT COUNT(*) as cnt FROM (" +
                    "SELECT %s, %s FROM %s GROUP BY %s, %s" +
                    ") AS t",
                    field1.getColumnName(), field2.getColumnName(), tableName,
                    field1.getColumnName(), field2.getColumnName()
                );

                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(checkSql);

                if (rs.next()) {
                    long pairCount = rs.getLong("cnt");

                    // 严格判断：COUNT(field1) = COUNT(field2) = COUNT(配对)
                    if (field1.getEnumCount().equals(field2.getEnumCount()) &&
                        field1.getEnumCount().equals(pairCount)) {

                        // 构建无向图：两个节点互相连接
                        relationGraph.get(field1.getId()).add(field2.getId());
                        relationGraph.get(field2.getId()).add(field1.getId());

                        System.out.println("✅ 发现1:1关系: " + field1.getFieldCode() + " <-> " + field2.getFieldCode());
                    }
                }

                rs.close();
                stmt.close();
            }
        }

        // 第二步：使用连通分量算法找出所有同质字段组
        Set<Long> visited = new HashSet<>();
        int groupId = 0;

        for (DimFieldDef field : fields) {
            if (!visited.contains(field.getId())) {
                // BFS找出所有连通的字段
                Set<Long> group = new HashSet<>();
                Queue<Long> queue = new LinkedList<>();
                queue.add(field.getId());
                visited.add(field.getId());

                while (!queue.isEmpty()) {
                    Long currentId = queue.poll();
                    group.add(currentId);

                    for (Long neighborId : relationGraph.get(currentId)) {
                        if (!visited.contains(neighborId)) {
                            visited.add(neighborId);
                            queue.add(neighborId);
                        }
                    }
                }

                // 如果组内有多个字段，标记为同质组
                if (group.size() > 1) {
                    String groupKey = tableCode + "_group_" + groupId;

                    // 找出组内最优的显示字段
                    String displayField = null;
                    Long minId = Long.MAX_VALUE;

                    for (DimFieldDef f : fields) {
                        if (group.contains(f.getId())) {
                            f.setRelatedGroupKey(groupKey);

                            if (f.getId() < minId) {
                                minId = f.getId();
                            }

                            // 优先选择name字段作为显示字段
                            if (displayField == null || isNameField(f)) {
                                displayField = f.getFieldCode();
                            }
                        }
                    }

                    // 为组内所有字段设置显示字段（仅当用户未设置时）
                    for (DimFieldDef f : fields) {
                        if (group.contains(f.getId())) {
                            // ⚠️ 只在用户未设置displayFieldCode时才自动设置
                            // 如果用户已经配置了displayFieldCode，保留用户配置
                            if (f.getDisplayFieldCode() == null || f.getDisplayFieldCode().trim().isEmpty()) {
                                f.setDisplayFieldCode(displayField);
                            }
                        }
                    }

                    System.out.println("✅ 同质组 #" + groupId + " (" + group.size() + "个字段): displayField=" + displayField);
                    groupId++;
                }
            }
        }

        System.out.println("===========================================================");
    }

    /**
     * 判断哪个字段应该作为技术维度（优先选择编码类字段）
     */
    private String determineTechnicalField(DimFieldDef field1, DimFieldDef field2) {
        // 优先选择：包含 id/code/key 的字段
        if (isCodeField(field1)) return field1.getFieldCode();
        if (isCodeField(field2)) return field2.getFieldCode();

        // 其次：选择字段名较短的（通常是编码）
        return field1.getFieldCode().length() <= field2.getFieldCode().length()
               ? field1.getFieldCode() : field2.getFieldCode();
    }

    /**
     * 判断哪个字段应该作为业务维度（优先选择名称类字段）
     */
    private String determineDisplayField(DimFieldDef field1, DimFieldDef field2) {
        // 优先选择：包含 name/title/desc 的字段
        if (isNameField(field1)) return field1.getFieldCode();
        if (isNameField(field2)) return field2.getFieldCode();

        // 其次：选择有注释的字段
        if (field1.getFieldComment() != null && !field1.getFieldComment().isEmpty())
            return field1.getFieldCode();
        if (field2.getFieldComment() != null && !field2.getFieldComment().isEmpty())
            return field2.getFieldCode();

        // 默认：选择字段名较长的（通常是中文名称）
        return field1.getFieldCode().length() > field2.getFieldCode().length()
               ? field1.getFieldCode() : field2.getFieldCode();
    }

    /**
     * 判断是否为名称类字段（优先级最高）
     */
    private boolean isNameField(DimFieldDef field) {
        String code = field.getFieldCode().toLowerCase();
        return code.contains("name") || code.contains("title") || code.contains("desc");
    }

    /**
     * 判断是否为编码类字段
     */
    private boolean isCodeField(DimFieldDef field) {
        String code = field.getFieldCode().toLowerCase();
        return code.contains("id") || code.contains("code") || code.contains("key") ||
               code.contains("no") || code.contains("num");
    }

    /**
     * 判断字符串是否包含中文
     */
    private boolean containsChinese(String str) {
        return str.matches(".*[\\u4e00-\\u9fa5].*");
    }

    /**
     * 标记末级维度（枚举数量最大的）
     *
     * 规则：同一张维度表中，枚举数量最大的字段标记为末级
     */
    private void markTopLevelDimensions(List<DimFieldDef> fields) {
        System.out.println("========== [markTopLevelDimensions] 开始标记末级维度，总字段数: " + fields.size() + " ==========");

        // 先清除所有字段的末级标记
        fields.forEach(f -> f.setIsTopLevel(null));

        // 过滤掉没有枚举数量的字段
        List<DimFieldDef> fieldsWithEnumCount = fields.stream()
                .filter(f -> f.getEnumCount() != null)
                .toList();

        if (fieldsWithEnumCount.isEmpty()) {
            System.out.println("[markTopLevelDimensions] 没有字段有枚举数量");
            return;
        }

        // 找到整张表中最大的枚举数量
        Long maxCount = fieldsWithEnumCount.stream()
                .map(DimFieldDef::getEnumCount)
                .max(Long::compareTo)
                .orElse(0L);

        System.out.println("[markTopLevelDimensions] 表内最大枚举数量: " + maxCount);

        // 标记所有枚举数量等于最大值的字段为末级
        List<DimFieldDef> topLevelFields = fieldsWithEnumCount.stream()
                .filter(f -> f.getEnumCount().equals(maxCount))
                .toList();

        topLevelFields.forEach(f -> {
            f.setIsTopLevel(1);
            System.out.println("[markTopLevelDimensions] 标记为末级: " + f.getFieldCode() + " (枚举=" + f.getEnumCount() + ")");
        });

        System.out.println("[markTopLevelDimensions] 标记完成，共标记 " + topLevelFields.size() + " 个字段为末级");
        System.out.println("===========================================================");
    }

    /**
     * 查询维度字段详情
     */
    @GetMapping("/{id}")
    public DimFieldDef getById(@PathVariable Long id) {
        return dimFieldDefService.getById(id);
    }

    /**
     * 创建维度字段
     */
    @PostMapping
    public boolean create(@RequestBody DimFieldDef dimFieldDef) {
        // 校验参数
        if (dimFieldDef.getTableCode() == null || dimFieldDef.getTableCode().isEmpty()) {
            throw new RuntimeException("维度表编码不能为空");
        }
        if (dimFieldDef.getFieldCode() == null || dimFieldDef.getFieldCode().isEmpty()) {
            throw new RuntimeException("字段编码不能为空");
        }

        // 如果columnName为空，自动使用fieldCode作为默认值
        if (dimFieldDef.getColumnName() == null || dimFieldDef.getColumnName().isEmpty()) {
            dimFieldDef.setColumnName(dimFieldDef.getFieldCode());
        }

        return dimFieldDefService.save(dimFieldDef);
    }

    /**
     * 修改维度字段
     */
    @PutMapping("/{id}")
    public boolean update(@PathVariable Long id, @RequestBody DimFieldDef dimFieldDef) {
        dimFieldDef.setId(id);

        // ⚠️ 特殊处理：如果明确传递了 dimensionName（包括 null），需要强制更新
        // 因为 MyBatis-Plus 的 updateById 默认跳过 null 值
        if (dimFieldDef.getDimensionName() != null ||
            (dimFieldDef.getIsDimension() != null && dimFieldDef.getIsDimension() == 0)) {
            // 非维度字段，强制清空 dimension_name
            LambdaUpdateWrapper<DimFieldDef> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(DimFieldDef::getId, id);

            // 更新基本字段
            updateWrapper.set(DimFieldDef::getTableCode, dimFieldDef.getTableCode());
            updateWrapper.set(DimFieldDef::getFieldCode, dimFieldDef.getFieldCode());
            updateWrapper.set(DimFieldDef::getColumnName, dimFieldDef.getColumnName());
            updateWrapper.set(DimFieldDef::getFieldComment, dimFieldDef.getFieldComment());
            updateWrapper.set(DimFieldDef::getFieldType, dimFieldDef.getFieldType());
            updateWrapper.set(DimFieldDef::getIsDimension, dimFieldDef.getIsDimension());

            // 强制更新 dimensionName（包括设置为 null）
            if (dimFieldDef.getDimensionName() != null) {
                updateWrapper.set(DimFieldDef::getDimensionName, dimFieldDef.getDimensionName());
            } else if (dimFieldDef.getIsDimension() != null && dimFieldDef.getIsDimension() == 0) {
                // 非维度字段，强制清空
                updateWrapper.set(DimFieldDef::getDimensionName, null);
            }

            // 更新可选字段
            if (dimFieldDef.getDisplayFieldCode() != null) {
                updateWrapper.set(DimFieldDef::getDisplayFieldCode, dimFieldDef.getDisplayFieldCode());
            }
            if (dimFieldDef.getRelatedGroupKey() != null) {
                updateWrapper.set(DimFieldDef::getRelatedGroupKey, dimFieldDef.getRelatedGroupKey());
            }

            return dimFieldDefService.update(updateWrapper);
        }

        return dimFieldDefService.updateById(dimFieldDef);
    }

    /**
     * 删除维度字段
     */
    @DeleteMapping("/{id}")
    public boolean delete(@PathVariable Long id) {
        return dimFieldDefService.removeById(id);
    }

    /**
     * 批量保存维度字段
     */
    @PostMapping("/batch")
    public boolean batchSave(@RequestBody List<DimFieldDef> fieldList) {
        return dimFieldDefService.saveBatch(fieldList);
    }

    /**
     * 同步表字段元数据
     * 从数据库表结构同步字段信息
     */
    @ApiOperation(value = "同步表字段", notes = "从数据库表结构同步字段信息到维度字段定义表")
    @PostMapping("/sync/{tableCode}")
    public Map<String, Object> syncTableFields(@PathVariable String tableCode) {
        Map<String, Object> result = new HashMap<>();

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            logger.info("开始同步表字段元数据: {}", tableCode);

            // 1. 获取维度表定义，找到数据源和实际表名
            LambdaQueryWrapper<DimTableDef> tableWrapper = new LambdaQueryWrapper<>();
            tableWrapper.eq(DimTableDef::getTableCode, tableCode);
            tableWrapper.eq(DimTableDef::getIsDeleted, 0); // 只查询未删除的记录
            tableWrapper.last("LIMIT 1"); // 确保只返回一条记录
            DimTableDef dimTableDef = dimTableDefService.getOne(tableWrapper);

            if (dimTableDef == null) {
                throw new RuntimeException("维度表不存在: " + tableCode);
            }

            Long sourceId = dimTableDef.getSourceId();
            String actualTableName = dimTableDef.getTableName(); // 使用实际表名，而不是tableCode

            // 2. 获取数据源配置
            DataSourceConfig dataSourceConfig = dataSourceConfigService.getById(sourceId);
            if (dataSourceConfig == null) {
                throw new RuntimeException("数据源配置不存在: sourceId=" + sourceId);
            }

            // 3. 构建JDBC连接URL（getPassword()会自动解密密码）
            String dbUrl = "jdbc:mysql://" + dataSourceConfig.getHost() + ":" +
                          dataSourceConfig.getPort() + "/" + dataSourceConfig.getDatabaseName() +
                          "?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai";

            // 4. 创建数据库连接（使用维度表配置的数据源）
            conn = DataSourceUtil.getConnection(
                dbUrl,
                dataSourceConfig.getUsername(),
                dataSourceConfig.getPassword()  // 自动解密
            );

            // 5. 查询数据库表结构（从正确的数据库）
            String sql = "SELECT COLUMN_NAME, DATA_TYPE, COLUMN_COMMENT, COLUMN_KEY " +
                         "FROM INFORMATION_SCHEMA.COLUMNS " +
                         "WHERE TABLE_SCHEMA = ? AND TABLE_NAME = ? " +
                         "ORDER BY ORDINAL_POSITION";

            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, dataSourceConfig.getDatabaseName()); // 使用数据源配置的数据库名
            pstmt.setString(2, actualTableName); // 使用实际表名

            rs = pstmt.executeQuery();

            List<Map<String, Object>> columns = new ArrayList<>();
            while (rs.next()) {
                Map<String, Object> column = new HashMap<>();
                column.put("COLUMN_NAME", rs.getString("COLUMN_NAME"));
                column.put("DATA_TYPE", rs.getString("DATA_TYPE"));
                column.put("COLUMN_COMMENT", rs.getString("COLUMN_COMMENT"));
                column.put("COLUMN_KEY", rs.getString("COLUMN_KEY"));
                columns.add(column);
            }

            if (columns.isEmpty()) {
                throw new RuntimeException("表不存在: " + actualTableName);
            }

            // 6. 清理重复记录（同一个tableCode + columnName对应多条fieldCode）
            logger.info("开始检测并清理重复的字段配置...");
            Map<String, List<DimFieldDef>> columnGroups = new HashMap<>();
            for (DimFieldDef field : dimFieldDefService.list(
                new LambdaQueryWrapper<DimFieldDef>()
                    .eq(DimFieldDef::getTableCode, tableCode)
                    .eq(DimFieldDef::getIsDeleted, 0))) {
                String columnName = field.getColumnName();
                columnGroups.computeIfAbsent(columnName, k -> new ArrayList<>()).add(field);
            }

            // 删除重复记录（保留每组中ID最小的）
            int duplicateDeletedCount = 0;
            for (Map.Entry<String, List<DimFieldDef>> entry : columnGroups.entrySet()) {
                List<DimFieldDef> group = entry.getValue();
                if (group.size() > 1) {
                    // 按ID排序，保留最小的，删除其他的
                    group.sort(Comparator.comparing(DimFieldDef::getId));
                    DimFieldDef keep = group.get(0);
                    for (int i = 1; i < group.size(); i++) {
                        DimFieldDef duplicate = group.get(i);
                        logger.warn("发现重复字段配置并删除: tableCode={}, columnName={}, " +
                                   "保留fieldCode={}, 删除fieldCode={}",
                                   tableCode, entry.getKey(), keep.getFieldCode(), duplicate.getFieldCode());
                        dimFieldDefService.removeById(duplicate.getId());
                        duplicateDeletedCount++;
                    }
                }
            }

            if (duplicateDeletedCount > 0) {
                logger.info("清理重复字段配置完成: 删除了{}条重复记录", duplicateDeletedCount);
            }

            // 7. 删除已不存在的字段（只删除未逻辑删除的记录）
            List<String> existingColumnNames = columns.stream()
                    .map(col -> (String) col.get("COLUMN_NAME"))
                    .toList();

            LambdaQueryWrapper<DimFieldDef> deleteWrapper = new LambdaQueryWrapper<>();
            deleteWrapper.eq(DimFieldDef::getTableCode, tableCode);
            deleteWrapper.eq(DimFieldDef::getIsDeleted, 0); // ⚠️ 关键：只删除未逻辑删除的记录
            deleteWrapper.notIn(DimFieldDef::getColumnName, existingColumnNames);
            dimFieldDefService.remove(deleteWrapper);

            int deletedCount = (int) dimFieldDefService.count(deleteWrapper);

            // 7. 插入或更新字段
            int addedCount = 0;
            int updatedCount = 0;

            for (Map<String, Object> column : columns) {
                String columnName = (String) column.get("COLUMN_NAME");
                String dataType = (String) column.get("DATA_TYPE");
                String columnComment = (String) column.get("COLUMN_COMMENT");
                String columnKey = (String) column.get("COLUMN_KEY");

                // 查询是否已存在（可能有多条，取第一条）
                LambdaQueryWrapper<DimFieldDef> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(DimFieldDef::getTableCode, tableCode);
                queryWrapper.eq(DimFieldDef::getColumnName, columnName);
                queryWrapper.eq(DimFieldDef::getIsDeleted, 0);
                List<DimFieldDef> existingList = dimFieldDefService.list(queryWrapper);
                DimFieldDef existing = existingList.isEmpty() ? null : existingList.get(0);

                if (existing == null) {
                    // 新增字段
                    DimFieldDef fieldDef = new DimFieldDef();
                    fieldDef.setTableCode(tableCode);
                    fieldDef.setFieldCode(columnName);
                    fieldDef.setColumnName(columnName);
                    fieldDef.setFieldType(dataType);
                    fieldDef.setFieldComment(columnComment);
                    fieldDef.setIsDimension(0); // 默认不为维度
                    // ⚠️ 非维度字段不设置维度名称（只有维度字段才有维度名称）
                    // fieldDef.setDimensionName(columnComment); // 删除这行

                    dimFieldDefService.save(fieldDef);
                    addedCount++;
                } else {
                    // 更新字段（保留用户的配置）
                    existing.setColumnName(columnName);
                    existing.setFieldType(dataType);
                    // 不更新fieldComment，保留用户配置
                    // 不更新isDimension和dimensionName，保留用户配置

                    dimFieldDefService.updateById(existing);
                    updatedCount++;
                }
            }

            result.put("success", true);
            result.put("message", "同步成功");
            result.put("total", columns.size());
            result.put("added", addedCount);
            result.put("updated", updatedCount);
            result.put("deleted", deletedCount);
            result.put("duplicateDeleted", duplicateDeletedCount); // 清理的重复记录数

            logger.info("同步表字段成功: 总计={}, 新增={}, 更新={}, 删除={}, 清理重复={}",
                    columns.size(), addedCount, updatedCount, deletedCount, duplicateDeletedCount);

            // ⚠️ 关键增强：同步元数据后，计算枚举数量、识别同质字段、标记末级维度
            logger.info("开始增强字段数据（枚举数量、同质字段、末级维度）...");
            List<DimFieldDef> allFields = dimFieldDefService.list(
                new LambdaQueryWrapper<DimFieldDef>()
                    .eq(DimFieldDef::getTableCode, tableCode)
                    .eq(DimFieldDef::getIsDeleted, 0)
            );

            if (!allFields.isEmpty()) {
                // 调用增强方法：计算枚举数量、识别同质字段、标记末级维度
                enhanceFieldData(allFields, tableCode);

                // 批量更新增强后的字段数据
                for (DimFieldDef field : allFields) {
                    dimFieldDefService.updateById(field);
                }

                logger.info("字段数据增强完成: 处理了{}个字段", allFields.size());
            }

        } catch (Exception e) {
            logger.error("同步表字段失败: {}", e.getMessage(), e);
            result.put("success", false);
            result.put("message", "同步失败: " + e.getMessage());
        } finally {
            // 关闭数据库连接
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                logger.error("关闭数据库连接失败: {}", e.getMessage());
            }
        }

        return result;
    }
}
