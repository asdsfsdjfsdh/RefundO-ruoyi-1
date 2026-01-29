package com.refund.framework.cache;

import com.refund.common.annotation.Cache;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;

/**
 * 缓存切面
 * 实现灵活的缓存控制
 */
@Aspect
@Component
public class CacheAspect {

    private static final Logger logger = LoggerFactory.getLogger(CacheAspect.class);

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Around("@annotation(cache)")
    public Object around(ProceedingJoinPoint joinPoint, Cache cache) throws Throwable {
        String cacheKey = buildCacheKey(joinPoint, cache);

        try {
            // 尝试从缓存获取
            Object cachedValue = redisTemplate.opsForValue().get(cacheKey);

            if (cachedValue != null) {
                logger.debug("Cache hit: {}", cacheKey);
                return cachedValue;
            }

            // 缓存未命中，执行方法
            logger.debug("Cache miss: {}", cacheKey);
            Object result = joinPoint.proceed();

            // 缓存结果
            if (result != null || cache.cacheNull()) {
                long timeout = cache.timeout();
                TimeUnit timeUnit = cache.timeUnit();

                // 添加随机过期时间，防止缓存雪崩
                if (cache.randomExpire()) {
                    int randomRange = cache.randomExpireRange();
                    long randomMinutes = (long) (Math.random() * randomRange);
                    timeout += randomMinutes;
                }

                redisTemplate.opsForValue().set(cacheKey, result, timeout, timeUnit);
                logger.debug("Cache stored: {}, expire: {} {}", cacheKey, timeout, timeUnit);
            }

            return result;

        } catch (Exception e) {
            logger.error("Cache error: {}", cacheKey, e);
            // 缓存异常时，直接执行方法
            return joinPoint.proceed();
        }
    }

    /**
     * 构建缓存key
     */
    private String buildCacheKey(ProceedingJoinPoint joinPoint, Cache cache) {
        StringBuilder keyBuilder = new StringBuilder();

        // 添加缓存名称前缀
        if (!cache.value().isEmpty()) {
            keyBuilder.append(cache.value()).append(":");
        }

        // 添加方法名
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        keyBuilder.append(method.getDeclaringClass().getSimpleName())
                  .append(".")
                  .append(method.getName());

        // 添加参数
        Object[] args = joinPoint.getArgs();
        if (args != null && args.length > 0) {
            keyBuilder.append(":");
            for (int i = 0; i < args.length; i++) {
                if (i > 0) {
                    keyBuilder.append(",");
                }
                if (args[i] != null) {
                    keyBuilder.append(args[i].toString());
                } else {
                    keyBuilder.append("null");
                }
            }
        }

        // 使用自定义key
        if (!cache.key().isEmpty()) {
            keyBuilder = new StringBuilder(cache.value());
            if (!cache.value().isEmpty()) {
                keyBuilder.append(":");
            }
            keyBuilder.append(cache.key());
        }

        return keyBuilder.toString();
    }
}
