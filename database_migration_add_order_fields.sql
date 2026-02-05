-- 数据库迁移脚本：为 refund_requests 表添加订单相关字段
-- 执行日期: 2026-02-02
-- 描述: 统一退款申请表，添加 order_id, order_number, product_id 字段

USE ruoyi;

-- 添加 order_id 字段
ALTER TABLE refund_requests ADD COLUMN order_id INT NULL COMMENT '订单ID';

-- 添加 order_number 字段
ALTER TABLE refund_requests ADD COLUMN order_number VARCHAR(100) NULL COMMENT '订单号';

-- 添加 product_id 字段
ALTER TABLE refund_requests ADD COLUMN product_id VARCHAR(100) NULL COMMENT '产品ID';

-- 添加索引以提高查询性能
ALTER TABLE refund_requests ADD INDEX idx_order_id (order_id);
ALTER TABLE refund_requests ADD INDEX idx_order_number (order_number);
ALTER TABLE refund_requests ADD INDEX idx_user_id (user_id);

-- 验证字段是否添加成功
SELECT
    COLUMN_NAME,
    DATA_TYPE,
    IS_NULLABLE,
    COLUMN_DEFAULT,
    COLUMN_COMMENT
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_SCHEMA = 'ruoyi'
  AND TABLE_NAME = 'refund_requests'
  AND COLUMN_NAME IN ('order_id', 'order_number', 'product_id')
ORDER BY ORDINAL_POSITION;

-- 如果 refund_order 表中有现有数据，可以选择迁移数据到 refund_requests 表
-- 注意：此步骤需要根据实际业务逻辑决定是否执行

/*
-- 数据迁移脚本（可选）：将 refund_order 表的数据同步到 refund_requests 表
-- 注意：这只是一个示例，实际执行前需要仔细检查数据

INSERT INTO refund_requests (
    request_status,
    amount,
    user_id,
    payment_method,
    payment_number,
    request_number,
    scan_ids,
    order_id,
    order_number,
    product_id,
    create_time,
    update_time
)
SELECT
    CASE WHEN ro.state = false THEN 0 ELSE 1 END as request_status,
    p.refund_amount as amount,
    ro.uid as user_id,
    ro.method as payment_method,
    ro.account as payment_number,
    CONCAT('RFQ', DATE_FORMAT(ro.time, '%Y%m%d'), LPAD(ro.refund_id, 5, '0')) as request_number,
    '' as scan_ids,
    ro.order_id,
    ro.order_number,
    ro.product_id,
    ro.time as create_time,
    ro.update_time
FROM refund_order ro
LEFT JOIN product p ON ro.product_id = p.product_id
WHERE NOT EXISTS (
    SELECT 1 FROM refund_requests rr
    WHERE rr.order_id = ro.order_id
);

-- 数据迁移完成后，可以考虑删除 refund_order 表（经过充分测试后）
-- DROP TABLE refund_order;
*/
