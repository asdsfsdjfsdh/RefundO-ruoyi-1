package com.refund.root.domain.refundo;

import java.io.Serializable;
import java.util.Date;

/**
 * 退款申请实体类
 * 对应 RefundO 项目的 Refund 实体
 */
public class RefundOrder implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** 退款ID */
    private Integer refundId;

    /** 订单ID */
    private Integer orderId;

    /** 订单号 */
    private String orderNumber;

    /** 用户ID */
    private Long uid;

    /** 商品ID */
    private String productId;

    /** 申请时间 */
    private Date time;

    /** 退款方式: 0-手机号 1-SankMoney 2-WAVE */
    private Integer method;

    /** 退款账户 */
    private String account;

    /** 审批状态: 0-待审批 1-已通过 2-已拒绝 */
    private Boolean state;

    /** 审批时间 */
    private Date approvalTime;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    public RefundOrder() {
    }

    public RefundOrder(Integer orderId, String orderNumber, Long uid, String productId, Date time, Integer method, String account) {
        this.orderId = orderId;
        this.orderNumber = orderNumber;
        this.uid = uid;
        this.productId = productId;
        this.time = time;
        this.method = method;
        this.account = account;
    }

    public Integer getRefundId() {
        return refundId;
    }

    public void setRefundId(Integer refundId) {
        this.refundId = refundId;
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

    public Long getUid() {
        return uid;
    }

    public void setUid(Long uid) {
        this.uid = uid;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public Date getTime() {
        return time;
    }

    public void setTime(Date time) {
        this.time = time;
    }

    public Integer getMethod() {
        return method;
    }

    public void setMethod(Integer method) {
        this.method = method;
    }

    public String getAccount() {
        return account;
    }

    public void setAccount(String account) {
        this.account = account;
    }

    public Boolean getState() {
        return state;
    }

    public void setState(Boolean state) {
        this.state = state;
    }

    public Date getApprovalTime() {
        return approvalTime;
    }

    public void setApprovalTime(Date approvalTime) {
        this.approvalTime = approvalTime;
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
        return "RefundOrder{" +
                "refundId=" + refundId +
                ", orderId=" + orderId +
                ", orderNumber='" + orderNumber + '\'' +
                ", uid=" + uid +
                ", productId='" + productId + '\'' +
                ", time=" + time +
                ", method=" + method +
                ", account='" + account + '\'' +
                ", approvalTime=" + approvalTime +
                ", state=" + state +
                '}';
    }
}
