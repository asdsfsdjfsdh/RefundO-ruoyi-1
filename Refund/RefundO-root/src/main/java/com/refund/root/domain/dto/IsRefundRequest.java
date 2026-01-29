package com.refund.root.domain.dto;

import java.io.Serializable;

/**
 * 是否退款请求 DTO
 */
public class IsRefundRequest implements Serializable
{
    private static final long serialVersionUID = 1L;

    private boolean isRefund;

    public IsRefundRequest() {
    }

    public IsRefundRequest(boolean isRefund) {
        this.isRefund = isRefund;
    }

    public boolean getIsRefund() {
        return isRefund;
    }

    public void setIsRefund(boolean isRefund) {
        this.isRefund = isRefund;
    }

    @Override
    public String toString() {
        return "IsRefundRequest{" +
                "isRefund=" + isRefund +
                '}';
    }
}
