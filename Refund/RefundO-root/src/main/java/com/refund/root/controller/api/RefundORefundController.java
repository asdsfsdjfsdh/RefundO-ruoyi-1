package com.refund.root.controller.api;

import com.refund.common.core.domain.AjaxResult;
import com.refund.common.core.controller.BaseController;
import com.refund.common.utils.SecurityUtils;
import com.refund.root.domain.RfUsers;
import com.refund.root.domain.RefundRequests;
import com.refund.root.domain.RefundTransactions;
import com.refund.root.domain.dto.*;
import com.refund.root.domain.refundo.Orders;
import com.refund.root.domain.refundo.Product;
import com.refund.root.service.IRefundTransactionsService;
import com.refund.root.service.refundo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * RefundO 退款管理 API Controller（统一使用 RefundRequests）
 * 路径前缀: /api/refund
 */
@RestController
@RequestMapping("/api/refund")
public class RefundORefundController extends BaseController {

    @Autowired
    private RefundOOrdersService ordersService;

    @Autowired
    private RefundORefundService refundService;

    @Autowired
    private RefundOUserService userService;

    @Autowired
    private RefundOProductService productService;

    @Autowired
    private IRefundTransactionsService refundTransactionsService;

    /**
     * 提交退款申请
     * POST /api/refund/insert
     */
    @PostMapping("/insert")
    public AjaxResult ordersRefund(@RequestBody RefundOrdersRequest request) {
        try {
            logger.info("收到退款请求: {}", request);

            List<OrdersResponse> orders = request.getOrders();
            Integer refundMethod = request.getRefundMethod();
            String account = request.getAccount();

            logger.info("退款方式: {}, 账户: {}, 订单数量: {}", refundMethod, account, orders != null ? orders.size() : 0);

            RfUsers result = null;
            Long uid;
            try {
                uid = SecurityUtils.getUserId();
                logger.info("当前用户ID: {}", uid);
            } catch (Exception e) {
                logger.error("获取用户ID失败", e);
                return AjaxResult.error("用户未登录");
            }

            for (OrdersResponse order : orders) {
                logger.info("处理订单: orderid={}, orderNumber={}", order.getOrderid(), order.getOrderNumber());

                Orders o = ordersService.getOrderDetail(order.getOrderid());
                if (o == null) {
                    logger.warn("订单不存在: orderid={}", order.getOrderid());
                    return AjaxResult.error("未找到该订单", 404);
                }

                logger.info("订单详情: uid={}, 订单uid={}", o.getUid(), uid);

                if (!o.getUid().equals(uid)) {
                    logger.warn("订单不属于当前用户: order.uid={}, current.uid={}", o.getUid(), uid);
                    return AjaxResult.error("未找到该订单", 404);
                }

                // 检查订单是否已申请退款
                if (o.getRefund() != null && o.getRefund()) {
                    logger.warn("订单已申请退款: orderid={}", order.getOrderid());
                    return AjaxResult.error("该订单已申请退款，请勿重复提交");
                }

                // 验证退款金额是否满足最低要求（5000 FCFA）
                Product product = productService.findByProductId(o.getProductId());
                if (product == null) {
                    logger.warn("产品不存在: productid={}", o.getProductId());
                    return AjaxResult.error("未找到该订单对应的产品");
                }

                BigDecimal refundAmount = product.getRefundAmount();
                if (refundAmount == null || refundAmount.compareTo(new BigDecimal("5000")) < 0) {
                    logger.warn("退款金额不足: productid={}, amount={}", o.getProductId(), refundAmount);
                    return AjaxResult.error("退款金额不足5000 FCFA，无法申请退款");
                }

                // 验证退款账户（优先使用前端传来的账户，如果没有则从用户资料中获取）
                String refundAccount = account;
                if (refundAccount == null || refundAccount.trim().isEmpty()) {
                    refundAccount = getRefundAccountByMethod(refundMethod, uid);
                }

                if (refundAccount == null || refundAccount.trim().isEmpty()) {
                    logger.warn("退款账户未设置: method={}, uid={}", refundMethod, uid);
                    return AjaxResult.error("请先设置退款账户");
                }

                logger.info("使用退款账户: {}", refundAccount);

                RfUsers user = refundService.insert(o, uid, refundMethod, refundAccount);
                if (user != null) {
                    result = user;
                    logger.info("退款申请成功提交");
                } else {
                    logger.warn("退款申请返回null");
                    return AjaxResult.error("未找到可退款的订单", 404);
                }
            }

            Map<String, Object> response = new HashMap<>();
            response.put("message", "用户订单退款完成");
            response.put("result", result);
            return AjaxResult.success(response);
        } catch (RuntimeException e) {
            logger.error("订单退款失败: {}", e.getMessage());
            return AjaxResult.error(e.getMessage());
        } catch (Exception e) {
            logger.error("订单退款失败", e);
            e.printStackTrace();
            return AjaxResult.error("订单退款服务异常: " + e.getMessage());
        }
    }

