package com.refund.framework.security.filter;

import com.alibaba.fastjson2.JSON;
import com.refund.common.constant.Constants;
import com.refund.common.core.domain.AjaxResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * API签名验证过滤器
 * 保护API接口免受未授权访问和篡改
 */
@Component
public class ApiSignatureFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(ApiSignatureFilter.class);

    private static final String TIMESTAMP_HEADER = "X-Timestamp";
    private static final String NONCE_HEADER = "X-Nonce";
    private static final String SIGNATURE_HEADER = "X-Signature";
    private static final String APP_ID_HEADER = "X-App-Id";

    // 时间戳容差（毫秒）5分钟
    private static final long TIMESTAMP_TOLERANCE = 5 * 60 * 1000;

    @Value("${api.signature.enabled:true}")
    private boolean signatureEnabled;

    @Value("${api.signature.secret:refundO-api-secret-key-2024}")
    private String apiSecret;

    @Value("${api.signature.app-id:refundO-app}")
    private String expectedAppId;

    // 需要签名验证的路径前缀
    private static final String[] PROTECTED_PATHS = {
        "/api/refund",
        "/api/orders",
        "/api/admin"
    };

    // 不需要签名验证的路径
    private static final String[] EXCLUDED_PATHS = {
        "/api/user/register",
        "/api/user/login",
        "/api/email"
    };

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String requestUri = request.getRequestURI();

        // 检查是否需要签名验证
        if (!signatureEnabled || !isProtectedPath(requestUri) || isExcludedPath(requestUri)) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            // 验证签名
            if (!validateSignature(request)) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                AjaxResult result = AjaxResult.error("签名验证失败");
                response.getWriter().write(JSON.toJSONString(result));
                return;
            }

            filterChain.doFilter(request, response);

        } catch (Exception e) {
            logger.error("Signature validation error", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.setContentType("application/json;charset=UTF-8");
            AjaxResult result = AjaxResult.error("签名验证异常");
            response.getWriter().write(JSON.toJSONString(result));
        }
    }

    /**
     * 验证API签名
     */
    private boolean validateSignature(HttpServletRequest request) {
        // 获取签名相关头信息
        String timestamp = request.getHeader(TIMESTAMP_HEADER);
        String nonce = request.getHeader(NONCE_HEADER);
        String signature = request.getHeader(SIGNATURE_HEADER);
        String appId = request.getHeader(APP_ID_HEADER);

        // 检查必需的请求头
        if (!StringUtils.hasText(timestamp) || !StringUtils.hasText(nonce) ||
            !StringUtils.hasText(signature) || !StringUtils.hasText(appId)) {
            logger.warn("Missing required signature headers");
            return false;
        }

        // 验证AppId
        if (!expectedAppId.equals(appId)) {
            logger.warn("Invalid AppId: {}", appId);
            return false;
        }

        // 验证时间戳（防止重放攻击）
        long requestTime;
        try {
            requestTime = Long.parseLong(timestamp);
            long currentTime = System.currentTimeMillis();
            if (Math.abs(currentTime - requestTime) > TIMESTAMP_TOLERANCE) {
                logger.warn("Request timestamp expired: {}, current: {}", requestTime, currentTime);
                return false;
            }
        } catch (NumberFormatException e) {
            logger.warn("Invalid timestamp format: {}", timestamp);
            return false;
        }

        // 验证签名
        String expectedSignature = generateSignature(request, timestamp, nonce, appId);
        if (!expectedSignature.equals(signature)) {
            logger.warn("Signature mismatch. Expected: {}, Received: {}", expectedSignature, signature);
            return false;
        }

        return true;
    }

    /**
     * 生成签名
     * 签名算法: HMAC-SHA256(Base64(Sort(params) + Timestamp + Nonce + AppId))
     */
    private String generateSignature(HttpServletRequest request, String timestamp, String nonce, String appId) {
        try {
            // 收集所有参数
            Map<String, String> params = new TreeMap<>(); // 使用TreeMap自动排序

            // 添加查询参数
            Map<String, String[]> parameterMap = request.getParameterMap();
            for (Map.Entry<String, String[]> entry : parameterMap.entrySet()) {
                String value = entry.getValue()[0];
                if (StringUtils.hasText(value)) {
                    params.put(entry.getKey(), value);
                }
            }

            // 添加请求体（对于POST/PUT请求）
            // 注意：这里简化处理，实际应用中可能需要读取Request InputStream

            // 构建签名字符串
            StringBuilder signatureBuilder = new StringBuilder();

            // 添加排序后的参数
            for (Map.Entry<String, String> entry : params.entrySet()) {
                signatureBuilder.append(entry.getKey()).append("=").append(entry.getValue()).append("&");
            }

            // 添加时间戳、随机数和AppId
            signatureBuilder.append(timestamp).append(nonce).append(appId);

            // 生成HMAC-SHA256签名
            String data = signatureBuilder.toString();
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(
                apiSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(secretKeySpec);
            byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));

            // 转换为Base64
            return Base64.getEncoder().encodeToString(hash);

        } catch (Exception e) {
            logger.error("Generate signature failed", e);
            return "";
        }
    }

    /**
     * 判断是否为受保护的路径
     */
    private boolean isProtectedPath(String requestUri) {
        for (String path : PROTECTED_PATHS) {
            if (requestUri.startsWith(path)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 判断是否为排除路径
     */
    private boolean isExcludedPath(String requestUri) {
        for (String path : EXCLUDED_PATHS) {
            if (requestUri.startsWith(path)) {
                return true;
            }
        }
        return false;
    }
}
