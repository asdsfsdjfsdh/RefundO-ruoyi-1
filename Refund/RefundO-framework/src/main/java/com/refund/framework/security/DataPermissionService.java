package com.refund.framework.security;

import com.refund.common.core.domain.entity.SysUser;
import com.refund.common.core.domain.model.LoginUser;
import com.refund.common.utils.SecurityUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 数据权限服务
 * 实现行级数据权限控制
 */
@Service
public class DataPermissionService {

    /**
     * 获取当前用户可访问的用户ID列表
     * 用于实现数据级权限控制
     */
    public List<Long> getAccessibleUserIds() {
        try {
            LoginUser loginUser = SecurityUtils.getLoginUser();
            SysUser currentUser = loginUser.getUser();

            // 如果是管理员，可以访问所有数据
            if (isAdmin(currentUser)) {
                return null; // null表示不限制
            }

            // 普通用户只能访问自己的数据
            List<Long> userIds = new ArrayList<>();
            userIds.add(currentUser.getUserId());
            return userIds;

        } catch (Exception e) {
            // 未登录用户，返回空列表
            return new ArrayList<>();
        }
    }

    /**
     * 检查当前用户是否有权限访问指定用户的数据
     */
    public boolean hasAccessToUserData(Long targetUserId) {
        try {
            LoginUser loginUser = SecurityUtils.getLoginUser();
            SysUser currentUser = loginUser.getUser();

            // 管理员可以访问所有数据
            if (isAdmin(currentUser)) {
                return true;
            }

            // 普通用户只能访问自己的数据
            return currentUser.getUserId().equals(targetUserId);

        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 检查当前用户是否有权限访问指定订单的数据
     */
    public boolean hasAccessToOrderData(Long orderUserId) {
        return hasAccessToUserData(orderUserId);
    }

    /**
     * 检查当前用户是否有权限访问指定退款申请的数据
     */
    public boolean hasAccessToRefundData(Long refundUserId) {
        try {
            LoginUser loginUser = SecurityUtils.getLoginUser();
            SysUser currentUser = loginUser.getUser();

            // 管理员可以访问所有退款数据
            if (isAdmin(currentUser)) {
                return true;
            }

            // 普通用户只能访问自己的退款数据
            return currentUser.getUserId().equals(refundUserId);

        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 检查当前用户是否为管理员
     */
    public boolean isAdmin(SysUser user) {
        if (user == null) {
            return false;
        }

        // 检查用户是否为管理员角色
        // 这里假设管理员角色ID为1，实际情况需要根据系统调整
        return user.getRoles() != null &&
               user.getRoles().stream()
                   .anyMatch(role -> "admin".equalsIgnoreCase(role.getRoleKey()) ||
                                     "管理员".equals(role.getRoleName()) ||
                                     role.getRoleId() == 1);
    }

    /**
     * 检查当前用户是否为管理员
     */
    public boolean isCurrentUserAdmin() {
        try {
            LoginUser loginUser = SecurityUtils.getLoginUser();
            return isAdmin(loginUser.getUser());
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 获取数据权限过滤SQL片段
     * 用于在MyBatis XML中实现数据权限过滤
     */
    public String getDataPermissionSql(String userIdColumn) {
        List<Long> accessibleUserIds = getAccessibleUserIds();

        if (accessibleUserIds == null) {
            return ""; // 管理员，不需要过滤
        }

        if (accessibleUserIds.isEmpty()) {
            return "AND 1=0"; // 无权限访问任何数据
        }

        StringBuilder sql = new StringBuilder(" AND (");
        for (int i = 0; i < accessibleUserIds.size(); i++) {
            if (i > 0) {
                sql.append(" OR ");
            }
            sql.append(userIdColumn).append(" = ").append(accessibleUserIds.get(i));
        }
        sql.append(")");

        return sql.toString();
    }
}
