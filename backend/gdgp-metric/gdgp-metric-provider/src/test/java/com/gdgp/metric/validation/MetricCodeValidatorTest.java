package com.gdgp.metric.validation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.validation.ConstraintValidatorContext;

import static org.junit.jupiter.api.Assertions.*;

/**
 * MetricCodeValidator 单元测试
 */
@DisplayName("MetricCodeValidator 测试")
class MetricCodeValidatorTest {

    private MetricCodeValidator validator;

    @BeforeEach
    void setUp() {
        validator = new MetricCodeValidator();
        // 不调用 initialize，使用默认配置
    }

    @Test
    @DisplayName("测试有效的指标代码 - 简单字母开头")
    void testValid_SimpleLetterStart() {
        assertTrue(validator.isValid("METRIC_1", null));
        assertTrue(validator.isValid("M_1", null));
    }

    @Test
    @DisplayName("测试有效的指标代码 - 字母数字下划线")
    void testValid_AlphanumericUnderscore() {
        assertTrue(validator.isValid("METRIC_001", null));
        assertTrue(validator.isValid("M_1_2_3", null));
        assertTrue(validator.isValid("ABC123", null));
        assertTrue(validator.isValid("A1B2C3", null));
    }

    @Test
    @DisplayName("测试有效的指标代码 - 仅字母")
    void testValid_OnlyLetters() {
        assertTrue(validator.isValid("METRIC", null));
        assertTrue(validator.isValid("M", null));
    }

    @Test
    @DisplayName("测试有效的指标代码 - 大写小写混合")
    void testValid_MixedCase() {
        assertTrue(validator.isValid("Metric_1", null));
        assertTrue(validator.isValid("mEtRiC", null));
    }

    @Test
    @DisplayName("测试无效的指标代码 - 数字开头")
    void testInvalid_NumberStart() {
        assertFalse(validator.isValid("1_METRIC", null));
        assertFalse(validator.isValid("123", null));
    }

    @Test
    @DisplayName("测试无效的指标代码 - 下划线开头")
    void testInvalid_UnderscoreStart() {
        assertFalse(validator.isValid("_METRIC", null));
        assertFalse(validator.isValid("_", null));
    }

    @Test
    @DisplayName("测试无效的指标代码 - 包含特殊字符")
    void testInvalid_SpecialCharacters() {
        assertFalse(validator.isValid("METRIC-1", null));
        assertFalse(validator.isValid("METRIC.1", null));
        assertFalse(validator.isValid("METRIC@1", null));
        assertFalse(validator.isValid("METRIC 1", null)); // 空格
    }

    @Test
    @DisplayName("测试无效的指标代码 - 空字符串")
    void testInvalid_EmptyString() {
        assertFalse(validator.isValid("", null));
    }

    @Test
    @DisplayName("测试无效的指标代码 - null")
    void testInvalid_Null() {
        assertTrue(validator.isValid(null, null)); // null 通常认为是有效的（由 @NotNull 处理）
    }

    @Test
    @DisplayName("测试无效的指标代码 - 仅数字")
    void testInvalid_OnlyNumbers() {
        assertFalse(validator.isValid("123456", null));
    }

    @Test
    @DisplayName("测试有效的指标代码 - 长字符串")
    void testValid_LongString() {
        assertTrue(validator.isValid("METRIC_001_VERY_LONG_NAME_WITH_MANY_UNDERSCORES", null));
    }

    @Test
    @DisplayName("测试无效的指标代码 - 包含中文字符")
    void testInvalid_ChineseCharacters() {
        assertFalse(validator.isValid("METRIC_指标", null));
    }

    @Test
    @DisplayName("测试边界情况 - 单个字母")
    void testValid_SingleLetter() {
        assertTrue(validator.isValid("M", null));
        assertTrue(validator.isValid("a", null));
    }

    @Test
    @DisplayName("测试边界情况 - 字母后跟下划线")
    void testValid_LetterUnderscore() {
        assertTrue(validator.isValid("M_", null));
        assertTrue(validator.isValid("METRIC_", null));
    }

    @Test
    @DisplayName("测试常见指标代码格式")
    void testValid_CommonFormats() {
        assertTrue(validator.isValid("M_DAILY_BALANCE", null));
        assertTrue(validator.isValid("M_LOAN_AMOUNT", null));
        assertTrue(validator.isValid("M_CUSTOMER_COUNT", null));
        assertTrue(validator.isValid("METRIC_1", null));
        assertTrue(validator.isValid("LOAN_BALANCE", null));
    }
}
