package com.refund.root.domain.dto;

import com.refund.root.domain.RfUsers;

/**
 * 更新用户信息请求 DTO
 */
public class UpdateRequest
{
    private RfUsers user;
    private Integer updateType;

    public RfUsers getUser() {
        return user;
    }

    public void setUser(RfUsers user) {
        this.user = user;
    }

    public Integer getUpdateType() {
        return updateType;
    }

    public void setUpdateType(Integer updateType) {
        this.updateType = updateType;
    }

    @Override
    public String toString() {
        return "UpdateRequest{" +
                "user=" + user +
                ", updateType=" + updateType +
                '}';
    }
}
