package com.jxufe.nzy.lease.web.admin.vo.repair;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 报修状态选项（用于管理端筛选/展示）。
 */
@Data
@Schema(description = "报修状态选项")
public class RepairStatusOptionVo {

    @Schema(description = "状态值")
    private Integer value;

    @Schema(description = "状态名称")
    private String label;
}
