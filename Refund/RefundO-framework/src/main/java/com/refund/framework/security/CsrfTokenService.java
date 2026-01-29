package com.refund.framework.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * CSRF Token服务
 * 为需要保护的接口生成和验证CSRF Token
 */
@Service
public class CsrfTokenService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String CSRF_TOKEN_PREFIX = "security:csrf:";
    private static final int TOKEN_EXPIRE_HOURS = 24; // Token有效期24小时

    /**
     * 生成CSRF Token
     */
    public String generateToken(String sessionId) {
        String token = UUID.randomUUID().toString().replace("-", "");
        String key = CSRF_TOKEN_PREFIX + sessionId;

        // 保存Token到Redis
        redisTemplate.opsForValue().set(key, token, TOKEN_EXPIRE_HOURS, TimeUnit.HOURS);

        return token;
    }

    /**
     * 验证CSRF Token
     */
    public boolean validateToken(String sessionId, String token) {
        if (sessionId == null || token == null) {
            return false;
        }

        String key = CSRF_TOKEN_PREFIX + sessionId;
        String savedToken = (String) redisTemplate.opsForValue().get(key);

        if (savedToken == null) {
            return false;
        }

        // 验证后删除Token（一次性使用）
        redisTemplate.delete(key);

        return savedToken.equals(token);
    }

    /**
     * 删除CSRF Token
     */
    public void deleteToken(String sessionId) {
        String key = CSRF_TOKEN_PREFIX + sessionId;
        redisTemplate.delete(key);
    }
}
