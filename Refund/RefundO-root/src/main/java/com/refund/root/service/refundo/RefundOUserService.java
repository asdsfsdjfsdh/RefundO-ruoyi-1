package com.refund.root.service.refundo;

import com.refund.root.domain.RfUsers;
import com.refund.root.domain.dto.LoginRequest;
import com.refund.root.mapper.RfUsersMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * RefundO 用户服务
 * 从 RefundO 项目迁移的用户管理业务逻辑
 */
@Service
public class RefundOUserService {

    @Autowired
    private RfUsersMapper usersMapper;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * 用户注册
     */
    @Transactional
    public Boolean registerUser(RfUsers user) {
        try {
            // 检查用户名或邮箱是否已存在
            if (findUserRegister(user.getUsername(), user.getEmail())) {
                return false;
            }
            // 加密密码
            String encodedPassword = passwordEncoder.encode(user.getPassword());
            user.setPassword(encodedPassword);
            // 设置默认值
            if (user.getBalance() == null) {
                user.setBalance(BigDecimal.ZERO);
            }
            if (user.getRefundedAmount() == null) {
                user.setRefundedAmount(BigDecimal.ZERO);
            }
            if (user.getIsAdmin() == null) {
                user.setIsAdmin(0L);
            }
            if (user.getUserStatus() == null) {
                user.setUserStatus(0L);
            }
            if (user.getBansCount() == null) {
                user.setBansCount(0L);
            }

            usersMapper.insertRfUsers(user);
            return true;
        } catch (Exception e) {
            System.out.println("registerUser:" + e);
            throw new RuntimeException("注册失败: " + e.getMessage(), e);
        }
    }

    /**
     * 查询用户名和邮箱是否已存在
     */
    public Boolean findUserRegister(String name, String email) {
        try {
            RfUsers user = new RfUsers();
            user.setUsername(name);
            user.setEmail(email);
            return usersMapper.selectRfUsersList(user).size() > 0;
        } catch (Exception e) {
            System.out.println("findUserRegister:" + e);
            throw new RuntimeException("查询失败: " + e.getMessage(), e);
        }
    }

    /**
     * 用户登录
     */
    public RfUsers loginUser(LoginRequest request) {
        try {
            RfUsers userInfo = findUserLogin(request.getName(), request.getEmail());
            if (userInfo != null) {
                if (passwordEncoder.matches(request.getPassword(), userInfo.getPassword())) {
                    return userInfo;
                }
            }
            return null;
        } catch (Exception e) {
            System.out.println("loginUser:" + e);
            throw new RuntimeException("登录失败: " + e.getMessage(), e);
        }
    }

    /**
     * 根据用户名或邮箱查询用户（用于登录）
     */
    private RfUsers findUserLogin(String name, String email) {
        try {
            return usersMapper.selectUserByUsernameOrEmail(name, email);
        } catch (Exception e) {
            System.out.println("findUserLogin:" + e);
            throw new RuntimeException("查询失败: " + e.getMessage(), e);
        }
    }

    /**
     * 根据用户ID获取用户信息
     */
    public RfUsers findByUIDUser(Long uid) {
        try {
            return usersMapper.selectRfUsersByUserId(uid);
        } catch (Exception e) {
            System.out.println("findByUIDUser:" + e);
            throw new RuntimeException("查询失败: " + e.getMessage(), e);
        }
    }

    /**
     * 根据邮箱获取用户信息
     */
    public RfUsers findByEmail(String email) {
        try {
            return usersMapper.selectUserByEmail(email);
        } catch (Exception e) {
            System.out.println("findByEmail:" + e);
            throw new RuntimeException("查询失败: " + e.getMessage(), e);
        }
    }

    /**
     * 根据用户名获取用户信息
     */
    public RfUsers findUser(String name) {
        try {
            return usersMapper.selectUserByUsername(name);
        } catch (Exception e) {
            System.out.println("findUser:" + e);
            throw new RuntimeException("查询失败: " + e.getMessage(), e);
        }
    }

    /**
     * 检查用户邮箱是否已存在
     */
    public RfUsers findUserEmail(RfUsers user) {
        try {
            return usersMapper.selectUserByEmail(user.getEmail());
        } catch (Exception e) {
            System.out.println("findUserEmail:" + e);
            throw new RuntimeException("查询失败: " + e.getMessage(), e);
        }
    }

    /**
     * 修改用户名
     */
    @Transactional
    public RfUsers updateUserName(RfUsers user) {
        try {
            if (usersMapper.selectRfUsersByUserId(user.getUserId()) != null) {
                int r = usersMapper.updateUserName(user.getUsername(), user.getUserId());
                if (r > 0) {
                    return usersMapper.selectRfUsersByUserId(user.getUserId());
                } else {
                    return null;
                }
            } else {
                return null;
            }
        } catch (Exception e) {
            System.out.println("updateUserName:" + e);
            throw new RuntimeException("更新失败: " + e.getMessage(), e);
        }
    }

