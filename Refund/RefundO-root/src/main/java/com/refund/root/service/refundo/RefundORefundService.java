package com.refund.root.service.refundo;

import com.refund.root.domain.RfUsers;
import com.refund.root.domain.refundo.Orders;
import com.refund.root.domain.refundo.Product;
import com.refund.root.domain.refundo.RefundOrder;
import com.refund.root.mapper.refundo.RefundOrderMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * RefundO 退款服务
 */
@Service
public class RefundORefundService {

    @Autowired
    private RefundOrderMapper refundOrderMapper;

    @Autowired
    private RefundOOrdersService ordersService;

    @Autowired
    private RefundOProductService productService;

    @Autowired
    private RefundOUserService userService;

    /**
     * 提交退款申请
     */
    @Transactional
    public RfUsers insert(Orders order, Long uid, Integer refundMethod) {
        try {
            // 创建退款申请
            RefundOrder refundOrder = new RefundOrder(
                order.getOrderId(),
                order.getOrderNumber(),
                uid,
                order.getProductId(),
                new Date(),
                refundMethod,
                getRefundAccount(refundMethod, uid)
            );
            refundOrder.setState(false); // 待审批

            refundOrderMapper.insert(refundOrder);

            // 更新订单状态
            ordersService.getOrderByOrderId(order.getOrderId());

            // 返回用户信息
            return userService.findByUIDUser(uid);
        } catch (Exception e) {
            System.out.println("insert refund:" + e);
            throw new RuntimeException("提交退款申请失败: " + e.getMessage(), e);
        }
    }

    /**
     * 根据用户ID查询退款申请列表
     */
    public List<RefundOrder> byUid(Long uid) {
        return refundOrderMapper.selectByUid(uid);
    }

    /**
     * 查询所有退款申请
     */
    public List<RefundOrder> getAll() {
        return refundOrderMapper.selectAll();
    }

    /**
     * 根据退款ID查询退款申请
     */
    public RefundOrder getByRefundId(Integer refundId) {
        return refundOrderMapper.selectByRefundId(refundId);
    }

    /**
     * 获取退款账户信息
     */
    private String getRefundAccount(Integer method, Long uid) {
        RfUsers user = userService.findByUIDUser(uid);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        switch (method) {
            case 0: // 手机号
                return user.getPhoneNumber();
            case 1: // SankMoney
                return user.getSangke();
            case 2: // WAVE
                return user.getWave();
            default:
                throw new RuntimeException("不支持的退款方式");
        }
    }
}
