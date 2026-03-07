package com.gdgp.metric.util;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.regex.Pattern;

/**
 * 日期时间工具类
 * <p>
 * 提供统一的日期格式化、转换和计算功能，避免重复代码
 * </p>
 *
 * @author Claude Code
 * @since 2026-03-07
 */
public class DateUtil {

    /**
     * 标准日期格式：yyyy-MM-dd
     */
    public static final String DATE_FORMAT = "yyyy-MM-dd";

    /**
     * 标准日期时间格式：yyyy-MM-dd HH:mm:ss
     */
    public static final String DATETIME_FORMAT = "yyyy-MM-dd HH:mm:ss";

    /**
     * 紧凑日期格式：yyyyMMdd
     */
    public static final String COMPACT_DATE_FORMAT = "yyyyMMdd";

    /**
     * 日期时间格式化器（线程安全）
     */
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern(DATE_FORMAT);
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern(DATETIME_FORMAT);
    private static final DateTimeFormatter COMPACT_DATE_FORMATTER = DateTimeFormatter.ofPattern(COMPACT_DATE_FORMAT);

    private DateUtil() {
        // 工具类，禁止实例化
    }

    /**
     * 格式化日期为标准字符串
     *
     * @param date 日期
     * @return 格式化后的字符串，如果date为null返回null
     */
    public static String formatDate(LocalDate date) {
        return date != null ? date.format(DATE_FORMATTER) : null;
    }

    /**
     * 格式化日期时间为标准字符串
     *
     * @param datetime 日期时间
     * @return 格式化后的字符串，如果datetime为null返回null
     */
    public static String formatDateTime(LocalDateTime datetime) {
        return datetime != null ? datetime.format(DATETIME_FORMATTER) : null;
    }

    /**
     * 格式化日期为紧凑格式字符串
     *
     * @param date 日期
     * @return 格式化后的字符串，如果date为null返回null
     */
    public static String formatCompactDate(LocalDate date) {
        return date != null ? date.format(COMPACT_DATE_FORMATTER) : null;
    }

