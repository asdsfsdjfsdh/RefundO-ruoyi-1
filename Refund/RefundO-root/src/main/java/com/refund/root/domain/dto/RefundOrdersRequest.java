package com.refund.root.domain.dto;

import java.io.Serializable;
import java.util.List;

/**
 * 退款订单请求 DTO
 */
public class RefundOrdersRequest implements Serializable
{
    private static final long serialVersionUID = 1L;

    private List<OrdersResponse> orders;
    private Integer refundMethod;
    private String account;

    public RefundOrdersRequest() {
    }

    public RefundOrdersRequest(List<OrdersResponse> orders, Integer refundMethod, String account) {
        this.orders = orders;
        this.refundMethod = refundMethod;
        this.account = account;
    }

    public List<OrdersResponse> getOrders() {
        return orders;
    }

    public void setOrders(List<OrdersResponse> orders) {
        this.orders = orders;
    }

    public Integer getRefundMethod() {
        return refundMethod;
    }

    public void setRefundMethod(Integer refundMethod) {
        this.refundMethod = refundMethod;
    }

    public String getAccount() {
        return account;
    }

    public void setAccount(String account) {
        this.account = account;
    }

    @Override
    public String toString() {
        return "RefundOrdersRequest{" +
                "orders=" + orders +
                ", refundMethod='" + refundMethod + '\'' +
                ", account='" + account + '\'' +
                '}';
    }
}
