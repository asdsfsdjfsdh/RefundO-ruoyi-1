package com.refund.root.controller.api;

import com.refund.common.core.domain.AjaxResult;
import com.refund.common.utils.SecurityUtils;
import com.refund.framework.security.CsrfTokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

    @Autowired
    private CsrfTokenService csrfTokenService;

    /**
     * 获取CSRF Token
     * POST /api/security/csrf-token
     */
    @PostMapping("/csrf-token")
    public AjaxResult getCsrfToken() {
        try {
            // 使用会话ID或用户ID生成Token
            String sessionId;
            try {
                sessionId = String.valueOf(SecurityUtils.getUserId());
            } catch (Exception e) {
                // 如果未登录，生成临时会话ID
                sessionId = UUID.randomUUID().toString();
            }

            String token = csrfTokenService.generateToken(sessionId);

            Map<String, Object> result = new HashMap<>();
            Map<String, String> tokenData = new HashMap<>();
            tokenData.put("token", token);

            result.put("message", "CSRF Token生成成功");
            result.put("result", tokenData);

            return AjaxResult.success(result);

        } catch (Exception e) {
            return AjaxResult.error("生成CSRF Token失败");
        }
    }
}
