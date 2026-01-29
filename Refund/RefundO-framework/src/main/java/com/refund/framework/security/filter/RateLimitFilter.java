package com.refund.framework.security.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * API限流过滤器
 * 基于Redis实现滑动窗口限流
 */
@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(RateLimitFilter.class);

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    // 限流配置
    private static final int DEFAULT_LIMIT = 100; // 每分钟请求数
    private static final int BURST_LIMIT = 200; // 短时间突发请求数
    private static final int WINDOW_SIZE_SECONDS = 60; // 时间窗口（秒）

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String clientIp = getClientIp(request);
        String uri = request.getRequestURI();
        String method = request.getMethod();

        // 生成限流key
        String rateLimitKey = "rate_limit:" + clientIp + ":" + method + ":" + uri;

        try {
            // 获取当前计数
            Integer currentCount = (Integer) redisTemplate.opsForValue().get(rateLimitKey);

            if (currentCount == null) {
                // 首次访问，初始化计数
                redisTemplate.opsForValue().set(rateLimitKey, 1, WINDOW_SIZE_SECONDS, TimeUnit.SECONDS);
            } else if (currentCount >= DEFAULT_LIMIT) {
                // 超过限流阈值
                logger.warn("Rate limit exceeded for IP: {}, URI: {}, Count: {}", clientIp, uri, currentCount);
                response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":429,\"msg\":\"请求过于频繁，请稍后再试\"}");
                return;
            } else {
                // 增加计数
                redisTemplate.opsForValue().increment(rateLimitKey);
            }

            // 检查突发限流
            String burstKey = "rate_limit_burst:" + clientIp;
            Integer burstCount = (Integer) redisTemplate.opsForValue().get(burstKey);
            if (burstCount == null) {
                redisTemplate.opsForValue().set(burstKey, 1, 10, TimeUnit.SECONDS);
            } else if (burstCount >= BURST_LIMIT) {
                logger.warn("Burst rate limit exceeded for IP: {}", clientIp);
                response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":429,\"msg\":\"请求过于频繁，请稍后再试\"}");
                return;
            } else {
                redisTemplate.opsForValue().increment(burstKey);
            }

        } catch (Exception e) {
            logger.error("Rate limit check failed for IP: {}, URI: {}", clientIp, uri, e);
            // 限流检查失败时，允许请求通过（降级处理）
        }

        filterChain.doFilter(request, response);
    }

    /**
     * 获取客户端真实IP
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 处理多个IP的情况（X-Forwarded-For可能包含多个IP）
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
