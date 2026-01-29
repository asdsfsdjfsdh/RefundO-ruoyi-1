package com.refund.framework.interceptor;

import com.refund.common.core.domain.AjaxResult;
import com.alibaba.fastjson2.JSON;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Enumeration;
import java.util.regex.Pattern;

/**
 * SQL注入拦截器
 * 检测并阻止SQL注入攻击
 */
@Component
public class SqlInjectionInterceptor implements HandlerInterceptor {

    private static final Logger logger = LoggerFactory.getLogger(SqlInjectionInterceptor.class);

    // SQL注入特征正则表达式
    private static final Pattern[] SQL_INJECTION_PATTERNS = {
        Pattern.compile("('|(\\-\\-)|(;)|(\\||\\|)|(\\bor\\b)|(\\band\\b)).*?(\\bselect\\b|\\binsert\\b|\\bupdate\\b|\\bdelete\\b|\\bdrop\\b|\\btruncate\\b|\\balter\\b|\\bexec\\b|\\bexecute\\b)", Pattern.CASE_INSENSITIVE),
        Pattern.compile("(\\bunion\\b.*?\\bselect\\b)", Pattern.CASE_INSENSITIVE),
        Pattern.compile("(\\bselect\\b.*?\\bfrom\\b)", Pattern.CASE_INSENSITIVE),
        Pattern.compile("(\\binsert\\b.*?\\binto\\b)", Pattern.CASE_INSENSITIVE),
        Pattern.compile("(\\bupdate\\b.*?\\bset\\b)", Pattern.CASE_INSENSITIVE),
        Pattern.compile("(\\bdelete\\b.*?\\bfrom\\b)", Pattern.CASE_INSENSITIVE),
        Pattern.compile("(\\bdrop\\b.*?\\btable\\b)", Pattern.CASE_INSENSITIVE),
        Pattern.compile("(\\bexec\\b|\\bexecute\\b).*?(\\bxp_cmdshell\\b|\\bsp_oacreate\\b)", Pattern.CASE_INSENSITIVE),
        Pattern.compile("(\\b(OR|AND)\\b\\s*\\d+\\s*=\\s*\\d+)", Pattern.CASE_INSENSITIVE),
        Pattern.compile("('.*?\\bor\\b.*?\\=)|('.*?\\band\\b.*?\\=)", Pattern.CASE_INSENSITIVE),
        // 常见的SQL注入攻击字符串
        Pattern.compile("\\b(or|and)\\s+?\\d+\\s*?=?\\s*?\\d+", Pattern.CASE_INSENSITIVE),
        Pattern.compile("'\\s*?\\bor\\b.*?=", Pattern.CASE_INSENSITIVE),
        Pattern.compile("'\\s*?\\band\\b.*?=", Pattern.CASE_INSENSITIVE),
        Pattern.compile("\\bexec\\b", Pattern.CASE_INSENSITIVE),
        Pattern.compile("waitfor\\s+delay", Pattern.CASE_INSENSITIVE),
        Pattern.compile("\\bsleep\\b\\s*?\\(", Pattern.CASE_INSENSITIVE),
        Pattern.compile("\\bbenchmark\\b\\s*?\\(", Pattern.CASE_INSENSITIVE),
        // XSS攻击也一并检测
        Pattern.compile("<script[^>]*>.*?</script>", Pattern.CASE_INSENSITIVE),
        Pattern.compile("javascript:", Pattern.CASE_INSENSITIVE),
        Pattern.compile("onerror\\s*?=", Pattern.CASE_INSENSITIVE),
        Pattern.compile("onload\\s*?=", Pattern.CASE_INSENSITIVE)
    };

    // 不需要检查的路径
    private static final String[] EXCLUDED_PATHS = {
        "/swagger",
        "/webjars",
        "/v2/api-docs",
        "/druid",
        "/favicon.ico"
    };

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        String requestUri = request.getRequestURI();

        // 检查是否需要跳过检查
        if (isExcludedPath(requestUri)) {
            return true;
        }

        try {
            // 检查所有请求参数
            Enumeration<String> paramNames = request.getParameterNames();
            while (paramNames.hasMoreElements()) {
                String paramName = paramNames.nextElement();
                String[] paramValues = request.getParameterValues(paramName);

                if (paramValues != null) {
                    for (String paramValue : paramValues) {
                        if (containsSqlInjection(paramValue)) {
                            logger.warn("SQL Injection detected - URI: {}, Param: {}, Value: {}, IP: {}",
                                requestUri, paramName, paramValue, getClientIp(request));

                            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                            response.setContentType("application/json;charset=UTF-8");
                            AjaxResult result = AjaxResult.error("请求参数包含非法字符");
                            response.getWriter().write(JSON.toJSONString(result));
                            return false;
                        }
                    }
                }
            }

            // 检查请求头（防止Header注入）
            checkHeaders(request, response, requestUri);

            return true;

        } catch (Exception e) {
            logger.error("SQL injection check error", e);
            // 检查失败时允许通过（降级处理）
            return true;
        }
    }

    /**
     * 检查请求头是否包含SQL注入
     */
    private void checkHeaders(HttpServletRequest request, HttpServletResponse response, String requestUri) throws IOException {
        // 检查常见的可能导致注入的请求头
        String[] suspiciousHeaders = {
            "User-Agent",
            "Referer",
            "X-Forwarded-For",
            "X-Real-IP"
        };

        for (String headerName : suspiciousHeaders) {
            String headerValue = request.getHeader(headerName);
            if (headerValue != null && containsSqlInjection(headerValue)) {
                logger.warn("SQL Injection detected in Header - URI: {}, Header: {}, Value: {}, IP: {}",
                    requestUri, headerName, headerValue, getClientIp(request));

                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.setContentType("application/json;charset=UTF-8");
                AjaxResult result = AjaxResult.error("请求包含非法数据");
                response.getWriter().write(JSON.toJSONString(result));
            }
        }
    }

    /**
     * 检测字符串是否包含SQL注入特征
     */
    private boolean containsSqlInjection(String input) {
        if (input == null || input.isEmpty()) {
            return false;
        }

        // 空字符串或null不检查
        input = input.trim();
        if (input.isEmpty()) {
            return false;
        }

        // 对每个正则模式进行匹配
        for (Pattern pattern : SQL_INJECTION_PATTERNS) {
            if (pattern.matcher(input).find()) {
                logger.debug("SQL injection pattern matched: {}, Input: {}", pattern.pattern(), input);
                return true;
            }
        }

        return false;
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
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    /**
     * 判断是否为排除路径
     */
    private boolean isExcludedPath(String requestUri) {
        for (String path : EXCLUDED_PATHS) {
            if (requestUri.contains(path)) {
                return true;
            }
        }
        return false;
    }
}
