package com.refund.root.domain.dto;

import com.refund.root.domain.refundo.RefundOrder;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 退款响应 DTO
 */
public class RefundResponse implements Serializable
{
    private static final long serialVersionUID = 1L;

    private RefundOrder refund;
    private String userName;
    private String email;
    private String phoneNumber;
    private BigDecimal amount;

    public RefundResponse() {
    }

    public RefundResponse(RefundOrder refund, String email, String phoneNumber, BigDecimal amount, String userName) {
        this.refund = refund;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.amount = amount;
        this.userName = userName;
    }

    public RefundOrder getRefund() {
        return refund;
    }

    public void setRefund(RefundOrder refund) {
        this.refund = refund;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    @Override
    public String toString() {
        return "RefundResponse{" +
                "refund=" + refund +
                ", email='" + email + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", price=" + amount +
                ", userName='" + userName + '\'' +
                '}';
    }
}
