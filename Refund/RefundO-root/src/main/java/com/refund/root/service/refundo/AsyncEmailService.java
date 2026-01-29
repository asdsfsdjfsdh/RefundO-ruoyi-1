package com.refund.root.service.refundo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * 异步邮件发送服务
 * 提升邮件发送性能，不阻塞主业务
 */
@Service
public class AsyncEmailService {

    private static final Logger logger = LoggerFactory.getLogger(AsyncEmailService.class);

    @Autowired
    private RefundOEmailService emailService;

    /**
     * 异步发送注册验证码邮件
     */
    @Async("emailExecutor")
    public void sendRegisterCodeAsync(String email) {
        try {
            logger.info("开始异步发送注册验证码邮件: {}", email);
            int result = emailService.registerCode(email);
            if (result == 1) {
                logger.info("注册验证码邮件发送成功: {}", email);
            } else {
                logger.warn("注册验证码邮件发送失败: {}", email);
            }
        } catch (Exception e) {
            logger.error("异步发送注册验证码邮件失败: {}", email, e);
        }
    }

    /**
     * 异步发送找回密码验证码邮件
     */
    @Async("emailExecutor")
    public void sendFindBackPasswordAsync(String email) {
        try {
            logger.info("开始异步发送找回密码验证码邮件: {}", email);
            int result = emailService.findBackPassword(email);
            if (result == 1) {
                logger.info("找回密码验证码邮件发送成功: {}", email);
            } else {
                logger.warn("找回密码验证码邮件发送失败: {}", email);
            }
        } catch (Exception e) {
            logger.error("异步发送找回密码验证码邮件失败: {}", email, e);
        }
    }

    /**
     * 验证验证码（同步方法）
     */
    public int checkCode(String email, String code) {
        try {
            return emailService.checkCode(email, code);
        } catch (Exception e) {
            logger.error("验证验证码失败: {}", email, e);
            throw e;
        }
    }
}
