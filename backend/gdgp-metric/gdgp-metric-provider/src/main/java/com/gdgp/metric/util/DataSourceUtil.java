package com.gdgp.metric.util;

import java.sql.*;

/**
 * 数据源工具类
 */
public class DataSourceUtil {

    /**
     * 获取数据库连接
     * @param jdbcUrl JDBC URL
     * @param username 用户名
     * @param password 密码
     * @return 数据库连接
     * @throws SQLException SQL异常
     */
    public static Connection getConnection(String jdbcUrl, String username, String password)
            throws SQLException {
        try {
            // 加载MySQL驱动
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("数据库驱动加载失败", e);
        }

        return DriverManager.getConnection(jdbcUrl, username, password);
    }

    /**
     * 关闭数据库资源
     * @param conn 连接
     * @param stmt 语句
     * @param rs 结果集
     */
    public static void close(Connection conn, Statement stmt, ResultSet rs) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                // ignore
            }
        }
        if (stmt != null) {
            try {
                stmt.close();
            } catch (SQLException e) {
                // ignore
            }
        }
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                // ignore
            }
        }
    }
}
