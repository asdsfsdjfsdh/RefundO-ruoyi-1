package com.refund.root.domain.dto;

import java.io.Serializable;

/**
 * 管理员订单响应 DTO
 */
public class AdminOrdersResponse implements Serializable
{
    private static final long serialVersionUID = 1L;

    private Long Uid;
    private String name;
    private String email;
    private String cardnumber;
    private OrdersResponse ordersResponse;

    public AdminOrdersResponse() {
    }

    public AdminOrdersResponse(Long uid, String name, String email, String cardnumber, OrdersResponse ordersResponse) {
        Uid = uid;
        this.name = name;
        this.email = email;
        this.cardnumber = cardnumber;
        this.ordersResponse = ordersResponse;
    }

    public Long getUid() {
        return Uid;
    }

    public void setUid(Long uid) {
        Uid = uid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCardnumber() {
        return cardnumber;
    }

    public void setCardnumber(String cardnumber) {
        this.cardnumber = cardnumber;
    }

    public OrdersResponse getOrdersResponse() {
        return ordersResponse;
    }

    public void setOrdersResponse(OrdersResponse ordersResponse) {
        this.ordersResponse = ordersResponse;
    }

    @Override
    public String toString() {
        return "AdminOrdersResponse{" +
                "Uid=" + Uid +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", cardnumber='" + cardnumber + '\'' +
                ", ordersResponse=" + ordersResponse +
                '}';
    }
}
