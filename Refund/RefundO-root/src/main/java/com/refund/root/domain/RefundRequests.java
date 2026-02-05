package com.refund.root.domain;

import java.math.BigDecimal;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.refund.common.annotation.Excel;
import com.refund.common.core.domain.BaseEntity;

/**
 * 退款申请对象 refund_requests
 *
 * @author ruoyi
 * @date 2025-12-22
 */
public class RefundRequests extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 申请ID
     */
    private Long requestId;

    /**
     * 申请状态
     */
    @Excel(name = "申请状态")
    private Long requestStatus;

    /**
     * 申请金额
     */
    @Excel(name = "申请金额")
    private BigDecimal amount;

    /**
     * 凭证图片
     */
    private String voucherUrl;

    /**
     * 拒绝原因
     */
    private String rejectReason;

    /**
     * 用户ID
     */
    @Excel(name = "用户ID")
    private Long userId;

    /**
     * 处理员ID
     */
    @Excel(name = "处理员ID")
    private Long adminId;

    /**
     * 支付方式 0为手机 1为sangke 2为wave
     */
    @Excel(name = "支付方式 0为手机 1为sangke 2为wave")
    private Integer paymentMethod;

    /**
     * 支付账号
     */
    private String paymentNumber;

    /**
     * 请求编号
     */
    @Excel(name = "请求编号")
    private String requestNumber;

    /**
     * 扫描ID
     */
    @Excel(name = "扫描ID")
    private String scanIds;

    /**
     * 订单ID
     */
    @Excel(name = "订单ID")
    private Integer orderId;

    /**
     * 订单号
     */
    @Excel(name = "订单号")
    private String orderNumber;

    /**
     * 产品ID
     */
    @Excel(name = "产品ID")
    private String productId;

    public String getScanId() {
        return scanIds;
    }

    public void setScanId(String scanIds) {
        this.scanIds = scanIds;
    }

    public String getScanIds() {
        return scanIds;
    }

    public void setScanIds(String scanIds) {
        this.scanIds = scanIds;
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

    public void setRequestId(Long requestId) {
        this.requestId = requestId;
    }

    public Long getRequestId() {
        return requestId;
    }

    public void setRequestStatus(Long requestStatus) {
        this.requestStatus = requestStatus;
    }

    public Long getRequestStatus() {
        return requestStatus;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setVoucherUrl(String voucherUrl) {
        this.voucherUrl = voucherUrl;
    }

    public String getVoucherUrl() {
        return voucherUrl;
    }

    public void setRejectReason(String rejectReason) {
        this.rejectReason = rejectReason;
    }

    public String getRejectReason() {
        return rejectReason;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setAdminId(Long adminId) {
        this.adminId = adminId;
    }

    public Long getAdminId() {
        return adminId;
    }

    public void setPaymentMethod(Integer paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public Integer getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentNumber(String paymentNumber) {
        this.paymentNumber = paymentNumber;
    }

    public String getPaymentNumber() {
        return paymentNumber;
    }

    public void setRequestNumber(String requestNumber) {
        this.requestNumber = requestNumber;
    }

    public String getRequestNumber() {
        return requestNumber;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("requestId", getRequestId())
                .append("requestStatus", getRequestStatus())
                .append("amount", getAmount())
                .append("voucherUrl", getVoucherUrl())
                .append("createTime", getCreateTime())
                .append("updateTime", getUpdateTime())
                .append("rejectReason", getRejectReason())
                .append("userId", getUserId())
                .append("adminId", getAdminId())
                .append("paymentMethod", getPaymentMethod())
                .append("paymentNumber", getPaymentNumber())
                .append("requestNumber", getRequestNumber())
                .append("scanId", getScanId())
                .append("orderId", getOrderId())
                .append("orderNumber", getOrderNumber())
                .append("productId", getProductId())
                .toString();
    }
}
