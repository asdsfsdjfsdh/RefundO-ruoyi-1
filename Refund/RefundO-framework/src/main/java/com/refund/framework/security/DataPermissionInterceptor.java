package com.refund.framework.security;

import com.refund.common.annotation.DataPermission;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 数据权限服务
 * 简化版实现，不使用AOP
 */
@Service
public class DataPermissionInterceptor {

    private static final Logger logger = LoggerFactory.getLogger(DataPermissionInterceptor.class);

    /**
     * 数据权限线程局部变量
     * 用于在MyBatis拦截器中获取数据权限信息
     */
    private static final ThreadLocal<Map<String, Object>> DATA_PERMISSION_CONTEXT = new ThreadLocal<>();

    /**
     * 设置数据权限上下文
     */
    public static void setDataPermissionContext(String userColumn, DataPermission.PermissionType permissionType) {
        Map<String, Object> context = new HashMap<>();
        context.put("userColumn", userColumn);
        context.put("permissionType", permissionType);
        DATA_PERMISSION_CONTEXT.set(context);
    }

    /**
     * 获取数据权限上下文
     */
    public static Map<String, Object> getDataPermissionContext() {
        return DATA_PERMISSION_CONTEXT.get();
    }

    /**
     * 清除数据权限上下文
     */
    public static void clearDataPermissionContext() {
        DATA_PERMISSION_CONTEXT.remove();
    }

    /**
     * 检查用户是否有权限访问指定数据
     */
    public static boolean hasAccess(Long currentUserId, Long targetUserId) {
        // 简化实现：管理员可以访问所有数据，普通用户只能访问自己的数据
        // 实际使用时可以从 SecurityUtils 获取当前用户信息
        return currentUserId != null && currentUserId.equals(targetUserId);
    }

    /**
     * 获取用户可访问的用户ID列表
     * @param currentUserId 当前用户ID
     * @param isAdmin 是否为管理员
     * @return 可访问的用户ID列表，null表示不限制
     */
    public static java.util.List<Long> getAccessibleUserIds(Long currentUserId, boolean isAdmin) {
        if (isAdmin) {
            return null; // 管理员可以访问所有数据
        }

        // 普通用户只能访问自己的数据
        java.util.List<Long> userIds = new java.util.ArrayList<>();
        userIds.add(currentUserId);
        return userIds;
    }
}
