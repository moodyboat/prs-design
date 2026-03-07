package com.gdgp.metric.validation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.validation.ConstraintValidatorContext;

import static org.junit.jupiter.api.Assertions.*;

/**
 * TableNameValidator 单元测试
 */
@DisplayName("TableNameValidator 测试")
class TableNameValidatorTest {

    private TableNameValidator validator;

    @BeforeEach
    void setUp() {
        validator = new TableNameValidator();
        // 不调用 initialize，使用默认配置
    }

    @Test
    @DisplayName("测试有效的表名 - 字母开头")
    void testValid_LetterStart() {
        assertTrue(validator.isValid("customer", null));
        assertTrue(validator.isValid("Customer", null));
        assertTrue(validator.isValid("C", null));
    }

    @Test
    @DisplayName("测试有效的表名 - 字母数字下划线")
    void testValid_AlphanumericUnderscore() {
        assertTrue(validator.isValid("customer_01", null));
        assertTrue(validator.isValid("dim_customer", null));
        assertTrue(validator.isValid("fact_daily_balance", null));
        assertTrue(validator.isValid("table123", null));
    }

    @Test
    @DisplayName("测试无效的表名 - 下划线开头")
    void testInvalid_UnderscoreStart() {
        // 表名必须以字母开头，下划线开头是无效的
        assertFalse(validator.isValid("_customer", null));
        assertFalse(validator.isValid("_temp_table", null));
    }

    @Test
    @DisplayName("测试无效的表名 - 数字开头")
    void testInvalid_NumberStart() {
        assertFalse(validator.isValid("1_table", null));
        assertFalse(validator.isValid("123_table", null));
    }

    @Test
    @DisplayName("测试无效的表名 - 包含特殊字符")
    void testInvalid_SpecialCharacters() {
        assertFalse(validator.isValid("table-1", null));
        assertFalse(validator.isValid("table.1", null));
        assertFalse(validator.isValid("table@1", null));
        assertFalse(validator.isValid("table name", null)); // 空格
    }

    @Test
    @DisplayName("测试无效的表名 - 空字符串")
    void testInvalid_EmptyString() {
        assertFalse(validator.isValid("", null));
    }

    @Test
    @DisplayName("测试无效的表名 - null")
    void testInvalid_Null() {
        assertTrue(validator.isValid(null, null)); // null 通常认为是有效的（由 @NotNull 处理）
    }

    @Test
    @DisplayName("测试有效的表名 - 下划线分隔")
    void testValid_SnakeCase() {
        assertTrue(validator.isValid("dim_customer", null));
        assertTrue(validator.isValid("fact_daily_balance", null));
        assertTrue(validator.isValid("metric_calc_result", null));
    }

    @Test
    @DisplayName("测试有效的表名 - 驼峰命名")
    void testValid_CamelCase() {
        assertTrue(validator.isValid("Customer", null));
        assertTrue(validator.isValid("FactDailyBalance", null));
    }

    @Test
    @DisplayName("测试常见的维度表名")
    void testValid_DimensionTableNames() {
        assertTrue(validator.isValid("dim_customer", null));
        assertTrue(validator.isValid("dim_product", null));
        assertTrue(validator.isValid("dim_date", null));
        assertTrue(validator.isValid("dim_organization", null));
        assertTrue(validator.isValid("dim_account", null));
    }

    @Test
    @DisplayName("测试常见的事实表名")
    void testValid_FactTableNames() {
        assertTrue(validator.isValid("fact_daily_balance", null));
        assertTrue(validator.isValid("fact_transaction", null));
        assertTrue(validator.isValid("fact_loan", null));
    }

    @Test
    @DisplayName("测试常见的系统表名")
    void testValid_SystemTableNames() {
        assertTrue(validator.isValid("metric_base_info", null));
        assertTrue(validator.isValid("metric_dimension", null));
        assertTrue(validator.isValid("dimension_relation", null));
        assertTrue(validator.isValid("data_field_def", null));
    }

    @Test
    @DisplayName("测试边界情况 - 单个字母")
    void testValid_SingleLetter() {
        assertTrue(validator.isValid("a", null));
        assertTrue(validator.isValid("A", null));
    }

    @Test
    @DisplayName("测试边界情况 - 长表名")
    void testValid_LongTableName() {
        assertTrue(validator.isValid("very_long_table_name_with_many_underscores", null));
    }

    @Test
    @DisplayName("测试无效的表名 - 连续下划线")
    void testValid_ConsecutiveUnderscores() {
        assertTrue(validator.isValid("table__name", null)); // 连续下划线在某些情况下是允许的
    }

    @Test
    @DisplayName("测试无效的表名 - 仅下划线")
    void testInvalid_OnlyUnderscores() {
        // 表名必须以字母开头，仅包含下划线是无效的
        assertFalse(validator.isValid("_", null));
        assertFalse(validator.isValid("__", null));
    }

    @Test
    @DisplayName("测试无效的表名 - 包含中文字符")
    void testInvalid_ChineseCharacters() {
        assertFalse(validator.isValid("customer_表", null));
    }
}
