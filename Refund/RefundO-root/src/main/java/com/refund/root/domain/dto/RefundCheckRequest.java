package com.refund.root.domain.dto;

import java.io.Serializable;
import java.util.List;

/**
 * 退款检查请求 DTO
 */
public class RefundCheckRequest implements Serializable
{
    private static final long serialVersionUID = 1L;

    private List<OrdersResponse> orders;

    public RefundCheckRequest() {
    }

    public RefundCheckRequest(List<OrdersResponse> orders) {
        this.orders = orders;
    }

    public List<OrdersResponse> getOrders() {
        return orders;
    }

    public void setOrders(List<OrdersResponse> orders) {
        this.orders = orders;
    }

    @Override
    public String toString() {
        return "RefundCheckRequest{" +
                "orders=" + orders +
                '}';
    }
}
