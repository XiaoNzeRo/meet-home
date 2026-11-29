-- ----------------------------
-- 圈子举报与封禁支持
-- ----------------------------

-- 帖子举报表
CREATE TABLE IF NOT EXISTS `post_report` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `post_id` bigint NOT NULL COMMENT '被举报帖子id（逻辑外键）',
  `reported_user_id` bigint NOT NULL COMMENT '被举报帖子作者id（逻辑外键）',
  `reporter_id` bigint NOT NULL COMMENT '举报人id（逻辑外键）',
  `reason` varchar(200) NOT NULL COMMENT '举报理由',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '处理状态（0=待处理，1=已通过，2=已驳回）',
  `handle_user_id` bigint NULL DEFAULT NULL COMMENT '处理人id（管理员）',
  `handle_remark` varchar(255) NULL DEFAULT NULL COMMENT '处理备注',
  `handle_time` datetime NULL DEFAULT NULL COMMENT '处理时间',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` tinyint(1) NULL DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_post_reporter` (`post_id`, `reporter_id`) USING BTREE,
  KEY `idx_status_ct` (`status`, `create_time`) USING BTREE,
  KEY `idx_post_id` (`post_id`) USING BTREE,
  KEY `idx_reported_user_id` (`reported_user_id`) USING BTREE,
  KEY `idx_reporter_id` (`reporter_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '帖子举报表' ROW_FORMAT = DYNAMIC;

-- 补充帖子状态含义（封禁）
ALTER TABLE `post`
  MODIFY COLUMN `status` tinyint(1) DEFAULT 0 COMMENT '状态：0-正常，1-已删除，2-已封禁';
