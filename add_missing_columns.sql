-- 添加 refund_requests 表缺失的字段
-- 执行前请先备份数据库

-- 替换为实际的数据库名
USE your_database_name;

-- 添加 order_id 字段（如果不存在）
-- 如果字段已存在，执行时会报错，可以忽略
ALTER TABLE refund_requests ADD COLUMN order_id BIGINT COMMENT '订单ID' AFTER scan_ids;

-- 添加 order_number 字段
ALTER TABLE refund_requests ADD COLUMN order_number VARCHAR(100) COMMENT '订单编号' AFTER order_id;

-- 添加 product_id 字段
ALTER TABLE refund_requests ADD COLUMN product_id BIGINT COMMENT '产品ID' AFTER order_number;

-- 验证字段是否添加成功
SHOW COLUMNS FROM refund_requests;
