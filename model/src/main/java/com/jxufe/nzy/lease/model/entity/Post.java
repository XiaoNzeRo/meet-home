package com.jxufe.nzy.lease.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 帖子实体类
 */
@Schema(description = "帖子")
@Data
@TableName("post")
public class Post extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "发帖人ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "标题")
    @TableField("title")
    private String title;

    @Schema(description = "帖子内容")
    @TableField("content")
    private String content;

    @Schema(description = "图片URL列表（JSON格式）")
    @TableField("image_urls")
    private String imageUrls;

    @Schema(description = "点赞数")
    @TableField("like_count")
    private Integer likeCount;

    @Schema(description = "评论数")
    @TableField("comment_count")
    private Integer commentCount;

    @Schema(description = "浏览次数")
    @TableField("view_count")
    private Integer viewCount;

    @Schema(description = "状态：0-正常，1-已删除")
    @TableField("status")
    private Integer status;

}

