-- ----------------------------
-- 预约提醒记录表结构
-- ----------------------------
DROP TABLE IF EXISTS `appointment_reminder_record`;
CREATE TABLE `appointment_reminder_record`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `appointment_id` bigint NOT NULL COMMENT '预约id（逻辑外键）',
  `remind_type` tinyint NOT NULL COMMENT '提醒类型（1=预约前24小时，2=预约前2小时）',
  `notice_id` bigint NULL DEFAULT NULL COMMENT '通知id（可为空）',
  `remind_time` datetime NULL DEFAULT NULL COMMENT '提醒触发时间',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` tinyint(1) NULL DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_appointment_reminder_record`(`appointment_id`, `remind_type`) USING BTREE,
  INDEX `idx_appointment_reminder_record_appointment`(`appointment_id`) USING BTREE,
  INDEX `idx_appointment_reminder_record_remind_time`(`remind_time`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '预约提醒记录表' ROW_FORMAT = DYNAMIC;
