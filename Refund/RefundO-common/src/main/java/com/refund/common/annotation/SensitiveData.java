package com.refund.common.annotation;

import java.lang.annotation.*;

/**
 * 敏感数据注解
 * 标记需要脱敏的字段
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface SensitiveData {

    /**
     * 脱敏类型
     */
    SensitiveType value() default SensitiveType.DEFAULT;

    /**
     * 自定义脱敏规则
     */
    String pattern() default "";

    /**
     * 敏感数据类型枚举
     */
    enum SensitiveType {
        /**
         * 默认（全部隐藏）
         */
        DEFAULT,

        /**
         * 手机号（中间4位隐藏）
         */
        PHONE_NUMBER,

        /**
         * 身份证号（中间8位隐藏）
         */
        ID_CARD,

        /**
         * 邮箱（@前保留前3位）
         */
        EMAIL,

        /**
         * 银行卡号（中间8位隐藏）
         */
        BANK_CARD,

        /**
         * 密码（全部隐藏）
         */
        PASSWORD,

        /**
         * 姓名（第一个字显示）
         */
        CHINESE_NAME,

        /**
         * 地址（详细地址隐藏）
         */
        ADDRESS
    }
}
