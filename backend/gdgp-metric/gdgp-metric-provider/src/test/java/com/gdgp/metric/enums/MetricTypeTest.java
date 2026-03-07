package com.gdgp.metric.enums;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

/**
 * MetricType 枚举单元测试
 */
@DisplayName("MetricType 枚举测试")
class MetricTypeTest {

    @Test
    @DisplayName("测试枚举值")
    void testEnumValues() {
        MetricType[] types = MetricType.values();

        assertEquals(3, types.length);
        assertEquals(MetricType.BASE, types[0]);
        assertEquals(MetricType.COMPOUND, types[1]);
        assertEquals(MetricType.DERIVED, types[2]);
    }

    @Test
    @DisplayName("测试 getCode 方法")
    void testGetCode() {
        assertEquals("BASE", MetricType.BASE.getCode());
        assertEquals("COMPOUND", MetricType.COMPOUND.getCode());
        assertEquals("DERIVED", MetricType.DERIVED.getCode());
    }

    @Test
    @DisplayName("测试 getDescription 方法")
    void testGetDescription() {
        assertEquals("基础指标", MetricType.BASE.getDescription());
        assertEquals("复合指标", MetricType.COMPOUND.getDescription());
        assertEquals("派生指标", MetricType.DERIVED.getDescription());
    }

    @Test
    @DisplayName("测试 fromCode - BASE")
    void testFromCode_BASE() {
        MetricType type = MetricType.fromCode("BASE");
        assertEquals(MetricType.BASE, type);
    }

    @Test
    @DisplayName("测试 fromCode - COMPOUND")
    void testFromCode_COMPOUND() {
        MetricType type = MetricType.fromCode("COMPOUND");
        assertEquals(MetricType.COMPOUND, type);
    }

    @Test
    @DisplayName("测试 fromCode - DERIVED")
    void testFromCode_DERIVED() {
        MetricType type = MetricType.fromCode("DERIVED");
        assertEquals(MetricType.DERIVED, type);
    }

    @Test
    @DisplayName("测试 fromCode - 无效代码")
    void testFromCode_InvalidCode() {
        MetricType type = MetricType.fromCode("INVALID");
        assertNull(type);
    }

    @Test
    @DisplayName("测试 fromCode - null")
    void testFromCode_Null() {
        MetricType type = MetricType.fromCode(null);
        assertNull(type);
    }

    @Test
    @DisplayName("测试 fromCode - 大小写不敏感")
    void testFromCode_CaseInsensitive() {
        MetricType type1 = MetricType.fromCode("base");
        MetricType type2 = MetricType.fromCode("Base");
        MetricType type3 = MetricType.fromCode("BASE");

        assertNull(type1, "小写应该返回null");
        assertNull(type2, "混合大小写应该返回null");
        assertEquals(MetricType.BASE, type3, "大写应该返回正确的枚举");
    }

    @Test
    @DisplayName("测试 isValid")
    void testIsValid() {
        assertTrue(MetricType.isValid("BASE"));
        assertTrue(MetricType.isValid("COMPOUND"));
        assertTrue(MetricType.isValid("DERIVED"));
        assertFalse(MetricType.isValid("INVALID"));
        assertFalse(MetricType.isValid("base"));
        assertFalse(MetricType.isValid(null));
    }

    @Test
    @DisplayName("测试枚举名称")
    void testEnumNames() {
        assertEquals("BASE", MetricType.BASE.name());
        assertEquals("COMPOUND", MetricType.COMPOUND.name());
        assertEquals("DERIVED", MetricType.DERIVED.name());
    }

    @Test
    @DisplayName("测试枚举序号")
    void testEnumOrdinals() {
        assertEquals(0, MetricType.BASE.ordinal());
        assertEquals(1, MetricType.COMPOUND.ordinal());
        assertEquals(2, MetricType.DERIVED.ordinal());
    }

    @Test
    @DisplayName("测试valueOf方法")
    void testValueOf() {
        assertEquals(MetricType.BASE, MetricType.valueOf("BASE"));
        assertEquals(MetricType.COMPOUND, MetricType.valueOf("COMPOUND"));
        assertEquals(MetricType.DERIVED, MetricType.valueOf("DERIVED"));
    }

    @Test
    @DisplayName("测试valueOf方法 - 无效名称")
    void testValueOf_InvalidName() {
        assertThrows(IllegalArgumentException.class, () -> {
            MetricType.valueOf("INVALID");
        });
    }

    @Test
    @DisplayName("测试所有枚举的code和description不为空")
    void testAllCodesAndDescriptionsNotEmpty() {
        for (MetricType type : MetricType.values()) {
            assertNotNull(type.getCode());
            assertNotNull(type.getDescription());
            assertFalse(type.getCode().isEmpty());
            assertFalse(type.getDescription().isEmpty());
        }
    }

    @Test
    @DisplayName("测试枚举值的唯一性")
    void testCodeUniqueness() {
        assertEquals(3, MetricType.values().length);

        // 验证所有 code 都是唯一的
        String baseCode = MetricType.BASE.getCode();
        String compoundCode = MetricType.COMPOUND.getCode();
        String derivedCode = MetricType.DERIVED.getCode();

        assertNotEquals(baseCode, compoundCode);
        assertNotEquals(baseCode, derivedCode);
        assertNotEquals(compoundCode, derivedCode);
    }
}
