package com.refund.root.controller.api;

import com.refund.common.core.domain.AjaxResult;
import com.refund.common.core.controller.BaseController;
import com.refund.root.service.refundo.AsyncEmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * RefundO 邮件验证 API Controller
 * 路径前缀: /api/email
 * 性能优化：使用异步邮件发送
 */
@RestController
@RequestMapping("/api/email")
public class RefundOEmailController extends BaseController {

    @Autowired
    private AsyncEmailService asyncEmailService;

    /**
     * 找回密码发送验证码
     * GET /api/email/findback
     * 性能优化：异步发送邮件，立即返回响应
     */
    @GetMapping("/findback")
    public AjaxResult findBackPassword(@RequestParam String email) {
        try {
            logger.info("找回密码: email={}", email);

            // 异步发送邮件，不阻塞主线程
            asyncEmailService.sendFindBackPasswordAsync(email);

            // 立即返回响应，提升用户体验
            return AjaxResult.success("验证码已发送至您的邮箱，请查收（如未收到，请稍等片刻或检查垃圾邮件）");

        } catch (Exception e) {
            logger.error("找回密码失败", e);
            return AjaxResult.error("邮件服务暂时不可用，请稍后重试");
        }
    }

    /**
     * 注册发送验证码
     * GET /api/email/registerCode
     * 性能优化：异步发送邮件，立即返回响应
     */
    @GetMapping("/registerCode")
    public AjaxResult registerCode(@RequestParam String email) {
        try {
            logger.info("注册验证码: email={}", email);

            // 异步发送邮件，不阻塞主线程
            asyncEmailService.sendRegisterCodeAsync(email);

            // 立即返回响应，提升用户体验
            return AjaxResult.success("验证码已发送至您的邮箱，请查收（如未收到，请稍等片刻或检查垃圾邮件）");

        } catch (Exception e) {
            logger.error("注册验证码失败", e);
            return AjaxResult.error("邮件服务暂时不可用，请稍后重试");
        }
    }

    /**
     * 验证验证码
     * GET /api/email/checkCode
     */
    @GetMapping("/checkCode")
    public AjaxResult checkCode(@RequestParam String email, @RequestParam String code) {
        try {
            logger.info("验证验证码: email={}, code={}", email, code);
            int result = asyncEmailService.checkCode(email, code);

            if (result == 1) {
                return AjaxResult.success("验证码验证成功");
            } else if (result == 0) {
                return AjaxResult.error("验证码已过期，请重新获取", 410);
            } else if (result == 2) {
                return AjaxResult.error("验证码错误，请重新输入", 411);
            } else {
                return AjaxResult.error("未知错误，请稍后重试");
            }
        } catch (Exception e) {
            logger.error("验证验证码失败", e);
            return AjaxResult.error("验证码服务暂时不可用，请稍后重试");
        }
    }
}
