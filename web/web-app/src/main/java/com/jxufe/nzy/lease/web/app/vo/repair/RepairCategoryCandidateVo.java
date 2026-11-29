package com.jxufe.nzy.lease.web.app.vo.repair;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 报修类别候选项（仅二级类别，包含父级名称）。
 * 用于 AI 图像识别时的候选集输入，避免模型编造类别。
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
