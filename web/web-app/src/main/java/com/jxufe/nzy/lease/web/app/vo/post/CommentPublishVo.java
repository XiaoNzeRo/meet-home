package com.jxufe.nzy.lease.web.app.vo.post;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 发布评论请求VO
 */
@Schema(description = "发布评论请求")
@Data
public class CommentPublishVo {

    @Schema(description = "帖子ID", required = true)
    private Long postId;

    @Schema(description = "父评论ID（回复评论时使用）")
    private Long parentId;

    @Schema(description = "回复的用户ID（回复评论时使用）")
    private Long replyToUserId;

    @Schema(description = "评论内容", required = true)
    private String content;
}

