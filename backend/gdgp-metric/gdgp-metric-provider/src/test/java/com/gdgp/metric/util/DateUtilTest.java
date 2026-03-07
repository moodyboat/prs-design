package com.gdgp.metric.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * DateUtil 工具类单元测试
 */
@DisplayName("DateUtil 工具类测试")
class DateUtilTest {

    @Test
    @DisplayName("测试格式化日期 - yyyy-MM-dd")
    void testFormatDate() {
        LocalDate date = LocalDate.of(2024, 3, 7);
        String result = DateUtil.formatDate(date);
        assertEquals("2024-03-07", result);
    }

    @Test
    @DisplayName("测试格式化日期时间 - yyyy-MM-dd HH:mm:ss")
    void testFormatDateTime() {
        LocalDateTime dateTime = LocalDateTime.of(2024, 3, 7, 14, 30, 45);
        String result = DateUtil.formatDateTime(dateTime);
        assertEquals("2024-03-07 14:30:45", result);
    }

    @Test
    @DisplayName("测试格式化为yyyyMMdd格式")
    void testFormatCompactDate() {
        LocalDate date = LocalDate.of(2024, 3, 7);
        String result = DateUtil.formatCompactDate(date);
        assertEquals("20240307", result);
    }

    @Test
    @DisplayName("测试解析日期字符串 - yyyy-MM-dd")
    void testParseDate() {
        String dateStr = "2024-03-07";
        LocalDate result = DateUtil.parseDate(dateStr);
        assertEquals(LocalDate.of(2024, 3, 7), result);
    }

    @Test
    @DisplayName("测试解析日期时间字符串 - yyyy-MM-dd HH:mm:ss")
    void testParseDateTime() {
        String dateTimeStr = "2024-03-07 14:30:45";
        LocalDateTime result = DateUtil.parseDateTime(dateTimeStr);
        assertEquals(LocalDateTime.of(2024, 3, 7, 14, 30, 45), result);
    }

    @Test
    @DisplayName("测试解析yyyyMMdd格式")
    void testParseCompactDate() {
        String compactDate = "20240307";
        LocalDate result = DateUtil.parseCompactDate(compactDate);
        assertEquals(LocalDate.of(2024, 3, 7), result);
    }

    @Test
    @DisplayName("测试日期加天数")
    void testPlusDays() {
        LocalDate date = LocalDate.of(2024, 3, 7);
        LocalDate result = DateUtil.plusDays(date, 5);
        assertEquals(LocalDate.of(2024, 3, 12), result);
    }

    @Test
    @DisplayName("测试日期减天数")
    void testMinusDays() {
        LocalDate date = LocalDate.of(2024, 3, 7);
        LocalDate result = DateUtil.plusDays(date, -3);
        assertEquals(LocalDate.of(2024, 3, 4), result);
    }

    @Test
    @DisplayName("测试日期加月数")
    void testPlusMonths() {
        LocalDate date = LocalDate.of(2024, 3, 7);
        LocalDate result = DateUtil.plusMonths(date, 2);
        assertEquals(LocalDate.of(2024, 5, 7), result);
    }

    @Test
    @DisplayName("测试日期减月数")
    void testMinusMonths() {
        LocalDate date = LocalDate.of(2024, 3, 7);
        LocalDate result = DateUtil.plusMonths(date, -1);
        assertEquals(LocalDate.of(2024, 2, 7), result);
    }

    @Test
    @DisplayName("测试获取月份第一天")
    void testFirstDayOfMonth() {
        LocalDate date = LocalDate.of(2024, 3, 15);
        LocalDate result = DateUtil.firstDayOfMonth(date);
        assertEquals(LocalDate.of(2024, 3, 1), result);
    }

    @Test
    @DisplayName("测试获取月份最后一天")
    void testLastDayOfMonth() {
        LocalDate date = LocalDate.of(2024, 3, 15);
        LocalDate result = DateUtil.lastDayOfMonth(date);
        assertEquals(LocalDate.of(2024, 3, 31), result);
    }

    @Test
    @DisplayName("测试判断日期是否在范围内")
    void testIsBetween() {
        LocalDate date = LocalDate.of(2024, 3, 15);
        LocalDate startDate = LocalDate.of(2024, 3, 1);
        LocalDate endDate = LocalDate.of(2024, 3, 31);

        assertTrue(DateUtil.isBetween(date, startDate, endDate));
        assertFalse(DateUtil.isBetween(startDate.minusDays(1), startDate, endDate));
        assertFalse(DateUtil.isBetween(endDate.plusDays(1), startDate, endDate));
    }

    @Test
    @DisplayName("测试计算日期差")
    void testDaysBetween() {
        LocalDate date1 = LocalDate.of(2024, 3, 1);
        LocalDate date2 = LocalDate.of(2024, 3, 10);
        long result = DateUtil.daysBetween(date1, date2);
        assertEquals(9, result);
    }

    @Test
    @DisplayName("测试获取当前日期")
    void testNow() {
        LocalDate result = DateUtil.now();
        assertNotNull(result);
        assertEquals(LocalDate.now(), result);
    }

