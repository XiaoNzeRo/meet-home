package com.jxufe.nzy.lease.web.app.vo.post;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 帖子状态选项（用于前端展示 label）。
 */
@Data
@Schema(description = "帖子状态选项")
public class PostStatusOptionVo {

    @Schema(description = "状态值")
    private Integer value;

    @Schema(description = "状态名称")
    private String label;
}
