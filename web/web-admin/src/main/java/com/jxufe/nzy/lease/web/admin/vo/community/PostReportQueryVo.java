package com.jxufe.nzy.lease.web.admin.vo.community;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 帖子举报查询条件（管理端）。
 */
@Data
@Schema(description = "帖子举报查询条件")
public class PostReportQueryVo {

    @Schema(description = "举报状态")
    private Integer status;

    @Schema(description = "帖子ID")
    private Long postId;

    @Schema(description = "帖子标题（模糊匹配）")
    private String postTitle;

    @Schema(description = "举报人昵称（模糊匹配）")
    private String reporterNickname;

    @Schema(description = "被举报人昵称（模糊匹配）")
    private String reportedUserNickname;

    @Schema(description = "开始时间（yyyy-MM-dd HH:mm:ss）")
    private String startTime;

    @Schema(description = "结束时间（yyyy-MM-dd HH:mm:ss）")
    private String endTime;
}