    @Test
    @DisplayName("测试获取当前日期时间")
    void testNowDateTime() {
        LocalDateTime result = DateUtil.nowDateTime();
        assertNotNull(result);
        // 精确到秒级比较
        LocalDateTime now = LocalDateTime.now();
        assertTrue(Math.abs(result.getSecond() - now.getSecond()) <= 1);
    }

    @Test
    @DisplayName("测试解析异常格式")
    void testParseInvalidFormat() {
        String invalidDate = "2024/03/07";
        // DateUtil.parseDate() 不会抛异常，而是返回 null
        LocalDate result = DateUtil.parseDate(invalidDate);
        assertNull(result);
    }

    @Test
    @DisplayName("测试闰年2月最后一天")
    void testLeapYearFebruary() {
        LocalDate leapYear = LocalDate.of(2024, 2, 15);
        LocalDate lastDay = DateUtil.lastDayOfMonth(leapYear);
        assertEquals(LocalDate.of(2024, 2, 29), lastDay);

        LocalDate nonLeapYear = LocalDate.of(2023, 2, 15);
        LocalDate lastDay2 = DateUtil.lastDayOfMonth(nonLeapYear);
        assertEquals(LocalDate.of(2023, 2, 28), lastDay2);
    }

    @Test
    @DisplayName("测试自动识别日期格式")
    void testParseDateAuto() {
        // yyyy-MM-dd 格式
        LocalDate result1 = DateUtil.parseDateAuto("2024-03-07");
        assertEquals(LocalDate.of(2024, 3, 7), result1);

        // yyyy/MM/dd 格式
        LocalDate result2 = DateUtil.parseDateAuto("2024/03/07");
        assertEquals(LocalDate.of(2024, 3, 7), result2);

        // yyyyMMdd 格式
        LocalDate result3 = DateUtil.parseDateAuto("20240307");
        assertEquals(LocalDate.of(2024, 3, 7), result3);

        // 无效格式
        LocalDate result4 = DateUtil.parseDateAuto("invalid");
        assertNull(result4);
    }

    @Test
    @DisplayName("测试判断是否为有效日期格式")
    void testIsValidDateFormat() {
        assertTrue(DateUtil.isValidDateFormat("2024-03-07"));
        assertTrue(DateUtil.isValidDateFormat("2024/03/07"));
        assertTrue(DateUtil.isValidDateFormat("20240307"));
        assertFalse(DateUtil.isValidDateFormat("invalid"));
        assertFalse(DateUtil.isValidDateFormat("2024-13-01")); // 无效月份
    }

    @Test
    @DisplayName("测试获取日期所在季度")
    void testGetQuarter() {
        LocalDate q1 = LocalDate.of(2024, 1, 15);
        assertEquals(1, DateUtil.getQuarter(q1));

        LocalDate q2 = LocalDate.of(2024, 5, 15);
        assertEquals(2, DateUtil.getQuarter(q2));

        LocalDate q3 = LocalDate.of(2024, 8, 15);
        assertEquals(3, DateUtil.getQuarter(q3));

        LocalDate q4 = LocalDate.of(2024, 11, 15);
        assertEquals(4, DateUtil.getQuarter(q4));
    }

    @Test
    @DisplayName("测试获取日期所在周的第一天")
    void testFirstDayOfWeek() {
        // 2024-03-07 是周四
        LocalDate date = LocalDate.of(2024, 3, 7);
        LocalDate firstDay = DateUtil.firstDayOfWeek(date);
        // 周一是 2024-03-04
        assertEquals(LocalDate.of(2024, 3, 4), firstDay);
    }

    @Test
    @DisplayName("测试计算两个日期时间的秒数差")
    void testSecondsBetween() {
        LocalDateTime dt1 = LocalDateTime.of(2024, 3, 7, 10, 0, 0);
        LocalDateTime dt2 = LocalDateTime.of(2024, 3, 7, 10, 1, 30); // 90秒后
        long result = DateUtil.secondsBetween(dt1, dt2);
        assertEquals(90, result);
    }

    @Test
    @DisplayName("测试日期加减年数")
    void testPlusYears() {
        LocalDate date = LocalDate.of(2024, 3, 7);
        LocalDate result = DateUtil.plusYears(date, 2);
        assertEquals(LocalDate.of(2026, 3, 7), result);

        LocalDate result2 = DateUtil.plusYears(date, -1);
        assertEquals(LocalDate.of(2023, 3, 7), result2);
    }

    @Test
    @DisplayName("测试格式化null值")
    void testFormatNull() {
        String result1 = DateUtil.formatDate(null);
        assertNull(result1);

        String result2 = DateUtil.formatDateTime(null);
        assertNull(result2);
    }

    @Test
    @DisplayName("测试解析null或空字符串")
    void testParseNullOrBlank() {
        LocalDate result1 = DateUtil.parseDate(null);
        assertNull(result1);

        LocalDate result2 = DateUtil.parseDate("");
        assertNull(result2);

        LocalDate result3 = DateUtil.parseDate("   ");
        assertNull(result3);
    }
}
