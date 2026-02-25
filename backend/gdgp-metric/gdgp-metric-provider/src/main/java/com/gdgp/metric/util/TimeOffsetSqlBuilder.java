package com.gdgp.metric.util;

/**
 * 时间偏移SQL生成工具类
 * 用于生成各种时间偏移类型的SQL表达式
 */
public class TimeOffsetSqlBuilder {

    /**
     * 根据时间偏移类型生成SQL表达式
     *
     * @param timeShiftType 时间偏移类型
     * @param etlDateParam ETL日期参数名（例如：#{etlDate} 或 '2026-02-18'）
     * @return SQL表达式
     */
    public static String buildTimeOffsetSql(String timeShiftType, String etlDateParam) {
        if (timeShiftType == null || timeShiftType.isEmpty()) {
            timeShiftType = "CURRENT_MONTH";
        }

        switch (timeShiftType) {
            case "CURRENT_MONTH":
                // 当月：使用当前ETL日期
                return etlDateParam;

            case "LAST_MONTH":
            case "PREVIOUS_MONTH":
            case "MONTH_1_AGO":
                // 上月/1个月前：ETL日期往前推1个月
                return "DATE_ADD(" + etlDateParam + ", INTERVAL -1 MONTH)";

            case "MONTH_3_AGO":
                // 3个月前：ETL日期往前推3个月
                return "DATE_ADD(" + etlDateParam + ", INTERVAL -3 MONTH)";

            case "MONTH_12_AGO":
            case "SAME_MONTH_LAST_YEAR":
                // 12个月前（同比）：ETL日期往前推12个月
                return "DATE_ADD(" + etlDateParam + ", INTERVAL -12 MONTH)";

            case "LAST_MONTH_END":
                // 上月末：上月的最后一天
                return "LAST_DAY(DATE_ADD(" + etlDateParam + ", INTERVAL -1 MONTH))";

            case "LAST_YEAR_END":
                // 上年末：去年的最后一天
                return "DATE_FORMAT(DATE_ADD(" + etlDateParam + ", INTERVAL -1 YEAR), '%Y-12-31')";

            case "YEAR_START":
                // 年初：当前年的第一天
                return "DATE_FORMAT(" + etlDateParam + ", '%Y-01-01')";

            case "YEAR_END":
                // 年末：当前年的最后一天
                return "DATE_FORMAT(" + etlDateParam + ", '%Y-12-31')";

            default:
                // 默认当月
                return etlDateParam;
        }
    }

    /**
     * 生成时间偏移的WHERE条件SQL
     *
     * @param timeShiftType 时间偏移类型
     * @param etlDateParam ETL日期参数名
     * @param dateColumnName 日期列名
     * @return WHERE条件SQL
     */
    public static String buildTimeOffsetWhereClause(String timeShiftType, String etlDateParam, String dateColumnName) {
        String dateExpression = buildTimeOffsetSql(timeShiftType, etlDateParam);
        return dateColumnName + " = " + dateExpression;
    }

    /**
     * 获取时间偏移类型的显示名称
     *
     * @param timeShiftType 时间偏移类型
     * @return 显示名称
     */
    public static String getTimeShiftDisplayName(String timeShiftType) {
        if (timeShiftType == null || timeShiftType.isEmpty()) {
            return "当月";
        }

        switch (timeShiftType) {
            case "CURRENT_MONTH":
                return "当月";
            case "LAST_MONTH":
            case "PREVIOUS_MONTH":
            case "MONTH_1_AGO":
                return "上月";
            case "MONTH_3_AGO":
                return "3个月前";
            case "MONTH_12_AGO":
            case "SAME_MONTH_LAST_YEAR":
                return "12个月前（同比）";
            case "LAST_MONTH_END":
                return "上月末";
            case "LAST_YEAR_END":
                return "上年末";
            case "YEAR_START":
                return "年初";
            case "YEAR_END":
                return "年末";
            default:
                return "当月";
        }
    }

    /**
     * 验证时间偏移类型是否有效
     *
     * @param timeShiftType 时间偏移类型
     * @return 是否有效
     */
    public static boolean isValidTimeShiftType(String timeShiftType) {
        if (timeShiftType == null || timeShiftType.isEmpty()) {
            return true; // 默认值
        }

        return timeShiftType.equals("CURRENT_MONTH") ||
               timeShiftType.equals("LAST_MONTH") ||
               timeShiftType.equals("PREVIOUS_MONTH") ||
               timeShiftType.equals("LAST_MONTH_END") ||
               timeShiftType.equals("LAST_YEAR_END") ||
               timeShiftType.equals("MONTH_1_AGO") ||
               timeShiftType.equals("MONTH_3_AGO") ||
               timeShiftType.equals("MONTH_12_AGO") ||
               timeShiftType.equals("SAME_MONTH_LAST_YEAR") ||
               timeShiftType.equals("YEAR_START") ||
               timeShiftType.equals("YEAR_END");
    }
}
