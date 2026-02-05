package com.refund.root.service.refundo;

import com.refund.root.domain.RfUsers;
import com.refund.root.domain.RefundRequests;
import com.refund.root.domain.refundo.Orders;
import com.refund.root.domain.refundo.Product;
import com.refund.root.domain.refundo.RefundOrder;
import com.refund.root.mapper.refundo.RefundOrderMapper;
import com.refund.root.service.IRefundRequestsService;
import com.refund.root.utils.numberGenUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * RefundO 退款服务（统一使用 refund_requests 表）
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

    @Autowired
    private IRefundRequestsService refundRequestsService;

    @Autowired
    private numberGenUtils numberGenUtil;

    /**
     * 提交退款申请（统一使用 refund_requests 表）
     */
    @Transactional
    public RfUsers insert(Orders order, Long uid, Integer refundMethod, String refundAccount) {
        try {
            // 验证订单是否满足退款条件（5个月规则）
            if (!ordersService.isRefundable(order)) {
                throw new RuntimeException("订单不满5个月，无法申请退款");
            }

            // 获取产品信息以获取退款金额
            Product product = productService.findByProductId(order.getProductId());
            if (product == null) {
                throw new RuntimeException("未找到该订单对应的产品");
            }

            // 创建退款申请记录（refund_requests表）
            RefundRequests refundRequests = new RefundRequests();
            refundRequests.setRequestStatus(0L); // 0-待审批
            refundRequests.setAmount(product.getRefundAmount()); // 设置退款金额
            refundRequests.setUserId(uid);
            refundRequests.setPaymentMethod(refundMethod);
            refundRequests.setPaymentNumber(refundAccount);
            refundRequests.setRequestNumber(numberGenUtil.genRequestNumber()); // 生成请求编号
            refundRequests.setScanIds(""); // 扫描ID，对于来自app的申请设置为空
            refundRequests.setOrderId(order.getOrderId()); // 订单ID
            refundRequests.setOrderNumber(order.getOrderNumber()); // 订单号
            refundRequests.setProductId(order.getProductId()); // 产品ID

            refundRequestsService.insertRefundRequests(refundRequests);

            // 更新订单状态（标记为已申请退款）
            ordersService.updateRefundStatus(order.getOrderId(), refundMethod, refundAccount);

            // 返回用户信息
            return userService.findByUIDUser(uid);
        } catch (Exception e) {
            System.out.println("insert refund:" + e);
            throw new RuntimeException("提交退款申请失败: " + e.getMessage(), e);
        }
    }

    /**
     * 根据用户ID查询退款申请列表（从 refund_requests 表查询）
     */
    public List<RefundRequests> byUid(Long uid) {
        RefundRequests query = new RefundRequests();
        query.setUserId(uid);
        return refundRequestsService.selectRefundRequestsList(query);
    }

    /**
     * 查询所有退款申请（从 refund_requests 表查询）
     */
    public List<RefundRequests> getAll() {
        return refundRequestsService.selectRefundRequestsList(new RefundRequests());
    }

    /**
     * 根据退款ID查询退款申请
     */
    public RefundRequests getByRefundId(Long refundId) {
        return refundRequestsService.selectRefundRequestsByRequestId(refundId);
    }

    /**
     * 获取退款账户信息
     */
    private String getRefundAccount(Integer method, Long uid) {
        RfUsers user = userService.findByUIDUser(uid);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        String account = "";
        switch (method) {
            case 0: // 手机号
                account = user.getPhoneNumber();
                break;
            case 1: // Orange Money
                account = user.getSangke();
                break;
            case 2: // WAVE
                account = user.getWave();
                break;
            default:
                throw new RuntimeException("不支持的退款方式");
        }

        // 确保返回空字符串而不是null，这样数据库插入时不会报错
        return account != null ? account : "";
    }
}
