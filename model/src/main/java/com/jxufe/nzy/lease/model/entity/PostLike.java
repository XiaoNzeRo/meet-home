package com.jxufe.nzy.lease.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 帖子点赞实体类
 */
@Schema(description = "帖子点赞")
@Data
@TableName("post_like")
public class PostLike extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "帖子ID")
    @TableField("post_id")
    private Long postId;

    @Schema(description = "点赞用户ID")
    @TableField("user_id")
    private Long userId;

}

