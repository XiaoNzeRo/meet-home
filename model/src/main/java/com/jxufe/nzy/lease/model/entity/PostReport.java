package com.jxufe.nzy.lease.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.jxufe.nzy.lease.model.enums.PostReportStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 帖子举报实体类。
 */
@Schema(description = "帖子举报")
@Data
@TableName("post_report")
public class PostReport extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "被举报帖子ID")
    @TableField("post_id")
    private Long postId;

    @Schema(description = "被举报帖子作者ID")
    @TableField("reported_user_id")
    private Long reportedUserId;

    @Schema(description = "举报人ID")
    @TableField("reporter_id")
    private Long reporterId;

    @Schema(description = "举报理由")
    @TableField("reason")
    private String reason;

    @Schema(description = "处理状态")
    @TableField("status")
    private PostReportStatus status;

    @Schema(description = "处理人ID（管理员）")
    @TableField("handle_user_id")
    private Long handleUserId;

    @Schema(description = "处理备注")
    @TableField("handle_remark")
    private String handleRemark;

    @Schema(description = "处理时间")
    @TableField("handle_time")
    private LocalDateTime handleTime;
}
