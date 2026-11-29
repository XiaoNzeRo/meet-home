-- ==============================================
-- 支付订单表 payment_order
-- 用于记录签约首付、月租账单、水电费等各类支付订单
-- ==============================================

CREATE TABLE `payment_order` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `order_no` VARCHAR(64) NOT NULL COMMENT '订单号',
    `user_id` VARCHAR(64) NOT NULL COMMENT '用户ID',
    `lease_agreement_id` BIGINT DEFAULT NULL COMMENT '关联租约ID',
    `room_id` BIGINT DEFAULT NULL COMMENT '房间ID',
    `apartment_id` BIGINT DEFAULT NULL COMMENT '公寓ID',
    `biz_type` TINYINT NOT NULL DEFAULT 1 COMMENT '业务类型：1-签约首付 2-月租账单 3-水费 4-电费 5-物业费',
    `amount` DECIMAL(10, 2) NOT NULL COMMENT '支付金额',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '订单状态：1-待支付 2-已支付 3-已关闭',
    `pay_channel` TINYINT DEFAULT 1 COMMENT '支付渠道：1-模拟支付 2-支付宝 3-微信支付',
    `pay_time` DATETIME DEFAULT NULL COMMENT '支付时间',
    `mock_trade_no` VARCHAR(128) DEFAULT NULL COMMENT '模拟交易流水号',
    `remark` VARCHAR(512) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    -- 订单号唯一索引
    UNIQUE INDEX `uniq_order_no` (`order_no`),
    -- 用户+业务类型+状态索引（用于查询用户某类型的待支付订单）
    INDEX `idx_user_biz_status` (`user_id`, `biz_type`, `status`, `create_time`),
    -- 租约+业务类型+状态索引（用于幂等检查：同一租约同一业务类型是否已有待支付订单）
    INDEX `idx_agreement_biz_status` (`lease_agreement_id`, `biz_type`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='支付订单表';
