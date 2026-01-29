package com.refund.common.utils;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import com.refund.common.utils.spring.SpringUtils;

/**
 * 获取i18n资源文件
 *
 * @author ruoyi
 */
public class MessageUtils
{
    /**
     * 根据消息键获取消息
     *
     * @param code 消息键
     * @return 获取国际化翻译值
     */
    public static String message(String code)
    {
        MessageSource messageSource = SpringUtils.getBean(MessageSource.class);
        return messageSource.getMessage(code, null, LocaleContextHolder.getLocale());
    }

    /**
     * 根据消息键和参数 获取消息 委托给spring messageSource
     *
     * @param code 消息键
     * @param args 参数
     * @return 获取国际化翻译值
     */
    public static String message(String code, Object... args)
    {
        MessageSource messageSource = SpringUtils.getBean(MessageSource.class);
        return messageSource.getMessage(code, args, LocaleContextHolder.getLocale());
    }

    /**
     * 获取模块标题
     * 用于@Log注解的title属性
     *
     * @param moduleKey 模块键，如 "user", "role", "dept" 等
     * @return 模块标题
     */
    public static String getModuleTitle(String moduleKey)
    {
        return message("module." + moduleKey);
    }

    /**
     * 获取操作类型
     * 用于@Log注解，组合模块标题和操作类型
     *
     * @param moduleKey 模块键
     * @param operationKey 操作键
     * @return 完整的操作标题
     */
    public static String getOperationTitle(String moduleKey, String operationKey)
    {
        String module = message("module." + moduleKey);
        String operation = message("operation." + operationKey);
        return module + " - " + operation;
    }
}
