-- ----------------------------
-- 向量数据管理表结构
-- ----------------------------

-- 房间向量索引状态表
DROP TABLE IF EXISTS `vector_room_index`;
CREATE TABLE `vector_room_index`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `room_id` bigint NOT NULL COMMENT '房间id（逻辑外键）',
  `vector_type` tinyint NOT NULL DEFAULT 1 COMMENT '向量类型（1=ROOM）',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '向量索引状态（0=未生成，1=处理中，2=已生成，3=生成失败）',
  `chunk_count` int NOT NULL DEFAULT 0 COMMENT '向量分片数量',
  `last_index_time` datetime NULL DEFAULT NULL COMMENT '最后索引时间',
  `last_error` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '最近一次错误信息',
  `create_time` timestamp NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` timestamp NULL DEFAULT NULL COMMENT '更新时间',
  `is_deleted` tinyint NULL DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_vector_room_index_room_id`(`room_id`) USING BTREE,
  INDEX `idx_vector_room_index_status`(`status`) USING BTREE,
  INDEX `idx_vector_room_index_type_status`(`vector_type`, `status`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '房间向量索引状态表' ROW_FORMAT = DYNAMIC;

-- 文档向量索引表
DROP TABLE IF EXISTS `vector_document`;
CREATE TABLE `vector_document`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `vector_type` tinyint NOT NULL DEFAULT 2 COMMENT '向量类型（2=DOCUMENT）',
  `document_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '文档名称',
  `file_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '文件原始名称',
  `file_url` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '文件访问URL',
  `file_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '文件类型（扩展名或MIME）',
  `file_size` bigint NOT NULL COMMENT '文件大小（字节）',
  `file_hash` char(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '文件内容哈希（SHA-256）',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '向量索引状态（0=未生成，1=处理中，2=已生成，3=生成失败）',
  `chunk_count` int NOT NULL DEFAULT 0 COMMENT '向量分片数量',
  `last_index_time` datetime NULL DEFAULT NULL COMMENT '最后索引时间',
  `last_error` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '最近一次错误信息',
  `create_time` timestamp NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` timestamp NULL DEFAULT NULL COMMENT '更新时间',
  `is_deleted` tinyint NULL DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_vector_document_status`(`status`) USING BTREE,
  INDEX `idx_vector_document_type_status`(`vector_type`, `status`) USING BTREE,
  INDEX `idx_vector_document_hash`(`file_hash`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '文档向量索引表' ROW_FORMAT = DYNAMIC;
