package com.jxufe.nzy.lease.web.admin.vo.community;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 圈子帖子查询条件（管理端）。
 */
@Data
@Schema(description = "圈子帖子查询条件")
public class CommunityPostQueryVo {

    @Schema(description = "帖子标题（模糊匹配）")
    private String title;

    @Schema(description = "作者昵称（模糊匹配）")
    private String userNickname;

    @Schema(description = "帖子状态")
    private Integer status;

    @Schema(description = "开始时间（yyyy-MM-dd HH:mm:ss）")
    private String startTime;

    @Schema(description = "结束时间（yyyy-MM-dd HH:mm:ss）")
    private String endTime;
}
