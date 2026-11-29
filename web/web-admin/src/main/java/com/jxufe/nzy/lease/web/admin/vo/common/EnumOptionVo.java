package com.jxufe.nzy.lease.web.admin.vo.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 通用枚举选项 VO。
 * 用于下拉选择/标签渲染（前端只依赖 value + label）。
 */
@Data
@Schema(description = "通用枚举选项")
public class EnumOptionVo {

    @Schema(description = "枚举值")
    private Integer value;

    @Schema(description = "枚举显示文本")
    private String label;
}
