package com.jxufe.nzy.lease.web.admin.vo.repair;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 报修类别候选项（仅二级类别，包含父级名称）。
 *
 * <p>说明：该 VO 主要用于「缓存刷新」与「AI 识别候选集」的 JSON 写入，
 * 字段命名与 APP 端保持一致，便于两端复用同一份 Redis JSON。</p>
 */
@Data
@Schema(description = "报修类别候选项（二级 + 父级名称）")
public class RepairCategoryCandidateVo {

    @Schema(description = "二级类别 id")
    private Long id;

    @Schema(description = "父级类别 id")
    private Long parentId;

    @Schema(description = "二级类别名称")
    private String name;

    @Schema(description = "父级类别名称")
    private String parentName;
}

