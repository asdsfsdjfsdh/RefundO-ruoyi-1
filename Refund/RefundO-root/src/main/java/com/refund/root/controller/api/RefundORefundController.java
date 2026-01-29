package com.refund.root.controller.api;

import com.refund.common.core.domain.AjaxResult;
import com.refund.common.core.controller.BaseController;
import com.refund.common.utils.SecurityUtils;
import com.refund.root.domain.RfUsers;
import com.refund.root.domain.dto.*;
import com.refund.root.domain.refundo.Orders;
import com.refund.root.domain.refundo.Product;
import com.refund.root.domain.refundo.RefundOrder;
import com.refund.root.service.refundo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * RefundO 退款管理 API Controller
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

    /**
     * 提交退款申请
     * POST /api/refund/insert
     */
    @PostMapping("/insert")
    public AjaxResult ordersRefund(@RequestBody RefundOrdersRequest request) {
        try {
            List<OrdersResponse> orders = request.getOrders();
            Integer refundMethod = request.getRefundMethod();
            RfUsers result = null;
            Long uid;
            try {
                uid = SecurityUtils.getUserId();
            } catch (Exception e) {
                return AjaxResult.error("用户未登录");
            }

            for (OrdersResponse order : orders) {
                Orders o = ordersService.getOrderDetail(order.getOrderid());
                if (o == null || !o.getUid().equals(uid)) {
                    return AjaxResult.error("未找到该订单", 404);
                }
                RfUsers user = refundService.insert(o, uid, refundMethod);
                if (user != null) {
                    result = user;
                } else {
                    return AjaxResult.error("未找到可退款的订单", 404);
                }
            }

            Map<String, Object> response = new HashMap<>();
            response.put("message", "用户订单退款完成");
            response.put("result", result);
            return AjaxResult.success(response);
        } catch (Exception e) {
            logger.error("订单退款失败", e);
            return AjaxResult.error("订单退款服务异常");
        }
    }

    /**
     * 获取所有退款申请（管理员）
     * POST /api/refund/getAll
     */
    @PostMapping("/getAll")
    public AjaxResult getAllRefundOrders() {
        try {
            List<RefundOrder> refunds = refundService.getAll();
            List<RefundResponse> responses = new ArrayList<>();

            for (RefundOrder refund : refunds) {
                RfUsers user = userService.findByUIDUser(refund.getUid());
                if (user != null) {
                    String name = user.getUsername();
                    String email = user.getEmail();
                    String phoneNumber = user.getPhoneNumber();
                    BigDecimal amount = BigDecimal.ZERO;
                    Product product = productService.findByProductId(refund.getProductId());
                    if (product != null) {
                        amount = product.getRefundAmount();
                    }
                    RefundResponse response = new RefundResponse(refund, email, phoneNumber, amount, name);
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

            List<RefundOrder> refunds = refundService.byUid(uid);
            List<RefundResponse> responses = new ArrayList<>();

            for (RefundOrder refund : refunds) {
                RfUsers user = userService.findByUIDUser(uid);
                if (user != null) {
                    String name = user.getUsername();
                    String email = user.getEmail();
                    String phoneNumber = user.getPhoneNumber();
                    BigDecimal amount = BigDecimal.ZERO;
                    Product product = productService.findByProductId(refund.getProductId());
                    if (product != null) {
                        amount = product.getRefundAmount();
                    }
                    RefundResponse response = new RefundResponse(refund, email, phoneNumber, amount, name);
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
