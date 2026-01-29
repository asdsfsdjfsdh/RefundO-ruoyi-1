package com.refund.framework.monitor;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * 性能监控切面
 * 监控方法执行时间，发现性能瓶颈
 */
@Aspect
@Component
public class PerformanceMonitorAspect {

    private static final Logger logger = LoggerFactory.getLogger(PerformanceMonitorAspect.class);

    // 慢操作阈值（毫秒）
    private static final long SLOW_OPERATION_THRESHOLD = 1000;

    // 非常慢操作阈值（毫秒）
    private static final long VERY_SLOW_OPERATION_THRESHOLD = 3000;

    /**
     * 监控所有Controller方法
     */
    @Around("execution(* com.refund..controller..*.*(..))")
    public Object monitorController(ProceedingJoinPoint joinPoint) throws Throwable {
        return monitorPerformance(joinPoint, "Controller");
    }

    /**
     * 监控所有Service方法
     */
    @Around("execution(* com.refund..service..*.*(..))")
    public Object monitorService(ProceedingJoinPoint joinPoint) throws Throwable {
        return monitorPerformance(joinPoint, "Service");
    }

    /**
     * 监控所有Mapper方法
     */
    @Around("execution(* com.refund..mapper..*.*(..))")
    public Object monitorMapper(ProceedingJoinPoint joinPoint) throws Throwable {
        return monitorPerformance(joinPoint, "Mapper");
    }

    /**
     * 性能监控通用方法
     */
    private Object monitorPerformance(ProceedingJoinPoint joinPoint, String layer) throws Throwable {
        long startTime = System.currentTimeMillis();
        String methodName = joinPoint.getSignature().toShortString();

        try {
            // 执行方法
            Object result = joinPoint.proceed();

            long executionTime = System.currentTimeMillis() - startTime;

            // 记录执行时间
            if (executionTime > VERY_SLOW_OPERATION_THRESHOLD) {
                logger.error("[PERFORMANCE] VERY SLOW - {} {} executed in {} ms",
                    layer, methodName, executionTime);
            } else if (executionTime > SLOW_OPERATION_THRESHOLD) {
                logger.warn("[PERFORMANCE] SLOW - {} {} executed in {} ms",
                    layer, methodName, executionTime);
            } else {
                logger.debug("[PERFORMANCE] {} {} executed in {} ms",
                    layer, methodName, executionTime);
            }

            return result;

        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;
            logger.error("[PERFORMANCE] ERROR - {} {} failed after {} ms: {}",
                layer, methodName, executionTime, e.getMessage());
            throw e;
        }
    }
}
