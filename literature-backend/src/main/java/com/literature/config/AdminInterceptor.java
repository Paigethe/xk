package com.literature.config;

import com.literature.common.annotation.AdminOnly;
import com.literature.common.exception.ForbiddenException;
import com.literature.common.exception.UnauthorizedException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 管理员权限拦截器
 * 检查 Controller 类或方法上的 @AdminOnly 注解，不是 ADMIN 则拒绝访问
 */
@Slf4j
@Component
public class AdminInterceptor implements HandlerInterceptor {

    private static final String ADMIN_ROLE = "ADMIN";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;

        // 方法或类上存在 @AdminOnly 注解则进行权限校验
        boolean needAdmin = handlerMethod.hasMethodAnnotation(AdminOnly.class)
                || handlerMethod.getBeanType().isAnnotationPresent(AdminOnly.class);

        if (!needAdmin) {
            return true;
        }

        Object userId = request.getAttribute("userId");
        Object role = request.getAttribute("role");

        if (userId == null) {
            log.warn("访问管理员接口但未登录: {}", request.getRequestURI());
            throw new UnauthorizedException();
        }

        if (!ADMIN_ROLE.equals(role)) {
            log.warn("用户 {} 尝试访问管理员接口: {}", userId, request.getRequestURI());
            throw new ForbiddenException("此操作仅限管理员");
        }

        return true;
    }
}
