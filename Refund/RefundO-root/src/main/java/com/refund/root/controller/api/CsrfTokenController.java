package com.refund.root.controller.api;

import com.refund.common.core.domain.AjaxResult;
import com.refund.common.utils.SecurityUtils;
import com.refund.framework.security.CsrfTokenService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * CSRF Token API Controller
 * 提供CSRF Token获取接口
 */
@RestController
@RequestMapping("/api/security")
public class CsrfTokenController {

    private static final Logger logger = LoggerFactory.getLogger(CsrfTokenController.class);

    @Autowired
    private CsrfTokenService csrfTokenService;

    /**
     * 获取CSRF Token
     * POST /api/security/csrf-token
     */
    @PostMapping("/csrf-token")
    public AjaxResult getCsrfToken(HttpServletRequest request) {
        try {
            // 从请求头获取 JWT Token 作为 sessionId（与 CsrfProtectionFilter 保持一致）
            String sessionId;
            try {
                String authHeader = request.getHeader("Authorization");
                if (authHeader != null && authHeader.startsWith("Bearer ")) {
                    sessionId = authHeader.substring(7);
                    logger.info("CSRF Token生成 - 使用JWT Token作为sessionId (前50字符): {}",
                        sessionId.substring(0, Math.min(50, sessionId.length())));
                } else {
                    // 如果没有JWT Token，使用用户ID
                    sessionId = String.valueOf(SecurityUtils.getUserId());
                    logger.info("CSRF Token生成 - 使用用户ID作为sessionId: {}", sessionId);
                }
            } catch (Exception e) {
                // 如果未登录，生成临时会话ID
                sessionId = UUID.randomUUID().toString();
                logger.warn("CSRF Token生成 - 未登录，使用临时sessionId: {}", sessionId);
            }

            String token = csrfTokenService.generateToken(sessionId);
            logger.info("CSRF Token生成成功 - Token: {}, Redis key: security:csrf:{}", token,
                sessionId.substring(0, Math.min(50, sessionId.length())));

            Map<String, Object> result = new HashMap<>();
            Map<String, String> tokenData = new HashMap<>();
            tokenData.put("token", token);

            result.put("message", "CSRF Token生成成功");
            result.put("result", tokenData);

            return AjaxResult.success(result);

        } catch (Exception e) {
            logger.error("生成CSRF Token失败", e);
            return AjaxResult.error("生成CSRF Token失败");
        }
    }
}
