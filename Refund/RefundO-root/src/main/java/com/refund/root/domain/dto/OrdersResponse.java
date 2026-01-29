package com.refund.root.domain.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 订单响应 DTO
 */
public class OrdersResponse implements Serializable
{
    private static final long serialVersionUID = 1L;

    private Integer orderid;
    private String orderNumber;
    private Date date;
    private String productid;
    private BigDecimal price;
    private BigDecimal refundamount;
    private Double refundpercent;
    private boolean isrefund;
    private boolean refundState;
    private Date refundTime;
    private Integer refundMethod;
    private String refundAccount;

    public OrdersResponse() {
    }

    public OrdersResponse(Integer orderid, Date date, String productid, BigDecimal price,
                          BigDecimal refundamount, Double refundpercent, boolean isrefund,
                          boolean refundState, Date refundTime, Integer refundMethod,
                          String refundAccount, String orderNumber) {
        this.orderid = orderid;
        this.orderNumber = orderNumber;
        this.date = date;
        this.productid = productid;
        this.price = price;
        this.refundamount = refundamount;
        this.refundpercent = refundpercent;
        this.isrefund = isrefund;
        this.refundState = refundState;
        this.refundTime = refundTime;
        this.refundMethod = refundMethod;
        this.refundAccount = refundAccount;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public Integer getOrderid() {
        return orderid;
    }

    public void setOrderid(Integer orderid) {
        this.orderid = orderid;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getProductid() {
        return productid;
    }

    public void setProductid(String productid) {
        this.productid = productid;
    }

    public BigDecimal getRefundamount() {
        return refundamount;
    }

    public void setRefundamount(BigDecimal refundamount) {
        this.refundamount = refundamount;
    }

    public Double getRefundpercent() {
        return refundpercent;
    }

    public void setRefundpercent(Double refundpercent) {
        this.refundpercent = refundpercent;
    }

    public boolean isIsrefund() {
        return isrefund;
    }

    public void setIsrefund(boolean isrefund) {
        this.isrefund = isrefund;
    }

    public boolean isRefundState() {
        return refundState;
    }

    public void setRefundState(boolean refundState) {
        this.refundState = refundState;
    }

    public Date getRefundTime() {
        return refundTime;
    }

    public void setRefundTime(Date refundTime) {
        this.refundTime = refundTime;
    }

    public Integer getRefundMethod() {
        return refundMethod;
    }

    public void setRefundMethod(Integer refundMethod) {
        this.refundMethod = refundMethod;
    }

    public String getRefundAccount() {
        return refundAccount;
    }

    public void setRefundAccount(String refundAccount) {
        this.refundAccount = refundAccount;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    @Override
    public String toString() {
        return "OrdersResponse{" +
                "orderid=" + orderid +
                ", ordernumber='" + orderNumber + '\'' +
                ", date=" + date +
                ", productid='" + productid + '\'' +
                ", price=" + price +
                ", refundamount=" + refundamount +
                ", refundpercent=" + refundpercent +
                ", isrefund=" + isrefund +
                ", refundState=" + refundState +
                ", refundTime=" + refundTime +
                ", refundMethod=" + refundMethod +
                ", refundAccount='" + refundAccount +
                '}';
    }
}
