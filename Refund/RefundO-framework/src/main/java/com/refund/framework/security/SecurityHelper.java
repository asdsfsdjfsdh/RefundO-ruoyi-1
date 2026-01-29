package com.refund.framework.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * 安全工具类
 * 提供常见的安全操作方法
 */
@Component
public class SecurityHelper {

    private static final Logger logger = LoggerFactory.getLogger(SecurityHelper.class);

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    // 登录失败次数限制
    private static final String LOGIN_FAIL_COUNT_PREFIX = "security:login_fail:";
    private static final int MAX_LOGIN_FAIL_COUNT = 5;
    private static final int LOGIN_LOCK_TIME_MINUTES = 30;

    // 验证码错误次数限制
    private static final String CAPTCHA_FAIL_COUNT_PREFIX = "security:captcha_fail:";
    private static final int MAX_CAPTCHA_FAIL_COUNT = 10;
    private static final int CAPTCHA_LOCK_TIME_MINUTES = 60;

    /**
     * 记录登录失败
     * @param username 用户名
     * @return 是否需要锁定账户
     */
    public boolean recordLoginFailure(String username) {
        String key = LOGIN_FAIL_COUNT_PREFIX + username;
        Long count = redisTemplate.opsForValue().increment(key);

        if (count == 1) {
            redisTemplate.expire(key, LOGIN_LOCK_TIME_MINUTES, TimeUnit.MINUTES);
        }

        logger.warn("Login failure recorded for user: {}, count: {}", username, count);

        if (count >= MAX_LOGIN_FAIL_COUNT) {
            logger.warn("User {} locked due to too many login failures", username);
            return true;
        }

        return false;
    }

    /**
     * 清除登录失败记录
     * @param username 用户名
     */
    public void clearLoginFailures(String username) {
        String key = LOGIN_FAIL_COUNT_PREFIX + username;
        redisTemplate.delete(key);
        logger.info("Login failures cleared for user: {}", username);
    }

    /**
     * 检查账户是否被锁定
     * @param username 用户名
     * @return 是否被锁定
     */
    public boolean isAccountLocked(String username) {
        String key = LOGIN_FAIL_COUNT_PREFIX + username;
        Long count = (Long) redisTemplate.opsForValue().get(key);
        return count != null && count >= MAX_LOGIN_FAIL_COUNT;
    }

    /**
     * 获取账户剩余锁定时间（秒）
     * @param username 用户名
     * @return 剩余锁定时间，-1表示未锁定
     */
    public long getAccountLockTime(String username) {
        String key = LOGIN_FAIL_COUNT_PREFIX + username;
        Long ttl = redisTemplate.getExpire(key, TimeUnit.SECONDS);
        return ttl != null && ttl > 0 ? ttl : -1;
    }

    /**
     * 记录验证码错误
     * @param ip 客户端IP
     * @return 是否需要锁定IP
     */
    public boolean recordCaptchaFailure(String ip) {
        String key = CAPTCHA_FAIL_COUNT_PREFIX + ip;
        Long count = redisTemplate.opsForValue().increment(key);

        if (count == 1) {
            redisTemplate.expire(key, CAPTCHA_LOCK_TIME_MINUTES, TimeUnit.MINUTES);
        }

        logger.warn("Captcha failure recorded for IP: {}, count: {}", ip, count);

        if (count >= MAX_CAPTCHA_FAIL_COUNT) {
            logger.warn("IP {} locked due to too many captcha failures", ip);
            return true;
        }

        return false;
    }

    /**
     * 清除验证码错误记录
     * @param ip 客户端IP
     */
    public void clearCaptchaFailures(String ip) {
        String key = CAPTCHA_FAIL_COUNT_PREFIX + ip;
        redisTemplate.delete(key);
        logger.info("Captcha failures cleared for IP: {}", ip);
    }

    /**
     * 检查IP是否被验证码锁定
     * @param ip 客户端IP
     * @return 是否被锁定
     */
    public boolean isIpLockedByCaptcha(String ip) {
        String key = CAPTCHA_FAIL_COUNT_PREFIX + ip;
        Long count = (Long) redisTemplate.opsForValue().get(key);
        return count != null && count >= MAX_CAPTCHA_FAIL_COUNT;
    }

    /**
     * 检查密码强度
     * @param password 密码
     * @return 密码强度等级 (0-4)
     */
    public int checkPasswordStrength(String password) {
        if (password == null || password.isEmpty()) {
            return 0;
        }

        int strength = 0;

        // 长度检查
        if (password.length() >= 8) {
            strength++;
        }
        if (password.length() >= 12) {
            strength++;
        }

        // 复杂度检查
        boolean hasUpperCase = !password.equals(password.toLowerCase());
        boolean hasLowerCase = !password.equals(password.toUpperCase());
        boolean hasDigit = password.matches(".*\\d.*");
        boolean hasSpecialChar = !password.matches("[A-Za-z0-9]*");

        int complexityCount = 0;
        if (hasUpperCase) complexityCount++;
        if (hasLowerCase) complexityCount++;
        if (hasDigit) complexityCount++;
        if (hasSpecialChar) complexityCount++;

        if (complexityCount >= 3) {
            strength++;
        }
        if (complexityCount == 4) {
            strength++;
        }

        return Math.min(strength, 4);
    }

    /**
     * 生成安全的随机密码
     * @param length 密码长度
     * @return 随机密码
     */
    public String generateSecurePassword(int length) {
        String upperCase = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        String lowerCase = "abcdefghijklmnopqrstuvwxyz";
        String digits = "0123456789";
        String specialChars = "!@#$%^&*";

        String allChars = upperCase + lowerCase + digits + specialChars;
        StringBuilder password = new StringBuilder();

        for (int i = 0; i < length; i++) {
            int index = (int) (Math.random() * allChars.length());
            password.append(allChars.charAt(index));
        }

        return password.toString();
    }

    /**
     * 检测是否为恶意IP
     * 基于近期行为模式判断
     * @param ip IP地址
     * @return 是否为恶意IP
     */
    public boolean isMaliciousIp(String ip) {
        // 检查登录失败次数
        if (isAccountLocked(ip)) {
            return true;
        }

        // 检查验证码失败次数
        if (isIpLockedByCaptcha(ip)) {
            return true;
        }

        // 可以添加更多检测逻辑，如：
        // - 短时间内大量请求
        // - 尝试常见攻击路径
        // - 异常User-Agent等

        return false;
    }

    /**
     * 记录安全事件
     * @param eventType 事件类型
     * @param ip IP地址
     * @param username 用户名（可选）
     * @param details 事件详情
     */
    public void logSecurityEvent(String eventType, String ip, String username, String details) {
        logger.warn("Security Event - Type: {}, IP: {}, User: {}, Details: {}",
            eventType, ip, username, details);

        // 可以将安全事件保存到专门的数据库表中
        // 用于后续分析和审计
    }
}
