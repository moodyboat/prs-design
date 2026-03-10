package com.gdgp.metric.context;

/**
 * 用户上下文管理器
 * 使用 ThreadLocal 存储当前线程的用户信息
 *
 * 功能：
 * - 存储/获取当前用户名
 * - 自动清理（防止内存泄漏）
 * - 支持多线程环境
 */
public class UserContext {

    /**
     * 使用 ThreadLocal 存储当前线程的用户信息
     * 每个线程都有独立的用户上下文
     */
    private static final ThreadLocal<String> CURRENT_USER = new ThreadLocal<>();

    /**
     * 设置当前用户
     *
     * @param username 用户名
     */
    public static void setCurrentUser(String username) {
        CURRENT_USER.set(username);
    }

    /**
     * 获取当前用户
     *
     * @return 当前用户名，如果未设置则返回默认值 "admin"
     */
    public static String getCurrentUsername() {
        String username = CURRENT_USER.get();
        return username != null ? username : "admin";
    }

    /**
     * 清除当前用户上下文
     * 应该在请求结束时调用，防止 ThreadLocal 内存泄漏
     */
    public static void clear() {
        CURRENT_USER.remove();
    }

    /**
     * 检查是否已设置用户上下文
     *
     * @return 如果已设置返回 true，否则返回 false
     */
    public static boolean hasUser() {
        return CURRENT_USER.get() != null;
    }
}
