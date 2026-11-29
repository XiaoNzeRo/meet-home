-- ==============================================
-- 续约申请表 lease_renewal_request
-- 用于记录续约申请的“下一期参数”，与原租约关联
-- ==============================================

CREATE TABLE `lease_renewal_request` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `lease_agreement_id` BIGINT NOT NULL COMMENT '关联租约ID',
    `requested_lease_term_id` BIGINT NOT NULL COMMENT '申请租期ID',
    `requested_payment_type_id` BIGINT NOT NULL COMMENT '申请支付方式ID',
    `requested_rent` DECIMAL(10, 2) NOT NULL COMMENT '申请租金（元/月）',
    `requested_lease_start_date` DATE NOT NULL COMMENT '申请租约开始日期',
    `requested_lease_end_date` DATE NOT NULL COMMENT '申请租约结束日期',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '申请状态：1-待确认 2-已确认 3-已应用 4-已取消 5-已拒绝',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    INDEX `idx_agreement_status_time` (`lease_agreement_id`, `status`, `update_time`),
    INDEX `idx_agreement_id` (`lease_agreement_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='续约申请表';
