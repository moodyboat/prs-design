package com.gdgp.metric.interceptor;

import com.gdgp.metric.context.UserContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 用户上下文拦截器
 * 自动管理请求周期的用户上下文
 *
 * 功能：
 * - 请求开始：从 Header 中提取用户信息并设置到 UserContext
 * - 请求结束：清理 UserContext，防止 ThreadLocal 内存泄漏
 *
 * 使用方式：
 * 在 WebMvcConfigurer 中注册此拦截器
 */
@Component
public class UserContextInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(UserContextInterceptor.class);

    /**
     * 用户信息 Header 名称
     */
    private static final String USER_HEADER = "X-User-Username";

    /**
     * 默认用户名
     */
    private static final String DEFAULT_USER = "admin";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 从 Header 中获取用户名
        String username = request.getHeader(USER_HEADER);

        // 如果 Header 中没有用户名，使用默认值
        if (username == null || username.trim().isEmpty()) {
            username = DEFAULT_USER;
        }

        // 设置到 UserContext
        UserContext.setCurrentUser(username);

        log.debug("User context set: {}", username);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        // 清理 UserContext，防止 ThreadLocal 内存泄漏
        UserContext.clear();
        log.debug("User context cleared");
    }
}
