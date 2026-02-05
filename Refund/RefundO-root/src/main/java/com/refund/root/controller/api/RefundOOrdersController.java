package com.refund.root.controller.api;

import com.refund.common.core.domain.AjaxResult;
import com.refund.common.core.controller.BaseController;
import com.refund.common.utils.SecurityUtils;
import com.refund.root.domain.RfUsers;
import com.refund.root.domain.dto.*;
import com.refund.root.domain.refundo.Orders;
import com.refund.root.domain.refundo.Product;
import com.refund.root.service.refundo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * RefundO 订单管理 API Controller
 * 路径前缀: /api/orders
 */
@RestController
@RequestMapping("/api/orders")
public class RefundOOrdersController extends BaseController {

    @Autowired
    private RefundOOrdersService ordersService;

    @Autowired
    private RefundOUserService userService;

    @Autowired
    private RefundOProductService productService;

    /**
     * 获取订单列表
     * POST /api/orders/init
     */
    @PostMapping("/init")
    public AjaxResult ordersInit(@RequestBody IsRefundRequest request) {
        try {
            Long uid;
            try {
                uid = SecurityUtils.getUserId();
            } catch (Exception e) {
                return AjaxResult.error("用户未登录");
            }

            boolean isAdmin = userService.checkUserRole(uid);
            boolean isRefund = request.getIsRefund();

            List<Orders> result;
            if (isAdmin) {
                result = ordersService.getAllRefundOrders();
            } else {
                result = ordersService.ordersInit(uid, isRefund);
            }

            if (result == null) {
                result = new ArrayList<>();
            }

            // 批量获取产品信息
            Set<String> productIds = result.stream()
                    .map(Orders::getProductId)
                    .collect(Collectors.toSet());
            Map<String, Product> productMap = new HashMap<>();
            for (String productId : productIds) {
                Product product = productService.findByProductId(productId);
                if (product != null) {
                    productMap.put(productId, product);
                }
            }

            List<OrdersResponse> resultResponse = new ArrayList<>();
            List<AdminOrdersResponse> adminResultResponse = new ArrayList<>();

            if (!isAdmin) {
                for (Orders order : result) {
                    Product prod = productMap.get(order.getProductId());
                    if (prod != null) {
                        Product productResponse = new Product(prod.getPrice(), prod.getProductId(),
                                prod.getRefundAmount(), prod.getRefundPercent());
                        OrdersResponse ordersResponse = new OrdersResponse(
                                order.getOrderId(),
                                order.getOrderTime(),
                                productResponse.getProductId(),
                                productResponse.getPrice(),
                                productResponse.getRefundAmount(),
                                productResponse.getRefundPercent(),
                                order.getRefund() != null ? order.getRefund() : false,
                                order.getRefundState() != null ? order.getRefundState() : false,
                                order.getRefundTime(),
                                order.getRefundMethod(),
                                order.getRefundAccount(),
                                order.getOrderNumber()
                        );
                        resultResponse.add(ordersResponse);
                    }
                }
                Map<String, Object> response = new HashMap<>();
                response.put("message", "用户订单加载完成");
                response.put("result", resultResponse);
                return AjaxResult.success(response);
            } else {
                // 批量获取用户信息
                Set<Long> userIds = result.stream()
                        .map(Orders::getUid)
                        .collect(Collectors.toSet());
                Map<Long, RfUsers> userMap = new HashMap<>();
                for (Long userId : userIds) {
                    RfUsers user = userService.findByUIDUser(userId);
                    if (user != null) {
                        userMap.put(userId, user);
                    }
                }

                for (Orders order : result) {
                    RfUsers user = userMap.get(order.getUid());
                    Product prod = productMap.get(order.getProductId());

                    if (user != null && prod != null) {
                        Product productResponse = new Product(prod.getPrice(), prod.getProductId(),
                                prod.getRefundAmount(), prod.getRefundPercent());
                        OrdersResponse ordersResponse = new OrdersResponse(
                                order.getOrderId(),
                                order.getOrderTime(),
                                productResponse.getProductId(),
                                productResponse.getPrice(),
                                productResponse.getRefundAmount(),
                                productResponse.getRefundPercent(),
                                order.getRefund() != null ? order.getRefund() : false,
                                order.getRefundState() != null ? order.getRefundState() : false,
                                order.getRefundTime(),
                                order.getRefundMethod(),
                                order.getRefundAccount(),
                                order.getOrderNumber()
                        );
                        AdminOrdersResponse adminOrdersResponse = new AdminOrdersResponse(
                                user.getUserId(),
                                user.getUsername(),
                                user.getEmail(),
                                user.getPhoneNumber(),
                                ordersResponse
                        );
                        adminResultResponse.add(adminOrdersResponse);
                    }
                }
                Map<String, Object> response = new HashMap<>();
                response.put("message", "管理员订单加载完成");
                response.put("result", adminResultResponse);
                return AjaxResult.success(response);
            }
        } catch (Exception e) {
            logger.error("订单初始化失败", e);
            return AjaxResult.error("订单初始化服务异常");
        }
    }

