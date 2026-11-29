package com.jxufe.nzy.lease.web.app.vo.post;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 帖子详情VO
 */
@Schema(description = "帖子详情")
@Data
public class PostDetailVo {

    @Schema(description = "帖子ID")
    private Long id;

    @Schema(description = "发帖人ID")
    private Long userId;

    @Schema(description = "发帖人昵称")
    private String userNickname;

    @Schema(description = "发帖人头像")
    private String userAvatar;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "帖子内容")
    private String content;

    @Schema(description = "图片URL列表")
    private List<String> imageUrls;

    @Schema(description = "点赞数")
    private Integer likeCount;

    @Schema(description = "评论数")
    private Integer commentCount;

    @Schema(description = "浏览次数")
    private Integer viewCount;

    @Schema(description = "帖子状态")
    private Integer status;

    @Schema(description = "当前用户是否已点赞")
    private Boolean isLiked;

    @Schema(description = "是否为当前用户发布的")
    private Boolean isOwner;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}

