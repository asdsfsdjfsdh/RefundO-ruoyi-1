package com.refund.root.service.refundo;

import com.refund.root.domain.refundo.Orders;
import com.refund.root.domain.refundo.Product;
import com.refund.root.mapper.refundo.OrdersMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * RefundO 订单服务
 */
@Service
public class RefundOOrdersService {

    @Autowired
    private OrdersMapper ordersMapper;

    /**
     * 根据订单ID查询订单
     */
    public Orders getOrderByOrderId(Integer orderId) {
        return ordersMapper.selectByOrderId(orderId);
    }

    /**
     * 根据订单ID查询订单详情
     */
    public Orders getOrderDetail(Integer orderId) {
        return ordersMapper.selectByOrderId(orderId);
    }

    /**
     * 根据用户ID查询订单列表（是否退款）
     */
    public List<Orders> ordersInit(Long uid, Boolean isRefund) {
        return ordersMapper.selectByUidAndRefund(uid, isRefund);
    }

    /**
     * 查询所有待退款订单（管理员）
     */
    public List<Orders> getAllRefundOrders() {
        return ordersMapper.selectAllRefundOrders();
    }

    /**
     * 批量根据订单ID查询订单详情
     */
    public List<Orders> getOrdersDetails(List<Integer> orderIds) {
        return ordersMapper.selectByOrderIds(orderIds);
    }

    /**
     * 创建订单
     */
    @Transactional
    public Orders ordersInsert(Product product, Long uid, Date orderTime, String orderNumber) {
        Orders orders = new Orders(product.getProductId(), uid, orderTime, orderNumber);
        ordersMapper.insert(orders);
        return orders;
    }

    /**
     * 判断订单是否可退款（需满5个月）
     */
    public boolean isRefundable(Orders order) {
        if (order == null || order.getOrderTime() == null) {
            return false;
        }

        // 计算5个月前的时间
        long fiveMonthsInMs = 150L * 24 * 60 * 60 * 1000; // 5个月（约150天）
        Date fiveMonthsAgo = new Date(System.currentTimeMillis() - fiveMonthsInMs);

        // 订单时间必须早于5个月前
        return order.getOrderTime().before(fiveMonthsAgo);
    }

    /**
     * 检查订单是否可退款
     */
    public boolean checkOrderRefundable(Integer orderId) {
        Orders order = ordersMapper.selectByOrderId(orderId);
        return isRefundable(order);
    }
}