    /**
     * 创建订单
     * POST /api/orders/insert
     */
    @PostMapping("/insert")
    public AjaxResult ordersInsert(@RequestBody Product product) {
        try {
            Long uid;
            try {
                uid = SecurityUtils.getUserId();
            } catch (Exception e) {
                return AjaxResult.error("用户未登录");
            }

            // 检查是否是测试产品
            boolean isTestProduct = product.getProductId() != null
                                   && product.getProductId().startsWith("TEST_PRODUCT_");

            if (isTestProduct) {
                // 测试产品：先保存到数据库，然后创建订单
                logger.info("检测到测试产品 - ProductID: {}, Hash: {}",
                    product.getProductId(), product.getHash());

                // 保存测试产品到数据库
                productService.save(product);
                logger.info("测试产品已保存到数据库 - ProductID: {}", product.getProductId());
            } else {
                // 正常产品：检查产品是否已使用
                if (productService.findByHashAndProductId(product.getHash(), product.getProductId()) != null) {
                    Map<String, Object> response = new HashMap<>();
                    response.put("message", "该商品已被使用");
                    response.put("result", null);
                    return AjaxResult.success(response);
                }

                // 验证产品hash
                if (!productService.checkHash(product)) {
                    return AjaxResult.error("产品hash值错误");
                }
            }

            // 创建订单
            Date now = new Date();
            String orderNumber = generateOrderNumber();
            Orders orders = ordersService.ordersInsert(product, uid, now, orderNumber);

            if (orders == null) {
                return AjaxResult.error("订单创建失败");
            }

            // 保存产品
            productService.save(product);

            // 更新用户余额
            RfUsers userAmount = userService.findByUIDUser(uid);
            userAmount.setBalance(userAmount.getBalance().add(product.getRefundAmount()));
            userService.updateAmountSum(userAmount);

            Product productResponse = new Product(product.getPrice(), product.getProductId(),
                    product.getRefundAmount(), product.getRefundPercent());
            OrdersResponse ordersResponse = new OrdersResponse(
                    orders.getOrderId(),
                    orders.getOrderTime(),
                    productResponse.getProductId(),
                    productResponse.getPrice(),
                    productResponse.getRefundAmount(),
                    productResponse.getRefundPercent(),
                    orders.getRefund() != null ? orders.getRefund() : false,
                    orders.getRefundState() != null ? orders.getRefundState() : false,
                    orders.getRefundTime(),
                    orders.getRefundMethod(),
                    orders.getRefundAccount(),
                    orders.getOrderNumber()
            );

            Map<String, Object> response = new HashMap<>();
            response.put("message", "用户订单添加完成");
            response.put("result", ordersResponse);
            return AjaxResult.success(response);
        } catch (Exception e) {
            logger.error("订单插入失败", e);
            return AjaxResult.error("订单插入服务异常");
        }
    }

    /**
     * 检查订单是否可退款
     * POST /api/orders/check
     */
    @PostMapping("/check")
    public AjaxResult ordersCheck(@RequestBody RefundCheckRequest ordersCheck) {
        try {
            List<OrdersResponse> orders = ordersCheck.getOrders();

            // 批量获取产品信息
            List<String> productIds = orders.stream()
                    .map(OrdersResponse::getProductid)
                    .distinct()
                    .collect(Collectors.toList());
            Map<String, Product> productMap = productService.findByProductIds(productIds);

            // 批量获取订单信息
            List<Integer> orderIds = orders.stream()
                    .map(OrdersResponse::getOrderid)
                    .collect(Collectors.toList());
            List<Orders> orderList = ordersService.getOrdersDetails(orderIds);
            Map<Integer, Orders> orderMap = orderList.stream()
                    .collect(Collectors.toMap(Orders::getOrderId, o -> o));

            boolean orderState = false;
            BigDecimal refundAmount = BigDecimal.ZERO;

            for (OrdersResponse orderResponse : orders) {
                Product prod = productMap.get(orderResponse.getProductid());
                Orders order = orderMap.get(orderResponse.getOrderid());

                if (order == null) {
                    return AjaxResult.error("未找到该订单", 404);
                }

                if (!ordersService.isRefundable(order)) {
                    return AjaxResult.error("订单需满5个月", 201);
                }

                if (prod != null) {
                    refundAmount = refundAmount.add(prod.getRefundAmount());
                }
            }

            if (refundAmount.compareTo(new BigDecimal("5000")) < 0) {
                return AjaxResult.error("订单退款金额小于5000", 202);
            }

            return AjaxResult.success("订单可退款");
        } catch (Exception e) {
            logger.error("订单检查失败", e);
            return AjaxResult.error("订单检查服务异常");
        }
    }

    /**
     * 生成订单号
     */
    private String generateOrderNumber() {
        return "ORD" + System.currentTimeMillis() + (int)(Math.random() * 1000);
    }
}
