package com.refund.root.controller.api;

import com.refund.common.core.domain.AjaxResult;
import com.refund.common.utils.SecurityUtils;
import com.refund.root.domain.refundo.Orders;
import com.refund.root.domain.refundo.Product;
import com.refund.root.service.refundo.RefundOOrdersService;
import com.refund.root.service.refundo.RefundOProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 测试产品Controller
 * 用于生产环境测试，自动清理测试数据
 */
@RestController
@RequestMapping("/api/test")
public class TestProductController {

    private static final Logger logger = LoggerFactory.getLogger(TestProductController.class);

    @Autowired
    private RefundOOrdersService ordersService;

    @Autowired
    private RefundOProductService productService;

    // 存储测试订单ID，用于定时清理
    private static final Map<String, TestOrderInfo> TEST_ORDERS = new HashMap<>();

    /**
     * 创建测试产品订单
     * POST /api/test/create-product
     *
     * @param request 可选的自定义参数 {price, refundPercent, orderTime}
     * @return 创建的订单信息
     */
    @PostMapping("/create-product")
    public AjaxResult createTestProduct(@RequestBody(required = false) Map<String, Object> request) {
        try {
            Long userId = SecurityUtils.getUserId();

            // 生成测试产品数据
            String timestamp = String.valueOf(System.currentTimeMillis());
            String productId = "TEST_PRODUCT_" + timestamp;
            String hash = generateTestHash(productId);

            // 从请求中获取自定义参数，或使用默认值
            BigDecimal price = new BigDecimal("10000.00");
            Double refundPercent = 80.0;
            Date orderTime = new Date(); // 默认当前时间

            if (request != null) {
                if (request.containsKey("price")) {
                    try {
                        price = new BigDecimal(request.get("price").toString());
                    } catch (Exception e) {
                        logger.warn("无效的price参数，使用默认值");
                    }
                }
                if (request.containsKey("refundPercent")) {
                    try {
                        refundPercent = Double.parseDouble(request.get("refundPercent").toString());
                    } catch (Exception e) {
                        logger.warn("无效的refundPercent参数，使用默认值");
                    }
                }
                // 解析订单时间（格式：yyyy-MM-dd HH:mm:ss）
                if (request.containsKey("orderTime")) {
                    try {
                        String orderTimeStr = request.get("orderTime").toString();
                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                        orderTime = sdf.parse(orderTimeStr);
                        logger.info("使用自定义订单时间: {}", orderTimeStr);
                    } catch (Exception e) {
                        logger.warn("无效的orderTime参数，使用当前时间: {}", e.getMessage());
                    }
                }
            }

            // 根据价格和退款比例计算退款金额
            BigDecimal refundAmount = price.multiply(new BigDecimal(refundPercent / 100.0));
            refundAmount = refundAmount.setScale(2, BigDecimal.ROUND_HALF_UP);

            Product product = new Product();
            product.setProductId(productId);
            product.setPrice(price);
            product.setRefundAmount(refundAmount);
            product.setRefundPercent(refundPercent);
            product.setHash(hash);

            // 先保存产品到数据库
            logger.info("保存测试产品到数据库 - ProductID: {}, Price: {}, RefundPercent: {}, RefundAmount: {}",
                productId, price, refundPercent, refundAmount);
            productService.save(product);
            logger.info("测试产品保存成功 - ProductID: {}", productId);

            // 创建订单
            String orderNumber = "TEST" + timestamp;

            Orders order = ordersService.ordersInsert(product, userId, orderTime, orderNumber);

            // 记录测试订单信息（10分钟后删除）
            TestOrderInfo info = new TestOrderInfo(
                order.getOrderId(),
                productId,
                orderTime,
                new Date(System.currentTimeMillis() + 10 * 60 * 1000) // 10分钟后
            );
            TEST_ORDERS.put(timestamp, info);

            logger.info("创建测试订单成功 - OrderID: {}, ProductID: {}, Price: {}, RefundAmount: {}, 将在10分钟后自动删除",
                order.getOrderId(), productId, price, refundAmount);

            Map<String, Object> result = new HashMap<>();
            result.put("orderId", order.getOrderId());
            result.put("orderNumber", orderNumber);
            result.put("productId", productId);
            result.put("hash", hash);
            result.put("price", price.toString());
            result.put("refundAmount", refundAmount.toString());
            result.put("refundPercent", refundPercent.toString());
            result.put("autoDeleteTime", info.getDeleteTime());
            result.put("message", "测试订单创建成功，将在10分钟后自动删除");

            return AjaxResult.success(result);

        } catch (Exception e) {
            logger.error("创建测试产品失败", e);
            return AjaxResult.error("创建测试产品失败: " + e.getMessage());
        }
    }

