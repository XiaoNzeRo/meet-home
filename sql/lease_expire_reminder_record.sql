-- ----------------------------
-- 租约到期提醒记录表结构
-- ----------------------------
DROP TABLE IF EXISTS `lease_expire_reminder_record`;
CREATE TABLE `lease_expire_reminder_record`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `lease_agreement_id` bigint NOT NULL COMMENT '租约id（逻辑外键）',
  `days_before` int NOT NULL COMMENT '提前提醒天数（如7/1）',
  `notice_id` bigint NULL DEFAULT NULL COMMENT '通知id（可为空）',
  `remind_time` datetime NULL DEFAULT NULL COMMENT '提醒触发时间',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` tinyint(1) NULL DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_lease_expire_reminder_record`(`lease_agreement_id`, `days_before`) USING BTREE,
  INDEX `idx_lease_expire_reminder_lease`(`lease_agreement_id`) USING BTREE,
  INDEX `idx_lease_expire_reminder_remind_time`(`remind_time`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '租约到期提醒记录表' ROW_FORMAT = DYNAMIC;
