package com.gdgp.metric.util;

import org.springframework.jdbc.core.JdbcTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 币种折算SQL生成工具类
 * 用于生成币种折算的SQL表达式和JOIN语句
 */
public class CurrencyConversionSqlBuilder {

    /**
     * 生成币种折算的CASE WHEN表达式
     *
     * @param currencyColumnName 币种列名
     * @param valueColumnName 值列名
     * @param targetCurrency 目标币种
     * @param exchangeRateAlias 汇率表别名
     * @return CASE WHEN表达式
     */
    public static String buildCurrencyConversionCaseWhen(
            String currencyColumnName,
            String valueColumnName,
            String targetCurrency,
            String exchangeRateAlias) {

        if (targetCurrency == null || targetCurrency.isEmpty()) {
            // 不需要折算
            return valueColumnName;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("CASE\n");

        // 目标币种本身不需要折算
        sb.append("            WHEN ").append(currencyColumnName).append(" = '").append(targetCurrency).append("'")
          .append(" THEN ").append(valueColumnName).append("\n");

        // 其他币种需要折算
        sb.append("            ELSE ").append(valueColumnName).append(" / ").append(exchangeRateAlias).append(".exchange_rate\n");
        sb.append("        END");

        return sb.toString();
    }

    /**
     * 生成汇率表JOIN语句
     *
     * @param exchangeRateAlias 汇率表别名
     * @param sourceCurrencyColumn 源币种列名（完整引用，如：BASE_DATA.currency_code）
     * @param targetCurrency 目标币种
     * @param rateDateExpression 汇率日期SQL表达式
     * @return LEFT JOIN语句
     */
    public static String buildExchangeRateJoin(
            String exchangeRateAlias,
            String sourceCurrencyColumn,
            String targetCurrency,
            String rateDateExpression) {

        if (targetCurrency == null || targetCurrency.isEmpty()) {
            return ""; // 不需要JOIN
        }

        StringBuilder sb = new StringBuilder();
        sb.append("  LEFT JOIN (\n");
        sb.append("    /* 获取汇率 */\n");
        sb.append("    SELECT\n");
        sb.append("      source_currency,\n");
        sb.append("      exchange_rate\n");
        sb.append("    FROM exchange_rate_config\n");
        sb.append("    WHERE rate_date = ").append(rateDateExpression).append("\n");
        sb.append("      AND target_currency = '").append(targetCurrency).append("'\n");
        sb.append("      AND is_active = 1\n");
        sb.append("      AND is_deleted = 0\n");
        sb.append("  ) ").append(exchangeRateAlias).append(" ON ").append(exchangeRateAlias).append(".source_currency = ")
          .append(sourceCurrencyColumn);

        return sb.toString();
    }

    /**
     * 获取支持的币种列表
     *
     * @param jdbcTemplate JdbcTemplate
     * @return 币种列表
     */
    public static List<String> getSupportedCurrencies(JdbcTemplate jdbcTemplate) {
        String sql = "SELECT DISTINCT source_currency FROM exchange_rate_config WHERE is_active = 1 AND is_deleted = 0";
        return jdbcTemplate.queryForList(sql, String.class);
    }

    /**
     * 获取可用目标币种列表
     *
     * @param jdbcTemplate JdbcTemplate
     * @return 目标币种列表
     */
    public static List<String> getAvailableTargetCurrencies(JdbcTemplate jdbcTemplate) {
        String sql = "SELECT DISTINCT target_currency FROM exchange_rate_config WHERE is_active = 1 AND is_deleted = 0";
        return jdbcTemplate.queryForList(sql, String.class);
    }

    /**
     * 检查汇率是否存在
     *
     * @param jdbcTemplate JdbcTemplate
     * @param sourceCurrency 源币种
     * @param targetCurrency 目标币种
     * @param rateDate 汇率日期
     * @return 是否存在
     */
    public static boolean hasExchangeRate(JdbcTemplate jdbcTemplate, String sourceCurrency, String targetCurrency, String rateDate) {
        String sql = "SELECT COUNT(*) FROM exchange_rate_config " +
                     "WHERE source_currency = ? AND target_currency = ? AND rate_date = ? " +
                     "AND is_active = 1 AND is_deleted = 0";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, sourceCurrency, targetCurrency, rateDate);
        return count != null && count > 0;
    }

    /**
     * 生成完整的币种折算SQL片段（包含JOIN和CASE WHEN）
     *
     * @param baseTableAlias 基础表别名
     * @param currencyColumnName 币种列名
     * @param valueColumnName 值列名
     * @param targetCurrency 目标币种
     * @param rateDateExpression 汇率日期SQL表达式
     * @param resultAlias 结果列别名
     * @return 包含JOIN和CASE WHEN的完整SQL片段
     */
    public static Map<String, String> buildCompleteCurrencyConversionSql(
            String baseTableAlias,
            String currencyColumnName,
            String valueColumnName,
            String targetCurrency,
            String rateDateExpression,
            String resultAlias) {

        Map<String, String> result = new HashMap<>();

        if (targetCurrency == null || targetCurrency.isEmpty()) {
            // 不需要折算
            result.put("join", "");
            result.put("select", valueColumnName + " AS " + resultAlias);
            return result;
        }

        // 生成JOIN语句
        String exchangeRateAlias = baseTableAlias + "_er";
        String join = buildExchangeRateJoin(
                exchangeRateAlias,
                baseTableAlias + "." + currencyColumnName,
                targetCurrency,
                rateDateExpression
        );

        // 生成CASE WHEN表达式
        String caseWhen = buildCurrencyConversionCaseWhen(
                baseTableAlias + "." + currencyColumnName,
                baseTableAlias + "." + valueColumnName,
                targetCurrency,
                exchangeRateAlias
        );

        result.put("join", join);
        result.put("select", caseWhen + " AS " + resultAlias);
        result.put("exchangeRateAlias", exchangeRateAlias);

        return result;
    }
}
