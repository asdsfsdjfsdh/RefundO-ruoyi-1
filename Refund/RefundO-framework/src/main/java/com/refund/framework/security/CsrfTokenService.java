package com.refund.framework.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

    private static final Logger logger = LoggerFactory.getLogger(CsrfTokenService.class);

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

        logger.info("CSRF Token生成 - 完整Redis key: {}", key);
        logger.info("CSRF Token生成 - Token值: {}", token);

        // 保存Token到Redis
        redisTemplate.opsForValue().set(key, token, TOKEN_EXPIRE_HOURS, TimeUnit.HOURS);

        // 验证保存成功
        Object savedToken = redisTemplate.opsForValue().get(key);
        logger.info("CSRF Token生成 - Redis中保存的Token: {}", savedToken);

        return token;
    }

    /**
     * 验证CSRF Token
     */
    public boolean validateToken(String sessionId, String token) {
        if (sessionId == null || token == null) {
            logger.warn("CSRF Token验证失败 - sessionId或token为null (sessionId: {}, token: {})",
                sessionId, token);
            return false;
        }

        String key = CSRF_TOKEN_PREFIX + sessionId;

        logger.info("CSRF Token验证 - Redis key: {}", key);
        logger.info("CSRF Token验证 - 请求中的Token: {}", token);

        String savedToken = (String) redisTemplate.opsForValue().get(key);

        logger.info("CSRF Token验证 - Redis中的Token: {}", savedToken);

        if (savedToken == null) {
            logger.warn("CSRF Token验证失败 - Redis中没有找到对应的Token，key: {}", key);
            return false;
        }

        // 验证后删除Token（一次性使用）
        redisTemplate.delete(key);
        logger.info("CSRF Token验证 - Token已从Redis删除");

        boolean result = savedToken.equals(token);
        logger.info("CSRF Token验证 - Token匹配: {}", result);

        return result;
    }

    /**
     * 删除CSRF Token
     */
    public void deleteToken(String sessionId) {
        String key = CSRF_TOKEN_PREFIX + sessionId;
        logger.info("CSRF Token删除 - Redis key: {}", key);
        redisTemplate.delete(key);
    }
}
