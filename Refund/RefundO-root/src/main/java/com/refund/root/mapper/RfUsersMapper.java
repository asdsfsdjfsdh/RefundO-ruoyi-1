package com.refund.root.mapper;

import java.util.List;
import com.refund.root.domain.RfUsers;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 用户信息Mapper接口
 * 
 * @author ruoyi
 * @date 2025-12-22
 */
@Mapper
public interface RfUsersMapper
{
    /**
     * 查询用户信息
     * 
     * @param userId 用户信息主键
     * @return 用户信息
     */
    public RfUsers selectUsersByUserId(Long userId);

    /**
     * 查询用户信息列表
     * 
     * @param rfUsers 用户信息
     * @return 用户信息集合
     */
    public List<RfUsers> selectUsersList(RfUsers rfUsers);

    /**
     * 新增用户信息
     * 
     * @param rfUsers 用户信息
     * @return 结果
     */
    public int insertUsers(RfUsers rfUsers);

    /**
     * 修改用户信息
     * 
     * @param rfUsers 用户信息
     * @return 结果
     */
    public int updateUsers(RfUsers rfUsers);

    /**
     * 删除用户信息
     * 
     * @param userId 用户信息主键
     * @return 结果
     */
    public int deleteUsersByUserId(Long userId);

    /**
     * 批量删除用户信息
     * 
     * @param userIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteUsersByUserIds(Long[] userIds);

    /**
     * 修改用户状态
     *
     * @param userIds 需要修改的用户id
     * @param status  修改后的状态
     * @return 结果
     */
    int updateUsersStatus(@Param("userIds") Long[] userIds, @Param("status") Integer status);

    // ==================== RefundO 需要的方法 ====================

    /**
     * 根据用户ID查询用户（RefundO）
     */
    public RfUsers selectRfUsersByUserId(Long userId);

    /**
     * 查询用户信息列表（RefundO）
     */
    public List<RfUsers> selectRfUsersList(RfUsers rfUsers);

    /**
     * 新增用户信息（RefundO）
     */
    public int insertRfUsers(RfUsers rfUsers);

    /**
     * 根据用户名或邮箱查询用户（用于登录）
     */
    public RfUsers selectUserByUsernameOrEmail(@Param("username") String username, @Param("email") String email);

    /**
     * 根据邮箱查询用户
     */
    public RfUsers selectUserByEmail(@Param("email") String email);

    /**
     * 根据用户名查询用户
     */
    public RfUsers selectUserByUsername(@Param("username") String username);

    /**
     * 更新用户名
     */
    public int updateUserName(@Param("username") String username, @Param("userId") Long userId);

    /**
     * 更新用户邮箱
     */
    public int updateUserEmail(@Param("email") String email, @Param("userId") Long userId);

    /**
     * 更新用户手机号
     */
    public int updateUserPhoneNumber(@Param("phoneNumber") String phoneNumber, @Param("userId") Long userId);

    /**
     * 更新用户余额和已退款金额
     */
    public int updateUserAmount(@Param("balance") java.math.BigDecimal balance,
                                @Param("refundedAmount") java.math.BigDecimal refundedAmount,
                                @Param("userId") Long userId);

    /**
     * 更新用户密码
     */
    public int updateUserPassword(@Param("password") String password, @Param("userId") Long userId);

    /**
     * 更新用户 SankMoney
     */
    public int updateUserSangke(@Param("sangke") String sangke, @Param("userId") Long userId);

    /**
     * 更新用户 WAVE
     */
    public int updateUserWave(@Param("wave") String wave, @Param("userId") Long userId);
}
