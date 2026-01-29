package com.refund.framework.security.filter;

import com.refund.common.core.domain.AjaxResult;
import com.alibaba.fastjson2.JSON;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * IP白名单/黑名单过滤器
 * 控制哪些IP可以访问系统
 */
@Component
public class IpWhitelistFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(IpWhitelistFilter.class);

    @Value("${security.ip.whitelist.enabled:false}")
    private boolean whitelistEnabled;

    @Value("${security.ip.blacklist.enabled:true}")
    private boolean blacklistEnabled;

    @Value("#{'${security.ip.whitelist.ips:}'.split(',')}")
    private List<String> whitelistIps;

    @Value("#{'${security.ip.blacklist.ips:}'.split(',')}")
    private List<String> blacklistIps;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String BLACKLIST_KEY_PREFIX = "security:ip:blacklist:";
    private static final String BLACKLIST_TEMP_KEY_PREFIX = "security:ip:blacklist:temp:";
    private static final String BLOCK_COUNT_KEY_PREFIX = "security:ip:block_count:";

    // 不需要IP检查的路径
    private static final String[] EXCLUDED_PATHS = {
        "/login",
        "/captchaImage",
        "/swagger-ui",
        "/swagger-resources",
        "/webjars",
        "/druid"
    };

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String requestUri = request.getRequestURI();

        // 检查是否需要跳过IP检查
        if (isExcludedPath(requestUri)) {
            filterChain.doFilter(request, response);
            return;
        }

        String clientIp = getClientIp(request);

        try {
            // 检查黑名单（优先级最高）
            if (blacklistEnabled && isBlacklisted(clientIp)) {
                logger.warn("Blacklisted IP access attempt: {}", clientIp);
                response.setStatus(HttpStatus.FORBIDDEN.value());
                response.setContentType("application/json;charset=UTF-8");
                AjaxResult result = AjaxResult.error("访问被拒绝");
                response.getWriter().write(JSON.toJSONString(result));
                return;
            }

            // 检查白名单
            if (whitelistEnabled && !isWhitelisted(clientIp)) {
                logger.warn("Non-whitelisted IP access attempt: {}", clientIp);
                response.setStatus(HttpStatus.FORBIDDEN.value());
                response.setContentType("application/json;charset=UTF-8");
                AjaxResult result = AjaxResult.error("访问被拒绝");
                response.getWriter().write(JSON.toJSONString(result));
                return;
            }

            filterChain.doFilter(request, response);

        } catch (Exception e) {
            logger.error("IP whitelist check failed for IP: {}", clientIp, e);
            // 检查失败时允许通过（降级处理）
            filterChain.doFilter(request, response);
        }
    }

    /**
     * 检查IP是否在黑名单中
     */
    private boolean isBlacklisted(String ip) {
        // 检查配置文件中的静态黑名单
        if (blacklistIps != null && blacklistIps.contains(ip)) {
            return true;
        }

        // 检查Redis中的动态黑名单
        Boolean blacklisted = (Boolean) redisTemplate.opsForValue().get(BLACKLIST_KEY_PREFIX + ip);
        if (blacklisted != null && blacklisted) {
            return true;
        }

        // 检查临时黑名单
        Boolean tempBlacklisted = (Boolean) redisTemplate.opsForValue().get(BLACKLIST_TEMP_KEY_PREFIX + ip);
        return tempBlacklisted != null && tempBlacklisted;
    }

    /**
     * 检查IP是否在白名单中
     */
    private boolean isWhitelisted(String ip) {
        // 如果白名单为空或未配置，则允许所有IP
        if (whitelistIps == null || whitelistIps.isEmpty() || whitelistIps.get(0).isEmpty()) {
            return true;
        }

        return whitelistIps.contains(ip);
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
        // 处理多个IP的情况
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
            if (requestUri.startsWith(path)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 将IP添加到临时黑名单
     * @param ip IP地址
     * @param minutes 封禁时长（分钟）
     */
    public void addToTemporaryBlacklist(String ip, int minutes) {
        redisTemplate.opsForValue().set(
            BLACKLIST_TEMP_KEY_PREFIX + ip,
            true,
            minutes,
            TimeUnit.MINUTES
        );
        logger.warn("IP {} temporarily blacklisted for {} minutes", ip, minutes);
    }

    /**
     * 增加IP的违规计数
     * @param ip IP地址
     * @return 当前违规次数
     */
    public long incrementViolationCount(String ip) {
        String key = BLOCK_COUNT_KEY_PREFIX + ip;
        Long count = redisTemplate.opsForValue().increment(key);
        if (count == 1) {
            redisTemplate.expire(key, 1, TimeUnit.HOURS);
        }
        return count;
    }

    /**
     * 清除IP的违规计数
     */
    public void clearViolationCount(String ip) {
        redisTemplate.delete(BLOCK_COUNT_KEY_PREFIX + ip);
    }
}
