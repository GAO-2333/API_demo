package com.example.API_demo.utils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class RateLimiter {

    @Autowired
    private StringRedisTemplate redisTemplate;

    /**
     * 检查是否允许请求
     * @param key 限流的key（比如用户ID或IP）
     * @param limit 时间窗口内允许的最大请求数
     * @param windowSeconds 时间窗口（秒）
     * @return true=允许，false=被限流
     */
    public boolean isAllowed(String key, int limit, int windowSeconds) {
        String redisKey = "rate:limit:" + key;

        // 使用INCR命令自增计数
        Long count = redisTemplate.opsForValue().increment(redisKey);

        // 如果是第一次访问，设置过期时间
        if (count == 1) {
            redisTemplate.expire(redisKey, Duration.ofSeconds(windowSeconds));
        }

        // 判断是否超过限制
        return count <= limit;
    }
}
