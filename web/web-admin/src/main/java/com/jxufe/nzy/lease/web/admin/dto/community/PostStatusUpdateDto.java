package com.jxufe.nzy.lease.web.admin.dto.community;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 帖子状态更新请求（管理端）。
 */
@Data
@Schema(description = "帖子状态更新请求")
public class PostStatusUpdateDto {

    @Schema(description = "帖子ID", required = true)
    private Long postId;

    @Schema(description = "目标状态", required = true)
    private Integer status;
}
