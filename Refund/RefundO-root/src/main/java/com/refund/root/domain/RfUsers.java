package com.refund.root.domain;

import java.math.BigDecimal;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.refund.common.annotation.Excel;
import com.refund.common.annotation.SensitiveData;
import com.refund.common.core.domain.BaseEntity;

/**
 * 用户信息对象 rf_users
 * 
 * @author ruoyi
 * @date 2025-12-22
 */
public class RfUsers extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** ID */
    private Long userId;

    /** 用户名 */
    @Excel(name = "用户名")
    private String username;

    /** 余额 */
    @Excel(name = "余额")
    private BigDecimal balance;

    /** 状态 */
    @Excel(name = "状态")
    private Long userStatus;

    /** 手机号 */
    @Excel(name = "手机号")
    @SensitiveData(SensitiveData.SensitiveType.PHONE_NUMBER)
    private String phoneNumber;

    /** 邮箱 */
    @Excel(name = "邮箱")
    @SensitiveData(SensitiveData.SensitiveType.EMAIL)
    private String email;

    /** sangke */
    private String sangke;

    /** wave */
    private String wave;

    /** 用户密码(加密存储) */
    @JsonIgnore
    @SensitiveData(SensitiveData.SensitiveType.PASSWORD)
    private String password;

    /** 封禁次数 */
    @Excel(name = "封禁次数")
    private Long bansCount;

    /** 银行卡号 */
    @Excel(name = "银行卡号")
    @SensitiveData(SensitiveData.SensitiveType.BANK_CARD)
    private String cardNumber;

    /** 已退款金额 */
    @Excel(name = "已退款金额")
    private BigDecimal refundedAmount;

    /** 是否管理员: 0-否 1-是 */
    @Excel(name = "是否管理员")
    private Long isAdmin;

    public void setUserId(Long userId) 
    {
        this.userId = userId;
    }

    public Long getUserId() 
    {
        return userId;
    }

    public void setUsername(String username) 
    {
        this.username = username;
    }

    public String getUsername() 
    {
        return username;
    }

    public void setBalance(BigDecimal balance) 
    {
        this.balance = balance;
    }

    public BigDecimal getBalance() 
    {
        return balance;
    }

    public void setUserStatus(Long userStatus) 
    {
        this.userStatus = userStatus;
    }

    public Long getUserStatus() 
    {
        return userStatus;
    }

    public void setPhoneNumber(String phoneNumber) 
    {
        this.phoneNumber = phoneNumber;
    }

    public String getPhoneNumber() 
    {
        return phoneNumber;
    }

    public void setEmail(String email) 
    {
        this.email = email;
    }

    public String getEmail() 
    {
        return email;
    }

    public void setSangke(String sangke) 
    {
        this.sangke = sangke;
    }

    public String getSangke() 
    {
        return sangke;
    }

    public void setWave(String wave) 
    {
        this.wave = wave;
    }

    public String getWave() 
    {
        return wave;
    }

    public void setPassword(String password) 
    {
        this.password = password;
    }

    public String getPassword() 
    {
        return password;
    }

    public void setBansCount(Long bansCount) 
    {
        this.bansCount = bansCount;
    }

    public Long getBansCount()
    {
        return bansCount;
    }

    public void setCardNumber(String cardNumber)
    {
        this.cardNumber = cardNumber;
    }

    public String getCardNumber()
    {
        return cardNumber;
    }

    public void setRefundedAmount(BigDecimal refundedAmount)
    {
        this.refundedAmount = refundedAmount;
    }

    public BigDecimal getRefundedAmount()
    {
        return refundedAmount;
    }

    public void setIsAdmin(Long isAdmin)
    {
        this.isAdmin = isAdmin;
    }

    public Long getIsAdmin()
    {
        return isAdmin;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("userId", getUserId())
            .append("username", getUsername())
            .append("balance", getBalance())
            .append("userStatus", getUserStatus())
            .append("phoneNumber", getPhoneNumber())
            .append("email", getEmail())
            .append("sangke", getSangke())
            .append("wave", getWave())
            .append("password", getPassword())
            .append("createTime", getCreateTime())
            .append("bansCount", getBansCount())
            .append("cardNumber", getCardNumber())
            .append("refundedAmount", getRefundedAmount())
            .append("isAdmin", getIsAdmin())
            .toString();
    }
}
