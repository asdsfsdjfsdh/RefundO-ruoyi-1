package com.refund.framework.config;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * Redis缓存配置
 * 优化缓存策略，提升系统性能
 */
@Configuration
public class CacheConfig {

    /**
     * CacheManager配置
     * 针对不同业务设置不同的缓存过期时间
     */
    @Bean
    public CacheManager cacheManager(RedisConnectionFactory connectionFactory) {
        Jackson2JsonRedisSerializer<Object> serializer = new Jackson2JsonRedisSerializer<>(Object.class);

        ObjectMapper mapper = new ObjectMapper();
        mapper.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);
        mapper.activateDefaultTyping(
            LaissezFaireSubTypeValidator.instance,
            ObjectMapper.DefaultTyping.NON_FINAL,
            JsonTypeInfo.As.PROPERTY
        );
        serializer.setObjectMapper(mapper);

        // 配置序列化
        RedisCacheConfiguration config = RedisCacheConfiguration.defaultCacheConfig()
            .entryTtl(Duration.ofHours(1)) // 默认缓存1小时
            .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
            .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(serializer))
            .disableCachingNullValues(); // 不缓存空值，防止缓存穿透

        // 针对不同业务设置不同的缓存策略
        Map<String, RedisCacheConfiguration> cacheConfigurations = new HashMap<>();

        // 用户信息缓存 - 30分钟
        cacheConfigurations.put("user",
            config.entryTtl(Duration.ofMinutes(30)));

        // 订单信息缓存 - 10分钟
        cacheConfigurations.put("order",
            config.entryTtl(Duration.ofMinutes(10)));

        // 产品信息缓存 - 2小时
        cacheConfigurations.put("product",
            config.entryTtl(Duration.ofHours(2)));

        // 退款信息缓存 - 15分钟
        cacheConfigurations.put("refund",
            config.entryTtl(Duration.ofMinutes(15)));

        // 字典数据缓存 - 4小时
        cacheConfigurations.put("dict",
            config.entryTtl(Duration.ofHours(4)));

        // 配置数据缓存 - 6小时
        cacheConfigurations.put("config",
            config.entryTtl(Duration.ofHours(6)));

        // 限流数据 - 短期缓存
        cacheConfigurations.put("rateLimit",
            config.entryTtl(Duration.ofMinutes(1)));

        return RedisCacheManager.builder(connectionFactory)
            .cacheDefaults(config)
            .withInitialCacheConfigurations(cacheConfigurations)
            .transactionAware()
            .build();
    }
}
