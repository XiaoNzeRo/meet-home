package com.jxufe.nzy.lease.web.app.vo.post;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 举报记录详情（用户端）。
 */
@Data
@Schema(description = "举报记录详情")
public class PostReportRecordDetailVo {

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

    @Schema(description = "帖子状态名称")
    private String postStatusName;

    @Schema(description = "举报理由")
    private String reason;

    @Schema(description = "举报状态")
    private Integer status;

    @Schema(description = "举报状态名称")
    private String statusName;

    @Schema(description = "处理说明")
    private String handleRemark;

    @Schema(description = "处理时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime handleTime;

    @Schema(description = "举报时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
