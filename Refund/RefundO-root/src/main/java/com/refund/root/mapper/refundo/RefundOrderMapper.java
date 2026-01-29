package com.refund.root.mapper.refundo;

import com.refund.root.domain.refundo.RefundOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * 退款申请Mapper接口
 */
@Mapper
public interface RefundOrderMapper {

    /**
     * 根据退款ID查询退款申请
     */
    RefundOrder selectByRefundId(@Param("refundId") Integer refundId);

    /**
     * 根据用户ID查询退款申请列表
     */
    List<RefundOrder> selectByUid(@Param("uid") Long uid);

    /**
     * 查询所有退款申请
     */
    List<RefundOrder> selectAll();

    /**
     * 新增退款申请
     */
    int insert(RefundOrder refundOrder);

    /**
     * 更新退款申请状态
     */
    int updateState(@Param("refundId") Integer refundId, @Param("state") Boolean state,
                   @Param("approvalTime") Date approvalTime);

    /**
     * 根据订单ID查询退款申请
     */
    RefundOrder selectByOrderId(@Param("orderId") Integer orderId);
}
