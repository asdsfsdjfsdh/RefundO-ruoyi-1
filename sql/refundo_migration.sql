-- =============================================
-- RefundO 项目迁移到 ruoyi 的数据库表
-- 执行前请备份数据库
-- =============================================

-- ----------------------------
-- 1. 修改 rf_users 表，新增 RefundO 需要的字段（只添加不存在的字段）
-- ----------------------------
-- 添加银行卡号字段
ALTER TABLE rf_users ADD COLUMN card_number VARCHAR(100) COMMENT '银行卡号';

-- 添加已退款金额字段
ALTER TABLE rf_users ADD COLUMN refunded_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '已退款金额';

-- 添加是否管理员字段
ALTER TABLE rf_users ADD COLUMN is_admin TINYINT(1) DEFAULT 0 COMMENT '是否管理员: 0-否 1-是';

SELECT 'rf_users 表字段添加完成（如字段已存在会报错，可忽略）' AS message;

-- ----------------------------
-- 2. 创建产品表 (product)
-- ----------------------------
DROP TABLE IF EXISTS `product`;
CREATE TABLE `product` (
  `hash` varchar(100) NOT NULL COMMENT '产品hash安全值',
  `product_id` varchar(100) NOT NULL COMMENT '商品ID',
  `price` decimal(10,2) NOT NULL COMMENT '商品价格',
  `refund_percent` double NOT NULL COMMENT '返还比例',
  `refund_amount` decimal(10,2) NOT NULL COMMENT '返还金额',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`hash`, `product_id`),
  KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='产品表';

SELECT 'product 表创建完成' AS message;

-- ----------------------------
-- 3. 创建订单表 (orders)
-- ----------------------------
DROP TABLE IF EXISTS `orders`;
CREATE TABLE `orders` (
  `order_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `order_number` varchar(100) NOT NULL COMMENT '订单号',
  `product_id` varchar(100) NOT NULL COMMENT '商品ID',
  `uid` bigint(20) NOT NULL COMMENT '用户ID',
  `order_time` datetime NOT NULL COMMENT '下单时间',
  `is_refund` tinyint(1) DEFAULT 0 COMMENT '是否退款: 0-否 1-是',
  `refund_state` tinyint(1) DEFAULT 0 COMMENT '退款状态: 0-未退款 1-已退款',
  `refund_time` datetime DEFAULT NULL COMMENT '退款时间',
  `refund_method` int(11) DEFAULT NULL COMMENT '退款方式: 0-手机号 1-SankMoney 2-WAVE',
  `refund_account` varchar(200) DEFAULT NULL COMMENT '退款账户',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`order_id`),
  UNIQUE KEY `uk_order_number` (`order_number`),
  KEY `idx_uid` (`uid`),
  KEY `idx_product_id` (`product_id`),
  KEY `idx_order_time` (`order_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

SELECT 'orders 表创建完成' AS message;

-- ----------------------------
-- 4. 创建退款申请表 (refund_order)
-- ----------------------------
DROP TABLE IF EXISTS `refund_order`;
CREATE TABLE `refund_order` (
  `refund_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '退款ID',
  `order_id` int(11) NOT NULL COMMENT '订单ID',
  `order_number` varchar(100) NOT NULL COMMENT '订单号',
  `uid` bigint(20) NOT NULL COMMENT '用户ID',
  `product_id` varchar(100) NOT NULL COMMENT '商品ID',
  `time` datetime NOT NULL COMMENT '申请时间',
  `method` int(11) NOT NULL COMMENT '退款方式: 0-手机号 1-SankMoney 2-WAVE',
  `account` varchar(200) NOT NULL COMMENT '退款账户',
  `state` tinyint(1) DEFAULT 0 COMMENT '审批状态: 0-待审批 1-已通过 2-已拒绝',
  `approval_time` datetime DEFAULT NULL COMMENT '审批时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`refund_id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_uid` (`uid`),
  KEY `idx_state` (`state`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='退款申请表';

SELECT 'refund_order 表创建完成' AS message;

-- ----------------------------
-- 5. 创建验证码表 (email_verification)
-- ----------------------------
DROP TABLE IF EXISTS `email_verification`;
CREATE TABLE `email_verification` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `email` varchar(100) NOT NULL COMMENT '邮箱地址',
  `code` varchar(10) NOT NULL COMMENT '验证码',
  `type` varchar(20) NOT NULL COMMENT '类型: REGISTER-注册 FINDBACK-找回密码',
  `expire_time` datetime NOT NULL COMMENT '过期时间',
  `used` tinyint(1) DEFAULT 0 COMMENT '是否已使用: 0-否 1-是',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_email` (`email`),
  KEY `idx_expire_time` (`expire_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='邮箱验证码表';

SELECT 'email_verification 表创建完成' AS message;

-- ----------------------------
-- 执行完成提示
-- ----------------------------
SELECT '✅ RefundO 数据库迁移完成！' AS message;
