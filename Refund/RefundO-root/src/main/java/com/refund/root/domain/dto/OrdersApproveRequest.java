package com.refund.root.domain.dto;

import com.refund.root.domain.refundo.RefundOrder;
import java.io.Serializable;

/**
 * 订单审批请求 DTO
 */
public class OrdersApproveRequest implements Serializable
{
    private static final long serialVersionUID = 1L;

    private RefundOrder refunds;
    private boolean approveType;

    public OrdersApproveRequest() {
    }

    public OrdersApproveRequest(RefundOrder refunds, boolean approveType) {
        this.refunds = refunds;
        this.approveType = approveType;
    }

    public RefundOrder getRefunds() {
        return refunds;
    }

    public void setRefunds(RefundOrder refunds) {
        this.refunds = refunds;
    }

    public boolean getApproveType() {
        return approveType;
    }

    public void setApproveType(boolean approveType) {
        this.approveType = approveType;
    }

    @Override
    public String toString() {
        return "OrdersApproveRequest{" +
                "orders=" + refunds +
                ", approveType=" + approveType +
                '}';
    }
}
