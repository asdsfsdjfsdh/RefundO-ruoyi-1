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

    public RefundOrdersRequest() {
    }

    public RefundOrdersRequest(List<OrdersResponse> orders, Integer refundMethod) {
        this.orders = orders;
        this.refundMethod = refundMethod;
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

    @Override
    public String toString() {
        return "RefundOrdersRequest{" +
                "orders=" + orders +
                ", refundMethod='" + refundMethod + '\'' +
                '}';
    }
}
