package com.refund.common.annotation;

import java.lang.annotation.*;

/**
 * 数据权限注解
 * 用于标记需要进行数据权限过滤的方法
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface DataPermission {

    /**
     * 用户ID列名
     * 用于在SQL中过滤数据
     */
    String userColumn() default "user_id";

    /**
     * 是否启用数据权限过滤
     */
    boolean enabled() default true;

    /**
     * 权限类型
     */
    PermissionType value() default PermissionType.SELF;

    /**
     * 数据权限类型
     */
    enum PermissionType {
        /**
         * 只能查看自己的数据
         */
        SELF,

        /**
         * 可以查看部门内数据
         */
        DEPARTMENT,

        /**
         * 可以查看所有数据（管理员）
         */
        ALL,

        /**
         * 自定义权限
         */
        CUSTOM
    }
}
