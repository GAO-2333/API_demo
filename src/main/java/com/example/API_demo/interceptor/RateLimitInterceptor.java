package com.example.API_demo.interceptor;

import com.example.API_demo.annotation.RateLimit;
import com.example.API_demo.utils.RateLimiter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class RateLimitInterceptor implements HandlerInterceptor {

    @Autowired
    private RateLimiter rateLimiter;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (handler instanceof HandlerMethod) {
            HandlerMethod handlerMethod = (HandlerMethod) handler;
            RateLimit rateLimit = handlerMethod.getMethodAnnotation(RateLimit.class);

            if (rateLimit != null) {
                String key = rateLimit.key() + ":user_" + request.getAttribute("userId");
                boolean allowed = rateLimiter.isAllowed(key, rateLimit.limit(), rateLimit.window());

                if (!allowed) {
                    response.setStatus(429);
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"error\":\"请求过于频繁，请稍后再试！\"}");
                    return false;
                }
            }
        }
        return true;
    }
}