-- ----------------------------
-- 报修相关表结构
-- ----------------------------

DROP TABLE IF EXISTS `repair_order_image`;
DROP TABLE IF EXISTS `repair_order`;
DROP TABLE IF EXISTS `repair_category`;

-- ----------------------------
-- 报修类别表（支持父子级）
-- ----------------------------
CREATE TABLE `repair_category` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `parent_id` bigint NULL DEFAULT 0 COMMENT '父级id（逻辑外键）',
  `name` varchar(64) NOT NULL COMMENT '类别名称',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序值（越小越靠前）',
  `is_enabled` tinyint(1) NOT NULL DEFAULT 1 COMMENT '是否启用（1=启用，0=禁用）',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` tinyint(1) NULL DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_parent_id_sort`(`parent_id`, `sort`) USING BTREE,
  INDEX `idx_is_enabled`(`is_enabled`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '报修类别表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- 报修工单表
-- ----------------------------
CREATE TABLE `repair_order` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint NOT NULL COMMENT '用户id（逻辑外键）',
  `lease_agreement_id` bigint NOT NULL COMMENT '租约id（逻辑外键）',
  `apartment_id` bigint NOT NULL COMMENT '公寓id（逻辑外键）',
  `room_id` bigint NOT NULL COMMENT '房间id（逻辑外键）',
  `contact_name` varchar(50) NOT NULL COMMENT '联系人姓名',
  `contact_phone` varchar(20) NOT NULL COMMENT '联系人电话',
  `category_id` bigint NOT NULL COMMENT '故障类别id（逻辑外键）',
  `description` varchar(500) NOT NULL COMMENT '问题描述',
  `preferred_visit_time` datetime NULL DEFAULT NULL COMMENT '期望上门时间',
  `scheduled_time` datetime NULL DEFAULT NULL COMMENT '预约上门时间',
  `status` tinyint NOT NULL COMMENT '工单状态（1=待审核，2=已驳回，3=待预约，4=已预约，5=待验收，6=已完成，7=已取消）',
  `audit_remark` varchar(255) NULL DEFAULT NULL COMMENT '审核备注/驳回原因',
  `maintainer_name` varchar(50) NULL DEFAULT NULL COMMENT '维修人员姓名',
  `maintainer_phone` varchar(20) NULL DEFAULT NULL COMMENT '维修人员电话',
  `finish_time` datetime NULL DEFAULT NULL COMMENT '维修完成时间',
  `accept_time` datetime NULL DEFAULT NULL COMMENT '租客验收时间',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` tinyint(1) NULL DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_status_ct`(`user_id`, `status`, `create_time`) USING BTREE,
  INDEX `idx_lease_agreement_id`(`lease_agreement_id`) USING BTREE,
  INDEX `idx_apartment_room_status`(`apartment_id`, `room_id`, `status`) USING BTREE,
  INDEX `idx_scheduled_time`(`scheduled_time`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '报修工单表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- 报修图片表
-- ----------------------------
CREATE TABLE `repair_order_image` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `repair_order_id` bigint NOT NULL COMMENT '报修工单id（逻辑外键）',
  `url` varchar(500) NOT NULL COMMENT '图片地址',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序值',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` tinyint(1) NULL DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_repair_order_id`(`repair_order_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '报修图片表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- 初始化报修类别（可按需扩展）
-- ----------------------------
INSERT INTO `repair_category` (`id`, `parent_id`, `name`, `sort`, `is_enabled`, `create_time`, `update_time`, `is_deleted`)
VALUES
  (1, 0, '水电', 1, 1, NOW(), NOW(), 0),
  (2, 0, '木工', 2, 1, NOW(), NOW(), 0),
  (3, 0, '家电', 3, 1, NOW(), NOW(), 0),
  (4, 0, '卫浴', 4, 1, NOW(), NOW(), 0),
  (5, 1, '日光灯', 1, 1, NOW(), NOW(), 0),
  (6, 1, '插座/开关', 2, 1, NOW(), NOW(), 0),
  (7, 1, '水龙头漏水', 3, 1, NOW(), NOW(), 0),
  (8, 2, '门损坏', 1, 1, NOW(), NOW(), 0),
  (9, 2, '柜门/抽屉', 2, 1, NOW(), NOW(), 0),
  (10, 3, '空调', 1, 1, NOW(), NOW(), 0),
  (11, 3, '冰箱', 2, 1, NOW(), NOW(), 0),
  (12, 3, '洗衣机', 3, 1, NOW(), NOW(), 0),
  (13, 4, '马桶', 1, 1, NOW(), NOW(), 0),
  (14, 4, '淋浴花洒', 2, 1, NOW(), NOW(), 0);
