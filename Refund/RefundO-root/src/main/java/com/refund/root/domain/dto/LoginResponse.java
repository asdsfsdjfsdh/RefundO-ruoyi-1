package com.refund.root.domain.dto;

import com.refund.root.domain.RfUsers;

/**
 * 登录响应 DTO
 */
public class LoginResponse
{
    private String token;
    private RfUsers user;

    public LoginResponse() {
    }

    public LoginResponse(String token, RfUsers user) {
        this.token = token;
        this.user = user;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public RfUsers getUser() {
        return user;
    }

    public void setUser(RfUsers user) {
        this.user = user;
    }

    @Override
    public String toString() {
        return "LoginResponse{" +
                "token='" + token + '\'' +
                ", user=" + user +
                '}';
    }
}