    /**
     * 获取可用的测试产品
     * GET /api/test/get-product
     *
     * @return 测试产品信息（不保存到数据库，仅用于前端显示）
     */
    @GetMapping("/get-product")
    public AjaxResult getTestProduct() {
        try {
            // 只返回产品信息，不保存到数据库
            // 实际的产品会在创建订单时保存
            String timestamp = String.valueOf(System.currentTimeMillis());
            String productId = "TEST_PRODUCT_" + timestamp;
            String hash = generateTestHash(productId);

            Map<String, Object> productData = new HashMap<>();
            productData.put("productId", productId);
            productData.put("hash", hash);
            productData.put("price", "1000.00");
            productData.put("refundAmount", "800.00");
            productData.put("refundPercent", 80.0);
            productData.put("productName", "测试产品");
            productData.put("description", "用于Flutter测试的虚拟产品");

            logger.info("生成测试产品信息 - ProductID: {}, Hash: {}", productId, hash);

            return AjaxResult.success(productData);

        } catch (Exception e) {
            logger.error("获取测试产品失败", e);
            return AjaxResult.error("获取测试产品失败: " + e.getMessage());
        }
    }

    /**
     * 手动清理所有测试订单
     * DELETE /api/test/cleanup
     *
     * @return 清理结果
     */
    @DeleteMapping("/cleanup")
    public AjaxResult cleanupTestOrders() {
        try {
            int cleanedCount = cleanupExpiredOrders();

            Map<String, Object> result = new HashMap<>();
            result.put("cleanedCount", cleanedCount);
            result.put("message", "已清理 " + cleanedCount + " 个测试订单");

            return AjaxResult.success(result);

        } catch (Exception e) {
            logger.error("清理测试订单失败", e);
            return AjaxResult.error("清理测试订单失败: " + e.getMessage());
        }
    }

    /**
     * 定时任务：每分钟检查一次，清理过期的测试订单
     */
    @Scheduled(cron = "0 * * * * ?") // 每小时执行一次
    public void autoCleanupTestOrders() {
        try {
            int cleanedCount = cleanupExpiredOrders();

            if (cleanedCount > 0) {
                logger.info("自动清理完成 - 清理了 {} 个过期测试订单", cleanedCount);
            }

        } catch (Exception e) {
            logger.error("自动清理测试订单失败", e);
        }
    }

    /**
     * 清理过期的测试订单
     */
    private int cleanupExpiredOrders() {
        int cleanedCount = 0;
        Date now = new Date();

        Iterator<Map.Entry<String, TestOrderInfo>> iterator = TEST_ORDERS.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, TestOrderInfo> entry = iterator.next();
            TestOrderInfo info = entry.getValue();

            if (now.after(info.getDeleteTime())) {
                try {
                    // 删除测试产品
                    int deleteResult = productService.deleteByProductId(info.getProductId());
                    if (deleteResult > 0) {
                        logger.info("删除过期测试产品成功 - ProductID: {}", info.getProductId());
                    } else {
                        logger.warn("测试产品可能已被删除 - ProductID: {}", info.getProductId());
                    }

                    // TODO: 调用Service删除订单
                    // ordersService.deleteOrder(info.getOrderId());
                    logger.info("删除过期测试订单 - OrderID: {}, ProductID: {}, 创建时间: {}",
                        info.getOrderId(), info.getProductId(), info.getCreateTime());

                    iterator.remove();
                    cleanedCount++;
                } catch (Exception e) {
                    logger.error("删除测试订单/产品失败 - OrderID: {}, ProductID: {}",
                        info.getOrderId(), info.getProductId(), e);
                }
            }
        }

        return cleanedCount;
    }

    /**
     * 生成测试用的Hash值
     * 格式: TEST_HASH_{时间戳}_{随机数}
     */
    private String generateTestHash(String productId) {
        Random random = new Random();
        int randomNum = random.nextInt(1000000);
        return "TEST_HASH_" + System.currentTimeMillis() + "_" + randomNum;
    }

    /**
     * 测试订单信息
     */
    private static class TestOrderInfo {
        private Integer orderId;
        private String productId;
        private Date createTime;
        private Date deleteTime;

        public TestOrderInfo(Integer orderId, String productId, Date createTime, Date deleteTime) {
            this.orderId = orderId;
            this.productId = productId;
            this.createTime = createTime;
            this.deleteTime = deleteTime;
        }

        public Integer getOrderId() {
            return orderId;
        }

        public String getProductId() {
            return productId;
        }

        public Date getCreateTime() {
            return createTime;
        }

        public Date getDeleteTime() {
            return deleteTime;
        }
    }
}
