package com.refund.root.controller.api;

import com.refund.common.annotation.Anonymous;
import com.refund.common.core.domain.AjaxResult;
import com.refund.common.core.controller.BaseController;
import com.refund.common.core.domain.entity.SysUser;
import com.refund.common.core.domain.model.LoginUser;
import com.refund.common.utils.SecurityUtils;
import com.refund.framework.web.service.TokenService;
import com.refund.root.domain.RfUsers;
import com.refund.root.domain.dto.LoginRequest;
import com.refund.root.domain.dto.LoginResponse;
import com.refund.root.domain.dto.UpdateRequest;
import com.refund.root.service.refundo.RefundOUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * RefundO 用户管理 API Controller
 * 保持与 RefundO 项目相同的接口路径和响应格式
 * 路径前缀: /api/user
 */
@RestController
@RequestMapping("/api/user")
public class RefundOUserController extends BaseController {

    @Autowired
    private RefundOUserService refundOUserService;

    @Autowired
    private TokenService tokenService;

    /**
     * 用户注册
     * POST /api/user/register
     */
    @Anonymous
    @PostMapping("/register")
    public AjaxResult registerUser(@RequestBody RfUsers request) {
        try {
            logger.info("用户注册请求: {}", request.getUsername());

            if (refundOUserService.findUserRegister(request.getUsername(), request.getEmail())) {
                return AjaxResult.error("用户名已被使用或该邮箱已被绑定");
            }

            boolean success = refundOUserService.registerUser(request);
            if (success) {
                return AjaxResult.success("注册成功");
            } else {
                return AjaxResult.error("注册失败");
            }
        } catch (Exception e) {
            logger.error("用户注册失败", e);
            return AjaxResult.error("服务器内部错误");
        }
    }

    /**
     * 用户登录
     * POST /api/user/login
     */
    @Anonymous
    @PostMapping("/login")
    public AjaxResult loginUser(@RequestBody LoginRequest request) {
        try {
            logger.info("用户登录请求: {}", request.getName());

            RfUsers loginResult = refundOUserService.loginUser(request);
            if (loginResult == null) {
                Map<String, Object> response = new HashMap<>();
                response.put("message", "用户名或密码错误");
                response.put("result", null);
                return AjaxResult.success(response);
            }

            // 创建 ruoyi 的 LoginUser 对象
            LoginUser loginUser = getLoginUser(loginResult);

            // 生成 token
            String token = tokenService.createToken(loginUser);

            LoginResponse loginResponse = new LoginResponse(token, loginResult);

            Map<String, Object> response = new HashMap<>();
            response.put("message", "登录成功");
            response.put("result", loginResponse);

            return AjaxResult.success(response);
        } catch (Exception e) {
            logger.error("用户登录失败", e);
            return AjaxResult.error("登录服务异常");
        }
    }

    private static LoginUser getLoginUser(RfUsers loginResult) {
        SysUser sysUser = new SysUser();
        sysUser.setUserId(loginResult.getUserId());
        sysUser.setUserName(loginResult.getUsername());
        sysUser.setPassword(loginResult.getPassword());
        sysUser.setEmail(loginResult.getEmail());
        sysUser.setPhonenumber(loginResult.getPhoneNumber());
        sysUser.setStatus(loginResult.getUserStatus() != null ? String.valueOf(loginResult.getUserStatus()) : "0");

        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(sysUser.getUserId());
        loginUser.setUser(sysUser);
        return loginUser;
    }

