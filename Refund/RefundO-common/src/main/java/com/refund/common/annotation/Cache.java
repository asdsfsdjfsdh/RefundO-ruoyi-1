package com.refund.common.annotation;

import java.lang.annotation.*;
import java.util.concurrent.TimeUnit;

/**
 * 自定义缓存注解
 * 提供更灵活的缓存控制
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Cache {

    /**
     * 缓存名称
     */
    String value() default "";

    /**
     * 缓存key，支持SpEL表达式
     */
    String key() default "";

    /**
     * 缓存过期时间
     */
    long timeout() default 30;

    /**
     * 时间单位
     */
    TimeUnit timeUnit() default TimeUnit.MINUTES;

    /**
     * 是否使用随机过期时间（防止缓存雪崩）
     */
    boolean randomExpire() default false;

    /**
     * 随机过期时间范围（分钟）
     */
    int randomExpireRange() default 5;

    /**
     * 是否允许缓存空值（防止缓存穿透）
     */
    boolean cacheNull() default false;

    /**
     * 是否使用本地缓存（二级缓存）
     */
    boolean useLocalCache() default false;

    /**
     * 本地缓存大小
     */
    int localCacheSize() default 1000;

    /**
     * 本地缓存过期时间（秒）
     */
    int localCacheExpire() default 60;
}