    /**
     * 解析日期字符串
     *
     * @param dateStr 日期字符串（格式：yyyy-MM-dd）
     * @return 解析后的日期，如果解析失败返回null
     */
    public static LocalDate parseDate(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(dateStr, DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /**
     * 解析日期时间字符串
     *
     * @param dateTimeStr 日期时间字符串（格式：yyyy-MM-dd HH:mm:ss）
     * @return 解析后的日期时间，如果解析失败返回null
     */
    public static LocalDateTime parseDateTime(String dateTimeStr) {
        if (dateTimeStr == null || dateTimeStr.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDateTime.parse(dateTimeStr, DATETIME_FORMATTER);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /**
     * 解析紧凑格式的日期字符串
     *
     * @param dateStr 日期字符串（格式：yyyyMMdd）
     * @return 解析后的日期，如果解析失败返回null
     */
    public static LocalDate parseCompactDate(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(dateStr, COMPACT_DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /**
     * 解析日期字符串（自动识别格式）
     * <p>
     * 支持的格式：
     * - yyyy-MM-dd
     * - yyyy/MM/dd
     * - yyyyMMdd
     * </p>
     *
     * @param dateStr 日期字符串
     * @return 解析后的日期，如果解析失败返回null
     */
    public static LocalDate parseDateAuto(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return null;
        }

        // 移除所有空格
        dateStr = dateStr.trim().replaceAll("\\s+", "");

        // 尝试 yyyy-MM-dd 格式
        if (dateStr.matches("\\d{4}-\\d{2}-\\d{2}")) {
            return parseDate(dateStr);
        }

        // 尝试 yyyy/MM/dd 格式
        if (dateStr.matches("\\d{4}/\\d{2}/\\d{2}")) {
            try {
                return LocalDate.parse(dateStr, DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            } catch (DateTimeParseException e) {
                // 继续尝试其他格式
            }
        }

        // 尝试 yyyyMMdd 格式
        if (dateStr.matches("\\d{8}")) {
            return parseCompactDate(dateStr);
        }

        return null;
    }

    /**
     * 获取当前日期
     *
     * @return 当前日期
     */
    public static LocalDate now() {
        return LocalDate.now();
    }

    /**
     * 获取当前日期时间
     *
     * @return 当前日期时间
     */
    public static LocalDateTime nowDateTime() {
        return LocalDateTime.now();
    }

    /**
     * 计算两个日期之间的天数差
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 天数差，如果任一参数为null返回0
     */
    public static long daysBetween(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            return 0;
        }
        return ChronoUnit.DAYS.between(startDate, endDate);
    }

    /**
     * 计算两个日期时间之间的秒数差
     *
     * @param startDateTime 开始日期时间
     * @param endDateTime   结束日期时间
     * @return 秒数差，如果任一参数为null返回0
     */
    public static long secondsBetween(LocalDateTime startDateTime, LocalDateTime endDateTime) {
        if (startDateTime == null || endDateTime == null) {
            return 0;
        }
        return ChronoUnit.SECONDS.between(startDateTime, endDateTime);
    }

    /**
     * 日期加减天数
     *
     * @param date  日期
     * @param days  天数（正数为加，负数为减）
     * @return 计算后的日期，如果date为null返回null
     */
    public static LocalDate plusDays(LocalDate date, long days) {
        return date != null ? date.plusDays(days) : null;
    }

    /**
     * 日期加减月数
     *
     * @param date   日期
     * @param months 月数（正数为加，负数为减）
     * @return 计算后的日期，如果date为null返回null
     */
    public static LocalDate plusMonths(LocalDate date, long months) {
        return date != null ? date.plusMonths(months) : null;
    }

    /**
     * 日期加减年数
     *
     * @param date  日期
     * @param years 年数（正数为加，负数为减）
     * @return 计算后的日期，如果date为null返回null
     */
    public static LocalDate plusYears(LocalDate date, long years) {
        return date != null ? date.plusYears(years) : null;
    }

    /**
     * 判断是否为有效日期格式
     *
     * @param dateStr 日期字符串
     * @return 是否为有效格式
     */
    public static boolean isValidDateFormat(String dateStr) {
        return parseDateAuto(dateStr) != null;
    }

    /**
     * 获取日期所在月份的第一天
     *
     * @param date 日期
     * @return 月份第一天，如果date为null返回null
     */
    public static LocalDate firstDayOfMonth(LocalDate date) {
        return date != null ? date.withDayOfMonth(1) : null;
    }

    /**
     * 获取日期所在月份的最后一天
     *
     * @param date 日期
     * @return 月份最后一天，如果date为null返回null
     */
    public static LocalDate lastDayOfMonth(LocalDate date) {
        return date != null ? date.withDayOfMonth(date.lengthOfMonth()) : null;
    }

    /**
     * 获取日期所在周的第一天（周一）
     *
     * @param date 日期
     * @return 周一，如果date为null返回null
     */
    public static LocalDate firstDayOfWeek(LocalDate date) {
        return date != null ? date.minusDays(date.getDayOfWeek().getValue() - 1) : null;
    }

    /**
     * 判断日期是否在指定范围内
     *
     * @param date      待判断日期
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 是否在范围内
     */
    public static boolean isBetween(LocalDate date, LocalDate startDate, LocalDate endDate) {
        if (date == null || startDate == null || endDate == null) {
            return false;
        }
        return !date.isBefore(startDate) && !date.isAfter(endDate);
    }

    /**
     * 获取日期的季度
     *
     * @param date 日期
     * @return 季度（1-4），如果date为null返回0
     */
    public static int getQuarter(LocalDate date) {
        if (date == null) {
            return 0;
        }
        int month = date.getMonthValue();
        return (month - 1) / 3 + 1;
    }
}
