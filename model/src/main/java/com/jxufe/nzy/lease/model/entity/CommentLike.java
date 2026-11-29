package com.jxufe.nzy.lease.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 评论点赞实体类
 */
@Schema(description = "评论点赞")
@Data
@TableName("comment_like")
public class CommentLike extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "评论ID")
    @TableField("comment_id")
    private Long commentId;

    @Schema(description = "点赞用户ID")
    @TableField("user_id")
    private Long userId;

}

