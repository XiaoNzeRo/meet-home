package com.jxufe.nzy.lease.web.app.vo.post;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 帖子举报请求VO。
 */
@Schema(description = "帖子举报请求")
@Data
public class PostReportVo {

    @Schema(description = "举报理由", required = true)
    private String reason;
}
