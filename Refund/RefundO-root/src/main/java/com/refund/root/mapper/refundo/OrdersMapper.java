package com.refund.root.mapper.refundo;

import com.refund.root.domain.refundo.Orders;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * 订单Mapper接口
 */
@Mapper
public interface OrdersMapper {

    /**
     * 根据订单ID查询订单
     */
    Orders selectByOrderId(@Param("orderId") Integer orderId);

    /**
     * 根据用户ID查询订单列表
     */
    List<Orders> selectByUid(@Param("uid") Long uid);

    /**
     * 根据用户ID和是否退款查询订单列表
     */
    List<Orders> selectByUidAndRefund(@Param("uid") Long uid, @Param("isRefund") Boolean isRefund);

    /**
     * 查询所有待退款订单
     */
    List<Orders> selectAllRefundOrders();

    /**
     * 批量根据订单ID查询订单详情
     */
    List<Orders> selectByOrderIds(@Param("orderIds") List<Integer> orderIds);

    /**
     * 新增订单
     */
    int insert(Orders orders);

    /**
     * 更新订单
     */
    int update(Orders orders);

    /**
     * 更新订单退款状态
     */
    int updateRefundStatus(@Param("orderId") Integer orderId, @Param("isRefund") Boolean isRefund,
                          @Param("refundState") Boolean refundState, @Param("refundTime") Date refundTime,
                          @Param("refundMethod") Integer refundMethod, @Param("refundAccount") String refundAccount);

    /**
     * 根据订单号查询订单
     */
    Orders selectByOrderNumber(@Param("orderNumber") String orderNumber);
}
