package com.refund.root.mapper.refundo;

import com.refund.root.domain.refundo.EmailVerification;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * 邮箱验证码Mapper接口
 */
@Mapper
public interface EmailVerificationMapper {

    /**
     * 根据邮箱和类型查询未使用的验证码
     */
    EmailVerification selectByEmailAndType(@Param("email") String email, @Param("type") String type);

    /**
     * 根据邮箱查询所有验证码
     */
    List<EmailVerification> selectByEmail(@Param("email") String email);

    /**
     * 新增验证码记录
     */
    int insert(EmailVerification emailVerification);

    /**
     * 更新验证码为已使用
     */
    int updateUsed(@Param("id") Long id);

    /**
     * 删除过期的验证码记录
     */
    int deleteExpired();
}
