-- 检查退款交易记录和凭证数据
-- 使用: mysql -u root -p refund_o < check_receipt_data.sql

-- 1. 查看所有退款交易记录
SELECT
    rt.trans_id AS '交易ID',
    rt.request_id AS '申请ID',
    rt.trans_status AS '交易状态(0创建,1完成,2失败)',
    rt.remittance_receipt AS '汇款凭证',
    rt.refund_number AS '交易编号',
    rt.create_time AS '创建时间'
FROM refund_transactions rt
ORDER BY rt.update_time DESC
LIMIT 10;

-- 2. 查看所有退款申请的状态
SELECT
    rr.request_id AS '申请ID',
    rr.request_status AS '状态(0待审,1通过,2拒绝,4完成,5失败)',
    rr.order_number AS '订单号',
    rr.amount AS '金额',
    rr.create_time AS '创建时间'
FROM refund_requests rr
ORDER BY rr.update_time DESC
LIMIT 10;

-- 3. 关联查询：查看有交易凭证的退款记录
SELECT
    rr.request_id AS '申请ID',
    rr.request_status AS '申请状态',
    rr.order_number AS '订单号',
    rt.trans_id AS '交易ID',
    rt.trans_status AS '交易状态',
    rt.remittance_receipt AS '汇款凭证'
FROM refund_requests rr
LEFT JOIN refund_transactions rt ON rr.request_id = rt.request_id
WHERE rr.request_status = 4  -- 交易完成
ORDER BY rr.update_time DESC
LIMIT 10;
