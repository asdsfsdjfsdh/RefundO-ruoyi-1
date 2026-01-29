package com.refund.root.service.refundo;

import com.refund.root.domain.refundo.Orders;
import com.refund.root.domain.refundo.RefundOrder;
import com.refund.root.mapper.refundo.OrdersMapper;
import com.refund.root.mapper.refundo.RefundOrderMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

/**
 * RefundO 管理员服务
 */
@Service
public class RefundOAdminService {

    @Autowired
    private RefundOrderMapper refundOrderMapper;

    @Autowired
    private OrdersMapper ordersMapper;

    @Autowired
    private RefundORefundService refundService;

    /**
     * 审批退款申请
     *
     * @param refundId 退款ID
     * @param orderId 订单ID
     * @param approveType 审批类型: true-通过 false-拒绝
     * @return 1-成功 0-订单不存在或状态不正确 -1-服务异常
     */
    @Transactional
    public int approveRefund(Integer refundId, Integer orderId, boolean approveType) {
        try {
            // 查询退款申请
            RefundOrder refundOrder = refundOrderMapper.selectByRefundId(refundId);
            if (refundOrder == null) {
                return 0;
            }

            // 检查状态，避免重复审批
            if (refundOrder.getState() != null && refundOrder.getState()) {
                return 0; // 已经审批过了
            }

            // 更新退款申请状态
            refundOrderMapper.updateState(refundId, approveType, new Date());

            // 如果审批通过，更新订单退款状态
            if (approveType) {
                Orders order = ordersMapper.selectByOrderId(orderId);
                if (order != null) {
                    ordersMapper.updateRefundStatus(
                        orderId,
                        true, // isRefund
                        true, // refundState
                        new Date(), // refundTime
                        refundOrder.getMethod(), // refundMethod
                        refundOrder.getAccount() // refundAccount
                    );
                } else {
                    return 0;
                }
            }

            return 1;
        } catch (Exception e) {
            System.out.println("approveRefund:" + e);
            return -1;
        }
    }
}
