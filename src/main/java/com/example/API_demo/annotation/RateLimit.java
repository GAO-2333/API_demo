package com.example.API_demo.annotation;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RateLimit {
    int limit() default 5;      // 限制次数
    int window() default 60;    // 时间窗口（秒）
    String key() default "";    // 限流key前缀
}