    /**
     * 根据退款方式获取退款账户
     */
    private String getRefundAccountByMethod(Integer method, Long uid) {
        RfUsers user = userService.findByUIDUser(uid);
        if (user == null) {
            return null;
        }

        switch (method) {
            case 0: // 手机号
                return user.getPhoneNumber();
            case 1: // Orange Money
                return user.getSangke();
            case 2: // WAVE
                return user.getWave();
            default:
                return null;
        }
    }

    /**
     * 获取所有退款申请（管理员）
     * POST /api/refund/getAll
     */
    @PostMapping("/getAll")
    public AjaxResult getAllRefundOrders() {
        try {
            List<RefundRequests> refunds = refundService.getAll();
            List<RefundResponse> responses = new ArrayList<>();

            for (RefundRequests refund : refunds) {
                RfUsers user = userService.findByUIDUser(refund.getUserId());
                if (user != null) {
                    String name = user.getUsername();
                    String email = user.getEmail();
                    String phoneNumber = user.getPhoneNumber();
                    // RefundRequests 已经包含 amount 字段
                    BigDecimal amount = refund.getAmount() != null ? refund.getAmount() : BigDecimal.ZERO;

                    // 查询交易凭证（如果有）
                    String remittanceReceipt = null;
                    if (refund.getRequestStatus() == 4) {  // 只有交易完成才有凭证
                        RefundTransactions trans = refundTransactionsService.selectRefundTransactionsByRequestId(refund.getRequestId());
                        if (trans != null && trans.getTransStatus() == 1) {
                            remittanceReceipt = trans.getRemittanceReceipt();
                        }
                    }

                    RefundResponse response = new RefundResponse(refund, email, phoneNumber, amount, name);
                    response.setRemittanceReceipt(remittanceReceipt);
                    responses.add(response);
                }
            }

            Map<String, Object> result = new HashMap<>();
            result.put("message", "获取所有订单退款申请成功");
            result.put("result", responses);
            return AjaxResult.success(result);
        } catch (Exception e) {
            logger.error("获取所有退款申请失败", e);
            return AjaxResult.error("获取所有订单退款申请服务异常");
        }
    }

    /**
     * 获取用户退款详情
     * POST /api/refund/get
     */
    @PostMapping("/get")
    public AjaxResult getOrderDetail() {
        try {
            Long uid;
            try {
                uid = SecurityUtils.getUserId();
            } catch (Exception e) {
                return AjaxResult.error("用户未登录");
            }

            List<RefundRequests> refunds = refundService.byUid(uid);
            List<RefundResponse> responses = new ArrayList<>();

            for (RefundRequests refund : refunds) {
                RfUsers user = userService.findByUIDUser(uid);
                if (user != null) {
                    String name = user.getUsername();
                    String email = user.getEmail();
                    String phoneNumber = user.getPhoneNumber();
                    // RefundRequests 已经包含 amount 字段
                    BigDecimal amount = refund.getAmount() != null ? refund.getAmount() : BigDecimal.ZERO;

                    // 查询交易凭证（如果有）
                    String remittanceReceipt = null;
                    if (refund.getRequestStatus() == 4) {  // 只有交易完成才有凭证
                        RefundTransactions trans = refundTransactionsService.selectRefundTransactionsByRequestId(refund.getRequestId());
                        if (trans != null && trans.getTransStatus() == 1) {
                            remittanceReceipt = trans.getRemittanceReceipt();
                        }
                    }

                    RefundResponse response = new RefundResponse(refund, email, phoneNumber, amount, name);
                    response.setRemittanceReceipt(remittanceReceipt);
                    responses.add(response);
                }
            }

            Map<String, Object> result = new HashMap<>();
            result.put("message", "获取订单详情成功");
            result.put("result", responses);
            return AjaxResult.success(result);
        } catch (Exception e) {
            logger.error("获取订单详情失败", e);
            return AjaxResult.error("获取订单详情服务异常");
        }
    }
}
