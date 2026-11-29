package com.jxufe.nzy.lease.web.app.vo.ai;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * AI 图片识别给出的报修类别建议结果。
 * 用于 chatV2 的 NDJSON 事件返回，供前端自动选中类别。
 */
@Data
@Schema(description = "AI 报修类别建议")
public class RepairCategorySuggestionVo {

    @Schema(description = "是否成功给出建议")
    private boolean success;

    @Schema(description = "二级类别 id")
    private Long categoryId;

    @Schema(description = "一级类别 id")
    private Long parentId;

    @Schema(description = "一级类别名称")
    private String parentName;

    @Schema(description = "二级类别名称")
    private String categoryName;

    @Schema(description = "拼接后的类别名称（一级-二级）")
    private String fullName;

    @Schema(description = "建议原因（由模型给出，尽量简短）")
    private String reason;

    @Schema(description = "置信度（0-1之间）")
    private Double confidence;

    @Schema(description = "失败或兜底提示")
    private String message;
}
