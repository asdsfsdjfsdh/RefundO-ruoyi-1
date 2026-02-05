package com.refund.framework.security.filter;

import com.refund.common.core.domain.AjaxResult;
import com.alibaba.fastjson2.JSON;
import com.refund.framework.security.CsrfTokenService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * CSRF保护过滤器
 * 对状态改变的操作进行CSRF Token验证
 */
@Component
public class CsrfProtectionFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(CsrfProtectionFilter.class);

    @Autowired
    private CsrfTokenService csrfTokenService;

    @Value("${security.csrf.enabled:true}")
    private boolean csrfEnabled;

    @Value("${security.csrf.protected-paths:/api/admin,/api/refund}")
    private String protectedPaths;

    private static final String CSRF_TOKEN_HEADER = "X-CSRF-Token";
    private static final String CSRF_TOKEN_PARAM = "csrf_token";

    // 不需要CSRF保护的请求方法（GET等安全方法）
    private static final List<String> SAFE_METHODS = Arrays.asList("GET", "HEAD", "OPTIONS", "TRACE");

    // 不需要CSRF保护的路径
    private static final List<String> EXCLUDED_PATHS = Arrays.asList(
        "/api/user/login",
        "/api/user/register",
        "/api/email",
        "/swagger",
        "/webjars",
        "/druid"
    );

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String requestUri = request.getRequestURI();
        String method = request.getMethod();

        // 检查是否启用CSRF保护
        if (!csrfEnabled) {
            filterChain.doFilter(request, response);
            return;
        }

        // 检查是否为安全方法
        if (SAFE_METHODS.contains(method)) {
            filterChain.doFilter(request, response);
            return;
        }

        // 检查是否为排除路径
        if (isExcludedPath(requestUri)) {
            filterChain.doFilter(request, response);
            return;
        }

        // 检查是否为受保护的路径
        if (!isProtectedPath(requestUri)) {
            filterChain.doFilter(request, response);
            return;
        }

        // 验证CSRF Token
        String token = getCsrfToken(request);
        String sessionId = getSessionId(request);

        if (token == null || sessionId == null) {
            logger.warn("CSRF token missing - URI: {}, Method: {}", requestUri, method);
            sendErrorResponse(response, "缺少CSRF Token");
            return;
        }

        if (!csrfTokenService.validateToken(sessionId, token)) {
            logger.warn("CSRF token validation failed - URI: {}, Method: {}, SessionId: {}",
                requestUri, method, sessionId);
            sendErrorResponse(response, "CSRF Token验证失败");
            return;
        }

        filterChain.doFilter(request, response);
    }

    /**
     * 获取CSRF Token
     * 优先从Header获取，其次从参数获取
     */
    private String getCsrfToken(HttpServletRequest request) {
        String token = request.getHeader(CSRF_TOKEN_HEADER);
        if (token == null) {
            token = request.getParameter(CSRF_TOKEN_PARAM);
        }
        return token;
    }

    /**
     * 获取会话ID
     */
    private String getSessionId(HttpServletRequest request) {
        // 对于JWT认证，使用token作为会话标识
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            logger.info("CSRF Protection - 从Authorization header获取JWT Token (前50字符): {}",
                token.substring(0, Math.min(50, token.length())));
            return token;
        }

        // 对于Session认证，使用Session ID
        String sessionId = request.getRequestedSessionId();
        logger.info("CSRF Protection - 使用Session ID: {}", sessionId);
        return sessionId;
    }

    /**
     * 检查是否为受保护的路径
     */
    private boolean isProtectedPath(String requestUri) {
        String[] paths = protectedPaths.split(",");
        for (String path : paths) {
            if (requestUri.startsWith(path.trim())) {
                return true;
            }
        }
        return false;
    }

    /**
     * 检查是否为排除路径
     */
    private boolean isExcludedPath(String requestUri) {
        for (String path : EXCLUDED_PATHS) {
            if (requestUri.contains(path)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 发送错误响应
     */
    private void sendErrorResponse(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json;charset=UTF-8");
        AjaxResult result = AjaxResult.error(message);
        response.getWriter().write(JSON.toJSONString(result));
    }
}
