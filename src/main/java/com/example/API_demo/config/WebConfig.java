package com.example.API_demo.config;

import com.example.API_demo.interceptor.AuthInterceptor;
import com.example.API_demo.interceptor.RateLimitInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private RateLimitInterceptor rateLimitInterceptor;

    @Autowired
    private AuthInterceptor authInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 限流拦截器（对所有chat接口）
        registry.addInterceptor(rateLimitInterceptor)
                .addPathPatterns("/api/chat/**");

        // 认证拦截器（对需要登录的接口）
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/api/chat/**")      // chat接口需要登录
                .excludePathPatterns("/api/user/**"); // 用户接口不需要登录
    }
}