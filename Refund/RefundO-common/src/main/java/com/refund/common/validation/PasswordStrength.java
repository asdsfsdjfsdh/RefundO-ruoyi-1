package com.refund.common.validation;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.*;

/**
 * 密码强度验证注解
 */
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Constraint(validatedBy = PasswordStrengthValidator.class)
public @interface PasswordStrength {

    String message() default "密码强度不足";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    /**
     * 最小长度
     */
    int minLength() default 8;

    /**
     * 最大长度
     */
    int maxLength() default 20;

    /**
     * 是否需要大写字母
     */
    boolean requireUppercase() default true;

    /**
     * 是否需要小写字母
     */
    boolean requireLowercase() default true;

    /**
     * 是否需要数字
     */
    boolean requireDigit() default true;

    /**
     * 是否需要特殊字符
     */
    boolean requireSpecialChar() default false;
}
