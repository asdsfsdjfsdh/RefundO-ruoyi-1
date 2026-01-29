// ============================================
// 国际化使用示例 - SysUserController.java
// ============================================

package com.refund.web.controller.system;

import com.refund.common.utils.MessageUtils;

/**
 * 用户控制器 - 国际化替换示例
 */
public class SysUserController {

    // ==========================================
    // 示例1: 导出文件名国际化
    // ==========================================

    // 之前（硬编码）:
    // @Log(title = "用户管理", businessType = BusinessType.EXPORT)
    // public void export(HttpServletResponse response) {
    //     util.exportExcel(response, list, "用户数据");
    // }

    // 之后（国际化）:
    @Log(title = "用户管理", businessType = BusinessType.EXPORT)
    public void export(HttpServletResponse response) {
        util.exportExcel(response, list, MessageUtils.message("export.user.data"));
    }

    // ==========================================
    // 示例2: 导入模板名称国际化
    // ==========================================

    // 之前:
    // util.importTemplateExcel(response, "用户数据");

    // 之后:
    public void importTemplate(HttpServletResponse response) {
        util.importTemplateExcel(response, MessageUtils.message("export.user.data"));
    }

    // ==========================================
    // 示例3: 错误消息国际化
    // ==========================================

    // 之前:
    // return AjaxResult.error("用户不存在");

    // 之后:
    if (user == null) {
        return AjaxResult.error(MessageUtils.message("prompt.user.notexist"));
    }

    // ==========================================
    // 示例4: 带参数的消息国际化
    // ==========================================

    // 之前:
    // String msg = "密码输入错误" + count + "次";

    // 之后:
    String msg = MessageUtils.message("user.password.retry.limit.count", count);

    // ==========================================
    // 示例5: 复杂的消息参数
    // ==========================================

    // 使用多个参数
    String errorMsg = MessageUtils.message("user.password.retry.limit.exceed",
        count, lockTime);
}

// ============================================
// 国际化使用示例 - CacheController.java
// ============================================

package com.refund.web.controller.monitor;

import com.refund.common.utils.MessageUtils;

/**
 * 缓存控制器 - 国际化替换示例
 */
public class CacheController {

    // 之前（硬编码）:
    // caches.add(new SysCache(CacheConstants.LOGIN_TOKEN_KEY, "用户信息"));
    // caches.add(new SysCache(CacheConstants.SYS_CONFIG_KEY, "配置信息"));
    // caches.add(new SysCache(CacheConstants.SYS_DICT_KEY, "数据字典"));
    // caches.add(new SysCache(CacheConstants.CAPTCHA_CODE_KEY, "验证码"));

    // 之后（国际化）:
    public List<SysCache> getCaches() {
        List<SysCache> caches = new ArrayList<>();
        caches.add(new SysCache(CacheConstants.LOGIN_TOKEN_KEY,
            MessageUtils.message("cache.login_token")));
        caches.add(new SysCache(CacheConstants.SYS_CONFIG_KEY,
            MessageUtils.message("cache.sys_config")));
        caches.add(new SysCache(CacheConstants.SYS_DICT_KEY,
            MessageUtils.message("cache.sys_dict")));
        caches.add(new SysCache(CacheConstants.CAPTCHA_CODE_KEY,
            MessageUtils.message("cache.captcha_code")));
        caches.add(new SysCache(CacheConstants.REPEAT_SUBMIT_KEY,
            MessageUtils.message("cache.repeat_submit")));
        caches.add(new SysCache(CacheConstants.RATE_LIMIT_KEY,
            MessageUtils.message("cache.rate_limit")));
        caches.add(new SysCache(CacheConstants.PWD_ERR_CNT_KEY,
            MessageUtils.message("cache.pwd_err_cnt")));
        return caches;
    }
}

// ============================================
// 国际化使用示例 - TestController.java (Swagger)
// ============================================

package com.refund.web.controller.tool;

import com.refund.common.utils.MessageUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;

/**
 * 测试控制器 - Swagger国际化示例
 */
@Api("用户信息管理")
public class TestController {

    // ==========================================
    // 方式1: 保持硬编码（推荐用于Swagger）
    // ==========================================

    // Swagger的注解通常会保持硬编码，因为：
    // 1. API文档通常以一种语言提供
    // 2. 某些Swagger版本不支持SpEL表达式
    // 3. 硬编码更清晰易读

    @ApiOperation("获取用户列表")
    public R<List<User>> list() {
        return R.success(userService.listUsers());
    }

    @ApiOperation("获取用户详细")
    @ApiParam(value = "用户ID", required = true)
    public R<User> getInfo(Long userId) {
        return R.success(userService.selectUserById(userId));
    }

    // ==========================================
    // 方式2: 使用国际化（如果需要支持多语言API文档）
    // ==========================================

    // 注意：这种方式需要Swagger支持SpEL表达式
    // 如果不支持，建议保持硬编码或使用常量

    @ApiOperation(value = "#{@messageUtils.message('api.user.list')}")
    @ApiParam(value = "#{@messageUtils.message('swagger.field.username')}")
    public R<User> getUserByUsername(String username) {
        return R.success(userService.selectUserByUsername(username));
    }
}

// ============================================
// 国际化使用示例 - CommonController.java
// ============================================

package com.refund.web.controller.common;

import com.refund.common.utils.MessageUtils;

/**
 * 通用控制器 - 文件下载国际化示例
 */
public class CommonController {

    // 之前:
    // log.error("下载文件失败", e);

    // 之后:
    @GetMapping("download/resource")
    public void downloadResource(HttpServletResponse response) {
        try {
            // ... 文件下载逻辑
        } catch (Exception e) {
            log.error(MessageUtils.message("prompt.file.download.error"), e);
        }
    }
}
