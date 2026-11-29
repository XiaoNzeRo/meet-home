package com.jxufe.nzy.lease.web.admin.vo.community;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 帖子举报详情（管理端）。
 */
@Data
@Schema(description = "帖子举报详情")
public class PostReportDetailVo {

    @Schema(description = "举报ID")
    private Long id;

    @Schema(description = "帖子ID")
    private Long postId;

    @Schema(description = "帖子标题")
    private String postTitle;

    @Schema(description = "帖子内容")
    private String postContent;

    @Schema(description = "帖子图片")
    private List<String> postImageUrls;

    @Schema(description = "帖子状态")
    private Integer postStatus;

    @Schema(description = "举报人ID")
    private Long reporterId;

    @Schema(description = "举报人昵称")
    private String reporterNickname;

    @Schema(description = "举报人头像")
    private String reporterAvatar;

    @Schema(description = "被举报人ID")
    private Long reportedUserId;

    @Schema(description = "被举报人昵称")
    private String reportedUserNickname;

    @Schema(description = "被举报人头像")
    private String reportedUserAvatar;

    @Schema(description = "举报理由")
    private String reason;

    @Schema(description = "处理状态")
    private Integer status;

    @Schema(description = "处理人ID")
    private Long handleUserId;

    @Schema(description = "处理备注")
    private String handleRemark;

    @Schema(description = "处理时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date handleTime;

    @Schema(description = "举报时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
}
