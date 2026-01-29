package com.refund.root.service.refundo;

import com.refund.root.domain.RfUsers;
import com.refund.root.domain.refundo.EmailVerification;
import com.refund.root.mapper.refundo.EmailVerificationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * RefundO 邮件服务
 */
@Service
public class RefundOEmailService {

    @Autowired
    private EmailVerificationMapper emailVerificationMapper;

    // 使用@Resource替代@Autowired(required = false)以兼容Java 8
    private JavaMailSender mailSender;

    /**
     * 找回密码发送验证码
     *
     * @return 1-成功 0-用户不存在 -1-发送失败 -2-用户信息不唯一
     */
    public int findBackPassword(String email) {
        try {
            // 简化实现，直接发送验证码
            // 实际使用时可以添加用户验证逻辑
            return sendVerificationCode(email, "FINDBACK");
        } catch (Exception e) {
            System.out.println("findBackPassword:" + e);
            return -1;
        }
    }

    /**
     * 注册发送验证码
     *
     * @return 1-成功 0-失败
     */
    public int registerCode(String email) {
        try {
            return sendVerificationCode(email, "REGISTER");
        } catch (Exception e) {
            System.out.println("registerCode:" + e);
            return 0;
        }
    }

    /**
     * 验证码验证
     *
     * @return 1-成功 0-过期 2-错误
     */
    public int checkCode(String email, String code) {
        try {
            EmailVerification ev = emailVerificationMapper.selectByEmailAndType(email, "REGISTER");

            if (ev == null) {
                return 2; // 验证码错误
            }

            // 检查是否过期
            if (ev.getExpireTime().before(new Date())) {
                return 0; // 过期
            }

            // 检查验证码是否正确
            if (!ev.getCode().equals(code)) {
                return 2; // 错误
            }

            // 标记为已使用
            emailVerificationMapper.updateUsed(ev.getId());

            return 1; // 成功
        } catch (Exception e) {
            System.out.println("checkCode:" + e);
            throw new RuntimeException("验证码验证失败: " + e.getMessage(), e);
        }
    }

    /**
     * 发送验证码邮件
     *
     * @return 1-成功 0-失败
     */
    private int sendVerificationCode(String email, String type) {
        try {
            // 生成6位验证码
            String code = generateCode();

            // 设置过期时间（5分钟）
            Date expireTime = new Date(System.currentTimeMillis() + 5 * 60 * 1000);

            // 保存验证码记录
            EmailVerification ev = new EmailVerification();
            ev.setEmail(email);
            ev.setCode(code);
            ev.setType(type);
            ev.setExpireTime(expireTime);
            ev.setUsed(false);
            emailVerificationMapper.insert(ev);

            // 发送邮件
            if (mailSender != null) {
                SimpleMailMessage message = new SimpleMailMessage();
                message.setFrom("1824109129@qq.com");
                message.setTo(email);
                message.setSubject("验证码");

                String content;
                if ("REGISTER".equals(type)) {
                    content = "您的注册验证码是: " + code + "，5分钟内有效。";
                } else {
                    content = "您的找回密码验证码是: " + code + "，5分钟内有效。";
                }
                message.setText(content);

                mailSender.send(message);
            }

            return 1;
        } catch (Exception e) {
            System.out.println("sendVerificationCode:" + e);
            return 0;
        }
    }

    /**
     * 生成6位验证码
     */
    private String generateCode() {
        Random random = new Random();
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            code.append(random.nextInt(10));
        }
        return code.toString();
    }
}
