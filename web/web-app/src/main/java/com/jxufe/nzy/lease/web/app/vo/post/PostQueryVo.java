package com.jxufe.nzy.lease.web.app.vo.post;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 帖子查询条件VO
 */
@Schema(description = "帖子查询条件")
@Data
public class PostQueryVo {

    @Schema(description = "排序类型：time-按时间，hot-按热度", defaultValue = "time")
    private String sortType;

    @Schema(description = "用户ID（查询指定用户的帖子，可选）")
    private Long userId;
}