    /**
     * 更新用户信息
     * POST /api/user/update
     */
    @PostMapping("/update")
    public AjaxResult updateUser(@RequestBody UpdateRequest request) {
        try {
            logger.info("更新用户信息请求: updateType={}", request.getUpdateType());

            // 获取当前登录用户ID (从 ruoyi 的 SecurityContextHolder)
            Long userId;
            try {
                userId = SecurityUtils.getUserId();
            } catch (Exception e) {
                return AjaxResult.error("用户未登录");
            }

            RfUsers requestUser;

            if (request.getUpdateType() == 2) {
                // 修改密码时通过邮箱查找用户
                requestUser = refundOUserService.findByEmail(request.getUser().getEmail());
            } else {
                requestUser = refundOUserService.findByUIDUser(userId);
            }

            if (requestUser == null) {
                return AjaxResult.error("用户不存在");
            }

            // 将 userId 设置到 request 对象中
            request.getUser().setUserId(userId);

            switch (request.getUpdateType()) {
                // 更改用户名
                case 1:
                    if (refundOUserService.findUser(request.getUser().getUsername()) != null) {
                        Map<String, Object> response = new HashMap<>();
                        response.put("message", "用户名已被使用");
                        response.put("result", null);
                        return AjaxResult.success(response);
                    } else {
                        requestUser.setUsername(request.getUser().getUsername());
                        RfUsers user1 = refundOUserService.updateUserName(requestUser);
                        return AjaxResult.success("更新用户名成功", user1);
                    }

                // 更改密码
                case 2:
                    requestUser.setPassword(request.getUser().getPassword());
                    RfUsers user2 = refundOUserService.updatePwd(requestUser);
                    return AjaxResult.success("更新密码成功", user2);

                // 更新邮箱
                case 3:
                    if (refundOUserService.findUserEmail(request.getUser()) != null) {
                        Map<String, Object> response = new HashMap<>();
                        response.put("message", "邮箱已被使用");
                        response.put("result", null);
                        return AjaxResult.success(response);
                    } else {
                        requestUser.setEmail(request.getUser().getEmail());
                        RfUsers user3 = refundOUserService.updateEmail(requestUser);
                        return AjaxResult.success("更新邮箱成功", user3);
                    }

                // 更新手机号
                case 4:
                    requestUser.setPhoneNumber(request.getUser().getPhoneNumber());
                    RfUsers user4 = refundOUserService.updatePhoneNumber(requestUser);
                    return AjaxResult.success("更新手机号成功", user4);

                // 更新余额
                case 5:
                    requestUser.setBalance(request.getUser().getBalance());
                    RfUsers user5 = refundOUserService.updateAmountSum(requestUser);
                    return AjaxResult.success("更新余额成功", user5);

                // 更新SankMoney
                case 6:
                    requestUser.setSangke(request.getUser().getSangke());
                    RfUsers user6 = refundOUserService.updateSankMoney(requestUser);
                    return AjaxResult.success("更新SankMoney成功", user6);

                // 更新WAVE
                case 7:
                    requestUser.setWave(request.getUser().getWave());
                    RfUsers user7 = refundOUserService.updateWAVE(requestUser);
                    return AjaxResult.success("更新WAVE成功", user7);

                default:
                    return AjaxResult.error("非法操作");
            }
        } catch (Exception e) {
            logger.error("更新用户信息失败", e);
            return AjaxResult.error("更新服务异常");
        }
    }

    /**
     * 验证邮箱密码
     * POST /api/user/check
     */
    @PostMapping("/check")
    public AjaxResult checkEmailAndPassword(@RequestBody Map<String, String> request) {
        try {
            String email = request.get("email");
            String password = request.get("password");

            Long userId;
            try {
                userId = SecurityUtils.getUserId();
            } catch (Exception e) {
                return AjaxResult.error("用户未登录");
            }

            RfUsers user = refundOUserService.findByUIDUser(userId);

            if (user == null || !user.getEmail().equals(email) || !refundOUserService.matchesPassword(password, user.getPassword())) {
                return AjaxResult.error("邮箱或密码错误");
            }

            return AjaxResult.success("验证通过");
        } catch (Exception e) {
            logger.error("验证邮箱密码失败", e);
            return AjaxResult.error("验证服务异常");
        }
    }

    /**
     * 获取用户信息
     * POST /api/user/info
     */
    @PostMapping("/info")
    public AjaxResult getUserInfo() {
        try {
            Long userId;
            try {
                userId = SecurityUtils.getUserId();
            } catch (Exception e) {
                return AjaxResult.error("用户未登录");
            }

            logger.info("获取用户信息: userId={}", userId);

            RfUsers user = refundOUserService.findByUIDUser(userId);

            Map<String, Object> response = new HashMap<>();
            response.put("message", "获取用户信息成功");
            response.put("result", user);

            return AjaxResult.success(response);
        } catch (Exception e) {
            logger.error("获取用户信息失败", e);
            return AjaxResult.error("获取用户信息服务异常");
        }
    }
}
