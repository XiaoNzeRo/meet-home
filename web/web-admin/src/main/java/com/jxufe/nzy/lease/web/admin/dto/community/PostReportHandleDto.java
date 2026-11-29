package com.jxufe.nzy.lease.web.admin.dto.community;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 帖子举报处理请求（管理端）。
 */
@Data
@Schema(description = "帖子举报处理请求")
public class PostReportHandleDto {

    @Schema(description = "举报ID", required = true)
    @NotNull(message = "举报ID不能为空")
    private Long id;

    @Schema(description = "是否通过", required = true)
    @NotNull(message = "处理结果不能为空")
    private Boolean approved;

    @Schema(description = "处理说明（1~200字）", required = true)
    @NotBlank(message = "处理说明不能为空")
    @Size(max = 200, message = "处理说明不能超过200字")
    private String handleRemark;
}
