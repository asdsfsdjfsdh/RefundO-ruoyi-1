package com.refund.root.domain.refundo;

import java.io.Serializable;
import java.util.Date;

/**
 * 邮箱验证码实体类
 */
public class EmailVerification implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** ID */
    private Long id;

    /** 邮箱地址 */
    private String email;

    /** 验证码 */
    private String code;

    /** 类型: REGISTER-注册 FINDBACK-找回密码 */
    private String type;

    /** 过期时间 */
    private Date expireTime;

    /** 是否已使用: 0-否 1-是 */
    private Boolean used;

    /** 创建时间 */
    private Date createTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Date getExpireTime() {
        return expireTime;
    }

    public void setExpireTime(Date expireTime) {
        this.expireTime = expireTime;
    }

    public Boolean getUsed() {
        return used;
    }

    public void setUsed(Boolean used) {
        this.used = used;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    @Override
    public String toString() {
        return "EmailVerification{" +
                "id=" + id +
                ", email='" + email + '\'' +
                ", code='" + code + '\'' +
                ", type='" + type + '\'' +
                ", expireTime=" + expireTime +
                ", used=" + used +
                ", createTime=" + createTime +
                '}';
    }
}
