package com.refund.root.domain.refundo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 产品实体类
 * 对应 RefundO 项目的 Product 实体
 */
public class Product implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** 产品hash安全值 */
    private String hash;

    /** 商品ID */
    private String productId;

    /** 商品价格 */
    private BigDecimal price;

    /** 返还比例 */
    private Double refundPercent;

    /** 返还金额 */
    private BigDecimal refundAmount;

    /** 创建时间 */
    private Date createTime;

    public Product() {
    }

    public Product(String hash, BigDecimal price, String productId, BigDecimal refundAmount, Double refundPercent) {
        this.hash = hash;
        this.price = price;
        this.productId = productId;
        this.refundAmount = refundAmount;
        this.refundPercent = refundPercent;
    }

    public Product(BigDecimal price, String productId, BigDecimal refundAmount, Double refundPercent) {
        this.price = price;
        this.productId = productId;
        this.refundAmount = refundAmount;
        this.refundPercent = refundPercent;
    }

    public String getHash() {
        return hash;
    }

    public void setHash(String hash) {
        this.hash = hash;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public BigDecimal getRefundAmount() {
        return refundAmount;
    }

    public void setRefundAmount(BigDecimal refundAmount) {
        this.refundAmount = refundAmount;
    }

    public Double getRefundPercent() {
        return refundPercent;
    }

    public void setRefundPercent(Double refundPercent) {
        this.refundPercent = refundPercent;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    @Override
    public String toString() {
        return "Product{" +
                "Hash='" + hash + '\'' +
                ", productId='" + productId + '\'' +
                ", price=" + price +
                ", refundPercent=" + refundPercent +
                ", refundAmount=" + refundAmount +
                '}';
    }
}
