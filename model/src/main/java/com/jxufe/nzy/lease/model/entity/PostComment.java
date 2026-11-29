package com.jxufe.nzy.lease.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 评论实体类
 */
@Schema(description = "评论")
@Data
@TableName("post_comment")
public class PostComment extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "帖子ID")
    @TableField("post_id")
    private Long postId;

    @Schema(description = "评论用户ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "父评论ID，null表示一级评论")
    @TableField("parent_id")
    private Long parentId;

    @Schema(description = "回复的用户ID，二级评论时使用")
    @TableField("reply_to_user_id")
    private Long replyToUserId;

    @Schema(description = "评论内容")
    @TableField("content")
    private String content;

    @Schema(description = "点赞数")
    @TableField("like_count")
    private Integer likeCount;

    @Schema(description = "状态：0-正常，1-已删除")
    @TableField("status")
    private Integer status;

}

