-- 新增租金账单覆盖周期字段（仅租金类订单使用）
ALTER TABLE `payment_order`
  ADD COLUMN `period_start_date` DATE NULL COMMENT '租金覆盖开始日期（含）' AFTER `remark`,
  ADD COLUMN `period_end_date` DATE NULL COMMENT '租金覆盖结束日期（不含）' AFTER `period_start_date`;
