package com.literature.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC配置
 */
@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final JwtInterceptor jwtInterceptor;
    private final AdminInterceptor adminInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // JWT 解析拦截器：所有请求都会经过，解析 token 并把用户信息塞进 request
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/user/login",
                        "/user/register",
                        "/test/**"
                );

        // 管理员权限拦截器：针对带有 @AdminOnly 注解的接口进行权限校验
        registry.addInterceptor(adminInterceptor)
                .addPathPatterns("/admin/**")
                .order(10);
    }
}
