package com.refund.framework.monitor;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 慢查询监控
 * 记录执行时间过长的数据库查询
 */
@Aspect
@Component
public class SlowQueryMonitor {

    private static final Logger logger = LoggerFactory.getLogger(SlowQueryMonitor.class);

    @Value("${performance.slow-query.threshold:1000}")
    private long slowQueryThreshold;

    @Value("${performance.slow-query.log-sql:true}")
    private boolean logSql;

    /**
     * 监控所有Mapper方法
     */
    @Around("execution(* com.refund..mapper..*.*(..))")
    public Object monitorSlowQuery(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        String methodName = joinPoint.getSignature().toShortString();

        try {
            Object result = joinPoint.proceed();

            long executionTime = System.currentTimeMillis() - startTime;

            // 检查是否为慢查询
            if (executionTime > slowQueryThreshold) {
                logger.warn("[SLOW QUERY] {} executed in {} ms (threshold: {} ms)",
                    methodName, executionTime, slowQueryThreshold);

                // 记录参数信息
                Object[] args = joinPoint.getArgs();
                if (args != null && args.length > 0) {
                    logger.warn("[SLOW QUERY] Parameters: {}", java.util.Arrays.toString(args));
                }
            }

            return result;

        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;
            logger.error("[SLOW QUERY] {} failed after {} ms: {}",
                methodName, executionTime, e.getMessage());
            throw e;
        }
    }
}
