package com.refund.framework.security.handle;

import com.refund.common.utils.SecurityUtils;
import com.refund.common.utils.ip.IpUtils;
import com.refund.framework.service.AsyncAuditService;
import com.refund.system.domain.SysOperLog;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;

/**
 * 安全审计日志切面（性能优化版）
 * 使用异步方式记录审计日志，不阻塞主业务
 */
@Aspect
@Component
public class SecurityAuditLogger {

    private static final Logger logger = LoggerFactory.getLogger(SecurityAuditLogger.class);

    @Autowired
    private AsyncAuditService asyncAuditService;

    // 敏感操作列表
    private static final String[] SENSITIVE_OPERATIONS = {
        "delete", "update", "approve", "refund", "password", "admin"
    };

    /**
     * 定义切入点：所有Controller方法
     */
    @Pointcut("execution(* com.refund.root.controller..*.*(..))")
    public void controllerPointcut() {
    }

    /**
     * 环绕通知：记录审计日志
     * 性能优化：异步记录日志，不阻塞主业务
     */
    @Around("controllerPointcut()")
    public Object logAudit(ProceedingJoinPoint joinPoint) throws Throwable {
        // 获取请求信息
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return joinPoint.proceed();
        }

        HttpServletRequest request = attributes.getRequest();
        String uri = request.getRequestURI();
        String method = request.getMethod();

        // 检查是否为敏感操作
        if (!isSensitiveOperation(uri)) {
            return joinPoint.proceed();
        }

        // 记录开始时间
        long startTime = System.currentTimeMillis();
        Object result = null;
        Exception exception = null;

        try {
            // 执行方法
            result = joinPoint.proceed();
            return result;

        } catch (Exception e) {
            exception = e;
            throw e;

        } finally {
            // 记录审计日志（异步）
            long endTime = System.currentTimeMillis();
            long costTime = endTime - startTime;

            try {
                SysOperLog operLog = buildAuditLog(request, uri, method, joinPoint, result, exception, costTime);

                // 异步保存审计日志，不阻塞主业务
                asyncAuditService.saveOperLogAsync(operLog);

            } catch (Exception e) {
                logger.error("Failed to save audit log", e);
            }
        }
    }

    /**
     * 构建审计日志对象
     */
    private SysOperLog buildAuditLog(HttpServletRequest request, String uri, String method,
                                     ProceedingJoinPoint joinPoint, Object result,
                                     Exception exception, long costTime) {

        SysOperLog operLog = new SysOperLog();

        // 设置基本信息
        operLog.setOperIp(IpUtils.getIpAddr(request));
        operLog.setOperUrl(uri);
        operLog.setMethod(method);
        operLog.setRequestMethod(method);
        operLog.setCostTime(costTime);
        operLog.setOperTime(new Date());

        // 获取用户信息
        try {
            String username = SecurityUtils.getUsername();
            operLog.setOperName(username);
        } catch (Exception e) {
            operLog.setOperName("anonymous");
        }

        // 设置操作类型
        operLog.setBusinessType(getBusinessType(uri));
        operLog.setOperatorType(getOperatorType(request));

        // 设置请求参数（脱敏处理）
        String params = maskSensitiveParams(joinPoint.getArgs());
        operLog.setOperParam(params);

        // 设置操作结果
        if (exception != null) {
            operLog.setStatus(1); // 失败
            operLog.setErrorMsg(exception.getMessage());
        } else {
            operLog.setStatus(0); // 成功
            operLog.setJsonResult(maskSensitiveResult(result));
        }

        return operLog;
    }

    /**
     * 判断是否为敏感操作
     */
    private boolean isSensitiveOperation(String uri) {
        String lowerUri = uri.toLowerCase();
        for (String operation : SENSITIVE_OPERATIONS) {
            if (lowerUri.contains(operation)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 获取业务类型
     */
    private int getBusinessType(String uri) {
        if (uri.contains("/delete")) return 3; // 删除
        if (uri.contains("/update")) return 2; // 更新
        if (uri.contains("/insert")) return 1; // 新增
        if (uri.contains("/approve")) return 4; // 审批
        if (uri.contains("/refund")) return 5; // 退款
        if (uri.contains("/login")) return 6; // 登录
        if (uri.contains("/logout")) return 7; // 退出
        if (uri.contains("/register")) return 8; // 注册
        return 0; // 其他
    }

    /**
     * 获取操作人类别
     */
    private int getOperatorType(HttpServletRequest request) {
        String userAgent = request.getHeader("User-Agent");
        if (userAgent == null) return 2; // 其他

        if (userAgent.contains("Android") || userAgent.contains("iPhone") ||
            userAgent.contains("iPad") || userAgent.contains("Mobile")) {
            return 1; // 后台用户
        }
        return 2; // 其他
    }

    /**
     * 脱敏处理请求参数
     */
    private String maskSensitiveParams(Object[] args) {
        if (args == null || args.length == 0) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        for (Object arg : args) {
            if (arg != null) {
                String paramStr = arg.toString();
                // 脱敏处理
                paramStr = maskSensitiveData(paramStr);
                sb.append(paramStr).append("; ");
            }
        }
        return sb.toString();
    }

    /**
     * 脱敏处理返回结果
     */
    private String maskSensitiveResult(Object result) {
        if (result == null) {
            return "";
        }
        return maskSensitiveData(result.toString());
    }

    /**
     * 敏感数据脱敏
     */
    private String maskSensitiveData(String data) {
        if (data == null) {
            return null;
        }

        // 手机号脱敏
        data = data.replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2");

        // 身份证号脱敏
        data = data.replaceAll("(\\d{6})\\d{8}(\\d{4})", "$1********$2");

        // 邮箱脱敏
        data = data.replaceAll("(\\w{1,3})@\\w+", "$1***@***");

        // 密码字段脱敏
        data = data.replaceAll("(\"password\"\\s*:\\s*\")([^\"]*)\"", "$1****\"");

        return data;
    }
}
