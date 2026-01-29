package com.refund.framework.service;

import com.refund.system.domain.SysOperLog;
import com.refund.system.service.ISysOperLogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * 异步审计日志服务
 * 异步记录审计日志，不阻塞主业务
 */
@Service
public class AsyncAuditService {

    private static final Logger logger = LoggerFactory.getLogger(AsyncAuditService.class);

    @Autowired
    private ISysOperLogService operLogService;

    /**
     * 异步保存审计日志
     */
    @Async("auditExecutor")
    public void saveOperLogAsync(SysOperLog operLog) {
        try {
            logger.debug("开始异步保存审计日志: {}", operLog.getOperUrl());
            operLogService.insertOperlog(operLog);
            logger.debug("审计日志保存成功: {}", operLog.getOperUrl());
        } catch (Exception e) {
            logger.error("异步保存审计日志失败: {}", operLog.getOperUrl(), e);
            // 审计日志失败不影响主业务
        }
    }

    /**
     * 异步批量保存审计日志
     */
    @Async("auditExecutor")
    public void batchSaveOperLogAsync(java.util.List<SysOperLog> operLogs) {
        try {
            logger.info("开始异步批量保存审计日志，数量: {}", operLogs.size());
            for (SysOperLog operLog : operLogs) {
                operLogService.insertOperlog(operLog);
            }
            logger.info("批量审计日志保存成功，数量: {}", operLogs.size());
        } catch (Exception e) {
            logger.error("异步批量保存审计日志失败", e);
        }
    }
}
