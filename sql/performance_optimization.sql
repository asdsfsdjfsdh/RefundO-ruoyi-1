-- ========================================
-- RefundO 性能优化 - 数据库索引优化
-- ========================================
-- 创建日期: 2025-01-29
-- 说明: 为常用查询字段添加索引，提升查询性能
-- ========================================

-- 1. rf_users 表索引优化
-- ========================================

-- 用户名索引（登录查询）
CREATE INDEX idx_username ON rf_users(username);

-- 邮箱索引（注册查询、找回密码）
CREATE INDEX idx_email ON rf_users(email);

-- 手机号索引（如果使用手机号登录）
CREATE INDEX idx_phone_number ON rf_users(phone_number);

-- 用户状态索引（查询正常用户）
CREATE INDEX idx_user_status ON rf_users(user_status);

-- 组合索引：用户名+状态（登录时常用）
CREATE INDEX idx_username_status ON rf_users(username, user_status);

-- 2. product 表索引优化
-- ========================================

-- 产品哈希索引（查找产品）
CREATE INDEX idx_product_hash ON product(hash);

-- 产品ID索引
CREATE INDEX idx_product_id ON product(product_id);

-- 3. orders 表索引优化
-- ========================================

-- 用户ID索引（查询用户订单）
CREATE INDEX idx_orders_user_id ON orders(user_id);

-- 产品哈希索引（查询产品订单）
CREATE INDEX idx_orders_product_hash ON orders(product_hash);

-- 订单状态索引（查询待处理订单）
CREATE INDEX idx_orders_status ON orders(refund_status);

-- 创建时间索引（按时间查询订单）
CREATE INDEX idx_orders_create_time ON orders(create_time);

-- 组合索引：用户ID+状态（我的订单查询）
CREATE INDEX idx_orders_user_status ON orders(user_id, refund_status);

-- 组合索引：用户ID+创建时间（订单列表排序）
CREATE INDEX idx_orders_user_time ON orders(user_id, create_time DESC);

-- 4. refund_order 表索引优化
-- ========================================

-- 用户ID索引（查询用户退款）
CREATE INDEX idx_refund_user_id ON refund_order(user_id);

-- 订单ID索引（查询订单的退款）
CREATE INDEX idx_refund_order_id ON refund_order(order_id);

-- 退款状态索引（查询待处理退款）
CREATE INDEX idx_refund_status ON refund_order(status);

-- 创建时间索引（按时间查询退款）
CREATE INDEX idx_refund_create_time ON refund_order(create_time);

-- 组合索引：状态+创建时间（管理员查看退款列表）
CREATE INDEX idx_refund_status_time ON refund_order(status, create_time DESC);

-- 5. email_verification 表索引优化
-- ========================================

-- 邮箱索引（查询验证码）
CREATE INDEX idx_email ON email_verification(email);

-- 类型索引（查询特定类型验证码）
CREATE INDEX idx_email_type ON email_verification(email, type);

-- 过期时间索引（清理过期验证码）
CREATE INDEX idx_expire_time ON email_verification(expire_time);

-- 组合索引：邮箱+类型+已使用（查询验证码）
CREATE INDEX idx_email_type_used ON email_verification(email, type, used);

-- 6. 系统表索引优化（如果使用ruoyi的表）
-- ========================================

-- sys_oper_log 操作日志表
CREATE INDEX idx_oper_time ON sys_oper_log(oper_time);
CREATE INDEX idx_oper_user ON sys_oper_log(oper_name);
CREATE INDEX idx_oper_status ON sys_oper_log(status);

-- sys_user 用户表
CREATE INDEX idx_user_status ON sys_user(status);
CREATE INDEX idx_user_dept ON sys_user(dept_id);

-- 7. 全文索引（如果需要全文搜索）
-- ========================================

-- 注意：MySQL 5.7.6+ 支持InnoDB全文索引
-- 产品名称全文索引（如需搜索功能）
-- ALTER TABLE product ADD FULLTEXT INDEX ft_product_name(product_name);

-- 8. 分区表优化（适用于大数据量表）
-- ========================================

-- 注意：分区表需要根据实际业务场景选择
-- 以下是按月分区示例（适用于orders表）

-- ALTER TABLE orders PARTITION BY RANGE (YEAR(create_time) * 100 + MONTH(create_time)) (
--     PARTITION p202501 VALUES LESS THAN (202502),
--     PARTITION p202502 VALUES LESS THAN (202503),
--     PARTITION p202503 VALUES LESS THAN (202504),
--     PARTITION p202504 VALUES LESS THAN (202505),
--     PARTITION p202505 VALUES LESS THAN (202506),
--     PARTITION p202506 VALUES LESS THAN (202507),
--     PARTITION p202507 VALUES LESS THAN (202508),
--     PARTITION p202508 VALUES LESS THAN (202509),
--     PARTITION p202509 VALUES LESS THAN (202510),
--     PARTITION p202510 VALUES LESS THAN (202511),
--     PARTITION p202511 VALUES LESS THAN (202512),
--     PARTITION p202512 VALUES LESS THAN (202513),
--     PARTITION p_max VALUES LESS THAN MAXVALUE
-- );

-- 9. 索引维护建议
-- ========================================

-- 定期分析表（更新统计信息）
-- ANALYZE TABLE rf_users;
-- ANALYZE TABLE orders;
-- ANALYZE TABLE refund_order;

-- 定期优化表（回收空间）
-- OPTIMIZE TABLE rf_users;
-- OPTIMIZE TABLE orders;
-- OPTIMIZE TABLE refund_order;

-- 查看索引使用情况
-- SELECT
--     TABLE_NAME,
--     INDEX_NAME,
--     SEQ_IN_INDEX,
--     COLUMN_NAME,
--     CARDINALITY
-- FROM
--     information_schema.STATISTICS
-- WHERE
--     TABLE_SCHEMA = 'ruoyi'
-- ORDER BY
--     TABLE_NAME, INDEX_NAME, SEQ_IN_INDEX;

-- 查看未使用的索引（需要启用performance_schema）
-- SELECT
--     object_schema,
--     object_name,
--     index_name
-- FROM
--     performance_schema.table_io_waits_summary_by_index_usage
-- WHERE
--     index_name IS NOT NULL
--     AND count_star = 0
--     AND object_schema = 'ruoyi'
-- ORDER BY
--     object_schema, object_name;

-- 10. 执行计划分析
-- ========================================

-- 使用EXPLAIN分析查询性能
-- EXPLAIN SELECT * FROM rf_users WHERE username = 'test';
-- EXPLAIN SELECT * FROM orders WHERE user_id = 1 ORDER BY create_time DESC;
-- EXPLAIN SELECT * FROM refund_order WHERE status = 0 AND user_id = 1;

-- ========================================
-- 注意事项
-- ========================================
-- 1. 索引不是越多越好，每个索引都会占用存储空间并降低写入性能
-- 2. 频繁更新的字段不建议建索引
-- 3. 区分度低的字段（如性别）不建议建索引
-- 4. 组合索引遵循最左前缀原则
-- 5. 定期监控索引使用情况，删除未使用的索引
-- 6. 考虑使用覆盖索引减少回表操作
-- 7. 索引字段不宜过长，考虑使用前缀索引
