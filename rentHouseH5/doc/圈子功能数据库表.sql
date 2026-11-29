-- 圈子功能数据库表创建脚本
-- 寓见租赁系统 - 圈子模块
-- 创建时间: 2026-01-04

USE lease;

-- 1. 帖子表
DROP TABLE IF EXISTS `post`;
CREATE TABLE `post` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '帖子ID',
  `user_id` BIGINT(20) NOT NULL COMMENT '发帖人ID',
  `title` VARCHAR(100) DEFAULT NULL COMMENT '标题（可选）',
  `content` TEXT NOT NULL COMMENT '帖子内容',
  `image_urls` TEXT DEFAULT NULL COMMENT '图片URL列表（JSON格式）',
  `like_count` INT(11) DEFAULT 0 COMMENT '点赞数',
  `comment_count` INT(11) DEFAULT 0 COMMENT '评论数',
  `view_count` INT(11) DEFAULT 0 COMMENT '浏览次数',
  `status` TINYINT(1) DEFAULT 0 COMMENT '状态：0-正常，1-已删除',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_create_time` (`create_time`),
  KEY `idx_status` (`status`),
  KEY `idx_hot` (`like_count`, `comment_count`, `view_count`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子表';

-- 2. 帖子点赞表
DROP TABLE IF EXISTS `post_like`;
CREATE TABLE `post_like` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '点赞ID',
  `post_id` BIGINT(20) NOT NULL COMMENT '帖子ID',
  `user_id` BIGINT(20) NOT NULL COMMENT '点赞用户ID',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_post_user` (`post_id`, `user_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子点赞表';

-- 3. 评论表
DROP TABLE IF EXISTS `post_comment`;
CREATE TABLE `post_comment` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '评论ID',
  `post_id` BIGINT(20) NOT NULL COMMENT '帖子ID',
  `user_id` BIGINT(20) NOT NULL COMMENT '评论用户ID',
  `parent_id` BIGINT(20) DEFAULT NULL COMMENT '父评论ID，null表示一级评论',
  `reply_to_user_id` BIGINT(20) DEFAULT NULL COMMENT '回复的用户ID，二级评论时使用',
  `content` VARCHAR(500) NOT NULL COMMENT '评论内容',
  `like_count` INT(11) DEFAULT 0 COMMENT '点赞数',
  `status` TINYINT(1) DEFAULT 0 COMMENT '状态：0-正常，1-已删除',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_post_id` (`post_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论表';

-- 4. 评论点赞表
DROP TABLE IF EXISTS `comment_like`;
CREATE TABLE `comment_like` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '点赞ID',
  `comment_id` BIGINT(20) NOT NULL COMMENT '评论ID',
  `user_id` BIGINT(20) NOT NULL COMMENT '点赞用户ID',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_comment_user` (`comment_id`, `user_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论点赞表';

-- 插入测试数据（可选）
-- 插入测试帖子
INSERT INTO `post` (`user_id`, `title`, `content`, `image_urls`, `like_count`, `comment_count`, `view_count`) VALUES
(1, '分享楼下的一家咖啡厅', '今天去楼下新开的咖啡厅尝试了一下，环境很不错，咖啡味道也很棒！推荐给大家~', '["http://example.com/image1.jpg","http://example.com/image2.jpg"]', 15, 8, 120),
(2, '公寓周边美食推荐', '住在这里快一年了，给大家推荐几家周边好吃的餐厅，火锅、日料、西餐都有！', '["http://example.com/image3.jpg"]', 23, 12, 200),
(1, '周末活动召集', '这周末想组织一个羽毛球活动，有兴趣的邻居可以一起来玩！', NULL, 8, 5, 80);

-- 插入测试点赞
INSERT INTO `post_like` (`post_id`, `user_id`) VALUES
(1, 2),
(1, 3),
(2, 1);

-- 插入测试评论
INSERT INTO `post_comment` (`post_id`, `user_id`, `parent_id`, `reply_to_user_id`, `content`, `like_count`) VALUES
(1, 2, NULL, NULL, '看起来不错，下次去试试！', 3),
(1, 3, NULL, NULL, '请问具体在哪里？', 1),
(1, 1, 2, 2, '在一楼大厅旁边哦', 0),
(2, 3, NULL, NULL, '收藏了，谢谢分享！', 5);

-- 插入测试评论点赞
INSERT INTO `comment_like` (`comment_id`, `user_id`) VALUES
(1, 1),
(1, 3),
(2, 1);

-- 查询验证
SELECT '帖子表记录数:' as info, COUNT(*) as count FROM post;
SELECT '点赞表记录数:' as info, COUNT(*) as count FROM post_like;
SELECT '评论表记录数:' as info, COUNT(*) as count FROM post_comment;
SELECT '评论点赞表记录数:' as info, COUNT(*) as count FROM comment_like;

