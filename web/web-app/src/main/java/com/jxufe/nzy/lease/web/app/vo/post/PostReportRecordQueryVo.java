package com.jxufe.nzy.lease.web.app.vo.post;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 举报记录查询条件（用户端）。
 */
@Data
@Schema(description = "举报记录查询条件")
public class PostReportRecordQueryVo {

    @Schema(description = "举报状态：0-待处理，1-已通过，2-已驳回")
    private Integer status;
}
