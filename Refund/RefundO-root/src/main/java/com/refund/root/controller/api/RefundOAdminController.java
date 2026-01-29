package com.refund.root.controller.api;

import com.refund.common.core.domain.AjaxResult;
import com.refund.common.core.controller.BaseController;
import com.refund.root.domain.dto.OrdersApproveRequest;
import com.refund.root.service.refundo.RefundOAdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * RefundO 管理员 API Controller
 * 路径前缀: /api/admin
 */
@RestController
@RequestMapping("/api/admin")
public class RefundOAdminController extends BaseController {

    @Autowired
    private RefundOAdminService adminService;

    /**
     * 审批退款申请
     * POST /api/admin/approve
     *
     * @param request 审批请求参数
     * @return 审批结果
     */
    @PostMapping("/approve")
    public AjaxResult approveRefund(@RequestBody OrdersApproveRequest request) {
        try {
            int result = adminService.approveRefund(
                    request.getRefunds().getRefundId(),
                    request.getRefunds().getOrderId(),
                    request.getApproveType()
            );

            if (result == 0) {
                return AjaxResult.error("订单不存在或状态不正确", 404);
            } else if (result == -1) {
                return AjaxResult.error("审批退款申请服务异常");
            }

            Map<String, Object> response = new HashMap<>();
            response.put("message", "退款申请审批成功");
            response.put("result", true);
            return AjaxResult.success(response);
        } catch (Exception e) {
            logger.error("审批退款申请失败", e);
            return AjaxResult.error("审批退款申请服务异常");
        }
    }
}
