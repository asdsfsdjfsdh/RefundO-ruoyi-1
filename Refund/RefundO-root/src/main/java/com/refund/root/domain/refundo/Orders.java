package com.refund.root.domain.refundo;

import java.io.Serializable;
import java.util.Date;

/**
 * 订单实体类
 * 对应 RefundO 项目的 Orders 实体
 */
public class Orders implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** 订单ID */
    private Integer orderId;

    /** 订单号 */
    private String orderNumber;

    /** 商品ID */
    private String productId;

    /** 用户ID */
    private Long uid;

    /** 下单时间 */
    private Date orderTime;

    /** 是否退款 */
    private Boolean isRefund;

    /** 退款状态 */
    private Boolean refundState;

    /** 退款时间 */
    private Date refundTime;

    /** 退款方式: 0-手机号 1-SankMoney 2-WAVE */
    private Integer refundMethod;

    /** 退款账户 */
    private String refundAccount;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    public Orders() {
    }

    public Orders(String productId, Long uid, Date orderTime, String orderNumber) {
        this.productId = productId;
        this.uid = uid;
        this.orderTime = orderTime;
        this.orderNumber = orderNumber;
        this.isRefund = false;
        this.refundState = false;
    }

    public Integer getOrderId() {
        return orderId;
    }

    public void setOrderId(Integer orderId) {
        this.orderId = orderId;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public Long getUid() {
        return uid;
    }

    public void setUid(Long uid) {
        this.uid = uid;
    }

    public Date getOrderTime() {
        return orderTime;
    }

    public void setOrderTime(Date orderTime) {
        this.orderTime = orderTime;
    }

    public Boolean getRefund() {
        return isRefund;
    }

    public void setRefund(Boolean refund) {
        isRefund = refund;
    }

    public Boolean getRefundState() {
        return refundState;
    }

    public void setRefundState(Boolean refundState) {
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

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    @Override
    public String toString() {
        return "Orders{" +
                "orderId=" + orderId +
                ", orderNumber='" + orderNumber + '\'' +
                ", productId='" + productId + '\'' +
                ", uid=" + uid +
                ", orderTime=" + orderTime +
                ", isRefund=" + isRefund +
                ", refundState=" + refundState +
                ", refundTime=" + refundTime +
                ", refundMethod=" + refundMethod +
                ", refundAccount='" + refundAccount + '\'' +
                '}';
    }
}