    /**
     * 修改邮箱
     */
    @Transactional
    public RfUsers updateEmail(RfUsers user) {
        try {
            if (usersMapper.selectRfUsersByUserId(user.getUserId()) != null) {
                int r = usersMapper.updateUserEmail(user.getEmail(), user.getUserId());
                if (r > 0) {
                    return usersMapper.selectRfUsersByUserId(user.getUserId());
                } else {
                    return null;
                }
            } else {
                return null;
            }
        } catch (Exception e) {
            System.out.println("updateEmail:" + e);
            throw new RuntimeException("更新失败: " + e.getMessage(), e);
        }
    }

    /**
     * 修改手机号
     */
    @Transactional
    public RfUsers updatePhoneNumber(RfUsers user) {
        try {
            if (usersMapper.selectRfUsersByUserId(user.getUserId()) != null) {
                int r = usersMapper.updateUserPhoneNumber(user.getPhoneNumber(), user.getUserId());
                if (r > 0) {
                    return usersMapper.selectRfUsersByUserId(user.getUserId());
                } else {
                    return null;
                }
            } else {
                return null;
            }
        } catch (Exception e) {
            System.out.println("updatePhoneNumber:" + e);
            throw new RuntimeException("更新失败: " + e.getMessage(), e);
        }
    }

    /**
     * 修改余额和已退款金额
     */
    @Transactional
    public RfUsers updateAmountSum(RfUsers user) {
        try {
            if (usersMapper.selectRfUsersByUserId(user.getUserId()) != null) {
                int r = usersMapper.updateUserAmount(user.getBalance(), user.getRefundedAmount(), user.getUserId());
                if (r > 0) {
                    return usersMapper.selectRfUsersByUserId(user.getUserId());
                } else {
                    return null;
                }
            } else {
                return null;
            }
        } catch (Exception e) {
            System.out.println("updateAmountSum:" + e);
            throw new RuntimeException("更新失败: " + e.getMessage(), e);
        }
    }

    /**
     * 修改密码
     */
    @Transactional
    public RfUsers updatePwd(RfUsers user) {
        try {
            if (usersMapper.selectRfUsersByUserId(user.getUserId()) != null) {
                String newPwd = passwordEncoder.encode(user.getPassword());
                int r = usersMapper.updateUserPassword(newPwd, user.getUserId());
                if (r > 0) {
                    return usersMapper.selectRfUsersByUserId(user.getUserId());
                } else {
                    return null;
                }
            } else {
                return null;
            }
        } catch (Exception e) {
            System.out.println("updatePwd:" + e);
            throw new RuntimeException("更新失败: " + e.getMessage(), e);
        }
    }

    /**
     * 修改 SankMoney
     */
    @Transactional
    public RfUsers updateSankMoney(RfUsers user) {
        try {
            if (usersMapper.selectRfUsersByUserId(user.getUserId()) != null) {
                int r = usersMapper.updateUserSangke(user.getSangke(), user.getUserId());
                if (r > 0) {
                    return usersMapper.selectRfUsersByUserId(user.getUserId());
                } else {
                    return null;
                }
            } else {
                return null;
            }
        } catch (Exception e) {
            System.out.println("updateSankMoney:" + e);
            throw new RuntimeException("更新失败: " + e.getMessage(), e);
        }
    }

    /**
     * 更新 WAVE
     */
    @Transactional
    public RfUsers updateWAVE(RfUsers user) {
        try {
            if (usersMapper.selectRfUsersByUserId(user.getUserId()) != null) {
                int r = usersMapper.updateUserWave(user.getWave(), user.getUserId());
                if (r > 0) {
                    return usersMapper.selectRfUsersByUserId(user.getUserId());
                } else {
                    return null;
                }
            } else {
                return null;
            }
        } catch (Exception e) {
            System.out.println("updateWAVE:" + e);
            throw new RuntimeException("更新失败: " + e.getMessage(), e);
        }
    }

    /**
     * 判断用户是否为管理员
     */
    public Boolean checkUserRole(Long uid) {
        try {
            RfUsers user = usersMapper.selectRfUsersByUserId(uid);
            return user != null && user.getIsAdmin() != null && user.getIsAdmin() == 1L;
        } catch (Exception e) {
            System.out.println("checkUserRole:" + e);
            throw new RuntimeException("查询失败: " + e.getMessage(), e);
        }
    }

    /**
     * 验证密码
     */
    public boolean matchesPassword(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }

    /**
     * 加密密码
     */
    public String encodePassword(String password) {
        return passwordEncoder.encode(password);
    }
}
